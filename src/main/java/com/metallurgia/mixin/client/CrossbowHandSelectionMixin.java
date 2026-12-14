package com.metallurgia.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.metallurgia.forging.ForgedCrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Let the native crossbow visual path handle forged crossbows as well. */
@Mixin(net.minecraft.client.player.FirstPersonHandsAndItems.class)
public abstract class CrossbowHandSelectionMixin {
    @WrapOperation(method={"evaluateWhichHandsToRender","isChargedCrossbow"},
        at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private static boolean metallurgia$nativeCrossbow(ItemStack stack,Object expected,Operation<Boolean> original) {
        return original.call(stack,expected)
            || expected==Items.CROSSBOW && stack.getItem() instanceof ForgedCrossbowItem;
    }
}
