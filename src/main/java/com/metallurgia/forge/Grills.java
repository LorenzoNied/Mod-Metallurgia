package com.metallurgia.forge;

import com.metallurgia.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The grill hangs from a pulley (up to 8 blocks below it). Its chain is not made of blocks: it is drawn,
 * so the space between pulley and grill stays free. The crank linked to the pulley moves it: down one
 * block per turn (on screen it slides there smoothly) (until it rests just over the embers), up when sneaking (until it is right under the
 * pulley). Moving it carries what is on it. A lowered grill covers the bed, so it cannot come down onto a
 * bed whose middle holds a crucible.
 */
public final class Grills {
    public static final int MAX_DROP = 8;

    /** How far a point is from a line of sight (in blocks); {@code look} has length 1. */
    public static double offAim(net.minecraft.world.phys.Vec3 eye, net.minecraft.world.phys.Vec3 look, double x, double y, double z) {
        net.minecraft.world.phys.Vec3 to = new net.minecraft.world.phys.Vec3(x, y, z).subtract(eye);
        return to.subtract(look.scale(Math.max(0, to.dot(look)))).length();
    }

    /**
     * The grill with something on it that this line of sight crosses first, if any. Only the middle of a grill is a block, so
     * its corners cannot be hit like one: the place returned is inside the block, as the server wants a click to be.
     */
    public static net.minecraft.world.phys.@Nullable BlockHitResult pick(net.minecraft.world.level.Level level, net.minecraft.world.phys.Vec3 eye, net.minecraft.world.phys.Vec3 look, double reach) {
        net.minecraft.world.phys.Vec3 end = eye.add(look.scale(reach));
        net.minecraft.world.phys.BlockHitResult best = null;
        double nearest = Double.MAX_VALUE, side = GrillBlockEntity.HALF / 16.0;
        java.util.Set<Long> seen = new java.util.HashSet<>();
        for (double along = 0; along <= reach; along += 0.5) {
            BlockPos at = BlockPos.containing(eye.add(look.scale(along)));
            for (BlockPos pos : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 0, 1))) {
                if (!seen.add(pos.asLong()) || !(level.getBlockEntity(pos) instanceof GrillBlockEntity grill) || grill.isEmpty()) continue;
                double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;
                var crossed = new net.minecraft.world.phys.AABB(x - side, pos.getY(), z - side, x + side, pos.getY() + 0.75, z + side).clip(eye, end);
                if (crossed.isEmpty() || eye.distanceToSqr(crossed.get()) >= nearest) continue;
                nearest = eye.distanceToSqr(crossed.get());
                net.minecraft.world.phys.Vec3 hit = crossed.get();
                net.minecraft.world.phys.Vec3 inside = new net.minecraft.world.phys.Vec3(Math.clamp(hit.x, pos.getX(), pos.getX() + 1.0), Math.clamp(hit.y, pos.getY(), pos.getY() + 1.0), Math.clamp(hit.z, pos.getZ(), pos.getZ() + 1.0));
                best = new net.minecraft.world.phys.BlockHitResult(inside, Direction.UP, pos.immutable(), false);
            }
        }
        return best;
    }

    private Grills() {}

    /** Hangs a grill right under this pulley (its row across the player's view). Returns a message key if it cannot, else null. */
    public static @Nullable String hang(ServerLevel level, BlockPos pulley, Direction.Axis axis) {
        BlockPos below = pulley.below();
        if (grillBelow(level, pulley) != null) return "metallurgia.grill.already";
        if (!level.getBlockState(below).isAir()) return "metallurgia.grill.no_space";
        level.setBlockAndUpdate(below, ModBlocks.FORGE_GRILL.get().defaultBlockState().setValue(GrillBlock.AXIS, axis));
        if (level.getBlockEntity(below) instanceof GrillBlockEntity grill) grill.setPulley(pulley);
        level.playSound(null, pulley, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return null;
    }

    /** The grill hanging from this pulley (down through the air under it), or null. */
    public static @Nullable BlockPos grillBelow(Level level, BlockPos pulley) {
        for (int d = 1; d <= MAX_DROP; d++) {
            BlockPos pos = pulley.below(d);
            if (level.getBlockEntity(pos) instanceof GrillBlockEntity grill) return pulley.equals(grill.pulley()) ? pos : null;
            if (!level.getBlockState(pos).isAir()) return null;
        }
        return null;
    }

    /** Moves the grill of this pulley one block down (or up). Returns a message key if it cannot move, else null. */
    public static @Nullable String move(ServerLevel level, BlockPos pulley, boolean down) {
        BlockPos grill = grillBelow(level, pulley);
        if (grill == null) return "metallurgia.grill.none";
        BlockPos target = down ? grill.below() : grill.above();
        if (down) {
            if (pulley.getY() - target.getY() > MAX_DROP) return "metallurgia.grill.chain_end";
            if (!level.getBlockState(target).isAir()) return "metallurgia.grill.bottom";
            if (level.getBlockEntity(target.below()) instanceof HearthBlockEntity hearth && !hearth.master().crucible().isEmpty()) {
                return "metallurgia.grill.crucible_below";
            }
        } else if (target.equals(pulley)) {
            return "metallurgia.grill.top";
        } else if (!level.getBlockState(target).isAir()) {
            return "metallurgia.grill.blocked";
        }
        if (!(level.getBlockEntity(grill) instanceof GrillBlockEntity old)) return "metallurgia.grill.none";
        float drawnAt = old.slideOffset(level.getGameTime(), 0); // a turn while it still slides goes on from where it is
        GrillBlockEntity.Contents contents = old.take();
        BlockState state = level.getBlockState(grill);
        level.setBlockAndUpdate(target, state);
        level.setBlockAndUpdate(grill, Blocks.AIR.defaultBlockState());
        if (level.getBlockEntity(target) instanceof GrillBlockEntity moved) {
            moved.put(contents);
            moved.slideIn(down, drawnAt, level.getGameTime()); // the chain rattles until it stops (GrillBlockEntity)
        }
        level.playSound(null, pulley, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 1.0F, down ? 0.8F : 1.2F);
        return null;
    }
}
