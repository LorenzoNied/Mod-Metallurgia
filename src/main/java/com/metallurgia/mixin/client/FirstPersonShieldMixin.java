package com.metallurgia.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.item.ForgedItem;

import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The native first-person BLOCK branch must recognize a forged shield as a shield. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonShieldMixin {
    @WrapOperation(method="submitArmWithItem",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"),require=1)
    private Item metallurgia$nativeShieldBlockPose(ItemStack stack,Operation<Item> original) {
        Item item=original.call(stack);
        // Only this visual instanceof check sees the vanilla type; the stack is untouched.
        return item instanceof ForgedItem forged&&forged.kind()==ForgedKind.SHIELD?Items.SHIELD:item;
    }
}
