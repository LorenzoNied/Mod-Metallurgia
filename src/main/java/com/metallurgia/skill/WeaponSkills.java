package com.metallurgia.skill;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ThrowingKnifeEntity;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.skill.SkillEffectEntity.Shape;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Weapon skills: the skill key (R by default) uses the special move of the weapon in hand. A tap
 * does the move; holding the key for a second or more does the charged version (katana iaijutsu,
 * a bigger quake...). The weapon's element colors the move, magic metals and crystals add their
 * exclusive power ({@link Signatures}), and the item then waits its cooldown (shown on the hotbar).
 */
public final class WeaponSkills {
    /** Client -> server: "use the skill", with how long the key was held (ticks). */
    public record UseSkillPayload(int charge) implements CustomPacketPayload {
        public static final Type<UseSkillPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "use_skill"));
        public static final StreamCodec<RegistryFriendlyByteBuf, UseSkillPayload> STREAM_CODEC =
                ByteBufCodecs.VAR_INT.map(UseSkillPayload::new, UseSkillPayload::charge).cast();

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static final int CHARGED = 20; // ticks of holding for the charged version
    private record Task(ServerLevel level, long at, Runnable run) {}
    private static final List<Task> TASKS = new ArrayList<>();

    private WeaponSkills() {}

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(UseSkillPayload.TYPE, UseSkillPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(UseSkillPayload.TYPE, (payload, context) -> use(context.player(), payload.charge()));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<Task> due = new ArrayList<>();
            synchronized (TASKS) {
                TASKS.removeIf(task -> {
                    if (task.level.getGameTime() < task.at) return false;
                    due.add(task);
                    return true;
                });
            }
            due.forEach(task -> task.run.run());
        });
    }

    /** Runs something a few ticks later (meteors, chained bolts, spins). */
    public static void schedule(ServerLevel level, int delay, Runnable run) {
        synchronized (TASKS) {
            TASKS.add(new Task(level, level.getGameTime() + delay, run));
        }
    }

    /** Seconds of cooldown of each kind's skill. */
    public static int cooldownSeconds(ForgedKind kind) {
        return switch (kind) {
            case KATANA, RAPIER, DAGGER, STILETTO, CLAWS -> 6;
            case THROWING_KNIFE, CHAKRAM, SHIELD -> 5;
            case LONGSWORD, GLAIVE, HALBERD, SCYTHE, DOUBLE_BLADE, FLAIL -> 8;
            case GREATSWORD, PIKE, LANCE, WAR_AXE, THROWING_AXE -> 10;
            case FLANGED_MACE, WARHAMMER, ANCHOR, THUNDER_HAMMER, FORGED_TRIDENT -> 12;
            default -> 8;
        };
    }

    /** Whether this kind has a skill (weapons and the shield; tools have theirs when mining). */
    public static boolean hasSkill(ForgedKind kind) {
        return kind.category == ForgedKind.Category.WEAPON || kind == ForgedKind.SHIELD;
    }

    public static void use(ServerPlayer player, int charge) {
        ItemStack weapon = player.getMainHandItem();
        if (weapon.getItem() instanceof com.metallurgia.forging.ForgedCrossbowItem && !player.getCooldowns().isOnCooldown(weapon)) {
            // Crossbow: an exploding bolt of its element.
            Metal metal = weapon.get(ModDataComponents.CAST_METAL.get());
            Element element = Element.of(metal);
            float damage = 7 * com.metallurgia.forging.ForgedBows.power(weapon, player.level());
            SkillProjectile.shoot(player.level(), player, element == Element.NONE ? Element.FIRE : element, metal, damage, 0, 3.2F, 1.0F);
            player.getCooldowns().addCooldown(weapon, 160);
            return;
        }
        if (!(weapon.getItem() instanceof ForgedItem forged) || !hasSkill(forged.kind()) || player.isSpectator()) return;
        if (player.getCooldowns().isOnCooldown(weapon)) return;
        ServerLevel level = player.level();
        Metal metal = weapon.get(ModDataComponents.CAST_METAL.get());
        Element element = Element.of(metal);
        boolean charged = charge >= CHARGED;
        float power = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * (charged ? 1.5F : 1.0F);
        Vec3 at = perform(level, player, forged.kind(), element, metal, power, charged);
        if (at == null) return; // nothing happened (no target for a step...)
        Signatures.trigger(level, player, at, metal, power);
        player.getCooldowns().addCooldown(weapon, cooldownSeconds(forged.kind()) * 20);
    }

    /** Does the move; returns where its exclusive power goes off, or null if it could not be done. */
    private static Vec3 perform(ServerLevel level, ServerPlayer player, ForgedKind kind, Element element, Metal metal, float power, boolean charged) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        return switch (kind) {
            case LONGSWORD -> { // Spinning Slash: 360 degrees around you
                ElementEffects.burst(level, player, player.position(), charged ? 4.5 : 3.0, element, power);
                sound(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F);
                yield player.position();
            }
            case KATANA -> charged ? line(level, player, 10, element, power * 1.6F) : dash(level, player, flat, 7, element, power * 0.8F); // Iaijutsu / Dash
            case RAPIER -> { // Lightning Thrust: forward and three quick stabs
                LivingEntity target = inFront(level, player, 5);
                dash(level, player, flat, 4, element, 0);
                if (target != null) for (int i = 0; i < 3; i++) schedule(level, i * 3, () -> ElementEffects.hit(player, target, element, power * 0.6F));
                yield target != null ? target.position() : player.position();
            }
            case GREATSWORD -> { // Blade Wave: an arc of energy flies forward
                SkillProjectile.shoot(level, player, element == Element.NONE ? Element.WILL : element, metal, power * (charged ? 1.8F : 1.2F), 0, 1.6F, charged ? 2.5F : 1.6F);
                SkillEffectEntity.spawn(level, Shape.SLASH, player.getEyePosition().add(look.scale(1.5)), player.getYRot(), player.getXRot(), 2.5F, 0, element.color, 8);
                yield player.position().add(flat.scale(6));
            }
            case DAGGER, STILETTO -> { // Shadow Step: behind the target, a critical stab
                LivingEntity target = inFront(level, player, 10);
                if (target == null) yield null;
                Vec3 behind = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(1.2));
                level.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY(1), player.getZ(), 15, 0.3, 0.5, 0.3, 0.02);
                player.teleportTo(behind.x, target.getY(), behind.z);
                ElementEffects.hit(player, target, element, power * 2);
                yield target.position();
            }
            case THROWING_KNIFE -> { // Fan of Knives: three at once
                for (int i = -1; i <= 1; i++) {
                    ThrowingKnifeEntity knife = new ThrowingKnifeEntity(level, player, player.getMainHandItem().copyWithCount(1));
                    knife.shootFromRotation(player, player.getXRot(), player.getYRot() + i * 12, 0, 2.0F, 1.0F);
                    level.addFreshEntity(knife);
                }
                if (!player.isCreative()) player.getMainHandItem().shrink(Math.min(2, player.getMainHandItem().getCount() - 1));
                yield player.position().add(flat.scale(5));
            }
            case PIKE, LANCE -> dash(level, player, flat, charged ? 12 : 8, element, power); // Charge: run through them
            case HALBERD, GLAIVE -> { // Crescent Sweep: a wide arc in front that knocks down riders
                for (LivingEntity e : cone(level, player, 4.5, 0.3)) {
                    ElementEffects.hit(player, e, element, power);
                    e.stopRiding();
                    e.push((e.getX() - player.getX()) * 0.3, 0.2, (e.getZ() - player.getZ()) * 0.3);
                }
                SkillEffectEntity.spawn(level, Shape.SLASH, player.position().add(0, 1, 0).add(flat.scale(1.5)), player.getYRot(), 0, 4F, 0, element.color, 8);
                sound(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F);
                yield player.position().add(flat.scale(3));
            }
            case FLANGED_MACE, WARHAMMER, ANCHOR, THUNDER_HAMMER -> quake(level, player, player.position(), charged ? 6 : 4, element, power); // Earthquake
            case WAR_AXE, THROWING_AXE, FLAIL, DOUBLE_BLADE -> { // Berserk Spin (whirlwind pulls them in, the flail spins its ball)
                int spins = charged ? 6 : 4;
                for (int i = 0; i < spins; i++) schedule(level, i * 8, () -> {
                    if (kind == ForgedKind.DOUBLE_BLADE) pull(level, player, player.position(), 5, 0.4);
                    ElementEffects.burst(level, player, player.position(), 3, element, power * 0.5F);
                    sound(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F);
                });
                yield player.position();
            }
            case SCYTHE -> { // Reaping Circle: steals life from each one
                int count = ElementEffects.burst(level, player, player.position(), charged ? 5 : 4, element, power).size();
                player.heal(count * 1.5F);
                yield player.position();
            }
            case FORGED_TRIDENT -> { // Call of the Storm: lightning where you look (and a wave)
                var hit = level.clip(new net.minecraft.world.level.ClipContext(player.getEyePosition(), player.getEyePosition().add(look.scale(24)),
                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
                ElementEffects.lightning(level, hit.getLocation(), player);
                ElementEffects.burst(level, player, hit.getLocation(), 3.5, element == Element.NONE ? Element.WATER : element, power);
                yield hit.getLocation();
            }
            case CHAKRAM -> { // Ricochet: bounces between 3 enemies
                List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(12),
                        e -> e != player && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Enemy);
                targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));
                if (targets.isEmpty()) yield null;
                Vec3 from = player.getEyePosition();
                for (int i = 0; i < Math.min(3, targets.size()); i++) {
                    LivingEntity e = targets.get(i);
                    Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0);
                    beamBetween(level, from, to, element.color);
                    ElementEffects.hit(player, e, element, power);
                    from = to;
                }
                yield targets.getFirst().position();
            }
            case CLAWS -> { // Frenzy: five fast hits
                LivingEntity target = inFront(level, player, 4);
                if (target == null) yield null;
                for (int i = 0; i < 5; i++) schedule(level, i * 3, () -> {
                    ElementEffects.hit(player, target, element, power * 0.45F);
                    target.setInvulnerableTime(0);
                });
                yield target.position();
            }
            case SHIELD -> dash(level, player, flat, 4, element, power * 0.6F); // Shield Bash
            case SCEPTER -> null; // the scepter has its own beam (right-click)
            default -> null;
        };
    }

    // ---- moves ----

    /** Rushes forward, hitting everything on the way; returns where it stopped. */
    private static Vec3 dash(ServerLevel level, ServerPlayer player, Vec3 dir, double distance, Element element, float damage) {
        Vec3 start = player.position();
        Vec3 end = start;
        for (double d = 0.5; d <= distance; d += 0.5) { // stop before walls
            Vec3 next = start.add(dir.scale(d));
            if (!level.noCollision(player, player.getBoundingBox().move(next.subtract(start)))) break;
            end = next;
        }
        Vec3 stop = end;
        if (damage > 0) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, stop).inflate(1.2), e -> e != player && e.isAlive())) {
                ElementEffects.hit(player, e, element, damage);
                e.push(dir.x * 0.6, 0.2, dir.z * 0.6);
            }
        }
        player.teleportTo(stop.x, stop.y, stop.z);
        level.sendParticles(ElementEffects.particle(element), start.x, start.y + 1, start.z, 20, 0.4, 0.4, 0.4, 0.05);
        SkillEffectEntity.spawn(level, Shape.BEAM, start.add(0, 1, 0), player.getYRot(), 0, 0.5F, (float) start.distanceTo(stop), element.color, 6);
        sound(level, player, SoundEvents.BREEZE_JUMP, 1.4F);
        return stop;
    }

    /** One cut along a straight line in front (the katana's iaijutsu). */
    private static Vec3 line(ServerLevel level, ServerPlayer player, double length, Element element, float damage) {
        var hit = ElementEffects.beam(level, player, length, element, damage);
        sound(level, player, SoundEvents.PLAYER_ATTACK_STRONG, 0.7F);
        return hit.isEmpty() ? player.position().add(player.getLookAngle().scale(length / 2)) : hit.getFirst().position();
    }

    /** Smashes the ground: a ring that throws everything inside up. */
    private static Vec3 quake(ServerLevel level, ServerPlayer player, Vec3 center, double radius, Element element, float damage) {
        for (LivingEntity e : ElementEffects.burst(level, player, center, radius, element == Element.NONE ? Element.EARTH : element, damage)) {
            e.push(0, 0.7, 0);
            e.needsSync = true;
        }
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2 * i / 24;
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(player.blockPosition().below())),
                    center.x + Math.cos(angle) * radius * 0.8, center.y + 0.1, center.z + Math.sin(angle) * radius * 0.8, 6, 0.3, 0.1, 0.3, 0.1);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8F, 0.6F);
        return center;
    }

    /** Pulls creatures around a point towards it for a while, hurting them a little (shadow). */
    public static void blackHole(ServerLevel level, LivingEntity owner, Vec3 at, double radius, int ticks, float damagePerSecond) {
        SkillEffectEntity.spawn(level, Shape.ORB, at, 0, 0, 1.5F, 0, Element.SHADOW.color, ticks);
        for (int t = 0; t < ticks; t += 5) {
            int tick = t;
            schedule(level, t, () -> {
                pull(level, owner, at, radius, 0.25);
                if (tick % 20 == 0) {
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius), e -> e != owner && e.isAlive())) {
                        ElementEffects.hit(owner, e, Element.SHADOW, damagePerSecond);
                    }
                }
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 10, radius / 3, radius / 3, radius / 3, 0.05);
            });
        }
    }

    private static void pull(ServerLevel level, LivingEntity owner, Vec3 at, double radius, double strength) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius), e -> e != owner && e.isAlive())) {
            Vec3 in = at.subtract(e.position()).normalize().scale(strength);
            e.push(in.x, in.y * 0.5 + 0.05, in.z);
            e.needsSync = true;
        }
    }

    private static void beamBetween(ServerLevel level, Vec3 from, Vec3 to, int color) {
        Vec3 d = to.subtract(from);
        float yaw = (float) (Math.toDegrees(Math.atan2(-d.x, d.z)));
        float pitch = (float) (-Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        SkillEffectEntity.spawn(level, Shape.BEAM, from, yaw, pitch, 0.4F, (float) d.length(), color, 8);
    }

    /** The creature closest to the middle of your view within range, or null. */
    private static LivingEntity inFront(ServerLevel level, Player player, double range) {
        return cone(level, player, range, 0.85).stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(player))).orElse(null);
    }

    /** Creatures within range whose direction from you is within the given dot of your look. */
    private static List<LivingEntity> cone(ServerLevel level, Player player, double range, double dot) {
        Vec3 look = player.getLookAngle();
        return level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range), e -> {
            if (e == player || !e.isAlive() || e.distanceTo(player) > range) return false;
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(player.getEyePosition()).normalize();
            return to.dot(look) >= dot;
        });
    }

    private static void sound(ServerLevel level, Player player, net.minecraft.sounds.SoundEvent sound, float pitch) {
        level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.0F, pitch);
    }

    /** Status line for the charged bow and the HUD hint: "Skill: Iaijutsu (Fire)". */
    public static String skillKey(ForgedKind kind) {
        return "skill.metallurgia." + kind.id;
    }
}
