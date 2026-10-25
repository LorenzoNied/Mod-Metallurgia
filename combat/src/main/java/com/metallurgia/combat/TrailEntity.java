package com.metallurgia.combat;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * The glowing trail of a strike (a slash arc, a thrust line, a ring around you, a shockwave on the
 * ground), drawn by client.TrailRenderer with textures/entity/trail. Lives a few ticks, not saved.
 */
public class TrailEntity extends Entity {
    private static final EntityDataAccessor<Integer> SHAPE = SynchedEntityData.defineId(TrailEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(TrailEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(TrailEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TILT = SynchedEntityData.defineId(TrailEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(TrailEntity.class, EntityDataSerializers.INT);

    public TrailEntity(EntityType<? extends TrailEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void spawn(ServerLevel level, com.metallurgia.combat.api.Moveset.Trail shape, Vec3 pos, float yRot, float xRot, float size, float tilt, int color, int lifetime) {
        if (shape == com.metallurgia.combat.api.Moveset.Trail.NONE) return;
        TrailEntity trail = new TrailEntity(MetallurgiaCombat.TRAIL, level);
        trail.entityData.set(SHAPE, shape.ordinal());
        trail.entityData.set(COLOR, color);
        trail.entityData.set(SIZE, size);
        trail.entityData.set(TILT, tilt);
        trail.entityData.set(LIFETIME, lifetime);
        trail.snapTo(pos.x, pos.y, pos.z, yRot, xRot);
        level.addFreshEntity(trail);
    }

    public com.metallurgia.combat.api.Moveset.Trail shape() {
        var shapes = com.metallurgia.combat.api.Moveset.Trail.values();
        return shapes[Math.floorMod(entityData.get(SHAPE), shapes.length)];
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    public float tilt() {
        return entityData.get(TILT);
    }

    public int lifetime() {
        return entityData.get(LIFETIME);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SHAPE, 0);
        builder.define(COLOR, 0xFFFFFF);
        builder.define(SIZE, 2F);
        builder.define(TILT, 0F);
        builder.define(LIFETIME, 6);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount >= lifetime()) discard();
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
