package com.metallurgia.forging.power;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/** Bleeding from the cleaver: 1 damage a second for a few seconds, with drops of blood falling off the target. */
public final class Bleeding {
    public static final float DAMAGE = 1.0F;
    private static final int BLOOD = 0x8A0A0A;
    /** Ticks of bleeding left on each creature. */
    private static final Map<LivingEntity, Integer> LEFT = new WeakHashMap<>();

    private Bleeding() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
    }

    /** Makes the target bleed for this many seconds (a new cut does not add up, it only keeps the longer one). */
    public static void apply(LivingEntity target, int seconds) {
        LEFT.merge(target, seconds * 20, Math::max);
    }

    public static boolean isBleeding(LivingEntity target) {
        return LEFT.containsKey(target);
    }

    private static void tick() {
        Iterator<Map.Entry<LivingEntity, Integer>> it = LEFT.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<LivingEntity, Integer> entry = it.next();
            LivingEntity target = entry.getKey();
            int left = entry.getValue() - 1;
            if (left <= 0 || !target.isAlive() || !(target.level() instanceof ServerLevel level)) {
                it.remove();
                continue;
            }
            entry.setValue(left);
            if (left % 20 == 0) target.hurtServer(level, level.damageSources().generic(), DAMAGE);
            if (left % 5 == 0) level.sendParticles(new DustParticleOptions(BLOOD, 1.0F), target.getX(), target.getY(0.6), target.getZ(), 2, 0.2, 0.25, 0.2, 0);
        }
    }
}
