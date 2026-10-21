package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;

/**
 * Generates the JSON files that tell the client how to draw each block and item:
 * blockstates/, models/block/, models/item/ and items/.
 * Every block is a plain cube with one texture; items are flat 2D sprites.
 * Block items reuse the block model automatically.
 */
public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, Metallurgia.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for (Metal metal : Metal.modded()) {
            ModBlocks.ORES.get(metal).values().forEach(ore -> blockModels.createTrivialCube(ore.get()));
            blockModels.createTrivialCube(ModBlocks.RAW_BLOCKS.get(metal).get());
            blockModels.createTrivialCube(ModBlocks.STORAGE_BLOCKS.get(metal).get());

            itemModels.generateFlatItem(ModItems.RAW.get(metal).get(), ModelTemplates.FLAT_ITEM);
            itemModels.generateFlatItem(ModItems.NUGGETS.get(metal).get(), ModelTemplates.FLAT_ITEM);
            itemModels.generateFlatItem(ModItems.INGOTS.get(metal).get(), ModelTemplates.FLAT_ITEM);
        }
    }
}
