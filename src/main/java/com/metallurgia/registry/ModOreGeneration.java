package com.metallurgia.registry;

import java.util.Map;
import java.util.function.Predicate;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * In which biomes each ore is generated. The ore veins themselves (size, height, how many per chunk)
 * are JSON: data/metallurgia/worldgen/feature and placed_feature/ore_&lt;metal&gt;.json.
 */
public final class ModOreGeneration {
    private static final Predicate<BiomeSelectionContext> OVERWORLD = BiomeSelectors.foundInOverworld();
    private static final Predicate<BiomeSelectionContext> NETHER = BiomeSelectors.foundInTheNether();
    private static final Predicate<BiomeSelectionContext> DEEP_DARK = BiomeSelectors.includeByKey(Biomes.DEEP_DARK);
    // The outer End islands: every End biome except the central one with the dragon.
    private static final Predicate<BiomeSelectionContext> OUTER_END = BiomeSelectors.includeByKey(
            Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS, Biomes.SMALL_END_ISLANDS, Biomes.END_BARRENS);

    private static final Map<Metal, Predicate<BiomeSelectionContext>> BIOMES = Map.ofEntries(
            Map.entry(Metal.TIN, OVERWORLD), Map.entry(Metal.ZINC, OVERWORLD), Map.entry(Metal.LEAD, OVERWORLD),
            Map.entry(Metal.SILVER, OVERWORLD), Map.entry(Metal.NICKEL, OVERWORLD), Map.entry(Metal.COBALT, OVERWORLD),
            Map.entry(Metal.TITANIUM, OVERWORLD), Map.entry(Metal.PLATINUM, OVERWORLD), Map.entry(Metal.TUNGSTEN, OVERWORLD),
            Map.entry(Metal.BRASANIUM, NETHER), Map.entry(Metal.UMBRALIUM, DEEP_DARK), Map.entry(Metal.ASTRALIUM, OUTER_END),
            // Ores of other biomes.
            Map.entry(Metal.CHROMIUM, BiomeSelectors.tag(BiomeTags.IS_BADLANDS)),
            Map.entry(Metal.BISMUTH, BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP)),
            Map.entry(Metal.ORICHALCUM, BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN)),
            Map.entry(Metal.MITHRIL, BiomeSelectors.includeByKey(Biomes.JAGGED_PEAKS, Biomes.FROZEN_PEAKS, Biomes.SNOWY_SLOPES, Biomes.STONY_PEAKS)),
            Map.entry(Metal.ADAMANTITE, BiomeSelectors.includeByKey(Biomes.DARK_FOREST, Biomes.PALE_GARDEN)),
            Map.entry(Metal.LUMINIUM, BiomeSelectors.includeByKey(Biomes.LUSH_CAVES))
            // Legendary ores: each element and feeling in its own place of the Nether or the End.
            , Map.entry(Metal.IGNITE, BiomeSelectors.includeByKey(Biomes.BASALT_DELTAS))
            , Map.entry(Metal.GLACITE, BiomeSelectors.includeByKey(Biomes.SOUL_SAND_VALLEY))
            , Map.entry(Metal.COURAGITE, BiomeSelectors.includeByKey(Biomes.NETHER_WASTES))
            , Map.entry(Metal.FURORITE, BiomeSelectors.includeByKey(Biomes.CRIMSON_FOREST))
            , Map.entry(Metal.UMBRITE, OUTER_END), Map.entry(Metal.SOLARITE, OUTER_END)
            , Map.entry(Metal.FULGURITE, BiomeSelectors.includeByKey(Biomes.END_HIGHLANDS))
            , Map.entry(Metal.ABYSSITE, OUTER_END), Map.entry(Metal.ESPERITE, OUTER_END)
            , Map.entry(Metal.RESOLVITE, BiomeSelectors.includeByKey(Biomes.THE_END)));

    public static void register() {
        BIOMES.forEach((metal, biomes) -> BiomeModifications.addFeature(biomes, GenerationStep.Decoration.UNDERGROUND_ORES, placedKey(metal)));
    }

    public static ResourceKey<PlacedFeature> placedKey(Metal metal) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "ore_" + metal.id()));
    }

    private ModOreGeneration() {}
}
