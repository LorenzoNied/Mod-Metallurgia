package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastingMoldBlock;
import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.furnace.BellowsBlock;
import com.metallurgia.furnace.FireboxBlock;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.client.color.item.CustomModelDataSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Generates the JSON files that tell the client how to draw each block and item:
 * blockstates/, models/block/, models/item/ and items/.
 * Every solid block is a plain cube with one texture; items are flat 2D sprites.
 * Block items reuse the block model automatically.
 */
public class ModModelProvider extends FabricModelProvider {
    private static final Identifier MOLTEN_STILL = id("block/molten_metal_still");
    private static final Identifier MOLTEN_BUCKET = id("item/molten_bucket");

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    // Fabric calls these two separately; this mod writes block and item models together.
    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModels) {
        registerModels(blockModels, new ItemModelGenerators(blockModels.itemModelOutput, blockModels.modelOutput));
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModels) {
    }

    private void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for (Metal metal : Metal.oreMetals()) {
            // Ores: the vanilla stone texture with the ore drawn on top (models/block/ore_template.json).
            ModBlocks.ORES.get(metal).forEach((base, ore) -> {
                String rock = switch (base) {
                    case STONE -> "stone";
                    case DEEPSLATE -> "deepslate";
                    case NETHERRACK -> "netherrack";
                    case END_STONE -> "end_stone";
                };
                Identifier model = ORE_TEMPLATE.create(ore.get(), new TextureMapping()
                        .put(ORE_BASE, new Material(Identifier.withDefaultNamespace("block/" + rock)))
                        .put(ORE_OVERLAY, new Material(id("block/ore_overlay/" + (base == OreBase.DEEPSLATE ? "deepslate_" : "") + metal.id()))),
                        blockModels.modelOutput);
                blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ore.get(), BlockModelGenerators.plainVariant(model)));
                blockModels.registerSimpleItemModel(ore.get(), model);
            });
            blockModels.createTrivialCube(ModBlocks.RAW_BLOCKS.get(metal).get());
            blockModels.createTrivialCube(ModBlocks.STORAGE_BLOCKS.get(metal).get());

            itemModels.generateFlatItem(ModItems.RAW.get(metal).get(), ModelTemplates.FLAT_ITEM);
            itemModels.generateFlatItem(ModItems.NUGGETS.get(metal).get(), ModelTemplates.FLAT_ITEM);
            itemModels.generateFlatItem(ModItems.INGOTS.get(metal).get(), ModelTemplates.FLAT_ITEM);
        }

        for (Metal metal : Metal.alloys()) {
            blockModels.createTrivialCube(ModBlocks.STORAGE_BLOCKS.get(metal).get());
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

        moldModels(blockModels, itemModels);
        furnaceModels(blockModels, itemModels);
        castingModels(blockModels, itemModels);
        laterPhaseModels(blockModels, itemModels);
        forgingModels(blockModels, itemModels);
    }

    // ---- forging, assembly, weapons and armor (phases 9 to 12) ----

    private void forgingModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        // Hand-made anvil model (models/block/forging_anvil.json).
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.FORGING_ANVIL.get(),
                BlockModelGenerators.plainVariant(id("block/forging_anvil"))));
        itemModels.itemModelOutput.accept(ModItems.FORGING_ANVIL.get(), ItemModelUtils.plainModel(id("block/forging_anvil")));
        blockModels.createTrivialBlock(ModBlocks.SMITHING_BENCH.get(), TexturedModel.CUBE_BOTTOM_TOP);
        blockModels.createTrivialBlock(ModBlocks.METALWORKING_TABLE.get(), TexturedModel.CUBE_BOTTOM_TOP);
        // 3D models (tools/GenerateModels.java): tint 0 = wood/leather as is, tint 1 = the metal part.
        itemModels.itemModelOutput.accept(ModItems.SMITH_HAMMER.get(), ItemModelUtils.tintedModel(id("item/forged3d/smith_hammer"),
                ItemModelUtils.constantTint(0xFFFFFF), ItemModelUtils.constantTint(COPPER)));

        // Forged items: the metal part takes the color stored in custom_model_data (set when assembled).
        ItemTintSource metalTint = new CustomModelDataSource(0, 0xA0A0A0);
        // Forged arrow: shaft and feathers as they are (layer 0), the arrowhead in the metal color (layer 1).
        Identifier arrowModel = ModelTemplates.TWO_LAYERED_ITEM.create(id("item/forged_arrow"),
                TextureMapping.layered(new Material(id("item/forged/arrow_shaft")), new Material(id("item/forged/arrow_head"))), itemModels.modelOutput);
        itemModels.itemModelOutput.accept(ModItems.FORGED_ARROW.get(), ItemModelUtils.tintedModel(arrowModel, ItemModelUtils.constantTint(0xFFFFFF), metalTint));
        for (ForgedKind kind : ForgedKind.values()) {
            Item item = ModItems.FORGED.get(kind).get();
            Identifier model = id("item/forged/" + kind.id);
                        if (kind.flatModel()) {
                ModelTemplates.FLAT_ITEM.create(model, TextureMapping.layer0(new Material(model)), itemModels.modelOutput);
                itemModels.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, metalTint));
            } else {
                // Metals with their own design (voxel models from the concept sheets, tools/VoxelModels.java);
                // the others use the shared model painted with the metal color.
                List<SelectItemModel.SwitchCase<Metal>> designs = new ArrayList<>();
                for (Metal metal : DESIGNED_METALS) {
                    designs.add(ItemModelUtils.when(metal, ItemModelUtils.plainModel(id("item/forged3d/" + metal.id() + "/" + kind.id))));
                }
                itemModels.itemModelOutput.accept(item, ItemModelUtils.select(new ComponentContents<>(ModDataComponents.CAST_METAL.get()),
                        ItemModelUtils.tintedModel(id("item/forged3d/" + kind.id), ItemModelUtils.constantTint(0xFFFFFF), metalTint), designs));
            }
        }
    }

    /** Gems: ores like the metal ores (the gem drawn over the rock), flat gem items, the chisel and the Lapidary Table (hand-made model). */
    private void gemModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for (Metal gem : Metal.gemOres()) {
            ModBlocks.ORES.get(gem).forEach((base, ore) -> {
                String rock = switch (base) {
                    case STONE -> "stone";
                    case DEEPSLATE -> "deepslate";
                    case NETHERRACK -> "netherrack";
                    case END_STONE -> "end_stone";
                };
                Identifier model = ORE_TEMPLATE.create(ore.get(), new TextureMapping()
                        .put(ORE_BASE, new Material(Identifier.withDefaultNamespace("block/" + rock)))
                        .put(ORE_OVERLAY, new Material(id("block/ore_overlay/" + (base == OreBase.DEEPSLATE ? "deepslate_" : "") + gem.id()))),
                        blockModels.modelOutput);
                blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ore.get(), BlockModelGenerators.plainVariant(model)));
                blockModels.registerSimpleItemModel(ore.get(), model);
            });
            itemModels.generateFlatItem(ModItems.GEMS.get(gem).get(), ModelTemplates.FLAT_ITEM);
        }
        itemModels.generateFlatItem(ModItems.CHISEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        Identifier hammer = id("block/mechanical_hammer");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.MECHANICAL_HAMMER.get(), BlockModelGenerators.plainVariant(hammer)));
        blockModels.registerSimpleItemModel(ModBlocks.MECHANICAL_HAMMER.get(), hammer);
        Identifier table = id("block/lapidary_table");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.LAPIDARY_TABLE.get(), BlockModelGenerators.plainVariant(table)));
        blockModels.registerSimpleItemModel(ModBlocks.LAPIDARY_TABLE.get(), table);
    }

    /** Mechanism parts: hand-made models (models/block/kinetic, along the Y axis) turned by the axis; the clutch shows its lever up or down. */
    private void kineticModels(BlockModelGenerators blockModels) {
        com.metallurgia.registry.ModBlocks.KINETIC.forEach((kind, block) -> {
            Identifier model = id("block/kinetic/" + kind.id);
            if (kind == com.metallurgia.kinetic.KineticBlock.Kind.CLUTCH) {
                Identifier locked = id("block/kinetic/clutch_locked");
                blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block.get())
                        .with(net.minecraft.client.data.models.blockstates.PropertyDispatch.initial(com.metallurgia.kinetic.KineticBlock.LOCKED)
                                .generate(on -> BlockModelGenerators.plainVariant(on ? locked : model)))
                        .with(BlockModelGenerators.createRotatedPillar()));
            } else {
                blockModels.createAxisAlignedPillarBlockCustomModel(block.get(), BlockModelGenerators.plainVariant(model));
            }
            blockModels.registerSimpleItemModel(block.get(), model);
        });
    }

    /** Display blocks: hand-made parent models (models/block/display) filled with vanilla wood, glass and stone textures, turned by facing. */
    private void displayModels(BlockModelGenerators blockModels) {
        TextureSlot planks = TextureSlot.create("planks"), log = TextureSlot.create("log"), base = TextureSlot.create("base"),
                glass = TextureSlot.create("glass"), stone = TextureSlot.create("stone"), top = TextureSlot.create("top");
        com.metallurgia.registry.ModDisplay.BLOCKS.forEach((name, block) -> {
            var type = com.metallurgia.registry.ModDisplay.TYPES.get(name);
            var wood = com.metallurgia.registry.ModDisplay.MATERIALS.get(name);
            String parent = type == com.metallurgia.display.DisplayType.PEDESTAL ? "pedestal" : type.id;
            TextureMapping textures = new TextureMapping();
            ModelTemplate template;
            if (wood != null) {
                textures.put(planks, new Material(Identifier.withDefaultNamespace("block/" + wood.planksTexture())))
                        .put(log, new Material(Identifier.withDefaultNamespace("block/" + wood.logTexture())));
                template = new ModelTemplate(Optional.of(id("block/display/" + parent)), Optional.empty(), planks, log);
            } else if (type == com.metallurgia.display.DisplayType.DISPLAY_CASE) {
                textures.put(base, new Material(Identifier.withDefaultNamespace("block/smooth_stone"))).put(glass, new Material(Identifier.withDefaultNamespace("block/glass")));
                template = new ModelTemplate(Optional.of(id("block/display/" + parent)), Optional.empty(), base, glass);
            } else {
                textures.put(stone, new Material(Identifier.withDefaultNamespace("block/stone_bricks"))).put(top, new Material(Identifier.withDefaultNamespace("block/mossy_stone_bricks")));
                template = new ModelTemplate(Optional.of(id("block/display/" + parent)), Optional.empty(), stone, top);
            }
            Identifier model = template.create(block.get(), textures, blockModels.modelOutput);
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block.get(), BlockModelGenerators.plainVariant(model))
                    .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        });
    }

    /** Bars, chains and lanterns use the vanilla models with their own textures; gates use the metal block texture. */
    private void decorModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for (Metal metal : Metal.ingotMetals()) {
            blockModels.createBarsAndItem(com.metallurgia.registry.ModDecor.BLOCKS.get(com.metallurgia.registry.ModDecor.Kind.BARS).get(metal).get());
            Block chain = com.metallurgia.registry.ModDecor.BLOCKS.get(com.metallurgia.registry.ModDecor.Kind.CHAIN).get(metal).get();
            blockModels.createAxisAlignedPillarBlockCustomModel(chain, BlockModelGenerators.plainVariant(TexturedModel.CHAIN.create(chain, blockModels.modelOutput)));
            itemModels.generateFlatItem(chain.asItem(), ModelTemplates.FLAT_ITEM);
            blockModels.createLantern(com.metallurgia.registry.ModDecor.BLOCKS.get(com.metallurgia.registry.ModDecor.Kind.LANTERN).get(metal).get());
            Block gate = com.metallurgia.registry.ModDecor.BLOCKS.get(com.metallurgia.registry.ModDecor.Kind.GATE).get(metal).get();
            TextureMapping plate = TextureMapping.defaultTexture(new Material(id("block/" + metal.id() + "_block")));
            Identifier open = ModelTemplates.FENCE_GATE_OPEN.create(gate, plate, blockModels.modelOutput);
            Identifier closed = ModelTemplates.FENCE_GATE_CLOSED.create(gate, plate, blockModels.modelOutput);
            Identifier openWall = ModelTemplates.FENCE_GATE_WALL_OPEN.create(gate, plate, blockModels.modelOutput);
            Identifier closedWall = ModelTemplates.FENCE_GATE_WALL_CLOSED.create(gate, plate, blockModels.modelOutput);
            blockModels.blockStateOutput.accept(BlockModelGenerators.createFenceGate(gate, BlockModelGenerators.plainVariant(open), BlockModelGenerators.plainVariant(closed),
                    BlockModelGenerators.plainVariant(openWall), BlockModelGenerators.plainVariant(closedWall), true));
            itemModels.itemModelOutput.accept(gate.asItem(), ItemModelUtils.plainModel(closed));
        }
    }

    // ---- bellows (phase 6), alloys (phase 7), furnace levels (phase 8) ----

    private void laterPhaseModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        // Medieval bellows: hand-made models (models/block/bellows.json, mechanical_bellows.json, blower.json).
        medievalBellows(blockModels, itemModels, ModBlocks.BELLOWS.get(), "bellows");
        medievalBellows(blockModels, itemModels, ModBlocks.MECHANICAL_BELLOWS.get(), "mechanical_bellows");
        medievalBellows(blockModels, itemModels, ModBlocks.BLOWER.get(), "blower");
        // Heating slab: a bottom slab with a glowing grate on top.
        Identifier slab = ModelTemplates.SLAB_BOTTOM.create(ModBlocks.HEATING_SLAB.get(), new TextureMapping()
                .put(TextureSlot.BOTTOM, new Material(id("block/heating_slab_side")))
                .put(TextureSlot.TOP, new Material(id("block/heating_slab_top")))
                .put(TextureSlot.SIDE, new Material(id("block/heating_slab_side"))), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.HEATING_SLAB.get(), BlockModelGenerators.plainVariant(slab)));
        for (var block : List.of(ModBlocks.CRACKED_BRICKS, ModBlocks.REFRACTORY_BRICKS, ModBlocks.CRACKED_REFRACTORY_BRICKS,
                ModBlocks.NETHER_BASALT_BRICKS, ModBlocks.CRACKED_NETHER_BASALT_BRICKS, ModBlocks.ASTRAL_BRICKS, ModBlocks.CRACKED_ASTRAL_BRICKS)) {
            blockModels.createTrivialCube(block.get());
        }
        for (Item item : List.of(ModItems.COAL_DUST.get(), ModItems.REFRACTORY_BRICK.get(), ModItems.ASTRAL_BRICK.get())) {
            itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
    }

    // ---- casting (phase 5) and the manual ----

    private void castingModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        // The faucet and mold models are written by hand (models/block/faucet.json, casting_mold_*.json)
        // because they are not simple cubes; here we only generate the blockstates pointing at them.
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.FAUCET.get(),
                BlockModelGenerators.plainVariant(id("block/faucet"))).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        itemModels.itemModelOutput.accept(ModItems.FAUCET.get(), ItemModelUtils.plainModel(id("block/faucet")));
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.CASTING_MOLD.get()).with(
                PropertyDispatch.initial(CastingMoldBlock.REFRACTORY)
                        .select(false, BlockModelGenerators.plainVariant(id("block/casting_mold_ceramic")))
                        .select(true, BlockModelGenerators.plainVariant(id("block/casting_mold_refractory")))));

        itemModels.itemModelOutput.accept(ModItems.TONGS.get(), ItemModelUtils.tintedModel(id("item/forged3d/tongs"),
                ItemModelUtils.constantTint(0xFFFFFF), ItemModelUtils.constantTint(COPPER)));
        itemModels.generateFlatItem(ModItems.GUIDE_BOOK.get(), ModelTemplates.FLAT_ITEM);

        // Pieces: one picture per shape (item/piece/<shape>.png). Hot pieces glow orange;
        // cold pieces take the metal color stored in custom_model_data (set when the piece cools).
        Identifier generic = ModelTemplates.FLAT_ITEM.create(id("item/piece/generic"),
                TextureMapping.layer0(new Material(id("item/piece/generic"))), itemModels.modelOutput);
        Map<String, Identifier> pieceModels = new LinkedHashMap<>();
        for (ModMoldShapes.Entry shape : ModMoldShapes.SHAPES) {
            Identifier model = id("item/piece/" + shape.id());
            ModelTemplates.FLAT_ITEM.create(model, TextureMapping.layer0(new Material(model)), itemModels.modelOutput);
            pieceModels.put(shape.id(), model);
        }
        pieceItem(itemModels, ModItems.HOT_PIECE.get(), ItemModelUtils.constantTint(0xFF8A3A), generic, pieceModels, true);
        pieceItem(itemModels, ModItems.CAST_PIECE.get(), new CustomModelDataSource(0, 0xA0A0A0), generic, pieceModels, false);
    }

    /** A piece drawn by its shape. Hot pieces held in a hand show the tongs gripping a glowing piece. */
    private static void pieceItem(ItemModelGenerators itemModels, Item item, ItemTintSource tint, Identifier generic, Map<String, Identifier> models,
                                  boolean inTongs) {
        List<SelectItemModel.SwitchCase<ResourceKey<MoldShape>>> cases = new ArrayList<>();
        models.forEach((shape, model) -> cases.add(ItemModelUtils.when(ModRegistries.shapeKey(shape), ItemModelUtils.tintedModel(model, tint))));
        ItemModel.Unbaked byShape = ItemModelUtils.select(new ComponentContents<>(ModDataComponents.MOLD_SHAPE.get()),
                ItemModelUtils.tintedModel(generic, tint), cases);
        if (inTongs) {
            ItemModel.Unbaked tongs = ItemModelUtils.tintedModel(id("item/forged3d/tongs_holding"),
                    ItemModelUtils.constantTint(0xFFFFFF), ItemModelUtils.constantTint(COPPER));
            byShape = ItemModelUtils.select(new DisplayContext(), byShape, ItemModelUtils.when(List.of(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                    ItemDisplayContext.FIRST_PERSON_LEFT_HAND, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, ItemDisplayContext.THIRD_PERSON_LEFT_HAND), tongs));
        }
        itemModels.itemModelOutput.accept(item, byShape);
    }

    /** A medieval bellows model turned so its nozzle points away from FACING (into the furnace). */
    private static void medievalBellows(BlockModelGenerators blockModels, ItemModelGenerators itemModels, Block block, String model) {
        Identifier id = id("block/" + model);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(BellowsBlock.FACING)
                        .select(Direction.SOUTH, BlockModelGenerators.plainVariant(id))
                        .select(Direction.WEST, BlockModelGenerators.plainVariant(id).with(BlockModelGenerators.Y_ROT_90))
                        .select(Direction.NORTH, BlockModelGenerators.plainVariant(id).with(BlockModelGenerators.Y_ROT_180))
                        .select(Direction.EAST, BlockModelGenerators.plainVariant(id).with(BlockModelGenerators.Y_ROT_270))));
        itemModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(id));
    }

    private static final TextureSlot ORE_BASE = TextureSlot.create("base");
    private static final TextureSlot ORE_OVERLAY = TextureSlot.create("overlay");
    private static final ModelTemplate ORE_TEMPLATE = new ModelTemplate(Optional.of(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/ore_template")),
            Optional.empty(), ORE_BASE, ORE_OVERLAY);

    /** Metals whose tools and weapons have their own design (art/sprites/&lt;metal&gt;). */
    private static final List<Metal> DESIGNED_METALS = List.of(Metal.IRON, Metal.SILVER, Metal.BRASANIUM, Metal.ASTRALIUM);

    /** The copper of the basic hammer and tongs. */
    private static final int COPPER = 0xE77C56;

    // ---- furnace (phase 4) ----

    private void furnaceModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blockModels.createTrivialCube(ModBlocks.FURNACE_BRICKS.get());
        blockModels.createTrivialCube(ModBlocks.CRACKED_FURNACE_BRICKS.get());
        // Crusher: millstone on top, wooden frame with a crank on the sides.
        blockModels.createTrivialBlock(ModBlocks.CRUSHER.get(), TexturedModel.CUBE_BOTTOM_TOP);
        blockModels.createTrivialCube(ModBlocks.SLAG_BRICKS.get());
        blockModels.createTrivialBlock(ModBlocks.DRAWPLATE.get(), TexturedModel.CUBE_TOP);
        decorModels(blockModels, itemModels);
                displayModels(blockModels);
        kineticModels(blockModels);
        gemModels(blockModels, itemModels);
        // Accessories: flat icons (textures/item/accessory_*.png).
        ModItems.ACCESSORIES.values().forEach(item -> itemModels.generateFlatItem(item.get(), ModelTemplates.FLAT_ITEM));
        // Tapestries: a cloth panel with the metal's emblem, hung on a rod of the metal block.
        TextureSlot cloth = TextureSlot.create("cloth"), rod = TextureSlot.create("rod");
        ModelTemplate tapestry = new ModelTemplate(Optional.of(id("block/display/tapestry")), Optional.empty(), cloth, rod);
        com.metallurgia.registry.ModDecor.TAPESTRIES.forEach((metal, block) -> {
            Identifier model = tapestry.create(block.get(), new TextureMapping().put(cloth, new Material(id("block/" + metal.id() + "_tapestry")))
                    .put(rod, new Material(id("block/" + metal.id() + "_block"))), blockModels.modelOutput);
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block.get(), BlockModelGenerators.plainVariant(model))
                    .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        });
        // Archery: the bench and the forged bow and crossbow (with their pulling pictures).
        blockModels.createTrivialBlock(ModBlocks.ARCHERY_BENCH.get(), TexturedModel.CUBE_BOTTOM_TOP);
        ModelTemplates.BOW.create(ModItems.FORGED_BOW.get(), TextureMapping.layer0(ModItems.FORGED_BOW.get()), itemModels.modelOutput);
        itemModels.generateBow(ModItems.FORGED_BOW.get());
        ModelTemplates.CROSSBOW.create(ModItems.FORGED_CROSSBOW.get(), TextureMapping.layer0(new Material(id("item/forged_crossbow_standby"))), itemModels.modelOutput);
        itemModels.generateCrossbow(ModItems.FORGED_CROSSBOW.get());
        // Mannequin: the vanilla armor stand picture.
        itemModels.itemModelOutput.accept(ModItems.MANNEQUIN.get(), ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(id("item/mannequin"),
                TextureMapping.layer0(new Material(Identifier.withDefaultNamespace("item/armor_stand"))), itemModels.modelOutput)));
        itemModels.generateFlatItem(ModItems.SLAG.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SKIMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        ModItems.CRUSHED.values().forEach(item -> itemModels.generateFlatItem(item.get(), ModelTemplates.FLAT_ITEM));
        // Chimney: furnace bricks on the sides, a sooty hole on top and bottom.
        Identifier chimney = ModelTemplates.CUBE_COLUMN.create(ModBlocks.CHIMNEY.get(),
                TextureMapping.column(new Material(id("block/furnace_bricks")), new Material(id("block/chimney_top"))), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.CHIMNEY.get(), BlockModelGenerators.plainVariant(chimney)));
        // Like the vanilla furnace: front / side / top textures, rotated to face the player.
        blockModels.createHorizontallyRotatedBlock(ModBlocks.FURNACE_CONTROLLER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        // The firebox also has a lit front (firebox_front_on) while fuel burns.
        // 3D firebox (models/block/firebox.json and firebox_on.json): stone arch, iron door open while lit.
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.FIREBOX.get()).with(
                PropertyDispatch.initial(FireboxBlock.FACING, FireboxBlock.LIT).generate((facing, lit) -> {
                    var variant = BlockModelGenerators.plainVariant(id(lit ? "block/firebox_on" : "block/firebox"));
                    return switch (facing) {
                        case EAST -> variant.with(BlockModelGenerators.Y_ROT_90);
                        case SOUTH -> variant.with(BlockModelGenerators.Y_ROT_180);
                        case WEST -> variant.with(BlockModelGenerators.Y_ROT_270);
                        default -> variant;
                    };
                })));
        itemModels.itemModelOutput.accept(ModItems.FIREBOX.get(), ItemModelUtils.plainModel(id("block/firebox")));
        for (Item item : List.of(ModItems.FURNACE_CLAY.get(), ModItems.FURNACE_BRICK.get(), ModItems.COKE.get(), ModItems.BRASANIUM_DUST.get())) {
            itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
    }

    // ---- molds (phase 3) ----

    private void moldModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blockModels.createTrivialBlock(ModBlocks.SHAPING_TABLE.get(), TexturedModel.CUBE_BOTTOM_TOP);
        itemModels.generateFlatItem(ModItems.REFRACTORY_CLAY_BALL.get(), ModelTemplates.FLAT_ITEM);

        // One grayscale picture per shape (item/mold/<shape>.png), shared by the 4 mold items.
        // Each mold item tints it with its material color and picks the picture from the
        // "metallurgia:mold_shape" component. Unknown shapes (from datapacks) use item/mold/generic.
        Identifier generic = ModelTemplates.FLAT_ITEM.create(id("item/mold/generic"),
                TextureMapping.layer0(new Material(id("item/mold/generic"))), itemModels.modelOutput);
        Map<String, Identifier> shapeModels = new LinkedHashMap<>();
        for (ModMoldShapes.Entry shape : ModMoldShapes.SHAPES) {
            Identifier model = id("item/mold/" + shape.id());
            ModelTemplates.FLAT_ITEM.create(model, TextureMapping.layer0(new Material(model)), itemModels.modelOutput);
            shapeModels.put(shape.id(), model);
        }

        moldItem(itemModels, ModItems.UNFIRED_MOLD.get(), 0xA4A8B8, generic, shapeModels);            // gray-blue raw clay
        moldItem(itemModels, ModItems.CERAMIC_MOLD.get(), 0xC2703F, generic, shapeModels);            // fired terracotta
        moldItem(itemModels, ModItems.UNFIRED_REFRACTORY_MOLD.get(), 0xD9D4C7, generic, shapeModels); // pale raw refractory
        moldItem(itemModels, ModItems.REFRACTORY_MOLD.get(), 0xE7D8B5, generic, shapeModels);         // fired refractory
    }

    private static void moldItem(ItemModelGenerators itemModels, Item item, int color, Identifier generic, Map<String, Identifier> shapeModels) {
        List<SelectItemModel.SwitchCase<ResourceKey<MoldShape>>> cases = new ArrayList<>();
        shapeModels.forEach((shape, model) -> cases.add(ItemModelUtils.when(ModRegistries.shapeKey(shape),
                ItemModelUtils.tintedModel(model, ItemModelUtils.constantTint(color)))));
        itemModels.itemModelOutput.accept(item, ItemModelUtils.select(
                new ComponentContents<>(ModDataComponents.MOLD_SHAPE.get()),
                ItemModelUtils.tintedModel(generic, ItemModelUtils.constantTint(color)),
                cases));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }
}
