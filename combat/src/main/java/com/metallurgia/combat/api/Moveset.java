package com.metallurgia.combat.api;

import java.util.List;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * How a weapon fights.
 *
 * @param combo             the strikes of the left-click combo, in order
 * @param dash              the strike while sprinting (you rush forward)
 * @param air               the strike while falling: you dive and it lands when you touch the ground
 * @param quickDraw         the first strike after the weapon rested 5 seconds (a sheathed katana), or null
 * @param weight            light, medium or heavy: sounds, screen shake and hit stop
 * @param canGuard          right-click guards (and parries at the right moment)
 * @param twoHanded         held with both hands (the guard and charge poses use both arms)
 * @param pose              how it is held while idle: idle_&lt;stance&gt;_&lt;pose&gt; (sword, katana, greatsword, dagger, spear, heavy, axe, claws, dual)
 * @param charge            looping pose while holding the button for the special move
 * @param special           the special move (hold the button and let go), or null
 * @param specialAnimation  animation of the special move; chargedAnimation for the charged one (held longer)
 */
public record Moveset(List<Strike> combo, Strike dash, Strike air, @Nullable Strike quickDraw, Weight weight, boolean canGuard, boolean twoHanded, String pose,
                      Identifier charge, @Nullable SpecialMove special, Identifier specialAnimation, Identifier chargedAnimation) {
    public enum Weight { LIGHT, MEDIUM, HEAVY }
}
