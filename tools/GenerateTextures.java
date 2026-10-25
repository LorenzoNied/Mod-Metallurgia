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
            // legendary ores (N = Nether, E = End)
            {"ignite", 0xFF4A10, "N"},
            {"glacite", 0x9FE8FF, "N"},
            {"umbrite", 0x2A1F3D, "E"},
            {"solarite", 0xFFE27A, "E"},
            {"fulgurite", 0xC8B8FF, "E"},
            {"abyssite", 0x1C4E8A, "E"},
            {"resolvite", 0xE8E8F0, "E"},
            {"couragite", 0xD4AF37, "N"},
            {"furorite", 0xB0102A, "N"},
            {"esperite", 0x7CFFC8, "E"},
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
            {"vaporite", 0xE07AE0, ""},
            {"eclipsite", 0x6A4A20, ""},
            {"tempestite", 0x5A7AE0, ""},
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
        generateAccessories(itemDir);
        generateGems(blockDir, itemDir);
        generateSkills(itemDir);
        generateGuideArt(blockDir);
        save(sprite(BUCKET_FLUID, 0xD8D8D8), new File(itemDir, "molten_bucket_fluid.png"));
        applyAllArt(blockDir.getParentFile());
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
        CAVITIES.put("arrowhead", grid(3, ".....##.....", "....####....", "...######...", "..########..", ".....##.....", ".....##....."));
        CAVITIES.put("wire", grid(2, "...######...", "..#......#..", "..#.####.#..", "..#.#..#.#..", "..#.#....#..", "..#.######..", "..#.........", "...#######.."));
        CAVITIES.put("rings", grid(3, "..##..##....", ".#..##..#...", ".#..##..##..", "..##..##..#.", "....##..##..", "......##...."));
        CAVITIES.put("bars", grid(1, ".#..#..#..#.", ".#..#..#..#.", "############", ".#..#..#..#.", ".#..#..#..#.", ".#..#..#..#.", "############", ".#..#..#..#.", ".#..#..#..#."));
        CAVITIES.put("chain_link", grid(3, "....####....", "...#....#...", "...#....#...", "...#....#...", "...#....#...", "....####...."));
        CAVITIES.put("lantern_frame", grid(2, ".....##.....", "...######...", "...#....#...", "...#....#...", "...#....#...", "...######...", "....####...."));
        CAVITIES.put("gate", grid(3, "#..........#", "############", "#..#....#..#", "#..#....#..#", "############", "#..........#"));
        CAVITIES.put("block", grid(1, "############", "############", "############", "############", "############", "############",
                "############", "############", "############", "############"));
        CAVITIES.put("scythe_blade", grid(2, "..########..", ".##......##.", "##.........#", "#...........", "#..........."));
        CAVITIES.put("trident_head", grid(2, "#...#...#...", "#...#...#...", "#...#...#...", "#########...", "....#.......", "....#......."));
        CAVITIES.put("flail_head", grid(3, "...######...", "..########..", "..########..", "..########..", "...######..."));
        CAVITIES.put("chakram", grid(2, "...######...", "..##....##..", ".##......##.", ".##......##.", "..##....##..", "...######..."));
        CAVITIES.put("claw_blades", grid(2, "#..#..#.....", "#..#..#.....", "#..#..#.....", "#########...", ".#######...."));
        CAVITIES.put("lance_head", grid(1, ".....##.....", "....####....", "....####....", "...######...", "...######...", "..########.."));
        CAVITIES.put("double_blade", grid(4, "############", "#####..#####", "############"));
        CAVITIES.put("accessory_core", grid(2, "....####....", "...#....#...", "....####....", "..########..", ".##########.", ".##########.", "..########..", "....####...."));
        CAVITIES.put("anchor_head", grid(0, ".....##.....", "....#..#....", ".....##.....", "...######...", ".....##.....", ".....##.....", ".....##.....", "#....##....#", "##...##...##", ".##########.", "..########.."));
        CAVITIES.put("thunder_hammer_head", grid(3, "############", "############", "############", "############", ".....##.....", ".....##....."));
        CAVITIES.put("throwing_axe_head", grid(2, "......####..", ".....######.", "....#######.", "....#######.", ".....#####..", "......##....", "......##...."));
        CAVITIES.put("bow_limb", grid(1, "........##..", ".......##...", "......##....", ".....##.....", "....##......", "...##.......", "...#........", "...#........"));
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
        // Fantasy pieces (simple previews; the final art can replace them).
        ARMOR.put("wings", rows(1, "oo..........oo..", "ohoo......oohho.", "ohmmoo..oommhmo.", ".ohmmmoommmmhmo.", ".ohmmmmmmmmmmo..",
                "..ohmmmmmmmmo...", "..ohmmmmmmmmso..", "...osmmmmmmso...", "...ommmmmmmmo...", "...ommmmmmmmo...", "...ossssssssso..", "...oooooooooo..."));
        ARMOR.put("crown", rows(4, ".o...o..o...o...", ".oh.oho.ho.oho..", ".ohmohmhohmohmo.", ".ohmmmmmmmmmmmo.", ".omhmmhmmhmmhmo.", ".ossssssssssso..", ".ooooooooooooo.."));
        ARMOR.put("halo", rows(3, "....oooooooo....", "..ooh......hoo..", ".oh..........mo.", ".om..........so.", "..ooss....ssoo..", "....oooooooo...."));
        ARMOR.put("horns", rows(2, ".o............o.", ".ho..........oh.", ".mho........ohm.", "..mho......ohm..", "..omhoooooohmo..", "...ommmmmmmmo...", "...osssssssso...", "...oooooooooo..."));
        ARMOR.put("scepter", rows(0, ".........ooo....", "........ohhmo...", "........ohmmo...", ".........osso...", "........omo.....", ".......omo......", "......omo.......",
                ".....omo........", "....omo.........", "...omo..........", "..omo...........", ".omo............", ".oo............."));
        // Fantasy weapons (flat previews).
        ARMOR.put("scythe", rows(0, ".....ooooooo....", "...oohhhmmmmo...", "..ohmmo...oo....", "..omo...........", ".oo.....o.......", ".......o........",
                "......o.........", ".....o..........", "....o...........", "...o............", "..o.............", ".o.............."));
        ARMOR.put("trident", rows(0, "..o...o...o.....", "..ho..ho..ho....", "..mo..mo..mo....", "..mhooommmo.....", "...ommmmmo......", "......om........",
                ".....om.........", "....om..........", "...om...........", "..om............", ".om.............", "om.............."));
        ARMOR.put("flail", rows(0, "..........ooo...", ".........ohmmo..", "........ohmmmso.", "........ommmmso.", ".........osss o.", "........o.ooo...",
                ".......o........", "......o.........", ".....oo.........", "....omo.........", "...omo..........", "..omo...........", ".oo............."));
        ARMOR.put("anchor", rows(0, "......oooo......", ".....ohmmso.....", ".....oo..oo.....", "......ohso......", "....oooooooo....", "....ohmmmmso....",
                "......omso......", "......omso......", "......omso......", "......omso......", "o.....omso.....o", "oo....omso....oo", "omo...omso...omo",
                ".omoooomsooooso.", "..ommmmmmmmmso..", "...oooooooooo..."));
        ARMOR.put("thunder_hammer", rows(0, "..oooooooooo....", ".ohhhhhhhhhmo...", ".ohmmmmmmmmso...", ".ohmmwwmmmmso...", ".ommmmmmmmsso...", ".osssssssssso...",
                "..oooomsooooo...", "......omso......", "......omso......", ".....oomsoo.....", "......omso......", "......omso......", "......omso......",
                ".....oomsoo.....", "......oooo......"));
        ARMOR.put("throwing_axe", rows(0, "........oooo....", ".......ohhmmo...", "......ohmmmmso..", "......ommmmmso..", ".....oomoommso..", "....omo..oomso..",
                "...omo.....oo...", "..omo...........", ".omo............", "omo.............", "oo.............."));
        ARMOR.put("chakram", rows(3, "....oooooooo....", "...ohhhhhhhmo...", "..ohmoooooomso..", "..omo......omo..", "..omo......omo..", "..osmoooooomso..",
                "...osssssssso...", "....oooooooo...."));
        ARMOR.put("claws", rows(1, "..o..o..o.......", "..ho.ho.ho......", "..mo.mo.mo......", "..mo.mo.mo......", "..mmommommo.....", "...ommmmmmo.....",
                "...osssssso.....", "...oooooooo....."));
        ARMOR.put("lance", rows(0, "..............oo", ".............ohm", "............ohmo", "...........ohmo.", "..........ohmo..", ".........ohmo...",
                "........ohmo....", ".....oooomo.....", "....ohhhmo......", "...ommmmo.......", "..ommoooo.......", ".omo............", "oo.............."));
        ARMOR.put("double_blade", rows(0, "..............oo", ".............ohm", "............ohmo", "...........ohmo.", "..........ohmo..", ".......ooohmo...",
                "......oomoo.....", ".....ohmooo.....", "....ohmo........", "...ohmo.........", "..ohmo..........", ".ohmo...........", "ohmo............"));
        ARMOR.put("mail_coif", rows(2, ".....oooooo.....", "....ohmhmhmo....", "...ohmhmhmhmo...", "...omhmo.ohmo...", "...ohmo...omo...", "...omho...ohmo..", "...ohmhmhmhmo...", "....osmsmsmo....", ".....oooooo....."));
        ARMOR.put("mail_shirt", rows(1, "..ooo......ooo..", ".ohmo......ohmo.", ".omhooooooooomo.", ".ohmhmhmhmhmhmo.", "..omhmhmhmhmho..", "..ohmhmhmhmhmo..", "..omhmhmhmhmho..", "..ohmhmhmhmhmo..", "..osmsmsmsmsmo..", "..oooooooooooo.."));
        ARMOR.put("mail_leggings", rows(2, "...oooooooooo...", "...ohmhmhmhmo...", "...omhmhmhmho...", "...ohmo..omho...", "...omho..ohmo...", "...ohmo..omho...", "...osmo..osmo...", "...oooo..oooo..."));
        ARMOR.put("mail_boots", rows(7, "...ooo....ooo...", "...ohmo...ohmo..", "...omho...omho..", "..ohmho..ohmho..", "..osmso..osmso..", "..ooooo..ooooo.."));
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

    // ---- gems and crystals ----

    static final String[] GEM = {
            "................",
            "................",
            "......oooo......",
            ".....owwhho.....",
            "....owhhhmmo....",
            "...owhhmmmmso...",
            "..owhhmmmmmsso..",
            "..ohhmmmmmmsso..",
            "..ommmmmmmssso..",
            "...ommmmmssso...",
            "....ommmssso....",
            ".....osssso.....",
            "......osso......",
            ".......oo.......",
            "................",
            "................",
    };
    static final String[] CRYSTAL = {
            "................",
            "........o.......",
            ".......owo...o..",
            "...o...ohmo.owo.",
            "..owo..ohmo.ohso",
            "..ohmo.ohmmoohso",
            "..ohmo.ohmmoohso",
            "..ohmmoohmmoohso",
            "..ohmmoohmmohsso",
            "..ohmmsohmmohso.",
            "...ohmsohmsohso.",
            "...ohmsohmsosso.",
            "....ossosssoso..",
            ".....ooooooooo..",
            "................",
            "................",
    };

    /** Rough gems (crystal clusters for the fantasy crystals), their ore overlays and the chisel. */
    static void generateGems(File blockDir, File itemDir) throws IOException {
        Object[][] gems = {
                {"jade", 0x3FAF6A, "SD", false}, {"ruby", 0xD0203A, "SD", false}, {"sapphire", 0x2A55D0, "SD", false},
                {"topaz", 0xF0A830, "SD", false}, {"ethereal_crystal", 0xCFF6FF, "E", true}, {"blood_crystal", 0x9A0A1E, "N", true},
                {"void_crystal", 0x3A1A5A, "E", true}, {"solar_crystal", 0xFFC84A, "N", true}, {"glacial_crystal", 0xA8E8FF, "D", true},
                {"spirit_crystal", 0x7FE0D0, "N", true}};
        File overlays = new File(blockDir, "ore_overlay");
        overlays.mkdirs();
        for (Object[] g : gems) {
            String id = (String) g[0];
            int color = (int) g[1];
            String rocks = (String) g[2];
            save(sprite((boolean) g[3] ? CRYSTAL : GEM, color), new File(itemDir, id + ".png"));
            if (rocks.contains("S") || rocks.contains("N") || rocks.contains("E")) save(oreOverlay(color, new Random(id.hashCode() + 1L), false), new File(overlays, id + ".png"));
            if (rocks.contains("D")) save(oreOverlay(color, new Random(id.hashCode() + 2L), true), new File(overlays, "deepslate_" + id + ".png"));
        }
        save(sprite(rows(0,
                "................", "............oo..", "...........ohso.", "..........ohso..", ".........ohso...", "........ohso....",
                ".......osso.....", "......owo.......", ".....owo........", "....owo.........", "...owo..........", "..oso...........",
                "..oo............", "................", "................", "................"), 0x9A9AA0), new File(itemDir, "chisel.png"));
        System.out.println("Generated gem textures");
    }

    // ---- weapon skills ----

    /** Skill effect pictures (textures/entity/skill, light gray: the game tints them with the element color). */
    static void generateSkills(File itemDir) throws IOException {
        File dir = new File(itemDir.getParentFile(), "entity/skill");
        dir.mkdirs();
        save(magicCircle(64), new File(dir, "circle.png"));
        save(ringSprite(64, 26, 31, 12), new File(dir, "ring.png"));
        save(glow(32, false), new File(dir, "orb.png"));
        // Beam: a bright core along its length, fading to the edges.
        BufferedImage beam = new BufferedImage(64, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 64; x++) {
            double edge = 1 - Math.abs(y - 7.5) / 8.0;
            int a = (int) (255 * Math.pow(edge, 1.8));
            beam.setRGB(x, y, a << 24 | (edge > 0.8 ? 0xFFFFFF : 0xE0E0E0));
        }
        save(beam, new File(dir, "beam.png"));
        // Slash: a crescent, thick in the middle and thin at the tips.
        BufferedImage slash = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) for (int x = 0; x < 64; x++) {
            double dx = (x - 31.5) / 31.5, outer = Math.hypot(dx, (y - 34) / 30.0), inner = Math.hypot(dx * 1.1, (y - 40) / 30.0);
            if (outer <= 1 && inner >= 1) {
                double tip = 1 - Math.abs(dx);
                int a = (int) (255 * Math.min(1, tip * 2.5));
                slash.setRGB(x, y, a << 24 | 0xF4F4F4);
            }
        }
        save(slash, new File(dir, "slash.png"));
        System.out.println("Generated skill textures");
    }

    // ---- accessories ----

    /**
     * Accessory icons (an amulet with the effect's motif) and the effect sprites drawn around the
     * player (textures/entity/accessory, light gray so the game can tint them with the metal color).
     */
    static void generateAccessories(File itemDir) throws IOException {
        File entityDir = new File(itemDir.getParentFile(), "entity/accessory");
        entityDir.mkdirs();
        File slotDir = new File(itemDir.getParentFile(), "gui/sprites/container/slot");
        slotDir.mkdirs();
        // Empty accessory slot: a faint amulet outline.
        BufferedImage empty = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        String[] amuletShape = {"....######......", "...#......#.....", "....#....#......", ".....####.......", "....######......", "...#......#.....",
                "..#........#....", "..#........#....", "..#........#....", "...#......#.....", "....######......"};
        for (int y = 0; y < amuletShape.length; y++) for (int x = 0; x < 14; x++) {
            if (amuletShape[y].charAt(x) == '#') empty.setRGB(x + 2, y + 3, 0x80373737);
        }
        save(empty, new File(slotDir, "accessory.png"));

        // Icons: a gold amulet on a short chain, with a 6x6 motif inside in the effect's color.
        String[] amulet = rows(0,
                "......oooo......", ".....o....o.....", "......o..o......", ".......oo.......", "....oooooooo....", "...ohhhhhhhhso...",
                "..ohm......mso..", "..oh........so..", "..oh........so..", "..oh........so..", "..oh........so..", "..ohm......mso..",
                "...ossssssssso..", "....oooooooo....", "................", "................");
        Object[][] motifs = {
                {"orbiting_swords", 0xC8D8E8, new String[]{"#....#", ".#..#.", "..##..", "..##..", ".#..#.", "#....#"}},
                {"orbiting_shields", 0x7FA8D8, new String[]{".####.", "######", "######", "######", ".####.", "..##.."}},
                {"guardian_angel", 0xFFF2B0, new String[]{"..##..", "#.##.#", "######", ".####.", ".####.", "######"}},
                {"comets", 0xFF8A3A, new String[]{"....##", "...###", "..###.", ".##...", "##....", "#....."}},
                {"magic_circle", 0x6FA0FF, new String[]{".####.", "#.##.#", "##..##", "##..##", "#.##.#", ".####."}},
                {"elemental_orbs", 0x9AF0FF, new String[]{"##..##", "##..##", "......", "..##..", "..##..", "......"}},
                {"wings_of_light", 0xFFFFFF, new String[]{"#....#", "##..##", "######", "######", ".#..#.", "......"}},
                {"rune_halo", 0xFFE060, new String[]{"......", ".####.", "#....#", "#....#", ".####.", "......"}},
                {"grimoire", 0xB06AE0, new String[]{"......", "##..##", "#.##.#", "#.##.#", "######", "......"}},
                {"crystals", 0xD080FF, new String[]{"..#...", ".###.#", ".###.#", ".###.#", "..#.##", "....#."}},
                {"spectral_chains", 0xA0B0C0, new String[]{"##....", "#.#...", ".##.#.", "...#.#", "...#.#", "....#."}},
                {"spirit_lantern", 0xFFD070, new String[]{"..##..", ".####.", "#.##.#", "#.##.#", ".####.", "..##.."}},
                {"elemental_steps", 0xFF6040, new String[]{"##....", "##....", "......", "...##.", "...##.", "......"}},
                {"shadow_clone", 0x6A5A8A, new String[]{"..##..", ".####.", "######", ".####.", ".#..#.", ".#..#."}},
                {"flame_crown", 0xFF7020, new String[]{"#.##.#", "#.##.#", "######", "######", "......", "......"}},
                {"falling_feathers", 0xF0F0F0, new String[]{"....##", "...###", "..###.", ".###..", "##....", "#....."}},
                {"familiar", 0x80FFD0, new String[]{".####.", "######", "#.##.#", "######", "######", "#.#.#."}},
                {"planetary_rings", 0x60D0A0, new String[]{"......", "#....#", ".####.", "#.##.#", ".####.", "......"}},
                {"light_pillar", 0xFFFFC0, new String[]{"..##..", "..##..", "..##..", "..##..", "..##..", "######"}},
                {"gravity_stones", 0x8A7AA0, new String[]{"##....", "##..##", "....##", ".##...", ".##.##", "....##"}}};
        for (Object[] m : motifs) {
            BufferedImage icon = sprite(amulet, 0xD4AF37);
            int color = (int) m[1];
            String[] motif = (String[]) m[2];
            for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
                if (motif[y].charAt(x) == '#') icon.setRGB(x + 5, y + 6, opaque(hueShade(color, (2 - y) * 0.06F)));
            }
            save(icon, new File(itemDir, "accessory_" + m[0] + ".png"));
        }

        // Effect sprites (white-gray, alpha = shape).
        save(magicCircle(64), new File(entityDir, "circle.png"));
        save(ringSprite(64, 22, 31, 0), new File(entityDir, "ring.png"));
        save(ringSprite(32, 10, 14, 8), new File(entityDir, "halo.png"));
        save(glow(16, false), new File(entityDir, "orb.png"));
        save(glow(16, true), new File(entityDir, "wisp.png"));
        save(pixelSprite(32, 6, new String[]{
                "...............##...............", "..............####..............", "..............####..............", "...............##...............",
                "#..............##..............#", "##............####............##", "###..........######..........###", ".####.......########.......####.",
                "..#####....##########....#####..", "...#######..########..#######...", "....######..########..######....", ".....####...########...####.....",
                "......##...########...##......", "...........##########...........", "..........############..........", "..........############..........",
                ".........##############.........", ".........##############.........", "........################........", "........################........"}),
                new File(entityDir, "angel.png"));
        save(pixelSprite(32, 8, new String[]{
                "#...............................", "###.............................", "######..........................", "#########.......................",
                ".###########....................", "..#############.................", "...###############..............", "....#################...........",
                ".....###################........", "......#####################.....", ".......#####################....", "........##################......",
                ".........##############.........", "..........##########............", "...........######...............", "............###................."}),
                new File(entityDir, "wing.png"));
        save(pixelSprite(16, 1, new String[]{"......####......", ".....######.....", "....########....", "....########....", "...##########...", "...##########...",
                "...##########...", "...##########...", "...##########...", "...##########...", "....########....", "....########....", ".....######.....",
                "......####......"}), new File(entityDir, "crystal.png"));
        save(pixelSprite(32, 10, new String[]{"..############....############..", ".#............#..#............#.", ".#.#########..#..#..#########.#.",
                ".#............#..#............#.", ".#.##########.#..#.##########.#.", ".#............#..#............#.", ".#.#######....#..#....#######.#.",
                ".#............#..#............#.", ".#.#########..#..#..#########.#.", ".#............#..#............#.", "..##############.##############.",
                "..............######............"}), new File(entityDir, "grimoire.png"));
        save(pixelSprite(16, 5, new String[]{"##....##....##..", "##...####...##..", "###..####..###..", "##############..", "##############..",
                "##.###..###.##..", "##############.."}), new File(entityDir, "crown.png"));
        String[] body = {
                "............########............", "...........##########...........", "...........##########...........", "...........##########...........",
                "...........##########...........", "............########............", ".......##################.......", "......####################......",
                ".....######################.....", ".....######################.....", ".....######################.....", ".....######################.....",
                ".....######################.....", ".....######################.....", ".....######################.....", "......####################......",
                "........################........", "........################........", "........#######..#######........", "........#######..#######........",
                "........#######..#######........", "........#######..#######........", "........#######..#######........", "........#######..#######........",
                "........#######..#######........", "........#######..#######........", "........#######..#######........", "........#######..#######........",
                "........#######..#######........", "........#######..#######........", "........#######..#######........", "........#######..#######........"};
        BufferedImage shadow = pixelSprite(32, 0, body);
        BufferedImage tall = new BufferedImage(32, 64, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 64; y++) for (int x = 0; x < 32; x++) tall.setRGB(x, y, shadow.getRGB(x, y / 2));
        save(tall, new File(entityDir, "shadow.png"));
        BufferedImage pillar = new BufferedImage(16, 64, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 64; y++) for (int x = 0; x < 16; x++) {
            double edge = 1 - Math.abs(x - 7.5) / 8.0, fade = Math.min(1, Math.min(y / 24.0, (63 - y) / 10.0));
            int a = (int) (255 * Math.pow(edge, 1.5) * fade);
            pillar.setRGB(x, y, a << 24 | 0xF0F0F0);
        }
        save(pillar, new File(entityDir, "pillar.png"));
        System.out.println("Generated accessory textures");
    }

    /** A sprite drawn from '#' rows (light gray, opaque), starting at this row of a square of this size. */
    static BufferedImage pixelSprite(int size, int top, String[] rows) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < rows.length && y + top < size; y++) {
            for (int x = 0; x < rows[y].length() && x < size; x++) {
                if (rows[y].charAt(x) == '#') img.setRGB(x, y + top, opaque(mix(0xFFFFFF, 0xB8B8B8, (float) y / rows.length)));
            }
        }
        return img;
    }

    /** A soft round glow (with two dark eyes for the familiar's wisp). */
    static BufferedImage glow(int size, boolean eyes) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        double c = (size - 1) / 2.0;
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            double d = Math.hypot(x - c, y - c) / (size / 2.0);
            if (d >= 1) continue;
            int a = (int) (255 * Math.min(1, (1 - d) * 1.8));
            img.setRGB(x, y, a << 24 | (d < 0.35 ? 0xFFFFFF : 0xE0E0E0));
        }
        if (eyes) {
            for (int[] e : new int[][]{{5, 6}, {10, 6}}) {
                img.setRGB(e[0], e[1], 0xFF202020);
                img.setRGB(e[0], e[1] + 1, 0xFF202020);
            }
        }
        return img;
    }

    /** A ring between two radii; with marks > 0, that many bright rune squares on it. */
    static BufferedImage ringSprite(int size, double inner, double outer, int marks) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        double c = (size - 1) / 2.0;
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            double d = Math.hypot(x - c, y - c);
            if (d < inner || d > outer) continue;
            double band = 1 - Math.abs(d - (inner + outer) / 2) / ((outer - inner) / 2 + 0.5);
            int a = (int) (90 + 165 * band);
            boolean gap = marks == 0 && Math.abs(d - ((inner + outer) / 2 + 2)) < 0.6;
            img.setRGB(x, y, (gap ? a / 3 : a) << 24 | 0xE8E8E8);
        }
        for (int i = 0; i < marks; i++) {
            double angle = Math.PI * 2 * i / marks, r = (inner + outer) / 2;
            int mx = (int) Math.round(c + Math.cos(angle) * r), my = (int) Math.round(c + Math.sin(angle) * r);
            for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                if (mx + dx >= 0 && mx + dx < size && my + dy >= 0 && my + dy < size) img.setRGB(mx + dx, my + dy, 0xFFFFFFFF);
            }
        }
        return img;
    }

    /** The magic circle: two rings with rune marks between them, a hexagram and a small inner circle. */
    static BufferedImage magicCircle(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        double c = (size - 1) / 2.0;
        int line = 0xFFF4F4F4;
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            double d = Math.hypot(x - c, y - c), angle = Math.atan2(y - c, x - c);
            boolean ring = Math.abs(d - 30.5) < 1 || Math.abs(d - 24.5) < 0.7 || Math.abs(d - 9) < 0.7;
            int sector = (int) Math.floor((angle + Math.PI) / (Math.PI * 2) * 32);
            boolean rune = d > 26 && d < 29 && sector % 2 == 0 && (((int) d) + sector) % 3 != 0;
            if (ring) img.setRGB(x, y, line);
            else if (rune) img.setRGB(x, y, 0xC0D0D0D0);
        }
        for (int t = 0; t < 2; t++) { // two triangles = hexagram
            int[] px = new int[3], py = new int[3];
            for (int i = 0; i < 3; i++) {
                double a = Math.PI * 2 * i / 3 + t * Math.PI / 3 - Math.PI / 2;
                px[i] = (int) Math.round(c + Math.cos(a) * 24);
                py[i] = (int) Math.round(c + Math.sin(a) * 24);
            }
            for (int i = 0; i < 3; i++) drawLine(img, px[i], py[i], px[(i + 1) % 3], py[(i + 1) % 3], line);
        }
        return img;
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
        // Ore crusher: a millstone on top, a wooden frame with a crank on the sides, stone below.
        Random crushRandom = new Random(77);
        BufferedImage crusherTop = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        BufferedImage crusherSide = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        BufferedImage crusherBottom = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double d = Math.hypot(x - 7.5, y - 7.5);
                int stone = hueShade(0x8A8A86, (crushRandom.nextFloat() - 0.5F) * 0.15F);
                int topColor = d > 7.6 ? hueShade(WOOD, -0.2F) : d < 1.6 ? 0x3A2A1A : (int) (Math.atan2(y - 7.5, x - 7.5) * 4) % 2 == 0 ? hueShade(stone, -0.18F) : stone;
                crusherTop.setRGB(x, y, opaque(topColor));
                boolean frame = x < 2 || x > 13 || y < 2 || y > 13;
                int side = frame ? hueShade(WOOD, (x + y) % 4 == 0 ? -0.25F : 0F) : stone;
                if (!frame && Math.abs(x - 8) <= 1 && y >= 4 && y <= 11) side = 0x5A5A60;          // crank shaft
                if (!frame && y >= 4 && y <= 5 && x >= 8 && x <= 12) side = 0x6A6A70;             // crank arm
                if (x >= 11 && x <= 12 && y >= 5 && y <= 8) side = hueShade(WOOD, 0.15F);          // handle
                crusherSide.setRGB(x, y, opaque(side));
                crusherBottom.setRGB(x, y, opaque(stone));
            }
        }
        save(crusherTop, new File(blockDir, "crusher_top.png"));
        save(crusherSide, new File(blockDir, "crusher_side.png"));
        save(crusherBottom, new File(blockDir, "crusher_bottom.png"));
        // Crushed ore: a little pile of grit in the metal's color (mod ores and vanilla iron, gold, copper).
        java.util.Map<String, Integer> crushed = new java.util.LinkedHashMap<>();
        for (Object[] m : METALS) if (!((String) m[2]).isEmpty()) crushed.put((String) m[0], (int) m[1]);
        crushed.put("iron", 0xD8AF93);
        crushed.put("gold", 0xFCDB4A);
        crushed.put("copper", 0xE77C56);
        crushed.forEach((id, color) -> {
            try {
                save(sprite(DUST, color), new File(itemDir, "crushed_" + id + ".png"));
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        });
        // Slag: a dark glassy lump; slag bricks; the skimmer (a ladle with holes on a long handle).
        save(sprite(RAW, 0x4A4440), new File(itemDir, "slag.png"));
        save(bricks(new Random(31), false, 0x55504A, 0x2E2A26), new File(blockDir, "slag_bricks.png"));
        BufferedImage skimmer = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        drawLine(skimmer, 4, 12, 13, 3, WOOD);
        for (int y = 9; y <= 14; y++) for (int x = 1; x <= 6; x++) {
            double d = Math.hypot(x - 3.5, y - 11.5);
            if (d <= 2.9) skimmer.setRGB(x, y, opaque(d > 2.1 ? 0x5A5A60 : (x + y) % 2 == 0 ? 0x2A2A2E : 0xA0A0A8));
        }
        save(skimmer, new File(itemDir, "skimmer.png"));
        // Forged arrow item: shaft and feathers (layer 0, real colors) + a grayscale arrowhead (layer 1, tinted with the metal).
        File forgedDir = new File(itemDir, "forged");
        BufferedImage shaft = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        BufferedImage head = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        drawLine(shaft, 3, 12, 11, 4, WOOD);
        for (int i = 0; i < 3; i++) {                     // white fletching at the back end
            shaft.setRGB(1 + i, 12 + i - 1, opaque(0xF0F0F0));
            shaft.setRGB(2 + i, 13 + i - 1 > 15 ? 15 : 13 + i - 1, opaque(0xD0D0D0));
            shaft.setRGB(3 + i, 14 - i, opaque(0xE8E8E8));
        }
        int[][] tip = {{11, 4}, {12, 3}, {13, 2}, {12, 2}, {13, 3}, {11, 3}, {12, 4}, {14, 1}, {10, 3}, {12, 5}};
        for (int[] p : tip) head.setRGB(p[0], p[1], opaque(p[0] + p[1] > 15 ? 0x9A9A9A : 0xE0E0E0));
        save(shaft, new File(forgedDir, "arrow_shaft.png"));
        save(head, new File(forgedDir, "arrow_head.png"));
        // Drawplate: an iron plate with a row of holes on top, iron sides.
        BufferedImage plateTop = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        BufferedImage plateSide = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Random plateRandom = new Random(55);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            int iron = hueShade(0x8A8A90, (plateRandom.nextFloat() - 0.5F) * 0.12F);
            boolean hole = y >= 6 && y <= 9 && (x % 4 == 1 || x % 4 == 2) && Math.abs(y - 7.5) + (x % 4 == 1 ? 0.5 : 0) < 2.5;
            int holeSize = 1 + x / 4;                                 // holes get smaller to the right
            if (hole && (y - 6) < holeSize + 1) iron = 0x1A1A1E;
            plateTop.setRGB(x, y, opaque(x == 0 || y == 0 || x == 15 || y == 15 ? hueShade(iron, -0.3F) : iron));
            plateSide.setRGB(x, y, opaque(y < 3 ? hueShade(iron, 0.1F) : (x + y) % 5 == 0 ? hueShade(iron, -0.2F) : iron));
        }
        save(plateTop, new File(blockDir, "drawplate_top.png"));
        save(plateSide, new File(blockDir, "drawplate_side.png"));
        // Worn chainmail: grayscale rings (tinted with the metal in game), over the humanoid layout.
        BufferedImage mail = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) for (int x = 0; x < 64; x++) {
            boolean ring = ((x + (y / 2 % 2) * 2) % 4 == 0) || (y % 2 == 0 && (x + (y / 2 % 2) * 2) % 4 == 2);
            int gray = ring ? 0x60 : 0xC0 + ((x * 7 + y * 13) % 3) * 0x10;
            mail.setRGB(x, y, opaque((gray << 16) | (gray << 8) | gray));
        }
        File humanoidDir = new File(itemDir.getParentFile(), "entity/equipment/humanoid");
        File leggingsDir = new File(itemDir.getParentFile(), "entity/equipment/humanoid_leggings");
        save(mail, new File(humanoidDir, "forged_mail.png"));
        save(mail, new File(leggingsDir, "forged_mail.png"));
        // Decorative metalwork: bars, chain and lantern textures in every metal, recolored from the vanilla
        // iron ones (read from the Minecraft jar so the vanilla models fit them): the metal parts take the
        // metal color by brightness, the warm flame pixels of the lantern stay as they are.
        File mcJar = new File(System.getProperty("user.home"), ".gradle/caches/fabric-loom/26.3/minecraft-client.jar");
        if (mcJar.exists()) {
            java.util.Map<String, BufferedImage> vanilla = new java.util.HashMap<>();
            try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(mcJar)) {
                for (String name : new String[]{"block/iron_bars", "block/iron_chain", "item/iron_chain", "block/lantern", "item/lantern"}) {
                    var entry = zip.getEntry("assets/minecraft/textures/" + name + ".png");
                    if (entry != null) vanilla.put(name, ImageIO.read(zip.getInputStream(entry)));
                }
            }
            for (Object[] m : METALS) {
                String id = (String) m[0];
                int color = (int) m[1];
                save(recolor(vanilla.get("block/iron_bars"), color), new File(blockDir, id + "_bars.png"));
                save(recolor(vanilla.get("block/iron_chain"), color), new File(blockDir, id + "_chain.png"));
                save(recolor(vanilla.get("item/iron_chain"), color), new File(itemDir, id + "_chain.png"));
                BufferedImage lantern = vanilla.get("block/lantern");
                save(recolor(lantern.getSubimage(0, 0, lantern.getWidth(), lantern.getWidth()), color), new File(blockDir, id + "_lantern.png"));
                save(recolor(vanilla.get("item/lantern"), color), new File(itemDir, id + "_lantern.png"));
            }
        }
        // Forged wings worn: the vanilla elytra's shape, made grayscale (tinted with the metal in game).
        if (mcJar.exists()) {
            try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(mcJar)) {
                var entry = zip.getEntry("assets/minecraft/textures/entity/equipment/wings/elytra.png");
                if (entry != null) {
                    File wingsDir = new File(itemDir.getParentFile(), "entity/equipment/wings");
                    wingsDir.mkdirs();
                    save(recolor(ImageIO.read(zip.getInputStream(entry)), 0xD8D8D8), new File(wingsDir, "forged_wings.png"));
                }
            }
        }
        // Archery: the bench, and the forged bow and crossbow (the vanilla pictures made metal-gray).
        BufferedImage archTop = bricks(new Random(71), false, 0xA8824E, 0x6B5030), archSide = bricks(new Random(72), false, 0x8A6A40, 0x5A4028);
        for (int x = 2; x < 14; x++) archTop.setRGB(x, 7, opaque(0xE8E8E8));                            // a string across the top
        save(archTop, new File(blockDir, "archery_bench_top.png"));
        save(archSide, new File(blockDir, "archery_bench_side.png"));
        save(archSide, new File(blockDir, "archery_bench_bottom.png"));
        if (mcJar.exists()) {
            try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(mcJar)) {
                String[][] bowPics = {{"bow", "forged_bow"}, {"bow_pulling_0", "forged_bow_pulling_0"}, {"bow_pulling_1", "forged_bow_pulling_1"},
                        {"bow_pulling_2", "forged_bow_pulling_2"}, {"crossbow_standby", "forged_crossbow_standby"}, {"crossbow_pulling_0", "forged_crossbow_pulling_0"},
                        {"crossbow_pulling_1", "forged_crossbow_pulling_1"}, {"crossbow_pulling_2", "forged_crossbow_pulling_2"},
                        {"crossbow_arrow", "forged_crossbow_arrow"}, {"crossbow_firework", "forged_crossbow_firework"}};
                for (String[] pic : bowPics) {
                    var entry = zip.getEntry("assets/minecraft/textures/item/" + pic[0] + ".png");
                    if (entry == null) continue;
                    BufferedImage src = ImageIO.read(zip.getInputStream(entry));
                    BufferedImage metal = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
                    for (int y = 0; y < src.getHeight(); y++) for (int x = 0; x < src.getWidth(); x++) {
                        int p = src.getRGB(x, y);
                        if ((p >>> 24) == 0) continue;
                        int gray = (((p >> 16) & 0xFF) + ((p >> 8) & 0xFF) + (p & 0xFF)) / 3;
                        metal.setRGB(x, y, (p & 0xFF000000) | multiply(0xC8CCD4, Math.min(1.4F, gray / 110F)));
                    }
                    save(metal, new File(itemDir, pic[1] + ".png"));
                }
            }
        }
        // Tapestries: a dark cloth with a border and an emblem in the metal color (a different emblem shape for each metal).
        String[][] emblems = {
                {"......##......", ".....####.....", "....######....", ".....####.....", "......##......"},           // diamond
                {"....######....", "...##....##...", "...##....##...", "...##....##...", "....######...."},           // ring
                {"......##......", "......##......", "..##########..", "......##......", "......##......"},           // cross
                {"......##......", ".##..####..##.", "..##########..", "....######....", "...##....##..."},           // star
                {"..##......##..", "...##....##...", "....######....", "...##....##...", "..##......##.."},           // X
                {"......##......", ".....####.....", "....##..##....", "...##....##...", "..##########.."},           // triangle
                {"....######....", "...########...", "...########...", "....######....", "......##......"},           // shield
                {"..##..##..##..", "..##########..", "...########...", "...########...", "..##########.."}};         // crown
        int emblemIndex = 0;
        for (Object[] m : METALS) {
            int color = (int) m[1];
            BufferedImage tapestry = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            Random clothRandom = new Random(((String) m[0]).hashCode());
            for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
                boolean border = x == 1 || x == 14 || y == 0 || y == 15 || (y == 13 && x % 2 == 0);
                int cloth = hueShade(0x2A2230, (clothRandom.nextFloat() - 0.5F) * 0.15F);
                tapestry.setRGB(x, y, opaque(border ? color : cloth));
            }
            String[] emblem = emblems[emblemIndex++ % emblems.length];
            for (int r = 0; r < emblem.length; r++) for (int c = 0; c < emblem[r].length(); c++) {
                if (emblem[r].charAt(c) == '#') tapestry.setRGB(c + 1, r + 4, opaque(hueShade(color, (r - 2) * -0.05F)));
            }
            save(tapestry, new File(blockDir, m[0] + "_tapestry.png"));
        }
        System.out.println("Generated mechanics textures");
    }

    /** Gray metal pixels take the metal color by brightness; warm (flame) and transparent pixels stay. */
    static BufferedImage recolor(BufferedImage src, int color) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int p = src.getRGB(x, y);
                int a = p >>> 24, r = (p >> 16) & 0xFF, g = (p >> 8) & 0xFF, b = p & 0xFF;
                if (a == 0 || r > b + 40) {
                    out.setRGB(x, y, p);
                    continue;
                }
                float light = (r + g + b) / 3F / 200F;
                int c = multiply(color, light);
                out.setRGB(x, y, (a << 24) | c);
            }
        }
        return out;
    }

    /**
     * Last step: every picture under art/textures (blocks, items, armor, book...) is copied over the
     * generated one with the same path, so hand-made or AI-made art is never lost when this runs again.
     */
    static void applyAllArt(File texturesDir) throws IOException {
        java.nio.file.Path art = java.nio.file.Path.of("art/textures");
        if (!java.nio.file.Files.isDirectory(art)) return;
        int[] count = {0};
        try (var files = java.nio.file.Files.walk(art)) {
            for (java.nio.file.Path file : files.filter(p -> p.toString().endsWith(".png")).toList()) {
                java.nio.file.Path target = texturesDir.toPath().resolve(art.relativize(file).toString());
                java.nio.file.Files.createDirectories(target.getParent());
                java.nio.file.Files.copy(file, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                count[0]++;
            }
        }
        System.out.println("Applied " + count[0] + " pictures from art/textures");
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

    /** Like {@link #isometric} but not cropped: frames of one animation keep the same place on the canvas. */
    static BufferedImage isometricFull(java.util.List<Box> boxes, int u) {
        int size = 400;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        double ox = size / 2.0, oy = size / 2.0;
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
        return img;
    }

    /** Saves the frames name_0.png, name_1.png... all outlined and cropped to the same rectangle (the union of the drawings). */
    static void saveFrames(java.util.List<java.util.List<Box>> frames, int u, File dir, String name) throws IOException {
        java.util.List<BufferedImage> full = new java.util.ArrayList<>();
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = 0, maxY = 0;
        for (var boxes : frames) {
            BufferedImage img = isometricFull(boxes, u);
            full.add(img);
            for (int y = 0; y < img.getHeight(); y++) for (int x = 0; x < img.getWidth(); x++) {
                if ((img.getRGB(x, y) >>> 24) != 0) {
                    minX = Math.min(minX, x); minY = Math.min(minY, y); maxX = Math.max(maxX, x); maxY = Math.max(maxY, y);
                }
            }
        }
        minX -= 2; minY -= 2; maxX += 2; maxY += 2;
        for (int i = 0; i < full.size(); i++) {
            BufferedImage img = full.get(i);
            BufferedImage out = new BufferedImage(maxX - minX + 1, maxY - minY + 1, BufferedImage.TYPE_INT_ARGB);
            for (int y = minY; y <= maxY; y++) for (int x = minX; x <= maxX; x++) {
                int p = img.getRGB(x, y);
                if ((p >>> 24) != 0) out.setRGB(x - minX, y - minY, p);
                else if ((img.getRGB(x - 1, y) >>> 24) != 0 || (img.getRGB(x + 1, y) >>> 24) != 0
                        || (img.getRGB(x, y - 1) >>> 24) != 0 || (img.getRGB(x, y + 1) >>> 24) != 0) out.setRGB(x - minX, y - minY, 0xFF2A1E14);
            }
            save(out, new File(dir, name + "_" + i + ".png"));
        }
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
        generateGuideAnimations(blockDir, out);
        System.out.println("Generated guide illustrations");
    }
    // ---- animated scenes for the Smith's Manual: frames name_0..name_N (GuideBook.Animation) ----

    /** A 16x16 texture of one color with a little noise (for metal, wood, stone, sparks...). */
    static BufferedImage solid(int color, long seed) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Random random = new Random(seed);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) img.setRGB(x, y, opaque(hueShade(color, (random.nextFloat() - 0.5F) * 0.12F)));
        return img;
    }

    /** Wavy layers of two colors, like folded Damascus steel. */
    static BufferedImage layers(int a, int b) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            double wave = Math.sin((x + 2.5 * Math.sin(y * 0.8)) * 1.3);
            img.setRGB(x, y, opaque(wave > 0 ? a : b));
        }
        return img;
    }

    static Box box(double x0, double y0, double z0, double x1, double y1, double z1, BufferedImage all) {
        return new Box(x0, y0, z0, x1, y1, z1, all, all, all);
    }

    /** The forging anvil as boxes (feet, waist, face), standing on the block at the origin. */
    static void anvil(java.util.List<Box> boxes, BufferedImage side, BufferedImage top) {
        boxes.add(new Box(0.15, 0, 0.3, 0.85, 0.2, 0.7, side, side, side));
        boxes.add(new Box(0.35, 0.2, 0.38, 0.65, 0.5, 0.62, side, side, side));
        boxes.add(new Box(0, 0.5, 0.25, 1.0, 0.75, 0.75, top, side, side));
    }

    /** The smith's hammer seen from the side: handle along x, head at the end; y = bottom of the head. */
    static void hammer(java.util.List<Box> boxes, double headX, double y, BufferedImage wood, BufferedImage iron) {
        boxes.add(box(headX + 0.12, y + 0.06, 0.46, headX + 0.85, y + 0.14, 0.54, wood));
        boxes.add(box(headX - 0.04, y, 0.4, headX + 0.16, y + 0.22, 0.6, iron));
    }

    /** A few sparks around a point. */
    static void sparks(java.util.List<Box> boxes, double x, double y, double z, BufferedImage spark, long seed) {
        Random random = new Random(seed);
        for (int i = 0; i < 7; i++) {
            double sx = x + (random.nextDouble() - 0.5) * 0.7, sy = y + random.nextDouble() * 0.45, sz = z + (random.nextDouble() - 0.5) * 0.5;
            boxes.add(box(sx, sy, sz, sx + 0.05, sy + 0.05, sz + 0.05, spark));
        }
    }

    /** A blade lying along x on top of the anvil (y = anvil face), with a guard and grip on the left. */
    static void blade(java.util.List<Box> boxes, BufferedImage metal, BufferedImage wood, double y) {
        boxes.add(box(0.28, y, 0.45, 1.05, y + 0.05, 0.55, metal));
        boxes.add(box(0.2, y, 0.36, 0.28, y + 0.07, 0.64, metal));
        boxes.add(box(-0.05, y, 0.47, 0.2, y + 0.06, 0.53, wood));
    }

    static void generateGuideAnimations(File blockDir, File out) throws IOException {
        java.util.Map<String, BufferedImage> t = new java.util.HashMap<>();
        t.put("bricks", ImageIO.read(new File(blockDir, "furnace_bricks.png")));
        t.put("controller", ImageIO.read(new File(blockDir, "furnace_controller_front.png")));
        t.put("firebox", ImageIO.read(new File(blockDir, "firebox_front.png")));
        java.util.Map<String, BufferedImage> lit = new java.util.HashMap<>(t);
        lit.put("firebox", ImageIO.read(new File(blockDir, "firebox_front_on.png")));
        BufferedImage molten = tinted(ImageIO.read(new File(blockDir, "molten_metal_still.png")), 0xFF9A40);
        BufferedImage chimneyTop = ImageIO.read(new File(blockDir, "chimney_top.png"));
        BufferedImage moldSide = ImageIO.read(new File(blockDir, "ceramic_mold_side.png"));
        BufferedImage moldInside = ImageIO.read(new File(blockDir, "ceramic_mold_inside.png"));
        BufferedImage faucet = ImageIO.read(new File(blockDir, "faucet.png"));
        BufferedImage anvilSide = ImageIO.read(new File(blockDir, "forging_anvil.png"));
        BufferedImage anvilTop = ImageIO.read(new File(blockDir, "forging_anvil_top.png"));
        BufferedImage wood = solid(WOOD, 1), iron = solid(0x9A9AA2, 2), steel = solid(0xB8BCC4, 3), worn = solid(0x6E6A66, 4);
        BufferedImage spark = solid(0xFFE070, 5), smoke = solid(0x9A9690, 6), smokeLight = solid(0xC8C4BE, 7);
        BufferedImage nickel = solid(0xD8DCD0, 8), stone = solid(0x8A8A86, 9), shine = solid(0xFFFFFF, 10);
        BufferedImage gem = solid(0x2EC860, 11), rune = solid(0x7CFFA8, 12), magic = solid(0xC070FF, 13), green = solid(0x50E050, 14);
        BufferedImage nugget = solid(0xC0C4CC, 15);
        BufferedImage folding = layers(0xFF9A40, 0xFFD8A0), damascus = layers(0x8A9098, 0x5A6068);

        // 1. Building the furnace: bottom ring with the firebox, top ring with the controller, chimney, lit.
        var build = new java.util.ArrayList<java.util.List<Box>>();
        var f0 = new java.util.ArrayList<Box>(); furnace(f0, 3, 0, 1, 0, t); build.add(f0);
        var f1 = new java.util.ArrayList<Box>(); furnace(f1, 3, 0, 1, 1, t); build.add(f1);
        var f2 = new java.util.ArrayList<Box>(f1); f2.add(new Box(0, 2, 0, 1, 3, 1, chimneyTop, t.get("bricks"), t.get("bricks"))); build.add(f2);
        var f3 = new java.util.ArrayList<Box>(); furnace(f3, 3, 0, 1, 1, lit);
        f3.add(new Box(0, 2, 0, 1, 3, 1, chimneyTop, t.get("bricks"), t.get("bricks")));
        f3.add(box(1, 0, 1, 2, 1.6, 2, molten));
        f3.add(box(0.3, 3.2, 0.3, 0.7, 3.5, 0.7, smoke));
        build.add(f3);
        saveFrames(build, 12, out, "anim_furnace_build");

        // 2. Casting: the faucet opens, metal runs down and fills the mold.
        var pour = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 4; i++) {
            var boxes = new java.util.ArrayList<Box>();
            furnace(boxes, 3, 0, 1, 1, lit);
            boxes.add(box(1, 0, 1, 2, 1.7, 2, molten));
            boxes.add(box(3, 1.35, 1.3, 3.45, 1.65, 1.7, faucet));
            boxes.add(new Box(3.05, 0, 1.05, 3.95, 0.35, 1.95, moldInside, moldSide, moldSide));
            if (i == 1 || i == 2) boxes.add(box(3.3, i == 1 ? 0.8 : 0.3, 1.43, 3.42, 1.35, 1.57, molten));
            if (i >= 2) boxes.add(box(3.15, 0.2, 1.15, 3.85, i == 2 ? 0.26 : 0.34, 1.85, molten));
            pour.add(boxes);
        }
        saveFrames(pour, 12, out, "anim_casting");

        // 3. Hammering: hot piece on the anvil, the hammer comes down, sparks.
        var strike = new java.util.ArrayList<java.util.List<Box>>();
        double[] hammerY = {1.5, 1.15, 0.8};
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            anvil(boxes, anvilSide, anvilTop);
            boxes.add(box(0.3, 0.75, 0.42, 0.72, 0.8, 0.58, molten));
            hammer(boxes, 0.42, hammerY[i], wood, iron);
            if (i == 2) sparks(boxes, 0.5, 0.82, 0.5, spark, 1);
            strike.add(boxes);
        }
        saveFrames(strike, 30, out, "anim_anvil");

        // 4. Repair: a worn blade and a nugget, the strike, the blade like new.
        var repair = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            anvil(boxes, anvilSide, anvilTop);
            blade(boxes, i == 2 ? steel : worn, wood, 0.75);
            if (i == 0) boxes.add(box(0.7, 1.05, 0.45, 0.8, 1.13, 0.55, nugget));
            hammer(boxes, 0.6, i == 1 ? 0.8 : 1.4, wood, iron);
            if (i == 1) sparks(boxes, 0.65, 0.8, 0.5, spark, 2);
            if (i == 2) for (int s = 0; s < 3; s++) boxes.add(box(0.4 + s * 0.22, 1.0 + s % 2 * 0.12, 0.5, 0.46 + s * 0.22, 1.06 + s % 2 * 0.12, 0.56, green));
            repair.add(boxes);
        }
        saveFrames(repair, 30, out, "anim_repair");

        // 5. Sharpening: the grindstone wheel, the blade touches it with sparks, then it shines.
        var sharpen = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            // Wooden frame on both sides of a thin stone wheel (a disc seen from the front).
            boxes.add(box(0.42, 0, 0.2, 0.58, 0.75, 0.32, wood));
            boxes.add(box(0.42, 0, 0.68, 0.58, 0.75, 0.8, wood));
            boxes.add(box(0.38, 0.55, 0.32, 0.62, 0.65, 0.68, wood));
            boxes.add(box(0.2, 0.35, 0.42, 0.8, 1.05, 0.58, stone));
            boxes.add(box(0.3, 0.25, 0.42, 0.7, 0.35, 0.58, stone));
            boxes.add(box(0.3, 1.05, 0.42, 0.7, 1.12, 0.58, stone));
            double y = i == 0 ? 1.4 : 1.12;
            boxes.add(box(0.75, y, 0.45, 1.6, y + 0.05, 0.55, i == 2 ? steel : iron));
            boxes.add(box(1.6, y - 0.02, 0.36, 1.68, y + 0.07, 0.64, iron));
            boxes.add(box(1.68, y, 0.47, 1.95, y + 0.06, 0.53, wood));
            if (i == 1) sparks(boxes, 0.75, 1.05, 0.5, spark, 3);
            if (i == 2) boxes.add(box(0.8, y + 0.05, 0.49, 1.55, y + 0.06, 0.51, shine));
            sharpen.add(boxes);
        }
        saveFrames(sharpen, 30, out, "anim_sharpening");

        // 6. Damascus steel: hot steel + nickel ingot, folded in layers, three times, Damascus.
        var fold = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 4; i++) {
            var boxes = new java.util.ArrayList<Box>();
            anvil(boxes, anvilSide, anvilTop);
            BufferedImage piece = i == 0 ? molten : i == 3 ? damascus : folding;
            boxes.add(box(0.25, 0.75, 0.4, 0.75, 0.75 + 0.05 * (i == 0 ? 1 : i == 1 ? 2 : 3), 0.6, piece));
            if (i == 0) boxes.add(box(0.3, 1.1, 0.42, 0.7, 1.2, 0.58, nickel));
            if (i == 1 || i == 2) hammer(boxes, 0.5, 0.95, wood, iron);
            if (i == 1 || i == 2) sparks(boxes, 0.5, 0.9, 0.5, spark, 4 + i);
            fold.add(boxes);
        }
        saveFrames(fold, 30, out, "anim_damascus");

        // 7. Runes: a gem over a cold blade, magic, the rune glowing on the blade.
        var runes = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            anvil(boxes, anvilSide, anvilTop);
            blade(boxes, steel, wood, 0.75);
            if (i == 0) boxes.add(box(0.58, 1.15, 0.44, 0.72, 1.29, 0.58, gem));
            if (i == 1) sparks(boxes, 0.65, 0.85, 0.5, magic, 7);
            if (i == 2) for (int s = 0; s < 4; s++) boxes.add(box(0.4 + s * 0.15, 0.8, 0.48, 0.47 + s * 0.15, 0.81, 0.52, rune));
            runes.add(boxes);
        }
        saveFrames(runes, 30, out, "anim_runes");

        // 8. Chimney: a lit furnace with a two-block chimney, smoke rising.
        var chimney = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            furnace(boxes, 3, 0, 1, 1, lit);
            boxes.add(box(1, 0, 1, 2, 1.6, 2, molten));
            boxes.add(new Box(0, 2, 0, 1, 3, 1, t.get("bricks"), t.get("bricks"), t.get("bricks")));
            boxes.add(new Box(0, 3, 0, 1, 4, 1, chimneyTop, t.get("bricks"), t.get("bricks")));
            for (int p = 0; p < 3; p++) {
                int step = (i + p) % 3;
                double y = 4.15 + step * 0.75, s = 0.2 + step * 0.12, drift = step * 0.25;
                boxes.add(box(0.5 - s + drift, y, 0.5 - s, 0.5 + s + drift, y + s * 1.4, 0.5 + s, (i + p) % 2 == 0 ? smoke : smokeLight));
            }
            chimney.add(boxes);
        }
        saveFrames(chimney, 10, out, "anim_chimney");
        // 9. Crushing and washing: raw ore on the crusher, the crank turns, crushed ore comes out, washed in a cauldron.
        BufferedImage crTop = ImageIO.read(new File(blockDir, "crusher_top.png"));
        BufferedImage crSide = ImageIO.read(new File(blockDir, "crusher_side.png"));
        BufferedImage raw = solid(0xC9A27A, 21), grit = solid(0xB8A090, 22), water = solid(0x3F76E4, 23), cauldron = solid(0x4A4A50, 24);
        BufferedImage ingotTex = solid(0xD8D8D8, 25);
        var crush = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 4; i++) {
            var boxes = new java.util.ArrayList<Box>();
            boxes.add(new Box(0, 0, 0, 1, 1, 1, crTop, crSide, crSide));
            // the crank on the east side: up, then down
            double crankY = i == 1 ? 0.25 : 0.7;
            boxes.add(box(1.0, 0.45, 0.45, 1.12, 0.55, 0.55, iron));
            boxes.add(box(1.12, crankY, 0.45, 1.2, crankY + 0.3, 0.55, wood));
            if (i == 0) boxes.add(box(0.35, 1.0, 0.35, 0.65, 1.22, 0.65, raw));
            if (i == 1) sparks(boxes, 0.5, 1.0, 0.5, grit, 9);
            if (i >= 2) {
                boxes.add(box(0.2, 1.0, 0.25, 0.42, 1.08, 0.47, grit));
                boxes.add(box(0.55, 1.0, 0.5, 0.77, 1.08, 0.72, grit));
            }
            if (i == 3) {
                // a water cauldron next to it with an ingot popping out
                boxes.add(box(1.6, 0, 0, 2.6, 0.9, 0.12, cauldron));
                boxes.add(box(1.6, 0, 0.88, 2.6, 0.9, 1.0, cauldron));
                boxes.add(box(1.6, 0, 0.12, 1.72, 0.9, 0.88, cauldron));
                boxes.add(box(2.48, 0, 0.12, 2.6, 0.9, 0.88, cauldron));
                boxes.add(box(1.72, 0.1, 0.12, 2.48, 0.75, 0.88, water));
                boxes.add(box(1.9, 1.15, 0.38, 2.3, 1.3, 0.62, ingotTex));
                sparks(boxes, 2.1, 0.8, 0.5, water, 11);
            }
            crush.add(boxes);
        }
        saveFrames(crush, 26, out, "anim_crushing");
        // 10. Slag: dark crust on the molten metal, the skimmer scoops it, clean metal and a slag lump.
        BufferedImage crust = solid(0x3A3430, 31), slagLump = solid(0x4A4440, 32);
        var slagFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            furnace(boxes, 3, 0, 1, 1, lit);
            boxes.add(box(1, 0, 1, 2, 1.7, 2, molten));
            if (i < 2) boxes.add(box(1, 1.7, 1, 2, 1.78, 2, crust));
            if (i == 1) {
                boxes.add(box(1.2, 1.8, 1.3, 1.7, 1.86, 1.7, iron));
                boxes.add(box(1.7, 1.84, 1.46, 3.2, 1.9, 1.54, wood));
            }
            if (i == 2) boxes.add(box(3.2, 0, 1.3, 3.6, 0.3, 1.7, slagLump));
            slagFrames.add(boxes);
        }
        saveFrames(slagFrames, 12, out, "anim_slag");
        // 11. Forged arrows: parts, the arrows, a fire arrow flying.
        BufferedImage feather = solid(0xF0F0F0, 41), brasanium = solid(0xFF6A1A, 42), flame = solid(0xFFC040, 43);
        var arrowFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            boxes.add(box(0, 0, 0, 2.4, 0.05, 1.2, solid(0xC8B48C, 44)));            // a board to lay things on
            if (i == 0) {
                boxes.add(box(0.2, 0.05, 0.4, 0.5, 0.12, 0.7, iron));                    // arrowhead
                boxes.add(box(0.8, 0.05, 0.52, 1.8, 0.1, 0.58, wood));                   // stick
                boxes.add(box(2.0, 0.05, 0.4, 2.25, 0.08, 0.7, feather));                // feather
            } else if (i == 1) {
                for (int a = 0; a < 4; a++) {
                    double z = 0.15 + a * 0.25;
                    boxes.add(box(0.3, 0.05, z, 1.9, 0.09, z + 0.05, wood));
                    boxes.add(box(0.15, 0.05, z - 0.04, 0.3, 0.1, z + 0.09, iron));
                    boxes.add(box(1.9, 0.05, z - 0.05, 2.2, 0.08, z + 0.1, feather));
                }
            } else {
                double y = 0.9;
                boxes.add(box(0.6, y, 0.55, 2.0, y + 0.05, 0.6, wood));
                boxes.add(box(0.45, y - 0.03, 0.51, 0.6, y + 0.08, 0.64, brasanium));
                boxes.add(box(2.0, y - 0.03, 0.5, 2.3, y + 0.06, 0.65, feather));
                sparks(boxes, 0.6, y, 0.57, flame, 13);
            }
            arrowFrames.add(boxes);
        }
        saveFrames(arrowFrames, 28, out, "anim_arrows");
        // 12. Chainmail: an ingot on the drawplate, wire coming out, rings.
        BufferedImage dpTop = ImageIO.read(new File(blockDir, "drawplate_top.png"));
        BufferedImage dpSide = ImageIO.read(new File(blockDir, "drawplate_side.png"));
        BufferedImage wire = solid(0xC8C8D0, 51);
        var mailFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            boxes.add(new Box(0, 0, 0, 1, 1, 1, dpTop, dpSide, dpSide));
            if (i == 0) boxes.add(box(0.25, 1.0, 0.38, 0.75, 1.15, 0.62, steel));
            if (i == 1) {
                boxes.add(box(0.48, 1.0, 0.48, 0.53, 1.6, 0.53, wire));
                boxes.add(box(1.0, 0.45, 0.47, 1.9, 0.5, 0.53, wire));
            }
            if (i == 2) for (int r = 0; r < 5; r++) {
                double x = 1.15 + (r % 3) * 0.22, z = 0.3 + (r / 3) * 0.25;
                boxes.add(box(x, 0, z, x + 0.15, 0.04, z + 0.03, wire));
                boxes.add(box(x, 0, z + 0.12, x + 0.15, 0.04, z + 0.15, wire));
                boxes.add(box(x, 0, z, x + 0.03, 0.04, z + 0.15, wire));
                boxes.add(box(x + 0.12, 0, z, x + 0.15, 0.04, z + 0.15, wire));
            }
            mailFrames.add(boxes);
        }
        saveFrames(mailFrames, 28, out, "anim_chainmail");
        // 13. Tempering: the same blade on the anvil in each temper color.
        int[] temperColors = {0xE8C860, 0xC07838, 0x8A50B0, 0x3A68D8};
        var temperFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 4; i++) {
            var boxes = new java.util.ArrayList<Box>();
            anvil(boxes, anvilSide, anvilTop);
            blade(boxes, solid(mix(0xB8BCC4, temperColors[i], 0.65F), 60 + i), wood, 0.75);
            temperFrames.add(boxes);
        }
        saveFrames(temperFrames, 30, out, "anim_tempering");
        // 14. Masterwork: a finished sword, golden sparkles, the sword shining gold.
        BufferedImage gold = solid(0xFFD040, 70), goldBlade = solid(0xE8D890, 71);
        var markFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            anvil(boxes, anvilSide, anvilTop);
            blade(boxes, i == 2 ? goldBlade : steel, wood, 0.75);
            if (i >= 1) sparks(boxes, 0.6, 0.85, 0.5, gold, 20 + i);
            if (i == 2) boxes.add(box(0.3, 0.8, 0.49, 1.0, 0.81, 0.51, shine));
            markFrames.add(boxes);
        }
        saveFrames(markFrames, 30, out, "anim_masterwork");
        // 15. Smith skill: hammering with sparks, a rising stack of golden "level" bars, a better (shinier) blade.
        BufferedImage xpGreen = solid(0x80FF40, 80), goldBar = solid(0xFFD040, 81);
        var skillFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            anvil(boxes, anvilSide, anvilTop);
            boxes.add(box(0.3, 0.75, 0.42, 0.72, 0.8, 0.58, i == 2 ? steel : molten));
            if (i == 0) {
                hammer(boxes, 0.42, 0.8, wood, iron);
                sparks(boxes, 0.5, 0.82, 0.5, xpGreen, 30);
            }
            for (int b = 0; b <= i; b++) boxes.add(box(1.3, b * 0.25, 0.4, 1.6, b * 0.25 + 0.2, 0.6, goldBar));
            if (i == 2) boxes.add(box(0.35, 0.8, 0.49, 0.7, 0.81, 0.51, shine));
            skillFrames.add(boxes);
        }
        saveFrames(skillFrames, 30, out, "anim_skill");
        // 16. Decorative metalwork: bars, a chain, a lantern and a gate, each in a different metal color.
        BufferedImage cobaltTex = solid(0x3D5FC7, 90), bronzeTex = solid(0xCD7F32, 91), goldTex = solid(0xE1C16E, 92), mithrilTex = solid(0xB8E4F0, 93);
        BufferedImage glow = solid(0xFFC040, 94);
        var decorFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 4; i++) {
            var boxes = new java.util.ArrayList<Box>();
            if (i == 0) for (int b = 0; b < 4; b++) {
                boxes.add(box(0.1 + b * 0.27, 0, 0.45, 0.18 + b * 0.27, 1, 0.55, cobaltTex));
                if (b == 0) { boxes.add(box(0.1, 0.25, 0.47, 0.99, 0.31, 0.53, cobaltTex)); boxes.add(box(0.1, 0.7, 0.47, 0.99, 0.76, 0.53, cobaltTex)); }
            }
            if (i == 1) for (int l = 0; l < 5; l++) {
                double y = l * 0.2;
                boxes.add(l % 2 == 0 ? box(0.45, y, 0.4, 0.55, y + 0.22, 0.6, bronzeTex) : box(0.4, y, 0.45, 0.6, y + 0.22, 0.55, bronzeTex));
            }
            if (i == 2) {
                boxes.add(box(0.3, 0, 0.3, 0.7, 0.08, 0.7, goldTex));
                boxes.add(box(0.33, 0.08, 0.33, 0.67, 0.5, 0.67, glow));
                boxes.add(box(0.3, 0.5, 0.3, 0.7, 0.58, 0.7, goldTex));
                boxes.add(box(0.42, 0.58, 0.42, 0.58, 0.7, 0.58, goldTex));
            }
            if (i == 3) {
                boxes.add(box(0, 0, 0.42, 0.12, 0.9, 0.58, mithrilTex));
                boxes.add(box(1.38, 0, 0.42, 1.5, 0.9, 0.58, mithrilTex));
                boxes.add(box(0.12, 0.25, 0.45, 1.38, 0.35, 0.55, mithrilTex));
                boxes.add(box(0.12, 0.6, 0.45, 1.38, 0.7, 0.55, mithrilTex));
                boxes.add(box(0.7, 0.25, 0.45, 0.8, 0.7, 0.55, mithrilTex));
            }
            decorFrames.add(boxes);
        }
        saveFrames(decorFrames, 34, out, "anim_decor");
        // 17. Display blocks: wall mount, katana rack, armory rack, display case, pedestal, each with a sword.
        BufferedImage plank = solid(0xA8824E, 100), logTex = solid(0x6B5030, 101), glassTex = solid(0xD8F0F4, 102), stoneTex = solid(0x8A8A86, 103);
        BufferedImage swordTex = solid(0xC8CCD4, 104), gripTex = solid(0x5A3A22, 105);
        var displayFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 5; i++) {
            var boxes = new java.util.ArrayList<Box>();
            switch (i) {
                case 0 -> { // wall plank with a sword hanging across it
                    boxes.add(box(0, 0, 0, 0.12, 1, 1, stoneTex));
                    boxes.add(box(0.12, 0.2, 0.15, 0.2, 0.8, 0.85, plank));
                    boxes.add(box(0.2, 0.47, 0.25, 0.25, 0.53, 0.85, swordTex));
                    boxes.add(box(0.2, 0.46, 0.08, 0.25, 0.54, 0.25, gripTex));
                }
                case 1 -> { // katana rack: base, two posts, two swords lying
                    boxes.add(box(0, 0, 0.25, 1, 0.12, 0.75, plank));
                    boxes.add(box(0.1, 0.12, 0.4, 0.22, 0.75, 0.6, logTex));
                    boxes.add(box(0.78, 0.12, 0.4, 0.9, 0.75, 0.6, logTex));
                    for (int s = 0; s < 2; s++) {
                        double y = 0.33 + s * 0.3;
                        boxes.add(box(0.05, y, 0.47, 0.75, y + 0.05, 0.53, swordTex));
                        boxes.add(box(0.75, y, 0.47, 0.98, y + 0.05, 0.53, gripTex));
                    }
                }
                case 2 -> { // armory rack: back board and four standing swords
                    boxes.add(box(0, 0, 0, 1, 1, 0.12, plank));
                    boxes.add(box(0, 0, 0, 1, 0.1, 0.6, plank));
                    for (int s = 0; s < 4; s++) {
                        double x = 0.1 + s * 0.24;
                        boxes.add(box(x, 0.1, 0.3, x + 0.05, 0.75, 0.35, swordTex));
                        boxes.add(box(x, 0.75, 0.3, x + 0.05, 0.95, 0.35, gripTex));
                    }
                }
                case 3 -> { // display case: stone base, glass, a sword floating inside
                    boxes.add(box(0, 0, 0, 1, 0.12, 1, stoneTex));
                    boxes.add(box(0.4, 0.3, 0.48, 0.6, 0.85, 0.52, swordTex));
                    boxes.add(box(0.06, 0.12, 0.94, 0.94, 0.94, 1.0, glassTex));
                    boxes.add(box(0.94, 0.12, 0.06, 1.0, 0.94, 0.94, glassTex));
                    boxes.add(box(0, 0.94, 0, 1, 1, 1, stoneTex));
                }
                default -> { // pedestal with a sword standing point down
                    boxes.add(box(0.12, 0, 0.12, 0.88, 0.32, 0.88, stoneTex));
                    boxes.add(box(0.47, 0.3, 0.47, 0.53, 1.0, 0.53, swordTex));
                    boxes.add(box(0.35, 1.0, 0.45, 0.65, 1.05, 0.55, swordTex));
                    boxes.add(box(0.47, 1.05, 0.47, 0.53, 1.3, 0.53, gripTex));
                }
            }
            displayFrames.add(boxes);
        }
        saveFrames(displayFrames, 34, out, "anim_display");
        // 18. Legendary metals: the ores, a very hot furnace, the anvil, a winged chestplate and a crown.
        BufferedImage netherrack = solid(0x6A2A2A, 110), endStone = solid(0xDCDDA0, 111), fireOre = solid(0xFF4A10, 112), lightOre = solid(0xFFE27A, 113);
        BufferedImage wingTex = solid(0xC8B8FF, 114), crownTex = solid(0xFFD040, 115);
        var legendFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 4; i++) {
            var boxes = new java.util.ArrayList<Box>();
            if (i == 0) {
                boxes.add(cube(0, 0, 0, netherrack));
                boxes.add(box(0.2, 0.2, 0.99, 0.45, 0.45, 1.01, fireOre));
                boxes.add(box(0.55, 0.6, 0.99, 0.8, 0.8, 1.01, fireOre));
                boxes.add(cube(1, 0, 0, endStone));
                boxes.add(box(1.3, 0.3, 0.99, 1.55, 0.55, 1.01, lightOre));
                boxes.add(box(1.99, 0.5, 0.3, 2.01, 0.75, 0.55, lightOre));
            } else if (i == 1) {
                furnace(boxes, 3, 0, 1, 1, lit);
                boxes.add(box(1, 0, 1, 2, 1.7, 2, fireOre));
                sparks(boxes, 1.5, 1.8, 1.5, spark, 40);
            } else if (i == 2) {
                anvil(boxes, anvilSide, anvilTop);
                boxes.add(box(0.3, 0.75, 0.42, 0.72, 0.8, 0.58, lightOre));
                hammer(boxes, 0.42, 0.8, wood, iron);
                sparks(boxes, 0.5, 0.82, 0.5, lightOre, 41);
            } else {
                boxes.add(box(0.3, 0, 0.4, 0.7, 0.7, 0.6, wingTex));                  // chestplate
                boxes.add(box(-0.3, 0.2, 0.55, 0.3, 0.65, 0.6, wingTex));             // left wing
                boxes.add(box(0.7, 0.2, 0.55, 1.3, 0.65, 0.6, wingTex));              // right wing
                boxes.add(box(0.32, 0.9, 0.42, 0.68, 1.0, 0.58, crownTex));           // crown band
                for (int p = 0; p < 3; p++) boxes.add(box(0.34 + p * 0.12, 1.0, 0.47, 0.4 + p * 0.12, 1.1, 0.53, crownTex));
            }
            legendFrames.add(boxes);
        }
        saveFrames(legendFrames, 15, out, "anim_legendary");
        // 19. Interactive smithing bench: the blade, then guard and leather, rivets on the spark, the sword.
        BufferedImage benchTopTex = ImageIO.read(new File(blockDir, "smithing_bench_top.png"));
        BufferedImage benchSideTex = ImageIO.read(new File(blockDir, "smithing_bench_side.png"));
        BufferedImage leatherTex = solid(0x8A5A30, 120), guardTex = solid(0xC07838, 121);
        var benchFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 4; i++) {
            var boxes = new java.util.ArrayList<Box>();
            boxes.add(new Box(0, 0, 0, 1, 1, 1, benchTopTex, benchSideTex, benchSideTex));
            if (i < 3) boxes.add(box(0.3, 1.0, 0.46, 0.95, 1.03, 0.54, steel));                 // blade
            if (i >= 1 && i < 3) {
                boxes.add(box(0.2, 1.0, 0.3, 0.27, 1.04, 0.7, guardTex));                    // guard
                boxes.add(box(0.05, 1.0, 0.15, 0.25, 1.02, 0.3, leatherTex));                // leather
            }
            if (i == 2) {
                hammer(boxes, 0.25, 1.06, wood, iron);
                sparks(boxes, 0.25, 1.05, 0.5, spark, 50);
            }
            if (i == 3) blade(boxes, shine, wood, 1.0);
            benchFrames.add(boxes);
        }
        saveFrames(benchFrames, 30, out, "anim_bench");
        // 20. Archery: two limbs, the parts on the archery bench, the bow.
        BufferedImage archTopTex = ImageIO.read(new File(blockDir, "archery_bench_top.png")), archSideTex = ImageIO.read(new File(blockDir, "archery_bench_side.png"));
        BufferedImage stringTex = solid(0xEEEEEE, 130), limbTex = solid(0xB8BCC4, 131);
        var archFrames = new java.util.ArrayList<java.util.List<Box>>();
        for (int i = 0; i < 3; i++) {
            var boxes = new java.util.ArrayList<Box>();
            boxes.add(new Box(0, 0, 0, 1, 1, 1, archTopTex, archSideTex, archSideTex));
            if (i < 2) {
                boxes.add(box(0.15, 1.0, 0.3, 0.45, 1.04, 0.38, limbTex));
                boxes.add(box(0.55, 1.0, 0.3, 0.85, 1.04, 0.38, limbTex));
            }
            if (i == 1) {
                boxes.add(box(0.1, 1.0, 0.6, 0.9, 1.01, 0.62, stringTex));
                boxes.add(box(0.4, 1.0, 0.7, 0.6, 1.02, 0.85, solid(0x8A5A30, 132)));
            }
            if (i == 2) {
                boxes.add(box(0.48, 1.0, 0.1, 0.53, 1.06, 0.9, limbTex));        // the bow, standing on its side
                boxes.add(box(0.3, 1.0, 0.1, 0.33, 1.02, 0.9, stringTex));
                sparks(boxes, 0.5, 1.05, 0.5, spark, 60);
            }
            archFrames.add(boxes);
        }
        saveFrames(archFrames, 30, out, "anim_archery");
        System.out.println("Generated guide animations");
    }
}
