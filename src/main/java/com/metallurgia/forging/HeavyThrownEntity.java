package com.metallurgia.forging;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModEntities;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A thrown heavy weapon. It falls fast (it is heavy) and on impact:
 * - anchor: a shockwave around it (damage and push), then it stays there on its chain until the
 *   thrower sneaks: it is pulled back, dragging the creatures next to it, and returns to the inventory;
 * - thunder hammer: a smaller shockwave (and lightning if it is fulgurite or tempestite), then it flies back;
 * - throwing axe: goes through up to 2 creatures and drops where it lands.
 * Legendary metals and gems add their powers to every creature hit.
 */
public class HeavyThrownEntity extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Boolean> ANCHORED = SynchedEntityData.defineId(HeavyThrownEntity.class, EntityDataSerializers.BOOLEAN);
    private int pierced, anchoredTicks;

    public HeavyThrownEntity(EntityType<? extends HeavyThrownEntity> type, Level level) {
        super(type, level);
    }

    public HeavyThrownEntity(Level level, LivingEntity owner, ItemStack weapon) {
        super(ModEntities.HEAVY_THROWN.get(), owner, level, weapon);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANCHORED, false);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FORGED.get(ForgedKind.ANCHOR).get();
    }

    public ForgedKind kind() {
        return getItem().getItem() instanceof ForgedItem forged ? forged.kind() : ForgedKind.ANCHOR;
    }

    public boolean anchored() {
        return entityData.get(ANCHORED);
    }

    @Override
    protected double getDefaultGravity() {
        return kind() == ForgedKind.ANCHOR ? 0.08 : 0.05;
    }

    /** The weapon's attack damage (player base 1 + its modifier). */
    private float damage() {
        ItemAttributeModifiers modifiers = getItem().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        double amount = 1;
        for (var entry : modifiers.modifiers()) {
            if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) amount += entry.modifier().amount();
        }
        return (float) amount;
    }

    @Override
    public void tick() {
        if (!anchored()) {
            super.tick();
            return;
        }
        // On the chain: draw it, and pull back while the thrower sneaks.
        anchoredTicks++;
        Entity owner = getOwner();
        if (level().isClientSide()) {
            if (owner != null && tickCount % 2 == 0) {
                Vec3 from = position(), to = owner.position().add(0, 1.0, 0);
                for (int i = 1; i < 10; i++) {
                    Vec3 p = from.lerp(to, i / 10.0);
                    level().addParticle(new DustParticleOptions(0x5A5A5A, 0.6F), p.x, p.y, p.z, 0, 0, 0);
                }
            }
            return;
        }
        if (!(owner instanceof Player player) || !player.isAlive() || player.level() != level() || distanceTo(player) > 48 || anchoredTicks > 20 * 60) {
            if (!(owner instanceof Player p && p.isCreative())) Block.popResource(level(), blockPosition(), getItem().copyWithCount(1));
            discard();
            return;
        }
        if (!player.isShiftKeyDown()) return;
        Vec3 pull = player.position().add(0, 1.0, 0).subtract(position());
        if (pull.length() < 1.5) {
            returnTo(player);
            return;
        }
        Vec3 step = pull.normalize().scale(0.9);
        for (LivingEntity dragged : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.5), e -> e != player)) {
            dragged.setDeltaMovement(step);
            dragged.needsSync = true;
        }
        setPos(position().add(step));
        if (tickCount % 4 == 0) level().playSound(null, blockPosition(), SoundEvents.CHAIN_STEP, SoundSource.PLAYERS, 0.8F, 0.8F);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (level().isClientSide() || !(hit.getEntity() instanceof LivingEntity target) || target == getOwner()) return;
        strike(target, damage());
        pierced++;
        if (kind() != ForgedKind.THROWING_AXE) impact();
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level().isClientSide()) return;
        if (hit.getType() == HitResult.Type.BLOCK) {
            if (kind() == ForgedKind.THROWING_AXE) {
                drop();
            } else if (!anchored() && isAlive()) {
                impact();
            }
        } else if (kind() == ForgedKind.THROWING_AXE && pierced >= 2) {
            drop();
        }
    }

    /** One hit: the weapon's damage plus its metal or gem power. */
    private void strike(LivingEntity target, float amount) {
        Metal metal = getItem().get(ModDataComponents.CAST_METAL.get());
        if (metal != null && getOwner() instanceof LivingEntity owner) {
            if (metal.isLegendary()) amount = LegendaryPowers.onHit(owner, target, metal, amount);
            if (metal.isGem()) amount = com.metallurgia.gem.GemPowers.onHit(owner, target, metal, amount);
        }
        target.hurt(damageSources().thrown(this, getOwner()), amount);
    }

    /** The heavy landing: a shockwave, then the anchor holds and the hammer flies back. */
    private void impact() {
        if (!(level() instanceof ServerLevel level)) return;
        double radius = kind() == ForgedKind.ANCHOR ? 3.0 : 2.5;
        for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius), e -> e != getOwner() && e.isAlive())) {
            strike(near, damage() * 0.6F);
            near.knockback(1.2, getX() - near.getX(), getZ() - near.getZ(), damageSources().thrown(this, getOwner()), damage());
            near.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
        }
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 2, 0.5, 0.1, 0.5, 0);
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 20, radius / 2, 0.1, radius / 2, 0.05);
        level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.6F);
        Metal metal = getItem().get(ModDataComponents.CAST_METAL.get());
        if (kind() == ForgedKind.THUNDER_HAMMER) {
            if (metal == Metal.FULGURITE || metal == Metal.TEMPESTITE) {
                LightningBolt bolt = net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    bolt.snapTo(getX(), getY(), getZ());
                    if (getOwner() instanceof ServerPlayer player) bolt.setCause(player);
                    level.addFreshEntity(bolt);
                }
            }
            if (getOwner() instanceof Player player) returnTo(player);
            else drop();
        } else {
            entityData.set(ANCHORED, true); // the anchor holds on its chain
            setDeltaMovement(Vec3.ZERO);
            setNoGravity(true);
        }
    }

    private void returnTo(Player player) {
        if (!player.isCreative()) player.getInventory().placeItemBackInInventory(getItem().copyWithCount(1), Prediction.SERVER_ONLY);
        level().playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 0.6F);
        discard();
    }

    private void drop() {
        if (!(getOwner() instanceof Player player && player.isCreative())) Block.popResource(level(), blockPosition(), getItem().copyWithCount(1));
        discard();
    }
}
