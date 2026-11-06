package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RepairItemRecipe;

/**
 * Repairing two items in the crafting grid consumes both. Without this the smith's hammer, which gives itself back
 * from crafting recipes (SmithHammerItem.getCraftingRemainder, for the manual), came back twice: 2 hammers became 3.
 */
@Mixin(RepairItemRecipe.class)
public abstract class RepairItemRecipeMixin {
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }
}
