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
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The powers of the 8 End metals (Metal#isEnd), weakest first. Each has a weapon skill (hold and let go,
 * see Signatures), something on every hit, and a bonus for a full set of 4 armor pieces:
 * <pre>
 *  purpurite   Purple Blade: an arc cut in front       30% of the hit to enemies next to the target   half fall damage
 *  chorusite   Chorus Step: appears behind the target   20% to heal 1 heart                            10% to blink away from a heavy hit
 *  levitite    Levitating Shot: 3 enemies float up      15% to make the target float                   slow falling
 *  nebulite    Nebula: blinds, slows, weakens around    10% to weaken                                  invisible while standing still
 *  gravitite   Gravity Well: pulls everything in, then crushes   pulls the target to you, slows        no knockback
 *  stellarite  Star Rain: 6 stars fall on the enemies   marks the target; +15% on a marked target      night vision
 *  chronite    Time Stop: everything around stops 2 s   10% to stop the target for a moment            +15% attack speed
 *  draconite   Dragon's Breath: a cloud that burns 2.5 s  +25% on End creatures                        resistance; a boost when gliding
 * </pre>
 */
public final class EndPowers {
    private static final Identifier SOFT_FALL = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "purpurite_armor_fall");
    private static final Identifier NO_KNOCKBACK = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "gravitite_armor_knockback");
    private static final Identifier QUICK_HANDS = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "chronite_armor_attack_speed");
    /** A draconite set pushes a glide for its first 5 seconds, up to this speed (blocks per tick). */
    private static final int GLIDE_BOOST_TICKS = 100;
    private static final double GLIDE_BOOST = 0.05, GLIDE_MAX_SPEED = 1.5;

    /** True while a purpurite splash is landing: those hits are not new swings of the weapon (see ForgedEvents). */
    private static boolean splashing;

    private EndPowers() {}

    public static boolean splashing() {
        return splashing;
    }

    // ---- every hit ----

    /** Extra damage and effects of an End weapon hit. Returns the new damage. */
    public static float onHit(LivingEntity attacker, LivingEntity target, Metal metal, float amount) {
        if (!(attacker.level() instanceof ServerLevel level)) return amount;
        var random = attacker.getRandom();
        switch (metal) {
            case PURPURITE -> { // the arc also cuts whoever stands next to the target
                if (splashing) return amount; // a splash does not splash again
                float splash = amount * 0.3F;
                List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(2), e -> e != target && enemy(attacker, e));
                splashing = true;
                try {
                    near.forEach(e -> ElementEffects.hit(attacker, e, Element.ARCANE, splash));
                } finally {
                    splashing = false;
                }
            }
            case CHORUSITE -> {
                if (random.nextFloat() < 0.2F) attacker.heal(2F);
            }
            case LEVITITE -> {
                if (random.nextFloat() < 0.15F) target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 0));
            }
            case NEBULITE -> {
                if (random.nextFloat() < 0.1F) target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            }
            case GRAVITITE -> { // pulled toward the attacker
                Vec3 in = attacker.position().subtract(target.position()).normalize().scale(0.4);
                target.push(in.x, 0.05, in.z);
                target.needsSync = true;
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 1));
            }
            case STELLARITE -> { // a star marks the target; a marked target takes more
                if (target.hasEffect(MobEffects.GLOWING)) amount *= 1.15F;
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            }
            case CHRONITE -> {
                if (random.nextFloat() < 0.1F) target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 3));
            }
            case DRACONITE -> {
                if (endCreature(target)) amount *= 1.25F;
            }
            default -> { }
        }
        return amount;
    }

    /** The End's own creatures: endermen, endermites, shulkers and the dragon. */
    public static boolean endCreature(LivingEntity e) {
        return e instanceof Enderman || e instanceof Endermite || e instanceof Shulker || e instanceof EnderDragon;
    }

    // ---- full armor sets ----

    /** Damage the wearer is about to take: a full chorusite set may blink away from a heavy hit (10%) and take none of it. */
    public static float onHurt(LivingEntity target, DamageSource source, float amount) {
        if (amount < 6 || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || LegendaryPowers.pieces(target, Metal.CHORUSITE) < 4) return amount;
        if (!(target.level() instanceof ServerLevel level) || target.getRandom().nextFloat() >= 0.1F) return amount;
        var random = target.getRandom();
        Vec3 from = target.position();
        for (int attempt = 0; attempt < 16; attempt++) { // like a chorus fruit, up to 8 blocks away
            double x = from.x + (random.nextDouble() - 0.5) * 16, y = from.y + random.nextInt(16) - 8, z = from.z + (random.nextDouble() - 0.5) * 16;
            if (target.randomTeleport(x, y, z, true, BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO)) {
                level.sendParticles(ParticleTypes.PORTAL, from.x, from.y + 1, from.z, 30, 0.3, 0.6, 0.3, 0.3);
                level.playSound(null, BlockPos.containing(from), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                return 0;
            }
        }
        return amount;
    }

    /** Every tick: a full draconite set pushes the first 5 seconds of an elytra glide. */
    public static void tick(Player player) {
        if (!player.isFallFlying() || player.getFallFlyingTicks() > GLIDE_BOOST_TICKS || !full(player, Metal.DRACONITE)) return;
        Vec3 speed = player.getKnownMovement(); // the player moves on the client: the server's own motion is stale
        if (speed.length() >= GLIDE_MAX_SPEED) return;
        player.setDeltaMovement(speed.add(player.getLookAngle().scale(GLIDE_BOOST)));
        player.needsSync = true;
    }

    /** Full sets, refreshed every second (from LegendaryPowers#armorTick). */
    public static void armorTick(Player player) {
        modifier(player, Attributes.FALL_DAMAGE_MULTIPLIER, SOFT_FALL, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, full(player, Metal.PURPURITE));
        if (full(player, Metal.LEVITITE) && !player.onGround() && player.getKnownMovement().y < -0.3 && !player.isShiftKeyDown()) {
            effect(player, MobEffects.SLOW_FALLING, 0);
        }
        if (full(player, Metal.NEBULITE) && player.onGround() && player.getKnownMovement().horizontalDistanceSqr() < 1.0E-4) {
            effect(player, MobEffects.INVISIBILITY, 0);
        }
        modifier(player, Attributes.KNOCKBACK_RESISTANCE, NO_KNOCKBACK, 1.0, AttributeModifier.Operation.ADD_VALUE, full(player, Metal.GRAVITITE));
        // Night vision flickers in its last 10 seconds: kept longer than that.
        if (full(player, Metal.STELLARITE)) PassiveEffects.keep(player, MobEffects.NIGHT_VISION, 400, 0);
        modifier(player, Attributes.ATTACK_SPEED, QUICK_HANDS, 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, full(player, Metal.CHRONITE));
        if (full(player, Metal.DRACONITE)) effect(player, MobEffects.RESISTANCE, 0);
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

    /** The weapon skill of an End metal (see Signatures#trigger). */
    public static void signature(ServerLevel level, LivingEntity user, Vec3 at, Metal metal, float power) {
        Element element = Element.of(metal);
        switch (metal) {
            case PURPURITE -> { // Purple Blade: a wide arc in front cuts everything within 5 blocks
                Vec3 ahead = Vec3.directionFromRotation(0, user.getYRot()); // flat, even when looking straight up or down
                for (LivingEntity e : enemies(level, user, user.position(), 5)) {
                    Vec3 to = e.position().subtract(user.position());
                    Vec3 flat = new Vec3(to.x, 0, to.z);
                    if (flat.lengthSqr() < 1.0E-4 || flat.normalize().dot(ahead) > 0.35) ElementEffects.hit(user, e, element, power * 0.8F);
                }
                SkillEffectEntity.spawn(level, Shape.SLASH, user.position().add(0, 1, 0).add(ahead.scale(1.5)), user.getYRot(), 0, 5F, 0, element.color, 10);
                double angle = Math.atan2(ahead.z, ahead.x);
                for (int i = -4; i <= 4; i++) {
                    double a = angle + i * 0.3;
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, user.getX() + Math.cos(a) * 3, user.getY() + 1, user.getZ() + Math.sin(a) * 3, 1, 0, 0, 0, 0);
                }
                level.playSound(null, user.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.7F);
            }
            case CHORUSITE -> { // Chorus Step: appears behind the nearest enemy and strikes
                LivingEntity target = nearest(enemies(level, user, at, 16), at);
                if (target == null) return;
                Vec3 to = target.position().subtract(user.position());
                Vec3 behind = target.position().add(new Vec3(to.x, 0, to.z).normalize().scale(1.5));
                level.sendParticles(ParticleTypes.PORTAL, user.getX(), user.getY(1), user.getZ(), 40, 0.3, 0.6, 0.3, 0.5);
                if (level.noCollision(user, user.getBoundingBox().move(behind.subtract(user.position())))) user.teleportTo(behind.x, behind.y, behind.z);
                ElementEffects.hit(user, target, element, power * 0.9F);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, behind.x, behind.y + 1, behind.z, 40, 0.3, 0.6, 0.3, 0.05);
                level.playSound(null, BlockPos.containing(behind), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            case LEVITITE -> { // Levitating Shot: the 3 nearest enemies are hit and float up
                List<LivingEntity> targets = enemies(level, user, at, 10).stream()
                        .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(at))).limit(3).toList();
                Vec3 from = user.getEyePosition();
                for (int i = 0; i < targets.size(); i++) {
                    LivingEntity e = targets.get(i);
                    WeaponSkills.schedule(level, 2 + i * 6, () -> {
                        Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0);
                        for (int step = 0; step <= 10; step++) {
                            Vec3 p = from.lerp(to, step / 10.0);
                            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                        }
                        ElementEffects.hit(user, e, element, power * 0.4F);
                        e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 50, 1));
                    });
                }
                level.playSound(null, user.blockPosition(), SoundEvents.SHULKER_SHOOT, SoundSource.PLAYERS, 1.2F, 1.0F);
            }
            case NEBULITE -> { // Nebula: a purple mist that blinds, slows and weakens everything around
                ElementEffects.burst(level, user, at, 6, element, power * 0.3F);
                for (LivingEntity e : enemies(level, user, at, 6)) {
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                }
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y + 1, at.z, 150, 3, 1.2, 3, 0.02);
                level.sendParticles(ParticleTypes.WITCH, at.x, at.y + 1, at.z, 60, 3, 1, 3, 0.02);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1, at.z, 60, 3, 1, 3, 0.01);
            }
            case GRAVITITE -> { // Gravity Well: everything within 8 blocks is pulled in, then crushed
                for (LivingEntity e : enemies(level, user, at, 8)) {
                    Vec3 in = at.subtract(e.position());
                    Vec3 pull = in.lengthSqr() < 1.0E-4 ? Vec3.ZERO : in.normalize().scale(Math.min(in.length(), 8) * 0.12); // lands near the middle, not past it
                    e.push(pull.x, 0.2, pull.z);
                    e.needsSync = true;
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2));
                }
                level.sendParticles(ParticleTypes.PORTAL, at.x, at.y + 1, at.z, 200, 4, 1, 4, 1.5);
                level.playSound(null, BlockPos.containing(at), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.5F, 0.5F);
                WeaponSkills.schedule(level, 12, () -> {
                    ElementEffects.burst(level, user, at, 3, element, power * 0.6F);
                    level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 3, 0.5, 0.2, 0.5, 0);
                });
            }
            case STELLARITE -> { // Star Rain: 6 stars fall on the enemies around (or around the spot)
                List<LivingEntity> targets = enemies(level, user, at, 8);
                var random = level.getRandom();
                for (int i = 0; i < 6; i++) {
                    Vec3 p = targets.isEmpty() ? at.add((random.nextDouble() - 0.5) * 8, 0, (random.nextDouble() - 0.5) * 8)
                            : targets.get(i % targets.size()).position();
                    WeaponSkills.schedule(level, 5 + i * 5, () -> {
                        level.sendParticles(ParticleTypes.END_ROD, p.x, p.y + 4, p.z, 20, 0.1, 2, 0.1, 0.02);
                        ElementEffects.burst(level, user, p, 2, element, power * 0.35F);
                        level.sendParticles(ParticleTypes.FIREWORK, p.x, p.y + 0.5, p.z, 20, 0.3, 0.3, 0.3, 0.15);
                        level.playSound(null, BlockPos.containing(p), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5F, 1.4F);
                    });
                }
            }
            case CHRONITE -> { // Time Stop: everything within 8 blocks stands still for 2 seconds
                for (LivingEntity e : enemies(level, user, user.position(), 8)) {
                    e.setDeltaMovement(Vec3.ZERO);
                    e.needsSync = true;
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 9));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1));
                    ElementEffects.hit(user, e, element, power * 0.3F);
                }
                SkillEffectEntity.spawn(level, Shape.RING, user.position().add(0, 0.05, 0), 0, 0, 16, 0, element.color, 40);
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI * 2 / 48;
                    level.sendParticles(ParticleTypes.END_ROD, user.getX() + Math.cos(a) * 8, user.getY() + 1, user.getZ() + Math.sin(a) * 8, 1, 0, 0.3, 0, 0);
                }
                level.playSound(null, user.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.5F, 0.5F);
            }
            case DRACONITE -> { // Dragon's Breath: a cloud that burns for 2.5 seconds
                level.playSound(null, BlockPos.containing(at), SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.PLAYERS, 1.2F, 1.0F);
                var breath = PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1F);
                for (int pulse = 0; pulse < 5; pulse++) {
                    WeaponSkills.schedule(level, pulse * 10, () -> {
                        ElementEffects.burst(level, user, at, 3.5, element, power * 0.25F);
                        level.sendParticles(breath, at.x, at.y + 0.5, at.z, 60, 1.8, 0.4, 1.8, 0.01);
                    });
                }
            }
            default -> { }
        }
    }

    private static LivingEntity nearest(List<LivingEntity> list, Vec3 to) {
        return list.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(to))).orElse(null);
    }

    private static List<LivingEntity> enemies(ServerLevel level, LivingEntity user, Vec3 at, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius), e -> enemy(user, e));
    }

    private static boolean enemy(LivingEntity user, LivingEntity e) {
        return e != user && e.isAlive() && !(e instanceof Player) && !(e instanceof TamableAnimal t && t.isTame());
    }
}
