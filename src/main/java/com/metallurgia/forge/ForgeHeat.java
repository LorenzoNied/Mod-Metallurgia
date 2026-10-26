package com.metallurgia.forge;

import com.metallurgia.config.FurnaceConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The heat the 3x3 forge gives through its grill:
 * - the grill over the middle of a 3x3 bed: the bed's heat x1.1, less the higher it hangs (25% less per
 *   block above the first; 5 blocks up it gives nothing), at most 4000 °C.
 * A forge that is not complete gives the ambient temperature.
 */
public final class ForgeHeat {
    public static final int GRILL_MAX = 4000, GRILL_RANGE = 5;
    public static final float GRILL_SHARE = 1.1F, GRILL_LOSS_PER_BLOCK = 0.25F;

    private ForgeHeat() {}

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
