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
            {"chromium", 0xC6CCD8, "SD"},
            {"bismuth", 0xD6A6C8, "SD"},
            {"orichalcum", 0x3FC7A8, "SD"},
            {"mithril", 0xB8E4F0, "S"},
            {"adamantite", 0x8C1F2E, "D"},
            {"luminium", 0xF6F08A, "SD"},
            // alloys: no ore (empty rock list), no raw ore
            {"bronze", 0xCD7F32, ""},
            {"brass", 0xE1C16E, ""},
            {"electrum", 0xE6D98A, ""},
            {"steel", 0x8C929A, ""},
            {"nickel_steel", 0xA7ADA8, ""},
            {"tungsten_carbide", 0x3E4047, ""},
            {"aurorite", 0xB58CFF, ""},
            {"stainless_steel", 0xCFD6DD, ""},
            {"damascus_steel", 0x7E848E, ""},
    };

    // Pixel templates. o = outline, h = highlight, m = metal color, s = shadow, . = transparent
    static final String[] INGOT = {
            "................",
            "................",
            "................",
            "................",
            "................",
            ".......oooooo...",
            ".....oowhhhhho..",
            "...oowhmmmmmso..",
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
            ".....owhmmo.....",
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
            "....owhmo.ooo...",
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

    // White mask over the opening of the vanilla bucket; the game paints it with the metal color.
    static final String[] BUCKET_FLUID = {
            "................",
            "................",
            "................",
            "....mmmmmmmm....",
            "...mmhhmmhmmm...",
            ".....mmmmmm.....",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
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

            // Ores: only the ore is drawn (transparent elsewhere); the game puts it over the real
            // vanilla stone / deepslate / netherrack / end stone (models/block/ore_template.json).
            File overlays = new File(blockDir, "ore_overlay");
            overlays.mkdirs();
            if (!rocks.isEmpty()) {
                save(oreOverlay(color, new Random(id.hashCode() + 1L), false), new File(overlays, id + ".png"));
                save(oreOverlay(color, new Random(id.hashCode() + 2L), true), new File(overlays, "deepslate_" + id + ".png"));
            }
            save(storageBlock(color, random), new File(blockDir, id + "_block.png"));
            boolean hasOre = !rocks.isEmpty();
            if (hasOre) save(rawBlock(color, random), new File(blockDir, "raw_" + id + "_block.png"));
            save(sprite(INGOT, color), new File(itemDir, id + "_ingot.png"));
            save(sprite(NUGGET, color), new File(itemDir, id + "_nugget.png"));
            if (hasOre) save(sprite(RAW, rawColor(color)), new File(itemDir, "raw_" + id + ".png"));
            System.out.println("Generated textures for " + id);
        }

        generateMolds(blockDir, itemDir);
        generateFurnace(blockDir, itemDir);
        generateCasting(blockDir, itemDir);
        generateLaterPhases(blockDir, itemDir);
        generateForging(blockDir, itemDir);
        generateMoltenMetal(blockDir);
        applyArtOverrides(blockDir);
        generateMechanics(blockDir, itemDir);
        generateGuideArt(blockDir);
        save(sprite(BUCKET_FLUID, 0xD8D8D8), new File(itemDir, "molten_bucket_fluid.png"));
        System.out.println("Generated molten metal textures");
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
        long seed = random.nextLong();
        for (int y = 0; y < 16; y++) {
            // Deepslate has horizontal layers, like the vanilla block.
            float layer = rock == 'D' && y % 4 == 0 ? -0.08F : 0;
            for (int x = 0; x < 16; x++) {
                // Two sizes of smooth noise make soft patches instead of TV static.
                float patches = (noise(x, y, 8, seed) - 0.5F) * 0.22F + (noise(x, y, 4, seed + 1) - 0.5F) * 0.14F;
                img.setRGB(x, y, opaque(shade(base, layer + patches + (random.nextFloat() - 0.5F) * 0.08F)));
            }
        }
        return img;
    }

    static BufferedImage ore(char rock, int color, Random random) {
        BufferedImage img = rock(rock, random);
        boolean[][] vein = new boolean[16][16];
        // 4 veins, each a short random walk of 3 to 6 pixels.
        for (int i = 0; i < 4; i++) {
            int x = 2 + random.nextInt(12), y = 2 + random.nextInt(12);
            int length = 3 + random.nextInt(4);
            for (int step = 0; step < length; step++) {
                vein[y][x] = true;
                if (random.nextBoolean()) vein[y][Math.min(14, x + 1)] = true; // thicker in places
                else if (random.nextBoolean()) vein[Math.min(14, y + 1)][x] = true;
                x = Math.max(1, Math.min(14, x + random.nextInt(3) - 1));
                y = Math.max(1, Math.min(14, y + random.nextInt(3) - 1));
            }
        }
        // Dark rim around the ore (like vanilla ores), then the ore with light on its top-left side.
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                if (!vein[y][x] && touches(vein, x, y)) {
                    img.setRGB(x, y, opaque(mix(shade(img.getRGB(x, y) & 0xFFFFFF, -0.3F), shade(color, -0.5F), 0.3F)));
                }
            }
        }
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                if (!vein[y][x]) continue;
                boolean litEdge = y == 0 || !vein[y - 1][x] || x == 0 || !vein[y][x - 1];
                boolean darkEdge = y == 15 || !vein[y + 1][x] || x == 15 || !vein[y][x + 1];
                float s = litEdge ? 0.3F : darkEdge ? -0.28F : (random.nextFloat() - 0.5F) * 0.1F;
                img.setRGB(x, y, opaque(hueShade(color, s)));
            }
        }
        return img;
    }

    /**
     * Vanilla-style ore overlay: 6 or 7 small nuggets spread over the face (one per cell of a
     * jittered 3x3 grid), each lit on its top-left and shaded on its bottom-right, with a dark
     * rim under and to the right of it so it looks set into the rock. Transparent elsewhere.
     */
    static BufferedImage oreOverlay(int color, Random random, boolean deepslate) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        boolean[][] ore = new boolean[16][16];
        int[][][] shapes = {
                {{0, 0}, {1, 0}, {0, 1}, {1, 1}},
                {{0, 0}, {1, 0}, {2, 0}, {0, 1}, {1, 1}},
                {{0, 0}, {1, 0}, {1, 1}},
                {{1, 0}, {0, 1}, {1, 1}, {2, 1}, {1, 2}},
                {{0, 0}, {0, 1}, {1, 1}, {1, 2}},
                {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {2, 1}, {1, 2}},
        };
        int skip = random.nextInt(9); // one empty cell keeps it from looking like a grid
        for (int cell = 0; cell < 9; cell++) {
            if (cell == skip && random.nextBoolean()) continue;
            int cx = (cell % 3) * 5 + 1 + random.nextInt(2), cy = (cell / 3) * 5 + 1 + random.nextInt(2);
            for (int[] p : shapes[random.nextInt(shapes.length)]) {
                int x = cx + p[0], y = cy + p[1];
                if (x < 15 && y < 15) ore[y][x] = true;
            }
        }
        int rim = mix(deepslate ? 0x1A1A1E : 0x3A3A3C, hueShade(color, -0.6F), 0.25F);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                if (ore[y][x]) {
                    boolean lit = y == 0 || !ore[y - 1][x] || x == 0 || !ore[y][x - 1];
                    boolean dark = y == 15 || !ore[y + 1][x] || x == 15 || !ore[y][x + 1];
                    float s = lit && !dark ? 0.32F : dark && !lit ? -0.28F : lit ? 0.12F : 0F;
                    img.setRGB(x, y, opaque(hueShade(color, s + (random.nextFloat() - 0.5F) * 0.06F)));
                } else if ((y > 0 && ore[y - 1][x]) || (x > 0 && ore[y][x - 1])) {
                    img.setRGB(x, y, opaque(rim)); // shadow under / right of the ore
                }
            }
        }
        return img;
    }

    static boolean touches(boolean[][] mask, int x, int y) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int nx = x + dx, ny = y + dy;
                if (nx >= 0 && nx < 16 && ny >= 0 && ny < 16 && mask[ny][nx]) return true;
            }
        }
        return false;
    }

    /** Polished metal block: bevelled frame, a diagonal sheen, soft noise and four corner rivets. */
    static BufferedImage storageBlock(int color, Random random) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        long seed = random.nextLong();
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                float s = (noise(x, y, 4, seed) - 0.5F) * 0.08F;
                int band = x - y;
                if (band >= -3 && band <= -1) s += 0.12F;        // sheen across the face
                if (band >= 5 && band <= 6) s += 0.06F;
                if (x == 0 || y == 0) s = 0.3F;                   // lit top/left edge
                else if (x == 15 || y == 15) s = -0.4F;           // dark bottom/right edge
                else if (x == 1 || y == 1) s += 0.12F;
                else if (x == 14 || y == 14) s -= 0.18F;
                img.setRGB(x, y, opaque(hueShade(color, s)));
            }
        }
        for (int[] r : new int[][]{{3, 3}, {12, 3}, {3, 12}, {12, 12}}) {
            img.setRGB(r[0], r[1], opaque(hueShade(color, 0.45F)));
            img.setRGB(r[0] + 1, r[1] + 1, opaque(hueShade(color, -0.35F)));
        }
        return img;
    }

    /** Lumpy raw ore: smooth noise decides lumps and the cracks between them. */
    static BufferedImage rawBlock(int color, Random random) {
        int raw = rawColor(color);
        long seed = random.nextLong();
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                float n = noise(x, y, 4, seed);
                float above = noise(x, (y + 15) % 16, 4, seed);
                float s = n < 0.35F ? -0.38F                       // crack
                        : n - above > 0.06F ? -0.15F               // lower side of a lump
                        : above - n > 0.06F ? 0.25F                // lit upper side
                        : (random.nextFloat() - 0.5F) * 0.14F;
                img.setRGB(x, y, opaque(hueShade(raw, s)));
            }
        }
        return img;
    }

    /** Smooth value noise in [0, 1] that tiles every 16 pixels; scale = size of a patch. */
    static float noise(int x, int y, int scale, long seed) {
        int cells = 16 / scale;
        int cx = x / scale, cy = y / scale;
        float fx = (x % scale) / (float) scale, fy = (y % scale) / (float) scale;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        float a = hash(cx % cells, cy % cells, seed), b = hash((cx + 1) % cells, cy % cells, seed);
        float c = hash(cx % cells, (cy + 1) % cells, seed), d = hash((cx + 1) % cells, (cy + 1) % cells, seed);
        return (a * (1 - fx) + b * fx) * (1 - fy) + (c * (1 - fx) + d * fx) * fy;
    }

    static float hash(int x, int y, long seed) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL);
        h = (h ^ (h >>> 31)) * 0xBF58476D1CE4E5B9L;
        h ^= h >>> 29;
        return (h & 0xFFFF) / 65535F;
    }

    /**
     * Shading like pixel artists do it: light is a bit warmer (towards pale yellow),
     * shadow a bit cooler (towards blue-purple), instead of just white and black.
     */
    static int hueShade(int color, float amount) {
        int base = amount >= 0 ? mix(color, 0xFFF4D6, 0.12F * Math.min(1, amount * 3)) : mix(color, 0x2A2050, 0.18F * Math.min(1, -amount * 3));
        return shade(base, amount);
    }

    // ---- items ----

    /**
     * Template chars: o = outline, w = white glint, h = highlight, m = metal, s = shadow, . = transparent.
     * A soft gradient (lighter top-left, darker bottom-right) is added over everything.
     */
    static BufferedImage sprite(String[] template, int color) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                float light = (15 - x - y) / 30F * 0.12F;
                int argb = switch (template[y].charAt(x)) {
                    case 'o' -> opaque(hueShade(color, -0.62F));
                    case 'w' -> opaque(hueShade(color, 0.7F));
                    case 'h' -> opaque(hueShade(color, 0.32F + light));
                    case 'm' -> opaque(hueShade(color, light));
                    case 's' -> opaque(hueShade(color, -0.3F + light));
                    default -> 0; // transparent
                };
                img.setRGB(x, y, argb);
            }
        }
        return img;
    }

    // ---- molds (phase 3) ----

    // Cavity drawings on a 12x12 grid ('#' = hollow where the metal goes).
    // Blades are drawn by blade() instead, along the diagonal like Minecraft swords.
    static final java.util.Map<String, String[]> CAVITIES = new java.util.LinkedHashMap<>();
    static {
        CAVITIES.put("ingot", grid(4, "...######...", "..########..", "..########..", "..########..", "...######..."));
        CAVITIES.put("nugget", grid(4, ".....##.....", "....####....", "....####....", ".....##....."));
        CAVITIES.put("plate", grid(1, ".##########.", ".##########.", ".##########.", ".##########.", ".##########.",
                ".##########.", ".##########.", ".##########.", ".##########.", ".##########."));
        CAVITIES.put("handle", grid(1, ".....##.....", ".....##.....", ".....##.....", ".....##.....", ".....##.....",
                ".....##.....", ".....##.....", ".....##.....", "....####....", "....####...."));
        CAVITIES.put("guard", grid(4, ".....##.....", ".##########.", ".##########.", ".....##....."));
        CAVITIES.put("pickaxe_head", grid(2, "...######...", ".##########.", "##...##...##", "#....##....#", ".....##....."));
        CAVITIES.put("axe_head", grid(2, "....####....", "...######...", "..#######...", "..########..", "..########..",
                "..#######...", "...######...", "....####...."));
        CAVITIES.put("shovel_head", grid(2, "...######...", "..########..", "..########..", "..########..", "..########..",
                "..########..", "...######...", "....####....", ".....##....."));
        CAVITIES.put("hoe_head", grid(3, "..########..", "..########..", "........##..", "........##.."));
        CAVITIES.put("hammer_head", grid(4, ".##########.", ".##########.", ".##########.", ".##########."));
        CAVITIES.put("spear_head", grid(1, "........###.", ".......####.", "......####..", ".....####...", "....###.....",
                "...##.......", "..##........", ".##........."));
        CAVITIES.put("halberd_head", grid(1, "......##....", "......##....", "..######....", ".#######....", ".#######....",
                "..######....", "......##....", "......##....", "......##...."));
        CAVITIES.put("flanged_mace_head", grid(2, ".#...##...#.", "..#.####.#..", "...######...", "..########..", "..########..",
                "...######...", "..#.####.#..", ".#...##...#."));
        CAVITIES.put("warhammer_head", grid(3, ".......##...", "#########...", "##########..", "#########...", ".......##..."));
        CAVITIES.put("war_axe_head", grid(1, "...##..##...", "..###..###..", ".####..####.", "#####..#####", "#####..#####",
                ".####..####.", "..###..###..", "...##..##..."));
        // name -> {length, width, curve}
        CAVITIES.put("longsword_blade", blade(10, 2, 0));
        CAVITIES.put("katana_blade", blade(10, 2, 1));
        CAVITIES.put("rapier_blade", blade(11, 1, 0));
        CAVITIES.put("greatsword_blade", blade(11, 3, 0));
        CAVITIES.put("dagger_blade", blade(6, 2, 0));
        CAVITIES.put("stiletto_blade", blade(6, 1, 0));
        CAVITIES.put("throwing_knife_blade", blade(4, 2, 0));
        CAVITIES.put("glaive_blade", blade(8, 3, 1));
    }

    /** Builds a 12-row grid with the given rows starting at row 'top'. */
    static String[] grid(int top, String... rows) {
        String[] g = new String[12];
        java.util.Arrays.fill(g, "............");
        System.arraycopy(rows, 0, g, top, rows.length);
        return g;
    }

    /** A blade from the bottom-left corner towards the top-right; curve bends the tip sideways. */
    static String[] blade(int length, int width, int curve) {
        char[][] g = new char[12][12];
        for (char[] row : g) java.util.Arrays.fill(row, '.');
        for (int i = 0; i < length; i++) {
            int x = 1 + i;
            int y = 10 - i + (curve > 0 && i > length / 2 ? (i - length / 2) / 2 : 0);
            for (int w = 0; w < width && i < length - 1; w++) {
                set(g, x + w, y);
                set(g, x, y + w);
            }
            set(g, x, y); // the tip stays one pixel wide
        }
        String[] out = new String[12];
        for (int y = 0; y < 12; y++) out[y] = new String(g[y]);
        return out;
    }

    static void set(char[][] g, int x, int y) {
        if (x >= 0 && x < 12 && y >= 0 && y < 12) g[y][x] = '#';
    }

    static void generateMolds(File blockDir, File itemDir) throws IOException {
        File moldDir = new File(itemDir, "mold");
        moldDir.mkdirs();
        save(moldTexture(grid(0)), new File(moldDir, "generic.png"));
        for (var e : CAVITIES.entrySet()) {
            save(moldTexture(e.getValue()), new File(moldDir, e.getKey() + ".png"));
        }

        Random random = new Random(42);
        save(sprite(NUGGET, 0xD9D4C7), new File(itemDir, "refractory_clay_ball.png"));
        save(shapingTable("top", random), new File(blockDir, "shaping_table_top.png"));
        save(shapingTable("side", random), new File(blockDir, "shaping_table_side.png"));
        save(shapingTable("bottom", random), new File(blockDir, "shaping_table_bottom.png"));
        System.out.println("Generated mold textures");
    }

    /** Grayscale clay slab with the cavity sunk into it; the game tints it per mold material. */
    static BufferedImage moldTexture(String[] cavity) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 1; y < 15; y++) {
            for (int x = 1; x < 15; x++) {
                int gray;
                if (x == 1 || y == 1) gray = 0xF0;           // lit top/left edge
                else if (x == 14 || y == 14) gray = 0x8C;    // shadowed bottom/right edge
                else gray = 0xD6;
                int cx = x - 2, cy = y - 2;
                if (cx >= 0 && cx < 12 && cy >= 0 && cy < 12 && cavity[cy].charAt(cx) == '#') {
                    // Inside the cavity: dark, a bit darker where the wall above casts a shadow.
                    boolean wallAbove = cy == 0 || cavity[cy - 1].charAt(cx) != '#';
                    gray = wallAbove ? 0x5A : 0x74;
                }
                img.setRGB(x, y, opaque((gray << 16) | (gray << 8) | gray));
            }
        }
        return img;
    }

    static BufferedImage shapingTable(String face, Random random) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                // Planks: brown with darker lines between boards.
                int color = shade(0x9C7A4B, (random.nextFloat() - 0.5F) * 0.12F + (y % 4 == 3 ? -0.25F : 0));
                if (face.equals("top") && x >= 2 && x < 14 && y >= 2 && y < 14) {
                    color = shade(0xA4A8B8, (random.nextFloat() - 0.5F) * 0.1F); // clay slab on top
                    if (x == 2 || y == 2) color = shade(0xA4A8B8, 0.2F);
                    if (x == 13 || y == 13) color = shade(0xA4A8B8, -0.25F);
                }
                if (face.equals("side") && y < 3) {
                    color = shade(0xA4A8B8, y == 0 ? 0.15F : -0.1F); // clay visible at the top edge
                }
                if (face.equals("side") && (x == 0 || x == 15)) {
                    color = shade(0x6B5232, 0); // dark corner posts
                }
                img.setRGB(x, y, opaque(color));
            }
        }
        return img;
    }

    // ---- furnace (phase 4) ----

    static final String[] DUST = {
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "........h.......",
            ".....h.mm..h....",
            "....mmmmmmm.....",
            "...hmmmmmmmmh...",
            "..mmmmmmmmmmmm..",
            "..smmmmmmmmmms..",
            "...sssssssssss..",
            "................",
            "................",
            "................",
    };

    static final int BRICK = 0xB4683E;
    static final int MORTAR = 0xCDBFAE;

    static void generateFurnace(File blockDir, File itemDir) throws IOException {
        Random random = new Random(7);
        save(bricks(random, false), new File(blockDir, "furnace_bricks.png"));
        save(bricks(random, true), new File(blockDir, "cracked_furnace_bricks.png"));
        save(bricks(random, false), new File(blockDir, "furnace_controller_side.png"));
        save(bricks(random, false), new File(blockDir, "furnace_controller_top.png"));
        save(bricks(random, false), new File(blockDir, "firebox_side.png"));
        save(bricks(random, false), new File(blockDir, "firebox_top.png"));

        // Controller front: bricks with a glass window to look inside.
        BufferedImage controller = bricks(random, false);
        for (int y = 4; y < 11; y++) {
            for (int x = 3; x < 13; x++) {
                boolean frame = x == 3 || x == 12 || y == 4 || y == 10;
                controller.setRGB(x, y, opaque(frame ? 0x4A3A2E : shade(0x9FD6E8, (x + y) % 5 == 0 ? 0.4F : 0)));
            }
        }
        save(controller, new File(blockDir, "furnace_controller_front.png"));

        // Firebox front: an arched opening, dark when cold, fire when lit.
        save(firebox(random, false), new File(blockDir, "firebox_front.png"));
        save(firebox(random, true), new File(blockDir, "firebox_front_on.png"));

        save(sprite(RAW, 0xA88E78), new File(itemDir, "furnace_clay.png"));
        save(sprite(INGOT, BRICK), new File(itemDir, "furnace_brick.png"));
        save(sprite(RAW, 0x3E3E44), new File(itemDir, "coke.png"));
        save(sprite(DUST, 0xFF6A1A), new File(itemDir, "brasanium_dust.png"));
        System.out.println("Generated furnace textures");
    }

    /** Brick wall: rows 4 pixels tall, bricks 8 wide, joints shifted every other row. */
    static BufferedImage bricks(Random random, boolean cracked) {
        return bricks(random, cracked, BRICK, MORTAR);
    }

    static BufferedImage bricks(Random random, boolean cracked, int brickColor, int mortarColor) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            int row = y / 4;
            for (int x = 0; x < 16; x++) {
                boolean mortar = y % 4 == 3 || (x + (row % 2) * 4) % 8 == 7;
                // Each brick gets its own tone; light on its top edge, shadow on its bottom.
                float brickTone = (hash(row, (x + (row % 2) * 4) / 8, brickColor) - 0.5F) * 0.16F;
                float edge = y % 4 == 0 ? 0.1F : y % 4 == 2 ? -0.08F : 0;
                int color = mortar ? shade(mortarColor, (random.nextFloat() - 0.5F) * 0.1F - (y % 4 == 3 ? 0.06F : 0))
                        : hueShade(brickColor, brickTone + edge + (random.nextFloat() - 0.5F) * 0.12F);
                img.setRGB(x, y, opaque(color));
            }
        }
        if (cracked) {
            int[][] crack = {{3, 1}, {4, 2}, {4, 3}, {5, 4}, {6, 5}, {6, 6}, {7, 7}, {9, 8}, {10, 9}, {10, 10}, {11, 11}, {12, 12}, {11, 13}, {5, 9}, {4, 10}, {3, 11}};
            for (int[] p : crack) img.setRGB(p[0], p[1], opaque(0x2A1A12));
        }
        return img;
    }

    static BufferedImage firebox(Random random, boolean lit) {
        BufferedImage img = bricks(random, false);
        for (int y = 6; y < 16; y++) {
            for (int x = 3; x < 13; x++) {
                boolean arch = (y == 6 && (x < 5 || x > 10)) || (y == 7 && (x < 4 || x > 11));
                if (arch) continue;
                boolean edge = x == 3 || x == 12 || y == 6 || (y == 7 && (x == 4 || x == 11));
                int color;
                if (edge) color = 0x3A2A20;
                else if (!lit) color = shade(0x1A1412, (random.nextFloat() - 0.5F) * 0.2F);
                else {
                    float heat = (y - 7) / 8F; // hotter at the bottom
                    int base = random.nextFloat() < heat * 0.7F ? 0xFFD040 : 0xFF6A10;
                    color = shade(base, (random.nextFloat() - 0.5F) * 0.2F);
                }
                img.setRGB(x, y, opaque(color));
            }
        }
        return img;
    }

    // ---- casting (phase 5) and the manual ----

    static final String[] TONGS = {
            "................",
            "..oo........oo..",
            "..ohs......sho..",
            "...oms....smo...",
            "....oms..smo....",
            ".....omssmo.....",
            "......ohho......",
            "......omso......",
            ".....oms.so.....",
            "....oms...so....",
            "...oms.....so...",
            "..oms.......so..",
            "..oo.........o..",
            "................",
            "................",
            "................",
    };
    static final String[] BOOK = {
            "................",
            "..ooooooooooo...",
            "..ohhhhhhhhhmo..",
            "..ohmmmmmmmmmo..",
            "..ohmmsssssmmo..",
            "..ohmmmmmmmmmo..",
            "..ohmmsssssmmo..",
            "..ohmmmmmmmmmo..",
            "..ohmmmmmmmmmo..",
            "..ohmmmmmmmmmo..",
            "..ohmmmmmmmmmo..",
            "..ohmmmmmmmmmo..",
            "..ossssssssssso.",
            "..oooooooooooooo",
            "................",
            "................",
    };

    static void generateCasting(File blockDir, File itemDir) throws IOException {
        Random random = new Random(11);
        // Faucet: worn copper.
        BufferedImage faucet = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                faucet.setRGB(x, y, opaque(shade(0xC87850, (random.nextFloat() - 0.5F) * 0.2F + (y < 2 ? 0.2F : 0))));
            }
        }
        save(faucet, new File(blockDir, "faucet.png"));
        // Placed molds: side and inside, in the ceramic and refractory colors.
        for (Object[] kind : new Object[][]{{"ceramic", 0xC2703F}, {"refractory", 0xE7D8B5}}) {
            int color = (int) kind[1];
            BufferedImage side = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            BufferedImage inside = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    side.setRGB(x, y, opaque(shade(color, (random.nextFloat() - 0.5F) * 0.12F)));
                    inside.setRGB(x, y, opaque(shade(color, -0.3F + (random.nextFloat() - 0.5F) * 0.1F)));
                }
            }
            save(side, new File(blockDir, kind[0] + "_mold_side.png"));
            save(inside, new File(blockDir, kind[0] + "_mold_inside.png"));
        }
        save(sprite(TONGS, 0x9A9AA0), new File(itemDir, "tongs.png"));
        save(sprite(BOOK, 0x8A4A2A), new File(itemDir, "guide_book.png"));

        // Pieces: the cavity drawings filled with metal (grayscale, tinted in game).
        File pieceDir = new File(itemDir, "piece");
        pieceDir.mkdirs();
        save(pieceTexture(grid(3, "....####....", "...######...", "..########..", "..########..", "...######...", "....####....")),
                new File(pieceDir, "generic.png"));
        for (var e : CAVITIES.entrySet()) {
            save(pieceTexture(e.getValue()), new File(pieceDir, e.getKey() + ".png"));
        }
        System.out.println("Generated casting textures");
    }

    /** The shape itself (where the mold has its cavity), with light on top and shade below. */
    static BufferedImage pieceTexture(String[] cavity) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int cy = 0; cy < 12; cy++) {
            for (int cx = 0; cx < 12; cx++) {
                if (cavity[cy].charAt(cx) != '#') continue;
                boolean top = cy == 0 || cavity[cy - 1].charAt(cx) != '#';
                boolean bottom = cy == 11 || cavity[cy + 1].charAt(cx) != '#';
                int gray = top ? 0xFF : bottom ? 0x9A : 0xD8;
                img.setRGB(cx + 2, cy + 2, opaque((gray << 16) | (gray << 8) | gray));
            }
        }
        return img;
    }

    // ---- phases 6 to 8: bellows, coal dust, wall bricks ----

    static void generateLaterPhases(File blockDir, File itemDir) throws IOException {
        Random random = new Random(21);
        // Walls: {name, brick color, mortar color}
        Object[][] walls = {
                {"cracked_bricks", 0x96503E, 0x9C8C80},
                {"refractory_bricks", 0xD8CBB0, 0x9E9484},
                {"cracked_refractory_bricks", 0xD8CBB0, 0x9E9484},
                {"nether_basalt_bricks", 0x4A4650, 0x2A262E},
                {"cracked_nether_basalt_bricks", 0x4A4650, 0x2A262E},
                {"astral_bricks", 0x8FC8E0, 0xE8F4FA},
                {"cracked_astral_bricks", 0x8FC8E0, 0xE8F4FA},
        };
        for (Object[] w : walls) {
            String name = (String) w[0];
            save(bricks(random, name.startsWith("cracked"), (int) w[1], (int) w[2]), new File(blockDir, name + ".png"));
        }
        save(sprite(INGOT, 0xD8CBB0), new File(itemDir, "refractory_brick.png"));
        save(sprite(INGOT, 0x8FC8E0), new File(itemDir, "astral_brick.png"));
        save(sprite(DUST, 0x333338), new File(itemDir, "coal_dust.png"));

        // (All bellows use the medieval model and the blower_* textures generated below.)

        // Heating slab: refractory brick sides; the top is an iron grate over glowing embers.
        save(bricks(random, false, 0xD8CBB0, 0xA89880), new File(blockDir, "heating_slab_side.png"));
        BufferedImage slabTop = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        long emberSeed = random.nextLong();
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                boolean frame = x == 0 || y == 0 || x == 15 || y == 15;
                boolean bar = x % 3 == 1;
                int ember = mix(0x7A1E08, 0xFFB030, noise(x, y, 4, emberSeed));
                int c = frame ? hueShade(0xD8CBB0, x == 0 || y == 0 ? 0.15F : -0.25F)
                        : bar ? hueShade(0x4A4A50, y % 4 == 0 ? 0.2F : 0F) : ember;
                slabTop.setRGB(x, y, opaque(c));
            }
        }
        save(slabTop, new File(blockDir, "heating_slab_top.png"));

        // Medieval blower (BlowerRenderer): dark oak boards, a pleated red-brown leather bag, black iron.
        long woodSeed = random.nextLong();
        BufferedImage blowerWood = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        BufferedImage blowerLeather = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        BufferedImage blowerIron = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                // Wood: long grain along x, a darker line between two planks, worn lighter edges.
                float grain = (noise(x / 4, y * 3, 4, woodSeed) - 0.5F) * 0.25F + (y == 7 ? -0.3F : 0) + (y == 0 || y == 15 ? 0.1F : 0);
                blowerWood.setRGB(x, y, opaque(hueShade(0x5C3A20, grain + (random.nextFloat() - 0.5F) * 0.06F)));
                // Leather: folds every 3 pixels (light crest, dark crease) and a row of stitches at the top and bottom.
                int fold = x % 3;
                float l = fold == 0 ? 0.18F : fold == 2 ? -0.25F : 0F;
                boolean stitch = (y == 1 || y == 14) && x % 2 == 0;
                blowerLeather.setRGB(x, y, opaque(stitch ? 0xD8C8A0 : hueShade(0x7A3420, l + (random.nextFloat() - 0.5F) * 0.08F)));
                // Iron: blackened, hammered.
                blowerIron.setRGB(x, y, opaque(hueShade(0x3A3C42, (noise(x, y, 4, woodSeed + 7) - 0.5F) * 0.3F + ((x + y) % 7 == 0 ? 0.15F : 0F))));
            }
        }
        save(blowerWood, new File(blockDir, "blower_wood.png"));
        save(blowerLeather, new File(blockDir, "blower_leather.png"));
        save(blowerIron, new File(blockDir, "blower_iron.png"));
        System.out.println("Generated phase 6-8 textures");
    }
    // ---- forging, tools, weapons and armor (phases 9 to 12) ----

    static final int WOOD = 0x7A5A34, LEATHER_GRIP = 0x5A3A22;

    static void generateForging(File blockDir, File itemDir) throws IOException {
        Random random = new Random(33);
        // Forging anvil: dark iron.
        BufferedImage anvil = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        BufferedImage anvilTop = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                anvil.setRGB(x, y, opaque(shade(0x4A4A50, (random.nextFloat() - 0.5F) * 0.15F)));
                anvilTop.setRGB(x, y, opaque(shade(0x5C5C64, (random.nextFloat() - 0.5F) * 0.1F + (y == 4 || y == 11 ? -0.3F : 0.1F))));
            }
        }
        save(anvil, new File(blockDir, "forging_anvil.png"));
        save(anvilTop, new File(blockDir, "forging_anvil_top.png"));
        // Metalworking Table: a dark iron top with a 4x4 grid of copper lines, iron-banded wooden sides.
        BufferedImage mwTop = storageBlock(0x4E5058, random);
        for (int i = 2; i < 14; i++) {
            for (int line = 2; line <= 14; line += 3) {
                mwTop.setRGB(i, line == 14 ? 13 : line, opaque(0xB06A3A));
                mwTop.setRGB(line == 14 ? 13 : line, i, opaque(0xB06A3A));
            }
        }
        BufferedImage mwSide = shapingTable("bottom", random);
        for (int x = 0; x < 16; x++) {
            for (int y : new int[]{0, 1, 14, 15}) mwSide.setRGB(x, y, opaque(hueShade(0x5A5C64, y < 2 ? 0.1F : -0.2F)));
        }
        for (int[] r : new int[][]{{2, 0}, {13, 0}, {2, 14}, {13, 14}}) mwSide.setRGB(r[0], r[1], opaque(0xC8CCD4));
        // Tools hanging on the side: a hammer and tongs.
        for (int y = 4; y < 12; y++) mwSide.setRGB(5, y, opaque(WOOD));
        for (int x = 3; x < 8; x++) { mwSide.setRGB(x, 4, opaque(0x8A8C94)); mwSide.setRGB(x, 5, opaque(0x6A6C74)); }
        for (int i = 0; i < 7; i++) { mwSide.setRGB(9 + i / 2, 4 + i, opaque(0xB06A3A)); mwSide.setRGB(12 - i / 2, 4 + i, opaque(0x8A4A2A)); }
        save(mwTop, new File(blockDir, "metalworking_table_top.png"));
        save(mwSide, new File(blockDir, "metalworking_table_side.png"));
        save(shapingTable("bottom", random), new File(blockDir, "metalworking_table_bottom.png"));
        // Smithing bench: planks with tools lying on top.
        save(shapingTable("bottom", random), new File(blockDir, "smithing_bench_bottom.png"));
        save(shapingTable("side", random), new File(blockDir, "smithing_bench_side.png"));
        BufferedImage benchTop = shapingTable("bottom", random);
        for (int i = 3; i < 13; i++) benchTop.setRGB(i, 5, opaque(0x6A6A70));
        for (int i = 4; i < 12; i++) benchTop.setRGB(4 + (i - 4) / 2, i, opaque(0x5A3A22));
        for (int x = 9; x < 13; x++) for (int y = 9; y < 11; y++) benchTop.setRGB(x, y, opaque(0x8A8A90));
        save(benchTop, new File(blockDir, "smithing_bench_top.png"));

        File forged = new File(itemDir, "forged");
        forged.mkdirs();
        // Texture of the 3D item models (tools/GenerateModels.java): wood rows 0-3, leather 4-7,
        // grayscale metal 8-13 (tinted with the metal color in game), glowing hot metal 14-15.
        BufferedImage parts = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        long grain = random.nextLong();
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c;
                if (y < 4) c = hueShade(WOOD, (noise(x, y * 4, 4, grain) - 0.5F) * 0.3F + (x % 5 == 0 ? -0.12F : 0));
                else if (y < 8) c = hueShade(LEATHER_GRIP, (x + y) % 3 == 0 ? -0.3F : 0.05F);       // wrapped strap
                else if (y < 14) c = hueShade(0xC8C8C8, (11 - y) * 0.06F + (noise(x, y, 4, grain) - 0.5F) * 0.1F + (x == 3 && y == 9 ? 0.4F : 0));
                else c = mix(0xFF6A10, 0xFFE070, noise(x, y, 4, grain));
                parts.setRGB(x, y, opaque(c));
            }
        }
        save(parts, new File(forged, "parts.png"));
        // Basic hammer (copper head) in real colors.
        BufferedImage hammer = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        drawLine(hammer, 3, 13, 9, 7, WOOD);
        stamp(hammer, HEADS.get("smith_hammer"), 0xE77C56);
        save(hammer, new File(itemDir, "smith_hammer.png"));

        for (var e : HEADS.entrySet()) {
            String id = e.getKey();
            BufferedImage handle = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            BufferedImage head = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            switch (HANDLES.getOrDefault(id, "stick")) {
                case "stick" -> drawLine(handle, 3, 13, 9, 7, WOOD);
                case "long" -> drawLine(handle, 1, 14, 11, 4, WOOD);
                case "grip" -> drawLine(handle, 2, 13, 5, 10, LEATHER_GRIP);
                default -> { }
            }
            stamp(head, e.getValue(), 0xD8D8D8);
            save(handle, new File(forged, id + "_handle.png"));
            save(head, new File(forged, id + "_head.png"));
        }
        for (var e : ARMOR.entrySet()) {
            BufferedImage icon = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            stamp(icon, e.getValue(), 0xD8D8D8);
            save(icon, new File(forged, e.getKey() + ".png"));
        }

        // Worn armor: 64x32 grayscale (tinted with the metal color in game).
        File humanoid = new File(itemDir.getParentFile(), "entity/equipment/humanoid");
        File leggings = new File(itemDir.getParentFile(), "entity/equipment/humanoid_leggings");
        humanoid.mkdirs();
        leggings.mkdirs();
        save(armorTexture(random), new File(humanoid, "forged.png"));
        save(armorTexture(random), new File(leggings, "forged.png"));
        System.out.println("Generated forging textures");
    }

    static BufferedImage armorTexture(Random random) {
        BufferedImage img = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                int gray = 0xC8 + Math.round((random.nextFloat() - 0.5F) * 20) - (x % 4 == 0 || y % 4 == 0 ? 0x30 : 0);
                img.setRGB(x, y, opaque((gray << 16) | (gray << 8) | gray));
            }
        }
        return img;
    }

    /** Draws a 1-pixel line with a darker pixel under it for depth. */
    static void drawLine(BufferedImage img, int x0, int y0, int x1, int y1, int color) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= steps; i++) {
            int x = x0 + Math.round((x1 - x0) * i / (float) steps);
            int y = y0 + Math.round((y1 - y0) * i / (float) steps);
            img.setRGB(x, y, opaque(color));
            if (y + 1 < 16) img.setRGB(x, y + 1, opaque(shade(color, -0.4F)));
        }
    }

    /** Copies a template (o = outline, h = light, m = mid, s = shade) onto an image in a color. */
    static void stamp(BufferedImage img, String[] template, int color) {
        BufferedImage sprite = sprite(template, color);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int p = sprite.getRGB(x, y);
                if ((p >>> 24) != 0) img.setRGB(x, y, p);
            }
        }
    }

    static final java.util.Map<String, String> HANDLES = java.util.Map.ofEntries(
            java.util.Map.entry("tongs", "none"),
            java.util.Map.entry("longsword", "grip"), java.util.Map.entry("katana", "grip"), java.util.Map.entry("rapier", "grip"),
            java.util.Map.entry("greatsword", "grip"), java.util.Map.entry("dagger", "grip"), java.util.Map.entry("stiletto", "grip"),
            java.util.Map.entry("throwing_knife", "none"),
            java.util.Map.entry("pike", "long"), java.util.Map.entry("halberd", "long"), java.util.Map.entry("glaive", "long"),
            java.util.Map.entry("warhammer", "long"), java.util.Map.entry("war_axe", "long"));

    static final java.util.Map<String, String[]> HEADS = new java.util.LinkedHashMap<>();
    static final java.util.Map<String, String[]> ARMOR = new java.util.LinkedHashMap<>();
    static {
        HEADS.put("pickaxe", rows(1, "...ooooooo......", "..ohhhhhhmo.....", ".ohmmo...omo....", ".oms.......omo..", "..o..........o.."));
        HEADS.put("axe", rows(1, ".......ooo......", "......ohhmo.....", ".....ohmmmo.....", ".....ommmso.....", "......osso......"));
        HEADS.put("shovel", rows(1, "..........ooo...", ".........ohhmo..", ".........ommmo..", "..........osso.."));
        HEADS.put("hoe", rows(2, ".......ooooo....", "......ohhhmmo...", "......oso..oo..."));
        HEADS.put("smith_hammer", rows(2, ".......oooooo...", "......ohhhhmmo..", "......ommmmsso..", ".......oooooo..."));
        HEADS.put("tongs", rows(1, "..oo........oo..", "..ohs......sho..", "...oms....smo...", "....oms..smo....", ".....omssmo.....",
                "......ohho......", "......omso......", ".....oms.so.....", "....oms...so....", "...oms.....so...", "..oms.......so..", "..oo.........o.."));
        HEADS.put("longsword", diagonalBlade(6, 2, 13, true));
        HEADS.put("katana", diagonalBlade(6, 1, 13, true));
        HEADS.put("rapier", diagonalBlade(6, 1, 14, true));
        HEADS.put("greatsword", diagonalBlade(6, 2, 14, true));
        HEADS.put("dagger", diagonalBlade(5, 1, 10, true));
        HEADS.put("stiletto", diagonalBlade(5, 1, 9, false));
        HEADS.put("throwing_knife", diagonalBlade(4, 1, 10, false));
        HEADS.put("pike", rows(0, "..............oo", ".............ohm", "............ohmo", "............omo."));
        HEADS.put("halberd", rows(1, "..........o.....", ".........ohoo...", "........ohmmmo..", "........ommmso..", ".........ooso...", "..........o....."));
        HEADS.put("glaive", rows(0, "..............o.", ".............oho", "............ohmo", "...........ohmo.", "..........omso.."));
        HEADS.put("flanged_mace", rows(3, "........o.o.o...", ".......ohhmmo...", "......ohmmmmso..", ".......ommmso...", "........o.o.o..."));
        HEADS.put("warhammer", rows(2, "........oooooo..", ".......ohhhhmmo.", ".......ommmmsso.", "........oooooo.."));
        HEADS.put("war_axe", rows(1, "........o...o...", ".......ohoooho..", "......ohmmmmmo..", "......ommmmmso..", ".......osooso...", "........o...o..."));
        ARMOR.put("helmet", rows(3, "....oooooooo....", "...ohhhhhhmmo...", "..ohmmmmmmmmso..", "..omo......omo..", "..oso......oso..", "..oo........oo.."));
        ARMOR.put("chestplate", rows(1, "..ooo......ooo..", ".ohho......ohmo.", ".ohmooooooooomo.", ".ommmhhhhhmmmso.", "..ommmmmmmmmso..",
                "..ommmmmmmmmso..", "..ommmmmmmmmso..", "..ommmmmmmmmso..", "..osssssssssso..", "..oooooooooooo.."));
        ARMOR.put("leggings", rows(2, "...oooooooooo...", "...ohhhhhhhmo...", "...ommmmmmmso...", "...ommo..omso...", "...ommo..omso...",
                "...ommo..omso...", "...osso..osso...", "...oooo..oooo..."));
        ARMOR.put("boots", rows(7, "...ooo....ooo...", "...ohmo...ohmo..", "...ommo...ommo..", "..ommmo..ommmo..", "..ossso..ossso..", "..ooooo..ooooo.."));
        // Gear (flat icons tinted with the metal): heater shield, horse barding, horseshoe.
        ARMOR.put("shield", rows(1, "...oooooooooo...", "..ohhhhhhhhmmo..", "..ohmmmmmmmmso..", "..ohmmmhhmmmso..", "..ohmmhmmsmmso..",
                "..ohmmmssmmmso..", "..ohmmmmmmmmso..", "..ommmmmmmmmso..", "...ommmmmmmso...", "...ommmmmmmso...", "....ommmmmso....",
                ".....ommmso.....", "......osso......", ".......oo......."));
        ARMOR.put("horse_armor", rows(1, "..........oo....", ".........ohmo...", "........ohhmmo..", ".......ohmmmmso.", "......ohmmmmmso.",
                ".....ohmmmhmmmo.", "....ohmmmmmmso..", "...ohmmmmmmso...", "..ohmmmmmmso....", ".ohmmmmmmso.....", ".ommmmmmso......",
                ".osssssso.......", ".ooooooo........"));
        ARMOR.put("horseshoes", rows(2, "...oooo..oooo...", "..ohhmo..ohmso..", "..ohmo....omso..", ".ohmo......omso.", ".ohmo......omso.",
                ".ohmo......omso.", ".ohmo......omso.", ".ohmmo....omsso.", "..ohmmooooomso..", "...ommmmmmmso...", "....ossssssso...",
                ".....oooooooo..."));
    }

    static String[] rows(int top, String... lines) {
        String[] g = new String[16];
        java.util.Arrays.fill(g, "................");
        System.arraycopy(lines, 0, g, top, lines.length);
        return g;
    }

    /** A blade going up-right from (start, 15 - start), with an optional crossguard. */
    static String[] diagonalBlade(int start, int width, int end, boolean guard) {
        char[][] g = new char[16][16];
        for (char[] r : g) java.util.Arrays.fill(r, '.');
        for (int x = start; x <= end; x++) {
            int y = 15 - x;
            for (int w = 0; w <= width; w++) {
                if (y + w < 16) g[y + w][x] = w == 0 ? 'h' : w == width ? 's' : 'm';
            }
        }
        if (guard) {
            for (int i = -2; i <= 2; i++) {
                int gx = start - 1 + i, gy = 15 - start + i;
                if (gx >= 0 && gx < 16 && gy >= 0 && gy < 16) g[gy][gx] = 'o';
            }
        }
        String[] out = new String[16];
        for (int y = 0; y < 16; y++) out[y] = new String(g[y]);
        return out;
    }

    // ---- molten metal (grayscale, tinted in game) ----

    /**
     * Writes molten_metal_still.png (16x16 frames) and molten_metal_flow.png (32x32 frames),
     * each a vertical strip of animation frames, plus the .mcmeta files that make them animate.
     * The pattern is built from sine waves whose periods divide the tile size, so it tiles
     * seamlessly and the last frame loops back to the first.
     */
    static void generateMoltenMetal(File blockDir) throws IOException {
        save(moltenStrip(16, 32, 0), new File(blockDir, "molten_metal_still.png"));
        writeText(new File(blockDir, "molten_metal_still.png.mcmeta"), animation(3));
        save(moltenStrip(32, 16, 1), new File(blockDir, "molten_metal_flow.png"));
        writeText(new File(blockDir, "molten_metal_flow.png.mcmeta"), animation(2));
    }

    /** frametime = game ticks each frame stays on screen (20 ticks = 1 second). */
    static String animation(int frametime) {
        return """
                {
                  "animation": {
                    "frametime": %d
                  }
                }
                """.formatted(frametime);
    }

    /** @param scroll 0 = churning in place, 1 = also scrolls down one tile per loop (flowing). */
    static BufferedImage moltenStrip(int size, int frames, int scroll) {
        BufferedImage img = new BufferedImage(size, size * frames, BufferedImage.TYPE_INT_ARGB);
        for (int f = 0; f < frames; f++) {
            double t = (double) f / frames; // 0..1 over the whole loop
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    double u = (double) x / size;
                    double v = (double) y / size - t * scroll;
                    double n = Math.sin(2 * Math.PI * (u + t))
                            + Math.sin(2 * Math.PI * (2 * v - t))
                            + 0.6 * Math.sin(2 * Math.PI * (u + 2 * v + 2 * t))
                            + 0.4 * Math.sin(2 * Math.PI * (3 * u - v - t));
                    // n is about -3..3; map to brightness 0.55 (cooler crust) .. 1.0 (hottest)
                    double brightness = 0.775 + 0.075 * n;
                    int gray = (int) Math.round(255 * Math.max(0.5, Math.min(1.0, brightness)));
                    img.setRGB(x, f * size + y, opaque((gray << 16) | (gray << 8) | gray));
                }
            }
        }
        return img;
    }

    static void writeText(File file, String text) throws IOException {
        java.nio.file.Files.writeString(file.toPath(), text);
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

    /**
     * Textures made outside this generator (art/textures/block/*.png, e.g. drawn with ChatGPT/Codex and
     * converted to 16x16) replace the generated ones with the same name. Done before the book
     * illustrations so they use the final textures.
     */
    /** Chimney top (a sooty hole in the furnace bricks) and the worn forged horse armor. Runs after the art overrides. */
    static void generateMechanics(File blockDir, File itemDir) throws IOException {
        BufferedImage bricks = javax.imageio.ImageIO.read(new File(blockDir, "furnace_bricks.png"));
        int size = bricks.getWidth();
        BufferedImage top = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        int edge = size * 3 / 16;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int c = bricks.getRGB(x, y) & 0xFFFFFF;
                int d = Math.min(Math.min(x - edge, size - 1 - edge - x), Math.min(y - edge, size - 1 - edge - y));
                if (d >= 0) c = mix(0x14100E, 0x3A2A22, Math.max(0F, 1F - d / (size / 8F)) * 0.6F); // soot, lighter at the rim
                top.setRGB(x, y, opaque(c));
            }
        }
        save(top, new File(blockDir, "chimney_top.png"));

        // Horse armor worn on the horse: our own plate pattern (grayscale, tinted in game), cut to the shape
        // of the vanilla horse armor when the Minecraft jar is found (so it covers the same parts of the horse).
        BufferedImage mask = null;
        File jar = new File(System.getProperty("user.home"), ".gradle/caches/fabric-loom/26.3/minecraft-client.jar");
        if (jar.exists()) {
            try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(jar)) {
                var entry = zip.getEntry("assets/minecraft/textures/entity/equipment/horse_body/iron.png");
                if (entry != null) mask = javax.imageio.ImageIO.read(zip.getInputStream(entry));
            }
        }
        int w = mask == null ? 64 : mask.getWidth(), h = mask == null ? 64 : mask.getHeight();
        BufferedImage horse = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Random random = new Random(42);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (mask != null && (mask.getRGB(x, y) >>> 24) == 0) continue;
                int gray = 0xC8 + Math.round((random.nextFloat() - 0.5F) * 20) - (x % 4 == 0 || y % 4 == 0 ? 0x30 : 0);
                horse.setRGB(x, y, opaque((gray << 16) | (gray << 8) | gray));
            }
        }
        File horseDir = new File(itemDir.getParentFile(), "entity/equipment/horse_body");
        horseDir.mkdirs();
        save(horse, new File(horseDir, "forged.png"));
        System.out.println("Generated mechanics textures");
    }

    static void applyArtOverrides(File blockDir) throws IOException {
        File art = new File("art/textures/block");
        File[] files = art.listFiles((dir, name) -> name.endsWith(".png"));
        if (files == null) return;
        for (File file : files) {
            java.nio.file.Files.copy(file.toPath(), new File(blockDir, file.getName()).toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        System.out.println("Applied " + files.length + " textures from art/textures/block");
    }

    // ---- illustrations for the Smith's Manual (book "engravings") ----

    /** An axis-aligned box in block units with a texture for its top, south (+z) and east (+x) faces. */
    record Box(double x0, double y0, double z0, double x1, double y1, double z1,
               BufferedImage top, BufferedImage south, BufferedImage east) {}

    /**
     * Draws boxes in isometric view (2:1), in painter order (back to front, bottom to top).
     * Each visible face maps its 16x16 texture with simple shading: top light, south medium, east dark.
     * u = half the width of a block on screen, in pixels.
     */
    static BufferedImage isometric(java.util.List<Box> boxes, int u) {
        int size = 400;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        double ox = size / 2.0, oy = size / 3.0;
        java.util.List<Box> sorted = new java.util.ArrayList<>(boxes);
        sorted.sort(java.util.Comparator.comparingDouble((Box b) -> b.x0() + b.z0()).thenComparingDouble(Box::y0));
        for (Box b : sorted) {
            double[] topO = project(b.x0(), b.y1(), b.z0(), u, ox, oy);
            face(img, topO, diff(project(b.x1(), b.y1(), b.z0(), u, ox, oy), topO), diff(project(b.x0(), b.y1(), b.z1(), u, ox, oy), topO), b.top(), 1.0F);
            double[] southO = project(b.x0(), b.y1(), b.z1(), u, ox, oy);
            face(img, southO, diff(project(b.x1(), b.y1(), b.z1(), u, ox, oy), southO), diff(project(b.x0(), b.y0(), b.z1(), u, ox, oy), southO), b.south(), 0.8F);
            double[] eastO = project(b.x1(), b.y1(), b.z1(), u, ox, oy);
            face(img, eastO, diff(project(b.x1(), b.y1(), b.z0(), u, ox, oy), eastO), diff(project(b.x1(), b.y0(), b.z1(), u, ox, oy), eastO), b.east(), 0.62F);
        }
        return outlineAndCrop(img);
    }

    static double[] project(double x, double y, double z, int u, double ox, double oy) {
        return new double[]{ox + (x - z) * u, oy + (x + z) * u / 2.0 - y * u};
    }

    static double[] diff(double[] a, double[] b) {
        return new double[]{a[0] - b[0], a[1] - b[1]};
    }

    /** Fills the parallelogram origin + a*e1 + b*e2 (0 <= a, b < 1) with the texture, darkened by light. */
    static void face(BufferedImage img, double[] o, double[] e1, double[] e2, BufferedImage tex, float light) {
        double det = e1[0] * e2[1] - e1[1] * e2[0];
        if (Math.abs(det) < 1e-6) return;
        int minX = (int) Math.floor(Math.min(Math.min(o[0], o[0] + e1[0]), Math.min(o[0] + e2[0], o[0] + e1[0] + e2[0])));
        int maxX = (int) Math.ceil(Math.max(Math.max(o[0], o[0] + e1[0]), Math.max(o[0] + e2[0], o[0] + e1[0] + e2[0])));
        int minY = (int) Math.floor(Math.min(Math.min(o[1], o[1] + e1[1]), Math.min(o[1] + e2[1], o[1] + e1[1] + e2[1])));
        int maxY = (int) Math.ceil(Math.max(Math.max(o[1], o[1] + e1[1]), Math.max(o[1] + e2[1], o[1] + e1[1] + e2[1])));
        for (int py = Math.max(0, minY); py < Math.min(img.getHeight(), maxY); py++) {
            for (int px = Math.max(0, minX); px < Math.min(img.getWidth(), maxX); px++) {
                double dx = px + 0.5 - o[0], dy = py + 0.5 - o[1];
                double a = (dx * e2[1] - dy * e2[0]) / det;
                double b = (e1[0] * dy - e1[1] * dx) / det;
                if (a < 0 || a >= 1 || b < 0 || b >= 1) continue;
                int argb = tex.getRGB((int) (a * tex.getWidth()), (int) (b * tex.getHeight()));
                if ((argb >>> 24) == 0) continue;
                // Darken the edges of each face a little so blocks read as separate cubes.
                float edge = a < 0.04 || b < 0.04 || a > 0.96 || b > 0.96 ? 0.85F : 1F;
                img.setRGB(px, py, opaque(multiply(argb & 0xFFFFFF, light * edge)));
            }
        }
    }

    static int multiply(int rgb, float f) {
        int r = Math.min(255, Math.round(((rgb >> 16) & 0xFF) * f));
        int g = Math.min(255, Math.round(((rgb >> 8) & 0xFF) * f));
        int b = Math.min(255, Math.round((rgb & 0xFF) * f));
        return (r << 16) | (g << 8) | b;
    }

    /** Adds a dark ink outline around the drawing (like an engraving) and crops to its size plus a margin. */
    static BufferedImage outlineAndCrop(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int minX = w, minY = h, maxX = 0, maxY = 0;
        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                if ((img.getRGB(x, y) >>> 24) != 0) {
                    out.setRGB(x, y, img.getRGB(x, y));
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                } else if ((img.getRGB(x - 1, y) >>> 24) != 0 || (img.getRGB(x + 1, y) >>> 24) != 0
                        || (img.getRGB(x, y - 1) >>> 24) != 0 || (img.getRGB(x, y + 1) >>> 24) != 0) {
                    out.setRGB(x, y, 0xFF2A1E14);
                }
            }
        }
        minX -= 1;
        minY -= 1;
        maxX += 1;
        maxY += 1;
        return out.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    static Box cube(int x, int y, int z, BufferedImage top, BufferedImage south, BufferedImage east) {
        return new Box(x, y, z, x + 1, y + 1, z + 1, top, south, east);
    }

    static Box cube(int x, int y, int z, BufferedImage all) {
        return cube(x, y, z, all, all, all);
    }

    /** First 16x16 frame of an animated strip, multiplied by a color. */
    static BufferedImage tinted(BufferedImage strip, int color) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int p = strip.getRGB(x, y);
                int r = ((p >> 16) & 0xFF) * ((color >> 16) & 0xFF) / 255;
                int g = ((p >> 8) & 0xFF) * ((color >> 8) & 0xFF) / 255;
                int b = (p & 0xFF) * (color & 0xFF) / 255;
                img.setRGB(x, y, opaque((r << 16) | (g << 8) | b));
            }
        }
        return img;
    }

    /** A furnace: the bottom ring (with the firebox) at baseY, "rings" upper rings from bodyY; front (controller over firebox) at z = size - 1. */
    static void furnace(java.util.List<Box> boxes, int size, int baseY, int bodyY, int rings, java.util.Map<String, BufferedImage> t) {
        int mid = size / 2;
        for (int x = 0; x < size; x++) {
            for (int z = 0; z < size; z++) {
                boolean wall = x == 0 || z == 0 || x == size - 1 || z == size - 1;
                if (!wall) continue; // hollow inside, down to the ground
                boolean fire = x == mid && z == size - 1;
                boxes.add(fire ? cube(x, baseY, z, t.get("bricks"), t.get("firebox"), t.get("bricks")) : cube(x, baseY, z, t.get("bricks")));
                for (int r = 0; r < rings; r++) {
                    boolean controller = r == 0 && x == mid && z == size - 1;
                    boxes.add(controller ? cube(x, bodyY + r, z, t.get("bricks"), t.get("controller"), t.get("bricks"))
                            : cube(x, bodyY + r, z, t.get("bricks")));
                }
            }
        }
    }

    static void generateGuideArt(File blockDir) throws IOException {
        File out = new File(blockDir.getParentFile(), "gui/guide");
        out.mkdirs();
        java.util.Map<String, BufferedImage> t = new java.util.HashMap<>();
        t.put("bricks", ImageIO.read(new File(blockDir, "furnace_bricks.png")));
        t.put("controller", ImageIO.read(new File(blockDir, "furnace_controller_front.png")));
        t.put("firebox", ImageIO.read(new File(blockDir, "firebox_front_on.png")));
        BufferedImage molten = tinted(ImageIO.read(new File(blockDir, "molten_metal_still.png")), 0xFF9A40);
        BufferedImage moldSide = ImageIO.read(new File(blockDir, "ceramic_mold_side.png"));
        BufferedImage moldInside = ImageIO.read(new File(blockDir, "ceramic_mold_inside.png"));
        BufferedImage faucet = ImageIO.read(new File(blockDir, "faucet.png"));
        BufferedImage wood = ImageIO.read(new File(blockDir, "blower_wood.png"));
        BufferedImage leather = ImageIO.read(new File(blockDir, "blower_leather.png"));

        // 1. The finished 3x3 furnace: molten metal inside, faucet on the east wall pouring into a mold.
        java.util.List<Box> built = new java.util.ArrayList<>();
        furnace(built, 3, 0, 1, 1, t);
        built.add(new Box(1, 1, 1, 2, 1.7, 2, molten, molten, molten));
        built.add(new Box(3, 1.35, 1.3, 3.45, 1.65, 1.7, faucet, faucet, faucet));
        built.add(new Box(3.05, 0, 1.05, 3.95, 0.35, 1.95, moldInside, moldSide, moldSide));
        built.add(new Box(3.3, 0.35, 1.43, 3.42, 1.35, 1.57, molten, molten, molten));
        save(isometric(built, 12), new File(out, "furnace_built.png"));

        // 2. Exploded view: the base layer, and the body ring lifted above it.
        java.util.List<Box> layers = new java.util.ArrayList<>();
        furnace(layers, 3, 0, 2, 1, t);
        save(isometric(layers, 12), new File(out, "furnace_layers.png"));

        // 3. A 5x5 furnace with two rings and a bellows against the base.
        java.util.List<Box> big = new java.util.ArrayList<>();
        furnace(big, 5, 0, 1, 2, t);
        // The medieval bellows: two boards with the leather bag between them.
        big.add(new Box(5, 0, 2.15, 6.2, 0.15, 2.85, wood, wood, wood));
        big.add(new Box(5.1, 0.15, 2.2, 6.1, 0.4, 2.8, leather, leather, leather));
        big.add(new Box(5, 0.4, 2.15, 6.2, 0.55, 2.85, wood, wood, wood));
        save(isometric(big, 8), new File(out, "furnace_5x5.png"));

        // 3b. Where the heating slab goes: on top of a wall, a glowing piece on it, a red arrow pointing down.
        BufferedImage slabTop = ImageIO.read(new File(blockDir, "heating_slab_top.png"));
        BufferedImage slabSide = ImageIO.read(new File(blockDir, "heating_slab_side.png"));
        BufferedImage red = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) red.setRGB(x, y, opaque(hueShade(0xD03020, (8 - y) * 0.02F)));
        java.util.List<Box> slab = new java.util.ArrayList<>();
        furnace(slab, 3, 0, 1, 1, t);
        slab.add(new Box(0, 2, 2, 1, 2.5, 3, slabTop, slabSide, slabSide));                   // on the front-left wall
        slab.add(new Box(0.25, 2.5, 2.3, 0.75, 2.62, 2.7, molten, molten, molten));            // the hot piece
        slab.add(new Box(0.42, 3.15, 2.42, 0.58, 3.9, 2.58, red, red, red));                   // arrow shaft
        slab.add(new Box(0.3, 3.0, 2.3, 0.7, 3.15, 2.7, red, red, red));                       // arrow head
        slab.add(new Box(0.4, 2.85, 2.4, 0.6, 3.0, 2.6, red, red, red));
        save(isometric(slab, 12), new File(out, "furnace_slab.png"));

        // 4. The same 3x3 furnace with the wall of each level (1 to 5).
        String[] walls = {"furnace_bricks", null, "refractory_bricks", "nether_basalt_bricks", "astral_bricks"};
        for (int level = 1; level <= 5; level++) {
            String wall = walls[level - 1];
            // Level 2 uses the vanilla bricks, which are not in this project: draw look-alike red bricks.
            t.put("bricks", wall == null ? bricks(new Random(2), false, 0x96503C, 0xA8A090) : ImageIO.read(new File(blockDir, wall + ".png")));
            java.util.List<Box> boxes = new java.util.ArrayList<>();
            furnace(boxes, 3, 0, 1, 1, t);
            save(isometric(boxes, 12), new File(out, "furnace_level_" + level + ".png"));
        }
        System.out.println("Generated guide illustrations");
    }
}
