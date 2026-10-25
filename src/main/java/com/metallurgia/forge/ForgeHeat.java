package com.metallurgia.forge;

import com.metallurgia.config.FurnaceConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The heat the 3x3 forges give:
 * - the heating slab in the middle of 8 hearths: their average temperature (at most 3500 °C);
 * - the grill over 9 hearths: their average x1.1, less the higher it hangs (25% less per block above
 *   the first; 5 blocks up it gives nothing), at most 4000 °C.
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

    /** How many blocks above the 3x3 bed of hearths the grill hangs (1 = right on the embers), or 0 if there is none below. */
    public static int grillHeight(Level level, BlockPos grill) {
        for (int d = 1; d <= GRILL_RANGE; d++) {
            BlockPos below = grill.below(d);
            if (level.getBlockEntity(below) instanceof HearthBlockEntity) return isBed(level, below) ? d : 0;
            if (!level.getBlockState(below).isAir() && !level.getBlockState(below).is(net.minecraft.world.level.block.Blocks.IRON_CHAIN)) return 0;
        }
        return 0;
    }

    /** Heat at the grill. */
    public static float grill(Level level, BlockPos grill) {
        int d = grillHeight(level, grill);
        if (d == 0) return FurnaceConfig.AMBIENT_TEMPERATURE.get();
        BlockPos center = grill.below(d);
        float sum = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                sum += ((HearthBlockEntity) level.getBlockEntity(center.offset(dx, 0, dz))).temperature();
            }
        }
        float share = Math.max(0F, 1F - GRILL_LOSS_PER_BLOCK * (d - 1));
        float ambient = FurnaceConfig.AMBIENT_TEMPERATURE.get();
        return Math.min(GRILL_MAX, ambient + (sum / 9F * GRILL_SHARE - ambient) * share);
    }

    /** A 3x3 of hearths centered here. */
    public static boolean isBed(Level level, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!(level.getBlockEntity(center.offset(dx, 0, dz)) instanceof HearthBlockEntity)) return false;
            }
        }
        return true;
    }
}
