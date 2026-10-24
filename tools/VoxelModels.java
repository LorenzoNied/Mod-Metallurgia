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
        File[] metals = new File("art/sprites").listFiles(File::isDirectory);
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
                Files.writeString(new File(models, item + ".json").toPath(), json(ImageIO.read(sprite), texture));
                count++;
            }
        }
        System.out.println("Generated " + count + " voxel item models");
    }

    static String json(BufferedImage img, String texture) {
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
                  "elements": [
                %s
                  ]
                }
                """.formatted(texture, texture, elements);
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
        return v == Math.floor(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.3f", v).replaceAll("0+$", "");
    }
}
