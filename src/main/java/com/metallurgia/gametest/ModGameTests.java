package com.metallurgia.gametest;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.SmithHammerItem;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.casting.FaucetBlock;
import com.metallurgia.casting.Heat;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgingAnvilBlockEntity;
import com.metallurgia.furnace.FireboxBlock;
import com.metallurgia.furnace.FireboxBlockEntity;
import com.metallurgia.furnace.FurnaceControllerBlock;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.furnace.FurnaceControllerBlockEntity;
import com.metallurgia.furnace.HeatingSlabBlockEntity;
import com.metallurgia.furnace.FurnaceMenu;
import com.metallurgia.furnace.FurnaceStructure;
import com.metallurgia.guide.GuideBook;
import com.metallurgia.guide.GuideBookItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MiningTier;
import com.metallurgia.mold.MoldItem;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automated tests that run inside a real game server (./gradlew runGameTestServer,
 * or the /test command in a world).
 *
 * In Minecraft 26.x a test has two parts: a "test function" (the Java code that
 * checks something) registered in a registry, and a "test instance" that says
 * which function to run, in which structure and with how many ticks.
 */
public final class ModGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, Metallurgia.MODID);

    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> METAL_PROPERTIES_LOADED =
            FUNCTIONS.register("metal_properties_loaded", () -> ModGameTests::metalPropertiesLoaded);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PICKAXE_TIERS =
            FUNCTIONS.register("pickaxe_tiers", () -> ModGameTests::pickaxeTiers);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ORES_DROP_RAW =
            FUNCTIONS.register("ores_drop_raw", () -> ModGameTests::oresDropRaw);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MOLTEN_METALS_LINKED =
            FUNCTIONS.register("molten_metals_linked", () -> ModGameTests::moltenMetalsLinked);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MOLD_SHAPES_LOADED =
            FUNCTIONS.register("mold_shapes_loaded", () -> ModGameTests::moldShapesLoaded);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MOLD_FIRING_KEEPS_SHAPE =
            FUNCTIONS.register("mold_firing_keeps_shape", () -> ModGameTests::moldFiringKeepsShape);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MELTING_RECIPES =
            FUNCTIONS.register("melting_recipes", () -> ModGameTests::meltingRecipes);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FURNACE_VALIDATION =
            FUNCTIONS.register("furnace_validation", () -> ModGameTests::furnaceValidation);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FURNACE_MELTS_TIN =
            FUNCTIONS.register("furnace_melts_tin", () -> ModGameTests::furnaceMeltsTin);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CAST_PIECE_RESULTS =
            FUNCTIONS.register("cast_piece_results", () -> ModGameTests::castPieceResults);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> GUIDE_RECIPES_EXIST =
            FUNCTIONS.register("guide_recipes_exist", () -> ModGameTests::guideRecipesExist);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BELLOWS_BONUS =
            FUNCTIONS.register("bellows_bonus", () -> ModGameTests::bellowsBonus);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ALLOY_PROPORTIONS =
            FUNCTIONS.register("alloy_proportions", () -> ModGameTests::alloyProportions);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FURNACE_5X5 =
            FUNCTIONS.register("furnace_5x5", () -> ModGameTests::furnace5x5);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ANVIL_STRIKE =
            FUNCTIONS.register("anvil_strike", () -> ModGameTests::anvilStrike);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ASSEMBLY_STATS =
            FUNCTIONS.register("assembly_stats", () -> ModGameTests::assemblyStats);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BLOWER_AND_SLAB =
            FUNCTIONS.register("blower_and_slab", () -> ModGameTests::blowerAndSlab);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> METALWORKING_AND_HAMMERS =
            FUNCTIONS.register("metalworking_and_hammers", () -> ModGameTests::metalworkingAndHammers);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CASTING_TIN_INGOT =
            FUNCTIONS.register("casting_tin_ingot", () -> ModGameTests::castingTinIngot);

    public static void register(IEventBus modEventBus) {
        FUNCTIONS.register(modEventBus);
        modEventBus.addListener(ModGameTests::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(id("default"));
        for (var function : List.of(METAL_PROPERTIES_LOADED, PICKAXE_TIERS, ORES_DROP_RAW, MOLTEN_METALS_LINKED,
                MOLD_SHAPES_LOADED, MOLD_FIRING_KEEPS_SHAPE, MELTING_RECIPES, FURNACE_VALIDATION, CAST_PIECE_RESULTS,
                GUIDE_RECIPES_EXIST, BELLOWS_BONUS, ALLOY_PROPORTIONS, FURNACE_5X5, ANVIL_STRIKE, ASSEMBLY_STATS, BLOWER_AND_SLAB, METALWORKING_AND_HAMMERS)) {
            // "minecraft:empty" is a 1x1x1 empty structure; these tests run in a single tick.
            event.registerTest(function.getId(), new FunctionGameTestInstance(function.key(),
                    new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 0, true)));
        }
        // The melting test needs time: heat up, then melt (up to 1 minute of game time).
        event.registerTest(FURNACE_MELTS_TIN.getId(), new FunctionGameTestInstance(FURNACE_MELTS_TIN.key(),
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 1200, 0, true)));
        event.registerTest(CASTING_TIN_INGOT.getId(), new FunctionGameTestInstance(CASTING_TIN_INGOT.key(),
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 1600, 0, true)));
    }

    /** Every one of the 22 metals (alloys included) has its JSON loaded with sane values. */
    private static void metalPropertiesLoaded(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.METAL);
        for (Metal metal : Metal.values()) {
            var properties = registry.get(ModRegistries.key(metal));
            helper.assertTrue(properties.isPresent(), "Missing metal properties for " + metal.id());
            helper.assertTrue(properties.get().value().meltingPoint() >= 0, "Melting point cannot be negative: " + metal.id());
        }
        helper.succeed();
    }

    /** The right pickaxe mines each block; the tier just below does not. */
    private static void pickaxeTiers(GameTestHelper helper) {
        for (Metal metal : Metal.oreMetals()) {
            ItemStack enough = new ItemStack(pickaxe(metal.tier()));
            ItemStack tooWeak = new ItemStack(pickaxeBelow(metal.tier()));
            for (Block block : blocksOf(metal)) {
                BlockState state = block.defaultBlockState();
                helper.assertTrue(enough.isCorrectToolForDrops(state), enough + " should mine " + block);
                helper.assertFalse(tooWeak.isCorrectToolForDrops(state), tooWeak + " should not mine " + block);
            }
        }
        helper.succeed();
    }

    /** Breaking an ore with the right pickaxe (no enchantments) drops exactly 1 raw ore. */
    private static void oresDropRaw(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        for (Metal metal : Metal.oreMetals()) {
            Item raw = ModItems.RAW.get(metal).get();
            ItemStack tool = new ItemStack(pickaxe(metal.tier()));
            for (var ore : ModBlocks.ORES.get(metal).values()) {
                List<ItemStack> drops = Block.getDrops(ore.get().defaultBlockState(), helper.getLevel(), pos, null, null, tool);
                helper.assertTrue(drops.size() == 1 && drops.getFirst().is(raw) && drops.getFirst().getCount() == 1,
                        ore.getId() + " dropped " + drops + " instead of 1 " + raw);
            }
        }
        helper.succeed();
    }

    /**
     * Each of the 22 molten metals is wired correctly: the bucket places the source,
     * the liquid block holds the source, and source and flowing share the same FluidType.
     */
    private static void moltenMetalsLinked(GameTestHelper helper) {
        for (Metal metal : Metal.values()) {
            if (!metal.hasFluid()) continue; // carbon lives only inside the furnace tank
            var molten = ModFluids.MOLTEN.get(metal);
            helper.assertTrue(molten != null, "No molten fluid for " + metal.id());
            helper.assertTrue(molten.source.get().getBucket() == molten.bucket.get(), "Wrong bucket for " + metal.id());
            helper.assertTrue(molten.block.get().defaultBlockState().getFluidState().getType() == molten.source.get(), "Wrong block fluid for " + metal.id());
            helper.assertTrue(molten.flowing.get().getFluidType() == molten.type.get(), "Flowing has wrong type for " + metal.id());
            helper.assertTrue(molten.source.get().getFluidType().getLightLevel() == 15, "Molten " + metal.id() + " should glow like lava");
        }
        helper.succeed();
    }

    /** The 23 default mold shapes are loaded from JSON, each with a clay cost. */
    private static void moldShapesLoaded(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.MOLD_SHAPE);
        for (String shape : List.of("ingot", "nugget", "plate", "pickaxe_head", "katana_blade", "greatsword_blade", "war_axe_head")) {
            var entry = registry.get(ModRegistries.shapeKey(shape));
            helper.assertTrue(entry.isPresent(), "Missing mold shape " + shape);
            helper.assertTrue(entry.get().value().clayCost() >= 1, "Clay cost must be at least 1: " + shape);
        }
        helper.assertTrue(registry.size() >= 23, "Expected at least 23 mold shapes, found " + registry.size());
        helper.succeed();
    }

    /** Furnace and campfire turn an unfired mold into a fired one of the SAME shape. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void moldFiringKeepsShape(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var shape = ModRegistries.shapeKey("katana_blade");
        // Our recipes are not SmeltingRecipe subclasses, so look them up through the common parent type.
        List<RecipeType<AbstractCookingRecipe>> types = List.of((RecipeType) RecipeType.SMELTING, (RecipeType) RecipeType.CAMPFIRE_COOKING);
        Map<MoldItem, MoldItem> firing = Map.of(
                ModItems.UNFIRED_MOLD.get(), ModItems.CERAMIC_MOLD.get(),
                ModItems.UNFIRED_REFRACTORY_MOLD.get(), ModItems.REFRACTORY_MOLD.get());
        for (var type : types) {
            firing.forEach((unfired, fired) -> {
                var input = new SingleRecipeInput(unfired.withShape(shape));
                var recipe = level.recipeAccess().getRecipeFor(type, input, level);
                helper.assertTrue(recipe.isPresent(), "No " + type + " recipe for " + unfired);
                ItemStack result = recipe.get().value().assemble(input);
                helper.assertTrue(result.is(fired), unfired + " fired into " + result);
                helper.assertTrue(shape.equals(result.get(ModDataComponents.MOLD_SHAPE.get())), "Shape lost when firing " + unfired);
            });
        }
        helper.succeed();
    }

    /** The melting recipes give the agreed amounts (ingot 90, raw ore 120, block 810). */
    private static void meltingRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        checkMelting(helper, level, ModItems.INGOTS.get(Metal.TIN).get(), Metal.TIN, 90);
        checkMelting(helper, level, ModItems.RAW.get(Metal.TIN).get(), Metal.TIN, 120);
        checkMelting(helper, level, Items.RAW_IRON, Metal.IRON, 120);
        checkMelting(helper, level, Items.COPPER_BLOCK.weathering().unaffected(), Metal.COPPER, 810);
        // Vanilla tools and armor give back half: pickaxe 3 ingots -> 135 mB, chestplate 8 -> 360 mB.
        checkMelting(helper, level, Items.IRON_PICKAXE, Metal.IRON, 135);
        checkMelting(helper, level, Items.GOLDEN_CHESTPLATE, Metal.GOLD, 360);
        helper.succeed();
    }

    private static void checkMelting(GameTestHelper helper, ServerLevel level, Item item, Metal metal, int amount) {
        var recipe = level.recipeAccess().getRecipeFor(ModRecipes.MELTING.get(), new SingleRecipeInput(new ItemStack(item)), level);
        helper.assertTrue(recipe.isPresent(), "No melting recipe for " + item);
        helper.assertTrue(recipe.get().value().metal() == metal && recipe.get().value().amount() == amount,
                item + " melts into " + recipe.get().value().amount() + " mB of " + recipe.get().value().metal());
    }

    /**
     * Builds a 3x3 furnace with 1 body layer, relative to the test origin:
     * base at y=0 (firebox at 1,0,0), body at y=1 (controller at 1,1,0 facing north).
     * Returns the controller position (relative).
     */
    private static BlockPos buildFurnace(GameTestHelper helper) {
        BlockState bricks = ModBlocks.FURNACE_BRICKS.get().defaultBlockState();
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
                helper.setBlock(new BlockPos(x, 0, z), bricks);
                helper.setBlock(new BlockPos(x, 1, z), x == 1 && z == 1 ? Blocks.AIR.defaultBlockState() : bricks);
                helper.setBlock(new BlockPos(x, 2, z), Blocks.AIR.defaultBlockState());
            }
        }
        helper.setBlock(new BlockPos(1, 0, 0), ModBlocks.FIREBOX.get().defaultBlockState().setValue(FireboxBlock.FACING, Direction.NORTH));
        BlockPos controller = new BlockPos(1, 1, 0);
        helper.setBlock(controller, ModBlocks.FURNACE_CONTROLLER.get().defaultBlockState().setValue(FurnaceControllerBlock.FACING, Direction.NORTH));
        return controller;
    }

    /** A complete furnace is valid (level 1, 1200 °C, 1000 mB); removing a wall gives a "wall missing" error. */
    private static void furnaceValidation(GameTestHelper helper) {
        BlockPos controller = helper.absolutePos(buildFurnace(helper));
        var result = FurnaceStructure.check(helper.getLevel(), controller, Direction.NORTH);
        helper.assertTrue(result.valid(), "Furnace should be valid: " + result.error());
        helper.assertTrue(result.level() == 1 && result.maxTemperature() == 1200 && result.capacity() == 1000,
                "Unexpected level/limit/capacity: " + result.level() + " " + result.maxTemperature() + " " + result.capacity());
        helper.setBlock(new BlockPos(0, 1, 1), Blocks.AIR.defaultBlockState());
        var broken = FurnaceStructure.check(helper.getLevel(), controller, Direction.NORTH);
        helper.assertTrue(!broken.valid() && broken.wallMissing(), "Removing a wall should break the furnace");
        helper.succeed();
    }

    /** With coal in the firebox, a tin ingot melts into 90 mB of molten tin. */
    private static void furnaceMeltsTin(GameTestHelper helper) {
        BlockPos controllerPos = buildFurnace(helper);
        var firebox = helper.getBlockEntity(new BlockPos(1, 0, 0), FireboxBlockEntity.class);
        firebox.setItem(0, new ItemStack(Items.COAL, 4));
        var furnace = helper.getBlockEntity(controllerPos, FurnaceControllerBlockEntity.class);
        furnace.setItem(0, new ItemStack(ModItems.INGOTS.get(Metal.TIN).get()));
        helper.succeedWhen(() -> helper.assertTrue(furnace.fluidAmount(Metal.TIN) == 90,
                "Tin in tank: " + furnace.fluidAmount(Metal.TIN) + " mB at " + furnace.temperature() + " °C"));
    }

    /** Cooling results: ingot molds give real ingots, other shapes give a cast piece of that metal. */
    private static void castPieceResults(GameTestHelper helper) {
        helper.assertTrue(CastPieces.cold(Metal.TIN, CastPieces.INGOT).is(ModItems.INGOTS.get(Metal.TIN).get()), "Tin ingot mold should give a tin ingot");
        helper.assertTrue(CastPieces.cold(Metal.COPPER, CastPieces.NUGGET).is(Items.COPPER_NUGGET), "Copper nugget mold should give a copper nugget");
        ItemStack blade = CastPieces.cold(Metal.TIN, ModRegistries.shapeKey("katana_blade"));
        helper.assertTrue(blade.is(ModItems.CAST_PIECE.get()) && blade.get(ModDataComponents.CAST_METAL.get()) == Metal.TIN,
                "Katana mold should give a tin cast piece, got " + blade);
        ItemStack bronze = CastPieces.cold(Metal.BRONZE, CastPieces.INGOT);
        helper.assertTrue(bronze.is(ModItems.INGOTS.get(Metal.BRONZE).get()), "Bronze ingot mold should give a bronze ingot (phase 7)");
        helper.succeed();
    }

    /**
     * The whole casting chain: furnace melts a tin ingot, a faucet on the west wall pours it into a
     * ceramic ingot mold below, the mold solidifies, and the piece taken out cools into a tin ingot.
     */
    private static void castingTinIngot(GameTestHelper helper) {
        BlockPos controllerPos = buildFurnace(helper);
        BlockPos faucetPos = new BlockPos(-1, 1, 1);
        BlockPos moldPos = faucetPos.below();
        helper.setBlock(faucetPos, ModBlocks.FAUCET.get().defaultBlockState().setValue(FaucetBlock.FACING, Direction.WEST));
        helper.setBlock(moldPos, ModBlocks.CASTING_MOLD.get().defaultBlockState());
        var mold = helper.getBlockEntity(moldPos, CastingMoldBlockEntity.class);
        mold.setMold(ModItems.CERAMIC_MOLD.get().withShape(CastPieces.INGOT));
        helper.getBlockEntity(new BlockPos(1, 0, 0), FireboxBlockEntity.class).setItem(0, new ItemStack(Items.COAL, 4));
        var furnace = helper.getBlockEntity(controllerPos, FurnaceControllerBlockEntity.class);
        furnace.setItem(0, new ItemStack(ModItems.INGOTS.get(Metal.TIN).get()));

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(furnace.fluidAmount(Metal.TIN) == 90, "Waiting for tin to melt"))
                .thenExecute(() -> helper.setBlock(faucetPos, helper.getBlockState(faucetPos).setValue(FaucetBlock.OPEN, true)))
                .thenWaitUntil(() -> helper.assertTrue(mold.phase() == CastingMoldBlockEntity.Phase.HOT, "Waiting for the piece: " + mold.phase()))
                .thenExecute(() -> {
                    helper.assertTrue(furnace.fluidAmount(Metal.TIN) == 0, "The tank should be empty after pouring");
                    helper.assertFalse(helper.getBlockState(faucetPos).getValue(FaucetBlock.OPEN), "A full mold should close the faucet");
                    ItemStack hot = mold.takePiece(helper.getLevel());
                    helper.assertTrue(hot.is(ModItems.HOT_PIECE.get()), "Expected a hot piece, got " + hot);
                    helper.assertTrue(CastPieces.cooled(hot).is(ModItems.INGOTS.get(Metal.TIN).get()), "The hot piece should cool into a tin ingot");
                    helper.assertTrue(mold.mold().getDamageValue() == 1, "Casting should use 1 durability of the mold");
                })
                .thenSucceed();
    }

    /** Every recipe the Smith's Manual shows exists and can be drawn. */
    private static void guideRecipesExist(GameTestHelper helper) {
        var payload = GuideBookItem.createPayload(helper.getLevel());
        helper.assertTrue(payload.recipes().size() == GuideBook.recipeIds().size(),
                "The manual references " + GuideBook.recipeIds().size() + " recipes but only " + payload.recipes().size() + " exist");
        helper.succeed();
    }

    /** Bellows on the base are found; pumping raises the bonus up to the 30% cap. */
    private static void bellowsBonus(GameTestHelper helper) {
        BlockPos controllerPos = buildFurnace(helper);
        BlockPos bellowsPos = new BlockPos(-1, 0, 1); // against the west side of the base
        helper.setBlock(bellowsPos, ModBlocks.BELLOWS.get().defaultBlockState());
        var furnace = helper.getBlockEntity(controllerPos, FurnaceControllerBlockEntity.class);
        var result = furnace.revalidate(helper.getLevel(), helper.getBlockState(controllerPos));
        helper.assertTrue(result.valid() && result.bellows().contains(helper.absolutePos(bellowsPos)), "The bellows should be found on the base");
        for (int i = 0; i < 20; i++) furnace.pump();
        helper.assertTrue(furnace.data.get(FurnaceMenu.DATA_BELLOWS) == 300, "Bonus should cap at 30%, got " + furnace.data.get(FurnaceMenu.DATA_BELLOWS));
        helper.succeed();
    }

    /** Bronze forms only with copper 85-92% and tin 8-15%; other metals in the tank do not count. */
    private static void alloyProportions(GameTestHelper helper) {
        var bronze = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.ALLOY)
                .get(net.minecraft.resources.ResourceKey.create(ModRegistries.ALLOY,
                        Identifier.fromNamespaceAndPath(Metallurgia.MODID, "bronze")));
        helper.assertTrue(bronze.isPresent(), "Bronze alloy JSON missing");
        var alloy = bronze.get().value();
        helper.assertTrue(alloy.inProportion(Map.of(Metal.COPPER, 810, Metal.TIN, 90)), "90% copper + 10% tin should make bronze");
        helper.assertTrue(alloy.inProportion(Map.of(Metal.COPPER, 810, Metal.TIN, 90, Metal.IRON, 500)), "Iron in the tank should not matter");
        helper.assertFalse(alloy.inProportion(Map.of(Metal.COPPER, 450, Metal.TIN, 450)), "50/50 is out of range");
        helper.assertFalse(alloy.inProportion(Map.of(Metal.COPPER, 900)), "Tin missing");
        helper.succeed();
    }

    /** A 5x5 furnace with one body layer: 3x3 hollow inside = 9000 mB and 27 item slots, level 2 with vanilla bricks. */
    private static void furnace5x5(GameTestHelper helper) {
        BlockState bricks = Blocks.BRICKS.defaultBlockState();
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, 0, z), bricks);
                boolean inside = x > 0 && x < 4 && z > 0 && z < 4;
                helper.setBlock(new BlockPos(x, 1, z), inside ? Blocks.AIR.defaultBlockState() : bricks);
                helper.setBlock(new BlockPos(x, 2, z), Blocks.AIR.defaultBlockState());
            }
        }
        helper.setBlock(new BlockPos(1, 0, 0), ModBlocks.FIREBOX.get().defaultBlockState().setValue(FireboxBlock.FACING, Direction.NORTH));
        BlockPos controller = new BlockPos(2, 1, 0);
        helper.setBlock(controller, ModBlocks.FURNACE_CONTROLLER.get().defaultBlockState().setValue(FurnaceControllerBlock.FACING, Direction.NORTH));
        var result = FurnaceStructure.check(helper.getLevel(), helper.absolutePos(controller), Direction.NORTH);
        helper.assertTrue(result.valid(), "5x5 furnace should be valid: " + result.error());
        helper.assertTrue(result.size() == 5 && result.capacity() == 9000 && result.itemSlots() == 27 && result.level() == 2
                        && result.maxTemperature() == 1600,
                "Unexpected 5x5 values: size " + result.size() + ", " + result.capacity() + " mB, " + result.itemSlots() + " slots, level " + result.level());
        helper.succeed();
    }

    /** A perfect strike on a hot piece raises purity by 8 and cools it; a strike right after is refused. */
    private static void anvilStrike(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ServerLevel level = helper.getLevel();
        anvil.setPiece(CastPieces.hot(Metal.IRON, ModRegistries.shapeKey("katana_blade"), new Heat(level.getGameTime(), 1538)));
        int before = anvil.temperature(level);
        helper.assertTrue(anvil.canStrike(level), "A fresh hot piece should be workable");
        helper.assertTrue(anvil.strike(level, 2, 0), "Strike should be accepted");
        helper.assertTrue(anvil.piece().get(ModDataComponents.PURITY.get()) == 18, "10 + 8 = 18 purity, got " + anvil.piece().get(ModDataComponents.PURITY.get()));
        helper.assertTrue(anvil.temperature(level) < before, "A strike should cool the piece");
        helper.assertFalse(anvil.strike(level, 2, 0), "A second strike in the same tick should be refused");
        helper.succeed();
    }

    /** Assembling forged items applies metal stats, quality and quenching exactly as designed. */
    private static void assemblyStats(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        // Iron pickaxe head, Common quality (purity 30), not quenched = vanilla iron pickaxe: 250 uses, 3 attack.
        ItemStack head = part(Metal.IRON, "pickaxe_head", 30, false, 1);
        ItemStack pickaxe = AssemblyRecipe.find(List.of(head, new ItemStack(Items.STICK)), registries);
        helper.assertTrue(pickaxe != null && pickaxe.is(ModItems.FORGED.get(ForgedKind.PICKAXE).get()), "Pickaxe head + stick should make a forged pickaxe");
        helper.assertTrue(pickaxe.getMaxDamage() == 250, "Common iron pickaxe should have 250 uses, got " + pickaxe.getMaxDamage());
        helper.assertTrue(attack(pickaxe) == 3.0, "Common iron pickaxe attack modifier should be 3, got " + attack(pickaxe));
        helper.assertTrue(pickaxe.get(net.minecraft.core.component.DataComponents.TOOL) != null, "Pickaxe should be a mining tool");

        // Excellent (purity 80) and quenched: 250 x 1.35 x 1.10 = 371 uses.
        ItemStack fine = AssemblyRecipe.find(List.of(part(Metal.IRON, "pickaxe_head", 80, true, 1), new ItemStack(Items.STICK)), registries);
        helper.assertTrue(fine != null && fine.getMaxDamage() == 371, "Excellent quenched pickaxe should have 371 uses, got " + (fine == null ? "none" : fine.getMaxDamage()));

        // Iron longsword, Common: (3 + 2) x 1.15 = 5.75 attack.
        ItemStack sword = AssemblyRecipe.find(List.of(part(Metal.IRON, "longsword_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1),
                new ItemStack(Items.LEATHER)), registries);
        helper.assertTrue(sword != null && Math.abs(attack(sword) - 5.75) < 0.001, "Common iron longsword attack should be 5.75, got " + (sword == null ? "none" : attack(sword)));

        // Iron chestplate: 4 plates + 4 nuggets + 2 leather -> 6 armor.
        ItemStack chest = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 4), new ItemStack(Items.IRON_NUGGET, 4),
                new ItemStack(Items.LEATHER, 2)), registries);
        helper.assertTrue(chest != null && chest.get(net.minecraft.core.component.DataComponents.EQUIPPABLE) != null, "Plates should make a wearable chestplate");

        // Wrong extras: no result.
        helper.assertTrue(AssemblyRecipe.find(List.of(head, new ItemStack(Items.DIRT)), registries) == null, "Dirt is not part of any recipe");

        // Recycling: a cast piece melts back whole, a forged item gives half of the metal of its head.
        int headAmount = registries.lookupOrThrow(ModRegistries.MOLD_SHAPE).getOrThrow(ModRegistries.shapeKey("pickaxe_head")).value().amount();
        var piece = FurnaceControllerBlockEntity.componentMelting(head, registries);
        helper.assertTrue(piece != null && piece.metal() == Metal.IRON && piece.amount() == headAmount, "Cast pickaxe head should melt into " + headAmount + " mB of iron");
        var recycled = FurnaceControllerBlockEntity.componentMelting(pickaxe, registries);
        helper.assertTrue(recycled != null && recycled.amount() == headAmount / 2, "Forged pickaxe should melt into " + headAmount / 2 + " mB, got " + (recycled == null ? "none" : recycled.amount()));
        helper.succeed();
    }


    /**
     * A powered blower on the base is found and switches "blowing" on; without redstone it is off.
     * A cold cast piece on a heating slab becomes hot again, keeps its purity and counts one reheat.
     */
    private static void blowerAndSlab(GameTestHelper helper) {
        BlockPos controllerPos = buildFurnace(helper);
        BlockPos blowerPos = new BlockPos(-1, 0, 1);
        BlockPos redstone = new BlockPos(-2, 0, 1);
        BlockPos slabPos = new BlockPos(0, 2, 1); // on top of the west wall
        helper.setBlock(blowerPos, ModBlocks.BLOWER.get().defaultBlockState());
        helper.setBlock(redstone, Blocks.REDSTONE_BLOCK.defaultBlockState());
        helper.setBlock(slabPos, ModBlocks.HEATING_SLAB.get().defaultBlockState());
        BlockPos groundSlab = new BlockPos(1, 0, -1); // on the ground, in front of the firebox
        helper.setBlock(groundSlab, ModBlocks.HEATING_SLAB.get().defaultBlockState());
        var furnace = helper.getBlockEntity(controllerPos, FurnaceControllerBlockEntity.class);
        var result = furnace.revalidate(helper.getLevel(), helper.getBlockState(controllerPos));
        helper.assertTrue(result.valid() && result.bellows().contains(helper.absolutePos(blowerPos)), "The blower should be found on the base");
        helper.assertTrue(result.heatingSlabs().contains(helper.absolutePos(slabPos)), "The heating slab should be found on the wall");
        helper.assertTrue(result.heatingSlabs().contains(helper.absolutePos(groundSlab)), "A heating slab on the ground against the base should be found");

        var slab = helper.getBlockEntity(slabPos, HeatingSlabBlockEntity.class);
        slab.setPiece(part(Metal.TIN, "plate", 42, false, 1));
        for (int i = 0; i < FurnaceConfig.REHEAT_TICKS.get(); i++) slab.heat(helper.getLevel(), 1000F);
        ItemStack hot = slab.piece();
        helper.assertTrue(hot.is(ModItems.HOT_PIECE.get()), "The piece on the slab should be hot now");
        helper.assertTrue(hot.getOrDefault(ModDataComponents.PURITY.get(), 0) == 42, "Purity should be kept");
        helper.assertTrue(hot.getOrDefault(ModDataComponents.REHEATS.get(), 0) == 1, "One reheat should be counted");

        helper.runAfterDelay(3, () -> {
            helper.assertTrue(furnace.data.get(FurnaceMenu.DATA_BLOWER) == 1, "A powered blower should be blowing");
            helper.setBlock(redstone, Blocks.AIR.defaultBlockState());
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(furnace.data.get(FurnaceMenu.DATA_BLOWER) == 0, "Without redstone the blower stops");
                helper.succeed();
            });
        });
    }

    /**
     * Metalworking Table: tongs (4x4 pattern) are found anywhere in the grid and mirrored; the vanilla
     * crafting table no longer makes them. Forged hammers of better metals give a bigger anvil bonus.
     */
    private static void metalworkingAndHammers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack c = new ItemStack(Items.COPPER_INGOT), s = new ItemStack(Items.STICK), e = ItemStack.EMPTY;
        // Tongs pattern "C  C" / " CC " / " SS " placed in the bottom rows of the 4x4 grid.
        List<ItemStack> grid = List.of(e, e, e, e, c, e, e, c, e, c, c, e, e, s, s, e);
        var input = net.minecraft.world.item.crafting.CraftingInput.ofPositioned(4, 4, grid).input();
        var recipe = level.recipeAccess().getRecipeFor(ModRecipes.METALWORKING.get(), input, level);
        helper.assertTrue(recipe.isPresent() && recipe.get().value().assemble(input).is(ModItems.TONGS.get()), "The table should make tongs");
        var vanilla = net.minecraft.world.item.crafting.CraftingInput.of(3, 2, List.of(c, e, c, e, s, e));
        helper.assertTrue(level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, vanilla, level).isEmpty(),
                "The vanilla crafting table should not make tongs any more");

        var registries = level.registryAccess();
        var basic = SmithHammerItem.bonus(new ItemStack(ModItems.SMITH_HAMMER.get()), registries);
        ItemStack tinHammer = ModItems.FORGED.get(ForgedKind.HAMMER).toStack();
        ForgedStats.apply(tinHammer, ForgedKind.HAMMER, Metal.TIN, 30, false, registries);
        ItemStack astralHammer = ModItems.FORGED.get(ForgedKind.HAMMER).toStack();
        ForgedStats.apply(astralHammer, ForgedKind.HAMMER, Metal.ASTRALIUM, 30, false, registries);
        var tin = SmithHammerItem.bonus(tinHammer, registries);
        var astral = SmithHammerItem.bonus(astralHammer, registries);
        helper.assertTrue(basic.zone() == 0 && tin.zone() > 0 && astral.zone() > tin.zone(), "Better metal = wider zone");
        helper.assertTrue(astral.speed() < tin.speed() && tin.speed() < 1F, "Better metal = slower marker");
        helper.assertTrue(astral.extraPurity() == 2 && tin.extraPurity() == 0, "Astralium hammer gives +2 purity on perfect strikes");

        // A perfect streak of 10 adds 10% to the stats: Common iron pickaxe attack 3 -> 3.3.
        ItemStack streaked = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(streaked, ForgedKind.PICKAXE, Metal.IRON, 30, false, 10, registries);
        helper.assertTrue(Math.abs(attack(streaked) - 3.3) < 0.001, "Streak 10 should give attack 3.3, got " + attack(streaked));
        helper.succeed();
    }
    private static ItemStack part(Metal metal, String shape, int purity, boolean quenched, int count) {
        ItemStack stack = CastPieces.cold(metal, ModRegistries.shapeKey(shape)).copyWithCount(count);
        stack.set(ModDataComponents.PURITY.get(), purity);
        if (quenched) stack.set(ModDataComponents.QUENCHED.get(), true);
        return stack;
    }

    private static double attack(ItemStack stack) {
        var modifiers = stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        for (var entry : modifiers.modifiers()) {
            if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) return entry.modifier().amount();
        }
        return 0;
    }

    private static List<Block> blocksOf(Metal metal) {
        List<Block> blocks = new java.util.ArrayList<>();
        ModBlocks.ORES.get(metal).values().forEach(b -> blocks.add(b.get()));
        blocks.add(ModBlocks.RAW_BLOCKS.get(metal).get());
        blocks.add(ModBlocks.STORAGE_BLOCKS.get(metal).get());
        return blocks;
    }

    private static Item pickaxe(MiningTier tier) {
        return switch (tier) {
            case STONE -> Items.STONE_PICKAXE;
            case IRON -> Items.IRON_PICKAXE;
            case DIAMOND -> Items.DIAMOND_PICKAXE;
            case NETHERITE -> Items.NETHERITE_PICKAXE;
        };
    }

    private static Item pickaxeBelow(MiningTier tier) {
        return switch (tier) {
            case STONE -> Items.WOODEN_PICKAXE;
            case IRON -> Items.STONE_PICKAXE;
            case DIAMOND -> Items.IRON_PICKAXE;
            case NETHERITE -> Items.DIAMOND_PICKAXE;
        };
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }

    private ModGameTests() {}
}
