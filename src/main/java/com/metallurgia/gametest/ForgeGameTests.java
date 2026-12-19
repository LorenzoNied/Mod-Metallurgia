package com.metallurgia.gametest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.casting.Heat;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forge.CrankBlock;
import com.metallurgia.forge.CrankBlockEntity;
import com.metallurgia.forge.CrankLinks;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.ForgeBeds;
import com.metallurgia.forge.ForgeHeat;
import com.metallurgia.forge.ForgeInteractions;
import com.metallurgia.forge.GrillBlock;
import com.metallurgia.forge.GrillBlockEntity;
import com.metallurgia.forge.Grills;
import com.metallurgia.forge.HearthBlock;
import com.metallurgia.forge.HearthBlockEntity;
import com.metallurgia.forge.Reheat;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.furnace.BellowsBlock;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldItem;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModDataMaps;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import static com.metallurgia.gametest.GameTestSupport.*;

/**
 * The forge: hearth, crucible, bellows, grill, molds and casting.
 * Game tests that run inside a real game server (./gradlew runGametest, or the /test command in a world).
 * Each @GameTest method is one test; they run in an empty structure and most finish in one tick.
 */
public class ForgeGameTests {
    /**
     * Each of the 22 molten metals is wired correctly: the bucket places the source,
     * the liquid block holds the source, and source and flowing share the same FluidType.
     */
    @GameTest
    public void moltenMetalsLinked(GameTestHelper helper) {
        for (Metal metal : Metal.values()) {
            if (!metal.hasFluid()) continue; // carbon lives only inside the furnace tank
            var molten = ModFluids.MOLTEN.get(metal);
            helper.assertTrue(molten != null, "No molten fluid for " + metal.id());
            helper.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(molten.source.get().getBucket()) == molten.bucket.get(), "Wrong bucket for " + metal.id());
            helper.assertTrue(molten.block.get().defaultBlockState().getFluidState().getType() == molten.source.get(), "Wrong block fluid for " + metal.id());
            helper.assertTrue(!molten.source.get().getFlowing(7).isSource() && molten.source.get().getFlowing(7).getType() == molten.source.get(), "Flowing part should belong to the same fluid for " + metal.id());
            helper.assertTrue(molten.block.get().defaultBlockState().getLightEmission() == 15, "Molten " + metal.id() + " should glow like lava");
            helper.assertTrue(molten.source.get().defaultFluidState().is(FluidTags.LAVA), "Molten " + metal.id() + " should act like lava (lava tag)");
        }
        helper.succeed();
    }

    /** The 23 default mold shapes are loaded from JSON, each with a clay cost. */
    @GameTest
    public void moldShapesLoaded(GameTestHelper helper) {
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
    @GameTest
    public void moldFiringKeepsShape(GameTestHelper helper) {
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

    /** The melting recipes give the agreed amounts (ingot 90, raw ore 90, crushed ore 60). */
    @GameTest
    public void meltingRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        checkMelting(helper, level, ModItems.INGOTS.get(Metal.TIN).get(), Metal.TIN, 90);
        checkMelting(helper, level, ModItems.RAW.get(Metal.TIN).get(), Metal.TIN, 90);
        checkMelting(helper, level, Items.RAW_IRON, Metal.IRON, 90);
        checkMelting(helper, level, ModItems.CRUSHED.get(Metal.IRON).get(), Metal.IRON, 60);
        // Vanilla tools and armor give back half: pickaxe 3 ingots -> 135 mB, chestplate 8 -> 360 mB.
        checkMelting(helper, level, Items.IRON_PICKAXE, Metal.IRON, 135);
        checkMelting(helper, level, Items.GOLDEN_CHESTPLATE, Metal.GOLD, 360);
        helper.succeed();
    }

    /** A forge hearth with fuel, once lit, burns one piece at a time and heats up; blaze rods heat faster; the fire spreads to the hearth beside it. */
    @GameTest(maxTicks = 300)
    public void hearthHeats(GameTestHelper helper) {
        BlockPos coalPos = new BlockPos(1, 1, 1), nextPos = new BlockPos(2, 1, 1), blazePos = new BlockPos(1, 1, 3);
        for (BlockPos p : List.of(coalPos, nextPos, blazePos)) helper.setBlock(p, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        var coal = helper.getBlockEntity(coalPos, HearthBlockEntity.class);
        var next = helper.getBlockEntity(nextPos, HearthBlockEntity.class);
        var blaze = helper.getBlockEntity(blazePos, HearthBlockEntity.class);
        helper.assertTrue(coal.addFuel(new ItemStack(Items.COAL)) && next.addFuel(new ItemStack(Items.CHARCOAL)) && blaze.addFuel(new ItemStack(Items.BLAZE_ROD)),
                "Fuel goes on the hearths");
        for (int i = 1; i < HearthBlockEntity.MAX_FUEL; i++) coal.addFuel(new ItemStack(Items.COAL));
        helper.assertFalse(coal.addFuel(new ItemStack(Items.COAL)), "At most 8 pieces");
        helper.assertTrue(coal.light(helper.getLevel()), "It lights");
        helper.assertTrue(next.isLit(), "The fire spreads to the hearth beside it");
        blaze.light(helper.getLevel());
        helper.runAfterDelay(200, () -> {
            helper.assertTrue(coal.temperature() > 200, "Coal heats the hearth: " + coal.temperature());
            helper.assertTrue(blaze.temperature() > coal.temperature(), "A blaze rod heats faster: " + blaze.temperature() + " vs " + coal.temperature());
            helper.assertTrue(coal.fuel().size() == 7 && !coal.burning().isEmpty(), "One piece burns at a time");
            helper.assertTrue(helper.getBlockState(coalPos).getValue(HearthBlock.LIT), "The block shows it burning");
            int light = helper.getLevel().getLightEmission(helper.absolutePos(coalPos));
            helper.assertTrue(light >= HearthBlock.LIT_LIGHT, "A lit forge lights the room: " + light);
            helper.succeed();
        });
    }

    /**
     * A small crucible takes raw ore, crushed ore and ingots (never blocks or nuggets) up to 270 mB; on a hot hearth
     * (the 1x1 forge, which only takes the small one) the tin melts into liquid.
     */
    @GameTest(maxTicks = 800)
    public void crucibleMeltsTin(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(ModItems.INGOTS.get(Metal.TIN).get())) == Crucibles.Insert.OK, "A tin ingot goes in");
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(ModBlocks.STORAGE_BLOCKS.get(Metal.TIN).get())) == Crucibles.Insert.NOT_MELTABLE, "Blocks do not go in");
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(ModItems.NUGGETS.get(Metal.TIN).get())) == Crucibles.Insert.NOT_MELTABLE, "Nuggets do not go in");
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(ModItems.RAW.get(Metal.TIN).get())) == Crucibles.Insert.OK, "Raw ore goes in");
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(ModItems.INGOTS.get(Metal.TIN).get())) == Crucibles.Insert.OK, "A third piece: 270 mB");
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(ModItems.CRUSHED.get(Metal.TIN).get())) == Crucibles.Insert.FULL, "Then it is full");
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        var hearth = helper.getBlockEntity(pos, HearthBlockEntity.class);
        helper.assertFalse(hearth.fits(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.MEDIUM).toStack()), "A single hearth only takes the small crucible");
        hearth.setCrucible(crucible);
        helper.succeedWhen(() -> {
            hearth.setTemperature(800); // no fuel: kept hot by hand (the crucible gets 75% = 600 °C)
            var c = Crucibles.contents(hearth.crucible());
            helper.assertTrue(c.solids().isEmpty() && c.liquidAmount() == 270, "Waiting for the tin to melt: " + c.liquidAmount() + " mB at " + c.temperature() + " °C");
            helper.assertTrue(Crucibles.isMolten(level, hearth.crucible()), "The tin is molten");
        });
    }

    /** Coal is the carbon (coal dust no longer goes in); sneaking with an empty hand takes back the last unmelted piece, a hot one only with tongs. */
    @GameTest
    public void crucibleGivesPiecesBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var carbon = Crucibles.meltOf(new ItemStack(Items.COAL), level);
        helper.assertTrue(carbon != null && carbon.metal() == Metal.CARBON && carbon.amount() == 10, "Coal is 10 mB of carbon");
        helper.assertTrue(Crucibles.meltOf(new ItemStack(Items.CHARCOAL), level) != null, "So is charcoal");
        helper.assertTrue(Crucibles.meltOf(new ItemStack(ModItems.COAL_DUST.get()), level) == null, "Coal dust does not go in");
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        var hearth = helper.getBlockEntity(pos, HearthBlockEntity.class);
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        Crucibles.insert(level, crucible, new ItemStack(Items.IRON_INGOT));
        Crucibles.insert(level, crucible, new ItemStack(Items.RAW_IRON));
        hearth.setCrucible(crucible);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        BlockPos at = helper.absolutePos(pos);
        ForgeInteractions.useEmpty(hearth, level, at, player);
        helper.assertTrue(player.getInventory().countItem(Items.RAW_IRON) == 1 && Crucibles.contents(hearth.crucible()).solids().size() == 1,
                "The last piece comes back out, the crucible stays on the forge");
        var c = Crucibles.contents(hearth.crucible());
        hearth.crucible().set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(c.solids(), c.liquid(), 900, level.getGameTime(), 0, 0, 0, 0));
        ForgeInteractions.useEmpty(hearth, level, at, player);
        helper.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 0, "Hot, without tongs: it burns and stays in");
        player.getInventory().add(ModItems.TONGS.toStack());
        ForgeInteractions.useEmpty(hearth, level, at, player);
        helper.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 1 && Crucibles.contents(hearth.crucible()).solids().isEmpty(),
                "With tongs in the inventory the hot piece comes out");
        helper.succeed();
    }

    /** The netherite forge heats 10x faster and cools 10x slower than a stone one, and burns lava; a stone one does not. */
    @GameTest(maxTicks = 200)
    public void netheriteForge(GameTestHelper helper) {
        BlockPos stonePos = new BlockPos(1, 1, 1), netheritePos = new BlockPos(4, 1, 1);
        helper.setBlock(stonePos, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        helper.setBlock(netheritePos, ModBlocks.NETHERITE_HEARTH.get().defaultBlockState());
        var stone = helper.getBlockEntity(stonePos, HearthBlockEntity.class);
        var netherite = helper.getBlockEntity(netheritePos, HearthBlockEntity.class);
        helper.assertTrue(netherite.isNetherite() && !stone.isNetherite(), "Only the netherite hearth is a netherite forge");
        helper.assertTrue(netherite.addFuel(new ItemStack(Items.LAVA_BUCKET)), "Lava goes on the netherite forge");
        helper.assertTrue(ModDataMaps.fuel(new ItemStack(Items.LAVA_BUCKET)).temperature() == 5000, "Lava is the hottest fire");
        stone.addFuel(new ItemStack(Items.COAL));
        netherite.ignite(); // lava needs no flint
        stone.light(helper.getLevel());
        helper.assertTrue(netherite.isLit(), "Lava lights by itself");
        // Two kept unlit, both set to 1000 °C: out of fuel the netherite one loses its heat faster (2% a second).
        BlockPos coolStone = new BlockPos(1, 1, 4), coolNetherite = new BlockPos(4, 1, 4);
        helper.setBlock(coolStone, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        helper.setBlock(coolNetherite, ModBlocks.NETHERITE_HEARTH.get().defaultBlockState());
        var stoneCooling = helper.getBlockEntity(coolStone, HearthBlockEntity.class);
        var netheriteCooling = helper.getBlockEntity(coolNetherite, HearthBlockEntity.class);
        stoneCooling.setTemperature(1000);
        netheriteCooling.setTemperature(1000);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(netherite.temperature() > stone.temperature() * 5, "Heats much faster: " + netherite.temperature() + " vs " + stone.temperature());
            int stoneLoss = 1000 - stoneCooling.temperature(), netheriteLoss = 1000 - netheriteCooling.temperature();
            helper.assertTrue(netheriteLoss > stoneLoss, "Out of fuel it cools fast: lost " + netheriteLoss + " vs " + stoneLoss);
            helper.assertTrue(netherite.meltSpeed() == FurnaceConfig.LAVA_MELTING.get() && netheriteCooling.meltSpeed() == FurnaceConfig.NETHERITE_MELTING.get() && stone.meltSpeed() == 1,
                    "12x on lava, 10x on anything else, 1x in stone");
            netheriteCooling.setTemperature(6000);
            stoneCooling.setTemperature(6000);
            helper.assertTrue(netheriteCooling.singleHeat() == 3750 && stoneCooling.singleHeat() == 2400, "A netherite 1x1 goes further than a stone one");
            helper.succeed();
        });
    }

    /** On the ground a crucible at 5000 °C is near 1500 °C in about 24 s, and what is solid does not melt however hot it is. */
    @GameTest
    public void crucibleOnGround(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        ItemStack crucible = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(new CrucibleContents.Solid(new ItemStack(Items.RAW_IRON), Metal.IRON, 90, true)), List.of(), 5000, level.getGameTime(), 0, 0, 0, 0));
        for (int i = 0; i < 20 * 24; i++) Crucibles.tickOnGround(level, pos, crucible);
        int temperature = Crucibles.contents(crucible).temperature();
        helper.assertTrue(temperature >= 1100 && temperature <= 2000, "24 s on the ground brings 5000 °C near 1500 °C: " + temperature);
        helper.assertTrue(Crucibles.contents(crucible).solids().size() == 1, "On the ground nothing melts");
        helper.succeed();
    }

    /** A crucible follows the fire at its real rate (small 60 °C/s, large 30), speeded up by the forge, and cools at 10 °C/s. */
    @GameTest(maxTicks = 100)
    public void crucibleHeatRate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        ItemStack small = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.SMALL).toStack(), large = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        ItemStack fast = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        for (int i = 1; i <= 41; i++) {
            helper.runAfterDelay(i, () -> {
                Crucibles.tick(level, pos, small, 4000);
                Crucibles.tick(level, pos, large, 4000);
                Crucibles.tick(level, pos, fast, 4900, FurnaceConfig.LAVA_MELTING.get());
            });
        }
        for (int i = 42; i <= 62; i++) helper.runAfterDelay(i, () -> Crucibles.tick(level, pos, small, 20));
        helper.runAfterDelay(41, () -> {
            // 40 ticks after the first one; the first one starts from the ambient temperature.
            int s = Crucibles.contents(small).temperature(), l = Crucibles.contents(large).temperature(), f = Crucibles.contents(fast).temperature();
            helper.assertTrue(s >= 130 && s <= 150, "A small crucible gains 60 °C/s: " + s);
            helper.assertTrue(l >= 70 && l <= 90, "A large one 30 °C/s: " + l);
            helper.assertTrue(f >= 700 && f <= 760, "A large one on lava in a netherite forge 12x that: " + f);
        });
        helper.runAfterDelay(63, () -> {
            int s = Crucibles.contents(small).temperature();
            helper.assertTrue(s >= 125 && s <= 145, "It cools at 10 °C/s: " + s);
            helper.succeed();
        });
    }

    /**
     * Whatever is on the grill (0 to 4 crucibles, small, medium, large or mixed, and 0 to 3 pieces): drawn on a fine grid,
     * no point is under two things, and nothing reaches past the grate. Alone things lie in the middle; with crucibles the
     * pieces go to the corners; it only shrinks when it must.
     */
    @GameTest
    public void grillLayoutNeverOverlaps(GameTestHelper helper) {
        List<int[]> loads = new ArrayList<>();
        for (int count = 0; count <= GrillBlockEntity.MAX_CRUCIBLES; count++) {
            for (int width : new int[]{6, 9, 12}) {
                int[] widths = new int[count];
                Arrays.fill(widths, width);
                loads.add(widths);
            }
        }
        loads.add(new int[]{12, 6, 9});
        loads.add(new int[]{6, 12, 9, 12});
        for (int[] widths : loads) {
            for (int pieces = 0; pieces <= GrillBlockEntity.MAX_PIECES; pieces++) {
                checkLayout(helper, Arrays.toString(widths) + " and " + pieces + " pieces", widths, GrillBlockEntity.layout(widths, pieces), 0.1F);
            }
        }
        // Things keep their places, so any sides and corners can be taken, in any order: large and mixed crucibles.
        for (int sideSet = 1; sideSet < 1 << GrillBlockEntity.MAX_CRUCIBLES; sideSet++) {
            for (int slotSet = 0; slotSet < 1 << GrillBlockEntity.MAX_PIECES; slotSet++) {
                int[] sides = bits(sideSet), slots = bits(slotSet);
                for (int mix = 0; mix < 2; mix++) {
                    int[] widths = new int[sides.length];
                    for (int i = 0; i < widths.length; i++) widths[i] = mix == 0 ? 12 : new int[]{6, 12, 9}[i % 3];
                    checkLayout(helper, "sides " + Arrays.toString(sides) + " " + Arrays.toString(widths) + ", pieces at " + Arrays.toString(slots), widths,
                            GrillBlockEntity.layout(widths, sides, slots), 0.25F);
                }
            }
        }
        var piecesAlone = GrillBlockEntity.layout(new int[0], 1);
        helper.assertTrue(piecesAlone.scale() == 1 && piecesAlone.pieces()[0][0] == 0 && piecesAlone.pieces()[0][1] == 0, "A piece alone lies in the middle");
        helper.assertTrue(GrillBlockEntity.layout(new int[0], 3).scale() == 1, "Three pieces alone: full size");
        var crucibleAlone = GrillBlockEntity.layout(new int[]{12}, 0);
        helper.assertTrue(crucibleAlone.scale() == 1 && crucibleAlone.crucibles()[0][0] == 0 && crucibleAlone.crucibles()[0][1] == 0, "A crucible alone sits in the middle");
        var withCrucible = GrillBlockEntity.layout(new int[]{9}, 2);
        for (float[] piece : withCrucible.pieces()) helper.assertTrue(Math.abs(piece[0]) > 6 && Math.abs(piece[1]) > 6, "Beside a crucible the pieces go to the corners");
        var two = GrillBlockEntity.layout(new int[]{9, 9}, 0);
        helper.assertTrue(two.scale() == 1 && two.crucibles()[0][0] < 0 && two.crucibles()[1][0] > 0 && two.crucibles()[0][1] == 0, "Two crucibles: one to each side, full size");
        helper.succeed();
    }

    /** The set bits of a number, lowest first: the places taken. */
    private static int[] bits(int set) {
        return java.util.stream.IntStream.range(0, 8).filter(i -> (set >> i & 1) != 0).toArray();
    }

    /** Everything in this layout has a place, stays on the grate, lies on nothing else (checked on a grid this fine) and is not shrunk past 0.6. */
    private static void checkLayout(GameTestHelper helper, String what, int[] widths, GrillBlockEntity.Layout layout, float step) {
        float half = GrillBlockEntity.HALF;
        List<float[][]> shapes = new ArrayList<>();
        for (int i = 0; i < widths.length; i++) {
            shapes.add(GrillBlockEntity.square(layout.crucibles()[i][0], layout.crucibles()[i][1], widths[i] * layout.scale(), 0));
        }
        for (float[] piece : layout.pieces()) shapes.add(GrillBlockEntity.square(piece[0], piece[1], GrillBlockEntity.PIECE * layout.scale(), piece[2]));
        helper.assertTrue(shapes.size() == widths.length + layout.pieces().length, what + ": everything has a place");
        for (float[][] shape : shapes) {
            for (float[] corner : shape) helper.assertTrue(Math.abs(corner[0]) <= half + 0.01 && Math.abs(corner[1]) <= half + 0.01, what + ": on the grate");
        }
        for (float x = -half; x <= half; x += step) {
            for (float z = -half; z <= half; z += step) {
                int under = 0;
                for (float[][] shape : shapes) if (inside(shape, x, z)) under++;
                if (under > 1) helper.fail(what + ": two things over " + x + "/" + z);
            }
        }
        helper.assertTrue(layout.scale() >= 0.6F, what + ": drawn at " + layout.scale());
    }

    /** Whether a point lies inside a square given by its corners in turn. */
    private static boolean inside(float[][] square, float x, float z) {
        boolean positive = false, negative = false;
        for (int k = 0; k < 4; k++) {
            float[] a = square[k], b = square[(k + 1) % 4];
            float cross = (b[0] - a[0]) * (z - a[1]) - (b[1] - a[1]) * (x - a[0]);
            if (cross > 0) positive = true;
            if (cross < 0) negative = true;
        }
        return !(positive && negative);
    }

    /**
     * A player standing beside the grill (eyes above it, looking down at a slant) takes what they look at, where it is drawn
     * (GrillRenderer: a grill along Z is one along X turned a quarter), from any side, either way round, however many there are.
     */
    @GameTest
    public void grillAimFromTheSide(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        for (Direction.Axis axis : List.of(Direction.Axis.X, Direction.Axis.Z)) {
            helper.setBlock(pos, ModBlocks.FORGE_GRILL.get().defaultBlockState().setValue(GrillBlock.AXIS, axis));
            var grill = helper.getBlockEntity(pos, GrillBlockEntity.class);
            for (int crucibles = 0; crucibles <= GrillBlockEntity.MAX_CRUCIBLES; crucibles++) {
                for (int pieces = crucibles == 0 ? 1 : 0; pieces <= GrillBlockEntity.MAX_PIECES; pieces++) {
                    while (!grill.crucibles().isEmpty()) grill.slot(0).setCrucible(ItemStack.EMPTY);
                    while (!grill.pieces().isEmpty()) grill.takePiece(0);
                    for (int i = 0; i < crucibles; i++) grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.LARGE).toStack());
                    for (int i = 0; i < pieces; i++) grill.addPiece(new ItemStack(Items.IRON_INGOT));
                    BlockPos world = helper.absolutePos(pos);
                    for (double[] stand : new double[][]{{-1.7, -1.1}, {1.6, 1.3}, {-0.4, 1.8}, {1.8, -0.6}}) {
                        Vec3 eye = new Vec3(world.getX() + 0.5 + stand[0], world.getY() + 1.6, world.getZ() + 0.5 + stand[1]);
                        String where = "Along " + axis + ", " + crucibles + " crucibles and " + pieces + " pieces, standing at " + stand[0] + "/" + stand[1];
                        for (int i = 0; i < crucibles + pieces; i++) {
                            boolean isPiece = i >= crucibles;
                            int index = isPiece ? i - crucibles : i;
                            var layout = grill.layout();
                            float[] spot = isPiece ? layout.pieces()[index] : layout.crucibles()[index];
                            float x = axis == Direction.Axis.Z ? -spot[1] : spot[0], z = axis == Direction.Axis.Z ? spot[0] : spot[1];
                            Vec3 at = new Vec3(world.getX() + 0.5 + x / 16.0, world.getY() + (isPiece ? 2.5 : 5 * layout.scale()) / 16.0, world.getZ() + 0.5 + z / 16.0);
                            var aim = grill.aimed(eye, at.subtract(eye).normalize(), false);
                            boolean right = aim != null && aim.piece() == isPiece && aim.index() == index;
                            if (!right && aim != null && !aim.piece()) { // a crucible standing in front hides it: the look is on that crucible
                                float[] front = layout.crucibles()[aim.index()];
                                float fx = axis == Direction.Axis.Z ? -front[1] : front[0], fz = axis == Direction.Axis.Z ? front[0] : front[1];
                                Vec3 frontAt = new Vec3(world.getX() + 0.5 + fx / 16.0, at.y, world.getZ() + 0.5 + fz / 16.0);
                                right = eye.distanceTo(frontAt) < eye.distanceTo(at);
                            }
                            helper.assertTrue(right, where + ": looking at " + (isPiece ? "piece " : "crucible ") + index + " picks " + aim);
                        }
                    }
                }
            }
        }
        helper.succeed();
    }

    /**
     * Taking a piece or a crucible off the grill never moves the others to where it was (that looked like the wrong one was
     * taken): each keeps its place. Only a change of the grill's way (pieces alone, or beside crucibles) moves them.
     */
    @GameTest
    public void grillThingsKeepTheirPlaces(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.FORGE_GRILL.get().defaultBlockState());
        var grill = helper.getBlockEntity(pos, GrillBlockEntity.class);
        Function<Integer, String> piece = i -> Arrays.toString(grill.layout().pieces()[i]);
        Function<Integer, String> crucible = i -> Arrays.toString(grill.layout().crucibles()[i]);
        // Pieces alone.
        for (int i = 0; i < 3; i++) grill.addPiece(new ItemStack(Items.IRON_INGOT));
        String second = piece.apply(1), third = piece.apply(2);
        grill.takePiece(0);
        helper.assertTrue(piece.apply(0).equals(second) && piece.apply(1).equals(third), "Pieces alone: taking one leaves the others where they lie");
        grill.addPiece(new ItemStack(Items.GOLD_INGOT));
        helper.assertTrue(grill.pieceSlot(2) == 0, "A new piece goes to the free place");
        // Beside crucibles.
        for (int i = 0; i < 3; i++) grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.MEDIUM).toStack());
        String[] pieces = {piece.apply(0), piece.apply(1), piece.apply(2)};
        String[] crucibles = {crucible.apply(0), crucible.apply(1), crucible.apply(2)};
        grill.takePiece(1);
        helper.assertTrue(piece.apply(0).equals(pieces[0]) && piece.apply(1).equals(pieces[2]), "Beside crucibles: taking a piece leaves the others in their corners");
        helper.assertTrue(crucible.apply(0).equals(crucibles[0]), "...and the crucibles where they are");
        grill.slot(0).setCrucible(ItemStack.EMPTY);
        helper.assertTrue(grill.crucibleSide(0) == 1 && grill.crucibleSide(1) == 2, "Taking a crucible leaves the others at their sides");
        helper.assertTrue(crucible.apply(0).equals(crucibles[1]) || grill.layout().scale() != 1, "...drawn where they were");
        grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
        helper.assertTrue(grill.crucibleSide(2) == 0, "A new crucible goes to the free side");
        helper.succeed();
    }

    /** A click on the grill takes what the player looks at, whichever it is; the rest then lies the way the new count lays it. */
    @GameTest
    public void grillTakesWhatYouAimAt(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.FORGE_GRILL.get().defaultBlockState());
        var grill = helper.getBlockEntity(pos, GrillBlockEntity.class);
        BlockPos world = helper.absolutePos(pos);
        var down = new Vec3(0, -1, 0);
        Function<float[], Vec3> above = spot -> new Vec3(world.getX() + 0.5 + spot[0] / 16.0, world.getY() + 2, world.getZ() + 0.5 + spot[1] / 16.0);
        grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
        grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
        grill.addPiece(new ItemStack(Items.IRON_INGOT));
        grill.addPiece(new ItemStack(Items.GOLD_INGOT));
        grill.addPiece(new ItemStack(Items.COPPER_INGOT));
        helper.assertTrue(new GrillBlockEntity.Aim(false, 1).equals(grill.aimed(above.apply(grill.layout().crucibles()[1]), down, false)), "Looking at the second crucible");
        var picked = Grills.pick(helper.getLevel(), above.apply(grill.layout().crucibles()[0]), down, 5);
        helper.assertTrue(picked != null && picked.getBlockPos().equals(world), "A crucible at the edge of the grill can be aimed at");
        var third = grill.aimed(above.apply(grill.layout().pieces()[2]), down, false);
        helper.assertTrue(new GrillBlockEntity.Aim(true, 2).equals(third), "Looking at the third piece");
        helper.assertTrue(grill.takePiece(third.index()).is(Items.COPPER_INGOT), "That piece is the one taken");
        var first = grill.aimed(above.apply(grill.layout().pieces()[0]), down, false);
        helper.assertTrue(grill.takePiece(first.index()).is(Items.IRON_INGOT), "Then the first one");
        float[] goldSpot = grill.layout().pieces()[0];
        var gold = grill.aimed(above.apply(goldSpot), down, false);
        helper.assertTrue(grill.takePiece(gold.index()).is(Items.GOLD_INGOT), "And the gold, in its corner");
        helper.assertTrue(grill.aimed(above.apply(goldSpot), down, true) == null, "With an item in hand only crucibles count");
        // A look at nothing on the grill (through a gap, at the bed under it) is at nothing on it.
        grill.addPiece(new ItemStack(Items.IRON_INGOT));
        float[] corner = grill.layout().pieces()[0], crucible = grill.layout().crucibles()[0];
        helper.assertTrue(grill.aimed(above.apply(new float[]{corner[0], -corner[1]}), down, false) == null, "A look at an empty corner takes nothing");
        helper.assertTrue(grill.aimed(above.apply(new float[]{crucible[0] + 2.5F, crucible[1] + 2.5F}), down, false) != null, "The edge of a crucible is still that crucible");
        for (int i = 0; i < 3; i++) grill.addPiece(new ItemStack(Items.IRON_INGOT));
        helper.assertTrue(grill.pieces().size() == 4 && !grill.addPiece(new ItemStack(Items.IRON_INGOT)), "Four pieces fit, not five");
        helper.succeed();
    }

    /** The mechanical bellows pump by themselves while powered; from smith level 25 the anvil gets easier. */
    @GameTest(maxTicks = 100)
    public void mechanicalBellows(GameTestHelper helper) {
        helper.assertTrue(SmithSkill.anvilZone(25) == 1F && SmithSkill.anvilSpeed(15) == 1F && SmithSkill.zoneBonus(15) == 0F, "Up to level 25: no relief");
        helper.assertTrue(SmithSkill.anvilZone(30) > 1.05F && SmithSkill.anvilSpeed(30) < 1F, "Level 30: wider zone, slower marker");
        var none = SmithHammerItem.Bonus.NONE;
        var bestHammer = new SmithHammerItem.Bonus(0.55F, 0.7F, 2);
        helper.assertTrue(SmithSkill.benchZone(1, none) == 1F && SmithSkill.benchSpeed(1, none) == 1F, "A beginner with a basic hammer: as before");
        helper.assertTrue(Math.abs(SmithSkill.benchZone(1, bestHammer) - 1.55F) < 0.01F && Math.abs(SmithSkill.benchSpeed(1, bestHammer) - 0.7F) < 0.01F, "The hammer counts as on the anvil at the bench");
        helper.assertTrue(SmithSkill.benchZone(30, none) > 1.05F && SmithSkill.benchSpeed(30, none) < 1F, "The smith's level eases it too");
        BlockPos hearthPos = new BlockPos(1, 1, 1);
        helper.setBlock(hearthPos, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        helper.setBlock(new BlockPos(2, 1, 1), ModBlocks.TUYERE.get().defaultBlockState());
        helper.setBlock(new BlockPos(3, 1, 1), ModBlocks.MECHANICAL_BELLOWS.get().defaultBlockState());
        var hearth = helper.getBlockEntity(hearthPos, HearthBlockEntity.class);
        helper.runAfterDelay(30, () -> helper.assertTrue(hearth.bellows() == 0, "Without redstone it waits"));
        helper.runAfterDelay(31, () -> helper.setBlock(new BlockPos(3, 2, 1), Blocks.REDSTONE_BLOCK.defaultBlockState()));
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(hearth.bellows() > FurnaceConfig.BELLOWS_STEP.get().floatValue(), "Powered, it pumps by itself: " + hearth.bellows());
            helper.succeed();
        });
    }

    /** 10 copper ingots and 1 tin ingot melted in a large crucible turn into 990 mB of bronze. */
    @GameTest
    public void crucibleAlloy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        for (int i = 0; i < 10; i++) Crucibles.insert(level, crucible, new ItemStack(Items.COPPER_INGOT));
        Crucibles.insert(level, crucible, new ItemStack(ModItems.INGOTS.get(Metal.TIN).get()));
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        for (int i = 0; i < 20 * 60 * 5 && !Crucibles.contents(crucible).solids().isEmpty(); i++) Crucibles.tick(level, pos, crucible, 1250);
        Crucibles.tick(level, pos, crucible, 1250);
        var liquid = Crucibles.contents(crucible).liquid();
        helper.assertTrue(liquid.size() == 1 && liquid.get(0).metal() == Metal.BRONZE && liquid.get(0).amount() == 990, "Expected 990 mB of bronze, got " + liquid);
        helper.succeed();
    }

    /** Pouring: molten tin from a crucible fills an ingot mold (the rest stays in the crucible); solidified metal does not pour; the piece cools into an ingot. */
    @GameTest(maxTicks = 400)
    public void castingFromCrucible(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), List.of(new CrucibleContents.Liquid(Metal.TIN, 135)), 600, level.getGameTime(), 0, 0, 0, 0));
        ItemStack cold = crucible.copy();
        cold.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), List.of(new CrucibleContents.Liquid(Metal.TIN, 135)), 100, level.getGameTime(), 0, 0, 0, 0));
        BlockPos moldPos = new BlockPos(1, 1, 1);
        helper.setBlock(moldPos, ModBlocks.CASTING_MOLD.get().defaultBlockState());
        var mold = helper.getBlockEntity(moldPos, CastingMoldBlockEntity.class);
        mold.setMold(ModItems.CERAMIC_MOLD.get().withShape(CastPieces.INGOT));
        helper.assertTrue("solid".equals(Crucibles.pour(level, cold, mold)), "Metal that cooled down and set does not pour");
        helper.assertTrue(Crucibles.pour(level, crucible, mold) == null, "The molten tin pours");
        helper.assertTrue(Crucibles.contents(crucible).liquidAmount() == 45, "90 mB went into the ingot mold, 45 stay in the crucible");
        helper.assertTrue(mold.isFull(), "The ingot mold is full");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mold.phase() == CastingMoldBlockEntity.Phase.HOT, "Waiting for the piece: " + mold.phase()))
                .thenExecute(() -> {
                    ItemStack hot = mold.takePiece(helper.getLevel());
                    helper.assertTrue(hot.is(ModItems.HOT_PIECE.get()), "Expected a hot piece, got " + hot);
                    helper.assertTrue(CastPieces.cooled(hot).is(ModItems.INGOTS.get(Metal.TIN).get()), "The hot piece should cool into a tin ingot");
                })
                .thenSucceed();
    }

    /** A ceramic crucible above 1800 °C cracks every few seconds and bursts after 3 cracks; a refractory one holds; water cools at once. */
    @GameTest
    public void crucibleCracks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        ItemStack ceramic = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        ceramic.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), List.of(), 2000, level.getGameTime(), 0, 0, 0, 0));
        boolean burst = false;
        int ticks = 0;
        while (!burst && ticks < 20 * 120) {
            burst = Crucibles.tick(level, pos, ceramic, 2100);
            ticks++;
            if (ticks == FurnaceConfig.CRACK_INTERVAL.get() * 20) {
                helper.assertTrue(Crucibles.contents(ceramic).cracks() == 1, "One crack after " + ticks + " ticks");
            }
        }
        helper.assertTrue(burst && ticks == FurnaceConfig.CRACK_INTERVAL.get() * 20 * (Crucibles.MAX_CRACKS + 1), "It bursts after 3 cracks, at tick " + ticks);
        ItemStack refractory = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        refractory.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), List.of(), 2000, level.getGameTime(), 0, 0, 0, 0));
        for (int i = 0; i < 20 * 40; i++) helper.assertFalse(Crucibles.tick(level, pos, refractory, 2100), "A refractory crucible holds 2,100 °C");
        helper.assertTrue(Crucibles.contents(refractory).cracks() == 0, "...without cracking");
        helper.assertFalse(Crucibles.quench(level, pos, refractory), "Water does not break a refractory crucible");
        helper.assertTrue(Crucibles.temperature(refractory, level.getGameTime()) < 400, "Water cools it at once: " + Crucibles.temperature(refractory, level.getGameTime()));
        helper.succeed();
    }

    /** The netherite crucible stands any heat: far above the refractory limit (a netherite bed in the Nether) it never cracks. */
    @GameTest
    public void netheriteCrucibleHolds(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        ItemStack netherite = ModItems.NETHERITE_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        helper.assertTrue(Crucibles.refractory(netherite) && Crucibles.netherite(netherite), "It counts as refractory and as netherite");
        netherite.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), List.of(), 7000, level.getGameTime(), 0, 0, 0, 0));
        for (int i = 0; i < 20 * 60; i++) helper.assertFalse(Crucibles.tick(level, pos, netherite, 7500), "A netherite crucible holds 7,500 °C");
        helper.assertTrue(Crucibles.contents(netherite).cracks() == 0, "...without cracking");
        ItemStack refractory = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        refractory.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), List.of(), 7000, level.getGameTime(), 0, 0, 0, 0));
        boolean burst = false;
        for (int i = 0; i < 20 * 60 && !burst; i++) burst = Crucibles.tick(level, pos, refractory, 7500);
        helper.assertTrue(burst, "The refractory one bursts at that heat");
        helper.assertTrue(netherite.getItem().components().has(net.minecraft.core.component.DataComponents.DAMAGE_RESISTANT), "It does not burn in lava");
        helper.succeed();
    }

    /** A cast piece reheats on the embers where a crucible would go (one on a lone hearth), never beside a crucible; purity is kept. */
    @GameTest(maxTicks = 600)
    public void hearthReheat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(1, 1, 1), other = new BlockPos(3, 1, 1);
        helper.setBlock(pos, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        helper.setBlock(other, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        HearthBlockEntity hearth = helper.getBlockEntity(pos, HearthBlockEntity.class);
        for (int i = 0; i < 8; i++) hearth.addFuel(new ItemStack(Items.COAL));
        hearth.light(level);
        hearth.setTemperature(1600);
        helper.assertTrue(hearth.addPiece(part(Metal.TIN, "plate", 42, false, 1)), "A piece lies on the embers");
        helper.assertFalse(hearth.addPiece(part(Metal.TIN, "plate", 42, false, 1)), "Only one on a lone hearth");
        HearthBlockEntity withCrucible = helper.getBlockEntity(other, HearthBlockEntity.class);
        withCrucible.setCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
        helper.assertFalse(withCrucible.addPiece(part(Metal.TIN, "plate", 42, false, 1)), "No piece beside a crucible");
        helper.succeedWhen(() -> {
            ItemStack piece = hearth.pieces().get(0);
            helper.assertTrue(piece.is(ModItems.HOT_PIECE.get()), "The piece should be hot again");
            helper.assertTrue(piece.getOrDefault(ModDataComponents.PURITY.get(), 0) == 42, "Purity should be kept");
            helper.assertTrue(piece.getOrDefault(ModDataComponents.REHEATS.get(), 0) == 1, "One reheat should be counted");
        });
    }

    /** There is no reheat limit (past the free ones each reheat costs purity), and a reheated piece holds its heat for a while. */
    @GameTest
    public void reheatHoldsHeat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack piece = part(Metal.TIN, "plate", 42, false, 1);
        piece.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.ROUGH);
        piece.set(ModDataComponents.REHEATS.get(), FurnaceConfig.FREE_REHEATS.get());
        ItemStack[] out = new ItemStack[1];
        int progress = 0;
        for (int i = 0; i < FurnaceConfig.REHEAT_TICKS.get() && out[0] == null; i++) {
            progress = Reheat.tick(level, helper.absolutePos(BlockPos.ZERO), piece, 1600, progress, out);
        }
        helper.assertTrue(out[0] != null, "A piece past the free reheats still heats up");
        int purity = out[0].getOrDefault(ModDataComponents.PURITY.get(), 0);
        helper.assertTrue(purity == 42 - FurnaceConfig.REHEAT_PURITY_LOSS.get(), "...losing a little purity, got " + purity);
        Heat heat = out[0].get(ModDataComponents.HEAT.get());
        long now = level.getGameTime();
        helper.assertTrue(heat.temperature(now) == heat.startTemperature() && heat.temperature(now + 200) < heat.startTemperature(), "Out of the fire it starts to cool at once");
        // On a fire too cool to reheat it, a piece cools only down to the fire's heat, then keeps its temperature (each its own).
        int work = (int) Math.round(Crucibles.meltingPoint(level.registryAccess(), Metal.TIN) * FurnaceConfig.WORK_TEMPERATURE.get());
        ItemStack cooler = out[0].copy(), hotter = out[0].copy();
        cooler.set(ModDataComponents.HEAT.get(), new Heat(now - 1, work - 30));
        hotter.set(ModDataComponents.HEAT.get(), new Heat(now - 1, work - 5));
        Reheat.tick(level, helper.absolutePos(BlockPos.ZERO), cooler, work - 10, 0, new ItemStack[1]);
        Reheat.tick(level, helper.absolutePos(BlockPos.ZERO), hotter, work - 10, 0, new ItemStack[1]);
        helper.assertTrue(cooler.get(ModDataComponents.HEAT.get()).castTime() == now + Reheat.HOLD_AHEAD && cooler.get(ModDataComponents.HEAT.get()).temperature(now + Reheat.HOLD_AHEAD) == work - 30,
                "A piece cooler than the fire stops cooling while it lies there (its heat set ahead, so the players see it hold)");
        Reheat.offFire(cooler, level);
        helper.assertTrue(cooler.get(ModDataComponents.HEAT.get()).castTime() == now && cooler.get(ModDataComponents.HEAT.get()).temperature(now + 200) < work - 30,
                "Taken off the fire it starts to cool at once, from the heat it had");
        helper.assertTrue(hotter.get(ModDataComponents.HEAT.get()).castTime() == now - 1, "A piece hotter than the fire goes on cooling down to it");
        helper.succeed();
    }

    /** Nine hearths in a 3x3 build one bed: their fuel heaps in the middle (up to 64), one crucible of any size in the middle; breaking one undoes it. */
    @GameTest
    public void forgeBed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos center = new BlockPos(2, 1, 2);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) helper.setBlock(center.offset(dx, 0, dz), ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        }
        // Fuel on two hearths before they join (the bed forms on the next tick; here at once).
        for (int i = 0; i < 8; i++) {
            helper.getBlockEntity(center.west(), HearthBlockEntity.class).addFuel(new ItemStack(Items.COAL));
            helper.getBlockEntity(center, HearthBlockEntity.class).addFuel(new ItemStack(Items.COAL));
        }
        ForgeBeds.update(level, helper.absolutePos(center));
        helper.assertTrue(helper.getBlockState(center).getValue(HearthBlock.PART) == com.metallurgia.forge.BedPart.CENTER, "The middle is the bed's center");
        helper.assertTrue(helper.getBlockState(center.north().east()).getValue(HearthBlock.PART) == com.metallurgia.forge.BedPart.NORTH_EAST, "A corner knows its place");
        HearthBlockEntity middle = helper.getBlockEntity(center, HearthBlockEntity.class);
        HearthBlockEntity west = helper.getBlockEntity(center.west(), HearthBlockEntity.class);
        helper.assertTrue(middle.fuel().size() == 16 && west.fuel().isEmpty(), "The fuel heaps in the middle: " + middle.fuel().size() + " / " + west.fuel().size());
        helper.assertTrue(west.master() == middle, "A side works the middle");
        int added = 0;
        while (west.master().addFuel(new ItemStack(Items.COAL))) added++;
        helper.assertTrue(added == 48 && middle.fuel().size() == 64, "The heap takes 64 pieces, took " + (16 + added));
        // Three pieces to reheat fit in the middle of a bed.
        for (int i = 0; i < 3; i++) helper.assertTrue(middle.addPiece(part(Metal.TIN, "plate", 42, false, 1)), "Piece " + (i + 1) + " in the bed");
        helper.assertFalse(middle.addPiece(part(Metal.TIN, "plate", 42, false, 1)), "Three is the most");
        apart(helper, middle.spots(), "Three pieces in the bed");
        // Taking one off leaves the others where they lie; the next one finds room of its own.
        float[] first = middle.spots().get(0), last = middle.spots().get(2);
        middle.takePiece(1);
        helper.assertTrue(middle.spots().get(0) == first && middle.spots().get(1) == last, "The others stay where they lie");
        helper.assertTrue(middle.addPiece(part(Metal.TIN, "plate", 42, false, 1)), "A piece goes back");
        apart(helper, middle.spots(), "After taking one off");
        for (int i = 0; i < 3; i++) middle.takePiece();
        // Many tries: any pieces, taken off in any order, never lie on each other.
        RandomSource random = RandomSource.create(7);
        List<float[]> spots = new ArrayList<>();
        for (int round = 0; round < 2000; round++) {
            if (spots.size() == 3 || spots.size() > 0 && random.nextBoolean()) spots.remove(random.nextInt(spots.size()));
            else spots.add(HearthBlockEntity.newSpot(spots, random));
            apart(helper, spots, "Round " + round);
        }
        ItemStack large = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        helper.assertTrue(middle.fits(large) && !west.fits(large), "Any crucible in the middle");
        middle.setCrucible(large);
        middle.setTemperature(3000);
        helper.assertTrue(Math.abs(middle.bedHeat() - 3000) < 1, "The middle's crucible gets the bed's heat");
        // A hearth taken away: the bed comes apart, the middle keeps what a lone hearth holds.
        helper.setBlock(center.east(), Blocks.AIR.defaultBlockState());
        helper.assertTrue(helper.getBlockState(center).getValue(HearthBlock.PART) == com.metallurgia.forge.BedPart.SINGLE, "No bed without nine hearths");
        helper.assertTrue(middle.fuel().size() == 8 && middle.crucible().isEmpty(), "Back to 8 pieces and no large crucible: " + middle.fuel().size());
        helper.succeed();
    }

    /** No two of these spots (pixels from the middle) closer than a piece is wide across its corners: they never overlap. */
    private static void apart(GameTestHelper helper, List<float[]> spots, String when) {
        for (int i = 0; i < spots.size(); i++) {
            float[] a = spots.get(i);
            float r = (float) Math.hypot(a[0], a[1]);
            helper.assertTrue(r >= HearthBlockEntity.SPOT_NEAR - 0.01F && r <= HearthBlockEntity.SPOT_FAR + 0.01F, when + ": a spot in the middle of the bed, " + r);
            for (int j = i + 1; j < spots.size(); j++) {
                float[] b = spots.get(j);
                double d = Math.hypot(a[0] - b[0], a[1] - b[1]);
                helper.assertTrue(d >= 6.4 * Math.sqrt(2), when + ": two pieces too close, " + d + " pixels");
            }
        }
    }

    /**
     * The grill is hung by clicking a pulley; its chain is drawn, not built. The crank moves it down to
     * the embers and up again, carrying its crucibles: three medium or two large fit. Right over the bed
     * it gets 110% of its heat, 25% less per block higher; it cannot come down onto a crucible on the bed,
     * and it falls when its pulley goes.
     */
    @GameTest(maxTicks = 100)
    public void grillOnChain(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos center = new BlockPos(2, 1, 2);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) helper.setBlock(center.offset(dx, 0, dz), ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        }
        ForgeBeds.update(level, helper.absolutePos(center));
        HearthBlockEntity middle = helper.getBlockEntity(center, HearthBlockEntity.class);
        middle.setTemperature(1000);
        BlockPos pulley = center.above(5);
        helper.setBlock(pulley, ModBlocks.FORGE_PULLEY.get().defaultBlockState());
        BlockPos pulleyAbs = helper.absolutePos(pulley);
        helper.assertTrue(Grills.hang(level, pulleyAbs, Direction.Axis.X) == null, "Hung on the pulley");
        helper.assertBlockPresent(ModBlocks.FORGE_GRILL.get(), center.above(4));
        GrillBlockEntity grill = helper.getBlockEntity(center.above(4), GrillBlockEntity.class);
        // Four crucibles of any size: four large ones too.
        for (int i = 0; i < 4; i++) helper.assertTrue(grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.LARGE).toStack()), "Large crucible " + (i + 1) + " fits");
        helper.assertFalse(grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack()), "Four is the most");
        float high = ForgeHeat.grill(level, helper.absolutePos(center.above(4))); // 4 blocks up: too far from the embers
        helper.assertTrue(Math.abs(high - 20) < 2, "4 blocks up: no heat, got " + high);
        helper.assertTrue(HearthBlock.contactDamage(250) == 0 && HearthBlock.contactDamage(300) == 1
                && HearthBlock.contactDamage(1000) == 2 && HearthBlock.contactDamage(3000) == 4, "Standing on the forge: 1 to 4 damage");
        for (int i = 0; i < 3; i++) helper.assertTrue(Grills.move(level, pulleyAbs, true) == null, "The crank lowers it, turn " + (i + 1));
        helper.assertBlockPresent(ModBlocks.FORGE_GRILL.get(), center.above(1));
        helper.assertBlockPresent(Blocks.AIR, center.above(2));
        helper.assertTrue(Math.abs(ForgeHeat.grill(level, helper.absolutePos(center.above(1))) - 1100) < 2, "Right over the embers: 110%");
        helper.assertTrue("metallurgia.grill.bottom".equals(Grills.move(level, pulleyAbs, true)), "It cannot go into the hearths");
        helper.assertTrue(helper.getBlockEntity(center.above(1), GrillBlockEntity.class).crucibles().size() == 4, "The crucibles moved with the grill");
        helper.assertTrue(Grills.move(level, pulleyAbs, false) == null, "Sneaking raises it");
        helper.assertBlockPresent(ModBlocks.FORGE_GRILL.get(), center.above(2));
        helper.assertTrue(Math.abs(ForgeHeat.grill(level, helper.absolutePos(center.above(2))) - (20 + (1100 - 20) * 0.4F)) < 2, "One block higher: 40%");
        // A crucible in the middle of the bed: the grill cannot come down onto it.
        middle.setCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
        helper.assertTrue("metallurgia.grill.crucible_below".equals(Grills.move(level, pulleyAbs, true)), "A crucible below stops it");
        // Without its pulley the grill falls (drops).
        helper.setBlock(pulley, Blocks.AIR.defaultBlockState());
        helper.succeedWhen(() -> helper.assertBlockNotPresent(ModBlocks.FORGE_GRILL.get(), center.above(2)));
    }

    /** A crucible in a fire of 500 °C or more blackens with soot, a step every 10 seconds. */
    @GameTest(maxTicks = 300)
    public void crucibleSoot(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        HearthBlockEntity hearth = helper.getBlockEntity(pos, HearthBlockEntity.class);
        for (int i = 0; i < 8; i++) hearth.addFuel(new ItemStack(Items.COAL));
        hearth.light(helper.getLevel());
        hearth.setTemperature(1200);
        hearth.setCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
        helper.assertTrue(Crucibles.soot(hearth.crucible()) == 0, "A new crucible is clean");
        helper.succeedWhen(() -> helper.assertTrue(Crucibles.soot(hearth.crucible()) > 0, "The fire blackens it"));
    }

    /** A crank links to a pulley with an iron chain (click the crank, then the pulley), up to 8 blocks away, and then turns that pulley. */
    @GameTest
    public void crankLink(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pulley = new BlockPos(1, 7, 1), near = new BlockPos(1, 2, 6), far = new BlockPos(9, 1, 9);
        helper.setBlock(pulley, ModBlocks.FORGE_PULLEY.get().defaultBlockState());
        helper.setBlock(near, ModBlocks.FORGE_CRANK.get().defaultBlockState());
        helper.setBlock(far, ModBlocks.FORGE_CRANK.get().defaultBlockState());
        ItemStack chains = new ItemStack(Items.IRON_CHAIN, 3);
        CrankLinks.start(level, player, helper.absolutePos(far));
        CrankLinks.finish(level, player, chains, helper.absolutePos(pulley));
        helper.assertTrue(helper.getBlockEntity(far, CrankBlockEntity.class).pulley() == null && chains.getCount() == 3, "Too far: no link");
        CrankLinks.start(level, player, helper.absolutePos(near));
        CrankLinks.finish(level, player, chains, helper.absolutePos(pulley));
        helper.assertTrue(helper.absolutePos(pulley).equals(helper.getBlockEntity(near, CrankBlockEntity.class).pulley()), "Linked");
        helper.assertTrue(chains.getCount() == 2, "The link costs a chain");
        helper.assertTrue(helper.absolutePos(pulley).equals(CrankBlock.pulley(level, helper.absolutePos(near), helper.getBlockState(near))), "The crank turns that pulley");
        helper.succeed();
    }

    /** Bellows against a tuyere that touches a hearth: each pump reaches every joined hearth, up to +30%; without a tuyere nothing. */
    @GameTest
    public void bellowsThroughTuyere(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(new BlockPos(2, 1, 1), ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        helper.setBlock(new BlockPos(3, 1, 1), ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.TUYERE.get().defaultBlockState());
        helper.setBlock(new BlockPos(0, 1, 1), ModBlocks.BELLOWS.get().defaultBlockState());
        var hearths = BellowsBlock.hearths(level, helper.absolutePos(new BlockPos(0, 1, 1)));
        helper.assertTrue(hearths.size() == 2, "Both joined hearths get the air, found " + hearths.size());
        for (int i = 0; i < 20; i++) hearths.forEach(HearthBlockEntity::pump);
        var far = helper.getBlockEntity(new BlockPos(3, 1, 1), HearthBlockEntity.class);
        helper.assertTrue(Math.abs(far.bellows() - 0.30F) < 0.001F, "Bonus should cap at 30%, got " + far.bellows());
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE.defaultBlockState());
        helper.assertTrue(BellowsBlock.hearths(level, helper.absolutePos(new BlockPos(0, 1, 1))).isEmpty(), "Without the tuyere the bellows reach nothing");
        helper.succeed();
    }

    /** Raw ore leaves slag: every 4 raw ores melted, one Slag rises out of the crucible. */
    @GameTest
    public void crucibleSlag(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.MEDIUM).toStack();
        for (int i = 0; i < 4; i++) Crucibles.insert(level, crucible, new ItemStack(ModItems.RAW.get(Metal.TIN).get()));
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        for (int i = 0; i < 20 * 60 * 3 && !Crucibles.contents(crucible).solids().isEmpty(); i++) Crucibles.tick(level, pos, crucible, 600);
        helper.assertTrue(Crucibles.contents(crucible).liquidAmount() == 360, "4 raw tin = 360 mB, got " + Crucibles.contents(crucible).liquidAmount());
        helper.assertItemEntityPresent(ModItems.SLAG.get(), new BlockPos(1, 2, 1), 2.0);
        helper.succeed();
    }

    /** Cooling results: ingot molds give real ingots, other shapes give a cast piece of that metal. */
    @GameTest
    public void castPieceResults(GameTestHelper helper) {
        helper.assertTrue(CastPieces.cold(Metal.TIN, CastPieces.INGOT).is(ModItems.INGOTS.get(Metal.TIN).get()), "Tin ingot mold should give a tin ingot");
        helper.assertTrue(CastPieces.cold(Metal.COPPER, CastPieces.NUGGET).is(Items.COPPER_NUGGET), "Copper nugget mold should give a copper nugget");
        ItemStack blade = CastPieces.cold(Metal.TIN, ModRegistries.shapeKey("katana_blade"));
        helper.assertTrue(blade.is(ModItems.CAST_PIECE.get()) && blade.get(ModDataComponents.CAST_METAL.get()) == Metal.TIN,
                "Katana mold should give a tin cast piece, got " + blade);
        ItemStack bronze = CastPieces.cold(Metal.BRONZE, CastPieces.INGOT);
        helper.assertTrue(bronze.is(ModItems.INGOTS.get(Metal.BRONZE).get()), "Bronze ingot mold should give a bronze ingot (phase 7)");
        helper.succeed();
    }

    /** Block mold: a cold block piece is the metal block; a mold the crucible ran out on closes with what it has and gives ingots and nuggets. */
    @GameTest(maxTicks = 600)
    public void blockMoldAndLeftovers(GameTestHelper helper) { // waits for the metal to solidify
        helper.assertTrue(CastPieces.cold(Metal.TIN, CastPieces.BLOCK).is(ModBlocks.STORAGE_BLOCKS.get(Metal.TIN).get().asItem()), "A block piece of tin is a tin block");
        helper.assertTrue(CastPieces.cold(Metal.IRON, CastPieces.BLOCK).is(Items.IRON_BLOCK), "...and of iron, an iron block");
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.CASTING_MOLD.get().defaultBlockState());
        var mold = helper.getBlockEntity(pos, CastingMoldBlockEntity.class);
        ItemStack moldItem = new ItemStack(ModItems.CERAMIC_MOLD.get());
        moldItem.set(ModDataComponents.MOLD_SHAPE.get(), CastPieces.INGOT);
        mold.setMold(moldItem);
        mold.fill(helper.getLevel(), Metal.TIN, 55); // only 55 of 90 mB left in the crucible
        helper.assertTrue(mold.finishPartial(helper.getLevel()), "The ingot mold closes with what it got");
        helper.runAfterDelay(FurnaceConfig.SOLIDIFY_TICKS.get() + 2, () -> {
            ItemStack taken = mold.takePiece(helper.getLevel());
            helper.assertTrue(taken.isEmpty(), "55 mB: no whole ingot");
            helper.assertItemEntityPresent(ModItems.NUGGETS.get(Metal.TIN).get(), pos.above(), 1.5);
            helper.succeed();
        });
    }
}
