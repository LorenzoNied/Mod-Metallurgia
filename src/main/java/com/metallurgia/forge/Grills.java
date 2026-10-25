package com.metallurgia.forge;

import com.metallurgia.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The grill hangs from a pulley on an iron chain (up to 5 blocks below it). The crank next to the
 * pulley moves it: down one block per click (until it rests just over the embers), up when sneaking
 * (until it reaches the pulley). Moving it carries what is on it.
 */
public final class Grills {
    public static final int MAX_DROP = 5;

    private Grills() {}

    /** A grill was placed: if a pulley is above it (up to 5 blocks, only air or chain between), the chain is hung. */
    public static void hang(Level level, BlockPos grill) {
        for (int d = 1; d <= MAX_DROP; d++) {
            BlockPos above = grill.above(d);
            BlockState state = level.getBlockState(above);
            if (state.is(ModBlocks.FORGE_PULLEY.get())) {
                for (int i = 1; i < d; i++) {
                    if (level.getBlockState(grill.above(i)).isAir()) level.setBlockAndUpdate(grill.above(i), Blocks.IRON_CHAIN.defaultBlockState());
                }
                level.playSound(null, grill, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                return;
            }
            if (!state.isAir() && !state.is(Blocks.IRON_CHAIN)) return;
        }
    }

    /** The grill hanging from this pulley (down its chain), or null. */
    public static @Nullable BlockPos grillBelow(Level level, BlockPos pulley) {
        for (int d = 1; d <= MAX_DROP; d++) {
            BlockState state = level.getBlockState(pulley.below(d));
            if (state.is(ModBlocks.FORGE_GRILL.get())) return pulley.below(d);
            if (!state.is(Blocks.IRON_CHAIN)) return null;
        }
        return null;
    }

    /** Moves the grill of this pulley one block down (or up). Returns a message key if it cannot move, else null. */
    public static @Nullable String move(ServerLevel level, BlockPos pulley, boolean down) {
        BlockPos grill = grillBelow(level, pulley);
        if (grill == null) return "metallurgia.grill.none";
        BlockPos target = down ? grill.below() : grill.above();
        if (down) {
            if (grill.getY() - pulley.getY() <= -MAX_DROP) return "metallurgia.grill.chain_end";
            if (!level.getBlockState(target).isAir()) return "metallurgia.grill.bottom";
        } else if (target.equals(pulley)) {
            return "metallurgia.grill.top";
        }
        if (!(level.getBlockEntity(grill) instanceof GrillBlockEntity old)) return "metallurgia.grill.none";
        GrillBlockEntity.Contents contents = old.take();
        BlockState state = level.getBlockState(grill);
        level.setBlockAndUpdate(target, state);
        level.setBlockAndUpdate(grill, down ? Blocks.IRON_CHAIN.defaultBlockState() : Blocks.AIR.defaultBlockState());
        if (level.getBlockEntity(target) instanceof GrillBlockEntity moved) moved.put(contents);
        level.playSound(null, target, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 1.0F, down ? 0.8F : 1.2F);
        return null;
    }
}
