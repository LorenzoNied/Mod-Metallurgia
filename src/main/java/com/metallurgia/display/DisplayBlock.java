package com.metallurgia.display;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A display block (see {@link DisplayType}).
 * - Right-click with any item: puts one in (the slot you aimed at).
 * - Right-click with an empty hand: takes it back.
 * - Sneak + right-click with an empty hand: turns the item (wall mount and pedestal).
 * The wall mount is placed against the side of a block; the others face the player.
 */
public class DisplayBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final DisplayType type;
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public DisplayBlock(Properties properties, DisplayType type) {
        super(properties);
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        for (Direction dir : Direction.Plane.HORIZONTAL) shapes.put(dir, rotate(type.northShape, dir));
    }

    public DisplayType type() {
        return type;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        if (type.onWall()) {
            Direction face = context.getClickedFace();
            if (face.getAxis().isVertical()) return null; // only on the side of a block
            return defaultBlockState().setValue(FACING, face);
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!type.onWall()) return true;
        BlockPos wall = pos.relative(state.getValue(FACING).getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, state.getValue(FACING));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DisplayBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof DisplayBlockEntity display)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (type.stacking() && !isIngot(stack)) return InteractionResult.TRY_WITH_EMPTY_HAND; // the shelf only takes ingots
        int slot = type.stacking() ? display.firstEmpty(type.slots) : slotAt(state, pos, hit.getLocation());
        if (slot < 0 || !display.item(slot).isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            display.setItem(slot, stack.copyWithCount(1));
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DisplayBlockEntity display)) return InteractionResult.PASS;
        int slot = type.stacking() ? display.lastFilled(type.slots) : slotAt(state, pos, hit.getLocation());
        if (player.isShiftKeyDown() && type.rotatable) {
            if (!level.isClientSide()) {
                display.turn();
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        if (slot < 0 || display.item(slot).isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            player.getInventory().placeItemBackInInventory(display.item(slot), Prediction.SERVER_ONLY);
            display.setItem(slot, ItemStack.EMPTY);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    /** The mod's ingots (the 3D ones) are the only items the ingot shelf takes. */
    public static boolean isIngot(ItemStack stack) {
        return com.metallurgia.registry.ModItems.INGOTS.values().stream().anyMatch(ingot -> stack.is(ingot.get()));
    }

    /** The slot under a point of the block (in world coordinates). */
    public int slotAt(BlockState state, BlockPos pos, Vec3 point) {
        double x = point.x - pos.getX(), y = point.y - pos.getY(), z = point.z - pos.getZ();
        // Turn the point so the block's front is -z, then the left of the front is x = 0.
        double lx = switch (state.getValue(FACING)) {
            case SOUTH -> 1 - x;
            case EAST -> z;
            case WEST -> 1 - z;
            default -> x;
        };
        return type.slotAt(lx, y);
    }

    /** Turns a north-facing shape to face the given direction. */
    private static VoxelShape rotate(VoxelShape shape, Direction to) {
        VoxelShape[] result = {Shapes.empty()};
        shape.forAllBoxes((x0, y0, z0, x1, y1, z1) -> {
            VoxelShape box = switch (to) {
                case SOUTH -> Shapes.box(1 - x1, y0, 1 - z1, 1 - x0, y1, 1 - z0);
                case EAST -> Shapes.box(1 - z1, y0, x0, 1 - z0, y1, x1);
                case WEST -> Shapes.box(z0, y0, 1 - x1, z1, y1, 1 - x0);
                default -> Shapes.box(x0, y0, z0, x1, y1, z1);
            };
            result[0] = Shapes.or(result[0], box);
        });
        return result[0];
    }
}
