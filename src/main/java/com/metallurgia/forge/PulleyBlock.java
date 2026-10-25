package com.metallurgia.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The pulley: fixed under the ceiling over a 3x3 bed of hearths. The grill hangs from it on an iron
 * chain (up to 5 blocks down); the crank placed against one of its sides lowers and raises it.
 */
public class PulleyBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(3, 6, 3, 13, 16, 13);

    public PulleyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
