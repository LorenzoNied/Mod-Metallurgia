import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Preview textures of the forge (16x16, to be replaced by final art): hearth, ash, glow, crucibles,
 * grill and tuyere. Run from the project folder: java tools/GenerateForgeTextures.java
 */
public class GenerateForgeTextures {
    static final String OUT = "src/main/resources/assets/metallurgia/textures/block/";

    public static void main(String[] args) throws Exception {
        new File(OUT).mkdirs();
        save("forge_hearth_side", hearthSide());
        save("forge_hearth_top", stone(0x8A8A8A, 0x6E6E6E, 11, false));
        save("forge_hearth_bed", bed());
        save("forge_ash", ash());
        save("forge_glow", glow());
        save("crucible_ceramic", clay(0xB0643C, 0x8E4A2A, 21));
        save("crucible_refractory", clay(0xD8D0BC, 0xA8A090, 22));
        save("forge_grill", iron());
        save("tuyere_side", tuyereSide());
        save("tuyere_front", tuyereFront());
        save("tuyere_top", stone(0x9A9A9A, 0x7C7C7C, 31, false));
    }

    static void save(String name, BufferedImage image) throws Exception {
        ImageIO.write(image, "png", new File(OUT + name + ".png"));
        System.out.println("wrote " + name + ".png");
    }

    static int rgb(int r, int g, int b) {
        return 0xFF000000 | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    static int shade(int color, int delta) {
        return rgb(((color >> 16) & 0xFF) + delta, ((color >> 8) & 0xFF) + delta, (color & 0xFF) + delta);
    }

    /** Stone bricks: 2 rows of bricks with mortar lines and noise. */
    static BufferedImage stone(int base, int mortar, long seed, boolean bricks) {
        Random random = new Random(seed);
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = shade(base, random.nextInt(17) - 8);
                if (bricks) {
                    boolean line = y % 8 == 7 || (x + (y / 8) * 8) % 16 == 15;
                    if (line) c = shade(mortar, random.nextInt(7) - 3);
                }
                image.setRGB(x, y, c);
            }
        }
        return image;
    }

    /** Hearth side: stone bricks, darker with soot towards the top. */
    static BufferedImage hearthSide() {
        BufferedImage image = stone(0x7E7A76, 0x55524F, 7, true);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int soot = Math.max(0, 7 - y) * 9;
                image.setRGB(x, y, shade(image.getRGB(x, y), -soot));
            }
        }
        return image;
    }

    /** The bed under the fuel: dark charred stone with an iron grate. */
    static BufferedImage bed() {
        Random random = new Random(5);
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = shade(0x2E2A28, random.nextInt(11) - 5);
                if (x % 4 == 1 || y % 4 == 1) c = shade(0x4A4440, random.nextInt(9) - 4);
                image.setRGB(x, y, c);
            }
        }
        return image;
    }

    /** Ash: light gray specks. */
    static BufferedImage ash() {
        Random random = new Random(9);
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int v = 150 + random.nextInt(50) - (random.nextInt(6) == 0 ? 60 : 0);
                image.setRGB(x, y, rgb(v, v - 4, v - 8));
            }
        }
        return image;
    }

    /** Glow: white, softer at the edges (tinted with the heat color when drawn). */
    static BufferedImage glow() {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Random random = new Random(3);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double dx = (x - 7.5) / 8, dy = (y - 7.5) / 8;
                double d = Math.min(1, Math.sqrt(dx * dx + dy * dy));
                int alpha = clamp((int) (255 * (1 - d * 0.7)) - random.nextInt(40));
                image.setRGB(x, y, (alpha << 24) | 0xFFFFFF);
            }
        }
        return image;
    }

    /** Fired clay: a warm base with grains, a darker band near the rim (top). */
    static BufferedImage clay(int base, int dark, long seed) {
        Random random = new Random(seed);
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = shade(base, random.nextInt(15) - 7);
                if (random.nextInt(9) == 0) c = shade(dark, random.nextInt(9) - 4);
                if (y == 1 || y == 2) c = shade(dark, random.nextInt(7) - 3);
                image.setRGB(x, y, c);
            }
        }
        return image;
    }

    /** Dark iron with a little rust. */
    static BufferedImage iron() {
        Random random = new Random(13);
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = shade(0x3C3A3A, random.nextInt(15) - 7);
                if (random.nextInt(14) == 0) c = rgb(110, 60, 36);
                image.setRGB(x, y, c);
            }
        }
        return image;
    }

    /** Tuyere side: stone with the copper pipe crossing it. */
    static BufferedImage tuyereSide() {
        BufferedImage image = stone(0x8C8C8C, 0x666666, 17, true);
        Random random = new Random(18);
        for (int y = 6; y <= 9; y++) {
            for (int x = 0; x < 16; x++) {
                int c = y == 6 ? 0xFFE89A70 : y == 9 ? 0xFF9A5434 : 0xFFC87850;
                image.setRGB(x, y, shade(c, random.nextInt(11) - 5));
            }
        }
        return image;
    }

    /** Tuyere front: stone with the round mouth of the copper pipe. */
    static BufferedImage tuyereFront() {
        BufferedImage image = stone(0x8C8C8C, 0x666666, 19, true);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double d = Math.sqrt((x - 7.5) * (x - 7.5) + (y - 7.5) * (y - 7.5));
                if (d < 2.6) image.setRGB(x, y, 0xFF140E0C);
                else if (d < 4.2) image.setRGB(x, y, d < 3.4 ? 0xFFC87850 : 0xFF9A5434);
            }
        }
        return image;
    }
}
