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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Combat rules of forged weapons and armor (phase 11 and 12), done with game events:
 * weapon specials (critical, armor piercing, backstab, stun, dismount), metal effects
 * (brasanium fire, silver vs undead, umbralium lifesteal), the two-handed penalty and the
 * silver armor's protection against undead.
 */
public final class ForgedEvents {
    private static final Identifier TWO_HANDED = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "two_handed_penalty");

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ForgedEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(ForgedEvents::onCritical);
        NeoForge.EVENT_BUS.addListener(ForgedEvents::onPlayerTick);
    }

    private static ForgedKind kindOf(ItemStack stack) {
        return stack.getItem() instanceof ForgedItem forged ? forged.kind() : null;
    }

    /** Katana: a 25% chance to turn a normal hit into a critical hit. */
    private static void onCritical(CriticalHitEvent event) {
        ForgedKind kind = kindOf(event.getEntity().getMainHandItem());
        if (kind != null && kind.special == ForgedKind.Special.CRITICAL && !event.isCriticalHit()
                && event.getEntity().getRandom().nextFloat() < 0.25F) {
            event.setCriticalHit(true);
        }
    }

    private static void onDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        float amount = event.getAmount();

        // Silver armor: each piece reduces damage from undead attackers.
        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker.is(EntityTypeTags.UNDEAD)) {
            float protection = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                MetalStats stats = statsOf(target, target.getItemBySlot(slot));
                if (stats != null) protection += stats.undeadProtection();
            }
            amount *= Math.max(0, 1 - protection);
        }

        // Weapon specials only for direct melee hits by a living attacker.
        if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker)) {
            event.setAmount(amount);
            return;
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
                case DISMOUNT -> {
                    target.stopRiding();
                    target.ejectPassengers();
                }
                default -> {
                }
            }
            MetalStats stats = statsOf(attacker, weapon);
            if (stats != null) {
                if (stats.undeadMultiplier() != 1 && target.is(EntityTypeTags.UNDEAD)) amount *= stats.undeadMultiplier();
                if (stats.fireSeconds() > 0) target.igniteForSeconds(stats.fireSeconds());
                if (stats.lifesteal() > 0) attacker.heal(amount * stats.lifesteal());
            }
        }
        // Stiletto in the off hand adds a quick extra stab to every main-hand hit.
        if (kindOf(attacker.getOffhandItem()) == ForgedKind.STILETTO && kind != ForgedKind.STILETTO) {
            amount += 1.5F;
        }
        event.setAmount(amount);
    }

    private static MetalStats statsOf(LivingEntity holder, ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null || !(stack.getItem() instanceof ForgedItem)) return null;
        return ForgedStats.stats(holder.level().registryAccess(), metal);
    }

    /** Two-handed weapons attack 50% slower while the off hand holds something. */
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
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
