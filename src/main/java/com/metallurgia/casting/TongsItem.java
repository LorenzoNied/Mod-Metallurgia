package com.metallurgia.casting;

import com.metallurgia.forging.ForgedItem;
import com.metallurgia.forging.ForgedKind;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Tongs: needed to take a hot piece out of a mold and to carry it without burning.
 * Each piece taken from a mold costs 1 durability. Having them anywhere in the
 * inventory is enough to hold hot pieces.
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
}
