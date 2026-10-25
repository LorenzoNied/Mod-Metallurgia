package com.metallurgia.combat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.combat.client.anim.PoseApplier;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/**
 * First person: the held weapon follows the combat animation, and the vanilla swing is turned off
 * for move set weapons (their strikes have their own motion).
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class ItemInHandRendererMixin {
    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float metallurgiaCombat$noVanillaSwing(float attack) {
        var player = Minecraft.getInstance().player;
        return player != null && CombatApi.moveset(player.getMainHandItem()) != null ? 0 : attack;
    }

    @Inject(method = "applyItemArmTransform", at = @At("TAIL"))
    private void metallurgiaCombat$follow(PoseStack poseStack, HumanoidArm arm, float inverseArmHeight, CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player == null || arm != player.getMainArm()) return;
        ItemStack held = player.getMainHandItem();
        if (CombatApi.moveset(held) == null) return;
        PoseApplier.applyFirstPerson(player.getId(), poseStack, arm == HumanoidArm.LEFT);
    }
}
