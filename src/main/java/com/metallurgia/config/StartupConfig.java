package com.metallurgia.config;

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

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static void load() {
        SPEC.load("metallurgia-startup.json");
    }

    private StartupConfig() {}
}
