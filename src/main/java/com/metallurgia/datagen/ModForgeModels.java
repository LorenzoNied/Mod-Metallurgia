package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.forge.CrankBlock;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.TexturedModel;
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
        plain(blockModels, itemModels, ModBlocks.FORGE_HEARTH.get(), "block/forge_hearth");
        plain(blockModels, itemModels, ModBlocks.FORGE_GRILL.get(), "block/forge_grill");
        plain(blockModels, itemModels, ModBlocks.FORGE_PULLEY.get(), "block/forge_pulley");
        // The crank: its model points north (away from the pulley), turned by facing.
        Identifier crank = id("block/forge_crank");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.FORGE_CRANK.get()).with(
                PropertyDispatch.initial(CrankBlock.FACING)
                        .select(Direction.NORTH, BlockModelGenerators.plainVariant(crank))
                        .select(Direction.EAST, BlockModelGenerators.plainVariant(crank).with(BlockModelGenerators.Y_ROT_90))
                        .select(Direction.SOUTH, BlockModelGenerators.plainVariant(crank).with(BlockModelGenerators.Y_ROT_180))
                        .select(Direction.WEST, BlockModelGenerators.plainVariant(crank).with(BlockModelGenerators.Y_ROT_270))));
        itemModels.itemModelOutput.accept(ModItems.FORGE_CRANK.get(), ItemModelUtils.plainModel(crank));
        // The tuyere: stone with the pipe's mouth on the front (textures tuyere_front, tuyere_side, tuyere_top).
        blockModels.createHorizontallyRotatedBlock(ModBlocks.TUYERE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        for (Block block : new Block[]{ModBlocks.SMALL_CRUCIBLE.get(), ModBlocks.MEDIUM_CRUCIBLE.get(), ModBlocks.LARGE_CRUCIBLE.get()}) {
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(id("block/crucible_particles"))));
        }
        for (CrucibleSize size : CrucibleSize.values()) {
            itemModels.itemModelOutput.accept(ModItems.CERAMIC_CRUCIBLES.get(size).get(), ItemModelUtils.plainModel(id("item/" + size.id + "_ceramic_crucible")));
            itemModels.itemModelOutput.accept(ModItems.REFRACTORY_CRUCIBLES.get(size).get(), ItemModelUtils.plainModel(id("item/" + size.id + "_refractory_crucible")));
        }
    }

    private static void plain(BlockModelGenerators blockModels, ItemModelGenerators itemModels, Block block, String model) {
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(id(model))));
        itemModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(id(model)));
    }
}
