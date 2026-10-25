import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Writes the combat animations (combat/src/main/resources/assets/metallurgia_combat/combat_animations/*.json).
 * Run from the project folder: java combat/tools/GenerateAnimations.java
 *
 * Angles in degrees on the vanilla player model. The held item sticks out at a right angle to the
 * arm: with the arm hanging down the blade points forward, with the arm forward it points up. So a
 * level slash keeps the arm at about -45 and swings it sideways; a thrust keeps it near -50.
 * - arms: x -90 = forward, -170 = straight up; right arm y + swings out to the right, - across the
 *   body (left arm: y + across, - out); z + lifts the right arm out sideways (left arm: z -).
 * - body: y + turns the chest to the right, x + bends forward. legs: x - steps forward.
 * - head: added to where the player looks (y + to the right, x + down).
 * - root (whole body, around its middle): x - flips forward, y + turns left, z + rolls left;
 *   position in blocks (y up, z - forward).
 * - first person (the held item): x + tips it back towards you, - forward and down; y + swings it
 *   left; z + rolls it left; position in blocks (x right, y up, z - away from you).
 *
 * Every strike has the same rhythm (fractions of its time): a slow wind-up that settles into the
 * cocked pose (to WIND), the blow itself, very fast (to HIT), a follow-through that goes past and
 * settles back (to FOLLOW), a short hold (to HOLD) and the recovery. The server lands the hit at 40%.
 */
public class GenerateAnimations {
    static final File DIR = new File("combat/src/main/resources/assets/metallurgia_combat/combat_animations");
    static final float WIND = 0.36F, HIT = 0.48F, FOLLOW = 0.6F, HOLD = 0.72F;

    record K(float t, float x, float y, float z, String ease) {}

    /** An animation being built. */
    static final class A {
        final String name;
        final float length;
        boolean loop;
        float blend = 0.05F;
        final Map<String, List<K>> rot = new LinkedHashMap<>(), pos = new LinkedHashMap<>();
        final List<K> fpRot = new ArrayList<>(), fpPos = new ArrayList<>();

        A(String name, float length) {
            this.name = name;
            this.length = length;
        }

        static void put(List<K> keys, float t, float x, float y, float z, String ease) {
            keys.removeIf(k -> k.t == t);
            keys.add(new K(t, x, y, z, ease));
            keys.sort((a, b) -> Float.compare(a.t, b.t));
        }

        A r(String bone, float t, float x, float y, float z, String ease) {
            put(rot.computeIfAbsent(bone, k -> new ArrayList<>()), t, x, y, z, ease);
            return this;
        }

        A r(String bone, float t, float x, float y, float z) {
            return r(bone, t, x, y, z, null);
        }

        A p(String bone, float t, float x, float y, float z, String ease) {
            put(pos.computeIfAbsent(bone, k -> new ArrayList<>()), t, x, y, z, ease);
            return this;
        }

        A p(String bone, float t, float x, float y, float z) {
            return p(bone, t, x, y, z, null);
        }

        A fr(float t, float x, float y, float z, String ease) {
            put(fpRot, t, x, y, z, ease);
            return this;
        }

        A fr(float t, float x, float y, float z) {
            return fr(t, x, y, z, null);
        }

        A fp(float t, float x, float y, float z, String ease) {
            put(fpPos, t, x, y, z, ease);
            return this;
        }

        A fp(float t, float x, float y, float z) {
            return fp(t, x, y, z, null);
        }

        /** Right arm, and the left hand on the same grip (two-handed weapons). */
        A grip(float t, float x, float y, float z, String ease) {
            r("right_arm", t, x, y, z, ease);
            return r("left_arm", t, x + 5, y + 28, -z * 0.5F, ease);
        }

        A grip(float t, float x, float y, float z) {
            return grip(t, x, y, z, null);
        }

        A arm(boolean twoHanded, float t, float x, float y, float z, String ease) {
            return twoHanded ? grip(t, x, y, z, ease) : r("right_arm", t, x, y, z, ease);
        }

        A loop() {
            loop = true;
            return this;
        }

        A blend(float seconds) {
            blend = seconds;
            return this;
        }

        void write() throws IOException {
            StringBuilder json = new StringBuilder("{\n");
            json.append("  \"length\": ").append(num(length)).append(",\n");
            json.append("  \"loop\": ").append(loop).append(",\n");
            json.append("  \"blend\": ").append(num(blend)).append(",\n");
            json.append("  \"bones\": {\n");
            List<String> bones = new ArrayList<>(rot.keySet());
            for (String b : pos.keySet()) if (!bones.contains(b)) bones.add(b);
            for (int i = 0; i < bones.size(); i++) {
                String bone = bones.get(i);
                json.append("    \"").append(bone).append("\": {");
                boolean first = true;
                if (rot.containsKey(bone)) {
                    json.append("\"rotation\": ").append(keys(rot.get(bone)));
                    first = false;
                }
                if (pos.containsKey(bone)) json.append(first ? "" : ", ").append("\"position\": ").append(keys(pos.get(bone)));
                json.append("}").append(i < bones.size() - 1 ? ",\n" : "\n");
            }
            json.append("  }");
            if (!fpRot.isEmpty() || !fpPos.isEmpty()) {
                json.append(",\n  \"first_person\": {");
                if (!fpRot.isEmpty()) json.append("\"rotation\": ").append(keys(fpRot));
                if (!fpPos.isEmpty()) json.append(fpRot.isEmpty() ? "" : ", ").append("\"position\": ").append(keys(fpPos));
                json.append("}");
            }
            json.append("\n}\n");
            Files.writeString(new File(DIR, name + ".json").toPath(), json.toString());
        }

        static String keys(List<K> keys) {
            StringBuilder s = new StringBuilder("[");
            for (int i = 0; i < keys.size(); i++) {
                K k = keys.get(i);
                s.append("[").append(num(k.t)).append(", ").append(num(k.x)).append(", ").append(num(k.y)).append(", ").append(num(k.z));
                if (k.ease != null) s.append(", \"").append(k.ease).append("\"");
                s.append("]");
                if (i < keys.size() - 1) s.append(", ");
            }
            return s.append("]").toString();
        }

        static String num(float f) {
            return f == Math.round(f) ? String.valueOf(Math.round(f)) : String.format(Locale.ROOT, "%.3f", f).replaceAll("0+$", "");
        }
    }

    static final List<A> ALL = new ArrayList<>();

    static A a(String name, float length) {
        A a = new A(name, length);
        ALL.add(a);
        return a;
    }

    public static void main(String[] args) throws IOException {
        DIR.mkdirs();
        for (File old : DIR.listFiles()) old.delete();
        swords();
        katana();
        greatsword();
        rapierAndDagger();
        spearAndPolearm();
        heavyAndAxe();
        clawsAndDual();
        moves();
        defense();
        poses();
        specials();
        for (A a : ALL) a.write();
        System.out.println("Wrote " + ALL.size() + " combat animations to " + DIR);
    }

    /** The five beats of a strike, each with how it is reached. */
    static final float[] BEATS = {0, WIND, HIT, FOLLOW, HOLD, 1};
    static final String[] EASES = {null, "out", "snap", "out_back", "linear", "in_out"};

    /** Sets a bone on the five beats (values per beat: x, y, z). */
    static void beats(A a, String bone, boolean position, float[][] v) {
        for (int i = 0; i < v.length; i++) {
            if (position) a.p(bone, BEATS[i], v[i][0], v[i][1], v[i][2], EASES[i]);
            else a.r(bone, BEATS[i], v[i][0], v[i][1], v[i][2], EASES[i]);
        }
    }

    static void armBeats(A a, boolean twoHanded, float[][] v) {
        for (int i = 0; i < v.length; i++) a.arm(twoHanded, BEATS[i], v[i][0], v[i][1], v[i][2], EASES[i]);
    }

    static void fpBeats(A a, float[][] rot, float[][] pos) {
        for (int i = 0; i < rot.length; i++) a.fr(BEATS[i], rot[i][0], rot[i][1], rot[i][2], EASES[i]);
        for (int i = 0; i < pos.length; i++) a.fp(BEATS[i], pos[i][0], pos[i][1], pos[i][2], EASES[i]);
    }

    /** The chest turns with the blow and the head follows a little (it still looks at the target). */
    static void torso(A a, float[][] body) {
        beats(a, "body", false, body);
        float[][] head = new float[body.length][];
        for (int i = 0; i < body.length; i++) head[i] = new float[]{-body[i][0] * 0.4F, body[i][1] * 0.25F, body[i][2] * 0.3F};
        beats(a, "head", false, head);
    }

    // ---- shared strike shapes ----

    /** A level slash. dir 1 = from the right to the left, -1 = backhand. power scales the arc, the turn and the step. */
    static A slash(String name, float length, int dir, float power, boolean twoHanded, float arm) {
        A a = a(name, length);
        float d = dir, arc = 70 * power, turn = 32 * power;
        armBeats(a, twoHanded, new float[][]{
                {-30, d * arc * 0.3F, 8},
                {arm - 45, d * arc, d > 0 ? 30 : 4},        // cocked: high and out on the side it comes from
                {arm, -d * arc * 0.55F, d > 0 ? 6 : 20},     // the blade passes in front
                {arm + 8, -d * arc * 1.05F, d > 0 ? 0 : 24}, // past the target
                {arm + 10, -d * arc * 0.95F, 4},
                {-30, -d * arc * 0.25F, 6}});
        if (!twoHanded) beats(a, "left_arm", false, new float[][]{{-15, 0, -8}, {-30, -15 * d, -18}, {-35, 15 * d, -22}, {-30, 20 * d, -20}, {-28, 15 * d, -15}, {-15, 0, -8}});
        torso(a, new float[][]{{0, d * turn * 0.2F, 0}, {-2, d * turn, d * 4}, {8, -d * turn * 0.6F, -d * 3}, {10, -d * turn * 1.1F, -d * 5}, {8, -d * turn, -d * 4}, {0, 0, 0}});
        beats(a, "right_leg", false, new float[][]{{0, 0, 0}, {8, 0, 3}, {-22 * power, 0, 3}, {-25 * power, 0, 3}, {-22 * power, 0, 3}, {0, 0, 0}});
        beats(a, "left_leg", false, new float[][]{{0, 0, 0}, {-6, 0, -3}, {16 * power, 0, -3}, {18 * power, 0, -3}, {16 * power, 0, -3}, {0, 0, 0}});
        beats(a, "root", true, new float[][]{{0, 0, 0}, {0, -0.03F, 0.05F}, {0, -0.08F * power, -0.12F * power}, {0, -0.1F * power, -0.16F * power}, {0, -0.08F * power, -0.14F * power}, {0, 0, 0}});
        fpBeats(a, new float[][]{{10, -d * 15, -d * 20}, {28, -d * 26, -d * 48}, {-15, d * 35, d * 40}, {-20, d * 50, d * 48}, {-18, d * 46, d * 45}, {0, 0, 0}},
                new float[][]{{d * 0.05F, 0.08F, 0}, {d * 0.06F, 0.28F, 0.05F}, {-d * 0.2F, 0, -0.18F}, {-d * 0.3F, -0.05F, -0.14F}, {-d * 0.28F, -0.04F, -0.12F}, {0, 0, 0}});
        return a;
    }

    /** A chop from above (crouching into it). */
    static A overhead(String name, float length, float power, boolean twoHanded) {
        A a = a(name, length);
        armBeats(a, twoHanded, new float[][]{{-100, 0, 8}, {-178, -6, 6}, {-55, -6, 0}, {-22, -6, 0}, {-26, -6, 0}, {-35, 0, 5}});
        if (!twoHanded) beats(a, "left_arm", false, new float[][]{{-15, 0, -10}, {-40, 0, -25}, {-15, 0, -30}, {-10, 0, -28}, {-12, 0, -25}, {-15, 0, -8}});
        torso(a, new float[][]{{-4, 6, 0}, {-16, 12, 0}, {22 * power, -4, 0}, {30 * power, -6, 0}, {28 * power, -6, 0}, {0, 0, 0}});
        beats(a, "right_leg", false, new float[][]{{0, 0, 0}, {6, 0, 0}, {-28 * power, 0, 0}, {-32 * power, 0, 0}, {-30 * power, 0, 0}, {0, 0, 0}});
        beats(a, "left_leg", false, new float[][]{{0, 0, 0}, {-4, 0, 0}, {18 * power, 0, 0}, {22 * power, 0, 0}, {20 * power, 0, 0}, {0, 0, 0}});
        beats(a, "root", true, new float[][]{{0, 0, 0}, {0, 0.04F, 0.05F}, {0, -0.12F * power, -0.14F * power}, {0, -0.18F * power, -0.18F * power}, {0, -0.16F * power, -0.16F * power}, {0, 0, 0}});
        fpBeats(a, new float[][]{{20, 0, 0}, {68, 4, -6}, {-60, 0, 0}, {-92, 0, 0}, {-88, 0, 0}, {0, 0, 0}},
                new float[][]{{0, 0.1F, 0}, {twoHanded ? -0.12F : 0, 0.32F, 0.12F}, {twoHanded ? -0.14F : -0.04F, -0.12F, -0.16F}, {-0.06F, -0.34F, -0.12F}, {-0.06F, -0.32F, -0.1F}, {0, 0, 0}});
        return a;
    }

    /** A thrust straight ahead. height: arm angle (-50 level, -65 high, -40 low); lunge scales the step. */
    static A thrust(String name, float length, float height, float lunge, boolean twoHanded) {
        A a = a(name, length);
        armBeats(a, twoHanded, new float[][]{{-30, 15, 10}, {height + 28, 32, 16}, {height, -4, 0}, {height - 2, -6, 0}, {height - 2, -5, 0}, {-30, 5, 5}});
        beats(a, "right_arm", true, new float[][]{{0, 0, 1}, {0, 0, 4}, {0, 0, -4}, {0, 0, -5}, {0, 0, -4.5F}, {0, 0, 0}});
        if (twoHanded) beats(a, "left_arm", true, new float[][]{{0, 0, 1}, {0, 0, 3}, {0, 0, -3}, {0, 0, -4}, {0, 0, -3.5F}, {0, 0, 0}});
        else beats(a, "left_arm", false, new float[][]{{-15, 0, -10}, {-30, -15, -25}, {-15, -25, -40}, {-12, -25, -42}, {-14, -22, -38}, {-15, 0, -8}});
        torso(a, new float[][]{{0, 15, 0}, {-2, 40, 0}, {12 * lunge, -12, 0}, {15 * lunge, -16, 0}, {14 * lunge, -14, 0}, {0, 0, 0}});
        beats(a, "right_leg", false, new float[][]{{0, 0, 0}, {10, 0, 0}, {-38 * lunge, 0, 0}, {-42 * lunge, 0, 0}, {-40 * lunge, 0, 0}, {0, 0, 0}});
        beats(a, "left_leg", false, new float[][]{{0, 0, 0}, {-8, 0, 0}, {26 * lunge, 0, 0}, {30 * lunge, 0, 0}, {28 * lunge, 0, 0}, {0, 0, 0}});
        beats(a, "root", true, new float[][]{{0, 0, 0}, {0, -0.02F, 0.1F}, {0, -0.1F * lunge, -0.25F * lunge}, {0, -0.12F * lunge, -0.3F * lunge}, {0, -0.11F * lunge, -0.28F * lunge}, {0, 0, 0}});
        fpBeats(a, new float[][]{{-40, 0, -5}, {-62, -8, -18}, {-80, 0, 0}, {-84, 0, 0}, {-82, 0, 0}, {0, 0, 0}},
                new float[][]{{0.02F, 0, 0.05F}, {0.08F, -0.02F, 0.2F}, {twoHanded ? -0.12F : -0.05F, 0.02F, -0.42F}, {-0.05F, 0.02F, -0.5F}, {-0.05F, 0.02F, -0.47F}, {0, 0, 0}});
        return a;
    }

    /** A rising cut. */
    static A uppercut(String name, float length, boolean twoHanded) {
        A a = a(name, length);
        armBeats(a, twoHanded, new float[][]{{-25, -10, 10}, {-5, -22, 12}, {-145, 12, 0}, {-172, 16, 0}, {-165, 14, 0}, {-35, 0, 5}});
        torso(a, new float[][]{{8, 6, 0}, {22, 16, 0}, {-12, -8, 0}, {-18, -10, 0}, {-15, -8, 0}, {0, 0, 0}});
        beats(a, "root", true, new float[][]{{0, -0.06F, 0}, {0, -0.18F, 0.02F}, {0, 0.1F, -0.12F}, {0, 0.14F, -0.14F}, {0, 0.12F, -0.12F}, {0, 0, 0}});
        fpBeats(a, new float[][]{{-50, 8, 0}, {-72, 12, 0}, {40, -6, 0}, {58, -8, 0}, {55, -6, 0}, {0, 0, 0}},
                new float[][]{{0, -0.15F, 0}, {0.05F, -0.32F, 0}, {0, 0.22F, -0.1F}, {0, 0.32F, -0.06F}, {0, 0.3F, -0.05F}, {0, 0, 0}});
        return a;
    }

    /** A spin of the whole body with the weapon held out (turns: how many; direction 1 to the right). */
    static A spin(String name, float length, float turns, boolean twoHanded, int direction) {
        A a = a(name, length);
        float end = -360 * turns * direction;
        a.r("root", 0, 0, 0, 0).r("root", 0.2F, 0, 30 * direction, 0, "out").r("root", 0.85F, 0, end, 0, "in_out").r("root", 1, 0, end, 0, "linear");
        if (twoHanded) a.grip(0, -45, 20, 10).grip(0.2F, -50, 35, 25, "out").grip(0.45F, -45, -10, 45, "snap").grip(0.85F, -45, -10, 45, "linear").grip(1, -35, 0, 8, "in_out");
        else {
            a.r("right_arm", 0, -40, 25, 25).r("right_arm", 0.2F, -50, 40, 35, "out").r("right_arm", 0.45F, -80, 0, 88, "snap").r("right_arm", 0.85F, -80, 0, 88, "linear").r("right_arm", 1, -30, 0, 8, "in_out");
            a.r("left_arm", 0, -15, 0, -20).r("left_arm", 0.45F, -25, 0, -65, "out").r("left_arm", 0.85F, -25, 0, -65, "linear").r("left_arm", 1, -15, 0, -8, "in_out");
        }
        a.r("body", 0, 5, 18 * direction, 0).r("body", 0.2F, 0, 30 * direction, 0, "out").r("body", 0.45F, 10, 0, 0, "snap").r("body", 1, 0, 0, 0, "in_out");
        a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.45F, -18, 0, 10, "out").r("right_leg", 0.85F, -18, 0, 10).r("right_leg", 1, 0, 0, 0, "in_out")
                .r("left_leg", 0, 0, 0, 0).r("left_leg", 0.45F, 12, 0, -10, "out").r("left_leg", 0.85F, 12, 0, -10).r("left_leg", 1, 0, 0, 0, "in_out");
        a.p("root", 0, 0, 0, 0).p("root", 0.45F, 0, -0.1F, 0, "out").p("root", 0.85F, 0, -0.1F, 0).p("root", 1, 0, 0, 0, "in_out");
        a.fr(0, 10, -30 * direction, -25 * direction).fr(0.2F, 20, -55 * direction, -40 * direction, "out").fr(0.45F, -20, 70 * direction, 50 * direction, "snap")
                .fr(0.85F, -15, 110 * direction, 40 * direction, "linear").fr(1, 0, 0, 0, "in_out");
        a.fp(0, 0.1F * direction, 0.05F, 0).fp(0.2F, 0.22F * direction, 0.1F, 0, "out").fp(0.45F, -0.42F * direction, -0.1F, -0.12F, "snap")
                .fp(0.85F, -0.55F * direction, -0.1F, 0, "linear").fp(1, 0, 0, 0, "in_out");
        return a;
    }

    /** Both hands raise the weapon and smash it into the ground. */
    static A slam(String name, float length, float power) {
        A a = a(name, length);
        armBeats(a, true, new float[][]{{-120, -5, 0}, {-180, -5, 0}, {-45, -5, 0}, {-12, -5, 0}, {-15, -5, 0}, {-35, 0, 5}});
        torso(a, new float[][]{{-6, 0, 0}, {-22, 0, 0}, {32 * power, 0, 0}, {42 * power, 0, 0}, {40 * power, 0, 0}, {0, 0, 0}});
        beats(a, "right_leg", false, new float[][]{{0, 0, 0}, {5, 0, 4}, {-38, 0, 8}, {-42, 0, 8}, {-40, 0, 8}, {0, 0, 0}});
        beats(a, "left_leg", false, new float[][]{{0, 0, 0}, {-5, 0, -4}, {24, 0, -8}, {28, 0, -8}, {26, 0, -8}, {0, 0, 0}});
        beats(a, "root", true, new float[][]{{0, 0, 0}, {0, 0.08F, 0.06F}, {0, -0.25F * power, -0.15F}, {0, -0.32F * power, -0.18F}, {0, -0.3F * power, -0.17F}, {0, 0, 0}});
        fpBeats(a, new float[][]{{40, 0, 0}, {75, 0, 0}, {-80, 0, 0}, {-100, 0, 0}, {-96, 0, 0}, {0, 0, 0}},
                new float[][]{{-0.1F, 0.18F, 0.05F}, {-0.15F, 0.36F, 0.14F}, {-0.15F, -0.3F, -0.16F}, {-0.15F, -0.42F, -0.12F}, {-0.15F, -0.4F, -0.12F}, {0, 0, 0}});
        return a;
    }

    // ---- weapon styles ----

    static void swords() {
        slash("sword_1", 0.5F, 1, 1.0F, false, -45);
        slash("sword_2", 0.5F, -1, 1.0F, false, -45);
        spin("sword_3", 0.7F, 1, false, 1);
    }

    static void katana() {
        slash("katana_1", 0.32F, 1, 0.9F, true, -42);
        slash("katana_2", 0.32F, -1, 0.9F, true, -42);
        overhead("katana_3", 0.36F, 0.8F, true);
        thrust("katana_4", 0.5F, -50, 1.2F, true);
        A draw = a("katana_draw", 0.45F).blend(0.03F);
        drawCut(draw, 1.0F);
    }

    /** A sheathed draw: crouch with the hand at the left hip, then cut across in an instant and hold. */
    static void drawCut(A a, float power) {
        a.r("right_arm", 0, -35, -60, 8).r("right_arm", WIND, -40, -78, 10, "out").r("right_arm", HIT, -42, 85, 26, "snap").r("right_arm", FOLLOW, -38, 100, 30, "out_back")
                .r("right_arm", HOLD, -38, 96, 28, "linear").r("right_arm", 1, -30, 15, 8, "in_out");
        a.r("left_arm", 0, -30, 40, -5).r("left_arm", WIND, -32, 48, -5, "out").r("left_arm", HIT, -20, -10, -38, "snap").r("left_arm", 1, -15, 0, -8, "in_out");
        torso(a, new float[][]{{10, -30, 0}, {18 * power, -48, 0}, {10, 45, 0}, {10, 58, 0}, {10, 55, 0}, {0, 0, 0}});
        a.r("right_leg", 0, -18, 0, 5).r("right_leg", WIND, -30 * power, 0, 5, "out").r("right_leg", HIT, -48 * power, 0, 6, "snap").r("right_leg", HOLD, -46 * power, 0, 6).r("right_leg", 1, 0, 0, 0, "in_out");
        a.r("left_leg", 0, 14, 0, -5).r("left_leg", WIND, 24 * power, 0, -5, "out").r("left_leg", HIT, 34 * power, 0, -6, "snap").r("left_leg", HOLD, 32 * power, 0, -6).r("left_leg", 1, 0, 0, 0, "in_out");
        a.p("root", 0, 0, -0.15F, 0).p("root", WIND, 0, -0.24F * power, 0, "out").p("root", HIT, 0, -0.18F, -0.4F * power, "snap").p("root", HOLD, 0, -0.18F, -0.42F * power).p("root", 1, 0, 0, 0, "in_out");
        a.fr(0, 15, 60, 15).fr(WIND, 25, 78, 25, "out").fr(HIT, -20, -80, -40, "snap").fr(FOLLOW, -26, -98, -46, "out_back").fr(HOLD, -25, -95, -45, "linear").fr(1, 0, 0, 0, "in_out");
        a.fp(0, -0.2F, -0.18F, 0).fp(WIND, -0.28F, -0.24F, 0, "out").fp(HIT, 0.45F, 0, -0.15F, "snap").fp(FOLLOW, 0.52F, -0.03F, -0.1F, "out_back").fp(HOLD, 0.5F, -0.02F, -0.1F, "linear").fp(1, 0, 0, 0, "in_out");
    }

    static void greatsword() {
        slash("greatsword_1", 0.75F, 1, 1.4F, true, -40).blend(0.1F);
        slash("greatsword_2", 0.75F, -1, 1.4F, true, -40).blend(0.1F);
        slam("greatsword_3", 0.9F, 1.2F).blend(0.1F);
    }

    static void rapierAndDagger() {
        thrust("rapier_1", 0.25F, -50, 0.7F, false);
        thrust("rapier_2", 0.25F, -64, 0.7F, false);
        thrust("rapier_3", 0.25F, -40, 0.7F, false);
        thrust("rapier_4", 0.42F, -50, 1.5F, false);
        slash("dagger_1", 0.22F, 1, 0.6F, false, -40);
        slash("dagger_2", 0.22F, -1, 0.6F, false, -40);
        thrust("dagger_3", 0.22F, -46, 0.8F, false);
        uppercut("dagger_4", 0.36F, false);
    }

    static void spearAndPolearm() {
        thrust("spear_1", 0.45F, -48, 1.0F, true);
        thrust("spear_2", 0.45F, -62, 1.0F, true);
        slash("spear_3", 0.6F, 1, 1.3F, true, -36);
        slash("polearm_1", 0.6F, 1, 1.5F, true, -34);
        slash("polearm_2", 0.6F, -1, 1.5F, true, -34);
        overhead("polearm_3", 0.72F, 1.1F, true);
    }

    static void heavyAndAxe() {
        slash("heavy_1", 0.7F, 1, 1.3F, true, -40).blend(0.1F);
        overhead("heavy_2", 0.75F, 1.2F, true).blend(0.1F);
        slam("heavy_3", 0.9F, 1.4F).blend(0.1F);
        slash("axe_1", 0.55F, 1, 1.2F, false, -45);
        slash("axe_2", 0.55F, -1, 1.2F, false, -45);
        spin("axe_3", 0.7F, 1, false, 1);
    }

    static void clawsAndDual() {
        cross("claws_1", 1);
        thrust("claws_2", 0.22F, -50, 0.6F, false);
        A left = a("claws_3", 0.22F); // the left claw jabs
        beats(left, "left_arm", false, new float[][]{{-30, -10, -10}, {-28, -30, -14}, {-52, 6, 0}, {-54, 8, 0}, {-52, 7, 0}, {-30, 0, -8}});
        beats(left, "left_arm", true, new float[][]{{0, 0, 1}, {0, 0, 4}, {0, 0, -4}, {0, 0, -5}, {0, 0, -4.5F}, {0, 0, 0}});
        beats(left, "right_arm", false, new float[][]{{-40, 10, 10}, {-45, 20, 20}, {-30, 25, 25}, {-30, 25, 25}, {-30, 25, 24}, {-40, 0, 8}});
        torso(left, new float[][]{{0, -10, 0}, {0, -35, 0}, {10, 18, 0}, {12, 22, 0}, {11, 20, 0}, {0, 0, 0}});
        fpBeats(left, new float[][]{{0, 0, 0}, {0, 10, 10}, {-10, -10, 0}, {-10, -12, 0}, {-10, -11, 0}, {0, 0, 0}},
                new float[][]{{0, 0, 0}, {0.1F, -0.1F, 0.1F}, {0.2F, -0.2F, 0.12F}, {0.2F, -0.2F, 0.12F}, {0.2F, -0.2F, 0.12F}, {0, 0, 0}});
        cross("claws_4", -1);
        uppercut("claws_5", 0.4F, true);
        spin("dual_1", 0.45F, 1, true, 1);
        spin("dual_2", 0.45F, 1, true, -1);
        slash("dual_3", 0.45F, 1, 1.1F, true, -42);
        spin("dual_4", 0.7F, 2, true, 1);
    }

    /** Both arms slash across each other (dir 1) or back out (-1). */
    static void cross(String name, int dir) {
        A a = a(name, 0.22F);
        float d = dir;
        beats(a, "right_arm", false, new float[][]{{-40, d * 30, 15}, {-55, d * 55, 25}, {-42, -d * 50, 5}, {-40, -d * 60, 3}, {-40, -d * 55, 4}, {-40, 0, 8}});
        beats(a, "left_arm", false, new float[][]{{-40, -d * 30, -15}, {-55, -d * 55, -25}, {-42, d * 50, -5}, {-40, d * 60, -3}, {-40, d * 55, -4}, {-40, 0, -8}});
        torso(a, new float[][]{{4, 0, 0}, {-2, 0, 0}, {14, 0, 0}, {16, 0, 0}, {15, 0, 0}, {0, 0, 0}});
        fpBeats(a, new float[][]{{8, -d * 25, -d * 15}, {15, -d * 45, -d * 25}, {-20, d * 50, d * 30}, {-24, d * 60, d * 34}, {-22, d * 56, d * 32}, {0, 0, 0}},
                new float[][]{{d * 0.08F, 0.04F, 0}, {d * 0.16F, 0.08F, 0}, {-d * 0.3F, -0.05F, -0.1F}, {-d * 0.36F, -0.06F, -0.1F}, {-d * 0.34F, -0.06F, -0.1F}, {0, 0, 0}});
    }

    // ---- dash attacks, air strike, dodge rolls ----

    static void moves() {
        A dash = slash("dash_slash", 0.6F, 1, 1.3F, false, -45);
        beats(dash, "right_leg", false, new float[][]{{-20, 0, 3}, {-35, 0, 3}, {-58, 0, 4}, {-62, 0, 4}, {-60, 0, 4}, {0, 0, 0}});
        beats(dash, "left_leg", false, new float[][]{{20, 0, -3}, {30, 0, -3}, {48, 0, -4}, {52, 0, -4}, {50, 0, -4}, {0, 0, 0}});
        beats(dash, "root", true, new float[][]{{0, -0.08F, 0}, {0, -0.12F, -0.1F}, {0, -0.24F, -0.4F}, {0, -0.26F, -0.45F}, {0, -0.25F, -0.43F}, {0, 0, 0}});
        thrust("dash_thrust", 0.6F, -50, 1.9F, false);
        A heavy = slam("dash_heavy", 0.8F, 1.1F);
        beats(heavy, "right_leg", false, new float[][]{{-20, 0, 4}, {-30, 0, 4}, {-58, 0, 8}, {-62, 0, 8}, {-60, 0, 8}, {0, 0, 0}});
        beats(heavy, "left_leg", false, new float[][]{{20, 0, -4}, {25, 0, -4}, {48, 0, -8}, {52, 0, -8}, {50, 0, -8}, {0, 0, 0}});
        A air = a("air_slam", 0.7F);
        air.grip(0, -170, 0, 0).grip(0.5F, -178, 0, 0, "out").grip(0.62F, -35, 0, 0, "snap").grip(0.78F, -18, 0, 0, "out_back").grip(1, -35, 0, 5, "in_out");
        air.r("body", 0, -12, 0, 0).r("body", 0.5F, -18, 0, 0, "out").r("body", 0.62F, 38, 0, 0, "snap").r("body", 1, 0, 0, 0, "in_out");
        air.r("right_leg", 0, -50, 0, 6).r("right_leg", 0.62F, -35, 0, 6, "snap").r("right_leg", 1, 0, 0, 0, "in_out")
                .r("left_leg", 0, -40, 0, -6).r("left_leg", 0.62F, 22, 0, -6, "snap").r("left_leg", 1, 0, 0, 0, "in_out");
        air.r("root", 0, -20, 0, 0).r("root", 0.5F, -25, 0, 0, "out").r("root", 0.62F, 12, 0, 0, "snap").r("root", 1, 0, 0, 0, "in_out");
        air.fr(0, 65, 0, 0).fr(0.5F, 72, 0, 0, "out").fr(0.62F, -92, 0, 0, "snap").fr(1, 0, 0, 0, "in_out");
        air.fp(0, -0.1F, 0.3F, 0.1F).fp(0.5F, -0.12F, 0.36F, 0.12F, "out").fp(0.62F, -0.12F, -0.38F, -0.15F, "snap").fp(1, 0, 0, 0, "in_out");
        roll("roll_forward", 0, -360, 0);
        roll("roll_back", 1, 360, 0);
        roll("roll_left", 2, 0, 360);
        roll("roll_right", 3, 0, -360);
    }

    /** A dodge: a quick dip, the whole body turns once around its middle (a roll, or a cartwheel to the side), then lands. */
    static void roll(String name, int side, float flip, float cartwheel) {
        A a = a(name, 0.55F).blend(0.03F);
        a.r("root", 0, 0, 0, 0).r("root", 0.1F, flip * 0.04F, 0, cartwheel * 0.04F, "out").r("root", 0.78F, flip, 0, cartwheel, "in_out").r("root", 1, flip, 0, cartwheel, "linear");
        a.p("root", 0, 0, 0, 0).p("root", 0.1F, 0, -0.12F, 0, "out").p("root", 0.42F, 0, side >= 2 ? 0.1F : -0.45F, 0, "in_out").p("root", 0.82F, 0, -0.12F, 0, "in_out").p("root", 1, 0, 0, 0, "out");
        if (side >= 2) { // cartwheel: arms and legs spread out like a star
            a.r("right_arm", 0, -10, 0, 20).r("right_arm", 0.25F, 0, 0, 155, "out").r("right_arm", 0.8F, 0, 0, 155).r("right_arm", 1, -20, 0, 10, "in_out");
            a.r("left_arm", 0, -10, 0, -20).r("left_arm", 0.25F, 0, 0, -155, "out").r("left_arm", 0.8F, 0, 0, -155).r("left_arm", 1, -20, 0, -10, "in_out");
            a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.25F, 0, 0, 28, "out").r("right_leg", 0.8F, 0, 0, 28).r("right_leg", 1, 0, 0, 0, "in_out");
            a.r("left_leg", 0, 0, 0, 0).r("left_leg", 0.25F, 0, 0, -28, "out").r("left_leg", 0.8F, 0, 0, -28).r("left_leg", 1, 0, 0, 0, "in_out");
        } else { // tucked into a ball
            a.r("right_arm", 0, -30, 0, 10).r("right_arm", 0.2F, -65, -25, 10, "out").r("right_arm", 0.8F, -65, -25, 10).r("right_arm", 1, -25, 0, 5, "in_out");
            a.r("left_arm", 0, -30, 0, -10).r("left_arm", 0.2F, -65, 25, -10, "out").r("left_arm", 0.8F, -65, 25, -10).r("left_arm", 1, -25, 0, -5, "in_out");
            a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.2F, -85, 0, 5, "out").r("right_leg", 0.8F, -85, 0, 5).r("right_leg", 1, 0, 0, 0, "in_out");
            a.r("left_leg", 0, 0, 0, 0).r("left_leg", 0.2F, -80, 0, -5, "out").r("left_leg", 0.8F, -80, 0, -5).r("left_leg", 1, 0, 0, 0, "in_out");
            a.r("body", 0, 0, 0, 0).r("body", 0.2F, 40, 0, 0, "out").r("body", 0.8F, 40, 0, 0).r("body", 1, 0, 0, 0, "in_out");
            a.r("head", 0, 0, 0, 0).r("head", 0.2F, 25, 0, 0, "out").r("head", 0.8F, 25, 0, 0).r("head", 1, 0, 0, 0, "in_out");
        }
        a.fr(0, 0, 0, 0).fr(0.4F, -30, 0, side == 2 ? 40 : side == 3 ? -40 : 0, "out").fr(1, 0, 0, 0, "in_out");
        a.fp(0, 0, 0, 0).fp(0.4F, 0, -0.55F, 0.1F, "out").fp(1, 0, 0, 0, "in_out");
    }

    // ---- guard and parry ----

    static void defense() {
        a("guard_one", 1.0F).loop().blend(0.07F)
                .r("right_arm", 0, -78, -38, 0).r("right_arm", 0.5F, -80, -36, 2).r("right_arm", 1, -78, -38, 0)
                .r("left_arm", 0, -30, 15, -10).r("left_arm", 1, -30, 15, -10)
                .r("body", 0, 0, -12, 0).r("body", 1, 0, -12, 0)
                .fr(0, 0, 25, 72).fr(1, 0, 25, 72).fp(0, -0.22F, 0.06F, 0).fp(1, -0.22F, 0.06F, 0);
        a("guard_two", 1.0F).loop().blend(0.07F)
                .r("right_arm", 0, -75, -30, 0).r("right_arm", 0.5F, -77, -28, 0).r("right_arm", 1, -75, -30, 0)
                .r("left_arm", 0, -72, 25, 0).r("left_arm", 1, -72, 25, 0)
                .r("body", 0, 0, -8, 0).r("body", 1, 0, -8, 0)
                .fr(0, 0, 20, 78).fr(1, 0, 20, 78).fp(0, -0.25F, 0.08F, 0).fp(1, -0.25F, 0.08F, 0);
        for (String grip : new String[]{"one", "two"}) { // the blow pushes the guard back
            A a = a("guard_hit_" + grip, 0.3F).blend(0.02F)
                    .r("right_arm", 0, -78, -38, 0).r("right_arm", 0.25F, -98, -18, 0, "snap").r("right_arm", 1, -78, -38, 0, "out")
                    .r("body", 0, 0, -12, 0).r("body", 0.25F, -14, -20, 0, "snap").r("body", 1, 0, -12, 0, "out")
                    .r("head", 0, 0, 0, 0).r("head", 0.25F, -8, 0, 0, "snap").r("head", 1, 0, 0, 0, "out")
                    .p("root", 0, 0, 0, 0).p("root", 0.25F, 0, 0, 0.14F, "snap").p("root", 1, 0, 0, 0, "out")
                    .fr(0, 0, 25, 72).fr(0.25F, 22, 35, 58, "snap").fr(1, 0, 25, 72, "out")
                    .fp(0, -0.22F, 0.06F, 0).fp(0.25F, -0.18F, 0.13F, 0.14F, "snap").fp(1, -0.22F, 0.06F, 0, "out");
            if (grip.equals("two")) a.r("left_arm", 0, -72, 25, 0).r("left_arm", 0.25F, -92, 32, 0, "snap").r("left_arm", 1, -72, 25, 0, "out");
        }
        a("parry", 0.4F).blend(0.02F) // knocks the blow aside, out to the right
                .r("right_arm", 0, -78, -38, 0).r("right_arm", 0.3F, -125, 48, 26, "snap").r("right_arm", 0.5F, -118, 44, 24, "out_back").r("right_arm", 1, -40, 10, 8, "in_out")
                .r("left_arm", 0, -30, 15, -10).r("left_arm", 0.3F, -40, -20, -35, "snap").r("left_arm", 1, -15, 0, -8, "in_out")
                .r("body", 0, 0, -12, 0).r("body", 0.3F, -6, 30, 0, "snap").r("body", 1, 0, 0, 0, "in_out")
                .r("right_leg", 0, 0, 0, 0).r("right_leg", 0.3F, 15, 0, 5, "snap").r("right_leg", 1, 0, 0, 0, "in_out")
                .fr(0, 0, 25, 72).fr(0.3F, 25, -45, 15, "snap").fr(0.5F, 22, -40, 18, "out_back").fr(1, 0, 0, 0, "in_out")
                .fp(0, -0.22F, 0.06F, 0).fp(0.3F, 0.32F, 0.12F, 0.05F, "snap").fp(1, 0, 0, 0, "in_out");
    }

    // ---- poses: charging, idle stances per kind of weapon ----

    static void poses() {
        a("charge_one", 0.6F).loop().blend(0.15F)
                .r("right_arm", 0, -150, 45, 30).r("right_arm", 0.5F, -155, 48, 33).r("right_arm", 1, -150, 45, 30)
                .r("left_arm", 0, -45, -20, -25).r("left_arm", 1, -45, -20, -25)
                .r("body", 0, -5, 32, 0).r("body", 0.5F, -6, 34, 0).r("body", 1, -5, 32, 0)
                .r("right_leg", 0, 18, 0, 3).r("right_leg", 1, 18, 0, 3).r("left_leg", 0, -18, 0, -3).r("left_leg", 1, -18, 0, -3)
                .p("root", 0, 0, -0.06F, 0).p("root", 1, 0, -0.06F, 0)
                .fr(0, 45, -15, -25).fr(0.5F, 48, -18, -27).fr(1, 45, -15, -25).fp(0, 0.12F, 0.15F, 0.08F).fp(1, 0.12F, 0.15F, 0.08F);
        a("charge_two", 0.6F).loop().blend(0.15F)
                .grip(0, -165, -12, 0).grip(0.5F, -168, -12, 0).grip(1, -165, -12, 0)
                .r("body", 0, -10, 0, 0).r("body", 0.5F, -12, 0, 0).r("body", 1, -10, 0, 0)
                .r("right_leg", 0, -15, 0, 5).r("right_leg", 1, -15, 0, 5).r("left_leg", 0, 12, 0, -5).r("left_leg", 1, 12, 0, -5)
                .p("root", 0, 0, -0.08F, 0).p("root", 1, 0, -0.08F, 0)
                .fr(0, 55, 0, 0).fr(0.5F, 58, 0, 0).fr(1, 55, 0, 0).fp(0, -0.12F, 0.25F, 0.1F).fp(1, -0.12F, 0.25F, 0.1F);
        // Idle: arms and chest only (you can still walk), with a slow breath. Per kind of weapon and stance:
        // kind, stance, two-handed, right arm, left arm (null = relaxed), body (x, y), first person tilt and roll.
        idle("sword", "balanced", false, new float[]{-28, 8, 6}, null, new float[]{0, 0}, 0, 0);
        idle("sword", "aggressive", false, new float[]{-55, 18, 12}, null, new float[]{10, 18}, -12, 0);
        idle("sword", "defensive", false, new float[]{-72, -36, 0}, null, new float[]{0, -12}, 0, 35);
        idle("katana", "balanced", true, new float[]{-48, -15, 0}, null, new float[]{4, 0}, -10, 0);       // the blade forward at the middle
        idle("katana", "aggressive", true, new float[]{-145, 28, 10}, null, new float[]{0, 22}, 40, -20); // raised by the right shoulder
        idle("katana", "defensive", true, new float[]{-82, -35, 0}, null, new float[]{0, -10}, 0, 45);   // high guard across
        idle("greatsword", "balanced", true, new float[]{-30, -12, 0}, null, new float[]{6, 0}, -15, 0);  // the point low in front
        idle("greatsword", "aggressive", true, new float[]{-150, 12, 0}, null, new float[]{0, 15}, 45, 0); // on the shoulder, ready to fall
        idle("greatsword", "defensive", true, new float[]{-75, -30, 0}, null, new float[]{0, -8}, 0, 45);
        idle("dagger", "balanced", false, new float[]{-35, 15, 10}, new float[]{-30, -10, -10}, new float[]{6, 8}, -8, 0);
        idle("dagger", "aggressive", false, new float[]{-68, 25, 15}, new float[]{-50, -15, -15}, new float[]{14, 15}, -15, 0); // low and quick
        idle("dagger", "defensive", false, new float[]{-80, -40, 0}, new float[]{-70, 20, -5}, new float[]{0, -10}, 0, 35);
        idle("spear", "balanced", true, new float[]{-25, -25, 0}, null, new float[]{0, 18}, -20, 0);     // the point forward, low
        idle("spear", "aggressive", true, new float[]{-40, -20, 0}, null, new float[]{12, 28}, -25, 0);  // leaning into the point
        idle("spear", "defensive", true, new float[]{-62, -35, 0}, null, new float[]{0, 10}, 0, 35);
        idle("heavy", "balanced", true, new float[]{-20, -15, 0}, null, new float[]{4, 0}, -20, 0);      // resting low
        idle("heavy", "aggressive", true, new float[]{-155, 0, 0}, null, new float[]{-5, 0}, 55, 0);    // raised over the head
        idle("heavy", "defensive", true, new float[]{-70, -25, 0}, null, new float[]{0, -8}, 0, 45);
        idle("axe", "balanced", false, new float[]{-35, 12, 8}, null, new float[]{0, 0}, -5, 0);
        idle("axe", "aggressive", false, new float[]{-110, 30, 20}, null, new float[]{8, 20}, 30, -15); // cocked back
        idle("axe", "defensive", false, new float[]{-75, -35, 0}, null, new float[]{0, -12}, 0, 35);
        idle("claws", "balanced", false, new float[]{-40, 10, 8}, new float[]{-40, -10, -8}, new float[]{4, 0}, -5, 0);
        idle("claws", "aggressive", false, new float[]{-75, 15, 10}, new float[]{-75, -15, -10}, new float[]{14, 0}, -15, 0);
        idle("claws", "defensive", false, new float[]{-88, -25, 0}, new float[]{-88, 25, 0}, new float[]{0, 0}, 0, 30);
        idle("dual", "balanced", true, new float[]{-40, -15, 0}, null, new float[]{0, 0}, -10, 0);
        idle("dual", "aggressive", true, new float[]{-60, 20, 10}, null, new float[]{10, 20}, -15, 0);
        idle("dual", "defensive", true, new float[]{-78, -30, 0}, null, new float[]{0, -10}, 0, 40);
        // Plain one- and two-handed poses for weapons of other mods.
        idle("one", "balanced", false, new float[]{-28, 8, 6}, null, new float[]{0, 0}, 0, 0);
        idle("one", "aggressive", false, new float[]{-55, 18, 12}, null, new float[]{10, 18}, -12, 0);
        idle("one", "defensive", false, new float[]{-72, -36, 0}, null, new float[]{0, -12}, 0, 35);
        idle("two", "balanced", true, new float[]{-38, -12, 0}, null, new float[]{0, 0}, 0, 0);
        idle("two", "aggressive", true, new float[]{-62, -6, 0}, null, new float[]{12, 12}, -15, 0);
        idle("two", "defensive", true, new float[]{-76, -30, 0}, null, new float[]{0, -8}, 0, 45);
    }

    static void idle(String kind, String stance, boolean twoHanded, float[] arm, float[] left, float[] body, float fpTilt, float fpRoll) {
        A a = a("idle_" + stance + "_" + kind, 3.0F).loop().blend(0.25F);
        a.arm(twoHanded, 0, arm[0], arm[1], arm[2], null).arm(twoHanded, 0.5F, arm[0] - 3, arm[1], arm[2] + 1, null).arm(twoHanded, 1, arm[0], arm[1], arm[2], null);
        if (left != null) a.r("left_arm", 0, left[0], left[1], left[2]).r("left_arm", 0.5F, left[0] - 3, left[1], left[2]).r("left_arm", 1, left[0], left[1], left[2]);
        if (body[0] != 0 || body[1] != 0) a.r("body", 0, body[0], body[1], 0).r("body", 0.5F, body[0] + 1, body[1], 0).r("body", 1, body[0], body[1], 0);
        if (fpTilt != 0 || fpRoll != 0) {
            a.fr(0, fpTilt, 0, fpRoll).fr(0.5F, fpTilt - 2, 0, fpRoll).fr(1, fpTilt, 0, fpRoll);
            float fx = fpRoll > 0 ? -0.12F : 0, fy = fpTilt > 20 ? 0.15F : 0, fz = fpTilt < 0 ? -0.06F : 0;
            a.fp(0, fx, fy, fz).fp(1, fx, fy, fz);
        }
    }

    // ---- special moves ----

    static void specials() {
        spin("special_spin", 0.8F, 2, false, 1).p("root", 0.45F, 0, 0.25F, 0, "out");
        A slam = a("special_slam", 0.8F); // a leap and a smash
        slam.grip(0, -120, -5, 0).grip(0.4F, -180, -5, 0, "out").grip(0.58F, -40, -5, 0, "snap").grip(0.72F, -12, -5, 0, "out_back").grip(1, -35, 0, 5, "in_out");
        slam.r("body", 0, -5, 0, 0).r("body", 0.4F, -24, 0, 0, "out").r("body", 0.58F, 42, 0, 0, "snap").r("body", 1, 0, 0, 0, "in_out");
        slam.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.4F, -55, 0, 5, "out").r("right_leg", 0.58F, -38, 0, 8, "snap").r("right_leg", 1, 0, 0, 0, "in_out");
        slam.r("left_leg", 0, 0, 0, 0).r("left_leg", 0.4F, -45, 0, -5, "out").r("left_leg", 0.58F, 26, 0, -8, "snap").r("left_leg", 1, 0, 0, 0, "in_out");
        slam.p("root", 0, 0, 0, 0).p("root", 0.4F, 0, 0.65F, -0.2F, "out").p("root", 0.58F, 0, -0.3F, -0.35F, "snap").p("root", 0.8F, 0, -0.28F, -0.35F).p("root", 1, 0, 0, 0, "in_out");
        slam.fr(0, 40, 0, 0).fr(0.4F, 78, 0, 0, "out").fr(0.58F, -98, 0, 0, "snap").fr(1, 0, 0, 0, "in_out");
        slam.fp(0, -0.1F, 0.2F, 0).fp(0.4F, -0.15F, 0.4F, 0.15F, "out").fp(0.58F, -0.15F, -0.42F, -0.15F, "snap").fp(1, 0, 0, 0, "in_out");
        thrust("special_thrust", 0.7F, -50, 2.3F, false).p("root", HIT, 0, -0.25F, -0.65F, "snap");
        A wide = slash("special_slash", 0.75F, 1, 1.8F, false, -42);
        wide.r("root", 0, 0, 0, 0).r("root", WIND, 0, 35, 0, "out").r("root", FOLLOW, 0, -200, 0, "snap").r("root", 1, 0, -360, 0, "in_out"); // ends a full turn round
        A draw = a("special_draw", 0.7F).blend(0.03F);
        drawCut(draw, 1.4F);
    }
}
