package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.registry.ModBlocks;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/**
 * The workbenches as detailed 3D models (models/block/bench/*.json): tables of thick oak with their tools,
 * the crusher with its hopper and crank, the drawplate on its stand. (The lapidary table's model is
 * models/block/lapidary_table.json, set up with the gems.)
 */
public final class ModBenchModels {
    private ModBenchModels() {}

    public static void register(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        bench(blockModels, itemModels, ModBlocks.SMITHING_BENCH.get(), "smithing_bench");
        bench(blockModels, itemModels, ModBlocks.ARCHERY_BENCH.get(), "archery_bench");
        bench(blockModels, itemModels, ModBlocks.METALWORKING_TABLE.get(), "metalworking_table");
        bench(blockModels, itemModels, ModBlocks.SHAPING_TABLE.get(), "shaping_table");
        bench(blockModels, itemModels, ModBlocks.CRUSHER.get(), "crusher");
        bench(blockModels, itemModels, ModBlocks.DRAWPLATE.get(), "drawplate");
    }

    private static void bench(BlockModelGenerators blockModels, ItemModelGenerators itemModels, Block block, String name) {
        Identifier model = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/bench/" + name);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model)));
        itemModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(model));
    }
}
