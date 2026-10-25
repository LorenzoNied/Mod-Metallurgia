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
 *   "bones": {                 // head (added to where you look), body, right_arm, left_arm, right_leg, left_leg, root
 *     "right_arm": {"rotation": [[0.0, -100, 40, 15], [0.3, -130, 75, 25], ...],   // [time 0..1, x, y, z] in degrees
 *                   "position": [[0.0, 0, 0, 0], ...]},                            // pixels added to the part
 *     "root": {"rotation": [...], "position": [...]}      // the whole body, around its middle (position in blocks)
 *   },
 *   "first_person": {"rotation": [...], "position": [...]}  // the held item seen in first person (degrees, blocks)
 * }
 * </pre>
 * A keyframe may end with an easing ("out_back", "snap"...): how it is reached from the one before.
 * Without one, keyframes are joined with Catmull-Rom curves, so motions flow without corners.
 */
public final class Animation {
    /**
     * How a keyframe is reached from the one before (its 5th value in the JSON, optional): "smooth"
     * (the default, a Catmull-Rom curve through the neighbours), "linear", "in" / "out" / "in_out" (quadratic),
     * "in_cubic" / "out_cubic" / "in_out_cubic", "in_back" (pulls back first: anticipation), "out_back"
     * (goes a little past it and settles: follow-through), "snap" (a very fast start: the blow itself).
     */
    enum Easing {
        SMOOTH, LINEAR, IN, OUT, IN_OUT, IN_CUBIC, OUT_CUBIC, IN_OUT_CUBIC, IN_BACK, OUT_BACK, SNAP;

        static Easing of(String name) {
            for (Easing e : values()) if (e.name().equalsIgnoreCase(name)) return e;
            return SMOOTH;
        }

        float apply(float u) {
            float c = 1.70158F;
            return switch (this) {
                case SMOOTH, LINEAR -> u;
                case IN -> u * u;
                case OUT -> 1 - (1 - u) * (1 - u);
                case IN_OUT -> u < 0.5F ? 2 * u * u : 1 - (float) Math.pow(-2 * u + 2, 2) / 2;
                case IN_CUBIC -> u * u * u;
                case OUT_CUBIC -> 1 - (float) Math.pow(1 - u, 3);
                case IN_OUT_CUBIC -> u < 0.5F ? 4 * u * u * u : 1 - (float) Math.pow(-2 * u + 2, 3) / 2;
                case IN_BACK -> (c + 1) * u * u * u - c * u * u;
                case OUT_BACK -> 1 + (c + 1) * (float) Math.pow(u - 1, 3) + c * (float) Math.pow(u - 1, 2);
                case SNAP -> 1 - (float) Math.pow(1 - u, 5);
            };
        }
    }

    /** One channel: keyframe times (0..1), their x, y, z values and how each is reached. */
    public static final class Track {
        final float[] times;
        final float[][] values;
        final Easing[] easings;

        Track(float[] times, float[][] values, Easing[] easings) {
            this.times = times;
            this.values = values;
            this.easings = easings;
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
            Easing easing = easings[i + 1];
            if (easing == Easing.SMOOTH) {
                for (int k = 0; k < 3; k++) out[k] = catmullRom(p0[k], p1[k], p2[k], p3[k], u);
            } else {
                float e = easing.apply(u);
                for (int k = 0; k < 3; k++) out[k] = p1[k] + (p2[k] - p1[k]) * e;
            }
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
        Easing[] easings = new Easing[keys.size()];
        for (int i = 0; i < keys.size(); i++) {
            JsonArray key = keys.get(i).getAsJsonArray();
            times[i] = key.get(0).getAsFloat();
            for (int k = 0; k < 3; k++) values[i][k] = key.get(k + 1).getAsFloat();
            easings[i] = key.size() > 4 ? Easing.of(key.get(4).getAsString()) : Easing.SMOOTH;
        }
        return new Track(times, values, easings);
    }
}
