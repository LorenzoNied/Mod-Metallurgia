package com.metallurgia.forging.station;

import com.metallurgia.forging.SmithSkill;

/**
 * The pace of the minigames, shared by the client screens that draw them and the server that checks their results
 * (see {@link MinigameGuard}). Anvil and benches: a circle closes on a ring and a strike counts when it is on the ring.
 * Grindstone and lapidary table: holding the button in a green band makes an edge or a cut grow a little each tick.
 * Difficulty is the metal's tier, 1 to 5.
 */
public final class MinigameTiming {
    /** The closing circle starts this many times bigger than its ring. */
    public static final float CIRCLE_START = 3.2F;
    /** Most edge the grindstone adds in one tick (blade right in the middle of the green). */
    public static final float SHARPEN_EDGE_PER_TICK = 1.6F;
    /** Most cut the lapidary table makes in one tick. */
    public static final float CUT_PER_TICK = 1.1F;
    /** Circles on the benches: pins of a weapon or tool, rivets of a plate armor, rings of a mail armor. */
    public static final int BENCH_PINS = 3, BENCH_RIVETS = 6, BENCH_RINGS = 8;

    private MinigameTiming() {}

    private static int tier(int difficulty) {
        return Math.max(1, Math.min(5, difficulty));
    }

    // ---- anvil ----

    /** Half-width of the anvil's "good" band around the ring, as a fraction of the ring's radius. */
    public static float anvilGoodBand(int difficulty, float hammerZone, int skill) {
        float base = Math.max(0.12F, 0.36F - 0.05F * (tier(difficulty) - 1));
        return Math.min(0.8F, base * (1 + hammerZone) * SmithSkill.anvilZone(skill)) * 0.8F;
    }

    /** Seconds an anvil circle takes to close completely: harder metals faster, a better hammer and smith slower. */
    public static float anvilCloseSeconds(int difficulty, float hammerSpeed, int skill) {
        float speed = (1F + 0.33F * (tier(difficulty) - 1)) * hammerSpeed * SmithSkill.anvilSpeed(skill);
        return 1.6F / Math.max(0.1F, speed);
    }

    /** Pause before the next anvil circle: shorter for a skilled smith (level 50: half) and for a hard metal. */
    public static long anvilPauseMillis(int difficulty, int skill) {
        return Math.round(600F * (1F - SmithSkill.ease(skill)) / (1F + 0.25F * (tier(difficulty) - 1)));
    }

    /** The soonest a good or perfect strike can follow the one before: the pause, then the circle closing to its good band. */
    public static long anvilFastestHit(int difficulty, float hammerZone, float hammerSpeed, int skill) {
        float closing = 1F - (1F + anvilGoodBand(difficulty, hammerZone, skill)) / CIRCLE_START;
        return anvilPauseMillis(difficulty, skill) + Math.round(anvilCloseSeconds(difficulty, hammerSpeed, skill) * 1000F * closing);
    }

    // ---- benches ----

    /** Half-width of a bench's "good" band; zone is how much the smith's level and hammer widen it. */
    public static float benchGoodBand(int difficulty, float zone) {
        return Math.min(0.8F, Math.max(0.12F, 0.34F - 0.04F * (tier(difficulty) - 1)) * zone) * 0.8F;
    }

    /** Seconds a bench circle takes to close; speed under 1 is a slower (easier) game. */
    public static float benchCloseSeconds(int difficulty, float speed) {
        return 1.5F / Math.max(0.1F, (1F + 0.3F * (tier(difficulty) - 1)) * speed);
    }

    /** A better smith (and hammer) gets the next circle sooner; so does a harder metal. */
    public static long benchPauseMillis(int difficulty, float speed) {
        return Math.round(600F * speed / (1F + 0.25F * (tier(difficulty) - 1)));
    }

    /** The soonest one bench circle can be struck right after the one before. */
    public static long benchFastestCircle(int difficulty, float zone, float speed) {
        float closing = 1F - (1F + benchGoodBand(difficulty, zone)) / CIRCLE_START;
        return benchPauseMillis(difficulty, speed) + Math.round(benchCloseSeconds(difficulty, speed) * 1000F * closing);
    }

    /** How many circles a bench game has. */
    public static int benchCircles(boolean armor, boolean mail) {
        return armor ? (mail ? BENCH_RINGS : BENCH_RIVETS) : BENCH_PINS;
    }

    // ---- grindstone and lapidary table ----

    /** The soonest a cut can be finished, in milliseconds (100% of cut at most CUT_PER_TICK a tick). */
    public static long fastestCutMillis() {
        return (long) Math.ceil(100F / CUT_PER_TICK) * MinigameGuard.TICK_MILLIS;
    }
}
