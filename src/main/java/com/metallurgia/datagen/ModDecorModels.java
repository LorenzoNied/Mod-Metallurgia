package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDecor;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;

/**
 * Blockstates and item models of the decorative metalwork. Every metal has its own hand-made 3D models
 * (models/block/decor/&lt;metal&gt;_*.json): bars of its own kind (plain, spiked, twisted, ringed, lattice,
 * heavy), its own chain links, its own lantern (standing and hanging) and its own gate, in its finish.
 */
public final class ModDecorModels {
    private ModDecorModels() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }

    public static void register(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for (Metal metal : Metal.ingotMetals()) {
            String m = "block/decor/" + metal.id();
            // Bars connect like iron bars: the middle rod alone, a half panel towards each side that has a neighbour.
            Block bars = ModDecor.BLOCKS.get(ModDecor.Kind.BARS).get(metal).get();
            blockModels.createBars(bars, id(m + "_bars_post_ends"), id(m + "_bars_post"), id(m + "_bars_side"), id(m + "_bars_side_alt"),
                    id(m + "_bars_side"), id(m + "_bars_side_alt"));
            itemModels.itemModelOutput.accept(bars.asItem(), ItemModelUtils.plainModel(id(m + "_bars_item")));
            Block chain = ModDecor.BLOCKS.get(ModDecor.Kind.CHAIN).get(metal).get();
            blockModels.createAxisAlignedPillarBlockCustomModel(chain, BlockModelGenerators.plainVariant(id(m + "_chain")));
            itemModels.itemModelOutput.accept(chain.asItem(), ItemModelUtils.plainModel(id(m + "_chain")));
            Block lantern = ModDecor.BLOCKS.get(ModDecor.Kind.LANTERN).get(metal).get();
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(lantern).with(PropertyDispatch.initial(LanternBlock.HANGING)
                    .select(false, BlockModelGenerators.plainVariant(id(m + "_lantern")))
                    .select(true, BlockModelGenerators.plainVariant(id(m + "_lantern_hanging")))));
            itemModels.itemModelOutput.accept(lantern.asItem(), ItemModelUtils.plainModel(id(m + "_lantern")));
            Block gate = ModDecor.BLOCKS.get(ModDecor.Kind.GATE).get(metal).get();
            blockModels.blockStateOutput.accept(BlockModelGenerators.createFenceGate(gate, BlockModelGenerators.plainVariant(id(m + "_gate_open")),
                    BlockModelGenerators.plainVariant(id(m + "_gate")), BlockModelGenerators.plainVariant(id(m + "_gate_wall_open")),
                    BlockModelGenerators.plainVariant(id(m + "_gate_wall")), true));
            itemModels.itemModelOutput.accept(gate.asItem(), ItemModelUtils.plainModel(id(m + "_gate")));
        }
    }
}
