package com.metallurgia.furnace;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.casting.FaucetBlock;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Checks whether the blocks around a controller form a valid 3x3 furnace:
 * <pre>
 *  body (1 to 3 layers): ring of 8 wall blocks, empty center   T T T
 *                        (the controller is one of them)       T . T
 *                                                              T T T
 *  base (bottom layer):  3x3 of wall blocks, with exactly one  T T T
 *                        firebox in the middle of one side     T T T
 *                                                              T F T
 * </pre>
 * The controller faces outwards, so the empty center is right behind it.
 * A wall block is any block with "metallurgia:furnace_wall" data; the furnace
 * level and temperature limit come from the weakest wall. Faucets attached to the body
 * walls are found too, so the controller knows where to pour.
 */
public final class FurnaceStructure {
    public static final int MAX_BODY_LAYERS = 3;

    /** What a check found. Either {@link #valid()} or it has an error message and position. */
    public record Result(@Nullable Component error, @Nullable BlockPos errorPos, boolean wallMissing,
                         List<BlockPos> interior, List<BlockPos> walls, @Nullable BlockPos firebox,
                         List<BlockPos> faucets, int level, int maxTemperature) {
        public boolean valid() {
            return error == null;
        }

        public int capacity() {
            return interior.size() * 1000;
        }

        public int itemSlots() {
            return interior.size() * 3;
        }

        static Result error(String key, @Nullable BlockPos pos, boolean wallMissing) {
            Component message = pos == null
                    ? Component.translatable("metallurgia.furnace.error." + key)
                    : Component.translatable("metallurgia.furnace.error." + key, pos.getX(), pos.getY(), pos.getZ());
            return new Result(message, pos, wallMissing, List.of(), List.of(), null, List.of(), 0, 0);
        }
    }

    /** Returned when part of the structure is in an unloaded chunk: keep the previous state. */
    public static final Result UNLOADED = new Result(Component.empty(), null, false, List.of(), List.of(), null, List.of(), 0, 0);

    public static Result check(Level level, BlockPos controller, Direction facing) {
        BlockPos center = controller.relative(facing.getOpposite());
        int[] minLevel = {Integer.MAX_VALUE};
        int[] minTemp = {Integer.MAX_VALUE};
        List<BlockPos> walls = new ArrayList<>();

        // 1. Find the base: the first layer below the controller whose center is filled.
        int baseY = Integer.MIN_VALUE;
        for (int dy = 1; dy <= MAX_BODY_LAYERS; dy++) {
            BlockPos c = center.below(dy);
            if (!level.isLoaded(c)) return UNLOADED;
            if (!level.getBlockState(c).isAir()) {
                baseY = c.getY();
                break;
            }
        }
        if (baseY == Integer.MIN_VALUE) {
            return Result.error("no_base", center.below(), false);
        }

        // 2. Body layers: from the base up, each with an empty center and a full ring.
        List<BlockPos> interior = new ArrayList<>();
        for (int y = baseY + 1; ; y++) {
            BlockPos c = new BlockPos(center.getX(), y, center.getZ());
            if (!level.isLoaded(c)) return UNLOADED;
            boolean mustExist = y <= controller.getY();
            if (!level.getBlockState(c).isAir()) {
                if (mustExist) return Result.error("interior", c, false);
                break; // something closes the top: the furnace ends below it
            }
            BlockPos missing = null;
            List<BlockPos> ring = new ArrayList<>();
            for (BlockPos p : ring(c)) {
                if (!level.isLoaded(p)) return UNLOADED;
                BlockState state = level.getBlockState(p);
                if (p.equals(controller) || state.is(ModBlocks.FURNACE_CONTROLLER.get())) {
                    continue; // controllers count as wall but do not limit the level
                }
                FurnaceWall wall = state.getData(ModDataMaps.FURNACE_WALL);
                if (wall == null) {
                    missing = p;
                    break;
                }
                minLevel[0] = Math.min(minLevel[0], wall.level());
                minTemp[0] = Math.min(minTemp[0], wall.maxTemperature());
                ring.add(p);
            }
            if (missing != null) {
                if (mustExist) return Result.error("wall", missing, true);
                break; // an incomplete layer above the controller is just not part of the furnace
            }
            interior.add(c);
            walls.addAll(ring);
            if (interior.size() > MAX_BODY_LAYERS) {
                return Result.error("too_tall", c, false);
            }
        }

        // 3. Base: center + ring are walls, except exactly one firebox in the middle of a side.
        BlockPos baseCenter = new BlockPos(center.getX(), baseY, center.getZ());
        BlockPos firebox = null;
        List<BlockPos> basePositions = new ArrayList<>(ring(baseCenter));
        basePositions.add(baseCenter);
        for (BlockPos p : basePositions) {
            if (!level.isLoaded(p)) return UNLOADED;
            BlockState state = level.getBlockState(p);
            if (state.is(ModBlocks.FIREBOX.get())) {
                boolean sideMiddle = p.getX() == baseCenter.getX() ^ p.getZ() == baseCenter.getZ();
                if (!sideMiddle) return Result.error("firebox_position", p, false);
                if (firebox != null) return Result.error("firebox_many", p, false);
                firebox = p;
                continue;
            }
            FurnaceWall wall = state.getData(ModDataMaps.FURNACE_WALL);
            if (wall == null) return Result.error("wall", p, true);
            minLevel[0] = Math.min(minLevel[0], wall.level());
            minTemp[0] = Math.min(minTemp[0], wall.maxTemperature());
            walls.add(p);
        }
        if (firebox == null) return Result.error("firebox_missing", baseCenter, false);

        // 4. Faucets: attached to the outside of a body wall (or the controller), pointing away from the furnace.
        List<BlockPos> faucets = new ArrayList<>();
        for (BlockPos c : interior) {
            for (BlockPos wall : ring(c)) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    BlockPos p = wall.relative(dir);
                    if (p.distManhattan(c) <= wall.distManhattan(c)) continue; // only outward
                    if (!level.isLoaded(p)) continue;
                    BlockState state = level.getBlockState(p);
                    if (state.is(ModBlocks.FAUCET.get()) && state.getValue(FaucetBlock.FACING) == dir && !faucets.contains(p)) {
                        faucets.add(p);
                    }
                }
            }
        }

        return new Result(null, null, false, List.copyOf(interior), List.copyOf(walls), firebox, List.copyOf(faucets), minLevel[0], minTemp[0]);
    }

    /** The 8 positions around a center on the same layer. */
    private static List<BlockPos> ring(BlockPos c) {
        List<BlockPos> ring = new ArrayList<>(8);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) ring.add(c.offset(dx, 0, dz));
            }
        }
        return ring;
    }

    private FurnaceStructure() {}
}
