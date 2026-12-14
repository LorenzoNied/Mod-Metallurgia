package com.metallurgia.casting;

import com.metallurgia.forge.Crucibles;
import com.metallurgia.forging.Fusions;
import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A fired mold placed on the ground (it is placed by using a ceramic or refractory mold item).
 * - With tongs holding a crucible of molten metal: right-click pours it in (as much as the mold takes).
 * - With tongs: right-click takes the finished piece (hot or cold); 1 tongs durability for a hot one.
 * - Empty hand: takes a cold piece; a hot piece burns you and falls to the ground.
 * - Sneak + empty hand on an empty mold: picks the mold back up.
 */
public class CastingMoldBlock extends BaseEntityBlock {
    public static final BooleanProperty REFRACTORY = BooleanProperty.create("refractory");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 5, 15);

    public CastingMoldBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(REFRACTORY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(REFRACTORY);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CastingMoldBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null
                : createTickerHelper(type, ModBlockEntities.CASTING_MOLD.get(), CastingMoldBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!TongsItem.isTongs(stack) || !(level.getBlockEntity(pos) instanceof CastingMoldBlockEntity mold)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        ItemStack crucible = TongsItem.heldCrucible(stack);
        if (!crucible.isEmpty()) {
            if (level instanceof ServerLevel serverLevel) {
                String problem = Crucibles.pour(serverLevel, crucible, mold);
                if ("fusion_shape".equals(problem)) { // a fusion only makes its own pieces: say which
                    player.sendOverlayMessage(Fusions.onlyMessage(Crucibles.pourMetal(crucible)).copy()
                            .withStyle(ChatFormatting.GOLD));
                } else if (problem != null) {
                    player.sendOverlayMessage(Component.translatable("metallurgia.pour." + problem).withStyle(ChatFormatting.GOLD));
                } else {
                    TongsItem.setHeldCrucible(stack, crucible);
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 0.8F, 1.2F);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel serverLevel) {
            boolean hot = mold.phase() == CastingMoldBlockEntity.Phase.HOT;
            ItemStack piece = mold.takePiece(serverLevel);
            if (!piece.isEmpty()) {
                if (hot) stack.hurtAndBreak(1, player, hand);
                player.getInventory().placeItemBackInInventory(piece, Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CastingMoldBlockEntity mold)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            CastingMoldBlockEntity.Phase phase = mold.phase();
            if (phase == CastingMoldBlockEntity.Phase.EMPTY && player.isSecondaryUseActive()) {
                ItemStack moldItem = mold.mold().copy();
                mold.setMold(ItemStack.EMPTY);
                level.removeBlock(pos, false);
                player.getInventory().placeItemBackInInventory(moldItem, Prediction.SERVER_ONLY);
            } else if (phase == CastingMoldBlockEntity.Phase.COLD) {
                player.getInventory().placeItemBackInInventory(mold.takePiece(serverLevel), Prediction.SERVER_ONLY);
            } else if (phase == CastingMoldBlockEntity.Phase.HOT) {
                ItemStack piece = mold.takePiece(serverLevel);
                if (player.isCreative()) {
                    player.getInventory().placeItemBackInInventory(piece, Prediction.SERVER_ONLY);
                } else {
                    // No tongs: it burns, and the piece falls on the ground.
                    HotPieceItem.burn(player);
                    Block.popResource(level, pos.above(), piece);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
