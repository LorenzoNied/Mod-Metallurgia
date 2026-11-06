package com.metallurgia.config;

import java.util.List;

import com.metallurgia.platform.ModConfigSpec;

/**
 * Settings read once when the game starts (file: config/metallurgia-startup.json).
 * They define item properties, which cannot change while the game runs,
 * so changing them requires restarting the game (but not recompiling).
 */
public final class StartupConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue CERAMIC_MOLD_USES = BUILDER
            .comment("How many castings a ceramic mold survives before breaking.")
            .defineInRange("ceramicMoldUses", 10, 1, 10000);

    public static final ModConfigSpec.IntValue REFRACTORY_MOLD_USES = BUILDER
            .comment("How many castings a refractory mold survives before breaking.")
            .defineInRange("refractoryMoldUses", 20, 1, 10000);

    // Ore hardness by pickaxe level 1 to 7 (vanilla iron ore is 3 / 4.5, ancient debris 30).
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> ORE_HARDNESS = BUILDER
            .comment("Hardness of ores in stone or netherrack, by the pickaxe level they need (1 to 7).")
            .defineList("oreHardness", List.of(3.0, 3.5, 4.5, 6.0, 10.0, 20.0, 25.0), () -> 3.0, o -> o instanceof Double);
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> DEEP_ORE_HARDNESS = BUILDER
            .comment("Hardness of ores in deepslate or end stone, by the pickaxe level they need (1 to 7).")
            .defineList("deepOreHardness", List.of(4.5, 5.0, 6.0, 8.0, 10.0, 20.0, 25.0), () -> 4.5, o -> o instanceof Double);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static void load() {
        SPEC.load("metallurgia-startup.json");
    }

    private StartupConfig() {}
}
