package com.metallurgia.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.metallurgia.combat.CombatPayloads.Action;
import com.metallurgia.combat.CombatPayloads.Animate;
import com.metallurgia.combat.CombatPayloads.Feedback;
import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.combat.api.Moveset;
import com.metallurgia.combat.api.Strike;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The server side of combat:
 * - strikes: the next strike of the combo (a click a little early is remembered), a dash attack when
 *   sprinting, an air strike when falling (it lands with a smash); the blow lands at the strike's hit
 *   tick, in sync with the animation; each strike carries you a little forward;
 * - the special move (hold and let go), the dodge roll (with a moment of invulnerability: dodging a
 *   blow at that moment is a perfect dodge and opens a counter), the guard (right-click: blocks most
 *   of a frontal blow; raised just in time it parries, staggering the attacker and opening a counter);
 * - stances (they change speed, damage dealt and taken, the parry window and the dodge cooldown).
 */
public final class CombatServer {
    public static final int COMBO_WINDOW = 12, SHEATHE_TICKS = 100, HOLD = 20, CHARGED = 50, DODGE_IFRAMES = 10, COUNTER_TICKS = 30;
    private static final Identifier GUARD_SLOW = Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, "guard");

    static final class State {
        int step, comboHits;
        long readyAt, lastStrike = -SHEATHE_TICKS, comboExpire, dodgeUntil, dodgeReadyAt, guardStart, counterUntil;
        boolean plunging, buffered, guarding, perfectDodged;
        @Nullable Strike plunge;
        Stance stance = Stance.BALANCED;
    }

    private record Task(ServerLevel level, long at, Runnable run) {}

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final List<Task> TASKS = new ArrayList<>();

    private CombatServer() {}

    static void register() {
        ServerPlayNetworking.registerGlobalReceiver(Action.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            switch (payload.kind()) {
                case Action.STRIKE -> strike(player);
                case Action.RELEASE -> special(player, payload.value());
                case Action.DODGE -> dodge(player, payload.value());
                case Action.GUARD -> guard(player, payload.value() != 0);
                case Action.STANCE -> cycleStance(player);
                case Action.CHARGE -> charge(player, payload.value() != 0);
                default -> {
                }
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<Task> due = new ArrayList<>();
            TASKS.removeIf(task -> {
                if (task.level.getGameTime() < task.at) return false;
                due.add(task);
                return true;
            });
            due.forEach(task -> task.run.run());
            server.getPlayerList().getPlayers().forEach(CombatServer::tick);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> STATES.remove(handler.player.getUUID()));
    }

    static State state(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), k -> new State());
    }

    public static Stance stance(Player player) {
        State state = STATES.get(player.getUUID());
        return state == null ? Stance.BALANCED : state.stance;
    }

    public static void schedule(ServerLevel level, int delay, Runnable run) {
        TASKS.add(new Task(level, level.getGameTime() + delay, run));
    }

    // ---- strikes ----

    public static void strike(ServerPlayer player) {
        ItemStack weapon = player.getMainHandItem();
        Moveset set = CombatApi.moveset(weapon);
        if (set == null || player.isSpectator() || player.isUsingItem()) return;
        State state = state(player);
        long now = player.level().getGameTime();
        if (state.guarding) return;
        if (now < state.readyAt) {
            if (state.readyAt - now <= 5) state.buffered = true; // a click just before the end goes on with the combo
            return;
        }
        Strike strike;
        boolean air = !player.onGround() && !player.isInWater() && !player.getAbilities().flying && player.fallDistance > 0.3;
        if (air) {
            strike = set.air();
            state.plunging = true;
            state.plunge = strike;
            player.setDeltaMovement(player.getDeltaMovement().x * 0.2, -1.1, player.getDeltaMovement().z * 0.2);
        } else if (player.isSprinting()) {
            strike = set.dash();
            state.step = 0;
        } else if (set.quickDraw() != null && now - state.lastStrike >= SHEATHE_TICKS) {
            strike = set.quickDraw();
            state.step = 0;
        } else {
            if (now - state.readyAt > COMBO_WINDOW) state.step = 0;
            strike = set.combo().get(state.step % set.combo().size());
            state.step = (state.step + 1) % set.combo().size();
        }
        boolean finisher = !air && state.step == 0 && set.combo().contains(strike) && set.combo().size() > 1;
        int ticks = Math.max(3, Math.round(strike.ticks() * state.stance.speed));
        int hitTick = Math.max(1, Math.round(strike.hitTick() * state.stance.speed));
        state.readyAt = now + ticks;
        state.lastStrike = now;
        // Each strike carries you forward a little (the dash attack a lot).
        if (!air && strike.lunge() > 0) {
            Vec3 look = player.getLookAngle();
            Vec3 flat = new Vec3(look.x, 0, look.z).normalize().scale(strike.lunge() * 0.5);
            player.setDeltaMovement(flat.x, player.getDeltaMovement().y, flat.z);
        }
        player.needsSync = true;
        animate(player, strike.animation(), ticks, 0);
        sound(player, whoosh(set.weight()), 0.7F, pitch(set.weight()) + player.getRandom().nextFloat() * 0.15F);
        if (!air) {
            ServerLevel level = player.level();
            ItemStack used = weapon;
            float bonus = strike == set.quickDraw() ? 1.4F : 1.0F;
            schedule(level, hitTick, () -> {
                if (player.isAlive() && player.getMainHandItem() == used) hit(level, player, used, set, strike, bonus, finisher);
            });
        }
    }

    /** The blow lands: everything in reach is hit with the weapon's enchantments. */
    static void hit(ServerLevel level, ServerPlayer player, ItemStack weapon, Moveset set, Strike strike, float bonus, boolean finisher) {
        State state = state(player);
        long now = level.getGameTime();
        boolean counter = now < state.counterUntil;
        float base = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * strike.damage() * bonus * (counter ? 1.5F : 1.0F);
        Vec3 look = player.getLookAngle(), eye = player.getEyePosition();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(strike.reach()), e -> {
            if (e == player || !e.isAlive() || e.distanceTo(player) > strike.reach() + e.getBbWidth() / 2) return false;
            if (strike.width() <= -1) return true;
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye).normalize();
            return to.dot(look) >= strike.width();
        });
        boolean heavy = set.weight() == Moveset.Weight.HEAVY || finisher || counter;
        int hits = 0;
        for (LivingEntity target : targets) {
            DamageSource source = level.damageSources().playerAttack(player);
            float damage = EnchantmentHelper.modifyDamage(level, weapon, target, source, base);
            if (!target.hurtServer(level, source, damage)) continue;
            hits++;
            EnchantmentHelper.doPostAttackEffects(level, target, source);
            double push = (set.weight() == Moveset.Weight.HEAVY ? 0.6 : 0.3) * (finisher ? 1.8 : 1.0);
            Vec3 away = target.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(push);
            target.push(away.x, finisher ? 0.3 : 0.1, away.z);
            if (finisher) target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 2)); // staggered
            var particle = CombatApi.hitParticle(weapon);
            level.sendParticles(counter ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), counter ? 14 : 6, 0.2, 0.3, 0.2, 0.25);
            if (particle != null) level.sendParticles(particle, target.getX(), target.getY(0.6), target.getZ(), 5, 0.2, 0.2, 0.2, 0.02);
            CombatApi.onHit(player, target, weapon, strike);
        }
        if (hits > 0) {
            if (!player.isCreative()) weapon.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            if (now > state.comboExpire) state.comboHits = 0;
            state.comboHits += hits;
            state.comboExpire = now + 50;
            if (counter) state.counterUntil = 0;
            ServerPlayNetworking.send(player, new Feedback(heavy ? Feedback.HEAVY_HIT : Feedback.HIT, state.comboHits));
            sound(player, impact(set.weight()), 0.9F, pitch(set.weight()));
        }
        trail(level, player, weapon, strike);
    }

    private static void trail(ServerLevel level, ServerPlayer player, ItemStack weapon, Strike strike) {
        int color = CombatApi.trailColor(weapon);
        Vec3 look = player.getLookAngle(), eye = player.getEyePosition();
        switch (strike.trail()) {
            case RING -> TrailEntity.spawn(level, strike.trail(), player.position().add(0, 1.0, 0), 0, 0, (float) strike.reach() * 2, 0, color, 7);
            case SLAM -> TrailEntity.spawn(level, strike.trail(), player.position().add(look.x * 1.2, 0.05, look.z * 1.2), 0, 0, (float) strike.reach() * 2, 0, color, 10);
            case THRUST -> TrailEntity.spawn(level, strike.trail(), eye.add(look.scale(0.5)).add(0, -0.25, 0), player.getYRot(), player.getXRot(), (float) strike.reach(), 0, color, 5);
            case SLASH -> TrailEntity.spawn(level, strike.trail(), eye.add(look.scale(1.4)).add(0, -0.3, 0), player.getYRot(), player.getXRot(), (float) strike.reach() * 1.2F, strike.tilt(), color, 6);
            default -> {
            }
        }
    }

    // ---- per tick: buffered clicks and air strikes landing ----

    private static void tick(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        if (state == null) return;
        long now = player.level().getGameTime();
        if (state.buffered && now >= state.readyAt) {
            state.buffered = false;
            strike(player);
        }
        if (state.plunging) {
            player.fallDistance = 0; // the dive does not hurt you
            if (player.onGround() || player.isInWater()) {
                state.plunging = false;
                ItemStack weapon = player.getMainHandItem();
                Moveset set = CombatApi.moveset(weapon);
                if (set != null && state.plunge != null) {
                    hit(player.level(), player, weapon, set, state.plunge, 1.0F, true);
                    player.level().sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
                    sound(player, SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 1.2F);
                }
            }
        }
    }

    // ---- special move ----

    static void charge(ServerPlayer player, boolean on) {
        Moveset set = CombatApi.moveset(player.getMainHandItem());
        broadcast(player, new Animate(player.getId(), on && set != null ? set.charge().toString() : "", 0, 1));
    }

    public static void special(ServerPlayer player, int held) {
        charge(player, false);
        ItemStack weapon = player.getMainHandItem();
        Moveset set = CombatApi.moveset(weapon);
        if (set == null || set.special() == null || held < HOLD) return;
        State state = state(player);
        long now = player.level().getGameTime();
        if (now < state.readyAt || state.guarding) return;
        boolean charged = held >= CHARGED;
        if (!set.special().perform(player, weapon, charged)) return;
        state.readyAt = now + 12;
        animate(player, charged ? set.chargedAnimation() : set.specialAnimation(), 14, 0);
        ServerPlayNetworking.send(player, new Feedback(Feedback.HEAVY_HIT, 0));
    }

    // ---- dodge roll ----

    /** dir: 0 forward, 1 back, 2 left, 3 right. */
    public static void dodge(ServerPlayer player, int dir) {
        State state = state(player);
        long now = player.level().getGameTime();
        if (!player.onGround() || now < state.dodgeReadyAt || state.guarding || player.isPassenger() || player.isSpectator()) return;
        double yaw = Math.toRadians(player.getYRot());
        Vec3 forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw)), left = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3 move = switch (dir) {
            case 1 -> forward.scale(-1);
            case 2 -> left;
            case 3 -> left.scale(-1);
            default -> forward;
        };
        player.setDeltaMovement(move.x * 1.15, 0.22, move.z * 1.15);
        player.needsSync = true;
        state.dodgeUntil = now + DODGE_IFRAMES;
        state.perfectDodged = false;
        state.dodgeReadyAt = now + state.stance.dodgeCooldown;
        state.readyAt = Math.max(state.readyAt, now + 8);
        state.buffered = false;
        state.plunging = false;
        String[] rolls = {"roll_forward", "roll_back", "roll_left", "roll_right"};
        animate(player, Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, rolls[Math.floorMod(dir, 4)]), 11, 0);
        sound(player, SoundEvents.BREEZE_JUMP, 0.6F, 1.5F);
        ServerPlayNetworking.send(player, new Feedback(Feedback.DODGE_COOLDOWN, state.stance.dodgeCooldown));
    }

    // ---- guard and parry ----

    public static void guard(ServerPlayer player, boolean on) {
        State state = state(player);
        Moveset set = CombatApi.moveset(player.getMainHandItem());
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (on && set != null && set.canGuard() && !state.guarding) {
            state.guarding = true;
            state.guardStart = player.level().getGameTime();
            if (speed != null) speed.addOrUpdateTransientModifier(new AttributeModifier(GUARD_SLOW, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            Identifier pose = Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, set.twoHanded() ? "guard_two" : "guard_one");
            broadcast(player, new Animate(player.getId(), pose.toString(), 0, 1));
        } else if (!on && state.guarding) {
            state.guarding = false;
            if (speed != null) speed.removeModifier(GUARD_SLOW);
            broadcast(player, new Animate(player.getId(), "", 0, 1));
        }
    }

    public enum Defense { NONE, DODGE, PARRY, BLOCK }

    /** What the victim does against this blow right now (the same answer within a tick). */
    public static Defense defense(LivingEntity victim, DamageSource source) {
        if (!(victim instanceof ServerPlayer player)) return Defense.NONE;
        State state = STATES.get(player.getUUID());
        if (state == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return Defense.NONE;
        long now = player.level().getGameTime();
        if (now < state.dodgeUntil) return Defense.DODGE;
        if (!state.guarding || source.getSourcePosition() == null) return Defense.NONE;
        Vec3 to = source.getSourcePosition().subtract(player.getEyePosition()).multiply(1, 0, 1).normalize();
        Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
        if (to.dot(look) < 0.2) return Defense.NONE; // from behind or the side: the guard does not cover it
        return now - state.guardStart <= state.stance.parryWindow ? Defense.PARRY : Defense.BLOCK;
    }

    /** A dodged or parried blow (the damage is cancelled): the effects of it. */
    public static void defended(ServerPlayer player, DamageSource source, Defense defense) {
        State state = state(player);
        ServerLevel level = player.level();
        long now = level.getGameTime();
        if (defense == Defense.DODGE) {
            if (state.perfectDodged || source.getEntity() == null) return;
            state.perfectDodged = true;
            state.counterUntil = now + COUNTER_TICKS;
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(1), player.getZ(), 12, 0.4, 0.5, 0.4, 0.05);
            sound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 1.6F);
            ServerPlayNetworking.send(player, new Feedback(Feedback.PERFECT_DODGE, 0));
        } else if (defense == Defense.PARRY) {
            state.counterUntil = now + COUNTER_TICKS;
            Entity attacker = source.getEntity();
            if (attacker instanceof LivingEntity living && living != player) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 4));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1));
                Vec3 away = living.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(0.8);
                living.push(away.x, 0.2, away.z);
                living.needsSync = true;
            }
            Vec3 at = player.getEyePosition().add(player.getLookAngle().scale(0.8));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 20, 0.15, 0.15, 0.15, 0.3);
            sound(player, SoundEvents.ANVIL_LAND, 0.8F, 1.8F);
            animate(player, Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, "parry"), 8, 0);
            ServerPlayNetworking.send(player, new Feedback(Feedback.PARRY, 0));
        }
    }

    /** Damage multiplier from stances and the guard (called for every blow, after dodges and parries). */
    public static float damageMultiplier(LivingEntity victim, DamageSource source) {
        float multiplier = 1;
        if (source.getEntity() instanceof ServerPlayer attacker && source.getDirectEntity() == attacker && CombatApi.moveset(attacker.getMainHandItem()) != null) {
            multiplier *= stance(attacker).damageDealt;
        }
        if (victim instanceof ServerPlayer player && CombatApi.moveset(player.getMainHandItem()) != null) {
            multiplier *= stance(player).damageTaken;
            if (defense(player, source) == Defense.BLOCK) {
                multiplier *= stance(player) == Stance.DEFENSIVE ? 0.25F : 0.35F;
                if (!player.isCreative()) player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                sound(player, SoundEvents.SHIELD_BLOCK.value(), 0.8F, 1.1F);
                Moveset set = CombatApi.moveset(player.getMainHandItem());
                animate(player, Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, set != null && set.twoHanded() ? "guard_hit_two" : "guard_hit_one"), 6, 0);
            }
        }
        return multiplier;
    }

    // ---- stances ----

    public static void cycleStance(ServerPlayer player) {
        State state = state(player);
        state.stance = state.stance.next();
        ServerPlayNetworking.send(player, new Feedback(Feedback.STANCE, state.stance.ordinal()));
        broadcast(player, new Animate(player.getId(), "stance:" + state.stance.ordinal(), 0, 2));
        sound(player, SoundEvents.ARMOR_EQUIP_IRON.value(), 0.7F, 1.2F);
    }

    // ---- helpers ----

    public static void animate(ServerPlayer player, Identifier animation, int ticks, int layer) {
        broadcast(player, new Animate(player.getId(), animation.toString(), ticks, layer));
    }

    static void broadcast(ServerPlayer player, Animate payload) {
        ServerPlayNetworking.send(player, payload);
        for (ServerPlayer other : PlayerLookup.tracking(player)) if (other != player) ServerPlayNetworking.send(other, payload);
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static SoundEvent whoosh(Moveset.Weight weight) {
        return weight == Moveset.Weight.HEAVY ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_SWEEP;
    }

    private static SoundEvent impact(Moveset.Weight weight) {
        return switch (weight) {
            case HEAVY -> SoundEvents.ANVIL_PLACE;
            case MEDIUM -> SoundEvents.PLAYER_ATTACK_STRONG;
            case LIGHT -> SoundEvents.PLAYER_ATTACK_CRIT;
        };
    }

    private static float pitch(Moveset.Weight weight) {
        return switch (weight) {
            case HEAVY -> 0.7F;
            case MEDIUM -> 1.0F;
            case LIGHT -> 1.35F;
        };
    }
}
