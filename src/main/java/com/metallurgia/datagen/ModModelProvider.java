package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

/**
 * Generates the JSON files that tell the client how to draw each block and item:
 * blockstates/, models/block/, models/item/ and items/.
 * Every solid block is a plain cube with one texture; items are flat 2D sprites.
 * Block items reuse the block model automatically.
 */
public class ModModelProvider extends ModelProvider {
    private static final Identifier MOLTEN_STILL = id("block/molten_metal_still");
    private static final Identifier MOLTEN_BUCKET = id("item/molten_bucket");

    public ModModelProvider(PackOutput output) {
        super(output, Metallurgia.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for (Metal metal : Metal.oreMetals()) {
            ModBlocks.ORES.get(metal).values().forEach(ore -> blockModels.createTrivialCube(ore.get()));
            blockModels.createTrivialCube(ModBlocks.RAW_BLOCKS.get(metal).get());
            blockModels.createTrivialCube(ModBlocks.STORAGE_BLOCKS.get(metal).get());

            itemModels.generateFlatItem(ModItems.RAW.get(metal).get(), ModelTemplates.FLAT_ITEM);
            itemModels.generateFlatItem(ModItems.NUGGETS.get(metal).get(), ModelTemplates.FLAT_ITEM);
            itemModels.generateFlatItem(ModItems.INGOTS.get(metal).get(), ModelTemplates.FLAT_ITEM);
        }

        // One shared bucket model with two layers: the vanilla empty bucket and a white
        // "fluid" mask on top. Each bucket item paints the mask with its metal color.
        ModelTemplates.TWO_LAYERED_ITEM.create(MOLTEN_BUCKET,
                TextureMapping.layered(new Material(Identifier.withDefaultNamespace("item/bucket")), new Material(id("item/molten_bucket_fluid"))),
                itemModels.modelOutput);

        for (MoltenMetal molten : ModFluids.MOLTEN.values()) {
            // The liquid block model only defines the particle texture (the fluid itself is drawn by the fluid renderer).
            var model = BlockModelGenerators.plainVariant(ModelTemplates.PARTICLE_ONLY.create(molten.block.get(),
                    TextureMapping.particle(new Material(MOLTEN_STILL)), blockModels.modelOutput));
            blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(molten.block.get(), model));

            // Tint 0 (bucket layer) = white, i.e. unchanged; tint 1 (fluid layer) = metal color.
            itemModels.itemModelOutput.accept(molten.bucket.get(), ItemModelUtils.tintedModel(MOLTEN_BUCKET,
                    ItemModelUtils.constantTint(0xFFFFFF), ItemModelUtils.constantTint(molten.metal.color())));
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }
}
