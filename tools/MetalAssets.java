import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Recolors couragite's assets for a group of metals (gradient map by brightness): the 10 Nether metals or the 8 End metals.
 * The strongest of each group keep couragite's shimmer animation and get their accent color in the highlights.
 * Banners come from another metal's banner so the emblems differ.
 * Run: java tools/MetalAssets.java <nether|end> src/main/resources/assets/metallurgia <output dir> <dir with vanilla netherrack.png,
 * basalt_side.png, blackstone.png, end_stone.png> <preview png>   (then copy the output over src/main/resources/assets/metallurgia).
 */
public class MetalAssets {
    record M(String id, int color, int accent, boolean strong, String bannerFrom, String name) {}

    static final List<M> NETHER = List.of(
            new M("cindrite", 0x6B625C, 0xFFC780, false, "damascus_steel", "Cinzarita"),
            new M("basaltium", 0x45434E, 0xB4C5EC, false, "tungsten_carbide", "Basaltio"),
            new M("magmarite", 0xE0561B, 0xFFAD38, false, "ignite", "Magmarita"),
            new M("crimsonite", 0xB3123A, 0xFF7390, false, "furorite", "Carmesita"),
            new M("warpite", 0x169C8C, 0x71FFD0, false, "orichalcum", "Distorcita"),
            new M("lamentite", 0x5FC9D6, 0x9CEAFF, true, "umbrite", "Lamentita"),
            new M("pyrolite", 0xFF8A1E, 0xFFF1A2, true, "solarite", "Pirolita"),
            new M("necrosite", 0x3B2A33, 0x9CE5AF, true, "abyssite", "Necrosita"),
            new M("spectrite", 0xD8E6F0, 0xC1F8FF, true, "glacite", "Espectrita"),
            new M("tartarite", 0x7A0F0F, 0xFF7860, true, "couragite", "Tartarita"));

    static final List<M> END = List.of(
            new M("purpurite", 0xA66CC2, 0xE7B8FF, false, "aurorite", "Purpurita"),
            new M("chorusite", 0xE59AC0, 0xFFD8EC, false, "esperite", "Corusita"),
            new M("levitite", 0xBFE6EE, 0xF2FFFF, false, "mithril", "Levitita"),
            new M("nebulite", 0x5546B0, 0xB8A8FF, false, "eclipsite", "Nebulita"),
            new M("gravitite", 0x26223A, 0x8C7CFF, true, "adamantite", "Gravitita"),
            new M("stellarite", 0xF5DE86, 0xFFFBE0, true, "fulgurite", "Estelarita"),
            new M("chronite", 0x3FBFAE, 0xB8FFF2, true, "tempestite", "Cronita"),
            new M("draconite", 0x3A1640, 0xFF6BF0, true, "infernite", "Draconita"));

    static List<M> METALS;

    static Path src, out;

    public static void main(String[] a) throws Exception {
        boolean end = a[0].equals("end");
        METALS = end ? END : NETHER;
        src = Path.of(a[1]);
        out = Path.of(a[2]);
        Path vanilla = Path.of(a[3]);
        BufferedImage rock = read(vanilla.resolve(end ? "end_stone.png" : "netherrack.png"));
        List<BufferedImage[]> rows = new ArrayList<>();
        for (M m : METALS) {
            List<BufferedImage> cells = new ArrayList<>();
            // Inventory items (static).
            cells.add(tex("item/couragite_ingot", "item/" + m.id + "_ingot", m, false));
            cells.add(tex("item/couragite_nugget", "item/" + m.id + "_nugget", m, false));
            cells.add(tex("item/raw_couragite", "item/raw_" + m.id, m, false));
            cells.add(tex("item/crushed_couragite", "item/crushed_" + m.id, m, false));
            // Blocks.
            cells.add(tex("block/raw_couragite_block", "block/raw_" + m.id + "_block", m, false));
            cells.add(tex("block/mineral_v51/storage/couragite", "block/mineral_v51/storage/" + m.id, m, m.strong));
            copyMap("block/mineral_v51/storage/couragite_n", "block/mineral_v51/storage/" + m.id + "_n", m.strong);
            copyMap("block/mineral_v51/storage/couragite_s", "block/mineral_v51/storage/" + m.id + "_s", m.strong);
            // End stone is pale: a pale metal gets a darker vein there, or it would vanish.
            M vein = end && luma(m.color) > 0.55 ? new M(m.id, mix(m.color, 0x2A2238, 0.55), mix(m.accent, 0x2A2238, 0.3), m.strong, m.bannerFrom, m.name) : m;
            BufferedImage overlay = tex("block/mineral_v51/ores/couragite", "block/mineral_v51/ores/" + m.id, vein, m.strong);
            cells.add(over(rock, overlay));
            cells.add(tex("block/mineral_v51/banners/" + m.bannerFrom, "block/mineral_v51/banners/" + m.id, m, false));
            cells.add(tex("block/decor/couragite", "block/decor/" + m.id, m, false));
            cells.add(tex("block/decor/couragite_glow", "block/decor/" + m.id + "_glow", m, false));
            cells.add(tex("block/specimen/couragite", "block/specimen/" + m.id, m, false));
            if (m.id.equals("basaltium")) {
                cells.add(over(read(vanilla.resolve("basalt_side.png")), overlay));
                cells.add(over(read(vanilla.resolve("blackstone.png")), overlay));
            }
            models(m);
            rows.add(cells.toArray(new BufferedImage[0]));
        }
        preview(rows, Path.of(a[4]));
        System.out.println("OK " + METALS.size() + " metals -> " + out);
    }

    static BufferedImage read(Path p) throws Exception {
        BufferedImage i = ImageIO.read(p.toFile());
        BufferedImage c = new BufferedImage(i.getWidth(), i.getHeight(), BufferedImage.TYPE_INT_ARGB);
        c.getGraphics().drawImage(i, 0, 0, null);
        return c;
    }

    static Path texPath(Path root, String name) {
        return root.resolve("textures/" + name + ".png");
    }

    /** Recolors one texture, writes it (whole strip if animated, else frame 0) and returns frame 0 for the preview. */
    static BufferedImage tex(String from, String to, M m, boolean animated) throws Exception {
        BufferedImage s = read(texPath(src, from));
        int w = s.getWidth(), h = animated ? s.getHeight() : Math.min(s.getHeight(), w);
        double lo = 1, hi = 0;
        double[] lum = new double[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int p = s.getRGB(x, y);
            double l = luma(p);
            lum[y * w + x] = l;
            if ((p >>> 24) > 0) { lo = Math.min(lo, l); hi = Math.max(hi, l); }
        }
        BufferedImage d = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int p = s.getRGB(x, y);
            int alpha = p >>> 24;
            if (alpha == 0) continue;
            double t = hi > lo ? (lum[y * w + x] - lo) / (hi - lo) : 0.5;
            d.setRGB(x, y, (alpha << 24) | ramp(t, m));
        }
        Path o = texPath(out, to);
        Files.createDirectories(o.getParent());
        ImageIO.write(d, "png", o.toFile());
        Path meta = Path.of(texPath(src, from) + ".mcmeta");
        if (animated && h > w && Files.exists(meta)) Files.copy(meta, Path.of(o + ".mcmeta"), StandardCopyOption.REPLACE_EXISTING);
        return d.getSubimage(0, 0, w, Math.min(h, w));
    }

    /** Normal and specular maps describe the shape, not the color: copied (frame 0 only when not animated). */
    static void copyMap(String from, String to, boolean animated) throws Exception {
        BufferedImage s = read(texPath(src, from));
        int w = s.getWidth();
        BufferedImage d = animated ? s : s.getSubimage(0, 0, w, Math.min(w, s.getHeight()));
        Path o = texPath(out, to);
        Files.createDirectories(o.getParent());
        ImageIO.write(d, "png", o.toFile());
        Path meta = Path.of(texPath(src, from) + ".mcmeta");
        if (animated && s.getHeight() > w && Files.exists(meta)) Files.copy(meta, Path.of(o + ".mcmeta"), StandardCopyOption.REPLACE_EXISTING);
    }

    static double luma(int p) {
        return (0.299 * ((p >> 16) & 255) + 0.587 * ((p >> 8) & 255) + 0.114 * (p & 255)) / 255.0;
    }

    /** Dark edge -> metal color -> light; the strong metals end in their accent color. */
    static int ramp(double t, M m) {
        int base = m.color;
        int shadow = mix(scale(base, 0.32), 0x15141D, 0.35);
        int light = m.strong ? mix(m.accent, 0xFFFFFF, 0.15) : mix(base, 0xFFFFFF, 0.55);
        double mid = 0.55;
        return t < mid ? mix(shadow, base, t / mid) : mix(base, light, (t - mid) / (1 - mid));
    }

    static int scale(int c, double f) {
        return rgb(((c >> 16) & 255) * f, ((c >> 8) & 255) * f, (c & 255) * f);
    }

    static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        return rgb(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t, ((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t,
                (a & 255) * (1 - t) + (b & 255) * t);
    }

    static int rgb(double r, double g, double b) {
        return (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    static int clamp(double v) {
        return (int) Math.max(0, Math.min(255, Math.round(v)));
    }

    static BufferedImage over(BufferedImage base, BufferedImage top) {
        BufferedImage c = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = c.createGraphics();
        g.drawImage(base, 0, 0, 16, 16, null);
        g.drawImage(top, 0, 0, 16, 16, null);
        g.dispose();
        return c;
    }

    /** The decor and specimen models: couragite's, pointed at the metal's own textures. */
    static void models(M m) throws Exception {
        for (String dir : List.of("decor", "specimen")) {
            try (var files = Files.list(src.resolve("models/block/" + dir))) {
                for (Path f : files.filter(p -> p.getFileName().toString().startsWith("couragite_")).toList()) {
                    String json = Files.readString(f).replace("metallurgia:block/" + dir + "/couragite", "metallurgia:block/" + dir + "/" + m.id);
                    Path o = out.resolve("models/block/" + dir + "/" + f.getFileName().toString().replace("couragite", m.id));
                    Files.createDirectories(o.getParent());
                    Files.writeString(o, json);
                }
            }
        }
    }

    static void preview(List<BufferedImage[]> rows, Path file) throws Exception {
        String[] heads = {"Lingote", "Pepita", "Bruto", "Po", "Bloco bruto", "Bloco", "Minerio", "Estandarte", "Decor", "Brilho", "Amostra", "Em basalto", "Em pedra-negra"};
        int z = 6, cell = 16 * z, pad = 10, label = 120, top = 30;
        int cols = 0;
        for (BufferedImage[] r : rows) cols = Math.max(cols, r.length);
        int width = label + cols * (cell + pad), height = top + rows.size() * (cell + pad);
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0x2B2B30));
        g.fillRect(0, 0, width, height);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(Color.WHITE);
        for (int c = 0; c < heads.length; c++) g.drawString(heads[c], label + c * (cell + pad), 20);
        for (int r = 0; r < rows.size(); r++) {
            M m = METALS.get(r);
            int y = top + r * (cell + pad);
            g.setColor(m.strong ? new Color(0xFFD86B) : Color.WHITE);
            g.drawString((r + 1) + ". " + m.name, 8, y + cell / 2);
            BufferedImage[] cells = rows.get(r);
            int c = 0;
            for (int i = 0; i < cells.length; i++) {
                BufferedImage t = cells[i];
                int x = label + c * (cell + pad);
                g.setColor(new Color(0x3A3A40));
                g.fillRect(x, y, cell, cell);
                g.drawImage(t, x, y, cell, cell * t.getHeight() / t.getWidth(), null);
                c++;
            }
        }
        g.dispose();
        ImageIO.write(img, "png", file.toFile());
    }
}
