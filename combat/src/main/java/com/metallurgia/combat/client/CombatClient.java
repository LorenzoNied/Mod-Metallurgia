package com.metallurgia.combat.client;

import com.metallurgia.combat.CombatPayloads.Feedback;
import com.metallurgia.combat.CombatPayloads.Release;
import com.metallurgia.combat.CombatServer;
import com.metallurgia.combat.MetallurgiaCombat;
import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.combat.api.Moveset;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.HitResult;

/**
 * Client side of combat: holding the attack button with a move set weapon charges the special move
 * (particles and the bar under the crosshair, see CombatHud) and letting go sends it; the screen
 * shakes on hits. Clicks and animations stay Minecraft's.
 */
public class CombatClient implements ClientModInitializer {
    private static int held;
    private static float shakePower;
    private static int shakeTicks, shakeTotal;

    @Override
    public void onInitializeClient() {
        EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, MetallurgiaCombat.TRAIL, TrailRenderer::new);
        CombatHud.register();
        ClientPlayNetworking.registerGlobalReceiver(Feedback.TYPE, (payload, context) -> {
            if (payload.kind() == Feedback.HEAVY_HIT) shake(1.8F, 8);
            else shake(0.6F, 4);
        });
        ClientTickEvents.END_CLIENT_TICK.register(CombatClient::tick);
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

    private static void tick(Minecraft client) {
        if (shakeTicks > 0) shakeTicks--;
        var player = client.player;
        if (player == null) return;
        Moveset set = CombatApi.moveset(player.getMainHandItem());
        // Hold the attack button (not on a block: that is mining): charge the special move.
        boolean holding = client.gui.screen() == null && set != null && set.special() != null && client.options.keyAttack.isDown()
                && !onBlock(client) && !player.isSpectator();
        if (holding) {
            held++;
            if (held >= CombatServer.HOLD && held % 2 == 0) {
                var particle = held >= CombatServer.CHARGED ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ENCHANTED_HIT;
                for (int i = 0; i < (held >= CombatServer.CHARGED ? 3 : 1); i++) {
                    client.level.addParticle(particle, player.getX() + (player.getRandom().nextDouble() - 0.5) * 1.2, player.getY() + player.getRandom().nextDouble() * 2,
                            player.getZ() + (player.getRandom().nextDouble() - 0.5) * 1.2, 0, 0.06, 0);
                }
            }
            if (held == CombatServer.CHARGED) shake(0.5F, 4);
        } else if (held > 0) {
            if (held >= CombatServer.HOLD) ClientPlayNetworking.send(new Release(held));
            held = 0;
        }
    }

    /** Ticks the attack button has been held (for the charge bar). */
    public static int held() {
        return held;
    }
}
