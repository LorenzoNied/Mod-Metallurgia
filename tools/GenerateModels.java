import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Generates the 3D item models of the forged tools and weapons (and the basic hammer and tongs).
 *
 * Run from the project folder:   java tools/GenerateModels.java
 *
 * Output: src/main/resources/assets/metallurgia/models/item/forged3d/*.json
 *
 * Each model is built standing up (handle along Y, from 0 to 16) out of boxes, then every box is
 * turned 45 degrees around Z (with "rescale") so the item lies on the diagonal like a vanilla tool.
 * Box materials use areas of one small texture (item/forged/parts.png):
 *   W = wood (handle), L = leather (grip), M = metal (tint index 1 = the metal's color), H = glowing hot metal.
 */
public class GenerateModels {
    record Box(char material, double x0, double y0, double z0, double x1, double y1, double z1) {}

    static final Map<String, List<Box>> MODELS = new LinkedHashMap<>();

    static void model(String name, Box... boxes) {
        MODELS.put(name, List.of(boxes));
    }

    static Box w(double x0, double y0, double z0, double x1, double y1, double z1) { return new Box('W', x0, y0, z0, x1, y1, z1); }
    static Box l(double x0, double y0, double z0, double x1, double y1, double z1) { return new Box('L', x0, y0, z0, x1, y1, z1); }
    static Box m(double x0, double y0, double z0, double x1, double y1, double z1) { return new Box('M', x0, y0, z0, x1, y1, z1); }
    static Box h(double x0, double y0, double z0, double x1, double y1, double z1) { return new Box('H', x0, y0, z0, x1, y1, z1); }

    /** A round-ish wooden handle: a core and a thinner cross so it does not look square. */
    static Box[] handle(double top) {
        return new Box[]{w(7.4, 0, 7.6, 8.6, top, 8.4), w(7.6, 0, 7.4, 8.4, top, 8.6)};
    }

    static Box[] with(Box[] a, Box... b) {
        List<Box> all = new ArrayList<>(List.of(a));
        all.addAll(List.of(b));
        return all.toArray(new Box[0]);
    }

    static {
        // ---- tools ----
        model("smith_hammer", with(handle(12), m(4, 11, 6.5, 12, 15, 9.5), m(3.5, 11.5, 7, 4, 14.5, 9), m(12, 11.5, 7, 12.5, 14.5, 9)));
        model("pickaxe", with(handle(13), m(6, 12, 7, 10, 14, 9), m(2.5, 11.5, 7.25, 6, 13.5, 8.75), m(10, 11.5, 7.25, 13.5, 13.5, 8.75),
                m(1, 10, 7.5, 2.5, 12.5, 8.5), m(13.5, 10, 7.5, 15, 12.5, 8.5)));
        model("axe", with(handle(14), m(6, 11, 7.4, 8.6, 13.5, 8.6), m(8.6, 9, 7.6, 12.5, 15, 8.4), m(12.5, 8, 7.75, 13.5, 16, 8.25)));
        model("shovel", with(handle(10), m(7, 9, 7.25, 9, 10.5, 8.75), m(5.5, 10.5, 7.6, 10.5, 15, 8.4), m(6.5, 15, 7.7, 9.5, 16, 8.3)));
        model("hoe", with(handle(14), m(7, 12.5, 7.4, 13, 14.5, 8.6), m(11.5, 10, 7.6, 13.5, 12.5, 8.4)));
        model("tongs", m(6, 0, 7.5, 7, 11, 8.5), m(9, 0, 7.5, 10, 11, 8.5), m(5.5, 6, 7, 10.5, 7, 9),
                m(5, 11, 7.5, 7, 14, 8.5), m(9, 11, 7.5, 11, 14, 8.5), m(5, 14, 7.6, 6.5, 15, 8.4), m(9.5, 14, 7.6, 11, 15, 8.4),
                l(5.8, 0, 7.4, 7.2, 3, 8.6), l(8.8, 0, 7.4, 10.2, 3, 8.6));
        // Tongs gripping a glowing hot piece: shown when a hot piece is held in the hand.
        model("tongs_holding", m(6, 0, 7.5, 7, 11, 8.5), m(9, 0, 7.5, 10, 11, 8.5), m(5.5, 6, 7, 10.5, 7, 9),
                m(5, 11, 7.5, 7, 14, 8.5), m(9, 11, 7.5, 11, 14, 8.5), m(5, 14, 7.6, 6.5, 15, 8.4), m(9.5, 14, 7.6, 11, 15, 8.4),
                l(5.8, 0, 7.4, 7.2, 3, 8.6), l(8.8, 0, 7.4, 10.2, 3, 8.6),
                h(6.6, 11.5, 6.8, 9.4, 14.5, 9.2));

        // ---- swords and knives: pommel, grip (leather), guard, blade, tip ----
        model("longsword", m(7, 0, 7, 9, 1, 9), l(7.4, 1, 7.4, 8.6, 4, 8.6), m(4.5, 4, 7, 11.5, 5, 9),
                m(7, 5, 7.75, 9, 14.5, 8.25), m(7.4, 5, 7.6, 8.6, 14.5, 8.4), m(7.5, 14.5, 7.8, 8.5, 16, 8.2));
        model("katana", m(7.2, 0, 7.2, 8.8, 0.7, 8.8), l(7.4, 0.7, 7.4, 8.6, 4.5, 8.6), m(6, 4.5, 6, 10, 5, 10),
                m(7.3, 5, 7.8, 8.7, 15, 8.2), m(7.6, 15, 7.85, 8.6, 16, 8.15));
        model("rapier", m(7.2, 0, 7.2, 8.8, 1, 8.8), l(7.5, 1, 7.5, 8.5, 4, 8.5), m(5.5, 4, 7, 10.5, 5, 9), m(10, 1, 7.75, 10.6, 4, 8.25),
                m(7.6, 5, 7.85, 8.4, 16, 8.15));
        model("greatsword", m(7, 0, 7, 9, 1, 9), l(7.4, 1, 7.4, 8.6, 5, 8.6), m(3.5, 5, 7, 12.5, 6, 9),
                m(6.5, 6, 7.7, 9.5, 15, 8.3), m(7.2, 6, 7.55, 8.8, 15, 8.45), m(7.2, 15, 7.75, 8.8, 16, 8.25));
        model("dagger", m(7.2, 2, 7.2, 8.8, 3, 8.8), l(7.5, 3, 7.5, 8.5, 6, 8.5), m(6, 6, 7.25, 10, 7, 8.75),
                m(7.2, 7, 7.8, 8.8, 12, 8.2), m(7.6, 12, 7.85, 8.4, 13, 8.15));
        model("stiletto", m(7.3, 2, 7.3, 8.7, 3, 8.7), l(7.5, 3, 7.5, 8.5, 6.5, 8.5), m(6.5, 6.5, 7.5, 9.5, 7, 8.5),
                m(7.7, 7, 7.7, 8.3, 14, 8.3), m(7.85, 14, 7.85, 8.15, 15, 8.15));
        model("throwing_knife", m(7, 1, 7.75, 9, 2, 8.25), m(7.5, 2, 7.6, 8.5, 6, 8.4), l(7.4, 2.5, 7.5, 8.6, 5.5, 8.5),
                m(7.1, 6, 7.85, 8.9, 11.5, 8.15), m(7.6, 11.5, 7.9, 8.4, 12.5, 8.1));

        // ---- polearms and heavy weapons ----
        model("pike", with(handle(13), m(7.2, 12.5, 7.2, 8.8, 13.5, 8.8), m(7, 13.5, 7.6, 9, 15, 8.4), m(7.5, 15, 7.75, 8.5, 16, 8.25)));
        model("halberd", with(handle(13), m(8.6, 9.5, 7.6, 13, 13.5, 8.4), m(13, 9, 7.75, 13.8, 14, 8.25), m(5, 11, 7.6, 7.4, 12.5, 8.4),
                m(7.3, 13, 7.6, 8.7, 16, 8.4)));
        model("glaive", with(handle(10), m(7.2, 9.5, 7.2, 8.8, 10.5, 8.8), m(7, 10.5, 7.7, 10, 15, 8.3), m(10, 12, 7.75, 11, 16, 8.25),
                m(7.5, 15, 7.75, 10, 16, 8.25)));
        model("flanged_mace", with(handle(10), m(6, 10, 6, 10, 15, 10), m(5, 11, 7.5, 11, 14, 8.5), m(7.5, 11, 5, 8.5, 14, 11),
                m(7, 15, 7, 9, 16, 9)));
        model("warhammer", with(handle(12), m(4, 11, 6, 12, 15, 10), m(12, 12, 7, 14.5, 14, 9), m(3.5, 11.5, 6.5, 4, 14.5, 9.5)));
        model("war_axe", with(handle(14), m(6.8, 12, 7, 9.2, 14, 9), m(2, 9, 7.6, 6.8, 15, 8.4), m(9.2, 9, 7.6, 14, 15, 8.4),
                m(1.5, 8.5, 7.75, 2, 15.5, 8.25), m(14, 8.5, 7.75, 14.5, 15.5, 8.25)));
    }

    public static void main(String[] args) throws IOException {
        File dir = new File("src/main/resources/assets/metallurgia/models/item/forged3d");
        dir.mkdirs();
        for (var e : MODELS.entrySet()) {
            Files.writeString(new File(dir, e.getKey() + ".json").toPath(), json(e.getValue()));
        }
        System.out.println("Generated " + MODELS.size() + " 3D item models");
    }

    static String json(List<Box> boxes) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"textures\": {\n    \"parts\": \"metallurgia:item/forged/parts\",\n    \"particle\": \"metallurgia:item/forged/parts\"\n  },\n");
        sb.append("  \"gui_light\": \"front\",\n");
        sb.append("""
                  "display": {
                    "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4, 0.5], "scale": [0.85, 0.85, 0.85]},
                    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4, 0.5], "scale": [0.85, 0.85, 0.85]},
                    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
                    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
                    "gui": {"rotation": [15, -25, 0], "scale": [1, 1, 1]},
                    "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
                    "fixed": {"rotation": [0, 180, 0]},
                    "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7]}
                  },
                """);
        sb.append("  \"elements\": [\n");
        for (int i = 0; i < boxes.size(); i++) {
            Box b = boxes.get(i);
            // Texture areas of parts.png: wood rows 0-3, leather rows 4-7, metal rows 8-13, hot glow rows 14-15.
            String uv = switch (b.material()) {
                case 'W' -> "[0, 0, 16, 4]";
                case 'L' -> "[0, 4, 16, 8]";
                case 'H' -> "[0, 14, 16, 16]";
                default -> "[0, 8, 16, 14]";
            };
            String tint = b.material() == 'M' ? ", \"tintindex\": 1" : "";
            sb.append("    {\"from\": [").append(n(b.x0())).append(", ").append(n(b.y0())).append(", ").append(n(b.z0()))
                    .append("], \"to\": [").append(n(b.x1())).append(", ").append(n(b.y1())).append(", ").append(n(b.z1())).append("],\n");
            sb.append("     \"rotation\": {\"angle\": -45, \"axis\": \"z\", \"origin\": [8, 8, 8], \"rescale\": true},\n");
            sb.append("     \"faces\": {");
            String[] faces = {"north", "south", "east", "west", "up", "down"};
            for (int f = 0; f < faces.length; f++) {
                sb.append("\"").append(faces[f]).append("\": {\"uv\": ").append(uv).append(", \"texture\": \"#parts\"").append(tint).append("}");
                if (f < faces.length - 1) sb.append(", ");
            }
            sb.append("}}").append(i < boxes.size() - 1 ? ",\n" : "\n");
        }
        sb.append("  ]\n}\n");
        return sb.toString();
    }

    static String n(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.2f", v).replaceAll("0+$", "");
    }
}
