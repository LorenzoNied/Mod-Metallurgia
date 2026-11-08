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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The forge grill: an iron grate a block and two thirds wide that hangs from a pulley over a 3x3 bed.
 * It is only placed by clicking a pulley with it (it hangs right under it, already on its chain); the
 * crank linked to the pulley lowers it towards the embers (hotter) or raises it (cooler). The chain is
 * not a block: it is drawn from the pulley down to a ring, and from the ring to the four corners.
 * It holds up to 3 crucibles, one in each of three corners (three medium or two large), and 3 cast pieces
 * in the fourth corner; AXIS turns it to the player who hung it. A click picks the crucible nearest to where it lands.
 */
public class GrillBlock extends BaseEntityBlock {
    /** How the grill is turned (to face the player who hung it). */
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    /** How hot it glows ({@link HeatColor#step}), set by the grill entity: a glowing grill gives light. */
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty HEAT =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("heat", 0, 6);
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
        return interact(grill, stack, level, player, hand, onGrill(pos, hit.getLocation()));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) return InteractionResult.PASS;
        InteractionResult result = takeFrom(grill, level, player, onGrill(pos, hit.getLocation()));
        return result == InteractionResult.TRY_WITH_EMPTY_HAND ? InteractionResult.PASS : result;
    }

    /**
     * A click on the grill block (which is only its middle) stands for the whole grill: the place it lands
     * is stretched across the grill's width, so the left of the block picks the left crucible.
     */
    private static Vec3 onGrill(BlockPos pos, Vec3 hit) {
        double scale = GrillBlockEntity.HALF / 8.0;
        return new Vec3(pos.getX() + 0.5 + (hit.x - pos.getX() - 0.5) * scale, hit.y, pos.getZ() + 0.5 + (hit.z - pos.getZ() - 0.5) * scale);
    }

    /** The crucible nearest to a point of the world (a grill along Z is one along X turned a quarter round its middle). */
    private static int crucibleNear(GrillBlockEntity grill, Vec3 at) {
        BlockPos pos = grill.getBlockPos();
        float wx = (float) (at.x - pos.getX() - 0.5) * 16, wz = (float) (at.z - pos.getZ() - 0.5) * 16;
        boolean alongZ = grill.getBlockState().getValue(AXIS) == Direction.Axis.Z;
        return grill.crucibleNear(8 + (alongZ ? wz : wx), 8 + (alongZ ? -wx : wz));
    }

    /**
     * A click with an item on the grill (or on the bed under it, when it is lowered): a piece to reheat,
     * a crucible (or tongs holding one) to put at the end of the row, or the usual crucible clicks
     * (ore, tongs, water) on the crucible nearest to where it landed.
     */
    public static InteractionResult interact(GrillBlockEntity grill, ItemStack stack, Level level, Player player, InteractionHand hand, Vec3 at) {
        BlockPos pos = grill.getBlockPos();
        if (Reheat.canReheat(stack)) {
            if (!level.isClientSide()) {
                if (grill.pieces().size() < GrillBlockEntity.MAX_PIECES) grill.addPiece(stack.split(1));
                else ForgeInteractions.tell(player, "metallurgia.grill.full");
            }
            return InteractionResult.SUCCESS;
        }
        boolean placing = Crucibles.isCrucible(stack) || TongsItem.isTongs(stack) && !TongsItem.heldCrucible(stack).isEmpty();
        if (placing) {
            ItemStack crucible = Crucibles.isCrucible(stack) ? stack : TongsItem.heldCrucible(stack);
            if (!grill.fits(crucible)) {
                ForgeInteractions.tell(player, grill.crucibles().size() >= GrillBlockEntity.MAX_CRUCIBLES ? "metallurgia.grill.full" : "metallurgia.grill.no_room");
                return InteractionResult.SUCCESS;
            }
            InteractionResult result = ForgeInteractions.useItem(grill.slot(grill.crucibles().size()), stack, level, pos, player, hand);
            return result == null ? InteractionResult.TRY_WITH_EMPTY_HAND : result;
        }
        int near = crucibleNear(grill, at);
        if (near < 0) return InteractionResult.TRY_WITH_EMPTY_HAND;
        InteractionResult result = ForgeInteractions.useItem(grill.slot(near), stack, level, pos, player, hand);
        return result == null ? InteractionResult.TRY_WITH_EMPTY_HAND : result;
    }

    /** An empty hand: a piece first (a hot one needs tongs in the inventory), then the cold crucible nearest to the click. */
    public static InteractionResult takeFrom(GrillBlockEntity grill, Level level, Player player, Vec3 at) {
        BlockPos pos = grill.getBlockPos();
        if (!grill.pieces().isEmpty()) {
            if (!level.isClientSide()) {
                ItemStack piece = grill.takePiece();
                if (piece.getItem() instanceof HotPieceItem && !player.isCreative() && !TongsItem.hasTongs(player)) {
                    HotPieceItem.burn(player);
                    Block.popResource(level, pos.above(), piece);
                } else {
                    player.getInventory().placeItemBackInInventory(piece, Prediction.SERVER_ONLY);
                }
            }
            return InteractionResult.SUCCESS;
        }
        int near = crucibleNear(grill, at);
        if (near < 0) return InteractionResult.TRY_WITH_EMPTY_HAND;
        InteractionResult result = ForgeInteractions.useEmpty(grill.slot(near), level, pos, player);
        return result == null ? InteractionResult.TRY_WITH_EMPTY_HAND : result;
    }
}
