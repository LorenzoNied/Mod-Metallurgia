package com.metallurgia.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.metallurgia.client.AccessoryScreens;
import com.metallurgia.mixin.SlotAccessor;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Creative inventory tab: the accessory slots go to the right of the armor (vanilla would put them
 * on top of the hotbar), and their frames are drawn.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {
    @Inject(method = "selectTab", at = @At("TAIL"))
    private void metallurgia$placeAccessorySlots(CreativeModeTab tab, CallbackInfo ci) {
        if (tab.getType() != CreativeModeTab.Type.INVENTORY) return;
        for (Slot slot : ((AbstractContainerScreen<?>) (Object) this).getMenu().slots) {
            int accessory = AccessoryScreens.creativeAccessoryIndex(slot);
            if (accessory >= 0) {
                ((SlotAccessor) slot).metallurgia$setX(AccessoryScreens.CREATIVE_X);
                ((SlotAccessor) slot).metallurgia$setY(AccessoryScreens.CREATIVE_Y + accessory * 27);
            }
        }
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void metallurgia$drawAccessorySlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        for (Slot slot : screen.getMenu().slots) {
            if (AccessoryScreens.creativeAccessoryIndex(slot) >= 0 && slot.x == AccessoryScreens.CREATIVE_X) AccessoryScreens.drawSlot(graphics, screen, slot);
        }
    }
}
