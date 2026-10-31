package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.registry.ModBlocks;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import com.metallurgia.forging.WeaponBenchBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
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
        twoBlockBench(blockModels, itemModels, ModBlocks.SMITHING_BENCH.get(), "weapon_bench");
        twoBlockBench(blockModels, itemModels, ModBlocks.ARMOR_BENCH.get(), "armor_bench");
        bench(blockModels, itemModels, ModBlocks.ARCHERY_BENCH.get(), "archery_bench");
        bench(blockModels, itemModels, ModBlocks.METALWORKING_TABLE.get(), "metalworking_table");
        bench(blockModels, itemModels, ModBlocks.SHAPING_TABLE.get(), "shaping_table");
        bench(blockModels, itemModels, ModBlocks.CRUSHER.get(), "crusher");
        bench(blockModels, itemModels, ModBlocks.DRAWPLATE.get(), "drawplate");
    }

    /** The two-block benches (weapons, armor): two halves made facing north (the HEAD half to the west), turned by facing; the item shows both. */
    private static void twoBlockBench(BlockModelGenerators blockModels, ItemModelGenerators itemModels, Block block, String name) {
        Identifier foot = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/bench/" + name + "_foot");
        Identifier head = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/bench/" + name + "_head");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(PropertyDispatch.initial(WeaponBenchBlock.FACING, WeaponBenchBlock.PART)
                .generate((facing, part) -> {
                    MultiVariant variant = BlockModelGenerators.plainVariant(part == BedPart.HEAD ? head : foot);
                    return switch (facing) {
                        case EAST -> variant.with(BlockModelGenerators.Y_ROT_90);
                        case SOUTH -> variant.with(BlockModelGenerators.Y_ROT_180);
                        case WEST -> variant.with(BlockModelGenerators.Y_ROT_270);
                        default -> variant;
                    };
                })));
        itemModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/bench/" + name + "_item")));
    }

    private static void bench(BlockModelGenerators blockModels, ItemModelGenerators itemModels, Block block, String name) {
        Identifier model = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/bench/" + name);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model)));
        itemModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(model));
    }
}
