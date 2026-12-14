package com.metallurgia.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.metallurgia.forging.item.ForgedCrossbowItem;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Let the native crossbow visual path handle forged crossbows as well. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarCrossbowPoseMixin {
    @WrapOperation(method="getArmPose(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private static boolean metallurgia$nativeCrossbow(ItemStack stack,Object expected,Operation<Boolean> original) {
        return original.call(stack,expected)
            || expected==Items.CROSSBOW && stack.getItem() instanceof ForgedCrossbowItem;
    }
}
