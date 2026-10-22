package com.metallurgia.casting;

import java.util.Map;

import com.metallurgia.furnace.FurnaceControllerBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The faucet: placed against the outside of a furnace body wall, pointing away from it.
 * Right-click opens or closes it. While open, the furnace controller pours the selected
 * metal into the mold right below the faucet; a full mold closes it automatically.
 * Opening is refused (with a message) when something is wrong, so the player knows why.
 */
public class FaucetBlock extends Block {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    // Shape when pointing north: a small spout attached to the south face (the wall behind it).
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Block.box(5, 6, 8, 11, 11, 16));

    public FaucetBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    /** Placed by clicking the side of a wall: it points away from the clicked wall. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        Direction facing = face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            if (state.getValue(OPEN)) {
                setOpen(serverLevel, pos, state, false);
            } else {
                String problem = whyCannotPour(serverLevel, pos);
                if (problem == null) {
                    setOpen(serverLevel, pos, state, true);
                } else {
                    player.sendOverlayMessage(Component.translatable("metallurgia.faucet." + problem).withStyle(ChatFormatting.RED));
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    public static void setOpen(ServerLevel level, BlockPos pos, BlockState state, boolean open) {
        level.setBlockAndUpdate(pos, state.setValue(OPEN, open));
        level.playSound(null, pos, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 1.2F);
    }

    /** Returns a translation key suffix explaining the problem, or null if pouring can start. */
    public static String whyCannotPour(ServerLevel level, BlockPos faucet) {
        FurnaceControllerBlockEntity furnace = FurnaceControllerBlockEntity.findForFaucet(level, faucet);
        if (furnace == null) return "no_furnace";
        if (!(level.getBlockEntity(faucet.below()) instanceof CastingMoldBlockEntity mold)) return "no_mold";
        return furnace.whyCannotPourInto(level, mold);
    }
}
