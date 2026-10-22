package com.metallurgia.furnace;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The furnace controller: placed in a wall of the furnace body, facing outwards.
 * Right-click checks the structure: if it is valid, the furnace screen opens;
 * if not, red particles mark the wrong block and a chat message explains what is missing.
 */
public class FurnaceControllerBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    public FurnaceControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FurnaceControllerBlockEntity(pos, state);
    }

    // The block entity only ticks on the server; the client just shows the screen.
    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null
                : createTickerHelper(type, ModBlockEntities.FURNACE_CONTROLLER.get(), FurnaceControllerBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof FurnaceControllerBlockEntity furnace) {
            FurnaceStructure.Result result = furnace.revalidate(serverLevel, state);
            if (result.valid()) {
                player.openMenu(furnace);
            } else if (result != FurnaceStructure.UNLOADED) {
                player.sendSystemMessage(result.error().copy().withStyle(ChatFormatting.RED));
                if (result.errorPos() != null) {
                    BlockPos p = result.errorPos();
                    serverLevel.sendParticles(new DustParticleOptions(0xFF2020, 1.5F),
                            p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 30, 0.35, 0.35, 0.35, 0.0);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
