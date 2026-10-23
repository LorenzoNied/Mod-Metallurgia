package com.metallurgia.datagen;

import java.util.Set;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Generates the loot tables (what drops when a block is broken).
 * Ores drop 1 raw ore, more with Fortune, and the ore block itself with Silk Touch,
 * exactly like vanilla iron ore. Raw and metal blocks drop themselves.
 */
public class ModBlockLoot extends BlockLootSubProvider {
    public ModBlockLoot(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), context);
    }

    @Override
    protected void generate() {
        for (Metal metal : Metal.oreMetals()) {
            ModBlocks.ORES.get(metal).values().forEach(ore ->
                    add(ore.get(), createOreDrop(ore.get(), ModItems.RAW.get(metal).get())));
            dropSelf(ModBlocks.RAW_BLOCKS.get(metal).get());
            dropSelf(ModBlocks.STORAGE_BLOCKS.get(metal).get());
        }
        for (Metal metal : Metal.alloys()) {
            dropSelf(ModBlocks.STORAGE_BLOCKS.get(metal).get());
        }
        dropSelf(ModBlocks.SHAPING_TABLE.get());
        dropSelf(ModBlocks.FURNACE_BRICKS.get());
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

    // Only check our own blocks; by default it would expect a loot table for every block in the game.
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get).toList();
    }
}
