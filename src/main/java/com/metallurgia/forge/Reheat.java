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
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

/**
 * Reheating a cast piece in the forge (on the embers of a hearth or bed, or on the grill): when the piece is below
 * its working temperature and the forge is above it, it becomes hot again after a few seconds
 * (reheatTicks). It stays hot while it lies in the fire and starts to cool the moment it leaves. On a fire too cool to
 * reheat it, a piece cools only down to the fire's own heat and is kept there: each piece keeps its own temperature.
 * A piece the fire holds carries its heat a little ahead in time (HOLD_AHEAD), so that the players, who are sent it now
 * and then, see it stay as hot as it is; {@link #offFire} sets the clock back to now when it leaves the fire.
 * Purity and forging progress are kept; past freeReheats each reheat costs a little purity, but there is no limit.
 */
public final class Reheat {
    /** How often (ticks) a held piece is sent to the players again. */
    private static final int RESEND = 40;
    /**
     * How far ahead (ticks) a held piece's heat is set: a little longer than the time between two updates sent to the
     * players, and no more, so that a piece that leaves the fire without {@link #offFire} keeps its heat only that long.
     */
    public static final int HOLD_AHEAD = RESEND + 10;

    private Reheat() {}

    /** A piece leaving the fire (taken, dropped): it starts to cool now, its held heat no longer ahead in time. */
    public static ItemStack offFire(ItemStack piece, @Nullable Level level) {
        Heat heat = piece.get(ModDataComponents.HEAT.get());
        if (level != null && heat != null && heat.castTime() > level.getGameTime()) {
            piece.set(ModDataComponents.HEAT.get(), new Heat(level.getGameTime(), heat.startTemperature()));
        }
        return piece;
    }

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
            hold(level, piece, temperature, out);
            return 0;
        }
        if (current != null && temperature <= heat) {
            // The fire does not let it cool below its own heat: it keeps the temperature it has (it only cools in the open air).
            hold(level, piece, temperature, out);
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

    /** Keeps the piece at this temperature, its heat set a little ahead; sent to the players again now and then. */
    private static void hold(ServerLevel level, ItemStack piece, int temperature, ItemStack[] out) {
        Heat before = piece.get(ModDataComponents.HEAT.get());
        piece.set(ModDataComponents.HEAT.get(), new Heat(level.getGameTime() + HOLD_AHEAD, temperature));
        // Sent when it starts being held (its heat was not ahead yet), then now and then, so the players never see it cool on the fire.
        if (before == null || before.castTime() <= level.getGameTime() || level.getGameTime() % RESEND == 0) out[0] = piece;
    }
}
