package com.metallurgia.forge;

/**
 * The shape of the fuel heaped in a 3x3 bed, shared by the server (where a player's look lands on a piece lying on it)
 * and HearthRenderer (which draws it): a dome of 2-pixel columns over the bed's inside, a little uneven, wider and
 * taller as the pile grows. Pieces to reheat lie on it at the height of the columns under them.
 */
public final class BedHeap {
    /** The bed's inside, pixels from the middle block's corner, in columns this wide. */
    public static final int INSIDE_FROM = -12, INSIDE_TO = 28, CELL = 2;
    /** Height of the bed's floor in its blocks (pixels). */
    public static final float FLOOR = 9;

    /** The heap for each amount of fuel, worked out once. */
    private static final int[][][] HEIGHTS = new int[HearthBlockEntity.MAX_BED_FUEL + 1][][];

    private BedHeap() {}

    /** A fixed "random" number 0..1 for a cell of the heap, so the heap looks the same every frame. */
    public static float noise(int x, int z, int salt) {
        int h = x * 73856093 ^ z * 19349663 ^ salt * 83492791;
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        return (h & 0xFFFF) / 65535F;
    }

    /** The heap's radius in blocks for this many pieces: it grows wider as the pile does. */
    public static float radius(int pieces) {
        return pieces <= 0 ? 0 : 0.35F + 0.95F * (float) Math.sqrt(pieces / (float) HearthBlockEntity.MAX_BED_FUEL);
    }

    /** Height of the heap (pixels over the floor) in each 2-pixel cell of the bed's inside, for this many pieces. */
    public static int[][] heights(int pieces) {
        int i = Math.max(0, Math.min(HearthBlockEntity.MAX_BED_FUEL, pieces));
        if (HEIGHTS[i] == null) HEIGHTS[i] = computeHeights(i);
        return HEIGHTS[i];
    }

    private static int[][] computeHeights(int pieces) {
        int n = (INSIDE_TO - INSIDE_FROM) / CELL;
        int[][] h = new int[n][n];
        float radius = radius(pieces) * 16, top = HearthBlockEntity.heapHeight(pieces) * 16;
        if (radius <= 0) return h;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                float cx = INSIDE_FROM + i * CELL + CELL / 2F - 8, cz = INSIDE_FROM + j * CELL + CELL / 2F - 8;
                float d = (float) Math.sqrt(cx * cx + cz * cz) / radius;
                if (d >= 1) continue;
                float y = top * (float) Math.pow(1 - d * d, 0.8) + (noise(i, j, 1) - 0.5F) * 1.6F;
                h[i][j] = Math.max(1, Math.round(y));
            }
        }
        return h;
    }

    /** The heap cell under a point (blocks from the middle block's corner), kept inside the heap. */
    public static int cell(float at, int n) {
        return Math.min(n - 1, Math.max(0, (int) Math.floor((at * 16 - INSIDE_FROM) / CELL)));
    }

    /** Where the heap's surface starts: the floor, or the ash over it (blocks over the middle block). */
    public static float base(int ash) {
        return ash > 0 ? FLOOR / 16F + 0.002F + ash * 0.12F / 16F : FLOOR / 16F;
    }

    /**
     * How high a piece to reheat lies at this spot (pixels from the middle), in blocks over the middle block: on the
     * highest column under it (sunk a fifth of its height), or floating on the lava.
     */
    public static float pieceY(int pieces, int ash, float lavaTop, float spotX, float spotZ) {
        int[][] h = heights(pieces);
        int n = h.length;
        float x = 0.5F + spotX / 16F, z = 0.5F + spotZ / 16F;
        int under = 0;
        for (float dx = -3 / 16F; dx <= 3 / 16F; dx += 3 / 16F) {
            for (float dz = -3 / 16F; dz <= 3 / 16F; dz += 3 / 16F) under = Math.max(under, h[cell(x + dx, n)][cell(z + dz, n)]);
        }
        float lavaFloat = (lavaTop - 0.5F) / 16F; // what stands in the lava floats, its foot sunk in it
        return Math.max(base(ash) + (under * 0.8F + 0.3F) / 16F, lavaFloat + 0.04F);
    }
}
