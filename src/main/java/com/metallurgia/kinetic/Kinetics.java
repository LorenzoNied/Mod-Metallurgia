package com.metallurgia.kinetic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.metallurgia.kinetic.KineticBlock.Kind;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rotational power, like the Create mod. Every half second the parts connected together form a
 * network: its generators (water wheels, windmills) give a speed in RPM and a capacity in stress
 * units (SU); every machine uses "impact x RPM" SU. If the machines need more than the generators
 * give, the network is overstressed and stops.
 *
 * Connections: shafts, cogwheels, clutches and wheels pass rotation along their axis; a gearbox on
 * all 6 sides; two cogwheels side by side on the same axis mesh (turning the other way); a large
 * cogwheel meshes with a small one on its diagonal (the small one turns twice as fast). A locked
 * clutch passes nothing. Machines ({@link KineticMachine}: bellows, blower, crusher, mechanical hammer) take it from their sides.
 */
public final class Kinetics {
    /** Water wheel: 16 RPM; each water block in the 8 around it adds 64 SU. */
    public static final float WATER_WHEEL_SPEED = 16;
    public static final int WATER_WHEEL_CAPACITY_PER_WATER = 64;
    /** Windmill: 512 SU; faster the higher it is (4 RPM at sea level, up to 24), x1.5 in rain. */
    public static final int WINDMILL_CAPACITY = 512;

    private static final Map<ResourceKey<Level>, Set<BlockPos>> LOADED = new HashMap<>();
    /** Machines powered after the last solve (to switch off the ones no longer reached). */
    private static final Map<ResourceKey<Level>, Set<BlockPos>> POWERED = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<BlockPos, Float>> MACHINE_SPEEDS = new HashMap<>();

    private Kinetics() {}

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % 10 == 0) solve(level);
        });
    }

    static void mark(ServerLevel level, BlockPos pos) {
        LOADED.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(pos.immutable());
    }

    /** SU used per RPM by a machine block, or 0 if it is not a machine. */
    public static int impact(BlockState state) {
        return state.getBlock() instanceof KineticMachine machine ? machine.impact(state) : 0;
    }

    /** The speed (RPM, always positive) a machine is driven at now, 0 if it is not. */
    public static float machineSpeed(Level level, BlockPos pos) {
        Map<BlockPos, Float> speeds = MACHINE_SPEEDS.get(level.dimension());
        return speeds == null ? 0 : speeds.getOrDefault(pos, 0F);
    }

    /** Solves every network in this level (also called by the game tests). */
    public static void solve(ServerLevel level) {
        Set<BlockPos> parts = LOADED.remove(level.dimension());
        Set<BlockPos> wasPowered = POWERED.getOrDefault(level.dimension(), Set.of());
        Set<BlockPos> powered = new HashSet<>();
        Map<BlockPos, Float> machineSpeeds = new HashMap<>();
        MACHINE_SPEEDS.put(level.dimension(), machineSpeeds);
        if (parts != null) {
            Set<BlockPos> done = new HashSet<>();
            for (BlockPos start : parts) {
                if (done.contains(start) || !(level.getBlockState(start).getBlock() instanceof KineticBlock)) continue;
                solveNetwork(level, start, done, powered);
            }
        }
        for (BlockPos p : wasPowered) if (!powered.contains(p)) setMachine(level, p, false);
        POWERED.put(level.dimension(), powered);
    }

    private record Link(BlockPos to, float ratio) {}

    private static void solveNetwork(ServerLevel level, BlockPos start, Set<BlockPos> done, Set<BlockPos> powered) {
        // 1. Find the network and its links.
        Map<BlockPos, List<Link>> links = new LinkedHashMap<>();
        List<BlockPos> machines = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(List.of(start));
        done.add(start);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            List<Link> out = links(level, pos);
            links.put(pos, out);
            for (Link link : out) {
                if (!done.add(link.to)) continue;
                if (level.getBlockState(link.to).getBlock() instanceof KineticBlock) queue.add(link.to);
                else machines.add(link.to);
            }
        }
        // 2. Generators: the fastest one sets the speed; capacities add up.
        BlockPos source = null;
        float sourceSpeed = 0;
        int capacity = 0;
        for (BlockPos pos : links.keySet()) {
            float[] gen = generator(level, pos);
            if (gen == null) continue;
            capacity += (int) gen[1];
            if (gen[0] > sourceSpeed) {
                sourceSpeed = gen[0];
                source = pos;
            }
        }
        // 3. Speeds from the source through the links.
        Map<BlockPos, Float> speeds = new HashMap<>();
        if (source != null) {
            speeds.put(source, sourceSpeed);
            ArrayDeque<BlockPos> walk = new ArrayDeque<>(List.of(source));
            while (!walk.isEmpty()) {
                BlockPos pos = walk.poll();
                List<Link> out = links.get(pos);
                if (out == null) continue; // a machine
                for (Link link : out) {
                    if (speeds.containsKey(link.to)) continue;
                    speeds.put(link.to, speeds.get(pos) * link.ratio);
                    walk.add(link.to);
                }
            }
        }
        // 4. Load: every machine reached.
        int stress = 0;
        for (BlockPos machine : machines) stress += impact(level.getBlockState(machine)) * Math.abs(speeds.getOrDefault(machine, 0F));
        boolean overstressed = stress > capacity;
        for (BlockPos pos : links.keySet()) {
            if (level.getBlockEntity(pos) instanceof KineticBlockEntity kinetic) {
                kinetic.setNetwork(overstressed ? 0 : speeds.getOrDefault(pos, 0F), stress, capacity, overstressed);
            }
        }
        for (BlockPos machine : machines) {
            boolean on = !overstressed && speeds.getOrDefault(machine, 0F) != 0;
            setMachine(level, machine, on);
            if (on) {
                powered.add(machine);
                MACHINE_SPEEDS.get(level.dimension()).put(machine.immutable(), Math.abs(speeds.get(machine)));
            }
        }
    }

    private static void setMachine(ServerLevel level, BlockPos pos, boolean on) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof KineticMachine machine) machine.setDriven(level, pos, state, on);
    }

    /** The faces of a part that pass rotation. */
    public static List<Direction> faces(BlockState state) {
        if (!(state.getBlock() instanceof KineticBlock block)) return List.of();
        if (block.kind() == Kind.GEARBOX) return List.of(Direction.values());
        if (block.kind() == Kind.CLUTCH && state.getValue(KineticBlock.LOCKED)) return List.of();
        Direction.Axis axis = state.getValue(KineticBlock.AXIS);
        return List.of(Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE), Direction.fromAxisAndDirection(axis, Direction.AxisDirection.NEGATIVE));
    }

    /** Where rotation goes from this part, and the speed ratio (negative = the other way). */
    static List<Link> links(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        List<Link> out = new ArrayList<>();
        for (Direction face : faces(state)) {
            BlockPos next = pos.relative(face);
            BlockState other = level.getBlockState(next);
            if (faces(other).contains(face.getOpposite())) out.add(new Link(next, 1));
            else if (impact(other) > 0 && ((KineticMachine) other.getBlock()).acceptsFrom(other, face.getOpposite())) out.add(new Link(next, 1));
        }
        if (state.getBlock() instanceof KineticBlock block && (block.kind() == Kind.COGWHEEL || block.kind() == Kind.LARGE_COGWHEEL)) {
            Direction.Axis axis = state.getValue(KineticBlock.AXIS);
            boolean large = block.kind() == Kind.LARGE_COGWHEEL;
            List<Direction> around = new ArrayList<>();
            for (Direction d : Direction.values()) if (d.getAxis() != axis) around.add(d);
            if (!large) { // small next to small
                for (Direction d : around) {
                    if (cog(level.getBlockState(pos.relative(d)), axis) == Kind.COGWHEEL) out.add(new Link(pos.relative(d), -1));
                }
            }
            for (Direction a : around) for (Direction b : around) { // diagonals: large with small
                if (a.getAxis() == b.getAxis() || a.ordinal() > b.ordinal()) continue;
                BlockPos diagonal = pos.relative(a).relative(b);
                Kind other = cog(level.getBlockState(diagonal), axis);
                if (large && other == Kind.COGWHEEL) out.add(new Link(diagonal, -2));
                if (!large && other == Kind.LARGE_COGWHEEL) out.add(new Link(diagonal, -0.5F));
            }
        }
        return out;
    }

    private static Kind cog(BlockState state, Direction.Axis axis) {
        if (state.getBlock() instanceof KineticBlock block && state.getValue(KineticBlock.AXIS) == axis
                && (block.kind() == Kind.COGWHEEL || block.kind() == Kind.LARGE_COGWHEEL)) return block.kind();
        return null;
    }

    /** {speed, capacity} if this part makes rotation now, else null. */
    public static float[] generator(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof KineticBlock block)) return null;
        Direction.Axis axis = state.getValue(KineticBlock.AXIS);
        if (block.kind() == Kind.WATER_WHEEL) {
            int water = 0;
            for (BlockPos p : ring(pos, axis, 1)) if (level.getFluidState(p).is(FluidTags.WATER)) water++;
            return water == 0 ? null : new float[]{WATER_WHEEL_SPEED, water * WATER_WHEEL_CAPACITY_PER_WATER};
        }
        if (block.kind() == Kind.WINDMILL) {
            for (BlockPos p : ring(pos, axis, 1)) if (!level.getBlockState(p).isAir()) return null; // the sails need room
            if (!level.canSeeSky(pos.above())) return null;
            float speed = Math.max(4, Math.min(24, 4 + (pos.getY() - 63) / 5F));
            if (level.isRaining()) speed *= 1.5F;
            return new float[]{speed, WINDMILL_CAPACITY};
        }
        return null;
    }

    /** The blocks around pos in the plane across the axis, out to this radius (the wheel or sails). */
    static List<BlockPos> ring(BlockPos pos, Direction.Axis axis, int radius) {
        List<BlockPos> out = new ArrayList<>();
        for (int a = -radius; a <= radius; a++) for (int b = -radius; b <= radius; b++) {
            if (a == 0 && b == 0) continue;
            out.add(switch (axis) {
                case X -> pos.offset(0, a, b);
                case Y -> pos.offset(a, 0, b);
                case Z -> pos.offset(a, b, 0);
            });
        }
        return out;
    }
}
