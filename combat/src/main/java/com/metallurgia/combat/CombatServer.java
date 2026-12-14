package com.metallurgia.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.metallurgia.combat.CombatPayloads.Feedback;
import com.metallurgia.combat.CombatPayloads.Release;
import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.combat.api.Moveset;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * The server side of combat. Attacks are Minecraft's own; a hit with a move set weapon leaves a
 * trail in the weapon's color and shakes the screen. Holding the attack button and letting go uses
 * the weapon's special move (the charged version when held longer).
 */
public final class CombatServer {
    /** Ticks of holding the attack button for the special move, and for its charged version. */
    public static final int HOLD = 20, CHARGED = 50;

    /** Game time when each player can use a special move again (a short pause after one). */
    private static final Map<UUID, Long> READY_AT = new HashMap<>();
    /** Real time of each player's last release: a release can't claim a longer hold than the time since the one before. */
    private static final Map<UUID, Long> LAST_RELEASE = new HashMap<>();

    private CombatServer() {}

    static void register() {
        ServerPlayNetworking.registerGlobalReceiver(Release.TYPE, (payload, context) -> special(context.player(), honestHold(context.player(), payload.held())));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (player instanceof ServerPlayer server && hand == InteractionHand.MAIN_HAND && entity instanceof LivingEntity target && target.isAlive()) {
                hit(server, target);
            }
            return InteractionResult.PASS; // the attack itself stays Minecraft's
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            READY_AT.remove(handler.player.getUUID());
            LAST_RELEASE.remove(handler.player.getUUID());
        });
    }

    // ---- hits ----

    /** A Minecraft attack with a move set weapon is about to land: particles, and on a full-strength attack a trail and a screen shake. */
    static void hit(ServerPlayer player, LivingEntity target) {
        ItemStack weapon = player.getMainHandItem();
        Moveset set = CombatApi.moveset(weapon);
        if (set == null) return;
        ServerLevel level = player.level();
        var particle = CombatApi.hitParticle(weapon);
        if (particle != null) level.sendParticles(particle, target.getX(), target.getY(0.6), target.getZ(), 5, 0.2, 0.2, 0.2, 0.02);
        if (player.getAttackStrengthScale(0.5F) < 0.9F) return; // a spammed click: no trail or shake
        trail(level, player, weapon, set.trail(), target.distanceTo(player) + 1.0F);
        ServerPlayNetworking.send(player, new Feedback(set.weight() == Moveset.Weight.HEAVY ? Feedback.HEAVY_HIT : Feedback.HIT));
        CombatApi.onHit(player, target, weapon);
    }

    private static void trail(ServerLevel level, ServerPlayer player, ItemStack weapon, Moveset.Trail shape, float reach) {
        int color = CombatApi.trailColor(weapon);
        Vec3 look = player.getLookAngle(), eye = player.getEyePosition();
        float tilt = player.tickCount % 2 == 0 ? -20 : 20; // slashes alternate their angle
        switch (shape) {
            case RING -> TrailEntity.spawn(level, shape, player.position().add(0, 1.0, 0), 0, 0, reach * 2, 0, color, 7);
            case SLAM -> TrailEntity.spawn(level, shape, player.position().add(look.x * 1.2, 0.05, look.z * 1.2), 0, 0, reach * 2, 0, color, 10);
            case THRUST -> TrailEntity.spawn(level, shape, eye.add(look.scale(0.5)).add(0, -0.25, 0), player.getYRot(), player.getXRot(), reach, 0, color, 5);
            case SLASH -> TrailEntity.spawn(level, shape, eye.add(look.scale(1.4)).add(0, -0.3, 0), player.getYRot(), player.getXRot(), reach * 1.2F, tilt, color, 6);
            default -> {
            }
        }
    }

    // ---- special move ----

    /**
     * The hold the client claims, cut down to the ticks since its previous release (a modified client could claim a full
     * charge at once). An honest client sends a release only after holding the button, so this never shortens a real one.
     */
    public static int honestHold(ServerPlayer player, int held) {
        long now = Util.getMillis();
        Long last = LAST_RELEASE.put(player.getUUID(), now);
        if (last == null) return held;
        long ticks = (now - last) / 50 + 2; // + 2: a client's ticks are not exactly 50 ms
        return (int) Math.min(held, ticks);
    }

    /** The attack button was let go after {@code held} ticks: the special move, if held long enough. */
    public static void special(ServerPlayer player, int held) {
        ItemStack weapon = player.getMainHandItem();
        Moveset set = CombatApi.moveset(weapon);
        if (set == null || set.special() == null || held < HOLD || player.isSpectator()) return;
        long now = player.level().getGameTime();
        if (now < READY_AT.getOrDefault(player.getUUID(), 0L)) return;
        if (!set.special().perform(player, weapon, held >= CHARGED)) return;
        READY_AT.put(player.getUUID(), now + 12);
        player.level().sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY(1), player.getZ(), 1, 0, 0, 0, 0);
        ServerPlayNetworking.send(player, new Feedback(Feedback.HEAVY_HIT));
    }
}
