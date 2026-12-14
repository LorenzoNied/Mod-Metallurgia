package com.metallurgia.forging.power;

import java.util.Map;
import java.util.WeakHashMap;

import com.metallurgia.Metallurgia;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.skill.PassiveEffects;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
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

import org.jspecify.annotations.Nullable;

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

    private static final Identifier HEALTH = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "fusion_armor_health");
    private static final Identifier NO_FALL = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "fusion_armor_no_fall");
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    // Cataclysmite: last lightning on an attacker. Weak keys: an entry goes away with its entity (logout, death, another world).
    private static final Map<LivingEntity, Long> LAST_BOLT = new WeakHashMap<>();

    /** The powers that answer a hit run after the damage is really taken (not on a blocked, ignored or 0-damage hit). */
    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(FusionArmor::afterDamage);
    }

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

    /** Every second (from LegendaryPowers.armorTick): the extra hearts, the astral fall immunity and the full-set effects. */
    public static void tick(Player player) {
        updateHealth(player);
        Metal set = fullSet(player);
        updateFall(player, set == Metal.ASTRAL_CRYSTAL);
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
        double value = fusionPieces(player) * FurnaceConfig.FUSION_HEALTH_PER_PIECE.get();
        AttributeModifier current = attribute.getModifier(HEALTH);
        if (current == null ? value == 0 : current.amount() == value) return;
        attribute.removeModifier(HEALTH);
        if (value > 0) attribute.addPermanentModifier(new AttributeModifier(HEALTH, value, AttributeModifier.Operation.ADD_VALUE));
    }

    /** Full astral crystal: fall damage x0 (vanilla then skips the fall damage, its sound and the hurt animation). */
    static void updateFall(Player player, boolean astral) {
        AttributeInstance attribute = player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER);
        if (attribute == null || (attribute.getModifier(NO_FALL) != null) == astral) return;
        attribute.removeModifier(NO_FALL);
        if (astral) attribute.addPermanentModifier(new AttributeModifier(NO_FALL, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    /** Damage the target has just taken: animic steals health, cataclysmite and infernite strike back. */
    public static void afterDamage(LivingEntity target, DamageSource source, float baseAmount, float amount, boolean blocked) {
        if (blocked || amount <= 0) return;
        if (source.getDirectEntity() instanceof LivingEntity attacker && fullSet(attacker) == Metal.ANIMIC_CRYSTAL) {
            attacker.heal(amount * 0.15F); // + 15% from the blood crystal set (GemPowers) = 30%
        }
        Metal set = fullSet(target);
        if (set == null) return;
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == target || !(target.level() instanceof ServerLevel level)) return;
        if (set == Metal.INFERNITE) {
            attacker.igniteForSeconds(5);
            level.sendParticles(ParticleTypes.FLAME, attacker.getX(), attacker.getY(0.5), attacker.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
        }
        if (set == Metal.CATACLYSMITE) {
            long now = level.getGameTime();
            Long last = LAST_BOLT.get(target);
            if (last == null || now - last >= FurnaceConfig.CATACLYSMITE_BOLT_COOLDOWN.get()) {
                LAST_BOLT.put(target, now);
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
    }

    private static void effect(Player player, Holder<MobEffect> effect, int amplifier) {
        PassiveEffects.keep(player, effect, 260, amplifier);
    }
}
