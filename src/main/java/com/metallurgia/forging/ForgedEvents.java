package com.metallurgia.forging;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalStats;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Combat rules of forged weapons and armor (phase 11 and 12), done with game events:
 * weapon specials (critical, armor piercing, backstab, stun, dismount), metal effects
 * (brasanium fire, silver vs undead, umbralium lifesteal), the two-handed penalty and the
 * silver armor's protection against undead.
 */
public final class ForgedEvents {
    private static final Identifier TWO_HANDED = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "two_handed_penalty");

    public static void register() {
        Sharpening.register();
        HorseGear.register();
        VillagerOrders.register();
        Bleeding.register();
        // Damage changes are applied by LivingEntityMixin, which calls modifyDamage.
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(player -> {
            updateTwoHanded(player);
            updateHeavy(player);
                        if (server.getTickCount() % 20 == 0) metalEffects(player);
            if (server.getTickCount() % 4 == 0) LegendaryPowers.auraTick(player); // full legendary armor: particles
        }));
    }

    private static ForgedKind kindOf(ItemStack stack) {
        return stack.getItem() instanceof ForgedItem forged ? forged.kind() : null;
    }

    /** Changes the damage a living entity is about to take (called from LivingEntityMixin). */
        public static float modifyDamage(LivingEntity target, DamageSource source, float amount) {
        // Esperite armor may save the target from a deadly hit (after every other change).
        return LegendaryPowers.onHurt(target, com.metallurgia.gem.GemPowers.onHurt(target, source,
                com.metallurgia.accessory.Accessories.modifyDamage(target, source, changeDamage(target, source, amount))));
    }

    private static float changeDamage(LivingEntity target, DamageSource source, float amount) {

        // Silver armor: each piece reduces damage from undead attackers.
        if (source.getEntity() instanceof LivingEntity attacker && attacker.is(EntityTypeTags.UNDEAD)) {
            float protection = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                MetalStats stats = statsOf(target, target.getItemBySlot(slot));
                if (stats != null) protection += stats.undeadProtection();
            }
            amount *= Math.max(0, 1 - protection);
        }

        // Forged arrows: silver ones hurt undead more.
        if (source.getDirectEntity() instanceof ForgedArrowEntity arrow) amount *= arrow.damageMultiplier(target);

        // Weapon specials only for direct melee hits by a living attacker.
        if (!(source.getDirectEntity() instanceof LivingEntity attacker)) {
            return amount;
        }
        ItemStack weapon = attacker.getMainHandItem();
        ForgedKind kind = kindOf(weapon);
        if (kind != null && kind.category == ForgedKind.Category.WEAPON) {
            switch (kind.special) {
                case ARMOR_PIERCING -> amount *= 1 + Math.min(0.3F, target.getArmorValue() / 40F);
                case BACKSTAB -> {
                    Vec3 look = target.getLookAngle();
                    Vec3 toTarget = target.position().subtract(attacker.position()).normalize();
                    if (look.dot(toTarget) > 0.5) amount *= 2; // attacker is behind the target
                }
                                case STUN -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
                case REAP -> attacker.heal(amount * 0.1F); // scythe
                case CLEAVE -> { // cleaver: bites through some armor, and the cut bleeds
                    amount *= 1 + Math.min(0.2F, target.getArmorValue() / 50F);
                    Bleeding.apply(target, 3);
                }
                case DUAL -> { // claws: one in each hand
                    if (kindOf(attacker.getOffhandItem()) == ForgedKind.CLAWS) amount += 2.0F;
                }
                case CHARGE -> { // lance on horseback, faster = harder
                    if (attacker.getVehicle() != null) amount *= 1.0F + (float) Math.min(1.0, attacker.getVehicle().getDeltaMovement().horizontalDistance() * 4);
                }
                case DOUBLE -> { // the second blade
                    if (attacker.getRandom().nextFloat() < 0.25F) amount *= 1.5F;
                }
                case DISMOUNT -> {
                    target.stopRiding();
                    target.ejectPassengers();
                }
                case CRITICAL -> { // katana: 25% chance of a critical hit (+50%)
                    if (attacker.getRandom().nextFloat() < 0.25F) {
                        amount *= 1.5F;
                        if (target.level() instanceof ServerLevel level) {
                            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(), 10, 0.3, 0.3, 0.3, 0.2);
                        }
                    }
                }
                default -> {
                }
            }
            MetalStats stats = statsOf(attacker, weapon);
            if (stats != null) {
                if (stats.undeadMultiplier() != 1 && target.is(EntityTypeTags.UNDEAD)) amount *= stats.undeadMultiplier();
                if (stats.fireSeconds() > 0) target.igniteForSeconds(stats.fireSeconds());
                if (stats.lifesteal() > 0) attacker.heal(amount * stats.lifesteal());
                // Luminium: what it hits glows (seen through walls) for a few seconds.
                if (weapon.get(ModDataComponents.CAST_METAL.get()) == Metal.LUMINIUM) target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100));
            }
        }
        // Any forged weapon or tool: a sharpened edge (grindstone) and fire/frost runes.
        if (kind != null) {
            amount += Sharpening.useEdge(weapon);
            Runes.onHit(weapon, target);
            Metal legendary = weapon.get(ModDataComponents.CAST_METAL.get());
            if (legendary != null && legendary.isLegendary()) amount = LegendaryPowers.onHit(attacker, target, legendary, amount);
            for (Metal power : Fusions.powers(legendary)) { // a fusion hits with the powers of both of its materials
                amount = power.isGem() ? com.metallurgia.gem.GemPowers.onHit(attacker, target, power, amount) : LegendaryPowers.onHit(attacker, target, power, amount);
            }
            Metal gem = com.metallurgia.gem.GemPowers.gemOf(weapon);
            if (gem != null) amount = com.metallurgia.gem.GemPowers.onHit(attacker, target, gem, amount); // gem weapons
        }
        // Stiletto in the off hand adds a quick extra stab to every main-hand hit.
        if (kindOf(attacker.getOffhandItem()) == ForgedKind.STILETTO && kind != ForgedKind.STILETTO) {
            amount += 1.5F;
        }
        return amount;
    }

    private static MetalStats statsOf(LivingEntity holder, ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null || !(stack.getItem() instanceof ForgedItem)) return null;
        return ForgedStats.stats(holder.level().registryAccess(), metal);
    }

    /**
     * Effects of special metals, refreshed every second:
     * - orichalcum armor (helmet, or 2+ pieces): breathe under water;
     * - a luminium tool or weapon in hand: night vision.
     */
    private static void metalEffects(Player player) {
        LegendaryPowers.armorTick(player);
        com.metallurgia.gem.GemPowers.armorTick(player); // full gem armor sets
        int orichalcum = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = player.getItemBySlot(slot);
            if (armor.getItem() instanceof ForgedItem && armor.get(ModDataComponents.CAST_METAL.get()) == Metal.ORICHALCUM) {
                orichalcum += slot == EquipmentSlot.HEAD ? 2 : 1;
            }
        }
        if (orichalcum >= 2) player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, true));
        for (ItemStack held : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
            if (held.getItem() instanceof ForgedItem && held.get(ModDataComponents.CAST_METAL.get()) == Metal.LUMINIUM) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
                break;
            }
        }
    }

    /** Two-handed weapons attack 50% slower while the off hand holds something. */
    private static final Identifier HEAVY = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "heavy_weapon");

    /** Holding a heavy throwing weapon (anchor, thunder hammer, throwing axe) makes you 10% slower. */
    private static void updateHeavy(Player player) {
        boolean heavy = kindOf(player.getMainHandItem()) instanceof ForgedKind kind && kind.special == ForgedKind.Special.HEAVY;
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (heavy && !speed.hasModifier(HEAVY)) speed.addTransientModifier(new AttributeModifier(HEAVY, -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else if (!heavy && speed.hasModifier(HEAVY)) speed.removeModifier(HEAVY);
    }

    private static void updateTwoHanded(Player player) {
        ForgedKind kind = kindOf(player.getMainHandItem());
        boolean penalty = kind != null && kind.twoHanded && !player.getOffhandItem().isEmpty();
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed == null) return;
        if (penalty && !speed.hasModifier(TWO_HANDED)) {
            speed.addTransientModifier(new AttributeModifier(TWO_HANDED, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (!penalty && speed.hasModifier(TWO_HANDED)) {
            speed.removeModifier(TWO_HANDED);
        }
    }

    private ForgedEvents() {}
}
