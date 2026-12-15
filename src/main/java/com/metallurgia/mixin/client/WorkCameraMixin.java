package com.metallurgia.mixin.client;

import com.metallurgia.client.WorkFocus;

import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The work minigames: the camera flies from the head down to the work and looks straight at it (see WorkFocus). */
@Mixin(Camera.class)
public abstract class WorkCameraMixin {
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
    private void metallurgia$lookAtWork(float partialTicks, CallbackInfo ci) {
        if (!WorkFocus.active()) return;
        float zoom = WorkFocus.zoom();
        setPosition(position().lerp(WorkFocus.eye(), zoom));
        setRotation(Mth.rotLerp(zoom, yRot(), WorkFocus.yaw()), Mth.lerp(zoom, xRot(), 90F));
        // A blow on the anvil: a short jolt (looking straight down, a turn twists the picture).
        float[] shake = WorkFocus.shakeOffset();
        if (shake[3] != 0F || shake[0] != 0F) {
            setPosition(position().add(shake[0], shake[1], shake[2]));
            setRotation(yRot() + shake[3], xRot());
        }
    }

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void metallurgia$workFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (WorkFocus.active()) cir.setReturnValue(Mth.lerp(WorkFocus.zoom(), cir.getReturnValue(), WorkFocus.fov()));
    }
}
