package com.metallurgia.mixin.client;

import com.metallurgia.client.AnvilFocus;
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

/** The anvil minigame: the hammer in hand swings down to the spot the smith clicked (see AnvilFocus). */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class AnvilHammerStrikeMixin {
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER, ordinal = 0))
    private void metallurgia$hammerStrike(PlayerRenderState player, FirstPersonHandsAndItemsRenderState state, float partialTicks, float pitch,
                                          InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack pose,
                                          SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (hand == InteractionHand.MAIN_HAND) AnvilFocus.applyStrike(pose);
    }
}
