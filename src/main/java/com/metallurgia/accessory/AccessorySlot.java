package com.metallurgia.accessory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** A look slot in the player inventory (hair, cape or wings): only its own kind of look, one each. */
public class AccessorySlot extends Slot {
    public AccessorySlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y, net.minecraft.world.inventory.Slot.Section.EQUIPMENT);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return Accessories.accepts(getContainerSlot(),stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
