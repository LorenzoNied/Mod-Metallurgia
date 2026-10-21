import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Generates the placeholder 16x16 textures of every new metal.
 *
 * Run from the project folder:   java tools/GenerateTextures.java
 *
 * Output: src/main/resources/assets/metallurgia/textures/{block,item}/
 * The final art will replace these files later; just overwrite the PNGs.
 * The metal list and colors must match com.metallurgia.metal.Metal.
 */
public class GenerateTextures {
    // id, color, rocks the ore appears in (S = stone, D = deepslate, N = netherrack, E = end stone)
    static final Object[][] METALS = {
            {"tin", 0xC9D1D6, "SD"},
            {"lead", 0x5E6A80, "SD"},
            {"zinc", 0xA9B8B0, "SD"},
            {"silver", 0xE8EEF2, "SD"},
            {"nickel", 0xC8C29A, "SD"},
            {"cobalt", 0x3D5FC7, "D"},
            {"titanium", 0x9AA3B5, "D"},
            {"platinum", 0xCFE3EA, "D"},
            {"brasanium", 0xFF6A1A, "N"},
            {"umbralium", 0x4B2A6B, "D"},
            {"tungsten", 0x6F6B66, "D"},
            {"astralium", 0x7FE7FF, "E"},
    };

    // Pixel templates. o = outline, h = highlight, m = metal color, s = shadow, . = transparent
    static final String[] INGOT = {
            "................",
            "................",
            "................",
            "................",
            "................",
            ".......oooooo...",
            ".....oohhhhhho..",
            "...oohhmmmmmso..",
            ".oohhmmmmmmsso..",
            ".ohmmmmmmmsso...",
            ".osmmmmmmsso....",
            ".ossssmmsso.....",
            "..oossssso......",
            "....ooooo.......",
            "................",
            "................",
    };
    static final String[] NUGGET = {
            "................",
            "................",
            "................",
            "................",
            "................",
            "......oooo......",
            ".....ohhmmo.....",
            "....ohmmmmso....",
            "....ommmmsso....",
            ".....osssso.....",
            "......oooo......",
            "................",
            "................",
            "................",
            "................",
            "................",
    };
    static final String[] RAW = {
            "................",
            "................",
            ".....ooo........",
            "....ohhmo.ooo...",
            "...ohmmmsohhmo..",
            "...ommmmsommmo..",
            "..ohmmmsssmmmso.",
            "..ommmmmmsmmsso.",
            ".ohmmmmmmmmsso..",
            ".ommmmmmmmsso...",
            ".osmmmmmssso....",
            "..ossssssoo.....",
            "...oooooo.......",
            "................",
            "................",
            "................",
    };

    public static void main(String[] args) throws IOException {
        File blockDir = new File("src/main/resources/assets/metallurgia/textures/block");
        File itemDir = new File("src/main/resources/assets/metallurgia/textures/item");
        blockDir.mkdirs();
        itemDir.mkdirs();

        for (Object[] m : METALS) {
            String id = (String) m[0];
            int color = (int) m[1];
            String rocks = (String) m[2];
            Random random = new Random(id.hashCode()); // same input -> same image every run

            for (char rock : rocks.toCharArray()) {
                String prefix = switch (rock) {
                    case 'D' -> "deepslate_";
                    case 'N' -> "nether_";
                    case 'E' -> "end_";
                    default -> "";
                };
                save(ore(rock, color, random), new File(blockDir, prefix + id + "_ore.png"));
            }
            save(storageBlock(color, random), new File(blockDir, id + "_block.png"));
            save(rawBlock(color, random), new File(blockDir, "raw_" + id + "_block.png"));
            save(sprite(INGOT, color), new File(itemDir, id + "_ingot.png"));
            save(sprite(NUGGET, color), new File(itemDir, id + "_nugget.png"));
            save(sprite(RAW, rawColor(color)), new File(itemDir, "raw_" + id + ".png"));
            System.out.println("Generated textures for " + id);
        }
    }

    // ---- blocks ----

    static BufferedImage rock(char rock, Random random) {
        int base = switch (rock) {
            case 'D' -> 0x4D4D52;
            case 'N' -> 0x6F3534;
            case 'E' -> 0xDBDB9E;
            default -> 0x7F7F7F;
        };
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            // Deepslate has horizontal layers, like the vanilla block.
            float layer = rock == 'D' && y % 4 == 0 ? -0.08F : 0;
            for (int x = 0; x < 16; x++) {
                img.setRGB(x, y, opaque(shade(base, layer + (random.nextFloat() - 0.5F) * 0.22F)));
            }
        }
        return img;
    }

    static BufferedImage ore(char rock, int color, Random random) {
        BufferedImage img = rock(rock, random);
        // 5 small clusters of ore, each a 2x2 blob with a highlight and a shadow pixel.
        for (int i = 0; i < 5; i++) {
            int cx = 1 + random.nextInt(12);
            int cy = 1 + random.nextInt(12);
            img.setRGB(cx, cy, opaque(shade(color, 0.35F)));
            img.setRGB(cx + 1, cy, opaque(color));
            img.setRGB(cx, cy + 1, opaque(color));
            img.setRGB(cx + 1, cy + 1, opaque(shade(color, -0.35F)));
            if (random.nextBoolean()) {
                img.setRGB(cx + 2, cy + 1, opaque(shade(color, -0.15F)));
            }
        }
        return img;
    }

    static BufferedImage storageBlock(int color, Random random) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                float s = (random.nextFloat() - 0.5F) * 0.06F;
                if (x == 0 || y == 0) s += 0.25F;          // lit top/left edge
                else if (x == 15 || y == 15) s -= 0.35F;   // dark bottom/right edge
                else if (x == 1 || y == 1) s += 0.1F;
                img.setRGB(x, y, opaque(shade(color, s)));
            }
        }
        return img;
    }

    static BufferedImage rawBlock(int color, Random random) {
        int raw = rawColor(color);
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                img.setRGB(x, y, opaque(shade(raw, (random.nextFloat() - 0.5F) * 0.5F)));
            }
        }
        return img;
    }

    // ---- items ----

    static BufferedImage sprite(String[] template, int color) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int argb = switch (template[y].charAt(x)) {
                    case 'o' -> opaque(shade(color, -0.6F));
                    case 'h' -> opaque(shade(color, 0.35F));
                    case 'm' -> opaque(color);
                    case 's' -> opaque(shade(color, -0.3F));
                    default -> 0; // transparent
                };
                img.setRGB(x, y, argb);
            }
        }
        return img;
    }

    // ---- color helpers ----

    /** Raw ore looks duller and darker than the refined metal. */
    static int rawColor(int color) {
        return shade(mix(color, 0x8A7A66, 0.35F), -0.1F);
    }

    /** amount > 0 lightens towards white, amount < 0 darkens towards black. */
    static int shade(int rgb, float amount) {
        return amount >= 0 ? mix(rgb, 0xFFFFFF, Math.min(amount, 1)) : mix(rgb, 0x000000, Math.min(-amount, 1));
    }

    static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }

    static int opaque(int rgb) {
        return 0xFF000000 | rgb;
    }

    static void save(BufferedImage img, File file) throws IOException {
        ImageIO.write(img, "png", file);
    }
}
