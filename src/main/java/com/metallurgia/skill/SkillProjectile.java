package com.metallurgia.skill;

import java.util.Comparator;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A magic shot of an element (charged bows, crossbows, the greatsword's wave): it flies straight
 * and bursts where it hits — fire explodes, shadow opens a black hole, wind throws everything up,
 * life heals the shooter... Without an element it is a heavy arrow that goes through creatures.
 */
public class SkillProjectile extends ThrowableProjectile {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(SkillProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(SkillProjectile.class, EntityDataSerializers.FLOAT);
    private Element element = Element.NONE;
    private @Nullable Metal metal;
    private float damage = 4;
    private boolean seeking;

    public SkillProjectile(EntityType<? extends SkillProjectile> type, Level level) {
        super(type, level);
    }

    /** Shoots one from the shooter's eyes, turned yaw degrees from where they look. */
    public static SkillProjectile shoot(ServerLevel level, LivingEntity shooter, Element element, @Nullable Metal metal, float damage, float yaw, float speed, float size) {
        SkillProjectile shot = new SkillProjectile(ModEntities.SKILL_PROJECTILE.get(), level);
        shot.setOwner(shooter);
        shot.element = element;
        shot.metal = metal;
        shot.damage = damage;
        shot.entityData.set(COLOR, element.color);
        shot.entityData.set(SIZE, size);
        Vec3 eye = shooter.getEyePosition();
        shot.setPos(eye.x, eye.y - 0.1, eye.z);
        shot.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot() + yaw, 0, speed, 0.5F);
        level.addFreshEntity(shot);
        level.playSound(null, shooter.blockPosition(), element == Element.FIRE ? SoundEvents.BLAZE_SHOOT.value() : SoundEvents.ILLUSIONER_CAST_SPELL,
                SoundSource.PLAYERS, 0.8F, 1.2F);
        return shot;
    }

    /** Turns towards the nearest enemy as it flies (arcane missiles). */
    public SkillProjectile seeking() {
        seeking = true;
        return this;
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOR, 0xFFFFFF);
        builder.define(SIZE, 1F);
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            level().addParticle(ElementEffects.particle(element()), getX(), getY(), getZ(), 0, 0, 0);
            return;
        }
        if (tickCount > 100) discard();
        if (seeking && tickCount > 4) {
            var target = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16), e -> e instanceof Enemy && e.isAlive())
                    .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(this))).orElse(null);
            if (target != null) {
                Vec3 want = target.position().add(0, target.getBbHeight() / 2, 0).subtract(position()).normalize().scale(getDeltaMovement().length());
                setDeltaMovement(getDeltaMovement().lerp(want, 0.25));
            }
        }
    }

    /** The client only knows the color: guess the element back for the trail particles. */
    private Element element() {
        if (!level().isClientSide()) return element;
        for (Element e : Element.values()) if (e.color == color()) return e;
        return Element.NONE;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (!(level() instanceof ServerLevel level) || !(hit.getEntity() instanceof LivingEntity target) || target == getOwner()) return;
        if (!(getOwner() instanceof LivingEntity owner)) return;
        if (element == Element.NONE) { // a heavy arrow: goes through
            ElementEffects.hit(owner, target, element, damage);
            return;
        }
        explode(level, owner, target.position());
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel level) || !isAlive()) return;
        if (hit.getType() == HitResult.Type.BLOCK) {
            if (element != Element.NONE && getOwner() instanceof LivingEntity owner) explode(level, owner, hit.getLocation());
            else discard();
        }
    }

    private void explode(ServerLevel level, LivingEntity owner, Vec3 at) {
        double radius = switch (element) {
            case FIRE, WATER, WIND -> 3.5;
            case SHADOW -> 4.0;
            default -> 2.5;
        };
        var hit = ElementEffects.burst(level, owner, at, radius, element, damage);
        switch (element) {
            case FIRE -> level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            case SHADOW -> WeaponSkills.blackHole(level, owner, at, 4.0, 60, damage * 0.15F);
            case WIND -> hit.forEach(e -> e.push(0, 1.2, 0));
            case WATER -> hit.forEach(e -> {
                Vec3 away = e.position().subtract(at).normalize().scale(1.5);
                e.push(away.x, 0.4, away.z);
            });
            case LIFE -> {
                owner.heal(4);
                hit.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 6))); // roots
            }
            case EARTH -> hit.forEach(e -> e.push(0, 0.6, 0));
            default -> {
            }
        }
        if (element == Element.FIRE) level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        Signatures.trigger(level, owner, at, metal, damage);
        discard();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
    }
}
