package com.metallurgia.display;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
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
    public static final EnumProperty<DisplayPart> PART = EnumProperty.create("rack_part", DisplayPart.class);
    public static final BooleanProperty LINKED = BooleanProperty.create("linked");
    private static final VoxelShape OAK_BAY = Shapes.or(Block.box(0, 0, 6.5, 16, 3.08, 16),
            Block.box(0, 3, 12, 16, 16, 16));
    private final DisplayType type;
    private final boolean wideOak;
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public DisplayBlock(Properties properties, DisplayType type) {
        this(properties, type, false);
    }

    public DisplayBlock(Properties properties, DisplayType type, boolean wideOak) {
        super(properties);
        this.type = type;
        this.wideOak = wideOak;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(PART, DisplayPart.CENTER).setValue(LINKED, false));
        for (Direction dir : Direction.Plane.HORIZONTAL) shapes.put(dir, rotate(wideOak ? OAK_BAY : type.northShape, dir));
    }

    public DisplayType type() {
        return type;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, LINKED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        if (type.onWall()) {
            Direction face = context.getClickedFace();
            if (face.getAxis().isVertical()) return null; // only on the side of a block
            return defaultBlockState().setValue(FACING, face);
        }
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        if (wideOak && !hasBaySpace(context.getLevel(), context.getClickedPos(), state)) return null;
        return state;
    }

    public boolean wideOak() { return wideOak; }

    private static BlockPos bay(BlockPos pos, BlockState state, int offset) {
        return pos.relative(state.getValue(FACING).getClockWise(), offset);
    }

    private static BlockPos center(BlockPos pos, BlockState state) {
        return bay(pos, state, -state.getValue(PART).offset);
    }

    private boolean matches(BlockState other, BlockState state, DisplayPart part) {
        return other.is(this) && other.getValue(PART) == part && other.getValue(FACING) == state.getValue(FACING);
    }

    private boolean hasBaySpace(Level level, BlockPos pos, BlockState state) {
        for (DisplayPart part : new DisplayPart[]{DisplayPart.LEFT, DisplayPart.RIGHT}) {
            BlockPos neighbor = bay(pos, state, part.offset);
            if (!level.getWorldBorder().isWithinBounds(neighbor) || !level.hasChunkAt(neighbor)) return false;
            BlockState there = level.getBlockState(neighbor);
            if (!matches(there, state, part) && (!there.canBeReplaced() || !there.getFluidState().isEmpty()
                    || there.hasBlockEntity())) return false;
        }
        return true;
    }

    /** An old rack is expanded on its first interaction, provided both sides are clear. */
    private void linkBays(Level level, BlockPos pos, BlockState state) {
        if (!wideOak || level.isClientSide() || state.getValue(LINKED) || !hasBaySpace(level, pos, state)) return;
        BlockState linked = state.setValue(LINKED, true);
        // Suppress shape checks during assembly, then publish a complete rack to the neighbors.
        int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        for (DisplayPart part : new DisplayPart[]{DisplayPart.LEFT, DisplayPart.RIGHT})
            level.setBlock(bay(pos, state, part.offset), linked.setValue(PART, part), flags);
        level.setBlock(pos, linked, Block.UPDATE_ALL);
        level.updateNeighborsAt(bay(pos, state, -1), this);
        level.updateNeighborsAt(bay(pos, state, 1), this);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        linkBays(level, pos, state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighbor, RandomSource random) {
        if (wideOak && state.getValue(LINKED)) {
            Direction right = state.getValue(FACING).getClockWise();
            DisplayPart part = state.getValue(PART);
            if (part == DisplayPart.CENTER) {
                DisplayPart expected = direction == right ? DisplayPart.RIGHT :
                        direction == right.getOpposite() ? DisplayPart.LEFT : null;
                if (expected != null && !matches(neighbor, state, expected)) return Blocks.AIR.defaultBlockState();
            } else if (direction == (part == DisplayPart.LEFT ? right : right.getOpposite())
                    && !matches(neighbor, state, DisplayPart.CENTER)) return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return wideOak && state.getValue(PART) != DisplayPart.CENTER ? List.of() : super.getDrops(state, params);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (wideOak && state.getValue(PART) != DisplayPart.CENTER && !level.isClientSide() && player.isCreative()) {
            BlockPos anchor = center(pos, state);
            if (matches(level.getBlockState(anchor), state, DisplayPart.CENTER))
                level.setBlock(anchor, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        }
        return super.playerWillDestroy(level, pos, state, player);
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
        return wideOak && state.getValue(PART) != DisplayPart.CENTER ? null : new DisplayBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (wideOak && state.getValue(PART) != DisplayPart.CENTER) {
            BlockPos anchor = center(pos, state);
            BlockState master = level.getBlockState(anchor);
            return matches(master, state, DisplayPart.CENTER) ? useItemOn(stack, master, level, anchor, player, hand, hit) : InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        linkBays(level, pos, state);
        if (wideOak && !level.getBlockState(pos).getValue(LINKED) && slotAt(state, pos, hit.getLocation()) != 1)
            return InteractionResult.TRY_WITH_EMPTY_HAND;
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
        if (wideOak && state.getValue(PART) != DisplayPart.CENTER) {
            BlockPos anchor = center(pos, state);
            BlockState master = level.getBlockState(anchor);
            return matches(master, state, DisplayPart.CENTER) ? useWithoutItem(master, level, anchor, player, hit) : InteractionResult.PASS;
        }
        linkBays(level, pos, state);
        if (!(level.getBlockEntity(pos) instanceof DisplayBlockEntity display)) return InteractionResult.PASS;
        int slot = type.stacking() ? display.lastFilled(type.slots) : slotAt(state, pos, hit.getLocation());
        if (player.isShiftKeyDown() && type.rotatable) {
            if (!level.isClientSide()) {
                display.turn();
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        // Keep the former fourth item's data and let players retrieve it after upgrading.
        if (wideOak && player.isShiftKeyDown()) {
            if (!display.item(3).isEmpty()) slot = 3;
            else if (!level.getBlockState(pos).getValue(LINKED) && display.item(slot).isEmpty())
                slot = display.lastFilled(3);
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
        return ModItems.INGOTS.values().stream().anyMatch(ingot -> stack.is(ingot.get()));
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
        return wideOak ? Math.max(0, Math.min(2, (int)Math.floor(lx + 1))) : type.slotAt(lx, y);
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
