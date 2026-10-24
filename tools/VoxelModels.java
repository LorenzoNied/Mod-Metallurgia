import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

import javax.imageio.ImageIO;

/**
 * Turns the 32x32 sprites of art/sprites/&lt;metal&gt;/&lt;item&gt;.png (cut from the concept sheets by
 * tools/ExtractSprites.java) into 3D item models: every pixel becomes a small box, thicker towards
 * the middle of the piece (1 pixel from the edge = thin, 3+ pixels = thick), so blades get a ridge
 * and handles look round. Pixels of a row with the same thickness are merged into one box.
 *
 * Run from the project folder:   java tools/VoxelModels.java
 *
 * Output: models/item/forged3d/&lt;metal&gt;/&lt;item&gt;.json and textures/item/forged3d/&lt;metal&gt;/&lt;item&gt;.png.
 * Like the other forged models, the item stands up and is turned 45 degrees (rescaled) to lie on the diagonal.
 */
public class VoxelModels {
    static final String ASSETS = "src/main/resources/assets/metallurgia/";

    public static void main(String[] args) throws IOException {
        // Detailed 64x64 sprites (art/sprites64, cut by Codex) win over the 32x32 ones (art/sprites).
        File source = new File("art/sprites64").isDirectory() ? new File("art/sprites64") : new File("art/sprites");
        File[] metals = source.listFiles(File::isDirectory);
        if (metals == null) return;
        int count = 0;
        for (File metal : metals) {
            File[] sprites = metal.listFiles((d, n) -> n.endsWith(".png"));
            if (sprites == null) continue;
            File models = new File(ASSETS + "models/item/forged3d/" + metal.getName());
            File textures = new File(ASSETS + "textures/item/forged3d/" + metal.getName());
            models.mkdirs();
            textures.mkdirs();
            for (File sprite : sprites) {
                String item = sprite.getName().replace(".png", "");
                Files.copy(sprite.toPath(), new File(textures, sprite.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                String texture = "metallurgia:item/forged3d/" + metal.getName() + "/" + item;
                Files.writeString(new File(models, item + ".json").toPath(), json(ImageIO.read(sprite), texture, size(item)));
                count++;
            }
        }
        System.out.println("Generated " + count + " voxel item models");
    }

    static String json(BufferedImage sprite, String texture, float size) {
        // The shape (boxes) is built on a 32x32 grid; a bigger sprite (64x64) only adds detail to the texture.
        BufferedImage img = shrinkTo32(sprite);
        int w = img.getWidth(), h = img.getHeight();
        float px = 16F / w; // model units per pixel
        int[][] depth = depth(img);
        StringBuilder elements = new StringBuilder();
        for (int y = 0; y < h; y++) {
            int x = 0;
            while (x < w) {
                if (depth[y][x] == 0) {
                    x++;
                    continue;
                }
                int d = depth[y][x], start = x;
                while (x < w && depth[y][x] == d) x++;
                int end = x - 1;
                float half = (0.3F + 0.25F * (Math.min(d, 3) - 1)) ;
                float x0 = start * px, x1 = (end + 1) * px, y0 = (h - 1 - y) * px, y1 = (h - y) * px;
                // Texture areas, in the 0-16 uv space of the texture.
                String front = uv(start * px, y * px, (end + 1) * px, (y + 1) * px);
                String left = uv(start * px, y * px, (start + 1) * px, (y + 1) * px);
                String right = uv(end * px, y * px, (end + 1) * px, (y + 1) * px);
                if (elements.length() > 0) elements.append(",\n");
                elements.append("    {\"from\": [").append(n(x0)).append(", ").append(n(y0)).append(", ").append(n(8 - half))
                        .append("], \"to\": [").append(n(x1)).append(", ").append(n(y1)).append(", ").append(n(8 + half)).append("],\n")
                        .append("     \"rotation\": {\"angle\": -45, \"axis\": \"z\", \"origin\": [8, 8, 8], \"rescale\": true},\n")
                        .append("     \"faces\": {\"north\": {\"uv\": ").append(front).append(", \"texture\": \"#t\"}, ")
                        .append("\"south\": {\"uv\": ").append(front).append(", \"texture\": \"#t\"}, ")
                        .append("\"west\": {\"uv\": ").append(left).append(", \"texture\": \"#t\"}, ")
                        .append("\"east\": {\"uv\": ").append(right).append(", \"texture\": \"#t\"}, ")
                        .append("\"up\": {\"uv\": ").append(front).append(", \"texture\": \"#t\"}, ")
                        .append("\"down\": {\"uv\": ").append(front).append(", \"texture\": \"#t\"}}}");
            }
        }
        return """
                {
                  "textures": {"t": "%s", "particle": "%s"},
                  "gui_light": "front",
                  "display": %s,
                  "elements": [
                %s
                  ]
                }
                """.formatted(texture, texture, display(size), elements);
    }

    /** How big each item is in the hand, compared to a vanilla sword. */
    static float size(String item) {
        return switch (item) {
            case "dagger", "stiletto", "throwing_knife", "tongs_holding" -> 1.0F;
            case "longsword", "katana", "rapier", "flanged_mace" -> 1.3F;
            case "greatsword", "war_axe", "warhammer" -> 1.6F;
            case "pike", "halberd", "glaive" -> 1.8F;
            default -> 1.1F; // tools
        };
    }

    /**
     * Display transforms like a vanilla handheld item, made "size" times bigger. Scaling happens around
     * the middle of the model, so the grip (bottom-left corner) would leave the hand: each hand transform
     * gets an extra translation t = R((1 - size) * grip) that puts the grip back where it was.
     */
    static String display(float size) {
        double[] grip = {-7, -7, 0}; // the handle end, after the 45 degree turn (model units from the center)
        String third = hand(0, -90, 55, new double[]{0, 4, 0.5}, 0.85 * size, grip, size);
        String first = hand(0, -90, 25, new double[]{1.13, 3.2, 1.13}, 0.68 * size, grip, size);
        return "{\n"
                + "    \"thirdperson_righthand\": " + third + ",\n"
                + "    \"thirdperson_lefthand\": " + mirror(third) + ",\n"
                + "    \"firstperson_righthand\": " + first + ",\n"
                + "    \"firstperson_lefthand\": " + mirror(first) + ",\n"
                + "    \"gui\": {\"rotation\": [15, -25, 0], \"scale\": [1, 1, 1]},\n"
                + "    \"ground\": {\"translation\": [0, 2, 0], \"scale\": [" + n(0.5F * size) + ", " + n(0.5F * size) + ", " + n(0.5F * size) + "]},\n"
                + "    \"fixed\": {\"rotation\": [0, 180, 0]},\n"
                + "    \"head\": {\"rotation\": [0, 180, 0], \"translation\": [0, 13, 7]}\n"
                + "  }";
    }

    static String hand(double rx, double ry, double rz, double[] base, double scale, double[] grip, float size) {
        // R = Rx * Ry * Rz (Minecraft applies Z first, then Y, then X), times the grip scaled by (1 - size) and by the base scale.
        double k = (1 - size) * scale / size;
        double[] v = {grip[0] * k, grip[1] * k, grip[2] * k};
        v = rotZ(v, Math.toRadians(rz));
        v = rotY(v, Math.toRadians(ry));
        v = rotX(v, Math.toRadians(rx));
        double tx = clamp(base[0] + v[0]), ty = clamp(base[1] + v[1]), tz = clamp(base[2] + v[2]);
        return "{\"rotation\": [" + (int) rx + ", " + (int) ry + ", " + (int) rz + "], \"translation\": [" + n((float) tx) + ", " + n((float) ty) + ", "
                + n((float) tz) + "], \"scale\": [" + n((float) scale) + ", " + n((float) scale) + ", " + n((float) scale) + "]}";
    }

    /** The left hand: same as the right one, mirrored (like vanilla handheld items). */
    static String mirror(String right) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\[(-?[\\d.]+), (-?[\\d.]+), (-?[\\d.]+)\\]").matcher(right);
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (m.find()) {
            double a = Double.parseDouble(m.group(1)), b = Double.parseDouble(m.group(2)), c = Double.parseDouble(m.group(3));
            String rep = switch (i++) {
                case 0 -> "[" + n((float) a) + ", " + n((float) -b) + ", " + n((float) -c) + "]"; // rotation: y and z flip
                default -> "[" + n((float) a) + ", " + n((float) b) + ", " + n((float) c) + "]";
            };
            m.appendReplacement(sb, rep);
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static double clamp(double t) {
        return Math.max(-80, Math.min(80, t));
    }

    static double[] rotX(double[] v, double a) {
        return new double[]{v[0], v[1] * Math.cos(a) - v[2] * Math.sin(a), v[1] * Math.sin(a) + v[2] * Math.cos(a)};
    }

    static double[] rotY(double[] v, double a) {
        return new double[]{v[0] * Math.cos(a) + v[2] * Math.sin(a), v[1], -v[0] * Math.sin(a) + v[2] * Math.cos(a)};
    }

    static double[] rotZ(double[] v, double a) {
        return new double[]{v[0] * Math.cos(a) - v[1] * Math.sin(a), v[0] * Math.sin(a) + v[1] * Math.cos(a), v[2]};
    }

    /** The 32x32 shape of a sprite: a pixel is filled if most of its block in the big sprite is. */
    static BufferedImage shrinkTo32(BufferedImage src) {
        if (src.getWidth() == 32) return src;
        int f = src.getWidth() / 32;
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                int filled = 0;
                for (int dy = 0; dy < f; dy++) for (int dx = 0; dx < f; dx++) if ((src.getRGB(x * f + dx, y * f + dy) >>> 24) != 0) filled++;
                if (filled * 2 >= f * f) img.setRGB(x, y, 0xFFFFFFFF);
            }
        }
        return img;
    }

    /** 0 = empty; otherwise the distance (in pixels, 8 directions) to the nearest empty pixel, capped at 4. */
    static int[][] depth(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        int[][] d = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((img.getRGB(x, y) >>> 24) == 0) continue;
                int best = 4;
                for (int r = 1; r < 4 && best == 4; r++) {
                    for (int dy = -r; dy <= r && best == 4; dy++) {
                        for (int dx = -r; dx <= r; dx++) {
                            int nx = x + dx, ny = y + dy;
                            if (nx < 0 || ny < 0 || nx >= w || ny >= h || (img.getRGB(nx, ny) >>> 24) == 0) {
                                best = r;
                                break;
                            }
                        }
                    }
                }
                d[y][x] = best;
            }
        }
        return d;
    }

    static String uv(float u0, float v0, float u1, float v1) {
        return "[" + n(u0) + ", " + n(v0) + ", " + n(u1) + ", " + n(v1) + "]";
    }

    static String n(float v) {
        String s = String.format(Locale.ROOT, "%.3f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
        return s.equals("-0") ? "0" : s;
    }
}
