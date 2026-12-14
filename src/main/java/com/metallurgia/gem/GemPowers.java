package com.metallurgia.gem;

import java.util.List;

import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.power.LegendaryPowers;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.skill.PassiveEffects;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What each gem does. A full armor set (4 pieces of the same gem) gives a lasting effect; a gem
 * weapon adds something to every hit. The fantasy crystals are stronger (and count as legendary).
 */
public final class GemPowers {
    private GemPowers() {}

    /** The gem of a complete 4-piece set, or null. */
    public static @Nullable Metal fullSet(LivingEntity entity) {
        Metal metal = entity.getItemBySlot(EquipmentSlot.CHEST).get(ModDataComponents.CAST_METAL.get());
        return metal != null && metal.isGem() && LegendaryPowers.pieces(entity, metal) >= 4 ? metal : null;
    }

    /** The gems whose set powers the entity has: its gem set, or the crystals of a full fusion set (forging/Fusions). */
    public static List<Metal> fullSets(LivingEntity entity) {
        Metal gem = fullSet(entity);
        if (gem != null) return List.of(gem);
        Metal chest = entity.getItemBySlot(EquipmentSlot.CHEST).get(ModDataComponents.CAST_METAL.get());
        if (!Fusions.isFusion(chest) || LegendaryPowers.pieces(entity, chest) < 4) return List.of();
        return Fusions.powers(chest).stream().filter(Metal::isGem).toList();
    }

    /** Full-set effects, refreshed every second. */
    public static void armorTick(Player player) {
        for (Metal gem : fullSets(player)) switch (gem) {
            case JADE -> effect(player, MobEffects.REGENERATION, 0);
            case RUBY -> effect(player, MobEffects.STRENGTH, 0);
            case SAPPHIRE -> {
                effect(player, MobEffects.WATER_BREATHING, 0);
                effect(player, MobEffects.DOLPHINS_GRACE, 0);
            }
            case TOPAZ -> effect(player, MobEffects.SPEED, 0);
            case EMERALD -> effect(player, MobEffects.HERO_OF_THE_VILLAGE, 0);
            case AMETHYST -> effect(player, MobEffects.NIGHT_VISION, 0);
            case QUARTZ -> effect(player, MobEffects.HASTE, 0);
            case ETHEREAL_CRYSTAL -> {
                effect(player, MobEffects.JUMP_BOOST, 1);
                if (!player.onGround() && player.fallDistance > 3 && !player.isShiftKeyDown()) effect(player, MobEffects.SLOW_FALLING, 0);
            }
            case SOLAR_CRYSTAL -> {
                effect(player, MobEffects.FIRE_RESISTANCE, 0);
                effect(player, MobEffects.NIGHT_VISION, 0);
            }
            case SPIRIT_CRYSTAL -> effect(player, MobEffects.RESISTANCE, 0);
            default -> {
                // blood, void and glacial work when hitting or being hit
            }
        }
    }

    private static void effect(Player player, Holder<MobEffect> effect, int amplifier) {
        PassiveEffects.keep(player, effect, effect == MobEffects.NIGHT_VISION ? 260 : 60, amplifier);
    }

    /** A hit with a gem weapon. */
    public static float onHit(LivingEntity attacker, LivingEntity target, Metal gem, float amount) {
        switch (gem) {
            case JADE -> attacker.heal(1.0F);
            case RUBY -> target.igniteForSeconds(3);
            case SAPPHIRE -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0));
            case TOPAZ, QUARTZ -> amount += 1.0F;
            case AMETHYST -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            case ETHEREAL_CRYSTAL -> target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 20, 0));
            case BLOOD_CRYSTAL -> attacker.heal(amount * 0.2F);
            case VOID_CRYSTAL -> target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
            case SOLAR_CRYSTAL -> {
                target.igniteForSeconds(5);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            }
            case GLACIAL_CRYSTAL -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
            case SPIRIT_CRYSTAL -> target.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0));
            default -> {
            }
        }
        return amount;
    }

    /** A hit taken with a full gem set: blood heals the wearer when hitting (in onHit), void blinks away, glacial freezes the attacker. */
    public static float onHurt(LivingEntity target, DamageSource source, float amount) {
        List<Metal> gems = fullSets(target);
        if (gems.isEmpty() || !(source.getDirectEntity() instanceof LivingEntity attacker) || source.is(DamageTypeTags.IS_PROJECTILE)) return amount;
        // Before the damage: void crystal dodges the hit.
        if (gems.contains(Metal.VOID_CRYSTAL) && target.getRandom().nextFloat() < 0.25F && target.level() instanceof ServerLevel level) {
            // Blinks 3 blocks away from the attacker.
            Vec3 away = target.position().subtract(attacker.position()).multiply(1, 0, 1).normalize().scale(3);
            target.teleportTo(target.getX() + away.x, target.getY(), target.getZ() + away.z);
            level.sendParticles(ParticleTypes.PORTAL, target.getX(), target.getY(1), target.getZ(), 20, 0.3, 0.5, 0.3, 0.1);
            level.playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 1.2F);
            return 0;
        }
        return amount;
    }

    /** After a hit really dealt damage (not blocked or ignored): blood crystal steals health, glacial crystal slows the attacker. */
    public static void afterDamage(LivingEntity target, DamageSource source, float baseAmount, float amount, boolean blocked) {
        if (blocked || amount <= 0 || !(source.getDirectEntity() instanceof LivingEntity attacker)) return;
        if (fullSets(attacker).contains(Metal.BLOOD_CRYSTAL)) attacker.heal(amount * 0.15F);
        if (!source.is(DamageTypeTags.IS_PROJECTILE) && fullSets(target).contains(Metal.GLACIAL_CRYSTAL)) {
            attacker.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
        }
    }

    /** True if this item is made of a gem (for onHit). */
    public static @Nullable Metal gemOf(ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        return metal != null && metal.isGem() ? metal : null;
    }
}
