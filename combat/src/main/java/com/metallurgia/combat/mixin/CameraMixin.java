package com.metallurgia.combat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.metallurgia.combat.client.CombatClient;

import net.minecraft.client.Camera;

/** Screen shake on heavy blows, parries and smashes. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private float xRot;
    @Shadow private float yRot;

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void metallurgiaCombat$shake(float partialTicks, CallbackInfo ci) {
        float[] shake = CombatClient.shake(partialTicks);
        if (shake[0] != 0 || shake[1] != 0) setRotation(yRot + shake[0], xRot + shake[1]);
    }
}
