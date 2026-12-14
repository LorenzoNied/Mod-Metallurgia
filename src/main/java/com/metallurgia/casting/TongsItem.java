package com.metallurgia.casting;

import java.util.function.Consumer;

import com.metallurgia.forge.CrucibleItem;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Tongs: needed to take a hot piece out of a mold and to carry it without burning (having them
 * anywhere in the inventory is enough), and to carry a crucible: click a crucible to hold it, click
 * a mold to pour, click the forge to put it back, click the ground to set it down.
 * Each hot piece or hot crucible taken costs 1 durability.
 */
public class TongsItem extends Item {
    public TongsItem(Properties properties) {
        super(properties);
    }

    /** True for the basic tongs and for forged tongs. */
    public static boolean isTongs(ItemStack stack) {
        return stack.getItem() instanceof TongsItem
                || (stack.getItem() instanceof ForgedItem forged && forged.kind() == ForgedKind.TONGS);
    }

    public static boolean hasTongs(Player player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (isTongs(inventory.getItem(i))) {
                return true;
            }
        }
        return false;
    }

    /** The crucible these tongs hold, or EMPTY. */
    public static ItemStack heldCrucible(ItemStack tongs) {
        return tongs.getOrDefault(ModDataComponents.HELD_CRUCIBLE.get(), ItemStack.EMPTY).copy();
    }

    public static void setHeldCrucible(ItemStack tongs, ItemStack crucible) {
        if (crucible.isEmpty()) tongs.remove(ModDataComponents.HELD_CRUCIBLE.get());
        else tongs.set(ModDataComponents.HELD_CRUCIBLE.get(), crucible.copyWithCount(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return setDown(context);
    }

    /** Tongs holding a crucible, clicked on the ground: the crucible is set down there (for forged tongs too). */
    public static InteractionResult setDown(UseOnContext context) {
        ItemStack tongs = context.getItemInHand();
        ItemStack held = heldCrucible(tongs);
        if (held.isEmpty()) return InteractionResult.PASS;
        BlockPlaceContext place = new BlockPlaceContext(context);
        BlockPos pos = place.getClickedPos();
        if (!place.canPlace() || !Crucibles.size(held).block().defaultBlockState().canSurvive(context.getLevel(), pos)) return InteractionResult.FAIL;
        if (context.getLevel() instanceof ServerLevel server) {
            CrucibleItem.place(server, pos, held);
            setHeldCrucible(tongs, ItemStack.EMPTY);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    @SuppressWarnings("deprecation") // still the hook the game calls for item tooltips
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        held(stack, builder);
    }

    /** "Holding: Small Ceramic Crucible (Iron 270 mB)". */
    public static void held(ItemStack tongs, Consumer<Component> builder) {
        ItemStack held = heldCrucible(tongs);
        if (held.isEmpty()) return;
        builder.accept(Component.translatable("tooltip.metallurgia.tongs.holding", held.getHoverName()).withStyle(ChatFormatting.GOLD));
        Crucibles.contents(held).liquid().forEach(l -> builder.accept(Component.translatable("tooltip.metallurgia.crucible.metal",
                Component.translatable("metal.metallurgia." + l.metal().id()), l.amount()).withStyle(ChatFormatting.GRAY)));
    }
}
