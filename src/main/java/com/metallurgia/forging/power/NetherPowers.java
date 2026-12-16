package com.metallurgia.forging.power;

import java.util.Comparator;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.skill.Element;
import com.metallurgia.skill.ElementEffects;
import com.metallurgia.skill.PassiveEffects;
import com.metallurgia.skill.SkillEffectEntity.Shape;
import com.metallurgia.skill.SkillEffectEntity;
import com.metallurgia.skill.WeaponSkills;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The powers of the 10 Nether metals (Metal#isNether), weakest first. Each has a weapon skill (hold and let go,
 * see Signatures), something on every hit, and a bonus for a full set of 4 armor pieces:
 * <pre>
 *  cindrite    Ash Cloud: blinds and slows around       15% to blind          fire resistance
 *  basaltium   Basalt Pillars: throws enemies up        hits push farther     no knockback, resistance
 *  magmarite   Eruption: 3 waves of fire                sets on fire          lava under your feet turns to magma
 *  crimsonite  Crimson Bloom: hurts around, heals you   heals 10% of the hit  regeneration below half health
 *  warpite     Warp Strike: jumps 8 blocks, cuts the way  10% to throw the target away  no fall damage
 *  lamentite   Lament: souls chase up to 4 enemies      slowness II           speed on soul sand and soul soil
 *  pyrolite    Ember Rain: embers fall over the area    +30% on burning targets  strength, fire resistance
 *  necrosite   Necrotic Touch: wither around, you absorb  wither             no wither
 *  spectrite   Spectral Shriek: through walls           up to +20% on armored targets  slow falling
 *  tartarite   Tartarus' Judgment: a blast, a shield    +1% per block below Y 40  fire resistance, strength II in the Nether
 * </pre>
 */
public final class NetherPowers {
    private static final Identifier NO_KNOCKBACK = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "basaltium_armor_knockback");
    private static final Identifier NO_FALL = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "warpite_armor_no_fall");

    private NetherPowers() {}

    // ---- every hit ----

    /** Extra damage and effects of a Nether weapon hit. Returns the new damage. */
    public static float onHit(LivingEntity attacker, LivingEntity target, Metal metal, float amount) {
        if (!(attacker.level() instanceof ServerLevel level)) return amount;
        var random = attacker.getRandom();
        switch (metal) {
            case CINDRITE -> {
                if (random.nextFloat() < 0.15F) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
            }
            case BASALTIUM -> {
                Vec3 away = target.position().subtract(attacker.position()).normalize().scale(0.5);
                target.push(away.x, 0.1, away.z);
                target.needsSync = true;
            }
            case MAGMARITE -> target.igniteForSeconds(4);
            case CRIMSONITE -> attacker.heal(amount * 0.1F);
            case WARPITE -> {
                if (random.nextFloat() < 0.1F) {
                    double angle = random.nextDouble() * Math.PI * 2;
                    target.teleportTo(target.getX() + Math.cos(angle) * 5, target.getY(), target.getZ() + Math.sin(angle) * 5);
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY(1), target.getZ(), 20, 0.3, 0.5, 0.3, 0.05);
                }
            }
            case LAMENTITE -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
            case PYROLITE -> {
                if (target.isOnFire()) amount *= 1.3F;
                else target.igniteForSeconds(3);
            }
            case NECROSITE -> target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
            case SPECTRITE -> amount *= 1 + 0.2F * Math.min(1F, target.getArmorValue() / 20F);
            case TARTARITE -> amount *= 1 + Math.min(0.3F, Math.max(0, 40 - (float) attacker.getY()) * 0.01F);
            default -> { }
        }
        return amount;
    }

    // ---- full armor sets ----

    /** Damage the wearer is about to take: a full necrosite set takes none from wither. */
    public static float onHurt(LivingEntity target, DamageSource source, float amount) {
        if (source.is(DamageTypes.WITHER) && LegendaryPowers.pieces(target, Metal.NECROSITE) >= 4) return 0;
        return amount;
    }

    /** Every tick: a full magmarite set turns the lava under the wearer's feet into magma (like frost walker on water). */
    public static void tick(Player player) {
        if (!(player.level() instanceof ServerLevel level) || !player.onGround() && !player.isInLava()) return;
        if (LegendaryPowers.pieces(player, Metal.MAGMARITE) < 4) return;
        BlockPos under = player.blockPosition().below();
        for (BlockPos pos : BlockPos.betweenClosed(under.offset(-1, 0, -1), under.offset(1, 0, 1))) {
            var fluid = level.getFluidState(pos);
            if (fluid.is(FluidTags.LAVA) && fluid.isSource() && level.getBlockState(pos.above()).isAir()) {
                level.setBlockAndUpdate(pos, Blocks.MAGMA_BLOCK.defaultBlockState());
            }
        }
    }

    /** Full sets, refreshed every second (from LegendaryPowers#armorTick). */
    public static void armorTick(Player player) {
        if (full(player, Metal.CINDRITE) || full(player, Metal.MAGMARITE) || full(player, Metal.PYROLITE) || full(player, Metal.TARTARITE)) {
            effect(player, MobEffects.FIRE_RESISTANCE, 0);
        }
        boolean basaltium = full(player, Metal.BASALTIUM);
        if (basaltium) effect(player, MobEffects.RESISTANCE, 0);
        modifier(player, Attributes.KNOCKBACK_RESISTANCE, NO_KNOCKBACK, 1.0, AttributeModifier.Operation.ADD_VALUE, basaltium);
        if (full(player, Metal.CRIMSONITE) && player.getHealth() < player.getMaxHealth() / 2) effect(player, MobEffects.REGENERATION, 0);
        modifier(player, Attributes.FALL_DAMAGE_MULTIPLIER, NO_FALL, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, full(player, Metal.WARPITE));
        if (full(player, Metal.LAMENTITE)) {
            var below = player.level().getBlockState(player.blockPosition().below());
            if (below.is(Blocks.SOUL_SAND) || below.is(Blocks.SOUL_SOIL)) effect(player, MobEffects.SPEED, 1);
        }
        if (full(player, Metal.PYROLITE)) effect(player, MobEffects.STRENGTH, 0);
        if (full(player, Metal.NECROSITE)) player.removeEffect(MobEffects.WITHER);
        if (full(player, Metal.SPECTRITE) && !player.onGround() && player.getKnownMovement().y < -0.3 && !player.isShiftKeyDown()) {
            effect(player, MobEffects.SLOW_FALLING, 0);
        }
        if (full(player, Metal.TARTARITE) && player.level().dimension() == Level.NETHER) effect(player, MobEffects.STRENGTH, 1);
    }

    private static boolean full(Player player, Metal metal) {
        return LegendaryPowers.pieces(player, metal) >= 4;
    }

    private static void effect(Player player, Holder<MobEffect> effect, int amplifier) {
        PassiveEffects.keep(player, effect, 60, amplifier);
    }

    /** Adds or takes away an attribute modifier of a full set. */
    private static void modifier(Player player, Holder<Attribute> attribute, Identifier id, double value,
                                 AttributeModifier.Operation operation, boolean on) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null || (instance.getModifier(id) != null) == on) return;
        instance.removeModifier(id);
        if (on) instance.addTransientModifier(new AttributeModifier(id, value, operation));
    }

    // ---- the weapon skill ----

    /** The weapon skill of a Nether metal (see Signatures#trigger). */
    public static void signature(ServerLevel level, LivingEntity user, Vec3 at, Metal metal, float power) {
        Element element = Element.of(metal);
        switch (metal) {
            case CINDRITE -> { // Ash Cloud: everything around is blinded and slowed
                for (LivingEntity e : enemies(level, user, at, 5)) {
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
                }
                level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1, at.z, 80, 2.5, 1, 2.5, 0.02);
                level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y + 1, at.z, 120, 3, 1.5, 3, 0.02);
            }
            case BASALTIUM -> { // Basalt Pillars: the ground throws the enemies up
                for (LivingEntity e : ElementEffects.burst(level, user, at, 5, Element.EARTH, power * 0.4F)) {
                    e.push(0, 1.1, 0);
                    e.needsSync = true;
                    level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, e.getX(), e.getY(), e.getZ(), 6, 0.2, 0.5, 0.2, 0.02);
                }
                level.playSound(null, BlockPos.containing(at), SoundEvents.BASALT.breakSound().get().value(), SoundSource.PLAYERS, 1.5F, 0.6F);
            }
            case MAGMARITE -> { // Eruption: three waves of fire from the ground
                for (int wave = 0; wave < 3; wave++) {
                    int radius = 2 + wave * 2;
                    WeaponSkills.schedule(level, wave * 12, () -> {
                        ElementEffects.burst(level, user, at, radius, Element.FIRE, power * 0.3F);
                        level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.2, at.z, 25, radius / 2.0, 0.2, radius / 2.0, 0);
                    });
                }
            }
            case CRIMSONITE -> { // Crimson Bloom: thorns hurt all around, and every one heals you
                int count = ElementEffects.burst(level, user, user.position(), 5, Element.BLOOD, power * 0.5F).size();
                user.heal(1.5F * count);
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, user.getX(), user.getY(1), user.getZ(), 80, 3, 1, 3, 0.02);
            }
            case WARPITE -> { // Warp Strike: jumps 8 blocks ahead and cuts everything in the way
                Vec3 start = user.position(), look = user.getLookAngle(), dir = new Vec3(look.x, 0, look.z).normalize();
                Vec3 end = start;
                for (int step = 1; step <= 8; step++) { // stops before a wall
                    Vec3 next = start.add(dir.scale(step));
                    if (!level.noCollision(user, user.getBoundingBox().move(next.subtract(start)))) break;
                    end = next;
                }
                Vec3 to = end;
                level.getEntitiesOfClass(LivingEntity.class, new AABB(start, to).inflate(1.2), e -> enemy(user, e))
                        .forEach(e -> ElementEffects.hit(user, e, Element.ARCANE, power * 0.6F));
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, start.x, start.y + 1, start.z, 30, 0.3, 0.6, 0.3, 0.1);
                user.teleportTo(to.x, to.y, to.z);
                level.sendParticles(ParticleTypes.WARPED_SPORE, to.x, to.y + 1, to.z, 40, 0.5, 0.8, 0.5, 0.05);
                level.playSound(null, BlockPos.containing(to), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
            }
            case LAMENTITE -> { // Lament: souls fly to the 4 nearest enemies
                List<LivingEntity> targets = enemies(level, user, at, 10).stream()
                        .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(at))).limit(4).toList();
                for (int i = 0; i < targets.size(); i++) {
                    LivingEntity e = targets.get(i);
                    WeaponSkills.schedule(level, 5 + i * 5, () -> {
                        ElementEffects.hit(user, e, Element.SHADOW, power * 0.5F);
                        e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                        level.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY(1), e.getZ(), 20, 0.3, 0.5, 0.3, 0.05);
                    });
                }
                level.playSound(null, user.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5F, 0.8F);
            }
            case PYROLITE -> { // Ember Rain: 8 embers fall over the area in 2 seconds
                var random = level.getRandom();
                for (int i = 0; i < 8; i++) {
                    Vec3 p = at.add((random.nextDouble() - 0.5) * 8, 0, (random.nextDouble() - 0.5) * 8);
                    WeaponSkills.schedule(level, 5 + i * 5, () -> {
                        ElementEffects.burst(level, user, p, 2, Element.FIRE, power * 0.3F);
                        level.sendParticles(ParticleTypes.FLAME, p.x, p.y + 4, p.z, 15, 0.1, 2, 0.1, 0.05);
                        level.sendParticles(ParticleTypes.EXPLOSION, p.x, p.y + 0.5, p.z, 1, 0, 0, 0, 0);
                    });
                }
            }
            case NECROSITE -> { // Necrotic Touch: wither on everything around; their life becomes your shield
                List<LivingEntity> hit = enemies(level, user, at, 5);
                hit.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1)));
                if (!hit.isEmpty()) user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, Math.min(3, hit.size() - 1)));
                level.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y + 1, at.z, 60, 2.5, 1, 2.5, 0.02);
            }
            case SPECTRITE -> { // Spectral Shriek: a wave that goes through walls (20 blocks)
                Vec3 start = user.getEyePosition(), end = start.add(user.getLookAngle().scale(20));
                level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(1),
                                e -> enemy(user, e) && e.getBoundingBox().inflate(0.6).clip(start, end).isPresent())
                        .forEach(e -> ElementEffects.hit(user, e, Element.WIND, power * 0.7F));
                SkillEffectEntity.spawn(level, Shape.BEAM, start.add(user.getLookAngle().scale(0.5)), user.getYRot(), user.getXRot(), 1.2F, 20, element.color, 14);
                level.playSound(null, user.blockPosition(), SoundEvents.GHAST_SCREAM, SoundSource.PLAYERS, 1.2F, 1.4F);
            }
            case TARTARITE -> { // Tartarus' Judgment: a blast that breaks no blocks, and 3 seconds of shield
                ElementEffects.burst(level, user, at, 6, Element.WILL, power * 0.9F);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, 1, 0, 0, 0, 0);
                level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F, 0.6F);
                user.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 2));
                SkillEffectEntity.spawn(level, Shape.ORB, user.position().add(0, 1, 0), 0, 0, 2.5F, 0, element.color, 60);
            }
            default -> { }
        }
    }

    private static List<LivingEntity> enemies(ServerLevel level, LivingEntity user, Vec3 at, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius), e -> enemy(user, e));
    }

    private static boolean enemy(LivingEntity user, LivingEntity e) {
        return e != user && e.isAlive() && !(e instanceof Player) && !(e instanceof TamableAnimal t && t.isTame());
    }
}
