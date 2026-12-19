package com.metallurgia.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.metallurgia.client.screen.AccessoryScreens;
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
        if (tab.getType() == CreativeModeTab.Type.INVENTORY) metallurgia$place();
    }

    /** Every frame too: switching between survival and creative, or another mod laying the slots out again, cannot leave them on the hotbar. */
    @Inject(method = "extractBackground", at = @At("HEAD"))
    private void metallurgia$keepAccessorySlots(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        metallurgia$place();
    }

    private void metallurgia$place() {
        for (Slot slot : ((AbstractContainerScreen<?>) (Object) this).getMenu().slots) {
            int accessory = AccessoryScreens.creativeAccessoryIndex(slot);
            if (accessory >= 0) {
                ((SlotAccessor) slot).metallurgia$setX(AccessoryScreens.creativeX(accessory));
                ((SlotAccessor) slot).metallurgia$setY(AccessoryScreens.creativeY(accessory));
            }
        }
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void metallurgia$drawAccessorySlots(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        for (Slot slot : screen.getMenu().slots) {
            if (AccessoryScreens.creativeAccessoryIndex(slot) >= 0) AccessoryScreens.drawSlot(graphics, screen, slot);
        }
    }
}
