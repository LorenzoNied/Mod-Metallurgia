package com.metallurgia.forge;

import com.metallurgia.config.FurnaceConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The heat the 3x3 forge gives through its grill:
 * - the grill over the middle of a 3x3 bed: the bed's heat x1.1 right over the embers, 40% of that one block
 *   higher, nothing above that; at most 4000 °C (a netherite bed: 5000 °C).
 * A forge that is not complete gives the ambient temperature.
 * In the Nether the air is hotter and every forge burns hotter, with higher limits (see {@link #netherHeat}).
 */
public final class ForgeHeat {
    public static final int GRILL_MAX = 4000, GRILL_RANGE = 5;
    public static final float GRILL_SHARE = 1.1F, GRILL_SECOND_BLOCK = 0.4F;

    private ForgeHeat() {}

    /** The Nether: the only place where the Nether metals melt. */
    public static boolean nether(Level level) {
        return level.dimension() == Level.NETHER;
    }

    /** The End: the only place where the End metals melt. */
    public static boolean end(Level level) {
        return level.dimension() == Level.END;
    }

    /** The temperature of the air here: hotter in the Nether. */
    public static int ambient(Level level) {
        return FurnaceConfig.AMBIENT_TEMPERATURE.get() + (nether(level) ? FurnaceConfig.NETHER_AMBIENT_BONUS.get() : 0);
    }

    /** How many times hotter a fire burns here, and how much higher its limits are (1 outside the Nether). */
    public static float netherHeat(Level level) {
        return nether(level) ? FurnaceConfig.NETHER_HEAT.get().floatValue() : 1F;
    }

    /** How many blocks above the middle of a 3x3 bed the grill hangs (1 = right on the embers), or 0 if there is none below. */
    public static int grillHeight(Level level, BlockPos grill) {
        for (int d = 1; d <= GRILL_RANGE; d++) {
            BlockPos below = grill.below(d);
            if (level.getBlockEntity(below) instanceof HearthBlockEntity hearth) return hearth.isBedCenter() ? d : 0;
            if (!level.getBlockState(below).isAir()) return 0;
        }
        return 0;
    }

    /** Heat at the grill. */
    public static float grill(Level level, BlockPos grill) {
        int d = grillHeight(level, grill);
        if (d == 0) return ambient(level);
        HearthBlockEntity hearth = (HearthBlockEntity) level.getBlockEntity(grill.below(d));
        float bed = hearth.temperature();
        float share = d == 1 ? 1F : d == 2 ? GRILL_SECOND_BLOCK : 0F;
        float ambient = ambient(level);
        return Math.min((hearth.isNetherite() ? FurnaceConfig.NETHERITE_GRILL_MAX.get() : GRILL_MAX) * netherHeat(level), ambient + (bed * GRILL_SHARE - ambient) * share);
    }

    /** How many times faster the fire under this grill works its crucibles (1 unless it is a netherite forge close enough to heat). */
    public static int meltSpeed(Level level, BlockPos grill) {
        int d = grillHeight(level, grill);
        return d >= 1 && d <= 2 && level.getBlockEntity(grill.below(d)) instanceof HearthBlockEntity hearth ? hearth.meltSpeed() : 1;
    }
}
