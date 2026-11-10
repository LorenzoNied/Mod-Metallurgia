package com.metallurgia.mixin.client;

import com.metallurgia.client.WorkFocus;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The work minigames: the hammer in hand swings down to the clicked spot; at the grindstone the hands are hidden (see WorkFocus). */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class WorkHandMixin {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void metallurgia$hideHands(float partialTicks, PoseStack pose, SubmitNodeCollector collector, PlayerRenderState player,
                                       FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        if (WorkFocus.hidesHand()) ci.cancel();
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER, ordinal = 0))
    private void metallurgia$hammerStrike(PlayerRenderState player, FirstPersonHandsAndItemsRenderState state, float partialTicks, float pitch,
                                          InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack pose,
                                          SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (hand == InteractionHand.MAIN_HAND) WorkFocus.applyStrike(pose);
    }
}
