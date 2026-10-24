package com.metallurgia.datagen;

import java.util.concurrent.CompletableFuture;

import com.metallurgia.registry.ModRegistries;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;

/**
 * Data generation ("entrypoints.fabric-datagen" in fabric.mod.json). Runs only with ./gradlew runDatagen;
 * output goes to src/generated/resources/ (never edit those files by hand).
 * - Registry data (metal properties, mold shapes, alloys, metal stats, assembly recipes, ore features):
 *   built in buildRegistry from the bootstrap methods, then written by the dynamic registry provider.
 * - Recipes, block loot, models, translations, tags and furnace data maps: one provider each.
 */
public final class ModDataGenerators implements DataGeneratorEntrypoint {
    @Override
    public void buildRegistry(RegistrySetBuilder registries) {
        registries.add(ModRegistries.METAL, ModMetalProperties::bootstrap)
                .add(ModRegistries.MOLD_SHAPE, ModMoldShapes::bootstrap)
                .add(ModRegistries.ALLOY, ModAlloys::bootstrap)
                .add(ModRegistries.METAL_STATS, ModMetalStats::bootstrap)
                .add(ModRegistries.ASSEMBLY, ModAssembly::bootstrap)
                .add(Registries.FEATURE, ModOreGeneration::features)
                .add(Registries.PLACED_FEATURE, ModOreGeneration::placedFeatures);
    }

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider(RegistryData::new);
        pack.addProvider(Recipes::new);
        pack.addProvider(ModBlockLoot::new);
        pack.addProvider(ModModelProvider::new);
        pack.addProvider((FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new ModLanguageProvider(output, "en_us", registries));
        pack.addProvider((FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new ModLanguageProvider(output, "pt_br", registries));
        pack.addProvider(ModBlockTagsProvider::new);
        pack.addProvider(ModItemTagsProvider::new);
        pack.addProvider(ModFluidTagsProvider::new);
        pack.addProvider(ModDataMapProvider::new);
    }

    /** Writes every entry of the registries filled in buildRegistry. */
    private static final class RegistryData extends FabricDynamicRegistryProvider {
        RegistryData(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected void configure(HolderLookup.Provider registries, Entries entries) {
            entries.addAll(registries.lookupOrThrow(ModRegistries.METAL));
            entries.addAll(registries.lookupOrThrow(ModRegistries.MOLD_SHAPE));
            entries.addAll(registries.lookupOrThrow(ModRegistries.ALLOY));
            entries.addAll(registries.lookupOrThrow(ModRegistries.METAL_STATS));
            entries.addAll(registries.lookupOrThrow(ModRegistries.ASSEMBLY));
            entries.addAll(registries.lookupOrThrow(Registries.FEATURE));
            entries.addAll(registries.lookupOrThrow(Registries.PLACED_FEATURE));
        }

        @Override
        public String getName() {
            return "Metallurgia registry data";
        }
    }

    private static final class Recipes extends FabricRecipeProvider {
        Recipes(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes,
                                                      BootstrapContext<Advancement> advancements) {
            return new ModRecipeProvider(recipes, advancements);
        }

        @Override
        public String getName() {
            return "Metallurgia recipes";
        }
    }
}
