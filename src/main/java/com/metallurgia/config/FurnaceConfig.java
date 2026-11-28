package com.metallurgia.config;

import java.util.List;

import com.metallurgia.platform.ModConfigSpec;

/**
 * Forge balancing (file: config/metallurgia-furnace.json, created by the game on first start).
 * Read live by the server, so edits apply without recompiling.
 */
public final class FurnaceConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue HEATING_RATE = BUILDER
            .comment("Degrees Celsius per second a hearth heats up while coal burns (hotter fuels heat faster: blaze rods about 2x).")
            .defineInRange("hearthHeatingRate", 25.0, 0.1, 10000.0);

    public static final ModConfigSpec.DoubleValue COOLING_RATE = BUILDER
            .comment("Degrees Celsius per second a hearth cools down without fuel.")
            .defineInRange("hearthCoolingRate", 10.0, 0.1, 10000.0);

    public static final ModConfigSpec.DoubleValue CRUCIBLE_HEATING_RATE = BUILDER
            .comment("Degrees Celsius per second a small crucible follows the heat of its forge (medium x0.75, large x0.5).")
            .defineInRange("crucibleHeatingRate", 60.0, 0.1, 10000.0);

    public static final ModConfigSpec.DoubleValue CRUCIBLE_COOLING_RATE = BUILDER
            .comment("Degrees Celsius per second a crucible cools down out of the forge (held with tongs).")
            .defineInRange("crucibleCoolingRate", 10.0, 0.1, 10000.0);

    public static final ModConfigSpec.DoubleValue CRUCIBLE_GROUND_COOLING = BUILDER
            .comment("Share of its heat above the ambient that a crucible set on the ground loses per second (0.05 = 5%: very hot cools fast, then slower).")
            .defineInRange("crucibleGroundCooling", 0.05, 0.001, 1.0);

    public static final ModConfigSpec.IntValue AMBIENT_TEMPERATURE = BUILDER
            .comment("Temperature of a cold forge or crucible, in degrees Celsius.")
            .defineInRange("ambientTemperature", 20, -100, 1000);

    public static final ModConfigSpec.IntValue MELT_TICKS_PER_INGOT = BUILDER
            .comment("Ticks (20 = 1 s) to melt 90 mB when the crucible is 200 °C above the melting point.",
                    "Hotter melts faster, cooler slower; bigger items take proportionally longer.")
            .defineInRange("meltTicksPerIngot", 100, 1, 100000);

    public static final ModConfigSpec.IntValue CRACK_INTERVAL = BUILDER
            .comment("Seconds above its limit before a crucible cracks once more (after 3 cracks it bursts).")
            .defineInRange("crucibleCrackSeconds", 8, 1, 100000);

    public static final ModConfigSpec.IntValue REFRACTORY_LIMIT = BUILDER
            .comment("Degrees Celsius a refractory crucible stands; above it, it cracks.")
            .defineInRange("refractoryCrucibleLimit", 5000, 1, 100000);

    // ---- netherite forge ----

    public static final ModConfigSpec.IntValue NETHERITE_MELTING = BUILDER
            .comment("How many times faster a netherite forge heats its crucibles and melts, on any fuel.")
            .defineInRange("netheriteMeltingSpeed", 10, 1, 1000);
    public static final ModConfigSpec.IntValue LAVA_MELTING = BUILDER
            .comment("The same while it burns lava (in total, not on top of netheriteMeltingSpeed).")
            .defineInRange("netheriteLavaMeltingSpeed", 12, 1, 1000);
    public static final ModConfigSpec.IntValue NETHERITE_SINGLE_MAX = BUILDER
            .comment("Hottest a crucible gets on a lone netherite hearth, in degrees Celsius.")
            .defineInRange("netheriteSingleMax", 3750, 1, 100000);
    public static final ModConfigSpec.IntValue NETHERITE_BED_MAX = BUILDER
            .comment("Hottest a crucible gets in the middle of a netherite 3x3 bed, in degrees Celsius.")
            .defineInRange("netheriteBedMax", 5000, 1, 100000);
    public static final ModConfigSpec.IntValue NETHERITE_GRILL_MAX = BUILDER
            .comment("Hottest the grill over a netherite 3x3 bed gets, in degrees Celsius.")
            .defineInRange("netheriteGrillMax", 5000, 1, 100000);
    public static final ModConfigSpec.DoubleValue NETHERITE_OUT_OF_FUEL_COOLING = BUILDER
            .comment("Share of its heat above the ambient that a netherite forge with no fuel loses per second (0.02 = 2%: very hot cools fast, then slower).")
            .defineInRange("netheriteOutOfFuelCooling", 0.02, 0.001, 1.0);
    public static final ModConfigSpec.IntValue NETHER_AMBIENT_BONUS = BUILDER
            .comment("How much hotter the air is in the Nether, in degrees Celsius: a forge there cools down to this, not to the normal ambient.")
            .defineInRange("netherAmbientBonus", 400, 0, 10000);
    public static final ModConfigSpec.DoubleValue NETHER_HEAT = BUILDER
            .comment("In the Nether a forge burns this many times hotter, and its heat limits are this many times higher (1.25 = +25%). The Nether metals only melt there.")
            .defineInRange("netherHeat", 1.25, 1.0, 10.0);

    public static final ModConfigSpec.DoubleValue VARIATION_SPREAD = BUILDER
            .comment("How far (up or down) the strength and durability of Excellent and Masterwork items vary when made (0.08 = 8%).")
            .defineInRange("forgeVariationSpread", 0.08, 0.0, 1.0);

    // ---- casting (phase 5) ----

    public static final ModConfigSpec.IntValue SOLIDIFY_TICKS = BUILDER
            .comment("Ticks a full mold takes to solidify into a hot piece.")
            .defineInRange("solidifyTicks", 60, 1, 100000);

    public static final ModConfigSpec.IntValue COOL_TICKS = BUILDER
            .comment("Ticks a hot piece takes to cool down by itself (in the mold or in an inventory).")
            .defineInRange("coolTicks", 1200, 1, 1000000);

    // ---- bellows (phase 6) ----

    public static final ModConfigSpec.DoubleValue BELLOWS_STEP = BUILDER
            .comment("Bonus added by each click on manual bellows (0.09 = +9% over the fuel temperature).")
            .defineInRange("bellowsStep", 0.09, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue BELLOWS_MAX = BUILDER
            .comment("Maximum bellows bonus (0.3 = +30%).")
            .defineInRange("bellowsMax", 0.30, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue BELLOWS_DECAY = BUILDER
            .comment("How much of the bonus is lost per second without pumping (0.02 = 2%).")
            .defineInRange("bellowsDecayPerSecond", 0.02, 0.0, 10.0);

    // ---- forging (phase 9) ----

    public static final ModConfigSpec.DoubleValue WORK_TEMPERATURE = BUILDER
            .comment("A piece can be hammered or reheated above this fraction of its melting point (0.6 = 60%).")
            .defineInRange("workTemperature", 0.6, 0.0, 1.0);
    public static final ModConfigSpec.IntValue REHEAT_TICKS = BUILDER
            .comment("Ticks a piece needs on a heating slab to become hot again.")
            .defineInRange("reheatTicks", 100, 1, 100000);
    public static final ModConfigSpec.IntValue FREE_REHEATS = BUILDER
            .comment("Reheats a piece takes without harm; every one after these costs reheatPurityLoss purity (there is no limit).")
            .defineInRange("freeReheats", 3, 0, 100);
    public static final ModConfigSpec.IntValue REHEAT_PURITY_LOSS = BUILDER
            .comment("Purity a piece loses on each reheat past freeReheats (the metal scales in the fire).")
            .defineInRange("reheatPurityLoss", 2, 0, 100);
    public static final ModConfigSpec.IntValue START_PURITY = BUILDER
            .comment("Purity (%) of a freshly cast piece.")
            .defineInRange("startPurity", 10, 0, 100);
    public static final ModConfigSpec.IntValue PURITY_PERFECT = BUILDER
            .comment("Purity gained by a perfect hammer strike.")
            .defineInRange("purityPerfect", 8, -100, 100);
    public static final ModConfigSpec.IntValue PURITY_GOOD = BUILDER
            .comment("Purity gained by a good hammer strike.")
            .defineInRange("purityGood", 3, -100, 100);
    public static final ModConfigSpec.IntValue PURITY_REFINING_FROM = BUILDER
            .comment("From this purity on, only perfect strikes still raise it (by purityRefiningPerfect, with no hammer or skill bonus).")
            .defineInRange("purityRefiningFrom", 75, 0, 100);
    public static final ModConfigSpec.IntValue PURITY_REFINING_PERFECT = BUILDER
            .comment("Purity gained by a perfect strike once the piece has reached purityRefiningFrom.")
            .defineInRange("purityRefiningPerfect", 3, 0, 100);
    public static final ModConfigSpec.IntValue PURITY_MISS = BUILDER
            .comment("Purity change of a missed strike (negative = lost).")
            .defineInRange("purityMiss", -5, -100, 100);
    public static final ModConfigSpec.IntValue STRIKE_COOLING_TICKS = BUILDER
            .comment("Each strike cools the piece as much as this many ticks of waiting.")
            .defineInRange("strikeCoolingTicks", 40, 0, 100000);
    public static final ModConfigSpec.DoubleValue QUENCH_DURABILITY_BONUS = BUILDER
            .comment("Extra durability for pieces quenched in water while hot (0.1 = +10%).")
            .defineInRange("quenchDurabilityBonus", 0.10, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue DURABILITY_BONUS_CAP = BUILDER
            .comment("The most that quality, quenching, temper and the smith's level can multiply durability by, all together (1.6 = x1.6).")
            .defineInRange("durabilityBonusCap", 1.6, 0.1, 100.0);
    public static final ModConfigSpec.DoubleValue RECYCLE_RATIO = BUILDER
            .comment("Share of the metal returned when a forged item is melted back (0.5 = 50%). Cast pieces return everything.")
            .defineInRange("recycleRatio", 0.5, 0.0, 1.0);

    // ---- quality (phase 9) ----

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> QUALITY_THRESHOLDS = BUILDER
            .comment("Minimum purity (%) for Common, Good, Excellent and Masterwork (below the first = Rustic).")
            .defineList("qualityThresholds", List.of(20, 50, 75, 95), () -> 50, o -> o instanceof Integer);
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> QUALITY_DURABILITY = BUILDER
            .comment("Durability multiplier for Rustic, Common, Good, Excellent, Masterwork.")
            .defineList("qualityDurability", List.of(0.8, 1.0, 1.15, 1.35, 1.6), () -> 1.0, o -> o instanceof Double);
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> QUALITY_STATS = BUILDER
            .comment("Damage / mining speed / protection bonus for Rustic, Common, Good, Excellent, Masterwork (0.1 = +10%).")
            .defineList("qualityStats", List.of(-0.10, 0.0, 0.05, 0.10, 0.15), () -> 0.0, o -> o instanceof Double);

    // ---- fusion and legendary gear ----

    public static final ModConfigSpec.DoubleValue FUSION_HEALTH_PER_PIECE = BUILDER
            .comment("Extra max health per fusion armor piece (4 = 2 hearts).")
            .defineInRange("fusionHealthPerPiece", 4.0, 0.0, 1000.0);
    public static final ModConfigSpec.IntValue CATACLYSMITE_BOLT_COOLDOWN = BUILDER
            .comment("Ticks between two lightning strikes of a full cataclysmite armor on its attackers (20 = 1 s).")
            .defineInRange("cataclysmiteBoltCooldown", 100, 0, 100000);
    public static final ModConfigSpec.DoubleValue SCEPTER_DAMAGE = BUILDER
            .comment("Damage of a scepter beam (before the metal powers).")
            .defineInRange("scepterDamage", 8.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue FUSION_SCEPTER_DAMAGE = BUILDER
            .comment("Damage of a fusion scepter beam (before the powers of its two materials).")
            .defineInRange("fusionScepterDamage", 11.0, 0.0, 1000.0);

    // ---- general ----

    public static final ModConfigSpec.BooleanValue GIVE_GUIDE_ON_FIRST_JOIN = BUILDER
            .comment("Give each player the Smith's Manual the first time they join the world.")
            .define("giveGuideOnFirstJoin", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static void load() {
        SPEC.load("metallurgia-furnace.json");
    }

    private FurnaceConfig() {}
}
