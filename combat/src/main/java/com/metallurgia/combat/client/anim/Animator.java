package com.metallurgia.combat.client.anim;

import java.util.HashMap;
import java.util.Map;

import com.metallurgia.combat.MetallurgiaCombat;
import com.metallurgia.combat.Stance;
import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.combat.api.Moveset;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/**
 * What each player is playing: an action (a strike, a roll, a parry: once, stretched to its ticks),
 * a looping pose (guard, charging) and, under them, the idle pose of their stance while they hold a
 * weapon with a move set. Builds the pose of a frame by mixing them with their fade-in and fade-out.
 * A hit pauses the striker's action for a few ticks (hit stop).
 */
public final class Animator {
    /** A frame's pose: per bone an x, y, z rotation (radians) and position offset, and how much of it to use. */
    public static final class Pose {
        public final Map<String, float[]> rotation = new HashMap<>(), position = new HashMap<>();
        public final Map<String, Float> rotationWeight = new HashMap<>(), positionWeight = new HashMap<>();
        public final float[] fpRotation = new float[3], fpPosition = new float[3];
        public float fpWeight;
        public boolean empty = true;
    }

    private static final class Entry {
        @Nullable Animation action;
        double actionStart, pauseFrom = -1;
        int actionTicks = 10, pauseTicks;
        @Nullable Animation pose;
        double poseStart;
        Stance stance = Stance.BALANCED;
    }

    private static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    private static final float[] TMP = new float[3];

    private Animator() {}

    private static double now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    public static void clear() {
        ENTRIES.clear();
    }

    public static void play(int entity, Identifier animation, int ticks) {
        Entry entry = ENTRIES.computeIfAbsent(entity, k -> new Entry());
        entry.action = Animations.get(animation);
        entry.actionStart = now();
        entry.actionTicks = Math.max(1, ticks);
        entry.pauseFrom = -1;
    }

    /** A looping pose (guard, charging), or null to stop it. */
    public static void loop(int entity, @Nullable Identifier animation) {
        Entry entry = ENTRIES.computeIfAbsent(entity, k -> new Entry());
        Animation next = animation == null ? null : Animations.get(animation);
        if (next != entry.pose) entry.poseStart = now();
        entry.pose = next;
    }

    public static void stance(int entity, Stance stance) {
        ENTRIES.computeIfAbsent(entity, k -> new Entry()).stance = stance;
    }

    public static Stance stance(int entity) {
        Entry entry = ENTRIES.get(entity);
        return entry == null ? Stance.BALANCED : entry.stance;
    }

    /** Hit stop: the striker's action holds still for a moment. */
    public static void pause(int entity, int ticks) {
        Entry entry = ENTRIES.get(entity);
        if (entry == null || entry.action == null || entry.pauseFrom >= 0) return;
        entry.pauseFrom = now();
        entry.pauseTicks = ticks;
    }

    /** Whether this player is in the middle of an action (strike, roll...). */
    public static boolean acting(int entity) {
        Entry entry = ENTRIES.get(entity);
        return entry != null && entry.action != null && progress(entry) < 1;
    }

    private static double elapsed(Entry entry) {
        double now = now();
        if (entry.pauseFrom >= 0) {
            if (now < entry.pauseFrom + entry.pauseTicks) return entry.pauseFrom - entry.actionStart;
            return now - entry.actionStart - entry.pauseTicks;
        }
        return now - entry.actionStart;
    }

    private static double progress(Entry entry) {
        return elapsed(entry) / entry.actionTicks;
    }

    /** The pose of a player this frame (empty if nothing plays). */
    public static Pose pose(int entityId, Pose out) {
        out.rotation.clear();
        out.position.clear();
        out.rotationWeight.clear();
        out.positionWeight.clear();
        out.fpWeight = 0;
        out.empty = true;
        Entry entry = ENTRIES.get(entityId);
        Minecraft mc = Minecraft.getInstance();
        Entity entity = mc.level == null ? null : mc.level.getEntity(entityId);
        Moveset set = entity instanceof Player player ? CombatApi.moveset(player.getMainHandItem()) : null;
        // 1. Idle pose of the stance (only arms and body), while holding a move set weapon.
        if (set != null) {
            Stance stance = entry == null ? Stance.BALANCED : entry.stance;
            String prefix = "idle_" + stance.name().toLowerCase() + "_";
            Animation animation = Animations.get(Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, prefix + set.pose())); // how this kind of weapon is held
            if (animation == null) animation = Animations.get(Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, prefix + (set.twoHanded() ? "two" : "one")));
            if (animation != null) apply(animation, (float) ((now() / 20 % animation.length) / animation.length), 1, out);
        }
        if (entry == null) return out;
        // 2. Looping pose (guard, charging).
        if (entry.pose != null) {
            Animation pose = entry.pose;
            double seconds = (now() - entry.poseStart) / 20;
            float fadeIn = (float) Math.min(1, seconds / Math.max(0.01, pose.blend));
            apply(pose, (float) ((seconds % pose.length) / pose.length), fadeIn, out);
        }
        // 3. The action on top.
        if (entry.action != null) {
            double p = progress(entry);
            if (p >= 1) {
                entry.action = null;
            } else {
                Animation action = entry.action;
                double seconds = p * action.length, left = (1 - p) * action.length;
                float weight = (float) Math.min(1, Math.min(seconds / Math.max(0.01, action.blend), left / Math.max(0.01, action.blend)));
                apply(action, (float) p, weight, out);
            }
        }
        return out;
    }

    /** Mixes one animation at time t (0..1) into the pose, with this weight. */
    private static void apply(Animation animation, float t, float weight, Pose out) {
        if (weight <= 0) return;
        out.empty = false;
        for (var e : animation.rotations.entrySet()) {
            e.getValue().sample(t, TMP);
            mix(out.rotation, out.rotationWeight, e.getKey(), TMP[0] * DEG, TMP[1] * DEG, TMP[2] * DEG, weight);
        }
        for (var e : animation.positions.entrySet()) {
            e.getValue().sample(t, TMP);
            mix(out.position, out.positionWeight, e.getKey(), TMP[0], TMP[1], TMP[2], weight);
        }
        if (animation.firstPersonRotation != null || animation.firstPersonPosition != null) {
            float[] r = new float[3], p = new float[3];
            if (animation.firstPersonRotation != null) animation.firstPersonRotation.sample(t, r);
            if (animation.firstPersonPosition != null) animation.firstPersonPosition.sample(t, p);
            for (int k = 0; k < 3; k++) {
                out.fpRotation[k] = out.fpWeight == 0 ? r[k] * weight : out.fpRotation[k] + (r[k] - out.fpRotation[k]) * weight;
                out.fpPosition[k] = out.fpWeight == 0 ? p[k] * weight : out.fpPosition[k] + (p[k] - out.fpPosition[k]) * weight;
            }
            out.fpWeight = Math.max(out.fpWeight, weight);
        }
    }

    private static final float DEG = (float) (Math.PI / 180);

    /** A later layer covers an earlier one by its weight. */
    private static void mix(Map<String, float[]> values, Map<String, Float> weights, String bone, float x, float y, float z, float weight) {
        float[] v = values.get(bone);
        if (v == null) {
            values.put(bone, new float[]{x, y, z});
            weights.put(bone, weight);
            return;
        }
        v[0] += (x - v[0]) * weight;
        v[1] += (y - v[1]) * weight;
        v[2] += (z - v[2]) * weight;
        weights.put(bone, Math.max(weights.get(bone), weight));
    }
}
