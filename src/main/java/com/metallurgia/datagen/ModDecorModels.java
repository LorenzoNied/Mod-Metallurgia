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
        // Mineral specimens and showcases: each mineral its own (models/block/specimen/<mineral>_small|large.json), turned by facing.
        for (Metal mineral : com.metallurgia.registry.ModSpecimens.MINERALS) {
            Identifier small = id("block/specimen/" + mineral.id() + "_small"), large = id("block/specimen/" + mineral.id() + "_large");
            Block specimen = com.metallurgia.registry.ModSpecimens.SMALL.get(mineral).get();
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(specimen).with(turned(com.metallurgia.display.SpecimenBlock.FACING, small)));
            itemModels.itemModelOutput.accept(specimen.asItem(), ItemModelUtils.plainModel(small));
            Block showcase = com.metallurgia.registry.ModSpecimens.LARGE.get(mineral).get();
            Identifier upper = id("block/specimen/upper");
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(showcase).with(PropertyDispatch.initial(com.metallurgia.display.ShowcaseBlock.HALF, com.metallurgia.display.ShowcaseBlock.FACING)
                    .generate((half, facing) -> half == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER
                            ? BlockModelGenerators.plainVariant(upper) : turn(BlockModelGenerators.plainVariant(large), facing))));
            itemModels.itemModelOutput.accept(showcase.asItem(), ItemModelUtils.plainModel(id("block/specimen/" + mineral.id() + "_large_item")));
        }
    }

    /** Models made facing north, turned to the block's facing. */
    private static PropertyDispatch<net.minecraft.client.data.models.MultiVariant> turned(net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> facing, Identifier model) {
        return PropertyDispatch.initial(facing).generate(dir -> turn(BlockModelGenerators.plainVariant(model), dir));
    }

    private static net.minecraft.client.data.models.MultiVariant turn(net.minecraft.client.data.models.MultiVariant variant, net.minecraft.core.Direction dir) {
        return switch (dir) {
            case EAST -> variant.with(BlockModelGenerators.Y_ROT_90);
            case SOUTH -> variant.with(BlockModelGenerators.Y_ROT_180);
            case WEST -> variant.with(BlockModelGenerators.Y_ROT_270);
            default -> variant;
        };
    }
}
