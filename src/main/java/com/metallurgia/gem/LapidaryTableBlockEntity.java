package com.metallurgia.gem;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.forging.Achievements;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The Lapidary Table: rough gems of one kind (up to 9) and the chosen cut. With enough gems the chisel opens the
 * cutting minigame (LapidaryMenu), which ends in {@link #finishCut} or {@link #breakCut}.
 */
public class LapidaryTableBlockEntity extends BlockEntity {
    public static final int MAX_GEMS = 9, START_PURITY = 30;
    private @Nullable Metal gem;
    private int gems, cut, purity = START_PURITY;

    public LapidaryTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAPIDARY_TABLE.get(), pos, state);
    }

    public @Nullable Metal gem() {
        return gem;
    }

    public int gems() {
        return gems;
    }

    public String cutId() {
        return Gems.CUTS.get(cut);
    }

    public Component cutName() {
        return Component.translatable("mold_shape.metallurgia." + cutId());
    }

    /** Puts one rough gem on the table (only one kind at a time). */
    public boolean addGem(ItemStack stack) {
        Metal kind = Gems.of(stack);
        if (kind == null || gems >= MAX_GEMS || (gem != null && gem != kind)) return false;
        gem = kind;
        gems++;
        changed();
        return true;
    }

    /** Takes all the gems back (and starts the cut over). */
    public ItemStack takeGems() {
        if (gem == null || gems == 0) return ItemStack.EMPTY;
        ItemStack out = new ItemStack(Gems.rough(gem), gems);
        clear();
        return out;
    }

    public void nextCut() {
        cut = (cut + 1) % Gems.CUTS.size();
        resetCut();
        changed();
    }

    private void clear() {
        gem = null;
        gems = 0;
        resetCut();
        changed();
    }

    private void resetCut() {
        purity = START_PURITY;
    }

    public boolean ready(HolderLookup.Provider registries) {
        return gem != null && gems >= Gems.cost(registries, cutId());
    }

    /** The cut is done: the piece (like a cast piece of the gem, the cut's quality as purity, plus the lapidary's level) drops on the table. */
    private Component deliver(ServerLevel level, Player player) {
        int cost = Gems.cost(level.registryAccess(), cutId());
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 1.05, z = worldPosition.getZ() + 0.5;
        purity = Gems.cutPurity(purity, SmithSkill.level(player, SmithSkill.Craft.LAPIDARY));
        ItemStack piece = CastPieces.cold(gem, ModRegistries.shapeKey(cutId()));
        piece.set(ModDataComponents.PURITY.get(), purity);
        piece.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.FORGED); // cutting works a gem like the anvil works metal
        Containers.dropItemStack(level, x, y, z, piece);
        level.playSound(null, worldPosition, SoundEvents.AMETHYST_CLUSTER.breakSound().get().value(), SoundSource.BLOCKS, 1.0F, 1.2F);
        Component done = Component.translatable("lapidary.metallurgia.done", cutName(), purity);
        SmithSkill.addXp(player, SmithSkill.Craft.LAPIDARY, 2 + purity / 10);
        if (player instanceof ServerPlayer serverPlayer) {
            Achievements.award(serverPlayer, "gem");
            if (purity >= 95) Achievements.award(serverPlayer, "flawless");
        }
        gems -= cost;
        if (gems == 0) gem = null;
        resetCut();
        changed();
        return done;
    }

    /**
     * The cutting minigame is over: the stone's life left and the precision (0-100 each) make the cut's quality, from
     * {@link #START_PURITY} up. Returns null if the table no longer has what the cut needs.
     */
    public @Nullable Component finishCut(ServerLevel level, Player player, int life, int precision) {
        if (!ready(level.registryAccess())) return null;
        purity = START_PURITY + Math.round(70F * (Math.max(0, Math.min(100, life)) + Math.max(0, Math.min(100, precision))) / 200F);
        return deliver(level, player);
    }

    /** The stone's life ran out: it breaks, and only half the rough stones of the cut come back. Mistakes still teach a little. */
    public Component breakCut(ServerLevel level, Player player) {
        if (!ready(level.registryAccess())) return Component.translatable("lapidary.metallurgia.empty");
        int cost = Gems.cost(level.registryAccess(), cutId()), back = cost / 2;
        Metal kind = gem;
        gems -= cost;
        if (gems == 0) gem = null;
        if (back > 0) player.getInventory().placeItemBackInInventory(new ItemStack(Gems.rough(kind), back), Prediction.SERVER_ONLY);
        level.playSound(null, worldPosition, SoundEvents.AMETHYST_CLUSTER.breakSound().get().value(), SoundSource.BLOCKS, 1.0F, 0.6F);
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Gems.rough(kind)), worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, 16, 0.2, 0.05, 0.2, 0.12);
        SmithSkill.addXp(player, SmithSkill.Craft.LAPIDARY, 1);
        resetCut();
        changed();
        return Component.translatable("lapidary.metallurgia.broke", back).withStyle(ChatFormatting.RED);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && gem != null && gems > 0) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, takeGems());
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        gem = input.read("gem", Metal.CODEC).orElse(null);
        gems = input.getIntOr("gems", 0);
        cut = Math.floorMod(input.getIntOr("cut", 0), Gems.CUTS.size());
        purity = input.getIntOr("purity", START_PURITY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (gem != null) output.store("gem", Metal.CODEC, gem);
        output.putInt("gems", gems);
        output.putInt("cut", cut);
        output.putInt("purity", purity);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
