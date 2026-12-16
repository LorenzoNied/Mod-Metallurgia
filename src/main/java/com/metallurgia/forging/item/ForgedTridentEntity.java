package com.metallurgia.forging.item;

import java.util.Collection;
import java.util.List;

import com.metallurgia.forging.ForgedKind;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModEntities;
import com.metallurgia.registry.ModItems;
import com.metallurgia.skill.Element;
import com.metallurgia.skill.ElementEffects;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * A thrown forged trident. It flies and comes back like the vanilla trident (Loyalty), but:
 * - it keeps the forged item, sent to the clients so it is drawn with the mod's own model and metal;
 * - its damage comes from the item (the melee damage of the forged trident, minus the 1 of the bare hand);
 * - on its first hit (a creature or a block) it bursts with the element of its metal, radius {@link #BURST_RADIUS}:
 *   fire burns, ice freezes, lightning calls a bolt, water pushes, wind lifts... (see {@link ElementEffects#hit}).
 *   Metals without an element do not burst.
 * The vanilla ThrownTrident cannot be reused: its constructors always make a vanilla "trident" entity.
 */
public class ForgedTridentEntity extends AbstractArrow {
    /** The forged item, synced so the client can draw it. */
    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(ForgedTridentEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Byte> DATA_LOYALTY = SynchedEntityData.defineId(ForgedTridentEntity.class, EntityDataSerializers.BYTE);
    /** Radius of the element burst, in blocks. */
    public static final double BURST_RADIUS = 3.0;
    /** Burst damage, as a share of the throw damage. */
    public static final float BURST_SHARE = 0.25F;
    /** Throw damage when the item carries no attack damage (vanilla trident: 8). */
    private static final float DEFAULT_DAMAGE = 8.0F;

    private boolean dealtDamage = false;
    private boolean burst = false;
    public int clientSideReturnTridentTickCount;

    public ForgedTridentEntity(EntityType<? extends ForgedTridentEntity> type, Level level) {
        super(type, level);
    }

    /** Thrown by a player (the factory used by Projectile.spawnProjectileFromRotation). */
    public ForgedTridentEntity(Level level, LivingEntity owner, ItemStack trident) {
        super(ModEntities.FORGED_TRIDENT.get(), owner, level, trident, null);
        entityData.set(DATA_ITEM, trident.copyWithCount(1));
        entityData.set(DATA_LOYALTY, loyaltyOf(trident));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM, ItemStack.EMPTY);
        builder.define(DATA_LOYALTY, (byte) 0);
    }

    /** The forged trident as it is drawn (on both sides). */
    public ItemStack item() {
        ItemStack stack = entityData.get(DATA_ITEM);
        return stack.isEmpty() ? getDefaultPickupItem() : stack;
    }

    public @Nullable Metal metal() {
        return item().get(ModDataComponents.CAST_METAL.get());
    }

    /** Throw damage: the attack damage the item adds in the main hand (its melee damage minus the bare hand). */
    public float throwDamage() {
        double damage = item().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .compute(Attributes.ATTACK_DAMAGE, 0.0, EquipmentSlot.MAINHAND);
        return damage > 0 ? (float) damage : DEFAULT_DAMAGE;
    }

    @Override
    public void tick() {
        if (inGroundTime > 4) dealtDamage = true;
        Entity owner = getOwner();
        int loyalty = entityData.get(DATA_LOYALTY);
        if (loyalty > 0 && (dealtDamage || isNoPhysics()) && owner != null) {
            if (!isAcceptableReturnOwner()) {
                if (level() instanceof ServerLevel server && pickup == AbstractArrow.Pickup.ALLOWED) spawnAtLocation(server, getPickupItem(), 0.1F);
                discard();
            } else {
                if (!(owner instanceof Player) && position().distanceTo(owner.getEyePosition()) < owner.getBbWidth() + 1.0) {
                    discard();
                    return;
                }
                setNoPhysics(true);
                Vec3 toOwner = owner.getEyePosition().subtract(position());
                setPosRaw(getX(), getY() + toOwner.y * 0.015 * loyalty, getZ());
                setDeltaMovement(getDeltaMovement().scale(0.95).add(toOwner.normalize().scale(0.05 * loyalty)));
                if (clientSideReturnTridentTickCount == 0) playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
                clientSideReturnTridentTickCount++;
            }
        }
        super.tick();
    }

    private boolean isAcceptableReturnOwner() {
        Entity owner = getOwner();
        return owner != null && owner.isAlive() && (!(owner instanceof ServerPlayer) || !owner.isSpectator());
    }

    @Override
    protected @Nullable EntityHitResult findHitEntity(Vec3 from, Vec3 to) {
        return dealtDamage ? null : super.findHitEntity(from, to);
    }

    @Override
    protected Collection<EntityHitResult> findHitEntities(Vec3 from, Vec3 to) {
        EntityHitResult hit = findHitEntity(from, to);
        return hit != null ? List.of(hit) : List.of();
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        Entity target = hitResult.getEntity();
        float damage = throwDamage();
        Entity thrower = getOwner();
        DamageSource source = damageSources().trident(this, thrower == null ? this : thrower);
        if (level() instanceof ServerLevel server) damage = EnchantmentHelper.modifyDamage(server, getWeaponItem(), target, source, damage);
        dealtDamage = true;
        boolean hurt = target.hurtOrSimulate(source, damage);
        if (hurt) {
            if (level() instanceof ServerLevel server) {
                EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(server, target, source, getWeaponItem(), weapon -> kill(server));
            }
            if (target instanceof LivingEntity living) {
                doKnockback(living, source);
                doPostHurtEffects(living);
            }
        }
        burst(target.position().add(0, target.getBbHeight() / 2, 0), damage);
        if (target.projectileReceivesSideEffectsOnHit(hurt)) {
            playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);
            deflect(ProjectileDeflection.REVERSE, target, this.owner, false, new Vec3(0.02, 0.2, 0.02));
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        burst(hitResult.getLocation(), throwDamage());
    }

    /** The element burst of the metal, once per throw, on the server. */
    private void burst(Vec3 at, float throwDamage) {
        if (burst || isNoPhysics() || !(level() instanceof ServerLevel server)) return;
        burst = true;
        Element element = Element.of(metal());
        if (element == Element.NONE) return;
        LivingEntity attacker = getOwner() instanceof LivingEntity living ? living : null;
        if (attacker == null) return; // the burst hits on behalf of whoever threw it
        var hit = ElementEffects.burst(server, attacker, at, BURST_RADIUS, element, throwDamage * BURST_SHARE);
        // burst() calls a bolt only when it hit someone; a lightning trident always calls one where it lands.
        if (element == Element.LIGHTNING && hit.isEmpty()) ElementEffects.lightning(server, at, attacker);
    }

    @Override
    public ItemStack getWeaponItem() {
        return getPickupItemStackOrigin();
    }

    @Override
    protected boolean tryPickup(Player player) {
        return super.tryPickup(player) || isNoPhysics() && ownedBy(player) && player.getInventory().add(getPickupItem());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.FORGED.get(ForgedKind.FORGED_TRIDENT).get());
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    public void playerTouch(Player player) {
        if (ownedBy(player) || getOwner() == null) super.playerTouch(player);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        dealtDamage = input.getBooleanOr("DealtDamage", false);
        burst = input.getBooleanOr("Burst", false);
        ItemStack stack = getPickupItemStackOrigin();
        entityData.set(DATA_ITEM, stack.copyWithCount(1));
        entityData.set(DATA_LOYALTY, loyaltyOf(stack));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("DealtDamage", dealtDamage);
        output.putBoolean("Burst", burst);
    }

    private byte loyaltyOf(ItemStack stack) {
        return level() instanceof ServerLevel server
                ? (byte) com.metallurgia.platform.Clamp.clamp(EnchantmentHelper.getTridentReturnToOwnerAcceleration(server, stack, this), 0, 127)
                : 0;
    }

    @Override
    public void tickDespawn() {
        if (pickup != AbstractArrow.Pickup.ALLOWED || entityData.get(DATA_LOYALTY) <= 0) super.tickDespawn();
    }

    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }

    @Override
    public boolean shouldRender(double camX, double camY, double camZ) {
        return true;
    }
}
