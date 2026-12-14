package com.metallurgia.forging.item;

import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.power.ArrowPowers;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalStats;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModEntities;
import com.metallurgia.registry.ModItems;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

/**
 * A flying forged arrow. Its metal (kept on the arrow item it gives back) sets the damage and a
 * special effect: brasanium sets the target on fire, silver hurts undead more, umbralium heals
 * the archer, luminium makes the target glow, and light mithril falls less (flies farther).
 */
public class ForgedArrowEntity extends AbstractArrow {
    private static final EntityDataAccessor<ItemStack> DATA_VISUAL_ITEM =
            SynchedEntityData.defineId(ForgedArrowEntity.class, EntityDataSerializers.ITEM_STACK);
    private double forgedDamage = 2.0; // base damage set from the metal (the game keeps no getter for it)

    /** Base damage of this arrow (2 for a vanilla arrow). */
    public double forgedDamage() {
        return forgedDamage;
    }

    public ForgedArrowEntity(EntityType<? extends ForgedArrowEntity> type, Level level) {
        super(type, level);
    }

    public ForgedArrowEntity(Level level, LivingEntity owner, ItemStack pickup, @Nullable ItemStack weapon) {
        super(ModEntities.FORGED_ARROW.get(), owner, level, pickup, weapon);
        entityData.set(DATA_VISUAL_ITEM, pickup.copyWithCount(1));
        applyMetal();
    }

    public ForgedArrowEntity(Level level, double x, double y, double z, ItemStack pickup, @Nullable ItemStack weapon) {
        super(ModEntities.FORGED_ARROW.get(), x, y, z, level, pickup, weapon);
        entityData.set(DATA_VISUAL_ITEM, pickup.copyWithCount(1));
        applyMetal();
    }

    public @Nullable Metal metal() {
        return visualItem().get(ModDataComponents.CAST_METAL.get());
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VISUAL_ITEM, ItemStack.EMPTY);
    }

    /** Full ammunition components reach all observing clients. */
    public ItemStack visualItem() {
        ItemStack visual = entityData.get(DATA_VISUAL_ITEM);
        return visual.isEmpty() ? getPickupItemStackOrigin() : visual;
    }

    @Override protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        entityData.set(DATA_VISUAL_ITEM, getPickupItemStackOrigin().copyWithCount(1));
    }

    /** Base damage 2 (like a vanilla arrow) plus 40% of the metal's attack bonus. */
    private void applyMetal() {
        MetalStats stats = stats();
        if (stats != null) {
            forgedDamage = 2.0 + stats.attackBonus() * 0.4;
            setBaseDamage(forgedDamage);
        }
        ArrowPowers.onShot(this);
    }

    /** Set on a will arrow once it has split (and on the arrows it split into), so it does not split again. */
    public boolean split;
    /** The metal's element and strength, worked out once by {@link ArrowPowers} (null: not yet). */
    public com.metallurgia.skill.@Nullable Element powerElement;
    public int powerStrength;

    /** Whether the arrow is stuck in a block (for {@link ArrowPowers}). */
    public boolean stuck() {
        return isInGround();
    }

    /** One of the arrows this one is made of (for the copies a will arrow splits into). */
    public ItemStack arrowItem() {
        return getPickupItemStackOrigin().copyWithCount(1);
    }

    @Override
    public void tick() {
        super.tick();
        ArrowPowers.tick(this);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        ArrowPowers.onHitBlock(this, hit.getLocation());
    }

    private @Nullable MetalStats stats() {
        Metal metal = metal();
        return metal == null ? null : ForgedStats.stats(level().registryAccess(), metal);
    }

    /** Damage multiplier against this target (silver vs undead). Used by ForgedEvents. */
    public float damageMultiplier(LivingEntity target) {
        MetalStats stats = stats();
        return stats != null && stats.undeadMultiplier() != 1 && target.is(EntityTypeTags.UNDEAD) ? stats.undeadMultiplier() : 1F;
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        ArrowPowers.onHitEntity(this, target); // the power of the metal's element
        MetalStats stats = stats();
        if (stats == null) return;
        if (stats.fireSeconds() > 0) target.igniteForSeconds(stats.fireSeconds());
        if (stats.lifesteal() > 0 && getOwner() instanceof LivingEntity archer) archer.heal((float) forgedDamage * stats.lifesteal() * 2);
        if (metal() == Metal.LUMINIUM) target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100));
    }

    @Override
    protected double getDefaultGravity() {
        return metal() == Metal.MITHRIL ? 0.035 : super.getDefaultGravity();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.FORGED_ARROW.get());
    }
}
