package com.metallurgia.combat;

/**
 * Fighting stances (V cycles them while holding a weapon with a move set):
 * - balanced: nothing changes;
 * - aggressive: strikes 15% faster and 20% stronger, but you take 15% more damage and dodge less often;
 * - defensive: strikes 15% slower and 10% weaker, you take 20% less damage and the parry window is longer.
 */
public enum Stance {
    BALANCED(1.0F, 1.0F, 1.0F, 6, 18),
    AGGRESSIVE(0.85F, 1.2F, 1.15F, 5, 22),
    DEFENSIVE(1.15F, 0.9F, 0.8F, 10, 16);

    /** Strike duration multiplier, damage dealt and damage taken multipliers. */
    public final float speed, damageDealt, damageTaken;
    /** Ticks after raising the guard during which a hit is parried; ticks between dodges. */
    public final int parryWindow, dodgeCooldown;

    Stance(float speed, float damageDealt, float damageTaken, int parryWindow, int dodgeCooldown) {
        this.speed = speed;
        this.damageDealt = damageDealt;
        this.damageTaken = damageTaken;
        this.parryWindow = parryWindow;
        this.dodgeCooldown = dodgeCooldown;
    }

    public Stance next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String key() {
        return "stance.metallurgia_combat." + name().toLowerCase();
    }
}
