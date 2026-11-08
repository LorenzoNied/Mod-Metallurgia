package com.metallurgia.forging;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The smithing bench, now hands-on (see {@link SmithingBenchBlockEntity}):
 * - Right-click with a part (blade, guard, leather, sticks...): lays it on the bench.
 * - Right-click with the smith's hammer: strikes a rivet (on the spark = perfect).
 * - Right-click with an empty hand: takes the last part back; sneaking: takes them all.
 */
public class SmithingBenchBlock extends BaseEntityBlock {
    private final BenchStation station;

    public SmithingBenchBlock(Properties properties) {
        this(properties, BenchStation.WEAPONS);
    }

    /** archery = the Archery Bench (bows and crossbows), else the Weapon and Tool Bench. */
    public SmithingBenchBlock(Properties properties, boolean archery) {
        this(properties, archery ? BenchStation.ARCHERY : BenchStation.WEAPONS);
    }

    public SmithingBenchBlock(Properties properties, BenchStation station) {
        super(properties);
        this.station = station;
    }

    public boolean archery() {
        return station == BenchStation.ARCHERY;
    }

    /** Which recipes this bench puts together. */
    public BenchStation station() {
        return station;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmithingBenchBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.SMITHING_BENCH.get(), SmithingBenchBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof SmithingBenchBlockEntity bench)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level instanceof ServerLevel server) {
            if (SmithHammerItem.isHammer(stack) && !bench.parts().isEmpty()) {
                var message = bench.strike(server, player);
                if (message != null) {
                    player.sendOverlayMessage(message);
                    stack.hurtAndBreak(1, player, hand);
                }
            } else {
                boolean rough = stack.is(com.metallurgia.registry.ModItems.CAST_PIECE.get()) && !com.metallurgia.casting.CastPieces.isForged(stack);
                if (bench.addPart(player.isCreative() ? stack.copy() : stack)) {
                    level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.2F);
                    ItemStack preview = bench.result(player);
                    BenchStation other = preview == null ? bench.otherStation() : null;
                    if (preview != null) player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.bench.ready", preview.getHoverName()));
                    else if (other != null) player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.bench.other_station",
                            net.minecraft.network.chat.Component.translatable(other.blockKey())).withStyle(net.minecraft.ChatFormatting.YELLOW));
                    else if (com.metallurgia.forging.Fusions.benchProblem(bench.parts(), server.registryAccess()) instanceof net.minecraft.network.chat.Component fusion)
                        player.sendOverlayMessage(fusion.copy().withStyle(net.minecraft.ChatFormatting.YELLOW));
                    else if (rough) player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.bench.rough")
                            .withStyle(net.minecraft.ChatFormatting.YELLOW));
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SmithingBenchBlockEntity bench) || bench.parts().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                while (!bench.parts().isEmpty()) player.getInventory().placeItemBackInInventory(bench.takeLast(), Prediction.SERVER_ONLY);
            } else {
                player.getInventory().placeItemBackInInventory(bench.takeLast(), Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
