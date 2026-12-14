package com.metallurgia.client.screen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.metallurgia.forging.legend.LegendNames;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;

/** The Sun King's Rapier: its name and its verses flow through the colors of the sun, letter by letter, while the tooltip is open. */
public final class SunKingTooltip {
    private static final int[] SUN = {0xFFD23C, 0xFF8A1E, 0xFFF4C8, 0xFFB028};
    /** How many letters one color spans, and how many milliseconds it takes to move along one letter. */
    private static final float LETTERS = 7F, MILLIS = 45F;

    public static void animate(List<Component> lines) {
        Set<String> verses = new HashSet<>();
        for (int i = 0; i < LegendNames.SUN_KING_LINES; i++) verses.add(Component.translatable(LegendNames.SUN_KING_LINE + i).getString());
        String name = Component.translatable(LegendNames.SUN_KING_NAME).getString();
        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i).getString();
            if (text.equals(name)) lines.set(i, flow(text, i, false));
            else if (verses.contains(text)) lines.set(i, flow(text, i, true));
        }
    }

    private static Component flow(String text, int line, boolean italic) {
        MutableComponent out = Component.empty();
        float now = (Util.getMillis() % (long) (SUN.length * LETTERS * MILLIS)) / MILLIS + line * 3; // one whole turn of the colors: a float holds it exactly
        int[] letters = text.codePoints().toArray();
        for (int i = 0; i < letters.length; i++) {
            int color = color((now - i) / LETTERS);
            out.append(Component.literal(new String(Character.toChars(letters[i]))).withStyle(style -> style.withColor(color).withItalic(italic)));
        }
        return out;
    }

    /** A point of the color cycle (one whole number per color), between two colors. */
    private static int color(float at) {
        int whole = (int) Math.floor(at);
        float t = at - whole;
        int a = SUN[Math.floorMod(whole, SUN.length)], b = SUN[Math.floorMod(whole + 1, SUN.length)];
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private SunKingTooltip() {}
}
