package com.metallurgia.forge;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.Heat;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/**
 * Reheating a cast piece in the forge (on the embers of a hearth or bed, or on the grill): when the piece is below
 * its working temperature and the forge is above it, it becomes hot again after a few seconds
 * (reheatTicks). It stays hot while it lies in the fire and starts to cool the moment it leaves. On a fire too cool to
 * reheat it, a piece cools only down to the fire's own heat and is kept there: each piece keeps its own temperature.
 * Purity and forging progress are kept; past freeReheats each reheat costs a little purity, but there is no limit.
 */
public final class Reheat {
    private Reheat() {}

    /** Cast pieces (hot or cold) can be reheated to be hammered again; a fresh cast must cool down (in water) first. */
    public static boolean canReheat(ItemStack stack) {
        return (stack.is(ModItems.HOT_PIECE.get()) || stack.is(ModItems.CAST_PIECE.get())) && CastPieces.stage(stack) != PieceStage.CAST;
    }

    /**
     * One tick of heat. {@code progress} is the piece's reheating progress (ticks), kept by the holder.
     * Returns the new progress; when the piece became hot, {@code out[0]} is the new hot piece.
     */
    public static int tick(ServerLevel level, BlockPos pos, ItemStack piece, float heat, int progress, ItemStack[] out) {
        out[0] = null;
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        var shape = piece.get(ModDataComponents.MOLD_SHAPE.get());
        if (!canReheat(piece) || metal == null || shape == null) return 0;
        int meltingPoint = Crucibles.meltingPoint(level.registryAccess(), metal);
        int work = (int) Math.round(meltingPoint * FurnaceConfig.WORK_TEMPERATURE.get());
        Heat current = piece.get(ModDataComponents.HEAT.get());
        int temperature = current == null ? FurnaceConfig.AMBIENT_TEMPERATURE.get() : current.temperature(level.getGameTime());
        if (current != null && temperature >= work && heat >= work) { // the fire holds it as hot as it is: it cools from the moment it leaves
            piece.set(ModDataComponents.HEAT.get(), new Heat(level.getGameTime(), temperature));
            if (level.getGameTime() % 100 == 0) out[0] = piece; // now and then, so that the players see it still glowing
            return 0;
        }
        if (current != null && temperature <= heat) {
            // The fire does not let it cool below its own heat: it keeps the temperature it has (it only cools in the open air).
            piece.set(ModDataComponents.HEAT.get(), new Heat(level.getGameTime(), temperature));
        }
        if (temperature >= work || heat < work) return 0; // still hot enough to hammer, or the forge is too cold
        if (level.getGameTime() % 10 == 0) {
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 1, 0.15, 0.02, 0.15, 0.01);
        }
        if (++progress < FurnaceConfig.REHEAT_TICKS.get()) return progress;
        ItemStack hot = CastPieces.hot(metal, shape, new Heat(level.getGameTime(), Math.min((int) heat, meltingPoint)));
        CastPieces.copyForging(piece, hot);
        int reheats = piece.getOrDefault(ModDataComponents.REHEATS.get(), 0);
        hot.set(ModDataComponents.REHEATS.get(), reheats + 1);
        if (reheats >= FurnaceConfig.FREE_REHEATS.get()) {
            int purity = hot.getOrDefault(ModDataComponents.PURITY.get(), 0);
            hot.set(ModDataComponents.PURITY.get(), Math.max(0, purity - FurnaceConfig.REHEAT_PURITY_LOSS.get()));
        }
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4F, 1.4F);
        out[0] = hot;
        return 0;
    }
}
