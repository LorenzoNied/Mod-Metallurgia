package com.metallurgia.combat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.metallurgia.combat.client.CombatClient;

import net.minecraft.client.Minecraft;

/** A left-click with a move set weapon is the next strike instead of the vanilla attack. */
@Mixin(Minecraft.class)
public abstract class MinecraftAttackMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void metallurgiaCombat$strike(CallbackInfoReturnable<Boolean> cir) {
        if (CombatClient.click((Minecraft) (Object) this)) cir.setReturnValue(true);
    }
}
