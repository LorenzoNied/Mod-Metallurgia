package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.metallurgia.forging.ForgedEvents;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Lets forged weapons and armor change the damage before it is applied (weapon specials, metal
 * effects, silver armor against undead). Fabric has no event that can change the amount, so a
 * mixin edits the "damage" argument at the start of LivingEntity.hurtServer.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float metallurgia$modifyDamage(float damage, ServerLevel level, DamageSource source) {
        return ForgedEvents.modifyDamage((LivingEntity) (Object) this, source, damage);
    }
}
