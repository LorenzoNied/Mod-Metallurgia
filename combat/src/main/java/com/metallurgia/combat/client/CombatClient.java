package com.metallurgia.combat.client;

import com.metallurgia.combat.CombatPayloads.Action;
import com.metallurgia.combat.CombatPayloads.Animate;
import com.metallurgia.combat.CombatPayloads.Feedback;
import com.metallurgia.combat.CombatServer;
import com.metallurgia.combat.MetallurgiaCombat;
import com.metallurgia.combat.Stance;
import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.combat.api.Moveset;
import com.metallurgia.combat.client.anim.Animations;
import com.metallurgia.combat.client.anim.Animator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.HitResult;

/**
 * Client side of combat: the controls (left-click strikes, hold to charge the special, right-click
 * to guard, Alt to dodge in the direction you walk, V to change stance), the animations sent by the
 * server, hit stop and screen shake, and the HUD (CombatHud).
 */
public class CombatClient implements ClientModInitializer {
    public static final KeyMapping DODGE = new KeyMapping("key.metallurgia_combat.dodge", 342, KeyMapping.Category.GAMEPLAY); // left Alt
    public static final KeyMapping STANCE = new KeyMapping("key.metallurgia_combat.stance", 86, KeyMapping.Category.GAMEPLAY); // V

    private static int held, clickCooldown;
    private static boolean guarding, chargeSent;
    private static float shakePower;
    private static int shakeTicks, shakeTotal;
    static int dodgeCooldown, dodgeCooldownTotal = 1, comboHits, comboTicks, flashTicks;
    static String flash = "";
    static Stance stance = Stance.BALANCED;

    @Override
    public void onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(DODGE);
        KeyMappingHelper.registerKeyMapping(STANCE);
        EntityRendererRegistry.register(MetallurgiaCombat.TRAIL, TrailRenderer::new);
        CombatHud.register();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            Animations.clear();
            Animator.clear();
            stance = Stance.BALANCED;
        });
        ClientPlayNetworking.registerGlobalReceiver(Animate.TYPE, (payload, context) -> animate(payload));
        ClientPlayNetworking.registerGlobalReceiver(Feedback.TYPE, (payload, context) -> feedback(payload));
        // Right-click with a weapon that guards: no vanilla use (the guard is sent by the tick below).
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (level.isClientSide() && hand == net.minecraft.world.InteractionHand.MAIN_HAND) {
                Moveset set = CombatApi.moveset(player.getMainHandItem());
                if (set != null && set.canGuard()) return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(CombatClient::tick);
    }

    private static void animate(Animate payload) {
        if (payload.layer() == 2) { // a stance: "stance:N"
            Stance s = Stance.values()[Math.floorMod(Integer.parseInt(payload.animation().substring(7)), Stance.values().length)];
            Animator.stance(payload.entity(), s);
            return;
        }
        Identifier id = payload.animation().isEmpty() ? null : Identifier.parse(payload.animation());
        if (payload.layer() == 1) Animator.loop(payload.entity(), id);
        else if (id != null) Animator.play(payload.entity(), id, payload.ticks());
    }

    private static void feedback(Feedback payload) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        switch (payload.kind()) {
            case Feedback.HIT -> {
                Animator.pause(player.getId(), 2);
                shake(0.6F, 4);
                combo(payload.value());
            }
            case Feedback.HEAVY_HIT -> {
                Animator.pause(player.getId(), 4);
                shake(1.8F, 8);
                if (payload.value() > 0) combo(payload.value());
            }
            case Feedback.PARRY -> {
                Animator.pause(player.getId(), 5);
                shake(1.4F, 6);
                flash("hud.metallurgia_combat.parry");
            }
            case Feedback.PERFECT_DODGE -> flash("hud.metallurgia_combat.perfect_dodge");
            case Feedback.STANCE -> {
                stance = Stance.values()[Math.floorMod(payload.value(), Stance.values().length)];
                Animator.stance(player.getId(), stance);
                flash(stance.key());
            }
            case Feedback.DODGE_COOLDOWN -> {
                dodgeCooldown = payload.value();
                dodgeCooldownTotal = Math.max(1, payload.value());
            }
            default -> {
            }
        }
    }

    private static void combo(int hits) {
        comboHits = hits;
        comboTicks = 50;
    }

    private static void flash(String key) {
        flash = key;
        flashTicks = 30;
    }

    public static void shake(float power, int ticks) {
        if (power < shakePower && shakeTicks > 0) return;
        shakePower = power;
        shakeTicks = shakeTotal = ticks;
    }

    /** Camera offset (yaw, pitch) of the screen shake now. */
    public static float[] shake(float partialTicks) {
        if (shakeTicks <= 0) return new float[]{0, 0};
        float t = shakeTicks - partialTicks, fade = t / shakeTotal;
        float power = shakePower * fade;
        return new float[]{(float) Math.sin(t * 2.7) * power, (float) Math.cos(t * 3.3) * power};
    }

    private static boolean onBlock(Minecraft client) {
        return client.hitResult != null && client.hitResult.getType() == HitResult.Type.BLOCK;
    }

    /** A left-click: true if the move set took it (then vanilla does not attack). */
    public static boolean click(Minecraft client) {
        if (client.player == null || CombatApi.moveset(client.player.getMainHandItem()) == null || onBlock(client) || client.player.isSpectator()) return false;
        if (clickCooldown == 0) {
            ClientPlayNetworking.send(new Action(Action.STRIKE, 0));
            clickCooldown = 2; // the server keeps the real rhythm (and remembers an early click)
        }
        return true;
    }

    private static void tick(Minecraft client) {
        if (clickCooldown > 0) clickCooldown--;
        if (shakeTicks > 0) shakeTicks--;
        if (dodgeCooldown > 0) dodgeCooldown--;
        if (comboTicks > 0) comboTicks--;
        if (flashTicks > 0) flashTicks--;
        var player = client.player;
        if (player == null) return;
        Moveset set = CombatApi.moveset(player.getMainHandItem());
        boolean free = client.gui.screen() == null;
        // Hold the attack button: charge the special move.
        boolean holding = free && set != null && client.options.keyAttack.isDown() && !onBlock(client);
        if (holding) {
            held++;
            if (held == CombatServer.HOLD && set.special() != null) {
                ClientPlayNetworking.send(new Action(Action.CHARGE, 1));
                chargeSent = true;
            }
            if (held >= CombatServer.HOLD && held % 2 == 0) {
                var particle = held >= CombatServer.CHARGED ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ENCHANTED_HIT;
                for (int i = 0; i < (held >= CombatServer.CHARGED ? 3 : 1); i++) {
                    client.level.addParticle(particle, player.getX() + (player.getRandom().nextDouble() - 0.5) * 1.2, player.getY() + player.getRandom().nextDouble() * 2,
                            player.getZ() + (player.getRandom().nextDouble() - 0.5) * 1.2, 0, 0.06, 0);
                }
            }
            if (held == CombatServer.CHARGED) shake(0.5F, 4);
        } else if (held > 0) {
            if (held >= CombatServer.HOLD || chargeSent) ClientPlayNetworking.send(new Action(Action.RELEASE, held));
            held = 0;
            chargeSent = false;
        }
        // Hold right-click: guard.
        boolean guard = free && set != null && set.canGuard() && client.options.keyUse.isDown() && !onBlock(client);
        if (guard != guarding) {
            guarding = guard;
            ClientPlayNetworking.send(new Action(Action.GUARD, guard ? 1 : 0));
        }
        // Alt: a dodge roll the way you are walking (forward if standing still).
        while (DODGE.consumeClick()) {
            if (!free || dodgeCooldown > 0) continue;
            var move = player.input.getMoveVector();
            int dir = Math.abs(move.y) >= Math.abs(move.x) ? (move.y < -0.1F ? 1 : 0) : (move.x > 0 ? 2 : 3);
            ClientPlayNetworking.send(new Action(Action.DODGE, dir));
        }
        while (STANCE.consumeClick()) {
            if (free && set != null) ClientPlayNetworking.send(new Action(Action.STANCE, 0));
        }
    }

    public static int held() {
        return held;
    }
}
