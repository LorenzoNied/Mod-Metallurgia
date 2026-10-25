package com.metallurgia.skill;

import java.util.List;

import com.metallurgia.skill.SkillEffectEntity.Shape;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What an element adds to a skill: an extra on every creature a skill hits, a burst (area hit)
 * and the charged bow shot.
 */
public final class ElementEffects {
    private ElementEffects() {}

    /** A skill hit: damage plus the element's touch. */
    public static void hit(LivingEntity attacker, LivingEntity target, Element element, float damage) {
        if (target == attacker || !target.isAlive()) return;
        if (!(attacker.level() instanceof ServerLevel level)) return;
        DamageSource source = attacker instanceof Player player ? level.damageSources().playerAttack(player) : level.damageSources().mobAttack(attacker);
        if (element == Element.ARCANE) damage += 2;
        target.hurtServer(level, source, damage);
        switch (element) {
            case FIRE -> target.igniteForSeconds(4);
            case ICE -> {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
                target.setTicksFrozen(Math.max(target.getTicksFrozen(), 140));
            }
            case LIGHTNING -> level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.5), target.getZ(), 12, 0.3, 0.4, 0.3, 0.2);
            case LIGHT -> {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20, 0));
            }
            case SHADOW -> {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
            }
            case WATER -> target.knockback(1.0, attacker.getX() - target.getX(), attacker.getZ() - target.getZ(), source, damage);
            case WIND -> target.push(0, 0.8, 0);
            case EARTH -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
            case LIFE -> attacker.heal(1.0F);
            case BLOOD -> attacker.heal(damage * 0.2F);
            case WILL -> attacker.setAbsorptionAmount(Math.min(8, attacker.getAbsorptionAmount() + 1));
            default -> {
            }
        }
        target.needsSync = true;
    }

    /** Hits every creature (but the attacker) within radius of center, with a ring and particles of the element. */
    public static List<LivingEntity> burst(ServerLevel level, LivingEntity attacker, Vec3 center, double radius, Element element, float damage) {
        List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                e -> e != attacker && e.isAlive() && e.position().distanceTo(center) <= radius + e.getBbWidth());
        for (LivingEntity target : hit) hit(attacker, target, element, damage);
        SkillEffectEntity.spawn(level, Shape.RING, new Vec3(center.x, Math.floor(center.y) + 0.05, center.z), 0, 0, (float) radius * 2, 0, element.color, 14);
        level.sendParticles(particle(element), center.x, center.y + 0.3, center.z, 30, radius / 2, 0.3, radius / 2, 0.05);
        if (element == Element.LIGHTNING && !hit.isEmpty()) lightning(level, hit.getFirst().position(), attacker);
        return hit;
    }

    public static ParticleOptions particle(Element element) {
        return switch (element) {
            case FIRE -> ParticleTypes.FLAME;
            case ICE -> ParticleTypes.SNOWFLAKE;
            case LIGHTNING -> ParticleTypes.ELECTRIC_SPARK;
            case LIGHT -> ParticleTypes.END_ROD;
            case SHADOW -> ParticleTypes.SQUID_INK;
            case WATER -> ParticleTypes.SPLASH;
            case WIND -> ParticleTypes.CLOUD;
            case EARTH -> ParticleTypes.CAMPFIRE_COSY_SMOKE;
            case LIFE -> ParticleTypes.HAPPY_VILLAGER;
            case BLOOD -> ParticleTypes.DAMAGE_INDICATOR;
            case ARCANE -> ParticleTypes.WITCH;
            case WILL -> ParticleTypes.WAX_OFF;
            case NONE -> ParticleTypes.CRIT;
        };
    }

    public static void lightning(ServerLevel level, Vec3 at, Entity cause) {
        var bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;
        bolt.snapTo(at.x, at.y, at.z);
        if (cause instanceof ServerPlayer player) bolt.setCause(player);
        level.addFreshEntity(bolt);
    }

    /** A straight beam from the eyes: hits everything on the line (up to length blocks), drawn as a beam. */
    public static List<LivingEntity> beam(ServerLevel level, LivingEntity attacker, double length, Element element, float damage) {
        Vec3 start = attacker.getEyePosition(), dir = attacker.getLookAngle();
        Vec3 end = start.add(dir.scale(length));
        var blockHit = level.clip(new net.minecraft.world.level.ClipContext(start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, attacker));
        end = blockHit.getLocation();
        Vec3 finalEnd = end;
        List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(1),
                e -> e != attacker && e.isAlive() && e.getBoundingBox().inflate(0.4).clip(start, finalEnd).isPresent());
        for (LivingEntity target : hit) hit(attacker, target, element, damage);
        SkillEffectEntity.spawn(level, Shape.BEAM, start.add(dir.scale(0.5)), attacker.getYRot(), attacker.getXRot(), 0.6F,
                (float) start.distanceTo(end), element.color, 12);
        level.playSound(null, attacker.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.8F);
        return hit;
    }

    /** The fully charged bow shot of each element. */
    public static void chargedShot(ServerLevel level, LivingEntity archer, Element element, float damage, com.metallurgia.metal.Metal metal) {
        switch (element) {
            case LIGHT -> beam(level, archer, 40, element, damage * 1.5F); // a laser
            case LIGHTNING -> { // a bolt where you look
                var hit = level.clip(new net.minecraft.world.level.ClipContext(archer.getEyePosition(), archer.getEyePosition().add(archer.getLookAngle().scale(48)),
                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, archer));
                lightning(level, hit.getLocation(), archer);
                burst(level, archer, hit.getLocation(), 3, element, damage);
                Signatures.trigger(level, archer, hit.getLocation(), metal, damage);
            }
            case ICE -> { // five shards in a fan
                for (int i = -2; i <= 2; i++) SkillProjectile.shoot(level, archer, element, metal, damage * 0.6F, i * 6F, 2.6F, 1.0F);
            }
            case ARCANE -> { // three seeking missiles
                for (int i = -1; i <= 1; i++) SkillProjectile.shoot(level, archer, element, metal, damage * 0.7F, i * 10F, 1.6F, 1.2F).seeking();
            }
            default -> SkillProjectile.shoot(level, archer, element, metal, damage * 1.6F, 0, 3.0F, element == Element.NONE ? 0.6F : 1.6F);
        }
    }
}
