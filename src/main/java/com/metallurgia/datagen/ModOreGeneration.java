package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import com.metallurgia.registry.ModBlocks;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.HeightMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

/**
 * Where and how often each ore spawns. Three kinds of JSON are generated per metal:
 * - feature: the ore vein itself (which rock it replaces, vein size);
 * - placed_feature: how many veins per chunk and at which heights;
 * (In which biomes: com.metallurgia.registry.ModOreGeneration, added at runtime with Fabric BiomeModifications.)
 *
 * To rebalance without recompiling, a datapack can override the JSON files in
 * data/metallurgia/worldgen/placed_feature/ (applies to newly generated chunks).
 */
public final class ModOreGeneration {
    /**
     * @param metal      the metal
     * @param veins      veins per chunk (0: see onceEvery)
     * @param onceEvery  for the rarest ores: 1 vein on average every this many chunks (0: use veins)
     * @param veinSize   max blocks per vein
     * @param minY       lowest Y (inclusive)
     * @param maxY       highest Y (inclusive)
     * @param biomes     which biomes get the ore
     */
    private record OreSpec(Metal metal, int veins, int onceEvery, int veinSize, int minY, int maxY,
                           Function<HolderGetter<Biome>, HolderSet<Biome>> biomes) {}

    /** Several veins in every chunk. */
    private static OreSpec ore(Metal metal, int veins, int veinSize, int minY, int maxY, Function<HolderGetter<Biome>, HolderSet<Biome>> biomes) {
        return new OreSpec(metal, veins, 0, veinSize, minY, maxY, biomes);
    }

    /** One vein every few chunks, on average. */
    private static OreSpec rare(Metal metal, int onceEvery, int veinSize, int minY, int maxY, Function<HolderGetter<Biome>, HolderSet<Biome>> biomes) {
        return new OreSpec(metal, 0, onceEvery, veinSize, minY, maxY, biomes);
    }

    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> OVERWORLD = b -> b.getOrThrow(BiomeTags.IS_OVERWORLD);
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> NETHER = b -> b.getOrThrow(BiomeTags.IS_NETHER);
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> DEEP_DARK = b -> HolderSet.direct(b.getOrThrow(Biomes.DEEP_DARK));
    // The outer End islands: every End biome except the central one with the dragon.
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> OUTER_END = b -> HolderSet.direct(
            b.getOrThrow(Biomes.END_HIGHLANDS), b.getOrThrow(Biomes.END_MIDLANDS),
            b.getOrThrow(Biomes.SMALL_END_ISLANDS), b.getOrThrow(Biomes.END_BARRENS));

    // The stronger the ore (the pickaxe level it needs), the rarer and smaller its veins. For comparison, vanilla iron is 10 veins of 9, diamond 7 of 4;
    // the starting ores are a bit richer than iron, since everything early in the mod is made from them.
    // A very small vein places almost nothing (size 2: not one block in hundreds of chunks), so the rare ores use size 5 and stay rare by how seldom they spawn.
    private static final List<OreSpec> SPECS = List.of(
            // Level 1.
            ore(Metal.TIN, 12, 16, 0, 96, OVERWORLD),
            ore(Metal.ZINC, 10, 16, 0, 80, OVERWORLD),
            ore(Metal.LEAD, 8, 16, -32, 48, OVERWORLD),
            ore(Metal.BISMUTH, 10, 16, 20, 72, OVERWORLD),     // swamps (the biome itself is chosen in registry/ModOreGeneration)
            ore(Metal.JADE, 5, 8, -16, 96, OVERWORLD),         // jungles
            // Level 2.
            ore(Metal.NICKEL, 6, 12, -48, 16, OVERWORLD),
            ore(Metal.SILVER, 5, 12, -48, 32, OVERWORLD),
            ore(Metal.CHROMIUM, 6, 12, 0, 96, OVERWORLD),      // badlands
            ore(Metal.RUBY, 4, 7, -32, 80, OVERWORLD),         // deserts and badlands
            ore(Metal.SAPPHIRE, 4, 7, -32, 64, OVERWORLD),     // oceans and beaches
            ore(Metal.TOPAZ, 4, 7, -16, 96, OVERWORLD),        // savannas and windswept hills
            // Level 3.
            ore(Metal.COBALT, 3, 8, -64, -16, OVERWORLD),
            ore(Metal.PLATINUM, 2, 8, -64, -40, OVERWORLD),
            ore(Metal.TITANIUM, 2, 7, -64, -32, OVERWORLD),
            ore(Metal.ORICHALCUM, 3, 8, -32, 40, OVERWORLD),   // deep ocean
            ore(Metal.MITHRIL, 3, 7, 96, 256, OVERWORLD),      // snowy peaks, high up
            ore(Metal.LUMINIUM, 3, 8, -48, 40, OVERWORLD),     // lush caves
            // Level 4.
            ore(Metal.BRASANIUM, 2, 7, 10, 40, NETHER),
            ore(Metal.UMBRALIUM, 2, 7, -64, -20, DEEP_DARK),
            ore(Metal.ADAMANTITE, 2, 7, -64, -24, OVERWORLD),  // dark forest, deep
            ore(Metal.TUNGSTEN, 1, 6, -64, -48, OVERWORLD),
            // Level 5.
            ore(Metal.ASTRALIUM, 1, 5, 0, 96, OUTER_END),
            // Nether metals (biomes in registry/ModOreGeneration). Measured in 3600 chunks of a real Nether, ore blocks per chunk of
            // their biome: 1-5 about 4-5, 6-8 about 1.5-2, 9-10 about 1 (the legendary ores about 0.5-0.8, in one biome each).
            ore(Metal.CINDRITE, 2, 7, 10, 70, NETHER),         // nether wastes
            ore(Metal.BASALTIUM, 2, 7, 10, 90, NETHER),        // basalt deltas: in netherrack, basalt and blackstone
            ore(Metal.MAGMARITE, 2, 5, 10, 32, NETHER),        // low, by the lava sea, in the whole Nether
            ore(Metal.CRIMSONITE, 2, 7, 10, 90, NETHER),       // crimson forest
            ore(Metal.WARPITE, 2, 7, 10, 90, NETHER),          // warped forest
            ore(Metal.LAMENTITE, 1, 9, 20, 90, NETHER),        // soul sand valley (mostly soul sand: a bigger vein)
            rare(Metal.PYROLITE, 2, 7, 20, 40, NETHER),        // the whole Nether
            ore(Metal.NECROSITE, 1, 5, 10, 40, NETHER),        // soul sand valley, deep
            rare(Metal.SPECTRITE, 3, 6, 100, 120, NETHER),     // the ceiling, the whole Nether
            rare(Metal.TARTARITE, 3, 6, 10, 20, NETHER),       // just above the lava sea, the whole Nether
            // End metals (biomes in registry/ModOreGeneration): the End islands stand at about Y 10 to 80. Measured in 3200 chunks of a real
            // outer End and the main island, ore blocks per chunk of their biome: 1-4 about 3-5, gravitite about 2, stellarite about 1.2, chronite about 0.9,
            // draconite about 440 blocks on the whole main island.
            ore(Metal.PURPURITE, 2, 7, 40, 80, OUTER_END),     // highlands and midlands, where the End cities are
            ore(Metal.CHORUSITE, 2, 7, 40, 80, OUTER_END),     // chorus forests (End highlands)
            ore(Metal.LEVITITE, 2, 7, 45, 85, OUTER_END),      // the whole outer End, high up
            ore(Metal.NEBULITE, 2, 7, 20, 70, OUTER_END),      // End midlands
            ore(Metal.GRAVITITE, 3, 8, 0, 60, OUTER_END),      // End barrens, under the islands (thin land: more veins)
            ore(Metal.STELLARITE, 1, 5, 50, 80, OUTER_END),    // the tops of the highlands (and the few small islands)
            rare(Metal.CHRONITE, 2, 6, 10, 70, OUTER_END),     // the whole outer End, very rare
            ore(Metal.DRACONITE, 1, 6, 20, 70, b -> HolderSet.direct(b.getOrThrow(Biomes.THE_END))),  // only the main island (sealed until the dragon dies)
            // Level 6: legendary ores (Nether and End only), 1 vein every 2 chunks of their biome.
            rare(Metal.IGNITE, 2, 5, 10, 100, NETHER),
            rare(Metal.GLACITE, 2, 5, 10, 100, NETHER),
            rare(Metal.COURAGITE, 2, 5, 10, 100, NETHER),
            rare(Metal.FURORITE, 2, 5, 10, 100, NETHER),
            rare(Metal.UMBRITE, 2, 5, 0, 80, OUTER_END),
            rare(Metal.SOLARITE, 2, 5, 40, 120, OUTER_END),
            rare(Metal.FULGURITE, 2, 5, 50, 120, OUTER_END),
            rare(Metal.ABYSSITE, 2, 5, 0, 50, OUTER_END),
            rare(Metal.ESPERITE, 2, 5, 0, 100, OUTER_END),
            rare(Metal.RESOLVITE, 2, 5, 0, 80, b -> HolderSet.direct(b.getOrThrow(Biomes.THE_END))),
            // Level 7: the fantasy crystals, 1 vein every 3 chunks.
            rare(Metal.BLOOD_CRYSTAL, 3, 5, 10, 100, NETHER),
            rare(Metal.SOLAR_CRYSTAL, 3, 5, 10, 100, NETHER),
            rare(Metal.SPIRIT_CRYSTAL, 3, 5, 10, 100, NETHER),
            rare(Metal.ETHEREAL_CRYSTAL, 3, 5, 40, 120, OUTER_END),
            rare(Metal.VOID_CRYSTAL, 3, 5, 0, 60, OUTER_END),
            rare(Metal.GLACIAL_CRYSTAL, 3, 5, -64, -16, OVERWORLD)
    );

    /** RuleTest.either was removed in 26.4: (cond and ifTrue) or (not cond and ifFalse). */
    private static RuleTest either(RuleTest cond, RuleTest ifTrue, RuleTest ifFalse) {
        return RuleTest.anyOf(RuleTest.allOf(cond, ifTrue), RuleTest.allOf(RuleTest.not(cond), ifFalse));
    }

    public static void features(BootstrapContext<Feature> context) {
        // Same rules vanilla uses: stone ores above Y 8, deepslate ores below Y 0, a mix in between.
        RuleTest stone = either(new TagMatchTest(BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES), HeightMatchTest.min(0), new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES));
        RuleTest deepslate = either(new TagMatchTest(BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES), HeightMatchTest.max(8), new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES));
        RuleTest netherrack = new BlockMatchTest(Blocks.NETHERRACK);
        RuleTest endStone = new BlockMatchTest(Blocks.END_STONE);
        RuleTest basalt = new BlockMatchTest(Blocks.BASALT);
        RuleTest blackstone = new BlockMatchTest(Blocks.BLACKSTONE);

        for (OreSpec spec : SPECS) {
            List<BlockReplacement> targets = new ArrayList<>();
            ModBlocks.ORES.get(spec.metal()).forEach((base, ore) -> {
                RuleTest rule = switch (base) {
                    case STONE -> stone;
                    // Deepslate-only metals may also replace deepslate generated above Y 8.
                    case DEEPSLATE -> spec.metal().oreBases().contains(OreBase.STONE) ? deepslate : new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
                    case NETHERRACK -> netherrack;
                    case END_STONE -> endStone;
                    case BASALT -> basalt;
                    case BLACKSTONE -> blackstone;
                };
                targets.add(BlockReplacement.replace(rule, ore.get().defaultBlockState()));
            });
            context.register(featureKey(spec.metal()), new OreFeature(targets, spec.veinSize()));
        }
    }

    public static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<Feature> features = context.lookup(Registries.FEATURE);
        for (OreSpec spec : SPECS) {
            context.register(placedKey(spec.metal()), new PlacedFeature(features.getOrThrow(featureKey(spec.metal())), List.of(
                    spec.onceEvery() > 0 ? RarityFilter.onAverageOnceEvery(spec.onceEvery()) : CountPlacement.of(spec.veins()),
                    InSquarePlacement.spread(),
                    HeightRangePlacement.uniform(VerticalAnchor.absolute(spec.minY()), VerticalAnchor.absolute(spec.maxY())),
                    BiomeFilter.biome())));
        }
    }

    private static ResourceKey<Feature> featureKey(Metal metal) {
        return ResourceKey.create(Registries.FEATURE, id("ore_" + metal.id()));
    }

    private static ResourceKey<PlacedFeature> placedKey(Metal metal) {
        return ResourceKey.create(Registries.PLACED_FEATURE, id("ore_" + metal.id()));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }

    private ModOreGeneration() {}
}
