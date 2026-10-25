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
 * Angles in degrees on the vanilla player model:
 * - arms: x -90 = pointing forward, -170 = straight up; right arm y + swings it out to the right, - across
 *   the body (left arm: y + across the body, - out); z + lifts the right arm out sideways (left arm: z -).
 * - body: y + turns the chest to the right, x + bends forward. legs: x - steps forward.
 * - root (the whole body, around its middle): x - flips forward, y + turns left, z + rolls to the left;
 *   position in blocks (y up, z - forward).
 * - first person (the held item): x + tips it back towards you, - forward and down; y + swings it left;
 *   z + rolls it to the left; position in blocks (x right, y up, z - away from you).
 * Keyframe times go from 0 to 1 (the strike's own duration stretches them).
 */
public class GenerateAnimations {
    static final File DIR = new File("combat/src/main/resources/assets/metallurgia_combat/combat_animations");

    /** An animation being built. */
    static final class A {
        final String name;
        final float length;
        boolean loop;
        float blend = 0.06F;
        final Map<String, List<float[]>> rot = new LinkedHashMap<>(), pos = new LinkedHashMap<>();
        final List<float[]> fpRot = new ArrayList<>(), fpPos = new ArrayList<>();

        A(String name, float length) {
            this.name = name;
            this.length = length;
        }

        /** Adds a keyframe (replacing one at the same time), keeping them in time order. */
        static void put(List<float[]> keys, float t, float x, float y, float z) {
            keys.removeIf(k -> k[0] == t);
            keys.add(new float[]{t, x, y, z});
            keys.sort((a, b) -> Float.compare(a[0], b[0]));
        }

        A r(String bone, float t, float x, float y, float z) {
            put(rot.computeIfAbsent(bone, k -> new ArrayList<>()), t, x, y, z);
            return this;
        }

        A p(String bone, float t, float x, float y, float z) {
            put(pos.computeIfAbsent(bone, k -> new ArrayList<>()), t, x, y, z);
            return this;
        }

        A fr(float t, float x, float y, float z) {
            put(fpRot, t, x, y, z);
            return this;
        }

        A fp(float t, float x, float y, float z) {
            put(fpPos, t, x, y, z);
            return this;
        }

        /** Right arm, and the left arm holding the same grip (two-handed weapons). */
        A grip(float t, float x, float y, float z) {
            r("right_arm", t, x, y, z);
            return r("left_arm", t, x + 5, y + 28, -z * 0.5F);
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

        static String keys(List<float[]> keys) {
            StringBuilder s = new StringBuilder("[");
            for (int i = 0; i < keys.size(); i++) {
                float[] k = keys.get(i);
                s.append("[").append(num(k[0])).append(", ").append(num(k[1])).append(", ").append(num(k[2])).append(", ").append(num(k[3])).append("]");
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

    // ---- shared strike shapes ----

    /**
     * A horizontal slash. dir 1 = from the right to the left, -1 = backhand (left to right).
     * power scales the turn of the body and the arc; legs step into it.
     */
    static A slash(String name, float length, int dir, float power, boolean twoHanded, float armHeight) {
        A a = a(name, length);
        float d = dir, turn = 35 * power, arc = 70 * power;
        float[][] arm = { // time, x, y (swing), z
                {0.00F, armHeight - 25, d * arc * 0.55F, d > 0 ? 18 : 5},
                {0.25F, armHeight - 40, d * arc, d > 0 ? 28 : 0},
                {0.50F, armHeight, -d * arc * 0.65F, d > 0 ? 5 : 18},
                {0.72F, armHeight + 10, -d * arc, d > 0 ? 0 : 22},
                {1.00F, -30, -d * arc * 0.3F, 6}};
        for (float[] k : arm) {
            if (twoHanded) a.grip(k[0], k[1], k[2], k[3]);
            else a.r("right_arm", k[0], k[1], k[2], k[3]);
        }
        if (!twoHanded) a.r("left_arm", 0, -20, 0, -12).r("left_arm", 0.5F, -35, 15, -20).r("left_arm", 1, -15, 0, -8);
        a.r("body", 0, 0, d * turn * 0.5F, 0).r("body", 0.25F, 2, d * turn, 0).r("body", 0.5F, 8, -d * turn * 0.8F, 0)
                .r("body", 0.72F, 8, -d * turn * 1.1F, 0).r("body", 1, 0, -d * turn * 0.3F, 0);
        a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.4F, -18 * power, 0, 3).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, 0, 0, 0).r("left_leg", 0.4F, 14 * power, 0, -3).r("left_leg", 1, 0, 0, 0);
        a.p("root", 0, 0, 0, 0).p("root", 0.5F, 0, -0.06F * power, -0.12F * power).p("root", 1, 0, 0, 0);
        a.fr(0, 15, -d * 25, -d * 35).fr(0.25F, 25, -d * 35, -d * 50).fr(0.5F, -20, d * 45, d * 45).fr(0.72F, -25, d * 65, d * 50).fr(1, 0, 0, 0);
        a.fp(0, d * 0.12F, 0.15F, 0).fp(0.25F, d * 0.15F, 0.25F, 0.05F).fp(0.5F, -d * 0.3F, -0.08F, -0.12F).fp(0.72F, -d * 0.42F, -0.14F, -0.1F).fp(1, 0, 0, 0);
        return a;
    }

    /** A chop from above. */
    static A overhead(String name, float length, float power, boolean twoHanded) {
        A a = a(name, length);
        float[][] arm = {{0, -120, 0, 8}, {0.3F, -175, -5, 5}, {0.55F, -50, -5, 0}, {0.75F, -30, -5, 0}, {1, -40, 0, 5}};
        for (float[] k : arm) {
            if (twoHanded) a.grip(k[0], k[1], k[2], k[3]);
            else a.r("right_arm", k[0], k[1], k[2], k[3]);
        }
        if (!twoHanded) a.r("left_arm", 0, -20, 0, -15).r("left_arm", 0.55F, -10, 0, -25).r("left_arm", 1, -15, 0, -8);
        a.r("body", 0, -5, 10, 0).r("body", 0.3F, -12, 15, 0).r("body", 0.55F, 25 * power, -5, 0).r("body", 0.75F, 28 * power, -5, 0).r("body", 1, 0, 0, 0);
        a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.55F, -28 * power, 0, 0).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, 0, 0, 0).r("left_leg", 0.55F, 18 * power, 0, 0).r("left_leg", 1, 0, 0, 0);
        a.p("root", 0, 0, 0, 0).p("root", 0.55F, 0, -0.14F * power, -0.15F * power).p("root", 1, 0, 0, 0);
        a.fr(0, 30, 0, 0).fr(0.3F, 60, 5, -5).fr(0.55F, -80, 0, 0).fr(0.75F, -90, 0, 0).fr(1, 0, 0, 0);
        a.fp(0, 0, 0.12F, 0).fp(0.3F, twoHanded ? -0.12F : 0, 0.25F, 0.1F).fp(0.55F, twoHanded ? -0.15F : -0.05F, -0.25F, -0.15F).fp(0.75F, -0.05F, -0.32F, -0.12F).fp(1, 0, 0, 0);
        return a;
    }

    /** A thrust straight ahead. height: arm angle (-90 level, -100 high, -75 low). */
    static A thrust(String name, float length, float height, float lunge, boolean twoHanded) {
        A a = a(name, length);
        float[][] arm = {{0, height + 20, 25, 12}, {0.3F, height + 28, 30, 15}, {0.5F, height, -5, 0}, {0.7F, height, -8, 0}, {1, -30, 5, 5}};
        for (float[] k : arm) {
            if (twoHanded) a.grip(k[0], k[1], k[2], k[3]);
            else a.r("right_arm", k[0], k[1], k[2], k[3]);
        }
        a.p("right_arm", 0, 0, 0, 2).p("right_arm", 0.3F, 0, 0, 3).p("right_arm", 0.5F, 0, 0, -4).p("right_arm", 0.7F, 0, 0, -4).p("right_arm", 1, 0, 0, 0);
        if (twoHanded) a.p("left_arm", 0, 0, 0, 2).p("left_arm", 0.5F, 0, 0, -3).p("left_arm", 1, 0, 0, 0);
        else a.r("left_arm", 0, -25, -10, -20).r("left_arm", 0.5F, -15, -20, -35).r("left_arm", 1, -15, 0, -8);
        a.r("body", 0, 0, 30, 0).r("body", 0.3F, 0, 38, 0).r("body", 0.5F, 12 * lunge, -12, 0).r("body", 0.7F, 12 * lunge, -15, 0).r("body", 1, 0, 0, 0);
        a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.5F, -35 * lunge, 0, 0).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, 0, 0, 0).r("left_leg", 0.5F, 25 * lunge, 0, 0).r("left_leg", 1, 0, 0, 0);
        a.p("root", 0, 0, 0, 0).p("root", 0.5F, 0, -0.1F * lunge, -0.25F * lunge).p("root", 1, 0, 0, 0);
        a.fr(0, -60, 0, -10).fr(0.3F, -65, -5, -15).fr(0.5F, -80, 0, 0).fr(0.7F, -82, 0, 0).fr(1, 0, 0, 0);
        a.fp(0, 0.05F, 0, 0.12F).fp(0.3F, 0.08F, 0, 0.18F).fp(0.5F, twoHanded ? -0.12F : -0.05F, 0.02F, -0.45F).fp(0.7F, -0.05F, 0.02F, -0.45F).fp(1, 0, 0, 0);
        return a;
    }

    /** A rising cut. */
    static A uppercut(String name, float length, boolean twoHanded) {
        A a = a(name, length);
        float[][] arm = {{0, -20, -15, 10}, {0.3F, -10, -20, 10}, {0.55F, -150, 10, 0}, {0.75F, -170, 15, 0}, {1, -45, 0, 5}};
        for (float[] k : arm) {
            if (twoHanded) a.grip(k[0], k[1], k[2], k[3]);
            else a.r("right_arm", k[0], k[1], k[2], k[3]);
        }
        a.r("body", 0, 15, 10, 0).r("body", 0.3F, 20, 15, 0).r("body", 0.55F, -12, -10, 0).r("body", 1, 0, 0, 0);
        a.p("root", 0, 0, -0.1F, 0).p("root", 0.3F, 0, -0.15F, 0).p("root", 0.55F, 0, 0.08F, -0.1F).p("root", 1, 0, 0, 0);
        a.fr(0, -60, 10, 0).fr(0.3F, -70, 10, 0).fr(0.55F, 40, -5, 0).fr(0.75F, 55, -5, 0).fr(1, 0, 0, 0);
        a.fp(0, 0, -0.25F, 0).fp(0.3F, 0.05F, -0.3F, 0).fp(0.55F, 0, 0.22F, -0.1F).fp(0.75F, 0, 0.3F, -0.05F).fp(1, 0, 0, 0);
        return a;
    }

    /** A spin of the whole body with the weapon held out (turns: how many). */
    static A spin(String name, float length, float turns, boolean twoHanded, int direction) {
        A a = a(name, length);
        float end = -360 * turns * direction;
        a.r("root", 0, 0, 0, 0).r("root", 0.12F, 0, 25 * direction, 0).r("root", 0.8F, 0, end, 0).r("root", 1, 0, end, 0);
        if (twoHanded) {
            a.grip(0, -90, 20, 10).grip(0.4F, -88, -10, 40).grip(1, -60, 0, 10);
        } else {
            a.r("right_arm", 0, -90, 30, 30).r("right_arm", 0.4F, -90, 0, 85).r("right_arm", 0.8F, -90, 0, 85).r("right_arm", 1, -50, 0, 10);
            a.r("left_arm", 0, -20, 0, -25).r("left_arm", 0.4F, -30, 0, -60).r("left_arm", 1, -15, 0, -8);
        }
        a.r("body", 0, 5, 20 * direction, 0).r("body", 0.4F, 10, 0, 0).r("body", 1, 0, 0, 0);
        a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.4F, -15, 0, 8).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, 0, 0, 0).r("left_leg", 0.4F, 10, 0, -8).r("left_leg", 1, 0, 0, 0);
        a.p("root", 0, 0, 0, 0).p("root", 0.45F, 0, -0.08F, 0).p("root", 1, 0, 0, 0);
        a.fr(0, 10, -60 * direction, -30 * direction).fr(0.5F, -20, 70 * direction, 50 * direction).fr(0.8F, -10, 110 * direction, 40 * direction).fr(1, 0, 0, 0);
        a.fp(0, 0.2F * direction, 0.05F, 0).fp(0.5F, -0.4F * direction, -0.1F, -0.12F).fp(0.8F, -0.55F * direction, -0.1F, 0).fp(1, 0, 0, 0);
        return a;
    }

    /** Both hands raise the weapon and smash it into the ground (crouching into it). */
    static A slam(String name, float length, float power) {
        A a = a(name, length);
        a.grip(0, -150, -5, 0).grip(0.35F, -178, -5, 0).grip(0.55F, -40, -5, 0).grip(0.75F, -25, -5, 0).grip(1, -45, 0, 5);
        a.r("body", 0, -8, 0, 0).r("body", 0.35F, -18, 0, 0).r("body", 0.55F, 35 * power, 0, 0).r("body", 0.75F, 38 * power, 0, 0).r("body", 1, 0, 0, 0);
        a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.55F, -35, 0, 6).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, 0, 0, 0).r("left_leg", 0.55F, 22, 0, -6).r("left_leg", 1, 0, 0, 0);
        a.p("root", 0, 0, 0, 0).p("root", 0.35F, 0, 0.05F, 0.05F).p("root", 0.55F, 0, -0.25F * power, -0.15F).p("root", 0.75F, 0, -0.25F * power, -0.15F).p("root", 1, 0, 0, 0);
        a.fr(0, 45, 0, 0).fr(0.35F, 70, 0, 0).fr(0.55F, -85, 0, 0).fr(0.75F, -95, 0, 0).fr(1, 0, 0, 0);
        a.fp(0, -0.12F, 0.2F, 0.05F).fp(0.35F, -0.15F, 0.32F, 0.12F).fp(0.55F, -0.15F, -0.32F, -0.15F).fp(0.75F, -0.15F, -0.38F, -0.12F).fp(1, 0, 0, 0);
        return a;
    }

    // ---- weapon styles ----

    static void swords() {
        slash("sword_1", 0.45F, 1, 1.0F, false, -45);
        slash("sword_2", 0.45F, -1, 1.0F, false, -45);
        spin("sword_3", 0.7F, 1, false, 1);
    }

    static void katana() {
        slash("katana_1", 0.3F, 1, 0.9F, true, -42);
        slash("katana_2", 0.3F, -1, 0.9F, true, -42);
        overhead("katana_3", 0.35F, 0.8F, true);
        thrust("katana_4", 0.5F, -55, 1.2F, true);
        // The quick draw: crouched, the hand at the sheath on the left hip, then one flash of a cut.
        a("katana_draw", 0.4F)
                .r("right_arm", 0, -40, -70, 10).r("right_arm", 0.3F, -45, -75, 10).r("right_arm", 0.42F, -45, 80, 25).r("right_arm", 0.6F, -40, 95, 30).r("right_arm", 1, -45, 20, 8)
                .r("left_arm", 0, -30, 40, -5).r("left_arm", 0.3F, -30, 45, -5).r("left_arm", 0.42F, -20, -10, -35).r("left_arm", 1, -15, 0, -8)
                .r("body", 0, 10, -40, 0).r("body", 0.3F, 15, -45, 0).r("body", 0.42F, 10, 45, 0).r("body", 0.6F, 10, 55, 0).r("body", 1, 0, 0, 0)
                .r("right_leg", 0, -20, 0, 5).r("right_leg", 0.42F, -45, 0, 5).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, 15, 0, -5).r("left_leg", 0.42F, 30, 0, -5).r("left_leg", 1, 0, 0, 0)
                .p("root", 0, 0, -0.18F, 0).p("root", 0.3F, 0, -0.2F, 0).p("root", 0.42F, 0, -0.15F, -0.35F).p("root", 1, 0, 0, 0)
                .fr(0, 20, 70, 20).fr(0.3F, 25, 75, 25).fr(0.42F, -20, -80, -40).fr(0.6F, -25, -95, -45).fr(1, 0, 0, 0)
                .fp(0, -0.25F, -0.2F, 0).fp(0.3F, -0.28F, -0.22F, 0).fp(0.42F, 0.45F, 0, -0.15F).fp(0.6F, 0.5F, -0.02F, -0.1F).fp(1, 0, 0, 0).blend(0.03F);
    }

    static void greatsword() {
        slash("greatsword_1", 0.7F, 1, 1.4F, true, -40).blend(0.1F);
        slash("greatsword_2", 0.7F, -1, 1.4F, true, -40).blend(0.1F);
        slam("greatsword_3", 0.9F, 1.2F).blend(0.1F);
    }

    static void rapierAndDagger() {
        thrust("rapier_1", 0.25F, -55, 0.7F, false);
        thrust("rapier_2", 0.25F, -68, 0.7F, false);
        thrust("rapier_3", 0.25F, -42, 0.7F, false);
        thrust("rapier_4", 0.4F, -55, 1.4F, false);
        slash("dagger_1", 0.2F, 1, 0.6F, false, -40);
        slash("dagger_2", 0.2F, -1, 0.6F, false, -40);
        thrust("dagger_3", 0.2F, -48, 0.8F, false);
        uppercut("dagger_4", 0.35F, false);
    }

    static void spearAndPolearm() {
        thrust("spear_1", 0.45F, -52, 1.0F, true);
        thrust("spear_2", 0.45F, -65, 1.0F, true);
        slash("spear_3", 0.6F, 1, 1.3F, true, -38);
        slash("polearm_1", 0.55F, 1, 1.5F, true, -35);
        slash("polearm_2", 0.55F, -1, 1.5F, true, -35);
        overhead("polearm_3", 0.7F, 1.1F, true);
    }

    static void heavyAndAxe() {
        slash("heavy_1", 0.65F, 1, 1.3F, true, -40).blend(0.1F);
        overhead("heavy_2", 0.7F, 1.2F, true).blend(0.1F);
        slam("heavy_3", 0.9F, 1.4F).blend(0.1F);
        slash("axe_1", 0.55F, 1, 1.2F, false, -45);
        slash("axe_2", 0.55F, -1, 1.2F, false, -45);
        spin("axe_3", 0.7F, 1, false, 1);
    }

    static void clawsAndDual() {
        // Both claws cross in front.
        a("claws_1", 0.2F)
                .r("right_arm", 0, -100, 50, 20).r("right_arm", 0.5F, -90, -50, 5).r("right_arm", 1, -50, 0, 8)
                .r("left_arm", 0, -100, -50, -20).r("left_arm", 0.5F, -90, 50, -5).r("left_arm", 1, -50, 0, -8)
                .r("body", 0, 5, 0, 0).r("body", 0.5F, 12, 0, 0).r("body", 1, 0, 0, 0)
                .fr(0, 10, -40, -20).fr(0.5F, -20, 50, 30).fr(1, 0, 0, 0).fp(0, 0.15F, 0.05F, 0).fp(0.5F, -0.3F, -0.05F, -0.1F).fp(1, 0, 0, 0);
        thrust("claws_2", 0.2F, -55, 0.6F, false);
        a("claws_3", 0.2F) // the left claw jabs
                .r("left_arm", 0, -75, -25, -12).r("left_arm", 0.5F, -90, 5, 0).r("left_arm", 1, -45, 0, -8)
                .p("left_arm", 0, 0, 0, 2).p("left_arm", 0.5F, 0, 0, -4).p("left_arm", 1, 0, 0, 0)
                .r("right_arm", 0, -45, 10, 10).r("right_arm", 0.5F, -30, 20, 20).r("right_arm", 1, -45, 0, 8)
                .r("body", 0, 0, -30, 0).r("body", 0.5F, 10, 15, 0).r("body", 1, 0, 0, 0)
                .fp(0, 0.1F, -0.1F, 0.1F).fp(0.5F, 0.2F, -0.2F, 0.1F).fp(1, 0, 0, 0);
        a("claws_4", 0.2F) // cross back outwards
                .r("right_arm", 0, -90, -50, 5).r("right_arm", 0.5F, -100, 55, 25).r("right_arm", 1, -50, 0, 8)
                .r("left_arm", 0, -90, 50, -5).r("left_arm", 0.5F, -100, -55, -25).r("left_arm", 1, -50, 0, -8)
                .r("body", 0, 10, 0, 0).r("body", 0.5F, 5, 0, 0).r("body", 1, 0, 0, 0)
                .fr(0, -20, 40, 30).fr(0.5F, 10, -50, -30).fr(1, 0, 0, 0).fp(0, -0.25F, 0, -0.1F).fp(0.5F, 0.25F, 0.05F, 0).fp(1, 0, 0, 0);
        uppercut("claws_5", 0.4F, true);
        spin("dual_1", 0.45F, 1, true, 1);
        spin("dual_2", 0.45F, 1, true, -1);
        slash("dual_3", 0.45F, 1, 1.1F, true, -42);
        spin("dual_4", 0.7F, 2, true, 1);
    }

    // ---- dash attacks, air strike, dodge rolls ----

    static void moves() {
        slash("dash_slash", 0.6F, 1, 1.3F, false, -45)
                .r("body", 0.5F, 25, -40, 0).r("right_leg", 0.5F, -55, 0, 3).r("left_leg", 0.5F, 45, 0, -3)
                .p("root", 0.5F, 0, -0.2F, -0.35F);
        thrust("dash_thrust", 0.6F, -55, 1.8F, false);
        slam("dash_heavy", 0.8F, 1.1F).r("right_leg", 0.55F, -55, 0, 6).r("left_leg", 0.55F, 45, 0, -6);
        a("air_slam", 0.7F)
                .grip(0, -170, 0, 0).grip(0.45F, -175, 0, 0).grip(0.65F, -40, 0, 0).grip(1, -45, 0, 5)
                .r("body", 0, -10, 0, 0).r("body", 0.65F, 35, 0, 0).r("body", 1, 0, 0, 0)
                .r("right_leg", 0, -45, 0, 5).r("right_leg", 0.65F, -30, 0, 5).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, -35, 0, -5).r("left_leg", 0.65F, 20, 0, -5).r("left_leg", 1, 0, 0, 0)
                .r("root", 0, -15, 0, 0).r("root", 0.65F, 10, 0, 0).r("root", 1, 0, 0, 0)
                .fr(0, 65, 0, 0).fr(0.45F, 70, 0, 0).fr(0.65F, -90, 0, 0).fr(1, 0, 0, 0)
                .fp(0, -0.1F, 0.3F, 0.1F).fp(0.45F, -0.1F, 0.35F, 0.12F).fp(0.65F, -0.12F, -0.35F, -0.15F).fp(1, 0, 0, 0);
        // Rolls: tucked, the whole body turns once around its middle, dipping low.
        roll("roll_forward", 0, -360, 0);
        roll("roll_back", 0, 360, 0);
        roll("roll_left", 2, 0, 360);
        roll("roll_right", 3, 0, -360);
    }

    static void roll(String name, int side, float flip, float cartwheel) {
        A a = a(name, 0.55F).blend(0.04F);
        a.r("root", 0, 0, 0, 0).r("root", 0.08F, flip * 0.05F, 0, cartwheel * 0.05F).r("root", 0.8F, flip, 0, cartwheel).r("root", 1, flip, 0, cartwheel);
        a.p("root", 0, 0, 0, 0).p("root", 0.4F, 0, -0.5F, 0).p("root", 0.85F, 0, -0.05F, 0).p("root", 1, 0, 0, 0);
        if (side >= 2) { // cartwheel: arms and legs spread out
            float s = side == 2 ? 1 : -1;
            a.r("right_arm", 0, -10, 0, 20).r("right_arm", 0.3F, 0, 0, 150).r("right_arm", 0.8F, 0, 0, 150).r("right_arm", 1, -20, 0, 10);
            a.r("left_arm", 0, -10, 0, -20).r("left_arm", 0.3F, 0, 0, -150).r("left_arm", 0.8F, 0, 0, -150).r("left_arm", 1, -20, 0, -10);
            a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.3F, 0, 0, 25 * s).r("right_leg", 0.8F, 0, 0, 25).r("right_leg", 1, 0, 0, 0);
            a.r("left_leg", 0, 0, 0, 0).r("left_leg", 0.3F, 0, 0, -25).r("left_leg", 0.8F, 0, 0, -25).r("left_leg", 1, 0, 0, 0);
        } else { // tucked roll
            a.r("right_arm", 0, -30, 0, 10).r("right_arm", 0.25F, -60, -20, 10).r("right_arm", 0.8F, -60, -20, 10).r("right_arm", 1, -25, 0, 5);
            a.r("left_arm", 0, -30, 0, -10).r("left_arm", 0.25F, -60, 20, -10).r("left_arm", 0.8F, -60, 20, -10).r("left_arm", 1, -25, 0, -5);
            a.r("right_leg", 0, 0, 0, 0).r("right_leg", 0.25F, -80, 0, 5).r("right_leg", 0.8F, -80, 0, 5).r("right_leg", 1, 0, 0, 0);
            a.r("left_leg", 0, 0, 0, 0).r("left_leg", 0.25F, -75, 0, -5).r("left_leg", 0.8F, -75, 0, -5).r("left_leg", 1, 0, 0, 0);
            a.r("body", 0, 0, 0, 0).r("body", 0.25F, 35, 0, 0).r("body", 0.8F, 35, 0, 0).r("body", 1, 0, 0, 0);
        }
        a.fr(0, 0, 0, 0).fr(0.4F, -30, 0, side == 2 ? 40 : side == 3 ? -40 : 0).fr(1, 0, 0, 0);
        a.fp(0, 0, 0, 0).fp(0.4F, 0, -0.55F, 0.1F).fp(1, 0, 0, 0);
    }

    // ---- guard and parry ----

    static void defense() {
        a("guard_one", 1.0F).loop().blend(0.08F)
                .r("right_arm", 0, -78, -38, 0).r("right_arm", 0.5F, -80, -36, 2).r("right_arm", 1, -78, -38, 0)
                .r("left_arm", 0, -30, 15, -10).r("left_arm", 1, -30, 15, -10)
                .r("body", 0, 0, -12, 0).r("body", 1, 0, -12, 0)
                .fr(0, 0, 25, 72).fr(1, 0, 25, 72).fp(0, -0.22F, 0.06F, 0).fp(1, -0.22F, 0.06F, 0);
        a("guard_two", 1.0F).loop().blend(0.08F)
                .r("right_arm", 0, -75, -30, 0).r("right_arm", 0.5F, -77, -28, 0).r("right_arm", 1, -75, -30, 0)
                .r("left_arm", 0, -72, 25, 0).r("left_arm", 1, -72, 25, 0)
                .r("body", 0, 0, -8, 0).r("body", 1, 0, -8, 0)
                .fr(0, 0, 20, 78).fr(1, 0, 20, 78).fp(0, -0.25F, 0.08F, 0).fp(1, -0.25F, 0.08F, 0);
        for (String grip : new String[]{"one", "two"}) {
            A a = a("guard_hit_" + grip, 0.3F).blend(0.03F)
                    .r("right_arm", 0, -78, -38, 0).r("right_arm", 0.3F, -95, -20, 0).r("right_arm", 1, -78, -38, 0)
                    .r("body", 0, 0, -12, 0).r("body", 0.3F, -12, -18, 0).r("body", 1, 0, -12, 0)
                    .p("root", 0, 0, 0, 0).p("root", 0.3F, 0, 0, 0.12F).p("root", 1, 0, 0, 0)
                    .fr(0, 0, 25, 72).fr(0.3F, 20, 35, 60).fr(1, 0, 25, 72).fp(0, -0.22F, 0.06F, 0).fp(0.3F, -0.18F, 0.12F, 0.12F).fp(1, -0.22F, 0.06F, 0);
            if (grip.equals("two")) a.r("left_arm", 0, -72, 25, 0).r("left_arm", 0.3F, -90, 30, 0).r("left_arm", 1, -72, 25, 0);
        }
        a("parry", 0.4F).blend(0.03F)
                .r("right_arm", 0, -78, -38, 0).r("right_arm", 0.35F, -125, 45, 25).r("right_arm", 1, -60, 10, 8)
                .r("left_arm", 0, -30, 15, -10).r("left_arm", 0.35F, -40, -20, -35).r("left_arm", 1, -20, 0, -8)
                .r("body", 0, 0, -12, 0).r("body", 0.35F, -5, 28, 0).r("body", 1, 0, 0, 0)
                .r("right_leg", 0, 0, 0, 0).r("right_leg", 0.35F, 15, 0, 5).r("right_leg", 1, 0, 0, 0)
                .fr(0, 0, 25, 72).fr(0.35F, 25, -45, 15).fr(1, 0, 0, 0).fp(0, -0.22F, 0.06F, 0).fp(0.35F, 0.32F, 0.12F, 0.05F).fp(1, 0, 0, 0);
    }

    // ---- poses: charging, idle stances ----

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
        // Idle stances: arms and chest only, so you can still walk. A slow breath in the loop.
        idle("idle_balanced_one", new float[]{-28, 8, 6}, null, new float[]{0, 0, 0}, new float[]{0, 0, 0}, new float[]{0, 0, 0});
        idle("idle_balanced_two", new float[]{-38, -12, 0}, new float[]{-36, 22, 0}, new float[]{0, 0, 0}, new float[]{0, 0, 0}, new float[]{0, 0, 0});
        idle("idle_aggressive_one", new float[]{-58, 18, 12}, null, new float[]{10, 18, 0}, new float[]{-12, -5, -0.06F}, new float[]{0, 0, 0});
        idle("idle_aggressive_two", new float[]{-62, -6, 0}, new float[]{-60, 24, 0}, new float[]{12, 12, 0}, new float[]{-15, 0, -0.08F}, new float[]{0, 0, 0});
        idle("idle_defensive_one", new float[]{-72, -36, 0}, null, new float[]{0, -12, 0}, new float[]{0, 0, 0}, new float[]{0, 22, 35});
        idle("idle_defensive_two", new float[]{-76, -30, 0}, new float[]{-74, 22, 0}, new float[]{0, -8, 0}, new float[]{0, 0, 0}, new float[]{0, 20, 45});
    }

    /** arm: right arm; left: left arm (null = relaxed); body; fp: first person x tilt, y shift, z push; fpRoll: first person extra rotation. */
    static void idle(String name, float[] arm, float[] left, float[] body, float[] fp, float[] fpRoll) {
        A a = a(name, 3.0F).loop().blend(0.25F);
        a.r("right_arm", 0, arm[0], arm[1], arm[2]).r("right_arm", 0.5F, arm[0] - 3, arm[1], arm[2] + 1).r("right_arm", 1, arm[0], arm[1], arm[2]);
        if (left != null) a.r("left_arm", 0, left[0], left[1], left[2]).r("left_arm", 0.5F, left[0] - 3, left[1], left[2]).r("left_arm", 1, left[0], left[1], left[2]);
        if (body[0] != 0 || body[1] != 0) a.r("body", 0, body[0], body[1], 0).r("body", 1, body[0], body[1], 0);
        if (fp[0] != 0 || fp[2] != 0 || fpRoll[1] != 0 || fpRoll[2] != 0) {
            a.fr(0, fp[0], fpRoll[1], fpRoll[2]).fr(0.5F, fp[0] - 2, fpRoll[1], fpRoll[2]).fr(1, fp[0], fpRoll[1], fpRoll[2]);
            a.fp(0, fpRoll[2] != 0 ? -0.12F : 0, fp[1] / 100, fp[2]).fp(1, fpRoll[2] != 0 ? -0.12F : 0, fp[1] / 100, fp[2]);
        }
    }

    // ---- special moves ----

    static void specials() {
        spin("special_spin", 0.8F, 2, false, 1).p("root", 0.45F, 0, 0.25F, 0);
        a("special_slam", 0.8F) // a leap and a smash
                .grip(0, -120, -5, 0).grip(0.35F, -178, -5, 0).grip(0.6F, -35, -5, 0).grip(0.8F, -25, -5, 0).grip(1, -45, 0, 5)
                .r("body", 0, -5, 0, 0).r("body", 0.35F, -20, 0, 0).r("body", 0.6F, 40, 0, 0).r("body", 1, 0, 0, 0)
                .r("right_leg", 0, 0, 0, 0).r("right_leg", 0.35F, -50, 0, 5).r("right_leg", 0.6F, -35, 0, 6).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, 0, 0, 0).r("left_leg", 0.35F, -40, 0, -5).r("left_leg", 0.6F, 25, 0, -6).r("left_leg", 1, 0, 0, 0)
                .p("root", 0, 0, 0, 0).p("root", 0.35F, 0, 0.6F, -0.2F).p("root", 0.6F, 0, -0.28F, -0.3F).p("root", 0.8F, 0, -0.25F, -0.3F).p("root", 1, 0, 0, 0)
                .fr(0, 40, 0, 0).fr(0.35F, 75, 0, 0).fr(0.6F, -95, 0, 0).fr(1, 0, 0, 0)
                .fp(0, -0.1F, 0.2F, 0).fp(0.35F, -0.15F, 0.38F, 0.15F).fp(0.6F, -0.15F, -0.4F, -0.15F).fp(1, 0, 0, 0);
        thrust("special_thrust", 0.7F, -55, 2.2F, false).p("root", 0.5F, 0, -0.25F, -0.6F);
        A wide = slash("special_slash", 0.75F, 1, 1.8F, false, -42);
        wide.r("root", 0, 0, 0, 0).r("root", 0.2F, 0, 30, 0).r("root", 0.75F, 0, -120, 0).r("root", 1, 0, 0, 0);
        A draw = a("special_draw", 0.7F) // a stronger quick draw: deep crouch, one flash, held still at the end
                .r("right_arm", 0, -40, -70, 10).r("right_arm", 0.45F, -45, -80, 10).r("right_arm", 0.55F, -45, 85, 25).r("right_arm", 0.85F, -40, 95, 30).r("right_arm", 1, -45, 20, 8)
                .r("left_arm", 0, -30, 40, -5).r("left_arm", 0.45F, -30, 45, -5).r("left_arm", 0.55F, -20, -10, -40).r("left_arm", 1, -15, 0, -8)
                .r("body", 0, 15, -45, 0).r("body", 0.45F, 20, -50, 0).r("body", 0.55F, 10, 50, 0).r("body", 0.85F, 10, 55, 0).r("body", 1, 0, 0, 0)
                .r("right_leg", 0, -30, 0, 5).r("right_leg", 0.55F, -55, 0, 5).r("right_leg", 1, 0, 0, 0)
                .r("left_leg", 0, 25, 0, -5).r("left_leg", 0.55F, 40, 0, -5).r("left_leg", 1, 0, 0, 0)
                .p("root", 0, 0, -0.28F, 0).p("root", 0.45F, 0, -0.3F, 0).p("root", 0.55F, 0, -0.2F, -0.5F).p("root", 0.85F, 0, -0.2F, -0.5F).p("root", 1, 0, 0, 0)
                .fr(0, 20, 70, 20).fr(0.45F, 25, 78, 25).fr(0.55F, -20, -85, -40).fr(0.85F, -25, -95, -45).fr(1, 0, 0, 0)
                .fp(0, -0.25F, -0.25F, 0).fp(0.45F, -0.28F, -0.28F, 0).fp(0.55F, 0.45F, 0, -0.15F).fp(0.85F, 0.5F, -0.02F, -0.1F).fp(1, 0, 0, 0);
        draw.blend(0.03F);
    }
}
