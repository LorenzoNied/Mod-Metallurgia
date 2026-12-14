package com.metallurgia.forging.station;

import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The forging anvil (not the vanilla repair anvil).
 * - Right-click with a cast piece: puts it on the anvil.
 * - Right-click with a smith's hammer: opens the hammering minigame (piece must be cooled once in water, then reheated).
 * - Right-click with a damaged forged item, then the hammer: repair minigame (uses nuggets of its metal).
 * - Right-click hot steel with a nickel ingot: fold it (3 folds = Damascus steel).
 * - Right-click a forged item lying here with a gem: engrave a rune.
 * - Right-click with an empty hand: takes the piece back (a hot one needs tongs in the inventory).
 */
public class ForgingAnvilBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(1, 0, 3, 15, 10, 13);

    public ForgingAnvilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ForgingAnvilBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ForgingAnvilBlockEntity anvil)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (ForgingAnvilBlockEntity.accepts(stack) && anvil.piece().isEmpty()) {
            if (!level.isClientSide()) {
                anvil.setPiece(stack.split(1));
            }
            return InteractionResult.SUCCESS;
        }
        if (SmithHammerItem.isHammer(stack)) {
            if (level instanceof ServerLevel serverLevel) {
                if (anvil.piece().isEmpty()) {
                    player.sendOverlayMessage(Component.translatable("metallurgia.anvil.empty").withStyle(ChatFormatting.RED));
                                } else if (!SmithSkill.canWork(player, SmithSkill.Craft.ofPiece(anvil.piece()), anvil.piece().get(ModDataComponents.CAST_METAL.get()))) {
                    player.sendOverlayMessage(Component.translatable("metallurgia.skill.too_low", SmithSkill.requiredLevel(anvil.piece().get(ModDataComponents.CAST_METAL.get()))).withStyle(ChatFormatting.RED));
                } else if (anvil.needsQuench()) {
                    player.sendOverlayMessage(Component.translatable("metallurgia.anvil.needs_quench").withStyle(ChatFormatting.RED));
                } else if (!anvil.canStrike(serverLevel)) {
                    player.sendOverlayMessage(Component.translatable(anvil.holdsForgedItem() ? "metallurgia.anvil.not_damaged" : "metallurgia.anvil.too_cold")
                            .withStyle(ChatFormatting.RED));
                } else {
                    SmithHammerItem.Bonus hammerBonus = SmithHammerItem.bonus(stack, serverLevel.registryAccess());
                    int skill = SmithSkill.level(player, SmithSkill.Craft.ofPiece(anvil.piece())); // a better smith gets a wider zone
                    SmithHammerItem.Bonus bonus = new SmithHammerItem.Bonus(hammerBonus.zone() + SmithSkill.zoneBonus(skill), hammerBonus.speed(), hammerBonus.extraPurity());
                    player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ForgingMenu(id, inventory, anvil, bonus),
                            Component.translatable(anvil.holdsForgedItem() ? "container.metallurgia.repairing" : "container.metallurgia.forging")));
                }
            }
            return InteractionResult.SUCCESS;
        }
        // Nickel ingot on hot steel: fold it (Damascus steel). A gem on a forged item: engrave a rune.
        if (!anvil.piece().isEmpty() && level instanceof ServerLevel serverLevel) {
            Component message = anvil.fold(serverLevel, stack);
            if (message == null) message = anvil.engrave(serverLevel, player, stack);
            if (message != null) {
                player.sendOverlayMessage(message);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ForgingAnvilBlockEntity anvil) || anvil.piece().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            ItemStack piece = anvil.piece();
            anvil.setPiece(ItemStack.EMPTY);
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
