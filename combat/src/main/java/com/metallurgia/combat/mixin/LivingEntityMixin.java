package com.metallurgia.combat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.metallurgia.combat.CombatServer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Dodges and parries cancel a blow; the guard and the stances change how much it hurts.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void metallurgiaCombat$dodgeOrParry(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        var defense = CombatServer.defense(self, source);
        if (defense == CombatServer.Defense.DODGE || defense == CombatServer.Defense.PARRY) {
            CombatServer.defended((ServerPlayer) self, source, defense);
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float metallurgiaCombat$stancesAndGuard(float damage, ServerLevel level, DamageSource source) {
        return damage * CombatServer.damageMultiplier((LivingEntity) (Object) this, source);
    }
}
