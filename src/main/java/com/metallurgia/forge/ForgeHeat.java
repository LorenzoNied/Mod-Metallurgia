package com.metallurgia.forge;

import com.metallurgia.config.FurnaceConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The heat the 3x3 forges give:
 * - the heating slab in the middle of 8 hearths: their average temperature (at most 3500 °C);
 * - the grill over the middle of a 3x3 bed: the bed's heat x1.1, less the higher it hangs (25% less per
 *   block above the first; 5 blocks up it gives nothing), at most 4000 °C.
 * A forge that is not complete gives the ambient temperature.
 */
public final class ForgeHeat {
    public static final int SLAB_MAX = 3500, GRILL_MAX = 4000, GRILL_RANGE = 5;
    public static final float GRILL_SHARE = 1.1F, GRILL_LOSS_PER_BLOCK = 0.25F;

    private ForgeHeat() {}

    /** Heat at a heating slab: the 8 hearths around it (sides and corners) all have to be there. */
    public static float slab(Level level, BlockPos slab) {
        float sum = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (!(level.getBlockEntity(slab.offset(dx, 0, dz)) instanceof HearthBlockEntity hearth)) return FurnaceConfig.AMBIENT_TEMPERATURE.get();
                sum += hearth.temperature();
            }
        }
        return Math.min(SLAB_MAX, sum / 8F);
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
        if (d == 0) return FurnaceConfig.AMBIENT_TEMPERATURE.get();
        float bed = ((HearthBlockEntity) level.getBlockEntity(grill.below(d))).temperature();
        float share = Math.max(0F, 1F - GRILL_LOSS_PER_BLOCK * (d - 1));
        float ambient = FurnaceConfig.AMBIENT_TEMPERATURE.get();
        return Math.min(GRILL_MAX, ambient + (bed * GRILL_SHARE - ambient) * share);
    }

    /** The middle of a formed 3x3 bed of hearths is here. */
    public static boolean isBed(Level level, BlockPos center) {
        return level.getBlockEntity(center) instanceof HearthBlockEntity hearth && hearth.isBedCenter();
    }
}
