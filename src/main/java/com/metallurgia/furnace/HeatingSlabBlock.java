package com.metallurgia.furnace;

import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.forge.ForgeInteractions;
import com.metallurgia.forge.Reheat;
import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
 * Heating slab: the middle of a 3x3 forge (8 forge hearths around it, at the same height).
 * - Right-click with a crucible (any size) or with tongs holding one: puts it on the slab.
 * - Right-click with a cast piece (hot or cold): lays it on the slab to reheat it.
 * - Right-click with an empty hand: takes the piece (a hot one needs tongs in the inventory) or a cold crucible.
 */
public class HeatingSlabBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);

    public HeatingSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HeatingSlabBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.HEATING_SLAB.get(), HeatingSlabBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof HeatingSlabBlockEntity slab)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (Reheat.canReheat(stack) && slab.piece().isEmpty() && slab.crucible().isEmpty()) {
            if (!level.isClientSide()) slab.setPiece(stack.split(1));
            return InteractionResult.SUCCESS;
        }
        InteractionResult crucible = ForgeInteractions.useItem(slab, stack, level, pos, player, hand);
        return crucible == null ? InteractionResult.TRY_WITH_EMPTY_HAND : crucible;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof HeatingSlabBlockEntity slab)) return InteractionResult.PASS;
        InteractionResult crucible = ForgeInteractions.useEmpty(slab, level, pos, player);
        if (crucible != null) return crucible;
        if (slab.piece().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack piece = slab.piece();
            slab.setPiece(ItemStack.EMPTY);
            if (piece.getItem() instanceof HotPieceItem && !player.isCreative() && !TongsItem.hasTongs(player)) {
                HotPieceItem.burn(player);
                Block.popResource(level, pos.above(), piece);
            } else {
                player.getInventory().placeItemBackInInventory(piece, Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
