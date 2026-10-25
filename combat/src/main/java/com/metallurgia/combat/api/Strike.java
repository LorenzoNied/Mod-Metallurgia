package com.metallurgia.combat.api;

import net.minecraft.resources.Identifier;

/**
 * One strike of a move set.
 *
 * @param animation the keyframe animation played (assets/&lt;namespace&gt;/combat_animations/&lt;path&gt;.json),
 *                  stretched to last {@code ticks}
 * @param ticks     how long the strike takes; the next one can start after it
 * @param hitTick   when the blow lands (ticks after the start)
 * @param damage    damage, times the player's attack damage
 * @param reach     how far it hits, in blocks
 * @param width     how wide: cosine of the half angle (1 = a straight line, 0 = a half circle, -1 = all around)
 * @param lunge     how far the strike carries you forward, in blocks
 * @param trail     the shape of the blade's trail
 * @param tilt      tilt of the slash trail, in degrees (0 = level, 90 = from top to bottom)
 */
public record Strike(Identifier animation, int ticks, int hitTick, float damage, double reach, double width, double lunge, Trail trail, float tilt) {
    public enum Trail { SLASH, THRUST, RING, SLAM, NONE }

    /** A strike landing at 40% of its time. */
    public static Strike of(Identifier animation, int ticks, float damage, double reach, double width, double lunge, Trail trail, float tilt) {
        return new Strike(animation, ticks, Math.max(1, Math.round(ticks * 0.4F)), damage, reach, width, lunge, trail, tilt);
    }
}
