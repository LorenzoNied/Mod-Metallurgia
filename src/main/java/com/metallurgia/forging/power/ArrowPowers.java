package com.metallurgia.forging.power;

import java.util.Comparator;
import java.util.List;

import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.item.ForgedArrowEntity;
import com.metallurgia.metal.Metal;
import com.metallurgia.mixin.AbstractArrowAccessor;
import com.metallurgia.skill.Element;
import com.metallurgia.skill.ElementEffects;
import com.metallurgia.skill.ToolSkills;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The power of each forged arrow, from its metal's element (the same 13 elements as the weapons). Stronger metals make
 * it stronger: the strength is the metal's level, 1 to 6 (legendary metals 6, fusions 7).
 * <pre>
 *  element    on a hit
 *  none       goes through 1-3 creatures (levels 1-2 / 3-4 / 5+)
 *  fire       explodes like TNT, breaking blocks and starting fires (radius 1 to 4)
 *  lightning  calls down lightning (35% at level 1, sure from level 6)
 *  ice        freezes and slows (level 5+: everything around too)
 *  light      blinds and makes glow; sets undead on fire
 *  shadow     withers, and heals the archer
 *  water      pulls the target to the archer
 *  wind       a gust throws everything around away
 *  earth      knocks the target down and back, and slows it
 *  life       heals the archer and the players near them
 *  blood      makes the target bleed
 *  arcane     the arrow seeks the nearest creature in flight
 *  will       the arrow splits in 3 (5 from level 5) as it leaves the bow
 * </pre>
 * Effects last 2 + strength seconds. They hit everything, the archer included (explosions, lightning, gusts).
 */
public final class ArrowPowers {
    private ArrowPowers() {}

    /** The metal's level: 1 to 6 by what it can mine, legendary metals 6, fusions 7. */
    public static int strength(ServerLevel level, @Nullable Metal metal) {
        if (metal == null) return 1;
        if (Fusions.isFusion(metal)) return 7;
        return Math.max(1, ToolSkills.metalLevel(level, metal));
    }

    /** Creatures an arrow without element goes through. */
    public static int pierce(int strength) {
        return strength >= 5 ? 3 : strength >= 3 ? 2 : 1;
    }

    public static float explosionRadius(int strength) {
        return 0.5F + 0.5F * strength;
    }

    public static float lightningChance(int strength) {
        return Math.min(1F, 0.2F + 0.15F * strength);
    }

    /** How many arrows a will arrow becomes (itself included). */
    public static int splitArrows(int strength) {
        return strength >= 5 ? 5 : 3;
    }

    private static int ticks(int strength) {
        return (2 + strength) * 20;
    }

    /** The arrow's element and strength, worked out once (its metal never changes). */
    private static void prepare(ServerLevel level, ForgedArrowEntity arrow) {
        if (arrow.powerElement != null) return;
        arrow.powerStrength = strength(level, arrow.metal());
        arrow.powerElement = Element.of(arrow.metal());
    }

    /** Set when the arrow is made: the metal's pierce (metals without element). */
    public static void onShot(ForgedArrowEntity arrow) {
        if (!(arrow.level() instanceof ServerLevel level)) return;
        prepare(level, arrow);
        if (arrow.powerElement != Element.NONE) return;
        byte pierce = (byte) Math.max(arrow.getPierceLevel(), pierce(arrow.powerStrength));
        ((AbstractArrowAccessor) arrow).metallurgia$setPierceLevel(pierce);
    }

    /** Every tick in flight (server): the arcane arrow seeks, the will arrow splits as it leaves the bow. */
    public static void tick(ForgedArrowEntity arrow) {
        if (!(arrow.level() instanceof ServerLevel level) || arrow.stuck()) return;
        prepare(level, arrow);
        Element element = arrow.powerElement;
        int strength = arrow.powerStrength;
        if (element == Element.WILL && !arrow.split) split(level, arrow, strength);
        if (element == Element.ARCANE && arrow.tickCount > 2) seek(level, arrow, strength);
    }

    /** A creature was hit (after the damage). */
    public static void onHitEntity(ForgedArrowEntity arrow, LivingEntity target) {
        if (!(arrow.level() instanceof ServerLevel level)) return;
        prepare(level, arrow);
        Element element = arrow.powerElement;
        int strength = arrow.powerStrength;
        int ticks = ticks(strength);
        Entity owner = arrow.getOwner();
        switch (element) {
            case FIRE -> explode(level, arrow, target.position(), strength);
            case LIGHTNING -> lightning(level, arrow, target.position(), strength);
            case ICE -> {
                List<LivingEntity> frozen = strength >= 5 ? around(level, target.position(), 3) : List.of(target);
                for (LivingEntity e : frozen) {
                    if (e.canFreeze()) e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze() + ticks)); // not strays, snow golems...
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ticks, Math.min(4, strength / 2)));
                }
                level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY(0.5), target.getZ(), 20, 0.5, 0.5, 0.5, 0.02);
            }
            case LIGHT -> {
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks, 0));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0));
                if (target.is(EntityTypeTags.UNDEAD)) target.igniteForSeconds(2 + strength);
            }
            case SHADOW -> {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, ticks, strength >= 5 ? 1 : 0));
                if (owner instanceof LivingEntity archer) archer.heal(0.5F * strength);
            }
            case WATER -> {
                if (owner != null) {
                    Vec3 pull = owner.position().subtract(target.position()).normalize().scale(0.4 + 0.1 * strength);
                    target.push(pull.x, 0.2 + 0.03 * strength, pull.z);
                    target.needsSync = true;
                }
                target.clearFire();
                level.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY(0.5), target.getZ(), 20, 0.4, 0.4, 0.4, 0.1);
            }
            case WIND -> gust(level, target.position(), strength);
            case EARTH -> {
                Vec3 push = arrow.getDeltaMovement().horizontal().normalize();
                target.push(push.x * (0.4 + 0.2 * strength), 0.3, push.z * (0.4 + 0.2 * strength));
                target.needsSync = true;
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ticks, Math.min(3, strength / 2)));
                level.sendParticles(ParticleTypes.CLOUD, target.getX(), target.getY(), target.getZ(), 12, 0.4, 0.1, 0.4, 0.02);
            }
            case LIFE -> {
                if (owner instanceof Player archer) {
                    for (Player p : level.getEntitiesOfClass(Player.class, archer.getBoundingBox().inflate(6))) {
                        p.heal(1 + 0.5F * strength);
                        level.sendParticles(ParticleTypes.HEART, p.getX(), p.getY(1.1), p.getZ(), 3, 0.3, 0.2, 0.3, 0);
                    }
                }
            }
            case BLOOD -> Bleeding.apply(target, 2 + strength);
            default -> {
            }
        }
    }

    /** The arrow hit a block: fire explodes, lightning strikes, wind bursts there. */
    public static void onHitBlock(ForgedArrowEntity arrow, Vec3 at) {
        if (!(arrow.level() instanceof ServerLevel level)) return;
        prepare(level, arrow);
        int strength = arrow.powerStrength;
        switch (arrow.powerElement) {
            case FIRE -> {
                explode(level, arrow, at, strength);
                arrow.discard(); // nothing left of it to pick up
            }
            case LIGHTNING -> lightning(level, arrow, at, strength);
            case WIND -> gust(level, at, strength);
            default -> {
            }
        }
    }

    private static void explode(ServerLevel level, ForgedArrowEntity arrow, Vec3 at, int strength) {
        level.explode(arrow, at.x, at.y, at.z, explosionRadius(strength), true, Level.ExplosionInteraction.TNT);
    }

    private static void lightning(ServerLevel level, ForgedArrowEntity arrow, Vec3 at, int strength) {
        if (arrow.getRandom().nextFloat() < lightningChance(strength)) ElementEffects.lightning(level, at, arrow.getOwner());
    }

    /** Everything around is thrown away from the point, a little up. */
    private static void gust(ServerLevel level, Vec3 at, int strength) {
        double radius = 1.5 + 0.5 * strength, force = 0.6 + 0.2 * strength;
        for (LivingEntity e : around(level, at, radius)) {
            Vec3 away = e.position().subtract(at);
            away = away.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : away.normalize();
            e.push(away.x * force, 0.3 + 0.05 * strength, away.z * force);
            e.needsSync = true;
        }
        level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.WIND_CHARGE_BURST, SoundSource.NEUTRAL, 1F, 1F);
    }

    private static List<LivingEntity> around(ServerLevel level, Vec3 at, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius),
                e -> e.isAlive() && !e.isSpectator() && e.position().distanceToSqr(at) <= radius * radius);
    }

    /**
     * The will arrow becomes 3 (or 5), fanned out, shot from the same bow (its enchantments, like Power and Flame,
     * count for all of them); the extra ones can't be picked up.
     */
    private static void split(ServerLevel level, ForgedArrowEntity arrow, int strength) {
        arrow.split = true;
        Vec3 motion = arrow.getDeltaMovement();
        if (!(arrow.getOwner() instanceof LivingEntity shooter) || motion.lengthSqr() < 0.01) return;
        ItemStack weapon = arrow.getWeaponItem();
        int extra = splitArrows(strength) - 1;
        for (int i = 1; i <= extra; i++) {
            float angle = (float) Math.toRadians(8 * ((i + 1) / 2) * (i % 2 == 0 ? -1 : 1));
            ForgedArrowEntity copy = new ForgedArrowEntity(level, shooter, arrow.arrowItem(), weapon);
            copy.setPos(arrow.getX(), arrow.getY(), arrow.getZ());
            if (weapon != null && !weapon.isEmpty()) EnchantmentHelper.onProjectileSpawned(level, weapon, copy, used -> { });
            copy.split = true;
            copy.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            copy.setCritArrow(arrow.isCritArrow());
            copy.setDeltaMovement(motion.yRot(angle));
            copy.setYRot(arrow.getYRot() - (float) Math.toDegrees(angle));
            copy.setXRot(arrow.getXRot());
            level.addFreshEntity(copy);
        }
    }

    /** The arcane arrow turns towards the nearest creature in front of it (monsters first), keeping its speed. */
    private static void seek(ServerLevel level, ForgedArrowEntity arrow, int strength) {
        if (arrow.tickCount % 2 != 0) return; // turns every other tick: half the motion packets
        Vec3 motion = arrow.getDeltaMovement();
        double speed = motion.length();
        if (speed < 0.1) return;
        Vec3 heading = motion.scale(1 / speed);
        Entity owner = arrow.getOwner();
        double range = 6 + 2 * strength;
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, arrow.getBoundingBox().inflate(range),
                        e -> e != owner && e.isAlive() && !e.isSpectator()
                                && e.getBoundingBox().getCenter().subtract(arrow.position()).normalize().dot(heading) > 0.3)
                .stream().min(Comparator.comparingDouble((LivingEntity e) -> e instanceof Enemy ? 0 : 1)
                        .thenComparingDouble(e -> e.distanceToSqr(arrow))).orElse(null);
        if (target == null) return;
        Vec3 wanted = target.getBoundingBox().getCenter().subtract(arrow.position()).normalize();
        Vec3 turned = heading.lerp(wanted, 0.3 + 0.06 * strength).normalize();
        arrow.setDeltaMovement(turned.scale(speed));
        arrow.needsSync = true;
        level.sendParticles(ParticleTypes.WITCH, arrow.getX(), arrow.getY(), arrow.getZ(), 1, 0, 0, 0, 0);
    }
}
