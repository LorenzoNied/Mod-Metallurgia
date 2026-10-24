import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

/**
 * Cuts the pieces out of a concept sheet (a grid of drawings with a name under each one, like the
 * ones made with ChatGPT/Codex) and saves each one as a square sprite (32x32, or -Dsize=64) with a transparent background.
 *
 * Run from the project folder:
 *   java tools/ExtractSprites.java <sheet.png> <output folder> <name1> <name2> ...   (names in reading order)
 *
 * How: finds the grid lines, then in each cell removes the background color, keeps the big drawing
 * (the letters of the label are small separate blobs, so they are dropped), and shrinks it to 32x32
 * by taking the center pixel of each block (keeps pixel art crisp). Handle down, centered.
 */
public class ExtractSprites {
    /** Sprite size: 32 by default, or e.g. java -Dsize=64 tools/ExtractSprites.java ... for the detailed sheets. */
    static final int SIZE = Integer.getInteger("size", 32);

    public static void main(String[] args) throws IOException {
        BufferedImage sheet = ImageIO.read(new File(args[0]));
        File out = new File(args[1]);
        out.mkdirs();
        List<Integer> rows = lines(sheet, true), cols = lines(sheet, false);
        // -Dgrid=5x3: the drawings may cover parts of the inner lines, so only trust the outer frame
        // and split it evenly into the given number of columns and rows.
        String grid = System.getProperty("grid");
        if (grid != null) {
            int nc = Integer.parseInt(grid.split("x")[0]), nr = Integer.parseInt(grid.split("x")[1]);
            rows = even(rows.get(0), rows.get(rows.size() - 1), nr);
            cols = even(cols.get(0), cols.get(cols.size() - 1), nc);
        }
        System.out.println("Grid: " + (cols.size() - 1) + " x " + (rows.size() - 1));
        int index = 2;
        for (int r = 0; r + 1 < rows.size() && index < args.length; r++) {
            for (int c = 0; c + 1 < cols.size() && index < args.length; c++) {
                BufferedImage sprite = cell(sheet, cols.get(c) + 4, rows.get(r) + 4, cols.get(c + 1) - 4, rows.get(r + 1) - 4);
                ImageIO.write(sprite, "png", new File(out, args[index] + ".png"));
                index++;
            }
        }
        System.out.println("Saved " + (index - 2) + " sprites to " + out);
    }

    static List<Integer> even(int from, int to, int parts) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i <= parts; i++) list.add(from + (to - from) * i / parts);
        return list;
    }

    /** Positions of the grid lines: rows (or columns) where most pixels are the gray line color. */
    static List<Integer> lines(BufferedImage img, boolean horizontal) {
        int length = horizontal ? img.getHeight() : img.getWidth();
        int across = horizontal ? img.getWidth() : img.getHeight();
        List<Integer> found = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            int gray = 0;
            for (int j = 0; j < across; j++) {
                int p = horizontal ? img.getRGB(j, i) : img.getRGB(i, j);
                int r = (p >> 16) & 0xFF, g = (p >> 8) & 0xFF, b = p & 0xFF;
                if (Math.abs(r - g) < 18 && Math.abs(g - b) < 18 && r > 110 && r < 190) gray++;
            }
            if (gray > across * 0.6) {
                if (found.isEmpty() || i - found.get(found.size() - 1) > 20) found.add(i);
                else found.set(found.size() - 1, i); // a thick line: keep its last row
            }
        }
        return found;
    }

    static BufferedImage cell(BufferedImage sheet, int x0, int y0, int x1, int y1) {
        int w = x1 - x0, h = y1 - y0;
        int bg = sheet.getRGB(x0 + 2, y0 + 2);
        boolean[][] fg = new boolean[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) fg[y][x] = distance(sheet.getRGB(x0 + x, y0 + y), bg) > 60;
        }
        // Connected blobs: keep the largest and any blob at least 12% of its size.
        int[][] label = new int[h][w];
        List<Integer> sizes = new ArrayList<>();
        sizes.add(0);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (!fg[y][x] || label[y][x] != 0) continue;
                int id = sizes.size(), count = 0;
                ArrayDeque<int[]> queue = new ArrayDeque<>();
                queue.add(new int[]{x, y});
                label[y][x] = id;
                while (!queue.isEmpty()) {
                    int[] p = queue.poll();
                    count++;
                    for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}}) {
                        int nx = p[0] + d[0], ny = p[1] + d[1];
                        if (nx >= 0 && ny >= 0 && nx < w && ny < h && fg[ny][nx] && label[ny][nx] == 0) {
                            label[ny][nx] = id;
                            queue.add(new int[]{nx, ny});
                        }
                    }
                }
                sizes.add(count);
            }
        }
        int largest = 0, largestId = 0;
        for (int i = 0; i < sizes.size(); i++) {
            if (sizes.get(i) > largest) {
                largest = sizes.get(i);
                largestId = i;
            }
        }
        // The label is written under the drawing: blobs starting below the main drawing's bottom are letters.
        int mainBottom = 0;
        int[] top = new int[sizes.size()];
        java.util.Arrays.fill(top, Integer.MAX_VALUE);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (label[y][x] == largestId) mainBottom = y;
                if (label[y][x] != 0) top[label[y][x]] = Math.min(top[label[y][x]], y);
            }
        }
        int bx0 = w, by0 = h, bx1 = 0, by1 = 0;
        boolean[][] keep = new boolean[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (label[y][x] != 0 && sizes.get(label[y][x]) >= largest * 0.12 && top[label[y][x]] <= mainBottom) {
                    keep[y][x] = true;
                    bx0 = Math.min(bx0, x); by0 = Math.min(by0, y); bx1 = Math.max(bx1, x); by1 = Math.max(by1, y);
                }
            }
        }
        // Shrink the drawing's box to fit 32x32 (same scale on both axes), handle at the bottom, centered.
        BufferedImage sprite = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        int bw = bx1 - bx0 + 1, bh = by1 - by0 + 1;
        double scale = Math.max(bw, bh) / (double) SIZE;
        int ow = (int) Math.round(bw / scale), oh = (int) Math.round(bh / scale);
        int ox = (SIZE - ow) / 2, oy = SIZE - oh;
        for (int y = 0; y < oh; y++) {
            for (int x = 0; x < ow; x++) {
                int sx = bx0 + (int) ((x + 0.5) * scale), sy = by0 + (int) ((y + 0.5) * scale);
                if (sx > bx1 || sy > by1 || !keep[sy][sx]) continue;
                sprite.setRGB(ox + x, oy + y, 0xFF000000 | sheet.getRGB(x0 + sx, y0 + sy));
            }
        }
        return sprite;
    }

    static int distance(int a, int b) {
        int dr = ((a >> 16) & 0xFF) - ((b >> 16) & 0xFF), dg = ((a >> 8) & 0xFF) - ((b >> 8) & 0xFF), db = (a & 0xFF) - (b & 0xFF);
        return (int) Math.sqrt(dr * dr + dg * dg + db * db);
    }
}
