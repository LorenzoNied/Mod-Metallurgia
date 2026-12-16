package com.metallurgia.forge;

import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The forge grill: an iron grate a block and two thirds wide that hangs from a pulley over a 3x3 bed.
 * It is only placed by clicking a pulley with it (it hangs right under it, already on its chain); the
 * crank linked to the pulley lowers it towards the embers (hotter) or raises it (cooler). The chain is
 * not a block: it is drawn from the pulley down to a ring, and from the ring to the four corners.
 * It holds up to 4 crucibles of any size and 4 cast pieces, laid out by how many there are (GrillBlockEntity);
 * AXIS turns it to the player who hung it. A click takes what the player is looking at.
 */
public class GrillBlock extends BaseEntityBlock {
    /** How the grill is turned (to face the player who hung it). */
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    /** How hot it glows ({@link HeatColor#step}), set by the grill entity: a glowing grill gives light. */
    public static final IntegerProperty HEAT =
            IntegerProperty.create("heat", 0, 6);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);
    private static final int[] LIGHT = {0, 4, 6, 8, 10, 12, 13};

    public GrillBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(HEAT, 0));
    }

    public static int light(BlockState state) {
        return LIGHT[state.getValue(HEAT)];
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, HEAT);
    }

    /** Not placed like a block: it has to be hung on a pulley (click the pulley with it). */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getPlayer() != null) ForgeInteractions.tell(context.getPlayer(), "metallurgia.grill.need_pulley");
        return null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Drawn by GrillRenderer, so it can slide along its chain. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrillBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.FORGE_GRILL.get(), GrillBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        return interact(grill, stack, level, player, hand);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) return InteractionResult.PASS;
        InteractionResult result = takeFrom(grill, level, player);
        if (result != InteractionResult.TRY_WITH_EMPTY_HAND) return result;
        // Not at anything on the grill: lowered onto a bed, the look may be on a piece lying on the bed (never the fuel).
        if (level.getBlockEntity(pos.below()) instanceof HearthBlockEntity hearth && hearth.isBedCenter()) {
            InteractionResult bed = HearthBlock.takeBedPiece(hearth, level, player, true);
            if (bed != null) return bed;
        }
        return InteractionResult.PASS;
    }

    /**
     * A click with an item on the grill (or on the bed under it, when it is lowered): a piece to reheat,
     * a crucible (or tongs holding one) to put at the end of the row, or the usual crucible clicks
     * (ore, tongs, water) on the crucible the player is looking at.
     */
    public static InteractionResult interact(GrillBlockEntity grill, ItemStack stack, Level level, Player player, InteractionHand hand) {
        BlockPos pos = grill.getBlockPos();
        if (Reheat.canReheat(stack)) {
            if (!level.isClientSide()) {
                if (!grill.addPiece(stack.copyWithCount(1))) ForgeInteractions.tell(player, "metallurgia.grill.full");
                else stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        boolean placing = Crucibles.isCrucible(stack) || TongsItem.isTongs(stack) && !TongsItem.heldCrucible(stack).isEmpty();
        if (placing) {
            ItemStack crucible = Crucibles.isCrucible(stack) ? stack : TongsItem.heldCrucible(stack);
            if (!grill.fits(crucible)) {
                ForgeInteractions.tell(player, "metallurgia.grill.full");
                return InteractionResult.SUCCESS;
            }
            InteractionResult result = ForgeInteractions.useItem(grill.slot(grill.crucibles().size()), stack, level, pos, player, hand);
            return result == null ? InteractionResult.TRY_WITH_EMPTY_HAND : result;
        }
        GrillBlockEntity.Aim aim = grill.aimed(player.getEyePosition(), player.getViewVector(1F), true);
        if (aim == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
        InteractionResult result = ForgeInteractions.useItem(grill.slot(aim.index()), stack, level, pos, player, hand);
        return result == null ? InteractionResult.TRY_WITH_EMPTY_HAND : result;
    }

    /** An empty hand: what the player is looking at, a piece (a hot one needs tongs in the inventory) or a cold crucible. */
    public static InteractionResult takeFrom(GrillBlockEntity grill, Level level, Player player) {
        BlockPos pos = grill.getBlockPos();
        GrillBlockEntity.Aim aim = grill.aimed(player.getEyePosition(), player.getViewVector(1F), false);
        if (aim == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (aim.piece()) {
            if (!level.isClientSide()) {
                ItemStack piece = grill.takePiece(aim.index());
                if (piece.getItem() instanceof HotPieceItem && !player.isCreative() && !TongsItem.hasTongs(player)) {
                    HotPieceItem.burn(player);
                    Block.popResource(level, pos.above(), piece);
                } else {
                    player.getInventory().placeItemBackInInventory(piece, Prediction.SERVER_ONLY);
                }
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult result = ForgeInteractions.useEmpty(grill.slot(aim.index()), level, pos, player);
        return result == null ? InteractionResult.TRY_WITH_EMPTY_HAND : result;
    }
}
