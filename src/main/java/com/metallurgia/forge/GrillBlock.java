package com.metallurgia.forge;

import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The forge grill: an iron grate that hangs on a chain from a pulley over a 3x3 bed of hearths.
 * Placed under a pulley (up to 5 blocks below), the chain hangs by itself. The crank next to the pulley
 * lowers it towards the embers (hotter) or raises it (cooler). It holds one crucible of any size and up
 * to 4 cast pieces to reheat.
 */
public class GrillBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);

    public GrillBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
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
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) Grills.hang(level, pos);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (Reheat.canReheat(stack)) {
            if (!level.isClientSide() && grill.addPiece(stack.split(1)) == false) {
                player.getInventory().placeItemBackInInventory(stack.copyWithCount(1), Prediction.SERVER_ONLY);
                ForgeInteractions.tell(player, "metallurgia.grill.full");
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult crucible = ForgeInteractions.useItem(grill, stack, level, pos, player, hand);
        return crucible == null ? InteractionResult.TRY_WITH_EMPTY_HAND : crucible;
    }

    /** Empty hand: a piece first (a hot one needs tongs in the inventory), then a cold crucible. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) return InteractionResult.PASS;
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
        InteractionResult crucible = ForgeInteractions.useEmpty(grill, level, pos, player);
        return crucible == null ? InteractionResult.PASS : crucible;
    }
}
