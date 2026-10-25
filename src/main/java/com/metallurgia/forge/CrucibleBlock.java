package com.metallurgia.forge;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A crucible standing on the ground (placed from a crucible item or set down by tongs). It cools
 * down there. Click it with ore or ingots to fill it, with water to cool it, with tongs to carry it
 * (hot or not); with an empty hand it is picked up (only when cold), sneaking takes the last piece out.
 * Drawn by CrucibleRenderer (walls, the pieces inside, the liquid metal, cracks).
 */
public class CrucibleBlock extends BaseEntityBlock {
    private final CrucibleSize size;
    private final VoxelShape shape;

    public CrucibleBlock(Properties properties, CrucibleSize size) {
        super(properties);
        this.size = size;
        double half = size.width / 2.0;
        this.shape = Block.box(8 - half, 0, 8 - half, 8 + half, size.height(), 8 + half);
    }

    public CrucibleSize size() {
        return size;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
                || level.getBlockState(pos.below()).getBlock() instanceof HearthBlock;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrucibleBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.CRUCIBLE.get(), CrucibleBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CrucibleBlockEntity crucible)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        InteractionResult result = ForgeInteractions.useItem(crucible, stack, level, pos, player, hand);
        return result == null ? InteractionResult.TRY_WITH_EMPTY_HAND : result;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CrucibleBlockEntity crucible)) return InteractionResult.PASS;
        if (player.isSecondaryUseActive()) { // sneaking: the last piece back (before it melts)
            if (level instanceof ServerLevel server) {
                if (Crucibles.isHot(crucible.crucible(), level.getGameTime()) && !player.isCreative()) {
                    com.metallurgia.casting.HotPieceItem.burn(player);
                } else {
                    ItemStack taken = Crucibles.takeLast(server, crucible.crucible());
                    if (!taken.isEmpty()) {
                        crucible.setCrucible(crucible.crucible());
                        player.getInventory().placeItemBackInInventory(taken, Prediction.SERVER_ONLY);
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult result = ForgeInteractions.useEmpty(crucible, level, pos, player);
        return result == null ? InteractionResult.PASS : result;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return level.getBlockEntity(pos) instanceof CrucibleBlockEntity crucible && !crucible.crucible().isEmpty()
                ? crucible.crucible().copy() : ItemStack.EMPTY;
    }
}
