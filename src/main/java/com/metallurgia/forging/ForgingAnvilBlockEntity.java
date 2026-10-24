package com.metallurgia.forging;

import com.metallurgia.casting.Heat;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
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
 * The forging anvil holds one cast piece. While the piece is above its working temperature
 * (60% of the melting point by default), each hammer strike in the minigame changes its purity:
 * perfect +8, good +3, miss -5 (config). Every strike also cools the piece a little.
 */
public class ForgingAnvilBlockEntity extends BlockEntity {
    private ItemStack piece = ItemStack.EMPTY;
    private long lastStrike = -100; // "long ago": the first strike is always allowed, even in a brand new world

    public ForgingAnvilBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORGING_ANVIL.get(), pos, state);
    }

    public ItemStack piece() {
        return piece;
    }

    public void setPiece(ItemStack stack) {
        piece = stack;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static boolean accepts(ItemStack stack) {
        return stack.is(ModItems.HOT_PIECE.get()) || stack.is(ModItems.CAST_PIECE.get());
    }

    // ---- temperatures ----

    public int meltingPoint(ServerLevel level) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 1000;
        return level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().meltingPoint()).orElse(1000);
    }

    /** Difficulty 1-5 = the furnace level the metal needs (harder metals = faster marker, smaller zone). */
    public int difficulty(ServerLevel level) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 1;
        return level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().furnaceLevel()).orElse(1);
    }

    public int temperature(ServerLevel level) {
        Heat heat = piece.get(ModDataComponents.HEAT.get());
        return heat == null ? FurnaceConfig.AMBIENT_TEMPERATURE.get() : heat.temperature(level.getGameTime());
    }

    public int workTemperature(ServerLevel level) {
        return (int) Math.round(meltingPoint(level) * FurnaceConfig.WORK_TEMPERATURE.get());
    }

    public boolean canStrike(ServerLevel level) {
        return piece.is(ModItems.HOT_PIECE.get()) && temperature(level) >= workTemperature(level);
    }

    /**
     * Applies one hammer strike. quality: 0 = miss, 1 = good, 2 = perfect.
     * extraPurity is added on perfect strikes (better hammers). Returns false if the strike was refused (no hot piece, too cold, or too soon after the last one).
     */
    public boolean strike(ServerLevel level, int quality, int extraPurity) {
        long now = level.getGameTime();
        if (!canStrike(level) || now - lastStrike < 4) return false;
        lastStrike = now;
        int delta = switch (quality) {
            case 2 -> FurnaceConfig.PURITY_PERFECT.get() + extraPurity;
            case 1 -> FurnaceConfig.PURITY_GOOD.get();
            default -> FurnaceConfig.PURITY_MISS.get();
        };
        int purity = piece.getOrDefault(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get());
        piece.set(ModDataComponents.PURITY.get(), Math.max(0, Math.min(100, purity + delta)));
        // Perfect streak: the best one is kept on the piece and becomes a bonus on the finished item.
        int streak = quality == 2 ? piece.getOrDefault(ModDataComponents.STREAK.get(), 0) + 1 : 0;
        piece.set(ModDataComponents.STREAK.get(), streak);
        if (streak > piece.getOrDefault(ModDataComponents.BEST_STREAK.get(), 0)) piece.set(ModDataComponents.BEST_STREAK.get(), streak);
        // Cooling a strike's worth: move the "cast time" back, as if the piece had waited longer.
        Heat heat = piece.get(ModDataComponents.HEAT.get());
        if (heat != null) {
            piece.set(ModDataComponents.HEAT.get(), new Heat(heat.castTime() - FurnaceConfig.STRIKE_COOLING_TICKS.get(), heat.startTemperature()));
        }
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, quality == 2 ? 1.4F : quality == 1 ? 1.1F : 0.7F);
        level.sendParticles(quality == 0 ? ParticleTypes.SMOKE : ParticleTypes.LAVA, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, quality == 2 ? 6 : 3, 0.15, 0.05, 0.15, 0.02);
        setPiece(piece);
        return true;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !piece.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, piece);
        }
    }

    // ---- saving and client sync (the renderer shows the piece on top) ----

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        piece = input.read("piece", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!piece.isEmpty()) output.store("piece", ItemStack.CODEC, piece);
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
