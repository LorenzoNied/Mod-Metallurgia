package com.metallurgia.forge;

import com.metallurgia.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The crank of the grill: placed against a side of the pulley. Each click turns it and lowers the
 * grill one block (towards the embers: hotter); sneaking + click raises it one block (cooler).
 */
public class CrankBlock extends Block {
    /** Points away from the pulley it is fixed to. */
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(4, 4, 4, 12, 12, 12);

    public CrankBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return defaultBlockState().setValue(FACING, face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** The pulley it turns: the one it is fixed to, or any pulley beside it. */
    public static @Nullable BlockPos pulley(Level level, BlockPos crank, BlockState state) {
        BlockPos behind = crank.relative(state.getValue(FACING).getOpposite());
        if (level.getBlockState(behind).is(ModBlocks.FORGE_PULLEY.get())) return behind;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(crank.relative(dir)).is(ModBlocks.FORGE_PULLEY.get())) return crank.relative(dir);
        }
        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            BlockPos pulley = pulley(level, pos, state);
            String problem = pulley == null ? "metallurgia.crank.no_pulley" : Grills.move(server, pulley, !player.isSecondaryUseActive());
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.8F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            if (problem != null) ForgeInteractions.tell(player, problem);
        }
        return InteractionResult.SUCCESS;
    }
}
