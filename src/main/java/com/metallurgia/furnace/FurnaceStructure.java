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
 * Checks whether the blocks around a controller form a valid furnace, 3x3 or 5x5:
 * <pre>
 *  body (3x3: 1-3 layers, 5x5: 1-4 layers):     T T T        T T T T T
 *    a ring of wall blocks, hollow inside,      T . T        T . . . T
 *    the controller is one of the ring blocks   T T T        T . . . T   ...
 *  base (bottom layer): full square of walls with exactly one firebox
 *    on a side (not in a corner)
 * </pre>
 * The controller sits in the middle of a side and faces outwards. Behind it, a 3x3 furnace
 * has the opposite wall two blocks in; a 5x5 furnace is still hollow there, which is how the
 * size is told apart.
 *
 * A wall block is any block with "metallurgia:furnace_wall" data; the furnace level and
 * temperature limit come from the weakest wall. Faucets (on body walls) and bellows (on base
 * walls) attached to the outside are found too, and heating slabs on top of the highest ring or on the ground against the base.
 */
public final class FurnaceStructure {
    /** What a check found. Either {@link #valid()} or it has an error message and position. */
    public record Result(@Nullable Component error, @Nullable BlockPos errorPos, boolean wallMissing, int size,
                         List<BlockPos> interior, List<BlockPos> walls, @Nullable BlockPos firebox,
                         List<BlockPos> faucets, List<BlockPos> bellows, List<BlockPos> heatingSlabs, int level, int maxTemperature) {
        public boolean valid() {
            return error == null;
        }

        public int capacity() {
            return interior.size() * 1000;
        }

        /** 3 item slots per hollow block, at most {@link FurnaceControllerBlockEntity#MAX_SLOTS}. */
        public int itemSlots() {
            return Math.min(FurnaceControllerBlockEntity.MAX_SLOTS, interior.size() * 3);
        }

        static Result error(String key, @Nullable BlockPos pos, boolean wallMissing) {
            Component message = pos == null
                    ? Component.translatable("metallurgia.furnace.error." + key)
                    : Component.translatable("metallurgia.furnace.error." + key, pos.getX(), pos.getY(), pos.getZ());
            return new Result(message, pos, wallMissing, 0, List.of(), List.of(), null, List.of(), List.of(), List.of(), 0, 0);
        }
    }

    /** Returned when part of the structure is in an unloaded chunk: keep the previous state. */
    public static final Result UNLOADED = new Result(Component.empty(), null, false, 0, List.of(), List.of(), null, List.of(), List.of(), List.of(), 0, 0);

    public static int maxBodyLayers(int size) {
        return size == 5 ? 4 : 3;
    }

    public static Result check(Level level, BlockPos controller, Direction facing) {
        Direction in = facing.getOpposite();
        if (!level.isLoaded(controller.relative(in, 2))) return UNLOADED;
        int size = level.getBlockState(controller.relative(in, 2)).isAir() ? 5 : 3;
        int half = size / 2;
        BlockPos center = controller.relative(in, half);
        int maxLayers = maxBodyLayers(size);
        int[] minLevel = {Integer.MAX_VALUE};
        int[] minTemp = {Integer.MAX_VALUE};
        List<BlockPos> walls = new ArrayList<>();

        // 1. Find the base: the first layer below the controller whose center is filled.
        int baseY = Integer.MIN_VALUE;
        for (int dy = 1; dy <= maxLayers; dy++) {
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

        // 2. Body layers: from the base up, each hollow inside with a complete ring of walls.
        List<BlockPos> interior = new ArrayList<>();
        List<BlockPos> bodyWalls = new ArrayList<>();
        int layers = 0;
        for (int y = baseY + 1; ; y++) {
            BlockPos c = new BlockPos(center.getX(), y, center.getZ());
            boolean mustExist = y <= controller.getY();
            BlockPos blocked = null;
            List<BlockPos> layerInterior = square(c, half - 1);
            for (BlockPos p : layerInterior) {
                if (!level.isLoaded(p)) return UNLOADED;
                if (!level.getBlockState(p).isAir()) {
                    blocked = p;
                    break;
                }
            }
            if (blocked != null) {
                if (mustExist) return Result.error("interior", blocked, false);
                break; // something closes the top: the furnace ends below it
            }
            BlockPos missing = null;
            List<BlockPos> ring = new ArrayList<>();
            List<BlockPos> controllers = new ArrayList<>();
            for (BlockPos p : perimeter(c, half)) {
                if (!level.isLoaded(p)) return UNLOADED;
                BlockState state = level.getBlockState(p);
                if (p.equals(controller) || state.is(ModBlocks.FURNACE_CONTROLLER.get())) {
                    controllers.add(p);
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
            if (++layers > maxLayers) {
                return Result.error(size == 5 ? "too_tall_5" : "too_tall", c, false);
            }
            interior.addAll(layerInterior);
            walls.addAll(ring);
            bodyWalls.addAll(ring);
            bodyWalls.addAll(controllers);
        }

        // 3. Base: the full square is walls, except exactly one firebox on a side (not a corner).
        BlockPos baseCenter = new BlockPos(center.getX(), baseY, center.getZ());
        BlockPos firebox = null;
        List<BlockPos> baseEdge = new ArrayList<>();
        for (BlockPos p : square(baseCenter, half)) {
            if (!level.isLoaded(p)) return UNLOADED;
            boolean onEdge = Math.abs(p.getX() - baseCenter.getX()) == half || Math.abs(p.getZ() - baseCenter.getZ()) == half;
            BlockState state = level.getBlockState(p);
            if (state.is(ModBlocks.FIREBOX.get())) {
                int dx = Math.abs(p.getX() - baseCenter.getX()), dz = Math.abs(p.getZ() - baseCenter.getZ());
                boolean side = (dx == half) != (dz == half); // on an edge, but not on two edges (a corner)
                if (!side) return Result.error("firebox_position", p, false);
                if (firebox != null) return Result.error("firebox_many", p, false);
                firebox = p;
                baseEdge.add(p);
                continue;
            }
            FurnaceWall wall = state.getData(ModDataMaps.FURNACE_WALL);
            if (wall == null) return Result.error("wall", p, true);
            minLevel[0] = Math.min(minLevel[0], wall.level());
            minTemp[0] = Math.min(minTemp[0], wall.maxTemperature());
            walls.add(p);
            if (onEdge) baseEdge.add(p);
        }
        if (firebox == null) return Result.error("firebox_missing", baseCenter, false);

        // 4. Attachments on the outside: faucets on body walls (pointing away), bellows on base walls.
        List<BlockPos> faucets = new ArrayList<>();
        for (BlockPos wall : bodyWalls) {
            for (Direction dir : outward(wall, new BlockPos(center.getX(), wall.getY(), center.getZ()))) {
                BlockPos p = wall.relative(dir);
                if (!level.isLoaded(p)) continue;
                BlockState state = level.getBlockState(p);
                if (state.is(ModBlocks.FAUCET.get()) && state.getValue(FaucetBlock.FACING) == dir && !faucets.contains(p)) {
                    faucets.add(p);
                }
            }
        }
        List<BlockPos> bellows = new ArrayList<>();
        for (BlockPos wall : baseEdge) {
            for (Direction dir : outward(wall, baseCenter)) {
                BlockPos p = wall.relative(dir);
                if (!level.isLoaded(p)) continue;
                if (level.getBlockState(p).getBlock() instanceof BellowsBlock && !bellows.contains(p)) {
                    bellows.add(p);
                }
            }
        }

        // Heating slabs lie on top of the highest ring of walls.
        int topY = bodyWalls.stream().mapToInt(BlockPos::getY).max().orElse(Integer.MIN_VALUE);
        List<BlockPos> heatingSlabs = new ArrayList<>();
        for (BlockPos wall : bodyWalls) {
            BlockPos p = wall.above();
            if (wall.getY() == topY && level.isLoaded(p) && level.getBlockState(p).is(ModBlocks.HEATING_SLAB.get())) heatingSlabs.add(p);
        }
        // ...or on the ground, against the outside of the base (next to the firebox, like the bellows).
        for (BlockPos wall : baseEdge) {
            for (Direction dir : outward(wall, baseCenter)) {
                BlockPos p = wall.relative(dir);
                if (level.isLoaded(p) && level.getBlockState(p).is(ModBlocks.HEATING_SLAB.get()) && !heatingSlabs.contains(p)) heatingSlabs.add(p);
            }
        }

        return new Result(null, null, false, size, List.copyOf(interior), List.copyOf(walls), firebox,
                List.copyOf(faucets), List.copyOf(bellows), List.copyOf(heatingSlabs), minLevel[0], minTemp[0]);
    }

    /** Horizontal directions that point away from the center (1 for a side block, 2 for a corner). */
    private static List<Direction> outward(BlockPos wall, BlockPos center) {
        List<Direction> dirs = new ArrayList<>(2);
        int dx = wall.getX() - center.getX(), dz = wall.getZ() - center.getZ();
        int half = Math.max(Math.abs(dx), Math.abs(dz));
        if (dx == half) dirs.add(Direction.EAST);
        if (dx == -half) dirs.add(Direction.WEST);
        if (dz == half) dirs.add(Direction.SOUTH);
        if (dz == -half) dirs.add(Direction.NORTH);
        return dirs;
    }

    /** All positions of a (2r+1)x(2r+1) square on one layer (r = 0 is just the center). */
    private static List<BlockPos> square(BlockPos c, int r) {
        List<BlockPos> list = new ArrayList<>();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                list.add(c.offset(dx, 0, dz));
            }
        }
        return list;
    }

    /** The border of a (2r+1)x(2r+1) square. */
    private static List<BlockPos> perimeter(BlockPos c, int r) {
        List<BlockPos> list = new ArrayList<>();
        for (BlockPos p : square(c, r)) {
            if (Math.abs(p.getX() - c.getX()) == r || Math.abs(p.getZ() - c.getZ()) == r) list.add(p);
        }
        return list;
    }

    private FurnaceStructure() {}
}
