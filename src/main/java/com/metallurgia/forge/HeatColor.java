package com.metallurgia.forge;

/**
 * The color of hot metal and embers at each temperature, as smiths read it: dark red, cherry red,
 * orange, yellow, white and, above 3000 °C, a bluish white. Used by the hearth and crucible
 * renderers and by the chart in the Smith's Manual (there is no thermometer: you read the color).
 */
public final class HeatColor {
    /** Temperature (°C) and RGB color of each step; colors in between are blended. */
    public static final int[][] STOPS = {
            {450, 0x5C1208}, {600, 0x941A08}, {750, 0xCC240A}, {900, 0xF2420C}, {1050, 0xFF6A10},
            {1200, 0xFF8A1C}, {1350, 0xFFB23A}, {1500, 0xFFD666}, {1800, 0xFFEEA8}, {2300, 0xFFFBE6},
            {2800, 0xFFFFFF}, {3300, 0xDDEBFF}, {4000, 0xB8D2FF}};

    /** The steps shown in the Manual's chart: temperature and the name key of the color. */
    public static final String[] CHART_KEYS = {"dark_red", "cherry", "red", "orange", "yellow", "light_yellow", "white", "blue_white"};
    public static final int[] CHART_TEMPERATURES = {600, 750, 900, 1050, 1350, 1800, 2800, 3300};

    private HeatColor() {}

    /** RGB glow color at this temperature (below 450 °C: the darkest red, see {@link #strength}). */
    public static int rgb(float temperature) {
        if (temperature <= STOPS[0][0]) return STOPS[0][1];
        for (int i = 1; i < STOPS.length; i++) {
            if (temperature <= STOPS[i][0]) {
                float t = (temperature - STOPS[i - 1][0]) / (float) (STOPS[i][0] - STOPS[i - 1][0]);
                return mix(STOPS[i - 1][1], STOPS[i][1], t);
            }
        }
        return STOPS[STOPS.length - 1][1];
    }

    /** How strong the glow is: 0 below 420 °C (no visible light), a clear dull red from there, 1 from about 920 °C. */
    public static float strength(float temperature) {
        if (temperature < 420F) return 0F;
        return 0.3F + 0.7F * Math.min(1F, (temperature - 420F) / 500F);
    }

    /** Heat step 0-6 of a hearth (its block light): cold, dark red, red, orange, yellow, white, blue-white. */
    public static int step(float temperature) {
        if (temperature < 450) return 0;
        if (temperature < 750) return 1;
        if (temperature < 1050) return 2;
        if (temperature < 1350) return 3;
        if (temperature < 1800) return 4;
        if (temperature < 3000) return 5;
        return 6;
    }

    public static int mix(int a, int b, float t) {
        t = Math.max(0F, Math.min(1F, t));
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
