package com.metallurgia.casting;

import com.metallurgia.registry.ModDataComponents;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * A freshly cast piece, still glowing hot. While it is in a player's inventory (server side):
 * - without tongs anywhere in the inventory, it burns the player and is dropped;
 * - once it has cooled down ({@link Heat#isCold}), it turns into its cold result.
 * It does not stack, because each piece has its own heat.
 */
public class HotPieceItem extends CastPieceItem {
    public HotPieceItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (!(owner instanceof Player player)) {
            return;
        }
        Heat heat = stack.get(ModDataComponents.HEAT.get());
        if (heat == null || heat.isCold(level.getGameTime())) {
            replace(player.getInventory(), stack, CastPieces.cooled(stack));
            return;
        }
        if (!player.isCreative() && !TongsItem.hasTongs(player)) {
            burn(player);
            ItemStack dropped = stack.copy();
            replace(player.getInventory(), stack, ItemStack.EMPTY);
            player.drop(dropped, false, Prediction.SERVER_ONLY);
        }
    }

    /** Burning: like stepping into fire for a moment. */
    public static void burn(Player player) {
        player.igniteForSeconds(2.0F);
    }

    // inventoryTick does not say which slot the stack is in, so find this exact stack object.
    private static void replace(Inventory inventory, ItemStack target, ItemStack replacement) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i) == target) {
                inventory.setItem(i, replacement);
                return;
            }
        }
    }
}
