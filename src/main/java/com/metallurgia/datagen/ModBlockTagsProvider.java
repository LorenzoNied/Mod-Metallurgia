package com.metallurgia.datagen;

import java.util.concurrent.CompletableFuture;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Block tags are lists of blocks that Minecraft checks for game rules.
 * - minecraft:mineable/pickaxe: the pickaxe breaks it fast;
 * - minecraft:needs_stone_tool / needs_iron_tool / needs_diamond_tool and
 *   neoforge:needs_netherite_tool: the minimum pickaxe that gets drops.
 * Ore, raw block and metal block of a metal all require the same pickaxe.
 */
public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Metallurgia.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (Metal metal : Metal.oreMetals()) {
            var tierTag = tag(metal.tier().tag());
            var pickaxe = tag(BlockTags.MINEABLE_WITH_PICKAXE);
            for (DeferredBlock<?> block : ModBlocks.ORES.get(metal).values()) {
                tierTag.add(block.key());
                pickaxe.add(block.key());
            }
            for (DeferredBlock<?> block : new DeferredBlock<?>[]{ModBlocks.RAW_BLOCKS.get(metal), ModBlocks.STORAGE_BLOCKS.get(metal)}) {
                tierTag.add(block.key());
                pickaxe.add(block.key());
            }
        }
        // Alloy blocks: any pickaxe from stone up.
        for (Metal metal : Metal.alloys()) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.STORAGE_BLOCKS.get(metal).key());
            tag(BlockTags.NEEDS_STONE_TOOL).add(ModBlocks.STORAGE_BLOCKS.get(metal).key());
        }
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.SHAPING_TABLE.key());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.FURNACE_BRICKS.key(), ModBlocks.CRACKED_FURNACE_BRICKS.key(),
                ModBlocks.FURNACE_CONTROLLER.key(), ModBlocks.FIREBOX.key(), ModBlocks.FAUCET.key(), ModBlocks.MECHANICAL_BELLOWS.key(), ModBlocks.BLOWER.key(), ModBlocks.HEATING_SLAB.key(),
                ModBlocks.CRACKED_BRICKS.key(), ModBlocks.REFRACTORY_BRICKS.key(), ModBlocks.CRACKED_REFRACTORY_BRICKS.key(),
                ModBlocks.NETHER_BASALT_BRICKS.key(), ModBlocks.CRACKED_NETHER_BASALT_BRICKS.key(),
                ModBlocks.ASTRAL_BRICKS.key(), ModBlocks.CRACKED_ASTRAL_BRICKS.key());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.BELLOWS.key(), ModBlocks.SMITHING_BENCH.key());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.FORGING_ANVIL.key(), ModBlocks.METALWORKING_TABLE.key());
    }
}
