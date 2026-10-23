package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Entry point of data generation for "registry" data: loot tables, recipes,
 * world generation, metal properties and mold shapes. Runs only with ./gradlew runData.
 * Output goes to src/generated/resources/ (never edit those files by hand).
 */
@EventBusSubscriber(modid = Metallurgia.MODID)
public final class ModDataGenerators {
    @SubscribeEvent
    static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        event.add(ModRegistries.METAL, ModMetalProperties::bootstrap)
                .add(ModRegistries.MOLD_SHAPE, ModMoldShapes::bootstrap)
                .add(ModRegistries.ALLOY, ModAlloys::bootstrap)
                .add(ModRegistries.METAL_STATS, ModMetalStats::bootstrap)
                .add(ModRegistries.ASSEMBLY, ModAssembly::bootstrap)
                .add(Registries.FEATURE, ModOreGeneration::features)
                .add(Registries.PLACED_FEATURE, ModOreGeneration::placedFeatures)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModOreGeneration::biomeModifiers)
                .lootTable(new LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK))
                .recipe(ModRecipeProvider::new);
    }

    private ModDataGenerators() {}
}
