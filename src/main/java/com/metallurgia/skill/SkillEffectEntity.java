package com.metallurgia.skill;

import com.metallurgia.registry.ModEntities;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A short-lived picture of a skill, drawn by client.SkillEffectRenderer with the textures in
 * textures/entity/skill (tinted with the element color): a magic circle facing where it points,
 * a shockwave ring on the ground, a beam, a slash. Not saved, no collision.
 */
public class SkillEffectEntity extends Entity {
    public enum Shape { CIRCLE, RING, BEAM, SLASH, ORB }

    private static final EntityDataAccessor<Integer> SHAPE = SynchedEntityData.defineId(SkillEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(SkillEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(SkillEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(SkillEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(SkillEffectEntity.class, EntityDataSerializers.INT);
    private @Nullable LivingEntity follow; // the bow's circle stays in front of the archer

    public SkillEffectEntity(EntityType<? extends SkillEffectEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Spawns an effect at pos, turned to (yRot, xRot). */
    public static SkillEffectEntity spawn(ServerLevel level, Shape shape, Vec3 pos, float yRot, float xRot, float size, float length, int color, int lifetime) {
        SkillEffectEntity effect = new SkillEffectEntity(ModEntities.SKILL_EFFECT.get(), level);
        effect.entityData.set(SHAPE, shape.ordinal());
        effect.entityData.set(COLOR, color);
        effect.entityData.set(SIZE, size);
        effect.entityData.set(LENGTH, length);
        effect.entityData.set(LIFETIME, lifetime);
        effect.snapTo(pos.x, pos.y, pos.z, yRot, xRot);
        level.addFreshEntity(effect);
        return effect;
    }

    /** A magic circle in front of someone, following their look (until discarded). */
    public static SkillEffectEntity circleFor(ServerLevel level, LivingEntity owner, float size, int color, int lifetime) {
        SkillEffectEntity effect = spawn(level, Shape.CIRCLE, front(owner), owner.getYRot(), owner.getXRot(), size, 0, color, lifetime);
        effect.follow = owner;
        return effect;
    }

    private static Vec3 front(LivingEntity owner) {
        return owner.getEyePosition().add(owner.getLookAngle().scale(1.3));
    }

    public Shape shape() {
        return Shape.values()[Math.floorMod(entityData.get(SHAPE), Shape.values().length)];
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    public float length() {
        return entityData.get(LENGTH);
    }

    public int lifetime() {
        return entityData.get(LIFETIME);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SHAPE, 0);
        builder.define(COLOR, 0xFFFFFF);
        builder.define(SIZE, 1F);
        builder.define(LENGTH, 0F);
        builder.define(LIFETIME, 20);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (follow != null) {
            if (!follow.isAlive()) {
                discard();
                return;
            }
            Vec3 p = front(follow);
            snapTo(p.x, p.y, p.z, follow.getYRot(), follow.getXRot());
        }
        if (tickCount >= lifetime()) discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
