import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.regex.Pattern;

/**
 * LabPBR 1.3 maps for the vanilla block textures, by material (name rules, first match wins).
 * _s: R smoothness, G F0 (0-229 dielectric, 230 iron, 231 gold, 234 copper, 255 albedo metal), B porosity (0-64) / SSS (65-255), A emission (0-254, 255 none).
 * _n: RG normal (OpenGL, from the brightness as height), B AO, A height (255: flat, no parallax).
 * Usage: java Pbr.java <vanilla block dir> <out dir> [preview.png name,name,...]
 */
public class Pbr {
    enum Kind { PLAIN, EMIT, ORE, MIXED_IRON, PATINA, SKIP }
    record Mat(int smooth, int f0, int pore, double bump, Kind kind, int speckSmooth, int speckF0, int emitFrom) {}
    record Rule(Pattern p, Mat m) {}
    static final List<Rule> RULES = new ArrayList<>();
    static void r(String regex, int smooth, int f0, int pore, double bump) { r(regex, smooth, f0, pore, bump, Kind.PLAIN, 0, 0, 0); }
    static void r(String regex, int smooth, int f0, int pore, double bump, Kind k, int ss, int sf, int emit) {
        RULES.add(new Rule(Pattern.compile(regex), new Mat(smooth, f0, pore, bump, k, ss, sf, emit)));
    }
    static void emit(String regex, int smooth, int from) { r(regex, smooth, 10, 0, 0.6, Kind.EMIT, 0, 0, from); }
    static void ore(String regex, int ss, int sf) { r(regex, 45, 10, 30, 1.1, Kind.ORE, ss, sf, 0); }

    static {
        r("^(destroy_|debug|water_|structure_block|jigsaw|barrier).*", 0, 0, 0, 0, Kind.SKIP, 0, 0, 0);
        // Light sources: only their bright pixels glow (emitFrom = brightness where the glow starts).
        emit("^(glowstone|sea_lantern|shroomlight|.*froglight.*|lava_still|lava_flow|nether_portal|fire_\\d|soul_fire_\\d|campfire_fire|soul_campfire_fire|beacon|end_rod|conduit)$", 120, 60);
        emit("^(magma|redstone_lamp_on|jack_o_lantern|.*_on|campfire_log_lit|soul_campfire_log_lit|.*torch|.*lantern|.*candle_lit|cave_vines.*lit|glow_lichen|crying_obsidian|respawn_anchor_(side[1-4]|top)|.*copper_bulb_lit.*|.*_emissive|sculk_catalyst_.*bloom|creaking_heart.*awake|end_portal_frame_eye|ochre_froglight.*|redstone_torch)$", 100, -150);
        // Metals.
        r("^(iron_block|iron_door_.*|iron_trapdoor|heavy_core)$", 190, 230, 0, 0.5);
        r("^(iron_bars|iron_chain|anvil.*|chipped_anvil_top|damaged_anvil_top|cauldron_.*|hopper_.*|chain)$", 150, 230, 0, 0.6);
        r("^(rail|rail_corner|activator_rail.*|detector_rail.*|powered_rail.*|lantern|soul_lantern|lever|tripwire_hook|blast_furnace_.*|smithing_table_.*|stonecutter_saw)$", 150, 230, 0, 0.7, Kind.MIXED_IRON, 0, 0, 0);
        r("^(gold_block|bell_.*)$", 200, 231, 0, 0.5);
        r("^raw_gold_block$", 90, 231, 0, 1.0);
        r("^raw_iron_block$", 80, 230, 0, 1.0);
        r("^raw_copper_block$", 85, 234, 0, 1.0);
        r("^netherite_block$", 170, 255, 0, 0.5);
        r("^(copper_block|cut_copper|chiseled_copper|copper_(bars|chain|door_.*|trapdoor|grate|bulb.*)|lightning_rod.*)$", 180, 234, 0, 0.5);
        r("^exposed_.*$", 130, 234, 0, 0.6, Kind.PATINA, 0, 0, 0);
        r("^weathered_.*$", 100, 234, 0, 0.7, Kind.PATINA, 0, 0, 0);
        r("^oxidized_.*$", 60, 20, 10, 0.8);
        r("^gilded_blackstone$", 50, 10, 20, 1.0, Kind.ORE, 190, 231, 0);
        // Ores: the specks (pixels unlike the stone around them) get the mineral's material.
        ore("^(deepslate_)?iron_ore$", 150, 230);
        ore("^(deepslate_|nether_)?gold_ore$", 180, 231);
        ore("^(deepslate_)?copper_ore$", 160, 234);
        ore("^(deepslate_)?diamond_ore$", 225, 44);
        ore("^(deepslate_)?emerald_ore$", 215, 15);
        ore("^(deepslate_)?lapis_ore$", 180, 12);
        ore("^(deepslate_)?redstone_ore$", 160, 10);
        ore("^(deepslate_)?coal_ore$", 120, 10);
        ore("^nether_quartz_ore$", 180, 12);
        ore("^ancient_debris_.*$", 120, 20);
        // Gems, glass and other smooth things.
        r("^diamond_block$", 230, 44, 0, 0.4);
        r("^emerald_block$", 220, 15, 0, 0.4);
        r("^lapis_block$", 160, 12, 0, 0.6);
        r("^(amethyst_block|budding_amethyst|amethyst_cluster|.*_amethyst_bud|calibrated_sculk_sensor_amethyst)$", 200, 14, 0, 0.5);
        r("^(redstone_block|coal_block)$", 120, 10, 0, 0.7);
        r("^(quartz_.*|chiseled_quartz.*)$", 175, 12, 0, 0.4);
        r("^obsidian$", 215, 10, 0, 0.5);
        r("^(.*glass.*)$", 240, 10, 0, 0.0);
        r("^(ice|frosted_ice_\\d)$", 235, 5, 0, 0.0);
        r("^(packed_ice|blue_ice)$", 205, 5, 0, 0.3);
        r("^(honey_block_.*|slime_block)$", 215, 8, 200, 0.2);
        r("^(resin_block|resin_bricks|chiseled_resin_bricks|resin_clump)$", 170, 9, 160, 0.6);
        r("^.*_glazed_terracotta$", 200, 12, 0, 0.3);
        r("^.*_concrete_powder$", 20, 10, 50, 0.9);
        r("^.*_concrete$", 130, 10, 5, 0.3);
        r("^(.*_)?terracotta$", 70, 10, 25, 0.6);
        r("^(.*_)?shulker_box(_.*)?$", 170, 12, 0, 0.4);
        r("^(prismarine.*|dark_prismarine)$", 150, 12, 5, 0.7);
        r("^(polished_.*|smooth_.*|sandstone_top|red_sandstone_top|calcite|lodestone_.*)$", 150, 12, 10, 0.5);
        r("^(purpur_.*)$", 140, 12, 10, 0.6);
        r("^(chiseled_.*|deepslate_tiles|cracked_deepslate_tiles|cut_.*sandstone)$", 105, 11, 15, 0.9);
        // Wool, beds and cloth.
        r("^(.*_wool|.*_bed_.*|.*carpet.*|straw_bed.*)$", 10, 4, 0, 0.8);
        // Snow.
        r("^(snow|powder_snow|grass_block_snow)$", 80, 8, 230, 0.6);
        // Plants: light shines through (subsurface scattering).
        r("^(.*leaves.*|.*grass.*|.*fern.*|.*sapling|.*flower.*|.*tulip|.*rose.*|.*daisy|.*orchid|allium|azure_bluet|poppy|dandelion|golden_dandelion|cornflower|lily.*|lilac_.*|peony_.*|.*vines.*|kelp.*|seagrass|.*roots.*|.*sprouts|.*bush.*|pink_petals.*|leaf_litter|.*moss.*|.*dripleaf.*|azalea.*|flowering_azalea.*|.*propagule.*|nether_wart_stage\\d|.*_stage\\d|.*_stage_\\d|.*stem|.*eyeblossom|spore_blossom.*|sugar_cane|sweet_berry.*|cactus.*|bamboo_stage0|bamboo_.*leaf.*|bamboo_large_leaves|melon_side|melon_top|pumpkin_.*|carved_pumpkin|chorus_.*|hanging_roots|cocoa_stage\\d|pitcher.*|torchflower.*|wither_rose|firefly_bush|short_dry_grass|tall_dry_grass|dead_bush|bush|sea_pickle|.*coral.*|frogspawn|mushroom_.*|.*_mushroom|.*fungus|crimson_nylium.*|warped_nylium.*|.*_wart_block|shelf_mushroom.*)$", 60, 10, 180, 0.5);
        // Wood.
        r("^(.*_planks|.*mosaic)$", 60, 10, 20, 0.9);
        r("^(stripped_.*)$", 85, 10, 15, 0.9);
        r("^((oak|spruce|birch|jungle|acacia|dark_oak|mangrove|cherry|bamboo|crimson|warped|pale_oak|poplar)_.*|bookshelf|chiseled_bookshelf.*|barrel_.*|crafting_table_.*|cartography_table_.*|fletching_table_.*|loom_.*|lectern_.*|composter_.*|note_block|jukebox_.*|ladder|scaffolding_.*|beehive_.*|bee_nest_.*|chest.*)$", 55, 10, 20, 1.0);
        // Earth.
        r("^(dirt|coarse_dirt|rooted_dirt|farmland|dirt_path_.*|mud|packed_mud|mud_bricks|gravel|sand|red_sand|soul_sand|soul_soil|podzol_.*|mycelium_.*|suspicious_.*)$", 15, 8, 55, 1.0);
        r("^farmland_moist$", 70, 10, 30, 1.0);
        r("^clay$", 70, 10, 30, 0.6);
        // Stones (the rest).
        r("^(stone_bricks|.*stone_bricks|.*_bricks|bricks|end_stone_bricks)$", 70, 11, 20, 1.1);
        r("^(cobblestone|mossy_cobblestone|cobbled_deepslate)$", 30, 10, 25, 1.3);
        r("^(stone|andesite|diorite|granite|deepslate.*|tuff.*|basalt_.*|blackstone.*|dripstone_block|pointed_dripstone.*|end_stone|sandstone.*|red_sandstone.*|bedrock|cinnabar.*|sulfur.*|potent_sulfur)$", 50, 10, 20, 1.1);
        r("^netherrack$", 40, 10, 25, 1.2);
        // Anything else: like vanilla, rough and barely shiny.
        r(".*", 40, 10, 25, 0.9);
    }

    static Mat mat(String name) {
        for (Rule r : RULES) if (r.p.matcher(name).matches()) return r.m;
        throw new IllegalStateException(name);
    }

    static int lum(int p) { return ((p >> 16 & 255) * 3 + (p >> 8 & 255) * 6 + (p & 255)) / 10; }
    static double sat(int p) {
        int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255, mx = Math.max(r, Math.max(g, b)), mn = Math.min(r, Math.min(g, b));
        return mx == 0 ? 0 : (mx - mn) / (double) mx;
    }
    static int clamp(double v, int lo, int hi) { return (int) Math.max(lo, Math.min(hi, Math.round(v))); }

    public static void main(String[] a) throws Exception {
        File in = new File(a[0]), out = new File(a[1]);
        out.mkdirs();
        Map<String, Integer> counts = new TreeMap<>();
        int n = 0;
        for (File f : Objects.requireNonNull(in.listFiles((d, s) -> s.endsWith(".png")))) {
            String name = f.getName().replace(".png", "");
            if (name.endsWith("_s") || name.endsWith("_n")) continue;
            Mat m = mat(name);
            if (m.kind == Kind.SKIP) continue;
            BufferedImage img = ImageIO.read(f);
            BufferedImage[] maps = maps(img, m);
            ImageIO.write(maps[0], "png", new File(out, name + "_s.png"));
            ImageIO.write(maps[1], "png", new File(out, name + "_n.png"));
            String key = m.kind + " s" + m.smooth + " f" + m.f0;
            counts.merge(m.kind == Kind.PLAIN ? (m.f0 >= 230 ? "metal" : m.pore > 64 ? "sss" : m.smooth >= 150 ? "smooth" : "rough") : m.kind.name(), 1, Integer::sum);
            n++;
        }
        System.out.println(n + " textures " + counts);
        if (a.length > 3) preview(in, out, a[2], a[3].split(","));
    }

    static BufferedImage[] maps(BufferedImage img, Mat m) {
        int w = img.getWidth(), h = img.getHeight(), fh = Math.min(w, h); // animations: frames stacked, each w x w
        BufferedImage s = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB), nm = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        // The usual color of the texture (median of the opaque pixels), to find the specks of an ore.
        List<Integer> rs = new ArrayList<>(), gs = new ArrayList<>(), bs = new ArrayList<>();
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int p = img.getRGB(x, y);
            if ((p >>> 24) < 128) continue;
            rs.add(p >> 16 & 255); gs.add(p >> 8 & 255); bs.add(p & 255);
        }
        Collections.sort(rs); Collections.sort(gs); Collections.sort(bs);
        int mr = rs.isEmpty() ? 0 : rs.get(rs.size() / 2), mg = gs.isEmpty() ? 0 : gs.get(gs.size() / 2), mb = bs.isEmpty() ? 0 : bs.get(bs.size() / 2);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int p = img.getRGB(x, y), alpha = p >>> 24, l = lum(p);
            if (alpha == 0) { s.setRGB(x, y, 0xFF000000); nm.setRGB(x, y, 0xFF8080FF); continue; }
            int smooth = m.smooth, f0 = m.f0, pore = m.pore, emit = 255;
            double shade = 0.8 + 0.4 * (l / 255.0); // dark cracks are rougher
            switch (m.kind) {
                case EMIT -> { // a negative start: only colored pixels glow (the flame, not the stone around it)
                    int from = Math.abs(m.emitFrom);
                    if (l >= from && (m.emitFrom > 0 || sat(p) > 0.35)) emit = clamp(30 + 224 * (l - from) / (double) Math.max(1, 255 - from), 1, 254);
                }
                case ORE -> {
                    int d = Math.abs((p >> 16 & 255) - mr) + Math.abs((p >> 8 & 255) - mg) + Math.abs((p & 255) - mb);
                    if (d > 70) { smooth = m.speckSmooth; f0 = m.speckF0; pore = 0; }
                }
                case MIXED_IRON -> { if (sat(p) > 0.22) { smooth = 55; f0 = 10; pore = 20; } }
                case PATINA -> {
                    int r = p >> 16 & 255, g = p >> 8 & 255;
                    if (g >= r) { smooth = 55; f0 = 20; pore = 10; } // the green patina is not metal any more
                }
                default -> {}
            }
            boolean metal = f0 >= 230;
            int sm = clamp(smooth * (metal ? 0.9 + 0.2 * l / 255.0 : shade), 0, 255);
            s.setRGB(x, y, (emit << 24) | (sm << 16) | (f0 << 8) | (metal ? 0 : pore));
            // Normal from the brightness around (wrapping inside the frame).
            int frame = y / fh * fh, fy = y - frame;
            double hl = lum(img.getRGB((x - 1 + w) % w, y)) / 255.0, hr = lum(img.getRGB((x + 1) % w, y)) / 255.0;
            double hu = lum(img.getRGB(x, frame + (fy - 1 + fh) % fh)) / 255.0, hd = lum(img.getRGB(x, frame + (fy + 1) % fh)) / 255.0;
            double nx = -(hr - hl) * m.bump, ny = (hd - hu) * m.bump, nz = 1;
            double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
            int nr = clamp((nx / len * 0.5 + 0.5) * 255, 0, 255), ng = clamp((ny / len * 0.5 + 0.5) * 255, 0, 255);
            int ao = clamp(255 - (1 - l / 255.0) * 60 * Math.min(1, m.bump), 0, 255);
            nm.setRGB(x, y, (255 << 24) | (nr << 16) | (ng << 8) | ao);
        }
        return new BufferedImage[]{s, nm};
    }

    /** Rows: albedo | smoothness | metal/F0 | emission | normal, 8x. */
    static void preview(File in, File out, String file, String[] names) throws Exception {
        int z = 8, cell = 16 * z, gap = 6, cols = 5;
        BufferedImage sheet = new BufferedImage(cols * (cell + gap) + 140, names.length * (cell + gap), BufferedImage.TYPE_INT_RGB);
        var g = sheet.createGraphics();
        g.setColor(new java.awt.Color(40, 40, 46)); g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        for (int i = 0; i < names.length; i++) {
            BufferedImage alb = ImageIO.read(new File(in, names[i] + ".png")), s = ImageIO.read(new File(out, names[i] + "_s.png")), nmap = ImageIO.read(new File(out, names[i] + "_n.png"));
            int y0 = i * (cell + gap);
            g.setColor(java.awt.Color.WHITE); g.drawString(names[i], 4, y0 + cell / 2);
            for (int c = 0; c < cols; c++) {
                int x0 = 140 + c * (cell + gap);
                for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
                    int a = alb.getRGB(x, y), sp = s.getRGB(x, y), v;
                    v = switch (c) {
                        case 0 -> (a >>> 24) < 128 ? 0x202024 : a & 0xFFFFFF;
                        case 1 -> gray(sp >> 16 & 255);
                        case 2 -> (sp >> 8 & 255) >= 230 ? 0xE0B040 : gray((sp >> 8 & 255) * 4);
                        case 3 -> (sp >>> 24) == 255 ? 0x000000 : 0xFF8020 & (gray(sp >>> 24) | 0xFF0000);
                        default -> nmap.getRGB(x, y) & 0xFFFF00 | 0xFF;
                    };
                    g.setColor(new java.awt.Color(v)); g.fillRect(x0 + x * z, y0 + y * z, z, z);
                }
            }
        }
        ImageIO.write(sheet, "png", new File(file));
    }
    static int gray(int v) { v = Math.max(0, Math.min(255, v)); return v << 16 | v << 8 | v; }
}
