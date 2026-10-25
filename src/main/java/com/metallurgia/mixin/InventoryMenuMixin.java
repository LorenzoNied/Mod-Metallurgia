package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessorySlot;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;

/**
 * The 2 accessory slots, added after the off-hand slot (menu slots 46 and 47), above the off hand
 * between the player and the crafting grid.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin {
    private static final int ACCESSORY_X = 77, ACCESSORY_Y = 26;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void metallurgia$addAccessorySlots(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        for (int i = 0; i < Accessories.SLOTS; i++) {
            ((AbstractContainerMenuAccessor) this).metallurgia$addSlot(new AccessorySlot(Accessories.container(owner), i, ACCESSORY_X, ACCESSORY_Y + i * 18));
        }
    }
}
