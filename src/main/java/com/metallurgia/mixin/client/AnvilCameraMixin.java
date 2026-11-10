package com.metallurgia.mixin.client;

import com.metallurgia.client.AnvilFocus;

import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The anvil minigame: the camera flies from the head down to the piece and looks straight at it (see AnvilFocus). */
@Mixin(Camera.class)
public abstract class AnvilCameraMixin {
    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    public abstract Vec3 position();

    @Shadow
    public abstract float xRot();

    @Shadow
    public abstract float yRot();

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void metallurgia$lookAtAnvil(float partialTicks, CallbackInfo ci) {
        if (!AnvilFocus.active()) return;
        float zoom = AnvilFocus.zoom();
        setPosition(position().lerp(AnvilFocus.eye(), zoom));
        setRotation(Mth.rotLerp(zoom, yRot(), AnvilFocus.yaw()), Mth.lerp(zoom, xRot(), 90F));
    }

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void metallurgia$anvilFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (AnvilFocus.active()) cir.setReturnValue(Mth.lerp(AnvilFocus.zoom(), cir.getReturnValue(), AnvilFocus.FOV));
    }
}
