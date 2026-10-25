package com.metallurgia.datagen;


import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import com.metallurgia.platform.DeferredHolder;

/**
 * Generates the loot tables (what drops when a block is broken).
 * Ores drop 1 raw ore, more with Fortune, and the ore block itself with Silk Touch,
 * exactly like vanilla iron ore. Raw and metal blocks drop themselves.
 */
public class ModBlockLoot extends FabricBlockLootSubProvider {
    public ModBlockLoot(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        for (Metal metal : Metal.oreMetals()) {
            ModBlocks.ORES.get(metal).values().forEach(ore ->
                    add(ore.get(), createOreDrop(ore.get(), ModItems.RAW.get(metal).get())));
            dropSelf(ModBlocks.RAW_BLOCKS.get(metal).get());
            dropSelf(ModBlocks.STORAGE_BLOCKS.get(metal).get());
        }
        for (Metal metal : Metal.alloys()) {
            dropSelf(ModBlocks.STORAGE_BLOCKS.get(metal).get());
        }
        for (Metal gem : Metal.gemOres()) { // gem ores drop the gem (more with Fortune)
            ModBlocks.ORES.get(gem).values().forEach(ore -> add(ore.get(), createOreDrop(ore.get(), ModItems.GEMS.get(gem).get())));
        }
        dropSelf(ModBlocks.LAPIDARY_TABLE.get());
        dropSelf(ModBlocks.MECHANICAL_HAMMER.get());
        dropSelf(ModBlocks.SHAPING_TABLE.get());
        dropSelf(ModBlocks.FURNACE_BRICKS.get());
        dropSelf(ModBlocks.CHIMNEY.get());
        dropSelf(ModBlocks.CRUSHER.get());
        dropSelf(ModBlocks.SLAG_BRICKS.get());
        dropSelf(ModBlocks.DRAWPLATE.get());
        dropSelf(ModBlocks.ARCHERY_BENCH.get());
        ModBlocks.KINETIC.values().forEach(block -> dropSelf(block.get()));
        com.metallurgia.registry.ModDecor.TAPESTRIES.values().forEach(block -> dropSelf(block.get()));
        com.metallurgia.registry.ModDecor.BLOCKS.values().forEach(map -> map.values().forEach(block -> dropSelf(block.get())));
        com.metallurgia.registry.ModDisplay.BLOCKS.values().forEach(block -> dropSelf(block.get()));
        dropSelf(ModBlocks.CRACKED_FURNACE_BRICKS.get());
        dropSelf(ModBlocks.FURNACE_CONTROLLER.get());
        dropSelf(ModBlocks.FIREBOX.get());
        dropSelf(ModBlocks.FAUCET.get());
        dropSelf(ModBlocks.FORGING_ANVIL.get());
        dropSelf(ModBlocks.SMITHING_BENCH.get());
        dropSelf(ModBlocks.METALWORKING_TABLE.get());
        for (var block : java.util.List.of(ModBlocks.BELLOWS, ModBlocks.MECHANICAL_BELLOWS, ModBlocks.BLOWER, ModBlocks.HEATING_SLAB, ModBlocks.CRACKED_BRICKS, ModBlocks.REFRACTORY_BRICKS,
                ModBlocks.CRACKED_REFRACTORY_BRICKS, ModBlocks.NETHER_BASALT_BRICKS, ModBlocks.CRACKED_NETHER_BASALT_BRICKS,
                ModBlocks.ASTRAL_BRICKS, ModBlocks.CRACKED_ASTRAL_BRICKS)) {
            dropSelf(block.get());
        }
    }
}
