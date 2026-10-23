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
            // alloys: no ore (empty rock list), no raw ore
            {"bronze", 0xCD7F32, ""},
            {"brass", 0xE1C16E, ""},
            {"electrum", 0xE6D98A, ""},
            {"steel", 0x8C929A, ""},
            {"nickel_steel", 0xA7ADA8, ""},
            {"tungsten_carbide", 0x3E4047, ""},
            {"aurorite", 0xB58CFF, ""},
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
                int color = mortar ? shade(mortarColor, (random.nextFloat() - 0.5F) * 0.1F)
                        : shade(brickColor, (random.nextFloat() - 0.5F) * 0.18F + (y % 4 == 0 ? 0.08F : 0));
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

        // Bellows: wooden boards with a leather bag; the mechanical one is iron with rivets.
        for (boolean mechanical : new boolean[]{false, true}) {
            String prefix = mechanical ? "mechanical_bellows" : "bellows";
            int wood = mechanical ? 0x8A8A90 : 0x8B6A3E;
            int leather = mechanical ? 0x5A3A26 : 0x7A4A2A;
            BufferedImage side = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            BufferedImage front = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            BufferedImage top = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    boolean board = y < 3 || y > 12;
                    boolean fold = !board && (y - 3) % 3 == 0;
                    int c = board ? shade(wood, (random.nextFloat() - 0.5F) * 0.15F)
                            : shade(leather, fold ? -0.3F : (random.nextFloat() - 0.5F) * 0.12F);
                    side.setRGB(x, y, opaque(c));
                    // Front: the nozzle in the middle.
                    boolean nozzle = x >= 6 && x <= 9 && y >= 5 && y <= 10;
                    front.setRGB(x, y, opaque(nozzle ? (x == 6 || x == 9 || y == 5 || y == 10 ? 0x2A2A2A : 0x111111) : c));
                    boolean rivet = mechanical && (x == 2 || x == 13) && (y == 2 || y == 13);
                    top.setRGB(x, y, opaque(rivet ? 0xD0D0D0 : shade(wood, (random.nextFloat() - 0.5F) * 0.15F + (x % 4 == 3 ? -0.2F : 0))));
                }
            }
            save(side, new File(blockDir, prefix + "_side.png"));
            save(front, new File(blockDir, prefix + "_front.png"));
            save(top, new File(blockDir, prefix + "_top.png"));
        }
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
}
