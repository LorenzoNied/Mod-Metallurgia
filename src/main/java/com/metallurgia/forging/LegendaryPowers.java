package com.metallurgia.forging;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Powers of the legendary metals.
 * Weapons (on hit): ignite burns and sometimes explodes; glacite freezes; umbrite steals life and
 * blinds; solarite hurts undead more and makes the target glow; fulgurite sometimes calls
 * lightning; abyssite pulls the target in; vaporite burns and freezes; eclipsite hits harder; tempestite
 * calls lightning that also hits those nearby; resolvite hits harder the less health you have;
 * couragite hits harder against bigger foes; furorite builds a combo; esperite heals you a little.
 * Full armor (4 pieces): ignite fire immunity; glacite walks on water freezing it; umbrite invisible
 * while sneaking; solarite regenerates in the sun and night vision; fulgurite speed; abyssite water
 * breathing and fast swimming; resolvite resistance; couragite strength; furorite haste; esperite
 * survives a deadly hit once a minute. Halo: regeneration; horns: strength; scepter: an elemental beam.
 */
public final class LegendaryPowers {
    private static final Map<UUID, long[]> COMBOS = new HashMap<>();    // furorite: {last hit time, combo}
    private static final Map<UUID, Long> LAST_HOPE = new HashMap<>();   // esperite armor: last time it saved you

    /** Extra damage and effects of a legendary weapon hit. Returns the new damage. */
    /** All the hit powers of a weapon's metal: its own if legendary, and both materials' for a fusion. Returns the changed damage. */
    public static float applyPowers(LivingEntity attacker, LivingEntity target, @org.jspecify.annotations.Nullable Metal metal, float amount) {
        if (metal == null) return amount;
        if (metal.isLegendary()) amount = onHit(attacker, target, metal, amount);
        for (Metal power : Fusions.powers(metal)) {
            amount = power.isGem() ? com.metallurgia.gem.GemPowers.onHit(attacker, target, power, amount) : onHit(attacker, target, power, amount);
        }
        return amount;
    }

    public static float onHit(LivingEntity attacker, LivingEntity target, Metal metal, float amount) {
        if (!(attacker.level() instanceof ServerLevel level)) return amount;
        var random = attacker.getRandom();
        switch (metal) {
            case IGNITE -> {
                target.igniteForSeconds(5);
                if (random.nextFloat() < 0.1F) level.explode(attacker, target.getX(), target.getY(0.5), target.getZ(), 1.0F, Level.ExplosionInteraction.NONE);
            }
            case GLACITE -> {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
                target.setTicksFrozen(Math.min(300, target.getTicksFrozen() + 100));
            }
            case UMBRITE -> {
                attacker.heal(amount * 0.15F);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60));
            }
            case SOLARITE -> {
                if (target.is(EntityTypeTags.UNDEAD)) amount *= 1.5F;
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100));
            }
            case FULGURITE -> {
                if (random.nextFloat() < 0.15F) lightning(level, target.blockPosition());
            }
            case ABYSSITE -> {
                Vec3 pull = attacker.position().subtract(target.position()).normalize().scale(0.6);
                target.push(pull.x, 0.1, pull.z);
            }
            case VAPORITE -> {
                target.igniteForSeconds(4);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
            }
            case ECLIPSITE -> amount *= 1.2F;
            case TEMPESTITE -> {
                if (random.nextFloat() < 0.2F) {
                    lightning(level, target.blockPosition());
                    for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(4), e -> e != attacker && e != target)) {
                        near.hurtServer(level, level.damageSources().lightningBolt(), 3.0F);
                    }
                }
            }
            case RESOLVITE -> amount *= 1 + 0.5F * (1 - attacker.getHealth() / attacker.getMaxHealth());
            case COURAGITE -> {
                if (target.getMaxHealth() > attacker.getMaxHealth()) amount *= 1.3F;
            }
            case FURORITE -> {
                long now = level.getGameTime();
                long[] combo = COMBOS.computeIfAbsent(attacker.getUUID(), id -> new long[]{0, 0});
                combo[1] = now - combo[0] <= 60 ? Math.min(5, combo[1] + 1) : 0;
                combo[0] = now;
                amount *= 1 + 0.08F * combo[1];
            }
            case ESPERITE -> attacker.heal(1.0F);
            default -> { }
        }
        return amount;
    }

    /** Esperite armor: a hit that would kill you leaves you at one heart instead, once a minute (ascendite: every 30 s). */
    public static float onHurt(LivingEntity target, float amount) {
        if (pieces(target, Metal.ESPERITE) < 4 || target.getHealth() - amount > 2) return amount;
        long now = target.level().getGameTime();
        Long last = LAST_HOPE.get(target.getUUID());
        int wait = FusionArmor.fullSet(target) == Metal.ASCENDITE ? 600 : 1200; // ascendite: every 30 s
        if (last != null && now - last < wait) return amount;
        LAST_HOPE.put(target.getUUID(), now);
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        if (target.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, target.getX(), target.getY(1.0), target.getZ(), 30, 0.4, 0.6, 0.4, 0.3);
        }
        return Math.max(0, target.getHealth() - 2);
    }

    /** Full armor sets and the halo/horns, refreshed every second (ForgedEvents). */
    public static void armorTick(Player player) {
        if (pieces(player, Metal.IGNITE) >= 4) effect(player, MobEffects.FIRE_RESISTANCE, 0);
        if (pieces(player, Metal.UMBRITE) >= 4 && player.isShiftKeyDown()) effect(player, MobEffects.INVISIBILITY, 0);
        if (pieces(player, Metal.SOLARITE) >= 4) {
            effect(player, MobEffects.NIGHT_VISION, 0);
            if (player.level().isBrightOutside() && player.level().canSeeSky(player.blockPosition())) effect(player, MobEffects.REGENERATION, 0);
        }
        if (pieces(player, Metal.FULGURITE) >= 4) effect(player, MobEffects.SPEED, 0);
        if (pieces(player, Metal.ABYSSITE) >= 4) {
            effect(player, MobEffects.WATER_BREATHING, 0);
            if (player.isInWater()) effect(player, MobEffects.DOLPHINS_GRACE, 0);
        }
        if (pieces(player, Metal.RESOLVITE) >= 4) effect(player, MobEffects.RESISTANCE, 0);
        if (pieces(player, Metal.COURAGITE) >= 4) effect(player, MobEffects.STRENGTH, 0);
        if (pieces(player, Metal.FURORITE) >= 4) effect(player, MobEffects.HASTE, 0);
                if (pieces(player, Metal.GLACITE) >= 4 && player.onGround()) freezeWater(player);
        // Element alloys and hope: their own full-set effects.
        if (pieces(player, Metal.VAPORITE) >= 4) {
            effect(player, MobEffects.FIRE_RESISTANCE, 0);
            if (player.onGround()) freezeWater(player);
        }
        if (pieces(player, Metal.ECLIPSITE) >= 4) {
            effect(player, MobEffects.NIGHT_VISION, 0);
            if (player.isShiftKeyDown()) effect(player, MobEffects.INVISIBILITY, 0);
        }
        if (pieces(player, Metal.TEMPESTITE) >= 4) {
            effect(player, MobEffects.SPEED, 0);
            effect(player, MobEffects.WATER_BREATHING, 0);
        }
        if (pieces(player, Metal.ESPERITE) >= 4) effect(player, MobEffects.REGENERATION, 0);
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.getItem() instanceof ForgedItem forged) {
            if (forged.kind() == ForgedKind.HALO) effect(player, MobEffects.REGENERATION, 0);
            if (forged.kind() == ForgedKind.HORNS) effect(player, MobEffects.STRENGTH, 0);
        }
        FusionArmor.tick(player); // fusions: extra hearts and their own full-set powers
    }

    /**
     * The aura of a full legendary armor set: particles of its element or feeling around the player
     * (called every few ticks). Not shown while invisible from sneaking in shadow armor.
     */
    public static void auraTick(Player player) {
        // Ambient armor visuals are emitted locally by ArmorParticleVisuals.
        // This compatibility hook no longer sends the old generic particle shower.
    }

    /** The legendary metal of a complete 4-piece armor set, or null. */
    public static @org.jspecify.annotations.Nullable Metal fullSet(LivingEntity entity) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        Metal metal = chest.get(ModDataComponents.CAST_METAL.get());
        return metal != null && metal.isLegendary() && pieces(entity, metal) >= 4 ? metal : null;
    }

    public static ParticleOptions auraParticle(Metal metal) {
        return switch (metal) {
            case IGNITE -> ParticleTypes.FLAME;
            case GLACITE -> ParticleTypes.SNOWFLAKE;
            case UMBRITE -> ParticleTypes.SQUID_INK;
            case SOLARITE -> ParticleTypes.WAX_ON;
            case FULGURITE -> ParticleTypes.ELECTRIC_SPARK;
            case ABYSSITE -> ParticleTypes.BUBBLE_POP;
            case VAPORITE -> ParticleTypes.CLOUD;
            case ECLIPSITE -> ParticleTypes.REVERSE_PORTAL;
            case TEMPESTITE -> ParticleTypes.DRIPPING_WATER;
            case RESOLVITE -> ParticleTypes.ENCHANT;
            case COURAGITE -> ParticleTypes.WAX_OFF;
            case FURORITE -> ParticleTypes.CRIMSON_SPORE;
            case ESPERITE -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.ENCHANT;
        };
    }

    /** The scepter: a beam of its element (24 blocks) that hits the first creature in line. 3 s cooldown. */
    public static InteractionResult castScepter(Level level, Player player, InteractionHand hand, ItemStack scepter) {
        Metal metal = scepter.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            Vec3 eye = player.getEyePosition(), look = player.getLookAngle(), end = eye.add(look.scale(24));
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, eye, end, new AABB(eye, end).inflate(1),
                    e -> e instanceof LivingEntity && e != player, 0.3F);
            Vec3 stop = hit != null ? hit.getLocation() : end;
            ParticleOptions particle = particle(Fusions.primary(metal)); // a fusion: the element of its first material
            for (double d = 0; d < eye.distanceTo(stop); d += 0.5) {
                Vec3 p = eye.add(look.scale(d));
                server.sendParticles(particle, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0);
            }
            if (hit != null && hit.getEntity() instanceof LivingEntity target) {
                // Fusions about 30% stronger; the powers (a fusion: both of its materials) may raise the damage before it is dealt.
                float damage = (Fusions.isFusion(metal) ? com.metallurgia.config.FurnaceConfig.FUSION_SCEPTER_DAMAGE
                        : com.metallurgia.config.FurnaceConfig.SCEPTER_DAMAGE).get().floatValue();
                damage = applyPowers(player, target, metal, damage);
                target.hurtServer(server, server.damageSources().indirectMagic(player, player), damage);
            }
            server.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.8F, 1.2F);
            scepter.hurtAndBreak(1, player, hand);
            player.getCooldowns().addCooldown(scepter, 60);
        }
        return InteractionResult.SUCCESS;
    }

    private static ParticleOptions particle(Metal metal) {
        return switch (metal) {
            case IGNITE, VAPORITE, FURORITE -> ParticleTypes.FLAME;
            case GLACITE -> ParticleTypes.SNOWFLAKE;
            case UMBRITE, ECLIPSITE -> ParticleTypes.SMOKE;
            case SOLARITE, COURAGITE -> ParticleTypes.END_ROD;
            case FULGURITE, TEMPESTITE -> ParticleTypes.ELECTRIC_SPARK;
            case ABYSSITE -> ParticleTypes.BUBBLE_POP;
            default -> ParticleTypes.ENCHANT;
        };
    }

    /** How many armor pieces of this metal the entity wears (fusion pieces count for both of their materials). */
    public static int pieces(LivingEntity entity, Metal metal) {
        int count = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = entity.getItemBySlot(slot);
            if (armor.getItem() instanceof ForgedItem && Fusions.carries(armor.get(ModDataComponents.CAST_METAL.get()), metal)) count++;
        }
        return count;
    }

    private static void effect(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int amplifier) {
        com.metallurgia.skill.PassiveEffects.keep(player, effect, 260, amplifier);
    }

    private static void lightning(ServerLevel level, BlockPos pos) {
        var bolt = EntityTypes.LIGHTNING_BOLT.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            level.addFreshEntity(bolt);
        }
    }

    /** Glacite boots of a full set: water around your feet freezes (like frost walker). */
    private static void freezeWater(Player player) {
        Level level = player.level();
        BlockPos feet = player.blockPosition().below();
        for (BlockPos p : BlockPos.betweenClosed(feet.offset(-2, 0, -2), feet.offset(2, 0, 2))) {
            if (level.getBlockState(p).is(Blocks.WATER) && level.getFluidState(p).isSource() && level.getBlockState(p.above()).isAir()) {
                level.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
            }
        }
    }

    private LegendaryPowers() {}
}
