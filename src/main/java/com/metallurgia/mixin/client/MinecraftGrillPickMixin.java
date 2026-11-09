package com.metallurgia.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.metallurgia.forge.Grills;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** What the player aims at: the corners of a grill count as the grill, though only its middle is a block. */
@Mixin(Minecraft.class)
public abstract class MinecraftGrillPickMixin {
    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void metallurgia$pickGrill(float partialTicks, CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        Entity camera = minecraft.getCameraEntity();
        if (camera == null || minecraft.level == null || minecraft.player == null || minecraft.hitResult == null || minecraft.hitResult.getType() == HitResult.Type.ENTITY) return;
        Vec3 eye = camera.getEyePosition(partialTicks);
        BlockHitResult grill = Grills.pick(minecraft.level, eye, camera.getViewVector(partialTicks), minecraft.player.blockInteractionRange());
        if (grill == null) return;
        boolean nothingCloser = minecraft.hitResult.getType() == HitResult.Type.MISS || eye.distanceToSqr(grill.getLocation()) <= eye.distanceToSqr(minecraft.hitResult.getLocation());
        if (nothingCloser) minecraft.hitResult = grill;
    }
}
