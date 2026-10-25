package com.metallurgia.combat.client.anim;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jspecify.annotations.Nullable;

/**
 * A keyframe animation (assets/&lt;namespace&gt;/combat_animations/&lt;path&gt;.json):
 * <pre>
 * {
 *   "length": 0.45,            // seconds (a strike is stretched to its own duration)
 *   "loop": false,
 *   "blend": 0.06,             // seconds to fade in and out over the normal pose
 *   "bones": {                 // head, body, right_arm, left_arm, right_leg, left_leg, root
 *     "right_arm": {"rotation": [[0.0, -100, 40, 15], [0.3, -130, 75, 25], ...],   // [time 0..1, x, y, z] in degrees
 *                   "position": [[0.0, 0, 0, 0], ...]},                            // pixels added to the part
 *     "root": {"rotation": [...], "position": [...]}      // the whole body, around its middle (position in blocks)
 *   },
 *   "first_person": {"rotation": [...], "position": [...]}  // the held item seen in first person (degrees, blocks)
 * }
 * </pre>
 * Keyframes are joined with Catmull-Rom curves, so motions flow without corners.
 */
public final class Animation {
    /** One channel: keyframe times (0..1) and their x, y, z values. */
    public static final class Track {
        final float[] times;
        final float[][] values;

        Track(float[] times, float[][] values) {
            this.times = times;
            this.values = values;
        }

        /** The value at time t (0..1), written into out. */
        public void sample(float t, float[] out) {
            int n = times.length;
            if (n == 1 || t <= times[0]) {
                System.arraycopy(values[0], 0, out, 0, 3);
                return;
            }
            if (t >= times[n - 1]) {
                System.arraycopy(values[n - 1], 0, out, 0, 3);
                return;
            }
            int i = 0;
            while (i < n - 2 && t > times[i + 1]) i++;
            float span = times[i + 1] - times[i];
            float u = span <= 0 ? 1 : (t - times[i]) / span;
            float[] p0 = values[Math.max(0, i - 1)], p1 = values[i], p2 = values[i + 1], p3 = values[Math.min(n - 1, i + 2)];
            for (int k = 0; k < 3; k++) out[k] = catmullRom(p0[k], p1[k], p2[k], p3[k], u);
        }

        private static float catmullRom(float p0, float p1, float p2, float p3, float u) {
            float u2 = u * u, u3 = u2 * u;
            return 0.5F * (2 * p1 + (-p0 + p2) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u2 + (-p0 + 3 * p1 - 3 * p2 + p3) * u3);
        }
    }

    public final float length, blend;
    public final boolean loop;
    public final Map<String, Track> rotations = new HashMap<>(), positions = new HashMap<>();
    public final @Nullable Track firstPersonRotation, firstPersonPosition;

    Animation(JsonObject json) {
        length = json.has("length") ? json.get("length").getAsFloat() : 0.5F;
        blend = json.has("blend") ? json.get("blend").getAsFloat() : 0.06F;
        loop = json.has("loop") && json.get("loop").getAsBoolean();
        if (json.has("bones")) {
            for (var bone : json.getAsJsonObject("bones").entrySet()) {
                JsonObject channels = bone.getValue().getAsJsonObject();
                if (channels.has("rotation")) rotations.put(bone.getKey(), track(channels.get("rotation")));
                if (channels.has("position")) positions.put(bone.getKey(), track(channels.get("position")));
            }
        }
        JsonObject fp = json.has("first_person") ? json.getAsJsonObject("first_person") : null;
        firstPersonRotation = fp != null && fp.has("rotation") ? track(fp.get("rotation")) : null;
        firstPersonPosition = fp != null && fp.has("position") ? track(fp.get("position")) : null;
    }

    private static Track track(JsonElement element) {
        JsonArray keys = element.getAsJsonArray();
        float[] times = new float[keys.size()];
        float[][] values = new float[keys.size()][3];
        for (int i = 0; i < keys.size(); i++) {
            JsonArray key = keys.get(i).getAsJsonArray();
            times[i] = key.get(0).getAsFloat();
            for (int k = 0; k < 3; k++) values[i][k] = key.get(k + 1).getAsFloat();
        }
        return new Track(times, values);
    }
}
