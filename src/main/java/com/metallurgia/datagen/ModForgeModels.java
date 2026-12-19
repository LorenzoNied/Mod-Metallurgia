package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.forge.BedPart;
import com.metallurgia.forge.CrankBlock;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.HearthBlock;
import com.metallurgia.forge.TuyereBlock;
import com.metallurgia.furnace.BellowsBlock;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/**
 * Models of the forge. The shapes are hand-made models (models/block/forge_*.json and
 * models/item/*_crucible.json); here only the blockstates and item definitions point at them.
 * Placed crucibles are drawn by CrucibleRenderer: their block model only gives the breaking particles.
 */
public final class ModForgeModels {
    private ModForgeModels() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }

    public static void register(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        // The hearth: alone, or one of the nine parts of a 3x3 bed (block/forge_bed_<part>).
        var hearth = PropertyDispatch.initial(HearthBlock.PART);
        for (BedPart part : BedPart.values()) {
            hearth.select(part, BlockModelGenerators.plainVariant(id(part.formed() ? "block/forge_bed_" + part.getSerializedName() : "block/forge_hearth")));
        }
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.FORGE_HEARTH.get()).with(hearth));
        itemModels.itemModelOutput.accept(ModItems.FORGE_HEARTH.get(), ItemModelUtils.plainModel(id("block/forge_hearth")));
        // The netherite hearth: the same shapes in netherite (block/netherite_forge_*), lava cracks in the joints.
        var netherite = PropertyDispatch.initial(HearthBlock.PART);
        for (BedPart part : BedPart.values()) {
            netherite.select(part, BlockModelGenerators.plainVariant(id(part.formed() ? "block/netherite_forge_bed_" + part.getSerializedName() : "block/netherite_forge_hearth")));
        }
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.NETHERITE_HEARTH.get()).with(netherite));
        itemModels.itemModelOutput.accept(ModItems.NETHERITE_HEARTH.get(), ItemModelUtils.plainModel(id("block/netherite_forge_hearth")));
        // The grill: wide when placed, the small one in the hand.
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.FORGE_GRILL.get(), BlockModelGenerators.plainVariant(id("block/forge_grill"))));
        itemModels.itemModelOutput.accept(ModItems.FORGE_GRILL.get(), ItemModelUtils.plainModel(id("block/forge_grill_item")));
        plain(blockModels, itemModels, ModBlocks.FORGE_PULLEY.get(), "block/forge_pulley");
        // The crank: its axle points north (away from the wall), turned by facing; the arm and handle are drawn turning.
        Identifier crank = id("block/forge_crank");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.FORGE_CRANK.get()).with(
                PropertyDispatch.initial(CrankBlock.FACING)
                        .select(Direction.NORTH, BlockModelGenerators.plainVariant(crank))
                        .select(Direction.EAST, BlockModelGenerators.plainVariant(crank).with(BlockModelGenerators.Y_ROT_90))
                        .select(Direction.SOUTH, BlockModelGenerators.plainVariant(crank).with(BlockModelGenerators.Y_ROT_180))
                        .select(Direction.WEST, BlockModelGenerators.plainVariant(crank).with(BlockModelGenerators.Y_ROT_270))));
        itemModels.itemModelOutput.accept(ModItems.FORGE_CRANK.get(), ItemModelUtils.plainModel(id("block/forge_crank_item")));
        // The bellows: the fixed part (the top board and leather move in BellowsRenderer), nozzle away from FACING; the whole bellows in the hand.
        Identifier bellows = id("block/forge_bellows");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.BELLOWS.get()).with(
                PropertyDispatch.initial(BellowsBlock.FACING)
                        .select(Direction.SOUTH, BlockModelGenerators.plainVariant(bellows))
                        .select(Direction.WEST, BlockModelGenerators.plainVariant(bellows).with(BlockModelGenerators.Y_ROT_90))
                        .select(Direction.NORTH, BlockModelGenerators.plainVariant(bellows).with(BlockModelGenerators.Y_ROT_180))
                        .select(Direction.EAST, BlockModelGenerators.plainVariant(bellows).with(BlockModelGenerators.Y_ROT_270))));
        itemModels.itemModelOutput.accept(ModItems.BELLOWS.get(), ItemModelUtils.plainModel(id("block/forge_bellows_item")));
        // The mechanical bellows: the same bellows with iron boards.
        Identifier mechanical = id("block/mechanical_bellows");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.MECHANICAL_BELLOWS.get()).with(
                PropertyDispatch.initial(BellowsBlock.FACING)
                        .select(Direction.SOUTH, BlockModelGenerators.plainVariant(mechanical))
                        .select(Direction.WEST, BlockModelGenerators.plainVariant(mechanical).with(BlockModelGenerators.Y_ROT_90))
                        .select(Direction.NORTH, BlockModelGenerators.plainVariant(mechanical).with(BlockModelGenerators.Y_ROT_180))
                        .select(Direction.EAST, BlockModelGenerators.plainVariant(mechanical).with(BlockModelGenerators.Y_ROT_270))));
        itemModels.itemModelOutput.accept(ModItems.MECHANICAL_BELLOWS.get(), ItemModelUtils.plainModel(id("block/mechanical_bellows_item")));
        ModBenchModels.register(blockModels, itemModels); // the workbenches in 3D
        // The tuyere: masonry with a clay nozzle on the front (hand-made model, front to the north), turned by facing.
        Identifier tuyere = id("block/forge_tuyere");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.TUYERE.get()).with(
                PropertyDispatch.initial(TuyereBlock.FACING)
                        .select(Direction.NORTH, BlockModelGenerators.plainVariant(tuyere))
                        .select(Direction.EAST, BlockModelGenerators.plainVariant(tuyere).with(BlockModelGenerators.Y_ROT_90))
                        .select(Direction.SOUTH, BlockModelGenerators.plainVariant(tuyere).with(BlockModelGenerators.Y_ROT_180))
                        .select(Direction.WEST, BlockModelGenerators.plainVariant(tuyere).with(BlockModelGenerators.Y_ROT_270))));
        itemModels.itemModelOutput.accept(ModItems.TUYERE.get(), ItemModelUtils.plainModel(tuyere));
        for (Block block : new Block[]{ModBlocks.SMALL_CRUCIBLE.get(), ModBlocks.MEDIUM_CRUCIBLE.get(), ModBlocks.LARGE_CRUCIBLE.get()}) {
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(id("block/crucible_particles"))));
        }
        for (CrucibleSize size : CrucibleSize.values()) {
            itemModels.itemModelOutput.accept(ModItems.CERAMIC_CRUCIBLES.get(size).get(), ItemModelUtils.plainModel(id("item/" + size.id + "_ceramic_crucible")));
            itemModels.itemModelOutput.accept(ModItems.REFRACTORY_CRUCIBLES.get(size).get(), ItemModelUtils.plainModel(id("item/" + size.id + "_refractory_crucible")));
            itemModels.itemModelOutput.accept(ModItems.NETHERITE_CRUCIBLES.get(size).get(), ItemModelUtils.plainModel(id("item/" + size.id + "_netherite_crucible")));
        }
    }

    private static void plain(BlockModelGenerators blockModels, ItemModelGenerators itemModels, Block block, String model) {
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(id(model))));
        itemModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(id(model)));
    }
}
