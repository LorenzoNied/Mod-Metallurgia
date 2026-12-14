package com.metallurgia.forging.item;

import com.metallurgia.forging.ForgedKind;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import org.jspecify.annotations.Nullable;

/**
 * The smith's hammer used on the forging anvil. The basic hammer has no bonus; forged hammers
 * carry a metal and a purity. A better metal (higher furnace level, 1 to 5) helps more:
 * - a wider target zone (also wider with purity),
 * - a slower marker,
 * - extra purity on perfect strikes (+1 from level 2, +2 from level 4).
 */
public class SmithHammerItem extends Item {
    public SmithHammerItem(Properties properties) {
        super(properties);
    }

    /** Used in a crafting recipe (book + hammer = Smith's Manual), the hammer comes back 1 point more worn. */
    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemStack stack) {
        ItemStack used = stack.copyWithCount(1);
        used.setDamageValue(used.getDamageValue() + 1);
        return used.getDamageValue() >= used.getMaxDamage() ? null : ItemStackTemplate.fromNonEmptyStack(used);
    }

    /** What a hammer gives in the minigame. zone: +x of the zone width; speed: marker speed factor; extraPurity: on perfect. */
    public record Bonus(float zone, float speed, int extraPurity) {
        public static final Bonus NONE = new Bonus(0F, 1F, 0);
    }

    /** True for the basic hammer and for forged hammers. */
    public static boolean isHammer(ItemStack stack) {
        return stack.getItem() instanceof SmithHammerItem
                || (stack.getItem() instanceof ForgedItem forged && forged.kind() == ForgedKind.HAMMER);
    }

    /** The hammer's metal level: 0 for the basic hammer, 1-5 for forged hammers (the tier of their metal). */
    public static int tier(ItemStack hammer, HolderLookup.Provider registries) {
        Metal metal = hammer.get(ModDataComponents.CAST_METAL.get());
        if (metal == null || !(hammer.getItem() instanceof ForgedItem)) return 0;
        return registries.lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().tier()).orElse(1);
    }

    public static Bonus bonus(ItemStack hammer, HolderLookup.Provider registries) {
        int tier = tier(hammer, registries);
        if (tier == 0) return Bonus.NONE;
        int purity = hammer.getOrDefault(ModDataComponents.PURITY.get(), 0);
        return new Bonus(0.05F + 0.07F * tier + 0.15F * purity / 100F, 1F - 0.06F * tier, tier / 2);
    }
}
