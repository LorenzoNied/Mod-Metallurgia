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
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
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
     * @param veins      veins per chunk
     * @param veinSize   max blocks per vein
     * @param minY       lowest Y (inclusive)
     * @param maxY       highest Y (inclusive)
     * @param biomes     which biomes get the ore
     */
    private record OreSpec(Metal metal, int veins, int veinSize, int minY, int maxY,
                           Function<HolderGetter<Biome>, HolderSet<Biome>> biomes) {}

    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> OVERWORLD = b -> b.getOrThrow(BiomeTags.IS_OVERWORLD);
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> NETHER = b -> b.getOrThrow(BiomeTags.IS_NETHER);
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> DEEP_DARK = b -> HolderSet.direct(b.getOrThrow(Biomes.DEEP_DARK));
    // The outer End islands: every End biome except the central one with the dragon.
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> OUTER_END = b -> HolderSet.direct(
            b.getOrThrow(Biomes.END_HIGHLANDS), b.getOrThrow(Biomes.END_MIDLANDS),
            b.getOrThrow(Biomes.SMALL_END_ISLANDS), b.getOrThrow(Biomes.END_BARRENS));

    private static final List<OreSpec> SPECS = List.of(
            new OreSpec(Metal.TIN, 10, 9, 0, 96, OVERWORLD),
            new OreSpec(Metal.ZINC, 8, 8, 0, 80, OVERWORLD),
            new OreSpec(Metal.LEAD, 6, 8, -32, 48, OVERWORLD),
            new OreSpec(Metal.SILVER, 4, 7, -48, 32, OVERWORLD),
            new OreSpec(Metal.NICKEL, 5, 7, -48, 16, OVERWORLD),
            new OreSpec(Metal.COBALT, 2, 5, -64, -16, OVERWORLD),
            new OreSpec(Metal.TITANIUM, 2, 4, -64, -32, OVERWORLD),
            new OreSpec(Metal.PLATINUM, 1, 4, -64, -40, OVERWORLD),
            new OreSpec(Metal.TUNGSTEN, 1, 3, -64, -48, OVERWORLD),
            new OreSpec(Metal.BRASANIUM, 3, 4, 10, 40, NETHER),
            new OreSpec(Metal.UMBRALIUM, 3, 4, -64, -20, DEEP_DARK),
            new OreSpec(Metal.ASTRALIUM, 2, 3, 0, 96, OUTER_END),
            // Ores of other biomes (the biome itself is chosen in registry/ModOreGeneration).
            new OreSpec(Metal.CHROMIUM, 8, 7, 0, 96, OVERWORLD),      // Badlands
            new OreSpec(Metal.BISMUTH, 8, 8, 20, 72, OVERWORLD),      // swamps
            new OreSpec(Metal.ORICHALCUM, 5, 5, -32, 40, OVERWORLD),  // deep ocean
            new OreSpec(Metal.MITHRIL, 6, 4, 96, 256, OVERWORLD),     // snowy peaks, high up
            new OreSpec(Metal.ADAMANTITE, 2, 3, -64, -24, OVERWORLD), // dark forest, deep
            new OreSpec(Metal.LUMINIUM, 6, 6, -48, 40, OVERWORLD)     // lush caves
            // Legendary ores (Nether and End only; the biome is chosen in registry/ModOreGeneration). Rare: 1 small vein per chunk.
            ,new OreSpec(Metal.IGNITE, 1, 3, 10, 100, NETHER)
            ,new OreSpec(Metal.GLACITE, 1, 3, 10, 100, NETHER)
            ,new OreSpec(Metal.COURAGITE, 1, 2, 10, 100, NETHER)
            ,new OreSpec(Metal.FURORITE, 1, 2, 10, 100, NETHER)
            ,new OreSpec(Metal.UMBRITE, 1, 3, 0, 80, OUTER_END)
            ,new OreSpec(Metal.SOLARITE, 1, 3, 40, 120, OUTER_END)
            ,new OreSpec(Metal.FULGURITE, 1, 3, 50, 120, OUTER_END)
            ,new OreSpec(Metal.ABYSSITE, 1, 3, 0, 50, OUTER_END)
            ,new OreSpec(Metal.ESPERITE, 1, 2, 0, 100, OUTER_END)
            ,new OreSpec(Metal.RESOLVITE, 1, 2, 0, 80, b -> HolderSet.direct(b.getOrThrow(Biomes.THE_END)))
            // Gems (biomes in registry/ModOreGeneration) and the rare fantasy crystals.
            ,new OreSpec(Metal.JADE, 6, 5, -16, 96, OVERWORLD)
            ,new OreSpec(Metal.RUBY, 5, 4, -32, 80, OVERWORLD)
            ,new OreSpec(Metal.SAPPHIRE, 5, 4, -32, 64, OVERWORLD)
            ,new OreSpec(Metal.TOPAZ, 5, 4, -16, 96, OVERWORLD)
            ,new OreSpec(Metal.BLOOD_CRYSTAL, 1, 3, 10, 100, NETHER)
            ,new OreSpec(Metal.SOLAR_CRYSTAL, 1, 3, 10, 100, NETHER)
            ,new OreSpec(Metal.SPIRIT_CRYSTAL, 1, 3, 10, 100, NETHER)
            ,new OreSpec(Metal.ETHEREAL_CRYSTAL, 1, 3, 40, 120, OUTER_END)
            ,new OreSpec(Metal.VOID_CRYSTAL, 1, 3, 0, 60, OUTER_END)
            ,new OreSpec(Metal.GLACIAL_CRYSTAL, 1, 3, -64, -16, OVERWORLD)
    );

    public static void features(BootstrapContext<Feature> context) {
        // Same rules vanilla uses: stone ores above Y 8, deepslate ores below Y 0, a mix in between.
        RuleTest stone = RuleTest.either(new TagMatchTest(BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES), HeightMatchTest.min(0), new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES));
        RuleTest deepslate = RuleTest.either(new TagMatchTest(BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES), HeightMatchTest.max(8), new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES));
        RuleTest netherrack = new BlockMatchTest(Blocks.NETHERRACK);
        RuleTest endStone = new BlockMatchTest(Blocks.END_STONE);

        for (OreSpec spec : SPECS) {
            List<BlockReplacement> targets = new ArrayList<>();
            ModBlocks.ORES.get(spec.metal()).forEach((base, ore) -> {
                RuleTest rule = switch (base) {
                    case STONE -> stone;
                    // Deepslate-only metals may also replace deepslate generated above Y 8.
                    case DEEPSLATE -> spec.metal().oreBases().contains(OreBase.STONE) ? deepslate : new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
                    case NETHERRACK -> netherrack;
                    case END_STONE -> endStone;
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
                    CountPlacement.of(spec.veins()),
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
