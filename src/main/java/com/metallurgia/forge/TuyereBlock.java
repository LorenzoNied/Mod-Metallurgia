package com.metallurgia.forge;

import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The tuyere: a stone block with a pipe that takes the air of the bellows into the forge. Place it
 * against a forge hearth and the bellows against the tuyere: each pump goes to every hearth joined
 * to that one (the whole 3x3 forge, or a single hearth).
 */
public class TuyereBlock extends Block {
    /** The pipe's side (towards the forge when placed facing it). */
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    public TuyereBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    /** The hearths a tuyere blows into: the ones it touches and every hearth joined to them. */
    public static Set<HearthBlockEntity> hearths(Level level, BlockPos tuyere) {
        Set<HearthBlockEntity> found = new LinkedHashSet<>();
        for (Direction dir : Direction.values()) {
            if (level.getBlockEntity(tuyere.relative(dir)) instanceof HearthBlockEntity) {
                for (HearthBlockEntity hearth : HearthBlockEntity.connected(level, tuyere.relative(dir))) found.add(hearth.master()); // a bed breathes through its middle
            }
        }
        return found;
    }
}
