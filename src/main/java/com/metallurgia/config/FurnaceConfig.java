package com.metallurgia.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Furnace balancing (file: metallurgia-furnace.toml, created by the game on first start).
 * Read live by the server, so edits apply without recompiling.
 */
public final class FurnaceConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue HEATING_RATE = BUILDER
            .comment("Degrees Celsius per second the furnace heats up while fuel burns (3x3 furnace).")
            .defineInRange("heatingRate", 15.0, 0.1, 10000.0);

    public static final ModConfigSpec.DoubleValue COOLING_RATE = BUILDER
            .comment("Degrees Celsius per second the furnace cools down without fuel (3x3 furnace).")
            .defineInRange("coolingRate", 10.0, 0.1, 10000.0);

    public static final ModConfigSpec.IntValue AMBIENT_TEMPERATURE = BUILDER
            .comment("Temperature of a cold furnace, in degrees Celsius.")
            .defineInRange("ambientTemperature", 20, -100, 1000);

    public static final ModConfigSpec.IntValue MELT_TICKS_PER_INGOT = BUILDER
            .comment("Ticks (20 = 1 s) to melt 90 mB when the furnace is 200 °C above the melting point.",
                    "Hotter melts faster, cooler slower; bigger items take proportionally longer.")
            .defineInRange("meltTicksPerIngot", 100, 1, 100000);

    public static final ModConfigSpec.IntValue CRACK_INTERVAL = BUILDER
            .comment("Seconds above the wall limit before a wall block cracks (a cracked block breaks on the next crack).")
            .defineInRange("crackIntervalSeconds", 10, 1, 100000);

    // ---- casting (phase 5) ----

    public static final ModConfigSpec.IntValue POUR_RATE = BUILDER
            .comment("mB of molten metal an open faucet pours per tick (20 ticks = 1 s).")
            .defineInRange("pourRate", 10, 1, 10000);

    public static final ModConfigSpec.IntValue SOLIDIFY_TICKS = BUILDER
            .comment("Ticks a full mold takes to solidify into a hot piece.")
            .defineInRange("solidifyTicks", 60, 1, 100000);

    public static final ModConfigSpec.IntValue COOL_TICKS = BUILDER
            .comment("Ticks a hot piece takes to cool down by itself (in the mold or in an inventory).")
            .defineInRange("coolTicks", 1200, 1, 1000000);

    // ---- general ----

    public static final ModConfigSpec.BooleanValue GIVE_GUIDE_ON_FIRST_JOIN = BUILDER
            .comment("Give each player the Smith's Manual the first time they join the world.")
            .define("giveGuideOnFirstJoin", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FurnaceConfig() {}
}
