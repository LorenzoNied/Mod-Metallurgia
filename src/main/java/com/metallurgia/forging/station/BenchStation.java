package com.metallurgia.forging.station;

import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.item.ForgedBowItem;
import com.metallurgia.forging.item.ForgedCrossbowItem;
import com.metallurgia.forging.item.ForgedItem;

import net.minecraft.world.item.Item;

/**
 * Which bench puts a recipe together: the Weapon and Tool Bench (tools, weapons, shields, arrows, decor),
 * the Armor Bench (armor, chainmail, fantasy head and chest pieces, horse gear, wings) or the
 * Archery Bench (bows and crossbows).
 */
public enum BenchStation {
    WEAPONS, ARMOR, ARCHERY;

    /** The bench that makes this item. */
    public static BenchStation of(Item result) {
        if (result instanceof ForgedBowItem || result instanceof ForgedCrossbowItem) return ARCHERY;
        if (result instanceof AccessoryItem) return ARMOR; // wings
        if (result instanceof ForgedItem forged) {
            ForgedKind kind = forged.kind();
            if (kind.slot != null || kind == ForgedKind.HORSE_ARMOR || kind == ForgedKind.HORSESHOES) return ARMOR;
        }
        return WEAPONS;
    }

    /** Translation key of the bench's name. */
    public String blockKey() {
        return switch (this) {
            case WEAPONS -> "block.metallurgia.smithing_bench";
            case ARMOR -> "block.metallurgia.armor_bench";
            case ARCHERY -> "block.metallurgia.archery_bench";
        };
    }
}
