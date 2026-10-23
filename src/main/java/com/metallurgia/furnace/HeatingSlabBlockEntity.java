package com.metallurgia.furnace;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.Heat;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Holds one cast piece on top of a furnace. The furnace controller calls {@link #heat} every tick:
 * when the piece is below its working temperature and the furnace is above it, the piece becomes
 * hot again after a few seconds (reheatTicks), at most maxReheats times. Purity is kept.
 */
public class HeatingSlabBlockEntity extends BlockEntity {
    private ItemStack piece = ItemStack.EMPTY;
    private int progress;

    public HeatingSlabBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HEATING_SLAB.get(), pos, state);
    }

    public ItemStack piece() {
        return piece;
    }

    public void setPiece(ItemStack stack) {
        piece = stack;
        progress = 0;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** One tick of heat from the furnace below. */
    public void heat(ServerLevel level, float furnaceTemperature) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        var shape = piece.get(ModDataComponents.MOLD_SHAPE.get());
        if (!FurnaceControllerBlockEntity.canReheat(piece) || metal == null || shape == null
                || piece.getOrDefault(ModDataComponents.REHEATS.get(), 0) >= FurnaceConfig.MAX_REHEATS.get()) {
            progress = 0;
            return;
        }
        int meltingPoint = level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().meltingPoint()).orElse(1000);
        int work = (int) Math.round(meltingPoint * FurnaceConfig.WORK_TEMPERATURE.get());
        Heat heat = piece.get(ModDataComponents.HEAT.get());
        int pieceTemperature = heat == null ? FurnaceConfig.AMBIENT_TEMPERATURE.get() : heat.temperature(level.getGameTime());
        if (pieceTemperature >= work || furnaceTemperature < work) {
            progress = 0; // still hot enough to hammer, or the furnace is too cold: nothing to do
            return;
        }
        if (level.getGameTime() % 10 == 0) {
            level.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 0.6, worldPosition.getZ() + 0.5,
                    1, 0.15, 0.02, 0.15, 0.01);
        }
        if (++progress >= FurnaceConfig.REHEAT_TICKS.get()) {
            ItemStack hot = CastPieces.hot(metal, shape, new Heat(level.getGameTime(), Math.min((int) furnaceTemperature, meltingPoint)));
            hot.set(ModDataComponents.PURITY.get(), piece.getOrDefault(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get()));
            hot.set(ModDataComponents.REHEATS.get(), piece.getOrDefault(ModDataComponents.REHEATS.get(), 0) + 1);
            if (piece.has(ModDataComponents.QUENCHED.get())) hot.set(ModDataComponents.QUENCHED.get(), true);
            level.playSound(null, worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4F, 1.4F);
            setPiece(hot);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !piece.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, piece);
        }
    }

    // ---- saving and client sync (the renderer shows the piece lying on the slab) ----

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        piece = input.read("piece", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        progress = input.getIntOr("progress", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!piece.isEmpty()) output.store("piece", ItemStack.CODEC, piece);
        output.putInt("progress", progress);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
