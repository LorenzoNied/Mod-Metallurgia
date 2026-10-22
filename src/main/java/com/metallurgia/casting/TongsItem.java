package com.metallurgia.casting;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/**
 * Tongs: needed to take a hot piece out of a mold and to carry it without burning.
 * Each piece taken from a mold costs 1 durability. Having them anywhere in the
 * inventory is enough to hold hot pieces.
 */
public class TongsItem extends Item {
    public TongsItem(Properties properties) {
        super(properties);
    }

    public static boolean hasTongs(Player player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).getItem() instanceof TongsItem) {
                return true;
            }
        }
        return false;
    }
}
