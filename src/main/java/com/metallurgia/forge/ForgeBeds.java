package com.metallurgia.forge;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Nine forge hearths in a 3x3 join into one forge bed: one stone rim around the nine, one floor, and
 * one pile of fuel heaped in the middle (up to 64 pieces). The center hearth burns the pile and holds the
 * crucible; the other eight only show its heat. Placing or breaking a hearth forms or undoes the beds
 * around it: forming moves the fuel of the eight into the center (what does not fit drops), undoing
 * leaves the center with what a lone hearth can hold.
 */
public final class ForgeBeds {
    private ForgeBeds() {}

    /** A hearth was placed or removed here: undoes the beds it broke and forms the ones it completed. */
    public static void update(ServerLevel level, BlockPos changed) {
        // Beds that lost a hearth (or that a new hearth cannot belong to) fall apart.
        for (BlockPos pos : BlockPos.betweenClosed(changed.offset(-2, 0, -2), changed.offset(2, 0, 2))) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof HearthBlock) || !state.getValue(HearthBlock.PART).formed()) continue;
            BedPart part = state.getValue(HearthBlock.PART);
            BlockPos center = pos.offset(-part.dx, 0, -part.dz);
            if (!complete(level, center)) undo(level, center);
        }
        // Then every 3x3 of free hearths nearby becomes a bed (in a fixed order, so a bigger field splits the same way each time).
        List<BlockPos> centers = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(changed.offset(-3, 0, -3), changed.offset(3, 0, 3))) centers.add(pos.immutable());
        centers.sort((a, b) -> a.getX() != b.getX() ? Integer.compare(a.getX(), b.getX()) : Integer.compare(a.getZ(), b.getZ()));
        for (BlockPos center : centers) {
            if (allFree(level, center)) form(level, center);
        }
    }

    /** The nine hearths of the bed centered here are all there and all belong to it. */
    public static boolean complete(ServerLevel level, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockState state = level.getBlockState(center.offset(dx, 0, dz));
                if (!(state.getBlock() instanceof HearthBlock) || state.getValue(HearthBlock.PART) != BedPart.at(dx, dz)) return false;
            }
        }
        return true;
    }

    private static boolean allFree(ServerLevel level, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockState state = level.getBlockState(center.offset(dx, 0, dz));
                if (!(state.getBlock() instanceof HearthBlock) || state.getValue(HearthBlock.PART).formed()) return false;
            }
        }
        return true;
    }

    private static void form(ServerLevel level, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                level.setBlock(pos, level.getBlockState(pos).setValue(HearthBlock.PART, BedPart.at(dx, dz)), Block.UPDATE_CLIENTS);
            }
        }
        if (!(level.getBlockEntity(center) instanceof HearthBlockEntity middle)) return;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if ((dx != 0 || dz != 0) && level.getBlockEntity(center.offset(dx, 0, dz)) instanceof HearthBlockEntity side) middle.absorb(level, side);
            }
        }
    }

    private static void undo(ServerLevel level, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof HearthBlock && state.getValue(HearthBlock.PART) == BedPart.at(dx, dz)) {
                    level.setBlock(pos, state.setValue(HearthBlock.PART, BedPart.SINGLE), Block.UPDATE_CLIENTS);
                }
            }
        }
        if (level.getBlockEntity(center) instanceof HearthBlockEntity middle) middle.leftAlone(level);
    }
}
