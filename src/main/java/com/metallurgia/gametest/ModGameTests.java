package com.metallurgia.gametest;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MiningTier;
import com.metallurgia.mold.MoldItem;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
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

    public static void register(IEventBus modEventBus) {
        FUNCTIONS.register(modEventBus);
        modEventBus.addListener(ModGameTests::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(id("default"));
        for (var function : List.of(METAL_PROPERTIES_LOADED, PICKAXE_TIERS, ORES_DROP_RAW, MOLTEN_METALS_LINKED,
                MOLD_SHAPES_LOADED, MOLD_FIRING_KEEPS_SHAPE)) {
            // "minecraft:empty" is a 1x1x1 empty structure; these tests do not need to build anything.
            event.registerTest(function.getId(), new FunctionGameTestInstance(function.key(),
                    new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 0, true)));
        }
    }

    /** Every one of the 22 metals (alloys included) has its JSON loaded with sane values. */
    private static void metalPropertiesLoaded(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.METAL);
        for (Metal metal : Metal.values()) {
            var properties = registry.get(ModRegistries.key(metal));
            helper.assertTrue(properties.isPresent(), "Missing metal properties for " + metal.id());
            helper.assertTrue(properties.get().value().meltingPoint() > 0, "Melting point must be positive: " + metal.id());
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
