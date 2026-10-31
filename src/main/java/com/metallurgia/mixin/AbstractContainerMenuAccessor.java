package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

@Mixin(AbstractContainerMenu.class)
public interface AbstractContainerMenuAccessor {
    @Invoker("moveItemStackTo")
    boolean metallurgia$moveItemStackTo(net.minecraft.world.item.ItemStack stack,int start,int end,boolean reverse);

    @Invoker("addSlot")
    Slot metallurgia$addSlot(Slot slot);
}
