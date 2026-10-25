package com.metallurgia.combat.api;

import org.jspecify.annotations.Nullable;

/**
 * How a weapon fights. Attacks are Minecraft's own (with its animations); holding the attack button
 * charges the special move, let go to use it.
 *
 * @param weight  light, medium or heavy: how hard the screen shakes on a hit
 * @param trail   the shape of the trail a hit leaves (a slash, a thrust line, a ring, a shockwave)
 * @param special the special move (hold the button and let go), or null
 */
public record Moveset(Weight weight, Trail trail, @Nullable SpecialMove special) {
    public enum Weight { LIGHT, MEDIUM, HEAVY }

    public enum Trail { SLASH, THRUST, RING, SLAM, NONE }
}
