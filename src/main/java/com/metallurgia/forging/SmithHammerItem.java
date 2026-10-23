package com.metallurgia.forging;

import com.metallurgia.registry.ModDataComponents;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The smith's hammer used on the forging anvil. The basic hammer (crafting table) has no bonus;
 * forged hammers (phase 10) carry a metal and a purity that widen the anvil's target zone.
 */
public class SmithHammerItem extends Item {
    public SmithHammerItem(Properties properties) {
        super(properties);
    }

    /** True for the basic hammer and for forged hammers. */
    public static boolean isHammer(ItemStack stack) {
        return stack.getItem() instanceof SmithHammerItem
                || (stack.getItem() instanceof ForgedItem forged && forged.kind() == ForgedKind.HAMMER);
    }

    /** How much wider the target zone gets: 0 for the basic hammer, up to +50% for a masterwork forged one. */
    public static float zoneBonus(ItemStack hammer) {
        Integer purity = hammer.get(ModDataComponents.PURITY.get());
        if (purity == null) return 0F;
        return 0.1F + 0.4F * purity / 100F;
    }
}
