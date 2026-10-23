import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Turns a big generated picture (e.g. from ChatGPT/Codex) into a crisp Minecraft texture.
 *
 * Run from the project folder:
 *   java tools/ImportTexture.java <input.png> <output.png> [size=16] [colors=10] [crop=0]
 *
 * Steps: optional crop of a border (crop = fraction of each side, e.g. 0.05), shrink to size x size
 * by averaging each block of pixels (no blur between pixels), then reduce to a few colors with
 * k-means so it looks like vanilla pixel art. Transparent pixels stay transparent.
 */
public class ImportTexture {
    public static void main(String[] args) throws IOException {
        BufferedImage src = ImageIO.read(new File(args[0]));
        int size = args.length > 2 ? Integer.parseInt(args[2]) : 16;
        int colors = args.length > 3 ? Integer.parseInt(args[3]) : 10;
        double crop = args.length > 4 ? Double.parseDouble(args[4]) : 0;
        int x0 = (int) (src.getWidth() * crop), y0 = (int) (src.getHeight() * crop);
        int w = src.getWidth() - 2 * x0, h = src.getHeight() - 2 * y0;

        // 1. Average every block of source pixels into one output pixel.
        int[] out = new int[size * size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int sx0 = x0 + x * w / size, sx1 = x0 + (x + 1) * w / size;
                int sy0 = y0 + y * h / size, sy1 = y0 + (y + 1) * h / size;
                long r = 0, g = 0, b = 0, a = 0, n = 0;
                for (int sy = sy0; sy < sy1; sy++) {
                    for (int sx = sx0; sx < sx1; sx++) {
                        int p = src.getRGB(sx, sy);
                        int pa = p >>> 24;
                        a += pa;
                        r += ((p >> 16) & 0xFF) * pa;
                        g += ((p >> 8) & 0xFF) * pa;
                        b += (p & 0xFF) * pa;
                        n++;
                    }
                }
                if (a == 0 || a / n < 128) {
                    out[y * size + x] = 0;
                } else {
                    out[y * size + x] = 0xFF000000 | (int) (r / a) << 16 | (int) (g / a) << 8 | (int) (b / a);
                }
            }
        }

        // 2. Reduce to a small palette (k-means on the opaque pixels).
        List<int[]> pixels = new ArrayList<>();
        for (int p : out) if ((p >>> 24) != 0) pixels.add(new int[]{(p >> 16) & 0xFF, (p >> 8) & 0xFF, p & 0xFF});
        if (!pixels.isEmpty()) {
            int k = Math.min(colors, pixels.size());
            Random random = new Random(1);
            double[][] centers = new double[k][];
            for (int i = 0; i < k; i++) {
                int[] c = pixels.get(random.nextInt(pixels.size()));
                centers[i] = new double[]{c[0], c[1], c[2]};
            }
            for (int iter = 0; iter < 20; iter++) {
                double[][] sum = new double[k][3];
                int[] count = new int[k];
                for (int[] p : pixels) {
                    int best = nearest(centers, p);
                    for (int c = 0; c < 3; c++) sum[best][c] += p[c];
                    count[best]++;
                }
                for (int i = 0; i < k; i++) {
                    if (count[i] > 0) for (int c = 0; c < 3; c++) centers[i][c] = sum[i][c] / count[i];
                }
            }
            for (int i = 0; i < out.length; i++) {
                int p = out[i];
                if ((p >>> 24) == 0) continue;
                double[] c = centers[nearest(centers, new int[]{(p >> 16) & 0xFF, (p >> 8) & 0xFF, p & 0xFF})];
                out[i] = 0xFF000000 | (int) Math.round(c[0]) << 16 | (int) Math.round(c[1]) << 8 | (int) Math.round(c[2]);
            }
        }

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, size, size, out, 0, size);
        File file = new File(args[1]);
        file.getAbsoluteFile().getParentFile().mkdirs();
        ImageIO.write(img, "png", file);
        System.out.println("Saved " + file + " (" + size + "x" + size + ", " + colors + " colors)");
    }

    private static int nearest(double[][] centers, int[] p) {
        int best = 0;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < centers.length; i++) {
            double d = 0;
            for (int c = 0; c < 3; c++) d += (centers[i][c] - p[c]) * (centers[i][c] - p[c]);
            if (d < bestD) {
                bestD = d;
                best = i;
            }
        }
        return best;
    }
}
