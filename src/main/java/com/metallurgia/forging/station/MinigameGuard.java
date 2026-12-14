package com.metallurgia.forging.station;

import java.util.function.LongSupplier;

import net.minecraft.util.Util;

/**
 * Server-side checks for the minigames the client plays (anvil, grindstone, lapidary table, benches). The client sends
 * their outcome as a menu button, so a modified client could send a perfect result at once. One guard lives in each
 * server-side menu and remembers when it opened: a result that came sooner than a real game allows is cut down to what
 * was possible, and the buttons that only show the arm moving (sparks everyone around sees) can't be spammed.
 * It counts real time, not game ticks, so a lagging server never shortchanges an honest player.
 */
public final class MinigameGuard {
    /** Milliseconds in a game tick: the screens count their minigames in ticks. */
    public static final long TICK_MILLIS = 50;
    /** A result may come this much sooner than the fastest honest game (a client's ticks are not exactly 50 ms). */
    public static final float SLACK = 0.85F;
    /** Arm and sparks buttons: at most one every this many milliseconds (the screens send one every 8 ticks). */
    private static final long COSMETIC_MILLIS = 150;
    /** Rhythm games: packets can arrive bunched up, so up to this much unused play time is kept for later strikes. */
    private static final long BURST_MILLIS = 500;

    private final LongSupplier clock;
    private final long openedAt;
    private long lastCosmetic = Long.MIN_VALUE / 2;
    private long lastBeat;
    private float credit;

    public MinigameGuard() {
        this(Util::getMillis);
    }

    /** With a given clock (tests). */
    public MinigameGuard(LongSupplier clock) {
        this.clock = clock;
        this.openedAt = clock.getAsLong();
        this.lastBeat = openedAt;
    }

    public long elapsedMillis() {
        return clock.getAsLong() - openedAt;
    }

    /** May an arm or sparks button be shown now? */
    public boolean cosmetic() {
        long now = clock.getAsLong();
        if (now - lastCosmetic < COSMETIC_MILLIS) return false;
        lastCosmetic = now;
        return true;
    }

    /** A value that grows at most perTick each client tick (an edge), cut down to what could have grown since the menu opened. */
    public int capGrowth(int value, float perTick) {
        float ticks = elapsedMillis() / (float) TICK_MILLIS / SLACK + 1;
        return Math.min(value, (int) Math.ceil(perTick * ticks));
    }

    /** True once the menu has been open long enough for a game that takes at least this many milliseconds. */
    public boolean playedFor(long millis) {
        return elapsedMillis() >= millis * SLACK;
    }

    /** How much of a game that takes at least this many milliseconds could have been played so far, 0 to 1. */
    public float share(long millis) {
        return millis <= 0 ? 1F : Math.min(1F, elapsedMillis() / (millis * SLACK));
    }

    /**
     * One strike of a rhythm game: quality 0 miss, 1 good, 2 perfect. A hit needs fastestHit milliseconds of play since
     * the strikes before, a miss fastestMiss; short bursts pass, a faster average does not.
     * Returns the quality to use: the one sent, 0 if a hit came too soon, or -1 to ignore a strike too soon even for a miss.
     */
    public int beat(int quality, long fastestHit, long fastestMiss) {
        long now = clock.getAsLong();
        credit = Math.min(2F * fastestHit + BURST_MILLIS, credit + (now - lastBeat));
        lastBeat = now;
        if (quality > 0 && credit < fastestHit * SLACK) quality = 0;
        long need = quality > 0 ? fastestHit : fastestMiss;
        if (credit < need * SLACK) return -1;
        credit -= need;
        return quality;
    }
}
