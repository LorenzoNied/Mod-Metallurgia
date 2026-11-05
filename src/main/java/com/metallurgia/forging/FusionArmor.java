package com.metallurgia.forging;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.skill.PassiveEffects;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The armor of the fusions (crystals and magic minerals), on top of the full-set effects of their two materials:
 * - every fusion piece: +2 hearts (also mixing pieces of different fusions);
 * - 4 pieces of the same fusion: Regeneration I, Strength I and Resistance I, plus the fusion's own power:
 * <pre>
 *  astral crystal     Speed II, Jump Boost III, no fall damage
 *  animic crystal     Resistance II, Regeneration II, steals 30% of the damage dealt as health (15% from blood + 15%)
 *  prismatic crystal  Absorption II renewed every 30 s, Regeneration II under the sun
 *  ascendite          Resistance II, Regeneration II, the esperite "do not die" every 30 s (LegendaryPowers.onHurt)
 *  valorite           Strength III, Haste II
 *  cataclysmite       Strength II, Speed II, lightning on whoever hits you (once every 5 s)
 *  infernite          Strength II, whoever hits you catches fire, lava and fire heal you
 * </pre>
 */
public final class FusionArmor {
    private FusionArmor() {}

    /** Health per fusion armor piece (2 hearts). */
    public static final double HEALTH_PER_PIECE = 4.0;
    private static final Identifier HEALTH = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "fusion_armor_health");
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<UUID, Long> LAST_BOLT = new HashMap<>(); // cataclysmite: last lightning on an attacker

    /** The fusion of a complete 4-piece set of one fusion, or null. */
    public static @Nullable Metal fullSet(LivingEntity entity) {
        Metal chest = entity.getItemBySlot(EquipmentSlot.CHEST).get(ModDataComponents.CAST_METAL.get());
        return Fusions.isFusion(chest) && LegendaryPowers.pieces(entity, chest) >= 4 ? chest : null;
    }

    /** How many fusion armor pieces (of any fusion) the entity wears. */
    public static int fusionPieces(LivingEntity entity) {
        int count = 0;
        for (EquipmentSlot slot : ARMOR) {
            ItemStack armor = entity.getItemBySlot(slot);
            if (armor.getItem() instanceof ForgedItem && Fusions.isFusion(armor.get(ModDataComponents.CAST_METAL.get()))) count++;
        }
        return count;
    }

    /** Every second (from LegendaryPowers.armorTick): the extra hearts and the full-set effects. */
    public static void tick(Player player) {
        updateHealth(player);
        Metal set = fullSet(player);
        if (set == null) return;
        int strength = 0, resistance = 0, regeneration = 0;
        switch (set) {
            case ASTRAL_CRYSTAL -> {
                effect(player, MobEffects.SPEED, 1);
                effect(player, MobEffects.JUMP_BOOST, 2);
            }
            case ANIMIC_CRYSTAL -> {
                resistance = 1;
                regeneration = 1;
            }
            case PRISMATIC_CRYSTAL -> {
                if (!player.hasEffect(MobEffects.ABSORPTION)) player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 1, true, false, true));
                if (player.level().isBrightOutside() && player.level().canSeeSky(player.blockPosition())) regeneration = 1;
            }
            case ASCENDITE -> {
                resistance = 1;
                regeneration = 1;
            }
            case VALORITE -> {
                strength = 2;
                effect(player, MobEffects.HASTE, 1);
            }
            case CATACLYSMITE -> {
                strength = 1;
                effect(player, MobEffects.SPEED, 1);
            }
            case INFERNITE -> {
                strength = 1;
                if (player.isInLava() || player.isOnFire()) player.heal(2.0F);
            }
            default -> { }
        }
        effect(player, MobEffects.STRENGTH, strength);
        effect(player, MobEffects.RESISTANCE, resistance);
        effect(player, MobEffects.REGENERATION, regeneration);
    }

    /** +2 hearts per fusion piece. Saved with the player, so the extra health is still there after logging back in. */
    static void updateHealth(Player player) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) return;
        double value = fusionPieces(player) * HEALTH_PER_PIECE;
        AttributeModifier current = attribute.getModifier(HEALTH);
        if (current == null ? value == 0 : current.amount() == value) return;
        attribute.removeModifier(HEALTH);
        if (value > 0) attribute.addPermanentModifier(new AttributeModifier(HEALTH, value, AttributeModifier.Operation.ADD_VALUE));
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    /** Damage the target is about to take: astral falls, animic steals health, cataclysmite and infernite strike back. */
    public static float onHurt(LivingEntity target, DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof LivingEntity attacker && fullSet(attacker) == Metal.ANIMIC_CRYSTAL) {
            attacker.heal(amount * 0.15F); // + 15% from the blood crystal set (GemPowers) = 30%
        }
        Metal set = fullSet(target);
        if (set == null) return amount;
        if (set == Metal.ASTRAL_CRYSTAL && source.is(DamageTypeTags.IS_FALL)) return 0;
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == target || !(target.level() instanceof ServerLevel level)) return amount;
        if (set == Metal.INFERNITE) {
            attacker.igniteForSeconds(5);
            level.sendParticles(ParticleTypes.FLAME, attacker.getX(), attacker.getY(0.5), attacker.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
        }
        if (set == Metal.CATACLYSMITE) {
            long now = level.getGameTime();
            Long last = LAST_BOLT.get(target.getUUID());
            if (last == null || now - last >= 100) {
                LAST_BOLT.put(target.getUUID(), now);
                // Only the look of a lightning bolt (a real one would also hit the wearer, right next to the attacker) and its damage on the attacker.
                var bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    bolt.snapTo(attacker.getX(), attacker.getY(), attacker.getZ());
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                attacker.hurtServer(level, level.damageSources().lightningBolt(), 6.0F);
                attacker.igniteForSeconds(3);
            }
        }
        return amount;
    }

    private static void effect(Player player, Holder<MobEffect> effect, int amplifier) {
        PassiveEffects.keep(player, effect, 260, amplifier);
    }
}
