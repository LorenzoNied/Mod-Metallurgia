package com.metallurgia.mixin.client;

import com.metallurgia.client.AnvilFocus;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The anvil minigame keeps the view still: no walking bob or hurt tilt, so the circles stay on the piece. */
@Mixin(GameRenderer.class)
public class AnvilViewBobMixin {
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void metallurgia$noBob(CameraRenderState camera, PoseStack pose, CallbackInfo ci) {
        if (AnvilFocus.active()) ci.cancel();
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void metallurgia$noHurtTilt(CameraRenderState camera, PoseStack pose, CallbackInfo ci) {
        if (AnvilFocus.active()) ci.cancel();
    }
}
