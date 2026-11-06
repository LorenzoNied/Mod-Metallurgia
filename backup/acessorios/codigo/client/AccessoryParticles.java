package com.metallurgia.client;

import java.util.Set;

import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.forging.LegendaryPowers;
import com.metallurgia.metal.Metal;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/** The accessory effects made of particles: elemental steps, falling feathers, the flame crown's fire and the light pillar's sparks. */
public final class AccessoryParticles {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientLevel level = client.level;
            if (level == null || client.isPaused()) return;
            for (Player player : level.players()) {
                if (player.isInvisible()) continue;
                Set<AccessoryEffect> effects = Accessories.active(player);
                Metal metal = Accessories.metal(player);
                if (!effects.isEmpty() && metal != null) tick(level, player, effects, metal);
            }
        });
    }

    private static void tick(ClientLevel level, Player player, Set<AccessoryEffect> effects, Metal metal) {
        RandomSource random = player.getRandom();
        long time = level.getGameTime();
        boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.001;
        if (effects.contains(AccessoryEffect.ELEMENTAL_STEPS) && moving && player.onGround() && time % 2 == 0) {
            level.addParticle(LegendaryPowers.auraParticle(metal), player.getX() + (random.nextDouble() - 0.5) * 0.4, player.getY() + 0.05,
                    player.getZ() + (random.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
        }
        if (effects.contains(AccessoryEffect.FALLING_FEATHERS) && time % 6 == 0) {
            double angle = random.nextDouble() * Math.PI * 2, radius = 0.4 + random.nextDouble() * 0.8;
            level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, Items.FEATHER), player.getX() + Math.cos(angle) * radius,
                    player.getY() + 2.2 + random.nextDouble() * 0.5, player.getZ() + Math.sin(angle) * radius, 0, -0.03, 0);
        }
        if (effects.contains(AccessoryEffect.FLAME_CROWN) && time % 4 == 0) {
            double angle = random.nextDouble() * Math.PI * 2;
            level.addParticle(ParticleTypes.SMALL_FLAME, player.getX() + Math.cos(angle) * 0.25, player.getEyeY() + 0.3,
                    player.getZ() + Math.sin(angle) * 0.25, 0, 0.02, 0);
        }
        if (effects.contains(AccessoryEffect.LIGHT_PILLAR) && !moving && time % 3 == 0) {
            double angle=time*.07+player.getId(),backX=Math.cos(angle)*1.13,backZ=Math.sin(angle)*1.13;
            level.addParticle(ParticleTypes.END_ROD,player.getX()+backX+(random.nextDouble()-.5)*.12,player.getY()+random.nextDouble()*2,
                    player.getZ()+backZ+(random.nextDouble()-.5)*.12,0,.08,0);
        }
    }

    private AccessoryParticles() {}
}
