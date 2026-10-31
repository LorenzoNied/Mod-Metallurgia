package com.metallurgia.casting;

import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * A fired mold placed in the world (metal is poured in from a crucible held with tongs). Life of a casting:
 * EMPTY -> FILLING (metal arrives) -> SOLIDIFYING (full, a few seconds) -> HOT (piece ready,
 * take it with tongs) -> COLD (nobody took it in time; no longer hot enough to hammer).
 * Taking the piece costs one use of the mold. The client gets a copy of the state to draw
 * the metal level and the pouring stream ({@link com.metallurgia.client.CastingMoldRenderer}).
 */
public class CastingMoldBlockEntity extends BlockEntity {
    public enum Phase { EMPTY, FILLING, SOLIDIFYING, HOT, COLD }

    private ItemStack mold = ItemStack.EMPTY;
    private Phase phase = Phase.EMPTY;
    private @Nullable Metal metal;
    private int amount;
    private int capacity;
    private long phaseStart;     // game time the current phase began
    private long lastPour = -100;
    private boolean partial; // filled only part way because the crucible ran out: gives ingots and nuggets


    public CastingMoldBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CASTING_MOLD.get(), pos, state);
    }

    // =====================================================================
    // Server logic
    // =====================================================================

    public static void serverTick(Level level, BlockPos pos, BlockState state, CastingMoldBlockEntity mold) {
        long now = level.getGameTime();
        if (mold.phase == Phase.SOLIDIFYING && now - mold.phaseStart >= FurnaceConfig.SOLIDIFY_TICKS.get()) {
            mold.setPhase(Phase.HOT, now);
            level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.6F);
        } else if (mold.phase == Phase.HOT && now - mold.phaseStart >= FurnaceConfig.COOL_TICKS.get()) {
            mold.setPhase(Phase.COLD, now);
        }
        // The stream disappears a moment after pouring stops.
        if (now - mold.lastPour == 4) mold.sync();
    }

    public void setMold(ItemStack stack) {
        this.mold = stack.copyWithCount(1);
        sync();
    }

    public ItemStack mold() {
        return mold;
    }

    public boolean isRefractory() {
        return mold.is(ModItems.REFRACTORY_MOLD.get());
    }

    public @Nullable ResourceKey<MoldShape> shape() {
        return mold.get(ModDataComponents.MOLD_SHAPE.get());
    }

    /** Purity lost by the piece (dirty metal); 0 unless set before pouring. */
    private int purityLoss;

    public void setPurityLoss(int loss) {
        purityLoss = loss;
        setChanged();
    }

    /** The piece with the slag's purity loss applied. */
    private ItemStack withLoss(ItemStack piece) {
        if (purityLoss > 0 && !piece.isEmpty()) {
            int purity = piece.getOrDefault(com.metallurgia.registry.ModDataComponents.PURITY.get(), 0);
            piece.set(com.metallurgia.registry.ModDataComponents.PURITY.get(), Math.max(0, purity - purityLoss));
        }
        return piece;
    }

    /** Can this metal be poured in now? (empty mold, or same metal still filling) */
    public boolean accepts(Metal incoming) {
        return phase == Phase.EMPTY || (phase == Phase.FILLING && incoming == metal);
    }

    /**
     * Pours up to maxAmount mB. Returns how much was accepted.
     * When the mold becomes full it starts solidifying.
     */
    public int fill(ServerLevel level, Metal incoming, int maxAmount) {
        if (!accepts(incoming)) return 0;
        if (phase == Phase.EMPTY) {
            ResourceKey<MoldShape> shape = shape();
            var entry = shape == null ? null : level.registryAccess().lookupOrThrow(ModRegistries.MOLD_SHAPE).get(shape).orElse(null);
            if (entry == null) return 0;
            capacity = entry.value().amount();
            metal = incoming;
            amount = 0;
            phase = Phase.FILLING;
        }
        int accepted = Math.min(maxAmount, capacity - amount);
        amount += accepted;
        lastPour = level.getGameTime();
        if (amount >= capacity) {
            setPhase(Phase.SOLIDIFYING, level.getGameTime());
        } else {
            setChangedAndSync();
        }
        return accepted;
    }

    public boolean isFull() {
        return phase != Phase.EMPTY && phase != Phase.FILLING;
    }

    /**
     * The crucible ran out of this metal while an ingot or block mold was filling: the mold closes with
     * what it has (it then gives ingots and nuggets), so the crucible can be emptied to the last drop.
     * Leftovers under 10 mB are lost. Returns true if it closed.
     */
    public boolean finishPartial(ServerLevel level) {
        ResourceKey<MoldShape> shape = shape();
        boolean emptiesFurnace = CastPieces.INGOT.equals(shape) || CastPieces.BLOCK.equals(shape);
        if (phase != Phase.FILLING || !emptiesFurnace || amount <= 0) return false;
        partial = true;
        capacity = amount;
        setPhase(Phase.SOLIDIFYING, level.getGameTime());
        return true;
    }

    /**
     * Removes the finished piece (hot or cold) and wears the mold by one use.
     * Returns the piece, or EMPTY if there is none. If the mold breaks, the block is removed.
     */
    public ItemStack takePiece(ServerLevel level) {
        if ((phase != Phase.HOT && phase != Phase.COLD) || metal == null || shape() == null) {
            return ItemStack.EMPTY;
        }
        if (partial) { // part of an ingot or block: ingots and nuggets for the metal it holds
            Item ingotItem = CastPieces.ingot(metal), nuggetItem = CastPieces.nugget(metal);
            int ingots = amount / 90, nuggets = (amount % 90) / 10;
            if (nuggets > 0 && nuggetItem != null) Block.popResource(level, worldPosition.above(), new ItemStack(nuggetItem, nuggets));
            ItemStack result = ingots > 0 && ingotItem != null ? new ItemStack(ingotItem, ingots) : ItemStack.EMPTY;
            partial = false;
            reset();
            return result;
        }
        ItemStack piece = phase == Phase.HOT
                ? CastPieces.hot(metal, shape(), new Heat(phaseStart, meltingPoint(level)))
                : CastPieces.airCooled(metal, shape());
        withLoss(piece);
        reset();
        mold.setDamageValue(mold.getDamageValue() + 1);
        if (mold.getDamageValue() >= mold.getMaxDamage()) {
            level.playSound(null, worldPosition, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 1.0F, 1.0F);
            mold = ItemStack.EMPTY;
            level.removeBlock(worldPosition, false);
        }
        return piece;
    }

    private int meltingPoint(ServerLevel level) {
        return level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().meltingPoint()).orElse(1000);
    }

    public Phase phase() {
        return phase;
    }

    private void reset() {
        phase = Phase.EMPTY;
        purityLoss = 0;
        metal = null;
        amount = 0;
        capacity = 0;
        setChangedAndSync();
    }

    private void setPhase(Phase phase, long now) {
        this.phase = phase;
        this.phaseStart = now;
        setChangedAndSync();
    }

    private void setChangedAndSync() {
        setChanged();
        sync();
    }

    private void sync() {
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** Breaking the block drops the mold and, if any, the piece inside (or the metal is lost). */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel serverLevel) {
            if (phase == Phase.HOT || phase == Phase.COLD) {
                ItemStack piece = phase == Phase.HOT && metal != null && shape() != null
                        ? CastPieces.hot(metal, shape(), new Heat(phaseStart, meltingPoint(serverLevel)))
                        : metal != null && shape() != null ? CastPieces.airCooled(metal, shape()) : ItemStack.EMPTY;
                withLoss(piece);
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, piece);
            }
            if (!mold.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, mold);
            }
        }
    }

    // =====================================================================
    // Read by the renderer (client)
    // =====================================================================

    public float fillFraction() {
        return capacity <= 0 ? 0 : Math.min(1F, amount / (float) capacity);
    }

    public @Nullable Metal metal() {
        return metal;
    }

    public boolean isPouring() {
        return level != null && level.getGameTime() - lastPour < 4;
    }

    // =====================================================================
    // Saving and client sync
    // =====================================================================

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        mold = input.read("mold", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        phase = Phase.values()[Math.max(0, Math.min(Phase.values().length - 1, input.getIntOr("phase", 0)))];
        metal = input.read("metal", Metal.CODEC).orElse(null);
        amount = input.getIntOr("amount", 0);
        capacity = input.getIntOr("capacity", 0);
        purityLoss = input.getIntOr("purity_loss", 0);
        partial = input.getBooleanOr("partial", false);
        phaseStart = input.read("phase_start", com.mojang.serialization.Codec.LONG).orElse(0L);
        lastPour = input.read("last_pour", com.mojang.serialization.Codec.LONG).orElse(-100L);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!mold.isEmpty()) output.store("mold", ItemStack.CODEC, mold);
        output.putInt("phase", phase.ordinal());
        if (metal != null) output.store("metal", Metal.CODEC, metal);
        output.putInt("amount", amount);
        output.putInt("capacity", capacity);
        output.putInt("purity_loss", purityLoss);
        output.putBoolean("partial", partial);
        output.store("phase_start", com.mojang.serialization.Codec.LONG, phaseStart);
        output.store("last_pour", com.mojang.serialization.Codec.LONG, lastPour);
    }

    // These two send the block entity's data to clients so the renderer can draw it.
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
