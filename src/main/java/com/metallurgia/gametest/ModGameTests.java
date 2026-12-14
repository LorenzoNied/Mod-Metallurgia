package com.metallurgia.gametest;

import java.util.List;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.SmithHammerItem;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.casting.Heat;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgingAnvilBlockEntity;
import com.metallurgia.forging.HorseGear;
import com.metallurgia.forging.Quality;
import com.metallurgia.forging.Rune;
import com.metallurgia.forging.Sharpening;
import com.metallurgia.forging.VillagerOrders;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.ForgeHeat;
import com.metallurgia.forge.GrillBlockEntity;
import com.metallurgia.forge.Grills;
import com.metallurgia.forge.HearthBlock;
import com.metallurgia.forge.HearthBlockEntity;
import com.metallurgia.forge.Reheat;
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
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

/**
 * Automated tests that run inside a real game server (./gradlew runGametest,
 * or the /test command in a world).
 *
 * Each @GameTest method is one test (Fabric GameTest API, "entrypoints.fabric-gametest").
 * They run in an empty structure; most finish in one tick.
 */
@SuppressWarnings("removal") // makeMockServerPlayerInLevel: no replacement yet that puts the mock player in the level
public class ModGameTests {
    /** Every one of the 22 metals (alloys included) has its JSON loaded with sane values. */
    @GameTest
    public void metalPropertiesLoaded(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.METAL);
        for (Metal metal : Metal.values()) {
            var properties = registry.get(ModRegistries.key(metal));
            helper.assertTrue(properties.isPresent(), "Missing metal properties for " + metal.id());
            helper.assertTrue(properties.get().value().meltingPoint() >= 0, "Melting point cannot be negative: " + metal.id());
        }
        helper.succeed();
    }

    /** The right pickaxe mines each block; the tier just below does not. */
    @GameTest
    public void pickaxeTiers(GameTestHelper helper) {
        for (Metal metal : Metal.oreMetals()) {
            var registries = helper.getLevel().registryAccess();
            ItemStack enough = pickaxe(metal.tier(), registries);
            ItemStack tooWeak = pickaxeBelow(metal.tier(), registries);
            for (Block block : blocksOf(metal)) {
                BlockState state = block.defaultBlockState();
                helper.assertTrue(enough.isCorrectToolForDrops(state), enough + " should mine " + block);
                helper.assertFalse(tooWeak.isCorrectToolForDrops(state), tooWeak + " should not mine " + block);
            }
        }
        helper.succeed();
    }

    /**
     * Ore balance: stronger ores are harder and, from level 5, blast-proof; the fantasy crystals need a legendary (level 7) pickaxe;
     * level 1 ores drop 1 to 3 raw pieces, the others 1; the hammer comes back worn from the manual's recipe.
     */
    @GameTest
    public void oreBalance(GameTestHelper helper) {
        var level = helper.getLevel();
        var registries = level.registryAccess();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        BlockState tin = ModBlocks.ORES.get(Metal.TIN).get(com.metallurgia.metal.OreBase.STONE).get().defaultBlockState();
        BlockState cobalt = ModBlocks.ORES.get(Metal.COBALT).get(com.metallurgia.metal.OreBase.DEEPSLATE).get().defaultBlockState();
        BlockState ignite = ModBlocks.ORES.get(Metal.IGNITE).get(com.metallurgia.metal.OreBase.NETHERRACK).get().defaultBlockState();
        BlockState crystal = ModBlocks.ORES.get(Metal.VOID_CRYSTAL).get(com.metallurgia.metal.OreBase.END_STONE).get().defaultBlockState();
        float tinHard = tin.getDestroySpeed(level, pos), cobaltHard = cobalt.getDestroySpeed(level, pos);
        float igniteHard = ignite.getDestroySpeed(level, pos), crystalHard = crystal.getDestroySpeed(level, pos);
        helper.assertTrue(tinHard == 3.0F && tinHard < cobaltHard && cobaltHard < igniteHard && igniteHard < crystalHard,
                "Stronger ores are harder: " + tinHard + " " + cobaltHard + " " + igniteHard + " " + crystalHard);
        helper.assertTrue(ignite.getBlock().getExplosionResistance() >= 1200 && tin.getBlock().getExplosionResistance() < 10,
                "Legendary ores resist explosions, tin does not");
        helper.assertFalse(pickaxe(MiningTier.ASTRAL, registries).isCorrectToolForDrops(crystal), "An astralium pickaxe should not mine the fantasy crystals");
        helper.assertTrue(pickaxe(MiningTier.LEGENDARY, registries).isCorrectToolForDrops(crystal), "An ignite pickaxe should mine the fantasy crystals");
        helper.assertTrue(pickaxe(MiningTier.ASTRAL, registries).isCorrectToolForDrops(ignite), "An astralium pickaxe should mine the legendary ores");
        helper.assertFalse(new ItemStack(Items.NETHERITE_PICKAXE).isCorrectToolForDrops(crystal), "Netherite should not mine the fantasy crystals");
        // Drops: tin 1-3 (sometimes more than 1), cobalt always 1.
        ItemStack tinPick = pickaxe(MiningTier.STONE, registries), steelPick = pickaxe(MiningTier.STEEL, registries);
        int most = 0;
        for (int i = 0; i < 40; i++) {
            int tinCount = Block.getDrops(tin, level, pos, null, null, tinPick).stream().mapToInt(ItemStack::getCount).sum();
            int cobaltCount = Block.getDrops(cobalt, level, pos, null, null, steelPick).stream().mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(tinCount >= 1 && tinCount <= 3 && cobaltCount == 1, "Tin drops 1-3, cobalt 1: " + tinCount + " " + cobaltCount);
            most = Math.max(most, tinCount);
        }
        helper.assertTrue(most > 1, "Tin sometimes drops more than 1 raw piece");
        var back = ModItems.SMITH_HAMMER.get().getCraftingRemainder(ModItems.SMITH_HAMMER.toStack());
        helper.assertTrue(back != null && back.create().getDamageValue() == 1, "The hammer comes back from the manual's recipe, 1 point worn");
        ItemStack worn = ModItems.SMITH_HAMMER.toStack();
        worn.setDamageValue(50);
        var repair = net.minecraft.world.item.crafting.CraftingInput.of(2, 1, List.of(worn, worn.copy()));
        helper.assertTrue(net.minecraft.world.item.crafting.RepairItemRecipe.INSTANCE.getRemainingItems(repair).stream().allMatch(ItemStack::isEmpty),
                "Repairing 2 hammers in the grid gives neither back (no duplication)");
        helper.succeed();
    }

    /** The example of the progression: cobalt needs steel, adamantite needs cobalt, astralium needs adamantite (or netherite). */
    @GameTest
    public void pickaxeProgression(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        BlockState cobalt = ModBlocks.ORES.get(Metal.COBALT).get(com.metallurgia.metal.OreBase.DEEPSLATE).get().defaultBlockState();
        BlockState adamantite = ModBlocks.ORES.get(Metal.ADAMANTITE).get(com.metallurgia.metal.OreBase.DEEPSLATE).get().defaultBlockState();
        BlockState astralium = ModBlocks.ORES.get(Metal.ASTRALIUM).get(com.metallurgia.metal.OreBase.END_STONE).get().defaultBlockState();
        helper.assertTrue(pickaxe(MiningTier.STEEL, registries).isCorrectToolForDrops(cobalt), "A steel pickaxe should mine cobalt");
        helper.assertFalse(pickaxe(MiningTier.IRON, registries).isCorrectToolForDrops(cobalt), "A silver pickaxe should not mine cobalt");
        helper.assertTrue(new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(cobalt), "Diamond counts as level 3: mines cobalt");
        helper.assertFalse(new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(adamantite), "Diamond should not mine adamantite");
        helper.assertTrue(pickaxe(MiningTier.COBALT, registries).isCorrectToolForDrops(adamantite), "A cobalt pickaxe should mine adamantite");
        helper.assertFalse(pickaxe(MiningTier.COBALT, registries).isCorrectToolForDrops(astralium), "A cobalt pickaxe should not mine astralium");
        helper.assertTrue(pickaxe(MiningTier.ADAMANTITE, registries).isCorrectToolForDrops(astralium), "An adamantite pickaxe should mine astralium");
        helper.assertTrue(new ItemStack(Items.NETHERITE_PICKAXE).isCorrectToolForDrops(astralium), "Netherite counts as level 5: mines astralium");
        helper.succeed();
    }

    /** Breaking an ore with the right pickaxe (no enchantments) drops 1 raw ore (1 to 3 for level 1 ores). */
    @GameTest
    public void oresDropRaw(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        for (Metal metal : Metal.oreMetals()) {
            Item raw = ModItems.RAW.get(metal).get();
            ItemStack tool = pickaxe(metal.tier(), helper.getLevel().registryAccess());
            for (var ore : ModBlocks.ORES.get(metal).values()) {
                List<ItemStack> drops = Block.getDrops(ore.get().defaultBlockState(), helper.getLevel(), pos, null, null, tool);
                int most = metal.tier().level() == 1 ? 3 : 1;
                helper.assertTrue(drops.size() == 1 && drops.getFirst().is(raw) && drops.getFirst().getCount() >= 1 && drops.getFirst().getCount() <= most,
                        ore.getId() + " dropped " + drops + " instead of 1 to " + most + " " + raw);
            }
        }
        helper.succeed();
    }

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
            helper.assertTrue(molten.source.get().getBucket() == molten.bucket.get(), "Wrong bucket for " + metal.id());
            helper.assertTrue(molten.block.get().defaultBlockState().getFluidState().getType() == molten.source.get(), "Wrong block fluid for " + metal.id());
            helper.assertTrue(molten.flowing.get().isSame(molten.source.get()), "Flowing and source should be the same fluid for " + metal.id());
            helper.assertTrue(molten.block.get().defaultBlockState().getLightEmission() == 15, "Molten " + metal.id() + " should glow like lava");
            helper.assertTrue(molten.source.get().defaultFluidState().is(net.minecraft.tags.FluidTags.LAVA), "Molten " + metal.id() + " should act like lava (lava tag)");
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

    private static void checkMelting(GameTestHelper helper, ServerLevel level, Item item, Metal metal, int amount) {
        var recipe = level.recipeAccess().getRecipeFor(ModRecipes.MELTING.get(), new SingleRecipeInput(new ItemStack(item)), level);
        helper.assertTrue(recipe.isPresent(), "No melting recipe for " + item);
        helper.assertTrue(recipe.get().value().metal() == metal && recipe.get().value().amount() == amount,
                item + " melts into " + recipe.get().value().amount() + " mB of " + recipe.get().value().metal());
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
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        BlockPos at = helper.absolutePos(pos);
        com.metallurgia.forge.ForgeInteractions.useEmpty(hearth, level, at, player);
        helper.assertTrue(player.getInventory().countItem(Items.RAW_IRON) == 1 && Crucibles.contents(hearth.crucible()).solids().size() == 1,
                "The last piece comes back out, the crucible stays on the forge");
        var c = Crucibles.contents(hearth.crucible());
        hearth.crucible().set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(c.solids(), c.liquid(), 900, level.getGameTime(), 0, 0, 0, 0));
        com.metallurgia.forge.ForgeInteractions.useEmpty(hearth, level, at, player);
        helper.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 0, "Hot, without tongs: it burns and stays in");
        player.getInventory().add(ModItems.TONGS.toStack());
        com.metallurgia.forge.ForgeInteractions.useEmpty(hearth, level, at, player);
        helper.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 1 && Crucibles.contents(hearth.crucible()).solids().isEmpty(),
                "With tongs in the inventory the hot piece comes out");
        helper.succeed();
    }

    /** Gems are cut into tool heads too (a jade pickaxe), and the smith's level sets the purity of a cut: 100 from level 10. */
    @GameTest
    public void gemPickaxe(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        helper.assertTrue(com.metallurgia.gem.Gems.CUTS.contains("pickaxe_head") && com.metallurgia.gem.Gems.cost(registries, "pickaxe_head") == 3, "A pickaxe head takes 3 gems");
        for (String cut : com.metallurgia.gem.Gems.CUTS) {
            helper.assertTrue(com.metallurgia.gem.Gems.cost(registries, cut) <= com.metallurgia.gem.LapidaryTableBlockEntity.MAX_GEMS, cut + " fits on the table");
        }
        ItemStack head = part(Metal.JADE, "pickaxe_head", 60, false, 1);
        ItemStack pickaxe = AssemblyRecipe.find(List.of(head, new ItemStack(ModItems.WOODEN_HANDLE.get())), registries);
        helper.assertTrue(pickaxe != null && pickaxe.is(ModItems.FORGED.get(ForgedKind.PICKAXE).get())
                && pickaxe.get(ModDataComponents.CAST_METAL.get()) == Metal.JADE, "Jade pickaxe head + wooden handle = jade pickaxe");
        helper.assertTrue(com.metallurgia.gem.Gems.cutPurity(30, 1) == 31 && com.metallurgia.gem.Gems.cutPurity(70, 10) == 80, "The cuts plus 1 per smith level");
        helper.assertTrue(com.metallurgia.gem.Gems.cutPurity(70, 29) == 99 && com.metallurgia.gem.Gems.cutPurity(70, 30) == 100, "100 only at level 30 with every cut clean");
        helper.assertTrue(com.metallurgia.gem.Gems.cutPurity(10, 10) == 20, "Level 10 is no longer perfect by itself");
        helper.succeed();
    }

    /** A fusion only casts its own pieces: valorite pours into a halberd head or a plate, not a long sword blade; the bench says so. */
    @GameTest
    public void fusionOnlyItsPieces(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var registries = level.registryAccess();
        helper.assertFalse(com.metallurgia.forging.Fusions.allowsShape(Metal.VALORITE, ModRegistries.shapeKey("longsword_blade"), registries), "No valorite long sword");
        helper.assertTrue(com.metallurgia.forging.Fusions.allowsShape(Metal.VALORITE, ModRegistries.shapeKey("halberd_head"), registries), "Its halberd");
        helper.assertTrue(com.metallurgia.forging.Fusions.allowsShape(Metal.VALORITE, ModRegistries.shapeKey("plate"), registries), "Its armor");
        helper.assertTrue(com.metallurgia.forging.Fusions.allowsShape(Metal.VALORITE, ModRegistries.shapeKey("guard"), registries), "A guard takes any metal");
        helper.assertTrue(com.metallurgia.forging.Fusions.allowsShape(Metal.CATACLYSMITE, ModRegistries.shapeKey("longsword_blade"), registries), "Cataclysmite makes the long sword");
        helper.assertTrue(com.metallurgia.forging.Fusions.allowsShape(Metal.IRON, ModRegistries.shapeKey("longsword_blade"), registries), "Other metals: anything");
        helper.assertTrue(com.metallurgia.forging.Fusions.allowsShape(Metal.VALORITE, CastPieces.INGOT, registries), "A fusion still pours into an ingot mold");
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), List.of(new CrucibleContents.Liquid(Metal.VALORITE, 270)), 4000, level.getGameTime(), 0, 0, 0, 0));
        BlockPos moldPos = new BlockPos(1, 1, 1);
        helper.setBlock(moldPos, ModBlocks.CASTING_MOLD.get().defaultBlockState());
        var mold = helper.getBlockEntity(moldPos, CastingMoldBlockEntity.class);
        mold.setMold(ModItems.CERAMIC_MOLD.get().withShape(ModRegistries.shapeKey("longsword_blade")));
        helper.assertTrue("fusion_shape".equals(Crucibles.pour(level, crucible, mold)), "The mold refuses a valorite long sword blade");
        helper.assertTrue(Crucibles.contents(crucible).liquidAmount() == 270, "Nothing was poured");
        var message = com.metallurgia.forging.Fusions.benchProblem(List.of(part(Metal.VALORITE, "longsword_blade", 40, false, 1)), registries);
        helper.assertTrue(message != null, "The bench tells what valorite makes");
        helper.assertTrue(com.metallurgia.forging.Fusions.benchProblem(List.of(part(Metal.VALORITE, "halberd_head", 40, false, 1)), registries) == null, "Its own pieces: no warning");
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
        helper.assertTrue(com.metallurgia.registry.ModDataMaps.fuel(new ItemStack(Items.LAVA_BUCKET)).temperature() == 5000, "Lava is the hottest fire");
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
            helper.assertTrue(netherite.meltSpeed() == com.metallurgia.config.FurnaceConfig.LAVA_MELTING.get() && netheriteCooling.meltSpeed() == com.metallurgia.config.FurnaceConfig.NETHERITE_MELTING.get() && stone.meltSpeed() == 1,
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
                Crucibles.tick(level, pos, fast, 4900, com.metallurgia.config.FurnaceConfig.LAVA_MELTING.get());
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

    /** Great pieces come out different: up to 8% either way, and a masterwork with a trait of its kind. A plain one stays as it was. */
    @GameTest
    public void masterworksVary(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var random = net.minecraft.util.RandomSource.create(7);
        ItemStack master = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(master, ForgedKind.LONGSWORD, Metal.IRON, 100, false, registries);
        double baseAttack = attack(master);
        int baseDurability = master.getMaxDamage();
        java.util.Set<com.metallurgia.forging.ForgeTrait> traits = new java.util.HashSet<>();
        java.util.Set<Integer> durabilities = new java.util.HashSet<>();
        for (int i = 0; i < 200; i++) {
            ItemStack copy = master.copy();
            com.metallurgia.forging.ForgeVariation.apply(copy, random);
            var trait = copy.get(ModDataComponents.FORGE_TRAIT.get());
            helper.assertTrue(trait != null, "Every masterwork has a trait");
            traits.add(trait);
            durabilities.add(copy.getMaxDamage());
            if (trait != com.metallurgia.forging.ForgeTrait.TOUGH) helper.assertTrue(Math.abs(copy.getMaxDamage() / (double) baseDurability - 1) <= 0.09, "Durability within 8%");
            if (trait != com.metallurgia.forging.ForgeTrait.SHARP) helper.assertTrue(Math.abs(attack(copy) / baseAttack - 1) <= 0.09, "Strength within 8%");
        }
        helper.assertTrue(traits.equals(java.util.Set.of(com.metallurgia.forging.ForgeTrait.SHARP, com.metallurgia.forging.ForgeTrait.NIMBLE,
                com.metallurgia.forging.ForgeTrait.BALANCED, com.metallurgia.forging.ForgeTrait.TOUGH)), "A sword gets the weapon traits: " + traits);
        helper.assertTrue(durabilities.size() > 5, "They come out different");
        ItemStack excellent = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(excellent, ForgedKind.LONGSWORD, Metal.IRON, 80, false, registries);
        com.metallurgia.forging.ForgeVariation.apply(excellent, random);
        helper.assertFalse(excellent.has(ModDataComponents.FORGE_TRAIT.get()), "An excellent piece varies but has no trait");
        ItemStack good = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(good, ForgedKind.LONGSWORD, Metal.IRON, 60, false, registries);
        ItemStack goodBefore = good.copy();
        com.metallurgia.forging.ForgeVariation.apply(good, random);
        helper.assertTrue(ItemStack.isSameItemSameComponents(good, goodBefore), "Below excellent nothing changes");
        ItemStack boots = ModItems.FORGED.get(ForgedKind.BOOTS).toStack();
        ForgedStats.apply(boots, ForgedKind.BOOTS, Metal.IRON, 100, false, registries);
        com.metallurgia.forging.ForgeVariation.give(boots, ForgedKind.BOOTS, com.metallurgia.forging.ForgeTrait.LIGHT);
        helper.assertTrue(boots.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS).modifiers().stream()
                .anyMatch(e -> e.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)), "Light boots make you faster");
        ItemStack pickaxe = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(pickaxe, ForgedKind.PICKAXE, Metal.IRON, 100, false, registries);
        float before = pickaxe.get(net.minecraft.core.component.DataComponents.TOOL).rules().get(1).speed().orElse(0F);
        com.metallurgia.forging.ForgeVariation.give(pickaxe, ForgedKind.PICKAXE, com.metallurgia.forging.ForgeTrait.SWIFT);
        helper.assertTrue(pickaxe.get(net.minecraft.core.component.DataComponents.TOOL).rules().get(1).speed().orElse(0F) > before * 1.2F, "A swift pickaxe mines faster");
        helper.succeed();
    }

    /** The word bank: every place has its words, every text fills its slots in both languages, and the biomes land where they should. */
    @GameTest
    public void legendWords(GameTestHelper helper) {
        for (var region : com.metallurgia.forging.LegendWords.Region.values()) {
            helper.assertTrue(region.nouns.length >= 10 && region.adjectives.length >= 8 && region.lines.length >= 5, region + " has enough words");
            for (String[] noun : region.nouns) helper.assertTrue(noun[0].matches("(do|da|dos|das) .*"), "A noun says its gender: " + noun[0]);
            for (String[] line : region.lines) helper.assertTrue(line[0].contains("%3$s") && line[1].contains("%3$s"), "A place line speaks of the title: " + line[0]);
        }
        for (var use : com.metallurgia.forging.LegendWords.Use.values()) helper.assertTrue(use.lines.length >= 6, use + " has enough lines");
        for (ForgedKind kind : ForgedKind.values()) {
            helper.assertTrue(com.metallurgia.forging.LegendWords.name(kind) != null && com.metallurgia.forging.LegendWords.Use.of(kind) != null, kind + " has a name and a use");
        }
        java.util.function.BiPredicate<String, com.metallurgia.forging.LegendWords.Region> in = (biome, region) -> com.metallurgia.forging.LegendWords.Region.of("overworld", biome) == region;
        helper.assertTrue(in.test("snowy_taiga", com.metallurgia.forging.LegendWords.Region.SNOW) && in.test("old_growth_birch_forest", com.metallurgia.forging.LegendWords.Region.FOREST)
                && in.test("deep_dark", com.metallurgia.forging.LegendWords.Region.CAVES) && in.test("warm_ocean", com.metallurgia.forging.LegendWords.Region.OCEAN)
                && in.test("jagged_peaks", com.metallurgia.forging.LegendWords.Region.MOUNTAIN) && in.test("eroded_badlands", com.metallurgia.forging.LegendWords.Region.DESERT)
                && in.test("meadow", com.metallurgia.forging.LegendWords.Region.PLAINS), "Biomes land in their places");
        helper.assertTrue(com.metallurgia.forging.LegendWords.Region.of("nether", "crimson_forest") == com.metallurgia.forging.LegendWords.Region.CRIMSON
                && com.metallurgia.forging.LegendWords.Region.of("end", "the_end") == com.metallurgia.forging.LegendWords.Region.END_CENTER
                && com.metallurgia.forging.LegendWords.Region.of("end", "end_highlands") == com.metallurgia.forging.LegendWords.Region.END_OUTER, "Nether and End too");
        helper.assertTrue(com.metallurgia.forging.LegendWords.Altitude.of(150) == com.metallurgia.forging.LegendWords.Altitude.SKY && com.metallurgia.forging.LegendWords.Altitude.of(64) == com.metallurgia.forging.LegendWords.Altitude.SURFACE
                && com.metallurgia.forging.LegendWords.Altitude.of(10) == com.metallurgia.forging.LegendWords.Altitude.UNDERGROUND && com.metallurgia.forging.LegendWords.Altitude.of(-30) == com.metallurgia.forging.LegendWords.Altitude.ABYSS, "Heights");
        // Twenty masterworks made in one place never share a title.
        var names = new java.util.HashSet<String>();
        for (int i = 0; i < 20; i++) {
            ItemStack item = ModItems.FORGED.get(ForgedKind.AXE).toStack();
            com.metallurgia.forging.LegendNames.name(item, ForgedKind.AXE, helper.getLevel(), helper.absolutePos(BlockPos.ZERO), helper.getLevel().getRandom());
            names.add(item.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME).getString());
        }
        helper.assertTrue(names.size() == 20, "No repeated names: " + names.size());
        helper.succeed();
    }

    /** The Sun King's Rapier: only a Jade Rapier, only by luck, and only one per world. */
    @GameTest
    public void sunKingRapier(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var level = helper.getLevel();
        var ledger = com.metallurgia.forging.LegendLedger.get(level);
        ledger.setSunKingMade(false);
        java.util.function.BiFunction<ForgedKind, Metal, ItemStack> make = (kind, metal) -> {
            ItemStack item = ModItems.FORGED.get(kind).toStack();
            ForgedStats.apply(item, kind, metal, 100, false, registries);
            return item;
        };
        helper.assertFalse(com.metallurgia.forging.LegendNames.sunKing(make.apply(ForgedKind.RAPIER, Metal.JADE), ForgedKind.RAPIER, level, 0.5F), "Only with the right luck");
        helper.assertFalse(com.metallurgia.forging.LegendNames.sunKing(make.apply(ForgedKind.RAPIER, Metal.RUBY), ForgedKind.RAPIER, level, 0F), "Only of Jade");
        helper.assertFalse(com.metallurgia.forging.LegendNames.sunKing(make.apply(ForgedKind.KATANA, Metal.JADE), ForgedKind.KATANA, level, 0F), "Only a rapier");
        ItemStack rapier = make.apply(ForgedKind.RAPIER, Metal.JADE);
        helper.assertTrue(com.metallurgia.forging.LegendNames.sunKing(rapier, ForgedKind.RAPIER, level, 0F), "A Jade Rapier with the luck");
        helper.assertTrue(Boolean.TRUE.equals(rapier.get(ModDataComponents.SUN_KING.get())) && rapier.get(net.minecraft.core.component.DataComponents.LORE).lines().size() == 6
                && rapier.has(net.minecraft.core.component.DataComponents.TOOLTIP_STYLE), "It has its name, its verses and its look");
        helper.assertFalse(com.metallurgia.forging.LegendNames.sunKing(make.apply(ForgedKind.RAPIER, Metal.JADE), ForgedKind.RAPIER, level, 0F), "Never a second one in this world");
        ledger.setSunKingMade(false);
        helper.succeed();
    }

    /** A click on the grill takes what the player looks at, whichever it is. */
    @GameTest
    public void grillTakesWhatYouAimAt(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.FORGE_GRILL.get().defaultBlockState());
        var grill = helper.getBlockEntity(pos, com.metallurgia.forge.GrillBlockEntity.class);
        BlockPos world = helper.absolutePos(pos);
        var down = new net.minecraft.world.phys.Vec3(0, -1, 0);
        java.util.function.Function<float[], net.minecraft.world.phys.Vec3> above = spot -> new net.minecraft.world.phys.Vec3(world.getX() + spot[0] / 16.0, world.getY() + 2, world.getZ() + spot[1] / 16.0);
        grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
        grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
        grill.addPiece(new ItemStack(Items.IRON_INGOT));
        grill.addPiece(new ItemStack(Items.GOLD_INGOT));
        grill.addPiece(new ItemStack(Items.COPPER_INGOT));
        helper.assertTrue(new com.metallurgia.forge.GrillBlockEntity.Aim(false, 1).equals(grill.aimed(above.apply(com.metallurgia.forge.GrillBlockEntity.CORNERS[1]), down, false)), "Looking at the second crucible");
        var picked = com.metallurgia.forge.Grills.pick(helper.getLevel(), above.apply(com.metallurgia.forge.GrillBlockEntity.PIECE_SPOTS[1]), down, 5);
        helper.assertTrue(picked != null && picked.getBlockPos().equals(world), "A piece at the edge of the grill can be aimed at");
        var third = grill.aimed(above.apply(com.metallurgia.forge.GrillBlockEntity.PIECE_SPOTS[2]), down, false);
        helper.assertTrue(new com.metallurgia.forge.GrillBlockEntity.Aim(true, 2).equals(third), "Looking at the third piece");
        helper.assertTrue(grill.takePiece(third.index()).is(Items.COPPER_INGOT), "That piece is the one taken");
        var gold = grill.aimed(above.apply(com.metallurgia.forge.GrillBlockEntity.PIECE_SPOTS[1]), down, false);
        helper.assertTrue(grill.takePiece(gold.index()).is(Items.GOLD_INGOT), "And then the one in the middle");
        helper.assertFalse(grill.aimed(above.apply(com.metallurgia.forge.GrillBlockEntity.PIECE_SPOTS[0]), down, true).piece(), "With an item in hand only crucibles count");
        helper.succeed();
    }

    /** The mechanical bellows pump by themselves while powered; from smith level 25 the anvil gets easier. */
    @GameTest(maxTicks = 100)
    public void mechanicalBellows(GameTestHelper helper) {
        helper.assertTrue(com.metallurgia.forging.SmithSkill.anvilZone(25) == 1F && com.metallurgia.forging.SmithSkill.anvilSpeed(15) == 1F && com.metallurgia.forging.SmithSkill.zoneBonus(15) == 0F, "Up to level 25: no relief");
        helper.assertTrue(com.metallurgia.forging.SmithSkill.anvilZone(30) > 1.05F && com.metallurgia.forging.SmithSkill.anvilSpeed(30) < 1F, "Level 30: wider zone, slower marker");
        var none = com.metallurgia.forging.SmithHammerItem.Bonus.NONE;
        var bestHammer = new com.metallurgia.forging.SmithHammerItem.Bonus(0.55F, 0.7F, 2);
        helper.assertTrue(com.metallurgia.forging.SmithSkill.benchZone(1, none) == 1F && com.metallurgia.forging.SmithSkill.benchSpeed(1, none) == 1F, "A beginner with a basic hammer: as before");
        helper.assertTrue(Math.abs(com.metallurgia.forging.SmithSkill.benchZone(1, bestHammer) - 1.55F) < 0.01F && Math.abs(com.metallurgia.forging.SmithSkill.benchSpeed(1, bestHammer) - 0.7F) < 0.01F, "The hammer counts as on the anvil at the bench");
        helper.assertTrue(com.metallurgia.forging.SmithSkill.benchZone(30, none) > 1.05F && com.metallurgia.forging.SmithSkill.benchSpeed(30, none) < 1F, "The smith's level eases it too");
        BlockPos hearthPos = new BlockPos(1, 1, 1);
        helper.setBlock(hearthPos, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        helper.setBlock(new BlockPos(2, 1, 1), ModBlocks.TUYERE.get().defaultBlockState());
        helper.setBlock(new BlockPos(3, 1, 1), ModBlocks.MECHANICAL_BELLOWS.get().defaultBlockState());
        var hearth = helper.getBlockEntity(hearthPos, HearthBlockEntity.class);
        helper.runAfterDelay(30, () -> helper.assertTrue(hearth.bellows() == 0, "Without redstone it waits"));
        helper.runAfterDelay(31, () -> helper.setBlock(new BlockPos(3, 2, 1), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState()));
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(hearth.bellows() > com.metallurgia.config.FurnaceConfig.BELLOWS_STEP.get().floatValue(), "Powered, it pumps by itself: " + hearth.bellows());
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
        piece.set(ModDataComponents.PIECE_STAGE.get(), com.metallurgia.casting.PieceStage.ROUGH);
        piece.set(ModDataComponents.REHEATS.get(), FurnaceConfig.FREE_REHEATS.get());
        ItemStack[] out = new ItemStack[1];
        int progress = 0;
        for (int i = 0; i < FurnaceConfig.REHEAT_TICKS.get() && out[0] == null; i++) {
            progress = com.metallurgia.forge.Reheat.tick(level, helper.absolutePos(BlockPos.ZERO), piece, 1600, progress, out);
        }
        helper.assertTrue(out[0] != null, "A piece past the free reheats still heats up");
        int purity = out[0].getOrDefault(ModDataComponents.PURITY.get(), 0);
        helper.assertTrue(purity == 42 - FurnaceConfig.REHEAT_PURITY_LOSS.get(), "...losing a little purity, got " + purity);
        Heat heat = out[0].get(ModDataComponents.HEAT.get());
        long now = level.getGameTime();
        helper.assertTrue(heat.temperature(now) == heat.startTemperature() && heat.temperature(now + 200) < heat.startTemperature(), "Out of the fire it starts to cool at once");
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
        com.metallurgia.forge.ForgeBeds.update(level, helper.absolutePos(center));
        helper.assertTrue(helper.getBlockState(center).getValue(com.metallurgia.forge.HearthBlock.PART) == com.metallurgia.forge.BedPart.CENTER, "The middle is the bed's center");
        helper.assertTrue(helper.getBlockState(center.north().east()).getValue(com.metallurgia.forge.HearthBlock.PART) == com.metallurgia.forge.BedPart.NORTH_EAST, "A corner knows its place");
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
        for (int i = 0; i < 3; i++) middle.takePiece();
        ItemStack large = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        helper.assertTrue(middle.fits(large) && !west.fits(large), "Any crucible in the middle");
        middle.setCrucible(large);
        middle.setTemperature(3000);
        helper.assertTrue(Math.abs(middle.bedHeat() - 3000) < 1, "The middle's crucible gets the bed's heat");
        // A hearth taken away: the bed comes apart, the middle keeps what a lone hearth holds.
        helper.setBlock(center.east(), Blocks.AIR.defaultBlockState());
        helper.assertTrue(helper.getBlockState(center).getValue(com.metallurgia.forge.HearthBlock.PART) == com.metallurgia.forge.BedPart.SINGLE, "No bed without nine hearths");
        helper.assertTrue(middle.fuel().size() == 8 && middle.crucible().isEmpty(), "Back to 8 pieces and no large crucible: " + middle.fuel().size());
        helper.succeed();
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
        com.metallurgia.forge.ForgeBeds.update(level, helper.absolutePos(center));
        HearthBlockEntity middle = helper.getBlockEntity(center, HearthBlockEntity.class);
        middle.setTemperature(1000);
        BlockPos pulley = center.above(5);
        helper.setBlock(pulley, ModBlocks.FORGE_PULLEY.get().defaultBlockState());
        BlockPos pulleyAbs = helper.absolutePos(pulley);
        helper.assertTrue(Grills.hang(level, pulleyAbs, Direction.Axis.X) == null, "Hung on the pulley");
        helper.assertBlockPresent(ModBlocks.FORGE_GRILL.get(), center.above(4));
        GrillBlockEntity grill = helper.getBlockEntity(center.above(4), GrillBlockEntity.class);
        // Three medium crucibles, or two large ones.
        ItemStack largeA = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.LARGE).toStack(), largeB = largeA.copy();
        helper.assertTrue(grill.addCrucible(largeA) && grill.addCrucible(largeB), "Two large crucibles fit");
        helper.assertFalse(grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack()), "...and nothing beside them");
        grill.slot(1).setCrucible(ItemStack.EMPTY);
        grill.slot(0).setCrucible(ItemStack.EMPTY);
        for (int i = 0; i < 3; i++) helper.assertTrue(grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.MEDIUM).toStack()), "Medium crucible " + (i + 1) + " fits");
        helper.assertFalse(grill.addCrucible(ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack()), "Three is the most");
        float high = ForgeHeat.grill(level, helper.absolutePos(center.above(4))); // 4 blocks up: too far from the embers
        helper.assertTrue(Math.abs(high - 20) < 2, "4 blocks up: no heat, got " + high);
        helper.assertTrue(com.metallurgia.forge.HearthBlock.contactDamage(250) == 0 && com.metallurgia.forge.HearthBlock.contactDamage(300) == 1
                && com.metallurgia.forge.HearthBlock.contactDamage(1000) == 2 && com.metallurgia.forge.HearthBlock.contactDamage(3000) == 4, "Standing on the forge: 1 to 4 damage");
        for (int i = 0; i < 3; i++) helper.assertTrue(Grills.move(level, pulleyAbs, true) == null, "The crank lowers it, turn " + (i + 1));
        helper.assertBlockPresent(ModBlocks.FORGE_GRILL.get(), center.above(1));
        helper.assertBlockPresent(Blocks.AIR, center.above(2));
        helper.assertTrue(Math.abs(ForgeHeat.grill(level, helper.absolutePos(center.above(1))) - 1100) < 2, "Right over the embers: 110%");
        helper.assertTrue("metallurgia.grill.bottom".equals(Grills.move(level, pulleyAbs, true)), "It cannot go into the hearths");
        helper.assertTrue(helper.getBlockEntity(center.above(1), GrillBlockEntity.class).crucibles().size() == 3, "The crucibles moved with the grill");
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

    /** A mineral showcase takes two blocks; taking the top half away takes the bottom one too. */
    @GameTest
    public void showcaseHalves(GameTestHelper helper) {
        var showcase = com.metallurgia.registry.ModSpecimens.LARGE.get(Metal.TIN).get();
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, showcase.defaultBlockState());
        helper.setBlock(pos.above(), showcase.defaultBlockState().setValue(com.metallurgia.display.ShowcaseBlock.HALF,
                net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        helper.assertBlockPresent(showcase, pos);
        helper.setBlock(pos.above(), Blocks.AIR.defaultBlockState());
        helper.assertBlockNotPresent(showcase, pos);
        helper.assertTrue(com.metallurgia.registry.ModSpecimens.MINERALS.size() == 54, "54 minerals have specimens (with the 10 Nether metals), got " + com.metallurgia.registry.ModSpecimens.MINERALS.size());
        helper.succeed();
    }

    /** A crank links to a pulley with an iron chain (click the crank, then the pulley), up to 8 blocks away, and then turns that pulley. */
    @GameTest
    public void crankLink(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        BlockPos pulley = new BlockPos(1, 7, 1), near = new BlockPos(1, 2, 6), far = new BlockPos(9, 1, 9);
        helper.setBlock(pulley, ModBlocks.FORGE_PULLEY.get().defaultBlockState());
        helper.setBlock(near, ModBlocks.FORGE_CRANK.get().defaultBlockState());
        helper.setBlock(far, ModBlocks.FORGE_CRANK.get().defaultBlockState());
        ItemStack chains = new ItemStack(Items.IRON_CHAIN, 3);
        com.metallurgia.forge.CrankLinks.start(level, player, helper.absolutePos(far));
        com.metallurgia.forge.CrankLinks.finish(level, player, chains, helper.absolutePos(pulley));
        helper.assertTrue(helper.getBlockEntity(far, com.metallurgia.forge.CrankBlockEntity.class).pulley() == null && chains.getCount() == 3, "Too far: no link");
        com.metallurgia.forge.CrankLinks.start(level, player, helper.absolutePos(near));
        com.metallurgia.forge.CrankLinks.finish(level, player, chains, helper.absolutePos(pulley));
        helper.assertTrue(helper.absolutePos(pulley).equals(helper.getBlockEntity(near, com.metallurgia.forge.CrankBlockEntity.class).pulley()), "Linked");
        helper.assertTrue(chains.getCount() == 2, "The link costs a chain");
        helper.assertTrue(helper.absolutePos(pulley).equals(com.metallurgia.forge.CrankBlock.pulley(level, helper.absolutePos(near), helper.getBlockState(near))), "The crank turns that pulley");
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
        var hearths = com.metallurgia.furnace.BellowsBlock.hearths(level, helper.absolutePos(new BlockPos(0, 1, 1)));
        helper.assertTrue(hearths.size() == 2, "Both joined hearths get the air, found " + hearths.size());
        for (int i = 0; i < 20; i++) hearths.forEach(HearthBlockEntity::pump);
        var far = helper.getBlockEntity(new BlockPos(3, 1, 1), HearthBlockEntity.class);
        helper.assertTrue(Math.abs(far.bellows() - 0.30F) < 0.001F, "Bonus should cap at 30%, got " + far.bellows());
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE.defaultBlockState());
        helper.assertTrue(com.metallurgia.furnace.BellowsBlock.hearths(level, helper.absolutePos(new BlockPos(0, 1, 1))).isEmpty(), "Without the tuyere the bellows reach nothing");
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

    /** Every recipe the Smith's Manual shows exists and can be drawn. */
    @GameTest
    public void guideRecipesExist(GameTestHelper helper) {
        var payload = GuideBookItem.createPayload(helper.getLevel(), null);
        helper.assertTrue(payload.recipes().size() == GuideBook.recipeIds().size(),
                "The manual references " + GuideBook.recipeIds().size() + " recipes but only " + payload.recipes().size() + " exist");
        helper.succeed();
    }

    /**
     * The manual learns a material the first time it is in the inventory (and where it was found), the forging steps
     * from what the player holds (molten metal, a cast piece, a forged item), and which recipes that shows; chapters
     * open by level, discovery or creative.
     */
    @GameTest
    public void guideProgress(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        player.getInventory().clearContent();
        player.setAttached(com.metallurgia.guide.GuideProgress.DISCOVERED, List.of());
        player.getInventory().add(ModItems.RAW.get(Metal.TIN).toStack());
        player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT));
        player.getInventory().add(ModItems.GEMS.get(Metal.RUBY).toStack());
        com.metallurgia.guide.GuideProgress.scan(player);
        List<String> found = com.metallurgia.guide.GuideProgress.discovered(player);
        helper.assertTrue(found.contains("tin") && found.contains("iron") && found.contains("ruby"), "Expected tin, iron and ruby to be found, got " + found);
        helper.assertTrue(found.contains("flag:gem") && !found.contains("flag:legendary"), "A ruby should open the gem chapter, not the legendary one: " + found);
        helper.assertFalse(found.contains("copper"), "Copper was never picked up");
        helper.assertTrue(player.getAttachedOrElse(com.metallurgia.guide.GuideProgress.FOUND_AT, java.util.Map.of()).getOrDefault("tin", "").startsWith("minecraft:overworld|"),
                "Where tin was found is written down");
        var registries = helper.getLevel().registryAccess();
        helper.assertFalse(com.metallurgia.guide.GuideRecipes.knows(registries, ForgedKind.KATANA, Metal.IRON, found, false), "No recipe before any piece is cast");
        helper.assertFalse(GuideBook.unlocked("molds", 30, found, false), "The molds open by melting a metal, not by level");
        // A second look finds nothing new (no repeats).
        com.metallurgia.guide.GuideProgress.scan(player);
        helper.assertTrue(com.metallurgia.guide.GuideProgress.discovered(player).size() == found.size(), "Materials should be found only once");

        helper.assertTrue(GuideBook.unlocked("gems", 1, found, false), "Finding a gem should open the gems chapter at level 1");
        helper.assertFalse(GuideBook.unlocked("netherite_forge", 50, found, false), "No smith level opens the Netherite Forge");
        helper.assertTrue(GuideBook.unlocked("netherite_forge", 1, List.of("flag:netherite_scrap"), false), "A netherite scrap does");
        helper.assertFalse(GuideBook.unlocked("damascus", 19, found, false), "Damascus needs smith level 20");
        helper.assertTrue(GuideBook.unlocked("damascus", 20, found, false), "Damascus opens at smith level 20");
        helper.assertTrue(GuideBook.unlocked("legendary", 1, List.of(), true), "Creative opens everything");
        helper.assertTrue(GuideBook.unlocked("anvil", 1, List.of(), false), "Chapters without a requirement are always open");
        // Molten metal in a crucible, a katana blade out of a mold, a forged pickaxe.
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(com.metallurgia.forge.CrucibleSize.SMALL).toStack();
        crucible.set(ModDataComponents.CRUCIBLE.get(), new com.metallurgia.forge.CrucibleContents(List.of(),
                List.of(new com.metallurgia.forge.CrucibleContents.Liquid(Metal.TIN, 90)), 600, helper.getLevel().getGameTime(), 0, 0, 0, 0));
        player.getInventory().add(crucible);
        player.getInventory().add(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("katana_blade")));
        ItemStack pickaxe = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(pickaxe, ForgedKind.PICKAXE, Metal.IRON, 30, false, registries);
        player.getInventory().add(pickaxe);
        com.metallurgia.guide.GuideProgress.scan(player);
        List<String> worked = com.metallurgia.guide.GuideProgress.discovered(player);
        helper.assertTrue(worked.contains("flag:melted") && worked.contains("flag:cast") && worked.contains("cast:katana_blade:iron"), "Melting and casting are noticed: " + worked);
        helper.assertTrue(GuideBook.unlocked("molds", 1, worked, false) && GuideBook.unlocked("tools", 1, worked, false), "Molds and recipes open");
        helper.assertTrue(com.metallurgia.guide.GuideRecipes.knows(registries, ForgedKind.KATANA, Metal.IRON, worked, false), "A cast iron katana blade shows the iron katana");
        helper.assertFalse(com.metallurgia.guide.GuideRecipes.knows(registries, ForgedKind.KATANA, Metal.GOLD, worked, false), "...but not the golden one");
        helper.assertTrue(com.metallurgia.guide.GuideRecipes.knows(registries, ForgedKind.SHOVEL, Metal.IRON, worked, false), "An iron pickaxe shows the other iron tools");
        helper.assertFalse(com.metallurgia.guide.GuideRecipes.knows(registries, ForgedKind.SHOVEL, Metal.BRONZE, worked, false), "...not the bronze ones");
        helper.assertFalse(com.metallurgia.guide.GuideRecipes.knows(registries, ForgedKind.CHESTPLATE, Metal.IRON, worked, false), "...and not the armor");
        helper.assertTrue(com.metallurgia.guide.GuideRecipes.knownMetals(registries, ForgedKind.SHOVEL, worked, false).equals(List.of(Metal.IRON)), "Only iron shovels are known");
        helper.assertFalse(com.metallurgia.guide.GuideRecipes.knows(registries, ForgedKind.CROWN, Metal.IGNITE, worked, false), "Fantasy pieces need a legendary metal");
        helper.succeed();
    }

    /** Bronze forms only with copper 85-92% and tin 8-15%; other metals in the tank do not count. */
    @GameTest
    public void alloyProportions(GameTestHelper helper) {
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

    /** A perfect strike on a hot piece raises purity by 8 and cools it; a strike right after is refused. */
    @GameTest
    public void anvilStrike(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ServerLevel level = helper.getLevel();
        ItemStack hot = CastPieces.hot(Metal.IRON, ModRegistries.shapeKey("katana_blade"), new Heat(level.getGameTime(), 1538));
        anvil.setPiece(hot);
        helper.assertFalse(anvil.canStrike(level), "A fresh cast must be cooled in water before it is beaten");
        hot.set(ModDataComponents.PIECE_STAGE.get(), com.metallurgia.casting.PieceStage.ROUGH); // as if cooled and reheated
        anvil.setPiece(hot);
        int before = anvil.temperature(level);
        helper.assertTrue(anvil.canStrike(level), "A hot rough piece should be workable");
        helper.assertTrue(anvil.strike(level, 2, 0), "Strike should be accepted");
        helper.assertTrue(anvil.piece().get(ModDataComponents.PURITY.get()) == 18, "10 + 8 = 18 purity, got " + anvil.piece().get(ModDataComponents.PURITY.get()));
        helper.assertTrue(anvil.temperature(level) < before, "A strike should cool the piece");
        helper.assertFalse(anvil.strike(level, 2, 0), "A second strike in the same tick should be refused");
        helper.succeed();
    }

    /** The Grand Smith: every craft at 30, a full armor of every metal, every kind of weapon. */
    @GameTest
    public void grandSmith(GameTestHelper helper) {
        var levels = new java.util.EnumMap<com.metallurgia.forging.SmithSkill.Craft, Integer>(com.metallurgia.forging.SmithSkill.Craft.class);
        for (var craft : com.metallurgia.forging.SmithSkill.Craft.values()) levels.put(craft, 30);
        List<String> forged = new java.util.ArrayList<>();
        helper.assertTrue(com.metallurgia.forging.Achievements.missing(forged, levels) > 0, "Nothing forged: not yet");
        for (Metal metal : com.metallurgia.forging.Achievements.armorMetals()) {
            for (String kind : List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS")) forged.add(kind + ":" + metal.id());
        }
        for (String weapon : com.metallurgia.forging.Achievements.WEAPONS) forged.add(weapon + ":iron");
        helper.assertTrue(com.metallurgia.forging.Achievements.missing(forged, levels) == 0, "Everything made: a Grand Smith");
        levels.put(com.metallurgia.forging.SmithSkill.Craft.LAPIDARY, 29);
        helper.assertTrue(com.metallurgia.forging.Achievements.missing(forged, levels) == 1, "One craft below 30: one thing missing");
        helper.succeed();
    }

    /** The cutting minigame's end: a clean cut drops a fine piece and teaches the lapidary; a broken stone gives half back. */
    @GameTest
    public void lapidaryMinigame(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.LAPIDARY_TABLE.get().defaultBlockState());
        var table = helper.getBlockEntity(pos, com.metallurgia.gem.LapidaryTableBlockEntity.class);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack rough = new ItemStack(com.metallurgia.gem.Gems.rough(Metal.RUBY), 9);
        while (table.addGem(rough)) rough.shrink(1);
        int cost = com.metallurgia.gem.Gems.cost(helper.getLevel().registryAccess(), table.cutId());
        helper.assertTrue(table.ready(helper.getLevel().registryAccess()), "Enough stones for the cut");
        int before = table.gems();
        helper.assertTrue(table.finishCut(helper.getLevel(), player, 100, 100) != null && table.gems() == before - cost, "A clean cut uses the stones");
        helper.assertTrue(com.metallurgia.forging.SmithSkill.xp(player, com.metallurgia.forging.SmithSkill.Craft.LAPIDARY) > 0, "The lapidary learns");
        if (table.ready(helper.getLevel().registryAccess())) {
            int left = table.gems(), xp = com.metallurgia.forging.SmithSkill.xp(player, com.metallurgia.forging.SmithSkill.Craft.LAPIDARY);
            table.breakCut(helper.getLevel(), player);
            helper.assertTrue(com.metallurgia.forging.SmithSkill.xp(player, com.metallurgia.forging.SmithSkill.Craft.LAPIDARY) == xp + 1, "A broken stone still teaches a little");
            helper.assertTrue(table.gems() == left - cost, "A broken stone takes the cut's stones");
            int back = 0;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).is(com.metallurgia.gem.Gems.rough(Metal.RUBY))) back += player.getInventory().getItem(i).getCount();
            }
            helper.assertTrue(back == cost / 2, "Half of them come back, got " + back);
        }
        helper.succeed();
    }

    /** A skilled smith: a piece cools less on each strike and keeps its heat longer while being worked. */
    @GameTest
    public void smithKeepsHeat(GameTestHelper helper) {
        helper.assertTrue(com.metallurgia.forging.SmithSkill.ease(1) == 0F && Math.abs(com.metallurgia.forging.SmithSkill.ease(50) - 0.5F) < 0.001F, "Level 1: no ease; level 50: half");
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ServerLevel level = helper.getLevel();
        long now = level.getGameTime();
        ItemStack hot = CastPieces.hot(Metal.IRON, ModRegistries.shapeKey("katana_blade"), new Heat(now - 100, 1538));
        hot.set(ModDataComponents.PIECE_STAGE.get(), com.metallurgia.casting.PieceStage.ROUGH);
        anvil.setPiece(hot);
        helper.assertTrue(anvil.strike(level, 2, 0, 0.5F), "Strike accepted");
        long cast = anvil.piece().get(ModDataComponents.HEAT.get()).castTime();
        helper.assertTrue(cast == now - 100 - Math.round(FurnaceConfig.STRIKE_COOLING_TICKS.get() * 0.5F), "Half the strike's cooling, got " + (now - 100 - cast));
        anvil.holdHeat(0.5F);
        anvil.holdHeat(0.5F);
        helper.assertTrue(anvil.piece().get(ModDataComponents.HEAT.get()).castTime() == cast + 1, "Two half ticks held: one tick less cooling");
        helper.succeed();
    }

    /** The minigame's button carries the strike and the spot it hit; anything past the last spot is refused. */
    @GameTest
    public void anvilStrikeButton(GameTestHelper helper) {
        helper.assertTrue(com.metallurgia.forging.ForgingMenu.MAX_BUTTON == 2 + 3 * 1024, "32 × 32 spots, 3 kinds of strike");
        var menu = new com.metallurgia.forging.ForgingMenu(0, helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL).getInventory());
        helper.assertTrue(menu.clickMenuButton(helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL), 2 + 3 * 1024), "The last spot is a valid button");
        helper.assertFalse(menu.clickMenuButton(helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL), 3 + 3 * 1024), "Past it is refused");
        helper.succeed();
    }

    /** From 75 purity on, a good strike gives nothing and a perfect one +3, whatever the hammer; below 75 it is still +8. */
    @GameTest(maxTicks = 40)
    public void anvilRefining(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ItemStack hot = CastPieces.hot(Metal.IRON, ModRegistries.shapeKey("katana_blade"), new Heat(helper.getLevel().getGameTime(), 1538));
        hot.set(ModDataComponents.PIECE_STAGE.get(), com.metallurgia.casting.PieceStage.ROUGH);
        hot.set(ModDataComponents.PURITY.get(), 75);
        anvil.setPiece(hot);
        helper.assertTrue(anvil.strike(helper.getLevel(), 1, 0) && anvil.piece().get(ModDataComponents.PURITY.get()) == 75, "A good strike no longer raises it");
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(anvil.strike(helper.getLevel(), 2, 10) && anvil.piece().get(ModDataComponents.PURITY.get()) == 78, "A perfect one gives +3, with no bonus");
            ItemStack below = anvil.piece().copy();
            below.set(ModDataComponents.PURITY.get(), 74);
            anvil.setPiece(below);
        });
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(anvil.strike(helper.getLevel(), 2, 0) && anvil.piece().get(ModDataComponents.PURITY.get()) == 82, "Below 75 a perfect strike still gives +8");
            helper.succeed();
        });
    }

    /** The road of a piece: cast → water (rough) → reheated → beaten until forged → assembled; the third miss breaks it. */
    @GameTest(maxTicks = 100)
    public void quenchAndForge(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var shape = ModRegistries.shapeKey("dagger_blade");
        ItemStack cast = CastPieces.hot(Metal.COPPER, shape, new Heat(level.getGameTime(), 1085));
        helper.assertFalse(Reheat.canReheat(cast), "A fresh cast must cool down before it is reheated");
        ItemStack rough = com.metallurgia.casting.HotPieceItem.quench(level, cast);
        helper.assertTrue(rough.is(ModItems.CAST_PIECE.get()) && CastPieces.stage(rough) == com.metallurgia.casting.PieceStage.ROUGH
                && !rough.has(ModDataComponents.QUENCHED.get()), "Water turns a fresh cast into a rough piece (not hardened yet)");
        helper.assertTrue(rough.get(ModDataComponents.PURITY.get()) == FurnaceConfig.START_PURITY.get(), "Cooling in water costs no purity");
        ItemStack inAir = CastPieces.cooled(CastPieces.hot(Metal.COPPER, shape, new Heat(level.getGameTime(), 1085)));
        helper.assertTrue(inAir.get(ModDataComponents.PURITY.get()) == FurnaceConfig.START_PURITY.get() - CastPieces.AIR_COOLING_LOSS, "Cooling in the air stresses the metal");
        helper.assertTrue(Reheat.canReheat(rough), "A rough piece goes back to the fire");
        helper.assertTrue(AssemblyRecipe.find(List.of(rough, new ItemStack(ModItems.LEATHER_GRIP.get())), level.registryAccess()) == null, "A rough blade cannot be assembled");

        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        anvil.setPiece(CastPieces.hot(Metal.COPPER, shape, new Heat(level.getGameTime(), 1085)));
        helper.assertTrue(anvil.needsQuench() && !anvil.canStrike(level), "The anvil refuses a fresh cast");
        ItemStack reheated = CastPieces.hot(Metal.COPPER, shape, new Heat(level.getGameTime(), 1085));
        CastPieces.copyForging(rough, reheated); // what Reheat does
        anvil.setPiece(reheated);
        int perfects = (ForgingAnvilBlockEntity.workNeeded(anvil.difficulty(level)) + 1) / 2; // a perfect strike counts twice
        for (int i = 0; i < perfects; i++) {
            final boolean last = i == perfects - 1;
            helper.runAfterDelay(1 + 5 * i, () -> {
                helper.assertFalse(CastPieces.isForged(anvil.piece()), "Not forged before the last strike");
                anvil.strike(helper.getLevel(), 2, 0);
                if (last) helper.assertTrue(anvil.lastEvent() == ForgingAnvilBlockEntity.StrikeEvent.FORGED, "The last strike forges it");
            });
        }
        int after = 1 + 5 * perfects;
        helper.runAfterDelay(after, () -> {
            ItemStack forged = CastPieces.cooled(anvil.piece());
            helper.assertTrue(CastPieces.isForged(forged), "It stays forged when it cools");
            ItemStack dagger = AssemblyRecipe.find(List.of(forged, new ItemStack(ModItems.LEATHER_GRIP.get())), helper.getLevel().registryAccess());
            helper.assertTrue(dagger != null && dagger.is(ModItems.FORGED.get(ForgedKind.DAGGER).get()), "A forged dagger blade makes a dagger");
            ItemStack another = CastPieces.hot(Metal.COPPER, shape, new Heat(helper.getLevel().getGameTime(), 1085));
            CastPieces.copyForging(rough, another);
            anvil.setPiece(another);
        });
        for (int i = 0; i < ForgingAnvilBlockEntity.MAX_CRACKS; i++) {
            helper.runAfterDelay(after + 1 + 5 * i, () -> anvil.strike(helper.getLevel(), 0, 0));
        }
        helper.runAfterDelay(after + 2 + 5 * ForgingAnvilBlockEntity.MAX_CRACKS, () -> {
            helper.assertTrue(anvil.piece().isEmpty() && anvil.lastEvent() == ForgingAnvilBlockEntity.StrikeEvent.BROKE, "Three misses break the piece");
            helper.succeed();
        });
    }

    /**
     * Fusions: two crystals and dragon's breath at almost 4000 °C make Astral Crystal with half the metal; without the
     * catalyst nothing happens. A fusion makes only its armor and its 3 weapons, and carries the powers of both materials.
     */
    @GameTest
    public void fusions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var registries = level.registryAccess();
        ItemStack crucible = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(ModItems.GEMS.get(Metal.ETHEREAL_CRYSTAL).get())) == Crucibles.Insert.OK,
                "A crystal of a fusion goes into the crucible");
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(Items.EMERALD)) == Crucibles.Insert.NOT_MELTABLE, "Other gems still do not");
        var molten = List.of(new CrucibleContents.Liquid(Metal.ETHEREAL_CRYSTAL, 180), new CrucibleContents.Liquid(Metal.VOID_CRYSTAL, 180));
        // Without the catalyst: the two crystals stay apart.
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), molten, 3990, level.getGameTime(), 0, 0, 0, 0));
        Crucibles.tick(level, helper.absolutePos(BlockPos.ZERO), crucible, 3990);
        helper.assertTrue(Crucibles.contents(crucible).liquid().size() == 2, "No fusion without its catalyst");
        // With dragon's breath in the crucible: Astral Crystal, half of what went in.
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(Items.DRAGON_BREATH)) == Crucibles.Insert.OK, "The catalyst goes in");
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), molten, 3990, level.getGameTime(), 0, 0, 0, 0));
        Crucibles.tick(level, helper.absolutePos(BlockPos.ZERO), crucible, 3990);
        var liquid = Crucibles.contents(crucible).liquid();
        helper.assertTrue(liquid.size() == 1 && liquid.getFirst().metal() == Metal.ASTRAL_CRYSTAL && liquid.getFirst().amount() == 180,
                "Ethereal + void crystal + dragon's breath = 180 mB of Astral Crystal, got " + liquid);
        helper.assertTrue(crucible.getOrDefault(ModDataComponents.CRUCIBLE_CATALYSTS.get(), Map.of()).isEmpty(), "The catalyst is used up");
        // Only the armor and the 3 drawn weapons.
        ItemStack grip = new ItemStack(ModItems.LEATHER_GRIP.get());
        helper.assertTrue(AssemblyRecipe.find(List.of(part(Metal.ASTRAL_CRYSTAL, "katana_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1), grip), registries) != null,
                "Astral Crystal makes a katana (one of its 3 weapons)");
        helper.assertTrue(AssemblyRecipe.find(List.of(part(Metal.ASTRAL_CRYSTAL, "longsword_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1), grip), registries) == null,
                "...but not a longsword");
        helper.assertTrue(AssemblyRecipe.find(List.of(part(Metal.ASTRAL_CRYSTAL, "pickaxe_head", 30, false, 1), new ItemStack(ModItems.WOODEN_HANDLE.get())), registries) == null,
                "...nor tools");
        helper.assertTrue(AssemblyRecipe.find(List.of(part(Metal.ASTRAL_CRYSTAL, "plate", 30, false, 3), new ItemStack(Items.IRON_NUGGET, 2), new ItemStack(Items.LEATHER)), registries) != null,
                "...and its armor");
        // Stronger than the best legendary metal, and a full Infernite set has ignite's powers.
        ItemStack best = ModItems.FORGED.get(ForgedKind.WAR_AXE).toStack();
        ForgedStats.apply(best, ForgedKind.WAR_AXE, Metal.FURORITE, 30, false, registries);
        ItemStack infernal = ModItems.FORGED.get(ForgedKind.WAR_AXE).toStack();
        ForgedStats.apply(infernal, ForgedKind.WAR_AXE, Metal.INFERNITE, 30, false, registries);
        helper.assertTrue(attack(infernal) > attack(best) * 1.25, "A fusion hits about 30% harder than the best legendary metal");
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        for (ForgedKind kind : com.metallurgia.forging.Fusions.ARMOR) {
            ItemStack piece = ModItems.FORGED.get(kind).toStack();
            ForgedStats.apply(piece, kind, Metal.INFERNITE, 30, false, registries);
            player.setItemSlot(kind.slot, piece);
        }
        helper.assertTrue(com.metallurgia.forging.LegendaryPowers.pieces(player, Metal.IGNITE) == 4, "Infernite pieces count as ignite pieces");
        com.metallurgia.forging.LegendaryPowers.armorTick(player);
        helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE), "Full Infernite armor: ignite's fire resistance");
        helper.succeed();
    }

    /**
     * Fusion armor: +2 hearts per piece (also mixed), the full set's common effects and its own power: valorite Strength III
     * (over couragite's Strength I), astral takes no fall damage, infernite sets its attacker on fire.
     */
    @GameTest
    public void fusionArmorPowers(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var player = helper.makeMockServerPlayerInLevel();
        java.util.function.BiConsumer<ForgedKind, Metal> wear = (kind, metal) -> {
            ItemStack piece = ModItems.FORGED.get(kind).toStack();
            ForgedStats.apply(piece, kind, metal, 30, false, registries);
            player.setItemSlot(kind.slot, piece);
        };
        var armor = com.metallurgia.forging.Fusions.ARMOR;
        for (int i = 0; i < 4; i++) wear.accept(armor.get(i), i < 2 ? Metal.INFERNITE : Metal.VALORITE);
        com.metallurgia.forging.LegendaryPowers.armorTick(player);
        helper.assertTrue(player.getMaxHealth() == 36 && com.metallurgia.forging.FusionArmor.fullSet(player) == null,
                "4 mixed fusion pieces: +8 hearts, but no full set: " + player.getMaxHealth());
        helper.assertFalse(player.hasEffect(MobEffects.REGENERATION), "Mixed pieces give no full-set effects");
        for (ForgedKind kind : armor) wear.accept(kind, Metal.VALORITE);
        com.metallurgia.forging.LegendaryPowers.armorTick(player);
        com.metallurgia.forging.LegendaryPowers.armorTick(player);
        var strength = player.getEffect(MobEffects.STRENGTH);
        helper.assertTrue(strength != null && strength.getAmplifier() == 2, "Full valorite: Strength III (not swapped for couragite's I): " + strength);
        helper.assertTrue(player.hasEffect(MobEffects.REGENERATION) && player.hasEffect(MobEffects.RESISTANCE) && player.hasEffect(MobEffects.HASTE),
                "Full valorite: regeneration, resistance and haste");
        for (ForgedKind kind : armor) wear.accept(kind, Metal.ASTRAL_CRYSTAL);
        var level = helper.getLevel();
        com.metallurgia.forging.LegendaryPowers.armorTick(player);
        var fall = net.minecraft.world.entity.ai.attributes.Attributes.FALL_DAMAGE_MULTIPLIER;
        helper.assertTrue(player.getAttributeValue(fall) == 0, "Full astral crystal: no fall damage");
        for (ForgedKind kind : armor) wear.accept(kind, Metal.INFERNITE);
        var zombie = helper.spawn(net.minecraft.world.entity.EntityTypes.HUSK, new BlockPos(1, 2, 1));
        com.metallurgia.forging.FusionArmor.afterDamage(player, level.damageSources().mobAttack(zombie), 4F, 0F, false);
        helper.assertFalse(zombie.isOnFire(), "A hit that deals no damage does not answer");
        com.metallurgia.forging.FusionArmor.afterDamage(player, level.damageSources().mobAttack(zombie), 4F, 4F, false);
        helper.assertTrue(zombie.isOnFire(), "Full infernite: whoever hits you catches fire");
        player.setShiftKeyDown(true);
        com.metallurgia.forging.LegendaryPowers.shadowTick(player);
        helper.assertTrue(player.hasEffect(MobEffects.INVISIBILITY), "Full infernite (carries eclipsite): invisible while sneaking");
        player.setShiftKeyDown(false);
        com.metallurgia.forging.LegendaryPowers.shadowTick(player);
        helper.assertFalse(player.hasEffect(MobEffects.INVISIBILITY), "Standing up ends the invisibility at once (the cape shows again)");
        for (ForgedKind kind : armor) wear.accept(kind, Metal.PRISMATIC_CRYSTAL); // carries the glacial crystal: slows attackers
        com.metallurgia.gem.GemPowers.afterDamage(player, level.damageSources().mobAttack(zombie), 4F, 4F, true);
        helper.assertFalse(zombie.hasEffect(MobEffects.SLOWNESS), "A blocked hit does not slow the attacker");
        com.metallurgia.gem.GemPowers.afterDamage(player, level.damageSources().mobAttack(zombie), 4F, 4F, false);
        helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS), "Full prismatic crystal: a hit that hurts slows the attacker");
        for (ForgedKind kind : armor) player.setItemSlot(kind.slot, ItemStack.EMPTY);
        com.metallurgia.forging.LegendaryPowers.armorTick(player);
        helper.assertTrue(player.getMaxHealth() == 20 && player.getAttributeValue(fall) == 1, "No fusion armor: back to 10 hearts and normal falls");
        helper.succeed();
    }

    /** Every fusion also makes the scepter (a fusion handle + gold ingot + rivet) and the shield (3 fusion plates + handle + 2 rivets). */
    @GameTest
    public void fusionScepterAndShield(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        for (var fusion : com.metallurgia.forging.Fusions.all()) {
            Metal metal = fusion.result();
            ItemStack scepter = AssemblyRecipe.find(List.of(part(metal, "handle", 30, false, 1), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.IRON_NUGGET)), registries);
            helper.assertTrue(scepter != null && scepter.getItem() == ModItems.FORGED.get(ForgedKind.SCEPTER).get()
                    && scepter.get(ModDataComponents.CAST_METAL.get()) == metal, "A " + metal.id() + " scepter");
            ItemStack shield = AssemblyRecipe.find(List.of(part(metal, "plate", 30, false, 3), part(Metal.IRON, "handle", 30, false, 1), new ItemStack(Items.IRON_NUGGET, 2)), registries);
            helper.assertTrue(shield != null && shield.getItem() == ModItems.FORGED.get(ForgedKind.SHIELD).get()
                    && shield.get(ModDataComponents.CAST_METAL.get()) == metal, "A " + metal.id() + " shield");
        }
        helper.assertFalse(com.metallurgia.forging.Fusions.allows(Metal.INFERNITE, ForgedKind.PICKAXE), "Fusions still make no tools");
        helper.succeed();
    }

    /** Assembling forged items applies metal stats, quality and quenching exactly as designed. */
    @GameTest
    public void assemblyStats(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        // Iron pickaxe head, Common quality (purity 30), not quenched = vanilla iron pickaxe: 250 uses, 3 attack.
        ItemStack head = part(Metal.IRON, "pickaxe_head", 30, false, 1);
        ItemStack pickaxe = AssemblyRecipe.find(List.of(head, new ItemStack(ModItems.WOODEN_HANDLE.get())), registries);
        helper.assertTrue(pickaxe != null && pickaxe.is(ModItems.FORGED.get(ForgedKind.PICKAXE).get()), "Pickaxe head + wooden handle should make a forged pickaxe");
        helper.assertTrue(AssemblyRecipe.find(List.of(head, new ItemStack(Items.STICK)), registries) == null, "A bare stick is no longer a handle");
        helper.assertTrue(pickaxe.getMaxDamage() == 250, "Common iron pickaxe should have 250 uses, got " + pickaxe.getMaxDamage());
        helper.assertTrue(attack(pickaxe) == 3.0, "Common iron pickaxe attack modifier should be 3, got " + attack(pickaxe));
        helper.assertTrue(pickaxe.get(net.minecraft.core.component.DataComponents.TOOL) != null, "Pickaxe should be a mining tool");

        // Excellent (purity 80) and quenched: 250 x 1.35 x 1.10 = 371 uses.
        ItemStack fine = AssemblyRecipe.find(List.of(part(Metal.IRON, "pickaxe_head", 80, true, 1), new ItemStack(ModItems.WOODEN_HANDLE.get())), registries);
        helper.assertTrue(fine != null && fine.getMaxDamage() == 371, "Excellent quenched pickaxe should have 371 uses, got " + (fine == null ? "none" : fine.getMaxDamage()));
        var durabilityRegistries = helper.getLevel().registryAccess();
        ItemStack steelPick = ModItems.FORGED.get(com.metallurgia.forging.ForgedKind.PICKAXE).toStack();
        com.metallurgia.forging.ForgedStats.apply(steelPick, com.metallurgia.forging.ForgedKind.PICKAXE, Metal.STEEL, 30, false, durabilityRegistries);
        helper.assertTrue(steelPick.getMaxDamage() == 390, "Above iron only 40% of the difference counts: 390 uses, got " + steelPick.getMaxDamage());
        ItemStack bestPick = ModItems.FORGED.get(com.metallurgia.forging.ForgedKind.PICKAXE).toStack();
        com.metallurgia.forging.ForgedStats.apply(bestPick, com.metallurgia.forging.ForgedKind.PICKAXE, Metal.IRON, 100, true, 0, com.metallurgia.forging.Temper.BLUE, 50, durabilityRegistries);
        helper.assertTrue(bestPick.getMaxDamage() == 400, "All the bonuses together stop at x1.6: 400 uses, got " + bestPick.getMaxDamage());

        // Iron longsword, Common: (3 + 2) x 1.15 = 5.75 attack.
        ItemStack sword = AssemblyRecipe.find(List.of(part(Metal.IRON, "longsword_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1),
                new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(sword != null && Math.abs(attack(sword) - 5.75) < 0.001, "Common iron longsword attack should be 5.75, got " + (sword == null ? "none" : attack(sword)));

        // Iron chestplate: 4 plates + 4 nuggets + 2 leather -> 6 armor.
        ItemStack chest = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 4), new ItemStack(Items.IRON_NUGGET, 4),
                new ItemStack(Items.LEATHER, 2)), registries);
        helper.assertTrue(chest != null && chest.get(net.minecraft.core.component.DataComponents.EQUIPPABLE) != null, "Plates should make a wearable chestplate");

        // Wrong extras: no result.
        helper.assertTrue(AssemblyRecipe.find(List.of(head, new ItemStack(Items.DIRT)), registries) == null, "Dirt is not part of any recipe");

        // Recycling: a cast piece melts back whole, a forged item gives half of the metal of its head.
        int headAmount = registries.lookupOrThrow(ModRegistries.MOLD_SHAPE).getOrThrow(ModRegistries.shapeKey("pickaxe_head")).value().amount();
        var piece = Crucibles.componentMelting(head, registries);
        helper.assertTrue(piece != null && piece.metal() == Metal.IRON && piece.amount() == headAmount, "Cast pickaxe head should melt into " + headAmount + " mB of iron");
        var recycled = Crucibles.componentMelting(pickaxe, registries);
        helper.assertTrue(recycled != null && recycled.amount() == headAmount / 2, "Forged pickaxe should melt into " + headAmount / 2 + " mB, got " + (recycled == null ? "none" : recycled.amount()));
        helper.succeed();
    }


    /**
     * Metalworking Table: tongs (4x4 pattern) are found anywhere in the grid and mirrored; the vanilla
     * crafting table no longer makes them. Forged hammers of better metals give a bigger anvil bonus.
     */
    @GameTest
    public void metalworkingAndHammers(GameTestHelper helper) {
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
        // Smith's hammer: its pattern has an empty 4th column, so it must match the 3-wide filled area.
        List<ItemStack> hammerGrid = List.of(c, c, c, e, c, c, c, e, e, s, e, e, e, s, e, e);
        var hammerInput = net.minecraft.world.item.crafting.CraftingInput.ofPositioned(4, 4, hammerGrid).input();
        helper.assertTrue(level.recipeAccess().getRecipeFor(ModRecipes.METALWORKING.get(), hammerInput, level)
                .map(r -> r.value().assemble(hammerInput).is(ModItems.SMITH_HAMMER.get())).orElse(false), "The table should make the smith's hammer");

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

    /** Crusher: raw tin goes in, 4 crank turns make 2 crushed tin, which land in the chest below; vanilla raw iron is crushable too. */
    @GameTest
    public void crusher(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.CHEST.defaultBlockState());
        helper.setBlock(pos, ModBlocks.CRUSHER.get().defaultBlockState());
        var crusher = helper.getBlockEntity(pos, com.metallurgia.processing.CrusherBlockEntity.class);
        ItemStack raw = new ItemStack(ModItems.RAW.get(Metal.TIN).get(), 3);
        helper.assertTrue(crusher.insert(raw) == 3 && raw.isEmpty(), "All 3 raw tin should go in");
        helper.assertTrue(crusher.insert(new ItemStack(Items.DIRT)) == 0, "Dirt is not crushable");
        for (int i = 0; i < com.metallurgia.processing.CrusherBlockEntity.TURNS; i++) crusher.turn(helper.getLevel());
        var chest = helper.getBlockEntity(new BlockPos(1, 0, 1), net.minecraft.world.level.block.entity.ChestBlockEntity.class);
        helper.assertTrue(chest.getItem(0).is(ModItems.CRUSHED.get(Metal.TIN).get()) && chest.getItem(0).getCount() == 2, "2 crushed tin should be in the chest");
        helper.assertTrue(crusher.input().getCount() == 2, "One raw ore used");
        helper.assertTrue(com.metallurgia.processing.Crushing.crush(new ItemStack(Items.RAW_IRON)).is(ModItems.CRUSHED.get(Metal.IRON).get()), "Raw iron crushes into crushed iron");
        helper.succeed();
    }

    /** Forged arrows: arrowhead + stick + feather = 4 arrows of that metal, shot by bows; cobalt hits harder than iron, silver hurts undead more. */
    @GameTest
    public void forgedArrows(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack arrows = AssemblyRecipe.find(List.of(part(Metal.COBALT, "arrowhead", 30, false, 1), new ItemStack(Items.STICK), new ItemStack(Items.FEATHER)), registries);
        helper.assertTrue(arrows != null && arrows.is(ModItems.FORGED_ARROW.get()) && arrows.getCount() == 4, "Arrowhead + stick + feather = 4 forged arrows");
        helper.assertTrue(arrows.get(ModDataComponents.CAST_METAL.get()) == Metal.COBALT, "The arrows keep the metal");
        helper.assertTrue(arrows.is(net.minecraft.tags.ItemTags.ARROWS), "Bows must accept them");
        ItemStack ironArrow = new ItemStack(ModItems.FORGED_ARROW.get());
        com.metallurgia.forging.ForgedArrowItem.setMetal(ironArrow, Metal.IRON);
        var cobalt = new com.metallurgia.forging.ForgedArrowEntity(helper.getLevel(), 0, 100, 0, arrows.copyWithCount(1), null);
        var iron = new com.metallurgia.forging.ForgedArrowEntity(helper.getLevel(), 0, 100, 0, ironArrow, null);
        helper.assertTrue(cobalt.forgedDamage() > iron.forgedDamage() && iron.forgedDamage() > 2.0, "Cobalt arrows hit harder than iron ones, iron more than vanilla");
        ItemStack silverArrow = new ItemStack(ModItems.FORGED_ARROW.get());
        com.metallurgia.forging.ForgedArrowItem.setMetal(silverArrow, Metal.SILVER);
        var silver = new com.metallurgia.forging.ForgedArrowEntity(helper.getLevel(), 0, 100, 0, silverArrow, null);
        var zombie = helper.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        helper.assertTrue(silver.damageMultiplier(zombie) > 1F && iron.damageMultiplier(zombie) == 1F, "Silver arrows hurt undead more");
        helper.succeed();
    }

    /** Chainmail: the rings mold makes 8 finished rings per ingot; 16 rings + 2 leather = mail shirt, lighter than the plate chestplate. */
    @GameTest(maxTicks = 400)
    public void chainmail(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var shapes = registries.lookupOrThrow(ModRegistries.MOLD_SHAPE);
        var wire = shapes.getOrThrow(ModRegistries.shapeKey("wire")).value();
        var ringsShape = shapes.getOrThrow(ModRegistries.shapeKey("rings")).value();
        helper.assertTrue(wire.amount() == 90 && wire.pieces() == 4 && ringsShape.amount() == 90 && ringsShape.pieces() == 8, "1 ingot = 4 wires or 8 rings");
        BlockPos moldPos = new BlockPos(1, 1, 1);
        helper.setBlock(moldPos, ModBlocks.CASTING_MOLD.get().defaultBlockState());
        var mold = helper.getBlockEntity(moldPos, CastingMoldBlockEntity.class);
        mold.setMold(ModItems.CERAMIC_MOLD.get().withShape(ModRegistries.shapeKey("rings")));
        mold.fill(helper.getLevel(), Metal.IRON, 90);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mold.phase() == CastingMoldBlockEntity.Phase.HOT, "Waiting for the rings: " + mold.phase()))
                .thenExecute(() -> {
                    ItemStack rings = mold.takePiece(helper.getLevel());
                    helper.assertTrue(rings.getCount() == 8 && rings.get(ModDataComponents.CAST_METAL.get()) == Metal.IRON && CastPieces.isForged(rings),
                            "One cast = 8 finished iron rings, got " + rings);
                    var melt = Crucibles.componentMelting(rings.copyWithCount(1), registries);
                    helper.assertTrue(melt != null && melt.amount() == 11, "One ring melts back into its own share (11 mB), not the whole cast");
                    ItemStack shirt = AssemblyRecipe.find(List.of(rings.copyWithCount(16), new ItemStack(Items.LEATHER, 2)), registries);
                    helper.assertTrue(shirt != null && shirt.is(ModItems.FORGED.get(ForgedKind.MAIL_SHIRT).get()), "16 rings + 2 leather = mail shirt");
                    ItemStack plate = ModItems.FORGED.get(ForgedKind.CHESTPLATE).toStack();
                    ForgedStats.apply(plate, ForgedKind.CHESTPLATE, Metal.IRON, 30, false, registries);
                    helper.assertTrue(armor(shirt) < armor(plate) && armor(shirt) > 0, "Mail protects less than plate: " + armor(shirt) + " vs " + armor(plate));
                })
                .thenSucceed();
    }

    private static double armor(ItemStack stack) {
        var modifiers = stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        for (var entry : modifiers.modifiers()) {
            if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)) return entry.modifier().amount();
        }
        return 0;
    }

    /** Tempering: colors change every 10 s; a straw blade makes a harder (more damage) but shorter-lived sword than a blue one. */
    @GameTest
    public void tempering(GameTestHelper helper) {
        helper.assertTrue(com.metallurgia.forging.Temper.at(0, 0) == com.metallurgia.forging.Temper.STRAW
                && com.metallurgia.forging.Temper.at(0, 150) == com.metallurgia.forging.Temper.STRAW
                && com.metallurgia.forging.Temper.at(0, 250) == com.metallurgia.forging.Temper.BRONZE
                && com.metallurgia.forging.Temper.at(0, 10000) == com.metallurgia.forging.Temper.BLUE, "Straw, then bronze after 10 s, blue at the end");
        helper.assertTrue(com.metallurgia.forging.Temper.secondsToNext(0, 0) == 10 && com.metallurgia.forging.Temper.secondsToNext(0, 190) == 1
                && com.metallurgia.forging.Temper.secondsToNext(0, 10000) == 0, "It tells how long the color has left");
        var registries = helper.getLevel().registryAccess();
        ItemStack strawBlade = part(Metal.IRON, "longsword_blade", 30, true, 1);
        strawBlade.set(ModDataComponents.TEMPER.get(), com.metallurgia.forging.Temper.STRAW);
        ItemStack blueBlade = part(Metal.IRON, "longsword_blade", 30, true, 1);
        blueBlade.set(ModDataComponents.TEMPER_START.get(), 0L); // never locked -> blue
        ItemStack straw = AssemblyRecipe.find(List.of(strawBlade, part(Metal.COPPER, "guard", 10, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        ItemStack blue = AssemblyRecipe.find(List.of(blueBlade, part(Metal.COPPER, "guard", 10, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(straw != null && blue != null, "Both swords should assemble");
        helper.assertTrue(attack(straw) > attack(blue) && straw.getMaxDamage() < blue.getMaxDamage(), "Straw: more damage, less durability than blue");
        helper.assertTrue(blue.get(ModDataComponents.TEMPER.get()) == com.metallurgia.forging.Temper.BLUE, "An unlocked piece ends blue");
        helper.succeed();
    }

    /** Maker's mark: the smith's name goes on the item; a masterwork gets a golden legendary name that stays the same. */
    @GameTest
    public void makersMark(GameTestHelper helper) {
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack common = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(common, ForgedKind.LONGSWORD, Metal.IRON, 30, false, helper.getLevel().registryAccess());
        com.metallurgia.forging.MakersMark.apply(common, player, helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        helper.assertTrue(player.getName().getString().equals(common.get(ModDataComponents.FORGER.get())), "The smith's name is on the item");
        helper.assertFalse(common.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME), "A common item gets no legendary name");
        ItemStack master = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(master, ForgedKind.LONGSWORD, Metal.IRON, 100, false, helper.getLevel().registryAccess());
        com.metallurgia.forging.MakersMark.apply(master, player, helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        helper.assertTrue(master.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME) && master.has(net.minecraft.core.component.DataComponents.LORE), "A masterwork gets a name and a story");
        helper.assertTrue(master.get(net.minecraft.core.component.DataComponents.LORE).lines().size() == 2, "The story has two lines");
        helper.succeed();
    }

    /** Smith skill: experience raises the level; a level 41 smith forges a stronger, longer-lasting sword than a level 1 one. */
    @GameTest
    public void smithSkill(GameTestHelper helper) {
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var weapons = com.metallurgia.forging.SmithSkill.Craft.WEAPONS;
        helper.assertTrue(com.metallurgia.forging.SmithSkill.level(player, weapons) == 1, "A new smith is level 1");
        com.metallurgia.forging.SmithSkill.addXp(player, weapons, com.metallurgia.forging.SmithSkill.xpForNext(1));
        helper.assertTrue(com.metallurgia.forging.SmithSkill.level(player, weapons) == 2, "Enough experience: level 2");
        helper.assertTrue(com.metallurgia.forging.SmithSkill.level(player, com.metallurgia.forging.SmithSkill.Craft.ARMOR) == 1, "Each craft has its own level");
        helper.assertTrue(com.metallurgia.forging.SmithSkill.Craft.ofPiece(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("plate"))) == com.metallurgia.forging.SmithSkill.Craft.ARMOR
                && com.metallurgia.forging.SmithSkill.Craft.ofPiece(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("bow_limb"))) == com.metallurgia.forging.SmithSkill.Craft.ARCHERY
                && com.metallurgia.forging.SmithSkill.Craft.ofPiece(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("katana_blade"))) == weapons, "The anvil counts the piece's craft");
        helper.assertTrue(com.metallurgia.forging.SmithSkill.levelOf(1_000_000) == com.metallurgia.forging.SmithSkill.MAX_LEVEL, "The level stops at 50");
        var registries = helper.getLevel().registryAccess();
        List<ItemStack> grid = List.of(part(Metal.IRON, "longsword_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get()));
        ItemStack novice = AssemblyRecipe.find(grid, registries, 1);
        ItemStack master = AssemblyRecipe.find(grid, registries, 41);
        helper.assertTrue(attack(master) > attack(novice) && master.getMaxDamage() > novice.getMaxDamage(), "A skilled smith makes a better sword");
        helper.succeed();
    }

    /** Decorative metalwork: a cobalt bars piece makes 8 cobalt bars (not bronze ones); a lantern needs a torch and gives light. */
    @GameTest
    public void decorativeMetalwork(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var decor = com.metallurgia.registry.ModDecor.ITEMS;
        ItemStack bars = AssemblyRecipe.find(List.of(part(Metal.COBALT, "bars", 30, false, 1)), registries);
        helper.assertTrue(bars != null && bars.is(decor.get(com.metallurgia.registry.ModDecor.Kind.BARS).get(Metal.COBALT).get()) && bars.getCount() == 8,
                "A cobalt bars piece makes 8 cobalt bars, got " + bars);
        ItemStack lantern = AssemblyRecipe.find(List.of(part(Metal.BRONZE, "lantern_frame", 30, false, 1), new ItemStack(Items.TORCH)), registries);
        helper.assertTrue(lantern != null && lantern.is(decor.get(com.metallurgia.registry.ModDecor.Kind.LANTERN).get(Metal.BRONZE).get()), "Bronze frame + torch = bronze lantern");
        helper.setBlock(new BlockPos(1, 1, 1), com.metallurgia.registry.ModDecor.BLOCKS.get(com.metallurgia.registry.ModDecor.Kind.LANTERN).get(Metal.BRONZE).get().defaultBlockState());
        helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).getLightEmission() == 15, "Lanterns give light");
        helper.succeed();
    }

    /** Every creative tab can be built (a bad item in a tab crashes the game when the inventory opens). */
    @GameTest
    public void creativeTabsBuild(GameTestHelper helper) {
        net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess());
        helper.succeed();
    }

    /** Display blocks: an item goes in the aimed slot (katana rack: upper or lower), the pedestal turns, breaking drops the items. */
    @GameTest
    public void displayBlocks(GameTestHelper helper) {
        var rack = com.metallurgia.registry.ModDisplay.BLOCKS.get("oak_katana_rack").get();
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, rack.defaultBlockState());
        var display = helper.getBlockEntity(pos, com.metallurgia.display.DisplayBlockEntity.class);
        helper.assertTrue(display.type().slots == 2, "The katana rack holds 2");
        helper.assertTrue(rack.type().slotAt(0.5, 0.2) == 0 && rack.type().slotAt(0.5, 0.8) == 1, "Low click = lower sword, high click = upper sword");
        display.setItem(1, new ItemStack(Items.IRON_SWORD));
        helper.assertTrue(display.item(1).is(Items.IRON_SWORD) && display.item(0).isEmpty(), "The sword sits on the upper rest");
        helper.assertTrue(com.metallurgia.display.DisplayType.ARMORY_RACK.slotAt(0.9, 0.5) == 3, "Right side of the armory rack = 4th slot");
        helper.destroyBlock(pos);
        helper.assertItemEntityPresent(Items.IRON_SWORD, pos, 2.0);
        helper.succeed();
    }

    /** Ingot shelf: takes only the mod's ingots, stacks them in order (16 at most) and the empty hand takes the top one. */
    @GameTest
    public void ingotShelf(GameTestHelper helper) {
        var shelf = com.metallurgia.registry.ModDisplay.BLOCKS.get("oak_ingot_shelf").get();
        helper.assertTrue(shelf.type().slots == 16 && shelf.type().stacking(), "The shelf holds 16, stacked");
        helper.assertTrue(com.metallurgia.display.DisplayBlock.isIngot(new ItemStack(ModItems.INGOTS.get(Metal.COBALT).get())), "A cobalt ingot goes on the shelf");
        helper.assertFalse(com.metallurgia.display.DisplayBlock.isIngot(new ItemStack(Items.IRON_SWORD)), "A sword does not");
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, shelf.defaultBlockState());
        var display = helper.getBlockEntity(pos, com.metallurgia.display.DisplayBlockEntity.class);
        helper.assertTrue(display.firstEmpty(16) == 0 && display.lastFilled(16) == -1, "Empty at first");
        for (int i = 0; i < 16; i++) display.setItem(display.firstEmpty(16), new ItemStack(ModItems.INGOTS.get(i % 2 == 0 ? Metal.COBALT : Metal.SILVER).get()));
        helper.assertTrue(display.firstEmpty(16) == -1, "Full with 16");
        helper.assertTrue(display.item(display.lastFilled(16)).is(ModItems.INGOTS.get(Metal.SILVER).get()), "The top one is the last put in");
        helper.destroyBlock(pos);
        helper.assertItemEntityPresent(ModItems.INGOTS.get(Metal.COBALT).get(), pos, 2.0);
        helper.succeed();
    }

    /** Legendary metals: need pickaxe level 6, tier 5 and a refractory crucible; fantasy pieces only in legendary metals; resolvite hits harder when hurt. */
    @GameTest
    public void legendaryMetals(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var props = registries.lookupOrThrow(ModRegistries.METAL).getOrThrow(ModRegistries.key(Metal.IGNITE)).value();
        helper.assertTrue(props.tier() == 5 && props.meltingPoint() > 3500 && props.meltingPoint() < com.metallurgia.config.FurnaceConfig.REFRACTORY_LIMIT.get(),
                "Ignite is tier 5 and melts above 3,500 °C, in a refractory crucible");
        helper.assertTrue(Metal.IGNITE.tier() == MiningTier.ASTRAL, "Legendary ores need a level 6 pickaxe");
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        helper.assertFalse(com.metallurgia.forging.SmithSkill.canWork(player, com.metallurgia.forging.SmithSkill.Craft.WEAPONS, Metal.IGNITE), "A level 1 smith cannot work ignite");
        helper.assertTrue(com.metallurgia.forging.SmithSkill.canWork(player, com.metallurgia.forging.SmithSkill.Craft.WEAPONS, Metal.IRON), "...but can work iron");
        var zombie = helper.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        player.setHealth(2);
        float hurt = com.metallurgia.forging.LegendaryPowers.onHit(player, zombie, Metal.RESOLVITE, 10F);
        helper.assertTrue(hurt > 14F, "Resolvite: almost dead = almost +50% damage, got " + hurt);
        helper.succeed();
    }

    /** No two bench recipes take the same parts (the first one found would always win), and the leggings have their own. */
    @GameTest
    public void assemblyRecipesAreDistinct(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var ops = registries.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        java.util.Map<String, String> seen = new java.util.HashMap<>();
        for (var holder : registries.lookupOrThrow(com.metallurgia.registry.ModRegistries.ASSEMBLY).listElements().toList()) {
            AssemblyRecipe recipe = holder.value();
            var json = AssemblyRecipe.CODEC.encodeStart(ops, recipe).getOrThrow().getAsJsonObject();
            json.remove("result");
            json.remove("count");
            List<String> extras = new java.util.ArrayList<>();
            if (json.has("extras")) json.remove("extras").getAsJsonArray().forEach(e -> extras.add(e.toString()));
            java.util.Collections.sort(extras);
            String parts = json + " " + extras;
            String other = seen.put(parts, holder.key().identifier().toString());
            helper.assertTrue(other == null, other + " and " + holder.key().identifier() + " take the same parts");
        }
        java.util.function.IntFunction<ItemStack> armor = plates -> AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, plates),
                new ItemStack(Items.IRON_NUGGET, 4), new ItemStack(Items.LEATHER, 2)), registries);
        ItemStack chestplate = armor.apply(4), leggings = armor.apply(3);
        helper.assertTrue(chestplate != null && chestplate.is(ModItems.FORGED.get(ForgedKind.CHESTPLATE).get()), "4 plates + 4 rivets + 2 leather = chestplate");
        helper.assertTrue(leggings != null && leggings.is(ModItems.FORGED.get(ForgedKind.LEGGINGS).get()), "3 plates + 4 rivets + 2 leather = leggings");
        helper.succeed();
    }

    /** Complementary packs get labPBR (to read the mod's maps); a choice the player made is kept, other shaders are not touched. */
    @GameTest
    public void shaderDefaults(GameTestHelper helper) {
        try {
            java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("shaderpacks");
            java.nio.file.Files.createFile(dir.resolve("ComplementaryReimagined_r5.9.3.zip"));
            java.nio.file.Files.createFile(dir.resolve("ComplementaryUnbound_r5.6.zip"));
            java.nio.file.Files.createFile(dir.resolve("photon.zip"));
            java.nio.file.Files.writeString(dir.resolve("ComplementaryUnbound_r5.6.zip.txt"), "RP_MODE=1\nBLOOM_STRENGTH=0.5\n");
            int written = com.metallurgia.client.ShaderDefaults.apply(dir);
            helper.assertTrue(written == 1, "Only the pack without a choice gets labPBR, changed " + written);
            String fresh = java.nio.file.Files.readString(dir.resolve("ComplementaryReimagined_r5.9.3.zip.txt"));
            helper.assertTrue(fresh.contains("RP_MODE=3") && !fresh.contains("WORLD_SPACE_REFLECTIONS"), "labPBR is set (world-space reflections would need Advanced Color Tracing)");
            String own = java.nio.file.Files.readString(dir.resolve("ComplementaryUnbound_r5.6.zip.txt"));
            helper.assertTrue(own.equals("RP_MODE=1\nBLOOM_STRENGTH=0.5\n"), "The player's choices are kept: " + own);
            helper.assertFalse(java.nio.file.Files.exists(dir.resolve("photon.zip.txt")), "Other shaders are not touched");
            helper.assertTrue(com.metallurgia.client.ShaderDefaults.apply(dir) == 0, "Nothing more to add the second time");
            // A pack installed while the game runs: set up when Iris loads it.
            java.nio.file.Files.createFile(dir.resolve("ComplementaryReimagined_r6.0.zip"));
            helper.assertTrue(com.metallurgia.client.ShaderDefaults.prepare(dir, "ComplementaryReimagined_r6.0.zip"), "A new pack is set up when it loads");
            helper.assertFalse(com.metallurgia.client.ShaderDefaults.prepare(dir, "photon.zip"), "Not other shaders");
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        helper.succeed();
    }

    /** Full legendary armor: the set is recognised (for its aura and effects) only with all 4 pieces of the same legendary metal. */
    @GameTest
    public void legendaryArmorSet(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ForgedKind[] armor = {ForgedKind.HELMET, ForgedKind.CHESTPLATE, ForgedKind.LEGGINGS, ForgedKind.BOOTS};
        net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
        for (int i = 0; i < 3; i++) {
            ItemStack piece = ModItems.FORGED.get(armor[i]).toStack();
            ForgedStats.apply(piece, armor[i], Metal.VAPORITE, 30, false, registries);
            player.setItemSlot(slots[i], piece);
        }
        helper.assertTrue(com.metallurgia.forging.LegendaryPowers.fullSet(player) == null, "3 pieces are not a full set");
        ItemStack boots = ModItems.FORGED.get(ForgedKind.BOOTS).toStack();
        ForgedStats.apply(boots, ForgedKind.BOOTS, Metal.VAPORITE, 30, false, registries);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, boots);
        helper.assertTrue(com.metallurgia.forging.LegendaryPowers.fullSet(player) == Metal.VAPORITE, "4 vaporite pieces are a full set");
        com.metallurgia.forging.LegendaryPowers.armorTick(player);
        helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE), "Full vaporite armor: fire resistance");
        helper.succeed();
    }

    /** The cleaver: its blade and leather make one; its cut makes the target bleed (1 damage a second). */
    @GameTest(maxTicks = 100)
    public void cleaverBleeds(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack cleaver = AssemblyRecipe.find(List.of(part(Metal.IRON, "cleaver_blade", 30, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(cleaver != null && cleaver.is(ModItems.FORGED.get(ForgedKind.CLEAVER).get()), "Cleaver blade + leather = cleaver");
        var zombie = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        com.metallurgia.forging.Bleeding.apply(zombie, 3);
        helper.assertTrue(com.metallurgia.forging.Bleeding.isBleeding(zombie), "The zombie bleeds");
        helper.runAfterDelay(45, () -> {
            helper.assertTrue(zombie.getHealth() <= zombie.getMaxHealth() - 2, "It lost 1 health a second");
            helper.succeed();
        });
    }

    /** Combat: forged weapons, the shield and the crossbow have a special move; letting go too early does nothing, holding long enough uses the weapon skill (the weapon then rests). */
    @GameTest(maxTicks = 100)
    public void combat(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack sword = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(sword, ForgedKind.LONGSWORD, Metal.IRON, 30, false, registries);
        ItemStack shield = ModItems.FORGED.get(ForgedKind.SHIELD).toStack();
        ForgedStats.apply(shield, ForgedKind.SHIELD, Metal.IRON, 30, false, registries);
        ItemStack pickaxe = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        helper.assertTrue(com.metallurgia.combat.api.CombatApi.moveset(sword) != null, "Forged longswords have a special move");
        helper.assertTrue(com.metallurgia.combat.api.CombatApi.moveset(shield) != null, "The forged shield has a special move");
        helper.assertTrue(com.metallurgia.combat.api.CombatApi.moveset(pickaxe) == null, "Tools have no special move (theirs is area mining)");
        var player = helper.makeMockServerPlayerInLevel();
        var stand = net.minecraft.world.phys.Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        player.snapTo(stand.x, stand.y, stand.z, helper.getTestRotation().rotate(net.minecraft.core.Direction.SOUTH).toYRot(), 0);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, sword);
        com.metallurgia.combat.CombatServer.special(player, com.metallurgia.combat.CombatServer.HOLD - 1);
        helper.assertFalse(player.getCooldowns().isOnCooldown(sword), "Letting go too early does nothing");
        com.metallurgia.combat.CombatServer.special(player, com.metallurgia.combat.CombatServer.HOLD);
        helper.assertTrue(player.getCooldowns().isOnCooldown(sword), "Holding long enough uses the skill and the sword rests");
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.succeed();
    }

    /** Tool skills: a steel pickaxe (level 3) mines 3x3, sneaking mines one block; an iron one only one. */
    @GameTest(maxTicks = 100)
    public void toolSkills(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack steel = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(steel, ForgedKind.PICKAXE, Metal.STEEL, 30, false, registries);
        ItemStack iron = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(iron, ForgedKind.PICKAXE, Metal.IRON, 30, false, registries);
        ItemStack ignite = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(ignite, ForgedKind.PICKAXE, Metal.IGNITE, 30, false, registries);
        helper.assertTrue(com.metallurgia.skill.ToolSkills.radius(helper.getLevel(), iron) == 0, "Iron: 1 block");
        helper.assertTrue(com.metallurgia.skill.ToolSkills.radius(helper.getLevel(), steel) == 1, "Steel: 3x3");
        helper.assertTrue(com.metallurgia.skill.ToolSkills.radius(helper.getLevel(), ignite) == 2, "Legendary: 5x5");
        // The mod's ores are ores for the pickaxe too: whole veins and Fortune.
        for (Metal metal : List.of(Metal.TIN, Metal.BASALTIUM, Metal.RUBY))
            for (var ore : ModBlocks.ORES.get(metal).values())
                helper.assertTrue(ore.get().defaultBlockState().is(net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags.ORES), "In c:ores: " + ore.key());
        // The tooltip promises an area only when there is one, and says its size.
        helper.assertTrue(com.metallurgia.skill.ToolSkills.areaTooltip(helper.getLevel(), iron, ForgedKind.PICKAXE) == null, "Iron pickaxe: no area line");
        helper.assertTrue(com.metallurgia.skill.ToolSkills.areaTooltip(helper.getLevel(), steel, ForgedKind.PICKAXE).getContents()
                instanceof net.minecraft.network.chat.contents.TranslatableContents t && "3x3".equals(t.getArgs()[0]), "Steel pickaxe: 3x3 line");
        helper.assertTrue(com.metallurgia.skill.ToolSkills.areaTooltip(helper.getLevel(), ignite, ForgedKind.PICKAXE).getContents()
                instanceof net.minecraft.network.chat.contents.TranslatableContents t && "5x5".equals(t.getArgs()[0]), "Legendary pickaxe: 5x5 line");
        // A wall of stone across x at z = 3; the player stands at z = 1 looking at it.
        for (int x = 1; x <= 5; x++) for (int y = 1; y <= 5; y++) helper.setBlock(new BlockPos(x, y, 3), Blocks.STONE.defaultBlockState());
        var player = helper.makeMockServerPlayerInLevel();
        var eye = net.minecraft.world.phys.Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 2, 1)));
        player.snapTo(eye.x, eye.y - 1.62 + 1.0, eye.z, helper.getTestRotation().rotate(net.minecraft.core.Direction.SOUTH).toYRot(), 0);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, steel);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 3, 3)));
        int broken = 0;
        for (int x = 1; x <= 5; x++) for (int y = 1; y <= 5; y++) if (helper.getBlockState(new BlockPos(x, y, 3)).isAir()) broken++;
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(broken == 9, "A steel pickaxe breaks 3x3, broke " + broken);
        // Level 5 (adamantite): 3x3 two blocks deep, +1 Fortune; legendary: +2 Fortune.
        ItemStack adamantite = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(adamantite, ForgedKind.PICKAXE, Metal.ADAMANTITE, 30, false, registries);
        helper.assertTrue(com.metallurgia.skill.ToolSkills.level(helper.getLevel(), adamantite) == 5 && com.metallurgia.skill.ToolSkills.fortuneBonus(5) == 1
                && com.metallurgia.skill.ToolSkills.fortuneBonus(6) == 2 && com.metallurgia.skill.ToolSkills.level(helper.getLevel(), ignite) == 6, "Levels and Fortune");
        for (int x = 1; x <= 5; x++) for (int y = 1; y <= 5; y++) for (int z = 3; z <= 4; z++) helper.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState());
        var digger = helper.makeMockServerPlayerInLevel();
        digger.snapTo(eye.x, eye.y - 1.62 + 1.0, eye.z, helper.getTestRotation().rotate(net.minecraft.core.Direction.SOUTH).toYRot(), 0);
        digger.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, adamantite);
        digger.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 3, 3)));
        int deep = 0;
        for (int x = 1; x <= 5; x++) for (int y = 1; y <= 5; y++) for (int z = 3; z <= 4; z++) if (helper.getBlockState(new BlockPos(x, y, z)).isAir()) deep++;
        helper.getLevel().getServer().getPlayerList().remove(digger);
        helper.assertTrue(deep == 18, "An adamantite pickaxe breaks 3x3, two deep: broke " + deep);
        helper.succeed();
    }

    /** Weapon skills: the longsword's spin hurts the zombie next to you and the sword then waits its cooldown; the katana dashes forward. */
    @GameTest(maxTicks = 100)
    public void weaponSkills(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack sword = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(sword, ForgedKind.LONGSWORD, Metal.IRON, 30, false, registries);
        var zombie = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
        var player = helper.makeMockServerPlayerInLevel();
        var stand = net.minecraft.world.phys.Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        player.teleportTo(stand.x, stand.y, stand.z);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, sword);
        com.metallurgia.skill.WeaponSkills.use(player, 0);
        helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "The spin hurt the zombie");
        helper.assertTrue(player.getCooldowns().isOnCooldown(sword), "The sword waits its cooldown");
        ItemStack katana = ModItems.FORGED.get(ForgedKind.KATANA).toStack();
        ForgedStats.apply(katana, ForgedKind.KATANA, Metal.IRON, 30, false, registries);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, katana);
        double before = player.getX() + player.getZ();
        com.metallurgia.skill.WeaponSkills.use(player, 0);
        double moved = Math.abs(player.getX() + player.getZ() - before);
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(moved > 2, "The katana dashed forward");
        helper.succeed();
    }

    /** Gems: cut on the Lapidary Table (2 rubies -> a ruby plate after the cutting minigame), assembled into armor, a full ruby set gives strength. */
    @GameTest
    public void gems(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        helper.assertFalse(Metal.RUBY.hasFluid(), "Gems never melt");
        helper.assertTrue(com.metallurgia.gem.Gems.of(new ItemStack(Items.EMERALD)) == Metal.EMERALD, "The vanilla emerald is a gem");
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.LAPIDARY_TABLE.get().defaultBlockState());
        var table = helper.getBlockEntity(pos, com.metallurgia.gem.LapidaryTableBlockEntity.class);
        helper.assertTrue(table.cutId().equals("plate") && com.metallurgia.gem.Gems.cost(registries, "plate") == 2, "A plate takes 2 gems");
        table.addGem(new ItemStack(ModItems.GEMS.get(Metal.RUBY).get()));
        helper.assertFalse(table.addGem(new ItemStack(Items.EMERALD)), "One kind of gem at a time");
        table.addGem(new ItemStack(ModItems.GEMS.get(Metal.RUBY).get()));
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        table.finishCut(helper.getLevel(), player, 100, 100);
        helper.assertTrue(table.gems() == 0, "The 2 rubies were used");
        var dropped = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(helper.absolutePos(pos)).inflate(2));
        helper.assertTrue(dropped.size() == 1 && dropped.getFirst().getItem().get(ModDataComponents.CAST_METAL.get()) == Metal.RUBY, "A ruby piece came out");
        ItemStack plate = dropped.getFirst().getItem();
        ItemStack helmet = AssemblyRecipe.find(List.of(plate.copyWithCount(3), new ItemStack(Items.IRON_NUGGET, 2), new ItemStack(Items.LEATHER)), registries);
        helper.assertTrue(helmet != null && helmet.get(ModDataComponents.CAST_METAL.get()) == Metal.RUBY, "3 ruby plates + rivets + leather = ruby helmet");
        ForgedKind[] armor = {ForgedKind.HELMET, ForgedKind.CHESTPLATE, ForgedKind.LEGGINGS, ForgedKind.BOOTS};
        net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            ItemStack piece = ModItems.FORGED.get(armor[i]).toStack();
            ForgedStats.apply(piece, armor[i], Metal.RUBY, 30, false, registries);
            player.setItemSlot(slots[i], piece);
        }
        com.metallurgia.gem.GemPowers.armorTick(player);
        helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.STRENGTH), "Full ruby armor: strength");
        helper.succeed();
    }

    /** Block mold: a cold block piece is the metal block; a mold the crucible ran out on closes with what it has and gives ingots and nuggets. */
    @GameTest(maxTicks = 600)
    public void blockMoldAndLeftovers(GameTestHelper helper) { // waits for the metal to solidify
        helper.assertTrue(CastPieces.cold(Metal.TIN, CastPieces.BLOCK).is(ModBlocks.STORAGE_BLOCKS.get(Metal.TIN).get().asItem()), "A block piece of tin is a tin block");
        helper.assertTrue(CastPieces.cold(Metal.IRON, CastPieces.BLOCK).is(Items.IRON_BLOCK), "...and of iron, an iron block");
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.CASTING_MOLD.get().defaultBlockState());
        var mold = helper.getBlockEntity(pos, com.metallurgia.casting.CastingMoldBlockEntity.class);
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

    /** Shield mount hangs on a wall; the mannequin item makes a posed armor stand with arms. */
    @GameTest
    public void shieldMountAndMannequin(GameTestHelper helper) {
        helper.assertTrue(com.metallurgia.display.DisplayType.SHIELD_MOUNT.onWall() && com.metallurgia.display.DisplayType.SHIELD_MOUNT.slots == 1, "The shield mount hangs on a wall and holds 1 shield");
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE.defaultBlockState());
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE);
        ItemStack mannequin = new ItemStack(ModItems.MANNEQUIN.get());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, mannequin);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 0, 1))).add(0, 0.5, 0),
                Direction.UP, helper.absolutePos(new BlockPos(1, 0, 1)), false);
        mannequin.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
        var stands = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class, new net.minecraft.world.phys.AABB(helper.absolutePos(new BlockPos(1, 1, 1))).inflate(1));
        helper.assertTrue(stands.size() == 1 && stands.getFirst().showArms(), "The mannequin is an armor stand with arms");
        helper.succeed();
    }

    /**
     * Hair needs 2 mail rings and a cape a clasp (forged details of any metal) at the crafting table; adornment wings are
     * made at the Armor Bench from plates of their metal.
     */
    @GameTest
    public void cosmeticDetails(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var hair = com.metallurgia.accessory.AccessoryEffect.ARMOR_HAIR_COBALT;
        ItemStack rings = part(Metal.COPPER, "rings", 30, false, 1);
        ItemStack cobalt = new ItemStack(ModItems.INGOTS.get(Metal.COBALT).get());
        List<ItemStack> grid = List.of(new ItemStack(Items.STRING), cobalt, new ItemStack(Items.STRING),
                new ItemStack(hair.extra), new ItemStack(Items.AMETHYST_SHARD), new ItemStack(hair.extra),
                rings, cobalt, rings);
        var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, grid);
        var made = level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(made.isPresent() && made.get().value().assemble(input).is(ModItems.ACCESSORIES.get(hair).get()), "Cobalt hair: string, cobalt and 2 copper rings");
        List<ItemStack> noRings = new java.util.ArrayList<>(grid);
        noRings.set(6, new ItemStack(Items.IRON_NUGGET));
        noRings.set(8, new ItemStack(Items.IRON_NUGGET));
        helper.assertFalse(level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,
                net.minecraft.world.item.crafting.CraftingInput.of(3, 3, noRings), level).isPresent(), "...not without the rings");
        var wings = com.metallurgia.accessory.AccessoryEffect.ARMOR_WINGS_IGNITE;
        ItemStack plates = part(Metal.IGNITE, "plate", 30, false, 2);
        ItemStack made2 = AssemblyRecipe.find(List.of(plates, new ItemStack(wings.extra, 2), new ItemStack(Items.IRON_NUGGET, 4)), level.registryAccess());
        helper.assertTrue(made2 != null && made2.is(ModItems.ACCESSORIES.get(wings).get()), "Ignite wings: 2 ignite plates, membranes and rivets");
        var crystal = com.metallurgia.accessory.AccessoryEffect.ARMOR_WINGS_VOID_CRYSTAL;
        ItemStack made3 = AssemblyRecipe.find(List.of(part(Metal.IGNITE, "plate", 30, false, 2), new ItemStack(crystal.extra, 2), new ItemStack(Items.IRON_NUGGET, 4),
                new ItemStack(com.metallurgia.gem.Gems.rough(Metal.VOID_CRYSTAL), 2)), level.registryAccess());
        helper.assertTrue(made3 != null && made3.is(ModItems.ACCESSORIES.get(crystal).get()), "Void crystal wings: legendary plates + 2 void crystals");
        helper.succeed();
    }

    /**
     * Armor Bench: armor is put together there and not at the Weapon and Tool Bench (and swords the other way round);
     * the minigame works the same.
     */
    @GameTest(maxTicks = 200)
    public void armorBench(GameTestHelper helper) {
        BlockPos weaponsPos = new BlockPos(1, 1, 1), armorPos = new BlockPos(1, 1, 3);
        helper.setBlock(weaponsPos, ModBlocks.SMITHING_BENCH.get().defaultBlockState());
        helper.setBlock(armorPos, ModBlocks.ARMOR_BENCH.get().defaultBlockState());
        var weapons = helper.getBlockEntity(weaponsPos, com.metallurgia.forging.SmithingBenchBlockEntity.class);
        var armor = helper.getBlockEntity(armorPos, com.metallurgia.forging.SmithingBenchBlockEntity.class);
        helper.assertTrue(armor.station() == com.metallurgia.forging.BenchStation.ARMOR, "The Armor Bench makes armor");
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        for (var bench : List.of(weapons, armor)) {
            ItemStack plates = part(Metal.IRON, "plate", 30, false, 3), rivets = new ItemStack(Items.IRON_NUGGET, 2);
            for (int i = 0; i < 3; i++) bench.addPart(plates);
            for (int i = 0; i < 2; i++) bench.addPart(rivets);
            bench.addPart(new ItemStack(Items.LEATHER));
        }
        helper.assertTrue(weapons.result(player) == null && weapons.otherStation() == com.metallurgia.forging.BenchStation.ARMOR,
                "No helmet at the Weapon Bench: it points to the Armor Bench");
        helper.assertTrue(armor.result(player) != null && armor.result(player).is(ModItems.FORGED.get(ForgedKind.HELMET).get()), "The Armor Bench makes the helmet");
        helper.assertTrue(armor.assemble(helper.getLevel(), player, 100), "The minigame finishes the helmet");
        armor.addPart(part(Metal.IRON, "dagger_blade", 30, false, 1));
        armor.addPart(new ItemStack(ModItems.LEATHER_GRIP.get()));
        helper.assertTrue(armor.result(player) == null && armor.otherStation() == com.metallurgia.forging.BenchStation.WEAPONS, "...and no dagger there");
        helper.succeed();
    }

    /**
     * Weapon and Tool Bench: blade, guard and grip go on one by one; a perfect minigame (score 100) makes the longsword
     * with +8 purity; a sloppy one (score 20) leaves the parts loose (-10% durability). The bench is two blocks wide.
     */
    @GameTest(maxTicks = 200)
    public void interactiveBench(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        var block = ModBlocks.SMITHING_BENCH.get();
        var state = block.defaultBlockState();
        BlockPos headPos = pos.relative(com.metallurgia.forging.WeaponBenchBlock.toHead(state));
        helper.setBlock(pos, state);
        helper.setBlock(headPos, state.setValue(com.metallurgia.forging.WeaponBenchBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
        helper.assertTrue(com.metallurgia.forging.WeaponBenchBlock.main(helper.getBlockState(headPos), helper.absolutePos(headPos)).equals(helper.absolutePos(pos)),
                "The right half points to the half that keeps the parts");
        var bench = helper.getBlockEntity(pos, com.metallurgia.forging.SmithingBenchBlockEntity.class);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack leather = new ItemStack(ModItems.LEATHER_GRIP.get(), 5);
        helper.assertTrue(bench.addPart(part(Metal.IRON, "longsword_blade", 30, false, 1)) && bench.addPart(part(Metal.COPPER, "guard", 10, false, 1)) && bench.addPart(leather),
                "Parts go on the bench");
        helper.assertTrue(leather.getCount() == 4, "Only one leather is taken from the stack");
        helper.assertTrue(bench.result(player) != null && bench.result(player).is(ModItems.FORGED.get(ForgedKind.LONGSWORD).get()), "The parts make a longsword");
        helper.assertTrue(bench.assemble(helper.getLevel(), player, 100), "A perfect minigame makes the item");
        helper.assertTrue(bench.parts().isEmpty(), "The bench is empty afterwards");
        ItemStack fine = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.FORGED.get(ForgedKind.LONGSWORD).get())) fine = player.getInventory().removeItemNoUpdate(i);
        }
        helper.assertTrue(fine.getOrDefault(ModDataComponents.PURITY.get(), 0) == 30 + com.metallurgia.forging.SmithingBenchBlockEntity.MAX_FIT_PURITY,
                "The player gets the longsword with 30 + the assembly bonus, got " + fine.getOrDefault(ModDataComponents.PURITY.get(), 0));
        // The same parts, put together badly.
        bench.addPart(part(Metal.IRON, "longsword_blade", 30, false, 1));
        bench.addPart(part(Metal.COPPER, "guard", 10, false, 1));
        bench.addPart(leather);
        helper.assertTrue(bench.assemble(helper.getLevel(), player, 20), "A sloppy minigame still makes the item");
        ItemStack sloppy = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.FORGED.get(ForgedKind.LONGSWORD).get())) sloppy = player.getInventory().getItem(i);
        }
        helper.assertTrue(sloppy.getMaxDamage() < fine.getMaxDamage(),
                "Loose parts: less durability (" + sloppy.getMaxDamage() + " vs " + fine.getMaxDamage() + ")");
        helper.assertTrue(sloppy.getOrDefault(ModDataComponents.PURITY.get(), 0) < fine.getOrDefault(ModDataComponents.PURITY.get(), 0), "...and less purity");
        helper.succeed();
    }

    /**
     * Effects kept on by armor, gems, accessories and tools are only given again when running out (not every second),
     * and night vision never drops under 200 ticks, where the screen blinks.
     */
    @GameTest
    public void passiveEffectsRenewOnlyWhenRunningOut(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        com.metallurgia.skill.PassiveEffects.keep(player, MobEffects.SPEED, 60, 0);
        var first = player.getEffect(MobEffects.SPEED);
        com.metallurgia.skill.PassiveEffects.keep(player, MobEffects.SPEED, 60, 0);
        helper.assertTrue(first != null && player.getEffect(MobEffects.SPEED) == first, "Speed with time left is not given again");
        player.forceAddEffect(new MobEffectInstance(MobEffects.SPEED, 20, 0, true, false, true), null);
        com.metallurgia.skill.PassiveEffects.keep(player, MobEffects.SPEED, 60, 0);
        helper.assertTrue(player.getEffect(MobEffects.SPEED).getDuration() == 60, "Speed running out (20 ticks) is renewed");
        player.forceAddEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 210, 0, true, false, true), null);
        com.metallurgia.skill.PassiveEffects.keep(player, MobEffects.NIGHT_VISION, 260, 0);
        helper.assertTrue(player.getEffect(MobEffects.NIGHT_VISION).getDuration() == 260, "Night vision is renewed before 200 ticks");
        helper.succeed();
    }

    /**
     * 3D weapon meshes (models/item/weapons): faces become plain numbers, a triangle repeats its last corner, flat faces drop,
     * identical variant files share one mesh and a broken face names its index.
     */
    @GameTest
    public void weaponMeshFaces(GameTestHelper helper) {
        String json = "[{\"vertices\":[[0,0,0],[16,0,0],[16,16,0],[0,16,0]],\"uv\":[[0,0],[16,0],[16,16],[0,16]],\"texture\":\"atlas\"},"
                + "{\"vertices\":[[0,0,8],[8,0,8],[0,8,8]],\"uv\":[[0,0],[8,0]],\"texture\":\"glass\",\"light_emission\":15},"
                + "{\"vertices\":[[0,0,0],[4,0,0],[8,0,0],[12,0,0]],\"uv\":[[0,0],[1,0],[2,0],[3,0]],\"texture\":\"atlas\"}]";
        var mesh = com.metallurgia.client.WeaponMesh.read(com.google.gson.JsonParser.parseString(json).getAsJsonArray());
        helper.assertTrue(mesh.size() == 2, "The flat face (all corners on one line) is dropped: " + mesh.size());
        float[] d = mesh.data();
        helper.assertTrue(d[3] == 1 && d[14] == 1, "Corners and UVs go from pixels to blocks (/16)");
        int t = com.metallurgia.client.WeaponMesh.FLOATS_PER_FACE;
        helper.assertTrue(d[t + 9] == d[t + 6] && d[t + 11] == d[t + 8] && d[t + 18] == d[t + 16], "A triangle repeats its last corner and UV");
        helper.assertTrue(mesh.texture(1).equals("glass") && mesh.light(1) == 15 && mesh.light(0) == 0, "Texture and glow are kept per face");
        var plain = com.metallurgia.client.WeaponMesh.read(com.google.gson.JsonParser.parseString(
                "[{\"vertices\":[[0,0,0],[16,0,0],[16,16,0],[0,16,0]],\"uv\":[[0,0],[16,0],[16,16],[0,16]]}]").getAsJsonArray());
        helper.assertTrue(plain.texture(0).equals("atlas") && plain.light(0) == 0, "Without texture and glow: the atlas, no glow");
        var again = com.metallurgia.client.WeaponMesh.read(com.google.gson.JsonParser.parseString(json).getAsJsonArray());
        helper.assertTrue(again == mesh, "The same faces in another file share one mesh");
        String error = "";
        try {
            com.metallurgia.client.WeaponMesh.read(com.google.gson.JsonParser.parseString("[{\"vertices\":[],\"uv\":[],\"texture\":\"atlas\"}]").getAsJsonArray());
        } catch (com.google.gson.JsonParseException e) {
            error = e.getMessage();
        }
        helper.assertTrue(error.startsWith("mesh_faces[0]"), "A broken face names its index: " + error);
        helper.succeed();
    }

    /**
     * Tools' active skill (right-click): a level 6 pickaxe gets Efficiency 10 (+101 mining efficiency, only in the main
     * hand) and Fortune IV for 20 seconds, with the cooldown on the hotbar; when the time is up it all goes away.
     */
    @GameTest
    public void toolActiveSkill(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockServerPlayerInLevel();
        ItemStack pickaxe = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(pickaxe, ForgedKind.PICKAXE, Metal.SOLARITE, 30, false, level.registryAccess());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, pickaxe);
        int toolLevel = com.metallurgia.skill.ToolSkills.level(level, pickaxe);
        helper.assertTrue(toolLevel == 6, "A legendary pickaxe is level 6: " + toolLevel);
        var result = com.metallurgia.skill.ToolSkills.activate(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        helper.assertTrue(result == net.minecraft.world.InteractionResult.SUCCESS && com.metallurgia.skill.ToolSkills.isActive(level, pickaxe),
                "Right-click turns the skill on");
        helper.assertTrue(!com.metallurgia.skill.ToolSkills.ready(level, pickaxe) && !player.getCooldowns().isOnCooldown(pickaxe),
                "The skill rests on the tool, not as an item cooldown (that would block useOn)");
        com.metallurgia.skill.ToolSkills.updateEfficiency(player);
        double efficiency = player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MINING_EFFICIENCY);
        helper.assertTrue(efficiency == 101, "Efficiency 10 = +101 mining efficiency: " + efficiency);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        com.metallurgia.skill.ToolSkills.updateEfficiency(player);
        helper.assertTrue(player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MINING_EFFICIENCY) == 0,
                "Out of the main hand, no Efficiency");
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, pickaxe);
        helper.assertTrue(com.metallurgia.skill.ToolSkills.activeFortune(toolLevel) == 4, "Fortune IV at level 6");
        helper.assertTrue(com.metallurgia.skill.ToolSkills.activate(level, player, net.minecraft.world.InteractionHand.MAIN_HAND)
                == net.minecraft.world.InteractionResult.PASS, "Already on: it does not start again");
        pickaxe.set(ModDataComponents.TOOL_SKILL_UNTIL.get(), level.getGameTime()); // the 20 seconds are over
        com.metallurgia.skill.ToolSkills.expire(level, player, pickaxe);
        com.metallurgia.skill.ToolSkills.updateEfficiency(player);
        helper.assertTrue(player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MINING_EFFICIENCY) == 0
                && !pickaxe.has(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE)
                && !com.metallurgia.skill.ToolSkills.ready(level, pickaxe), "Time up: the glint and the Efficiency go, the rest begins");
        pickaxe.set(ModDataComponents.TOOL_SKILL_UNTIL.get(), level.getGameTime() - com.metallurgia.skill.ToolSkills.WAIT_SECONDS * 20L);
        com.metallurgia.skill.ToolSkills.expire(level, player, pickaxe);
        helper.assertTrue(com.metallurgia.skill.ToolSkills.ready(level, pickaxe) && !pickaxe.has(ModDataComponents.TOOL_SKILL_UNTIL.get()),
                "After the 60 second rest it is ready again");
        ItemStack offhand = pickaxe.copy();
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, offhand);
        helper.assertTrue(com.metallurgia.skill.ToolSkills.activate(level, player, net.minecraft.world.InteractionHand.OFF_HAND)
                == net.minecraft.world.InteractionResult.PASS && !com.metallurgia.skill.ToolSkills.isActive(level, offhand), "Not from the off hand");
        // The table of the other levels and tools.
        helper.assertTrue(com.metallurgia.skill.ToolSkills.activeEfficiency(1) == 3 && com.metallurgia.skill.ToolSkills.activeEfficiency(3) == 5
                && com.metallurgia.skill.ToolSkills.activeEfficiency(5) == 9, "Efficiency 3 / 5 / 9 at levels 1 / 3 / 5");
        helper.assertTrue(com.metallurgia.skill.ToolSkills.activeTreeFactor(6) == 3 && com.metallurgia.skill.ToolSkills.activeShovelRadius(5) == 2
                && com.metallurgia.skill.ToolSkills.activeHoeRadius(6) == 4 && com.metallurgia.skill.ToolSkills.activeExtraCrops(6) == 3,
                "Level 6: trees 3x, shovel 5x5 (from level 5), hoe 9x9 with +3 crops");
        helper.succeed();
    }

    /**
     * While a tool's skill is on, the axe still strips logs (no item cooldown blocking useOn), and an active level 3
     * hoe harvests and replants 5x5 instead of 3x3.
     */
    @GameTest
    public void toolSkillKeepsUseAndHoeArea(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockServerPlayerInLevel();
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        ItemStack axe = ModItems.FORGED.get(ForgedKind.AXE).toStack();
        ForgedStats.apply(axe, ForgedKind.AXE, Metal.STEEL, 30, false, level.registryAccess());
        player.setItemInHand(hand, axe);
        com.metallurgia.skill.ToolSkills.activate(level, player, hand);
        BlockPos log = helper.absolutePos(new BlockPos(6, 2, 6));
        level.setBlockAndUpdate(log, Blocks.OAK_LOG.defaultBlockState());
        player.gameMode.useItemOn(player, level, axe, hand,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(log), net.minecraft.core.Direction.UP, log, false));
        helper.assertTrue(level.getBlockState(log).is(Blocks.STRIPPED_OAK_LOG), "The axe still strips while its skill is on");
        ItemStack hoe = ModItems.FORGED.get(ForgedKind.HOE).toStack();
        ForgedStats.apply(hoe, ForgedKind.HOE, Metal.STEEL, 30, false, level.registryAccess());
        helper.assertTrue(com.metallurgia.skill.ToolSkills.level(level, hoe) == 3, "A steel hoe is level 3");
        player.setItemInHand(hand, hoe);
        com.metallurgia.skill.ToolSkills.activate(level, player, hand);
        var ripe = ((net.minecraft.world.level.block.CropBlock) Blocks.WHEAT).getStateForAge(7);
        for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) {
            level.setBlockAndUpdate(helper.absolutePos(new BlockPos(x, 1, z)), Blocks.FARMLAND.defaultBlockState());
            level.setBlockAndUpdate(helper.absolutePos(new BlockPos(x, 2, z)), ripe);
        }
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 2, 3)));
        int replanted = 0;
        for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) {
            var state = level.getBlockState(helper.absolutePos(new BlockPos(x, 2, z)));
            if (state.is(Blocks.WHEAT) && ((net.minecraft.world.level.block.CropBlock) Blocks.WHEAT).getAge(state) == 0) replanted++;
        }
        helper.assertTrue(replanted == 25, "The active level 3 hoe harvests and replants the whole 5x5: " + replanted);
        helper.succeed();
    }

    /**
     * Arrow powers by element: fusions are strength 7 and legendary metals 6; no element pierces, fire explodes and
     * breaks blocks, lightning strikes (sure at strength 6), ice freezes, will splits into 5 at strength 6.
     */
    @GameTest
    public void arrowPowers(GameTestHelper helper) {
        var level = helper.getLevel();
        helper.assertTrue(com.metallurgia.forging.ArrowPowers.strength(level, Metal.INFERNITE) == 7
                && com.metallurgia.forging.ArrowPowers.strength(level, Metal.IGNITE) == 6, "Fusions 7, legendary metals 6");
        var steel = arrow(level, Metal.STEEL, helper.absolutePos(new BlockPos(1, 9, 1)));
        helper.assertTrue(steel.getPierceLevel() >= 1, "A steel arrow (no element) goes through creatures: " + steel.getPierceLevel());
        // Fire, high in the air: the explosion breaks the dirt there.
        BlockPos dirt = helper.absolutePos(new BlockPos(1, 9, 1));
        level.setBlockAndUpdate(dirt, Blocks.DIRT.defaultBlockState());
        var fire = arrow(level, Metal.IGNITE, dirt);
        com.metallurgia.forging.ArrowPowers.onHitBlock(fire, net.minecraft.world.phys.Vec3.atCenterOf(dirt));
        helper.assertTrue(level.getBlockState(dirt).isAir() && fire.isRemoved(), "The fire arrow explodes, breaking the block");
        var bolt = arrow(level, Metal.FULGURITE, dirt);
        com.metallurgia.forging.ArrowPowers.onHitBlock(bolt, net.minecraft.world.phys.Vec3.atCenterOf(dirt));
        helper.assertTrue(!level.getEntitiesOfClass(net.minecraft.world.entity.LightningBolt.class, new net.minecraft.world.phys.AABB(dirt).inflate(2)).isEmpty(),
                "A strength 6 lightning arrow always calls lightning");
        var zombie = helper.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 2, 1));
        com.metallurgia.forging.ArrowPowers.onHitEntity(arrow(level, Metal.GLACITE, zombie.blockPosition()), zombie);
        helper.assertTrue(zombie.getTicksFrozen() > 0 && zombie.hasEffect(MobEffects.SLOWNESS), "The ice arrow freezes and slows");
        // Will: one arrow leaving the bow becomes five.
        var player = helper.makeMockServerPlayerInLevel();
        BlockPos sky = helper.absolutePos(new BlockPos(1, 14, 1));
        var will = arrow(level, Metal.RESOLVITE, sky);
        will.setOwner(player);
        will.setDeltaMovement(1.5, 0, 0);
        level.addFreshEntity(will);
        com.metallurgia.forging.ArrowPowers.tick(will);
        var fan = level.getEntitiesOfClass(com.metallurgia.forging.ForgedArrowEntity.class, new net.minecraft.world.phys.AABB(sky).inflate(3));
        helper.assertTrue(fan.size() == 5, "The will arrow splits into 5: " + fan.size());
        fan.forEach(net.minecraft.world.entity.Entity::discard);
        helper.succeed();
    }

    private static com.metallurgia.forging.ForgedArrowEntity arrow(net.minecraft.server.level.ServerLevel level, Metal metal, BlockPos at) {
        ItemStack item = new ItemStack(ModItems.FORGED_ARROW.get());
        com.metallurgia.forging.ForgedArrowItem.setMetal(item, metal);
        return new com.metallurgia.forging.ForgedArrowEntity(level, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, item, null);
    }

    /** Fantasy weapons: scythe, trident (with Loyalty), lance and double blade are all assembled from their cast heads. */
    @GameTest
    public void fantasyWeapons(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack scythe = AssemblyRecipe.find(List.of(part(Metal.IRON, "scythe_blade", 30, false, 1), new ItemStack(ModItems.LONG_SHAFT.get())), registries);
        helper.assertTrue(scythe != null && scythe.is(ModItems.FORGED.get(ForgedKind.SCYTHE).get()), "Scythe blade + 2 sticks = scythe");
        ItemStack trident = AssemblyRecipe.find(List.of(part(Metal.IRON, "trident_head", 30, false, 1), new ItemStack(ModItems.LONG_SHAFT.get())), registries);
        helper.assertTrue(trident != null && trident.getItem() instanceof com.metallurgia.forging.ForgedTridentItem, "Trident head + 3 sticks = forged trident");
        var loyalty = registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.LOYALTY);
        helper.assertTrue(net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(loyalty, trident) == 1, "The forged trident comes with Loyalty I");
        ItemStack lance = AssemblyRecipe.find(List.of(part(Metal.IRON, "lance_head", 30, false, 1), new ItemStack(ModItems.LONG_SHAFT.get()), part(Metal.COPPER, "guard", 10, false, 1)), registries);
        ItemStack doubleBlade = AssemblyRecipe.find(List.of(part(Metal.IRON, "double_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(lance != null && doubleBlade != null, "Lance and double blade assemble");
        helper.assertTrue(attack(lance) > attack(doubleBlade), "The lance hits harder than the double blade (which is faster)");
        helper.succeed();
    }

    /** Archery: 2 limbs + string + leather make a bow only at the Archery Bench; an astralium bow is stronger and draws faster than an iron one. */
    @GameTest
    public void archery(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        List<ItemStack> parts = List.of(part(Metal.ASTRALIUM, "bow_limb", 30, false, 2), new ItemStack(Items.STRING), new ItemStack(Items.LEATHER));
        helper.assertTrue(AssemblyRecipe.find(parts, registries, 1, com.metallurgia.forging.BenchStation.WEAPONS) == null, "The Weapon Bench does not make bows");
        ItemStack bow = AssemblyRecipe.find(parts, registries, 1, com.metallurgia.forging.BenchStation.ARCHERY);
        helper.assertTrue(bow != null && bow.is(ModItems.FORGED_BOW.get()) && bow.get(ModDataComponents.CAST_METAL.get()) == Metal.ASTRALIUM, "The Archery Bench makes an astralium bow");
        ItemStack ironBow = AssemblyRecipe.find(List.of(part(Metal.IRON, "bow_limb", 30, false, 2), new ItemStack(Items.STRING), new ItemStack(Items.LEATHER)), registries, 1, com.metallurgia.forging.BenchStation.ARCHERY);
        helper.assertTrue(com.metallurgia.forging.ForgedBows.power(bow, helper.getLevel()) > com.metallurgia.forging.ForgedBows.power(ironBow, helper.getLevel())
                && com.metallurgia.forging.ForgedBows.drawSpeed(bow, helper.getLevel()) > com.metallurgia.forging.ForgedBows.drawSpeed(ironBow, helper.getLevel()), "Astralium bow: more power, faster draw");
        ItemStack crossbow = AssemblyRecipe.find(List.of(part(Metal.IRON, "bow_limb", 30, false, 1), new ItemStack(Items.STRING), new ItemStack(Items.TRIPWIRE_HOOK), new ItemStack(Items.STICK, 2)), registries, 1, com.metallurgia.forging.BenchStation.ARCHERY);
        helper.assertTrue(crossbow != null && crossbow.is(ModItems.FORGED_CROSSBOW.get()), "1 limb + string + hook + 2 sticks = crossbow");
        helper.succeed();
    }

    /** Tapestries: one per metal, hung on a wall (it falls without one) and you walk through the cloth. */
    @GameTest
    public void tapestries(GameTestHelper helper) {
        var tapestry = com.metallurgia.registry.ModDecor.TAPESTRIES.get(Metal.COBALT).get();
        helper.assertTrue(com.metallurgia.registry.ModDecor.TAPESTRIES.size() == Metal.ingotMetals().size(), "A banner for every metal");
        helper.setBlock(new BlockPos(1, 1, 2), Blocks.STONE.defaultBlockState());
        var state = tapestry.defaultBlockState().setValue(com.metallurgia.display.TapestryBlock.FACING, Direction.NORTH);
        helper.assertTrue(state.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1))), "It hangs on the stone behind it");
        helper.assertFalse(state.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(3, 1, 1))), "Without a wall it cannot hang");
        helper.succeed();
    }

    /** Repair: a perfect strike uses one nugget of the same metal and gives back 15% durability; a full item cannot be struck. */
    @GameTest
    public void anvilRepair(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ItemStack pickaxe = pickaxe(MiningTier.IRON, level.registryAccess()); // a silver pickaxe
        int max = pickaxe.getMaxDamage();
        pickaxe.setDamageValue(max / 2);
        helper.assertTrue(ForgingAnvilBlockEntity.accepts(pickaxe), "A forged item can be put on the anvil");
        anvil.setPiece(pickaxe);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.getInventory().add(new ItemStack(ModItems.NUGGETS.get(Metal.SILVER).get(), 2));
        helper.assertTrue(anvil.canStrike(level) && anvil.repairNuggets(player) == 2, "Damaged item + 2 nuggets: ready to repair");
        helper.assertTrue(anvil.repairStrike(level, player, 2), "Perfect repair strike should be accepted");
        int expected = max / 2 - Math.round(max * 0.15F);
        helper.assertTrue(anvil.piece().getDamageValue() == expected, "Damage should drop to " + expected + ", got " + anvil.piece().getDamageValue());
        helper.assertTrue(anvil.repairNuggets(player) == 1, "One nugget should be used");
        helper.assertFalse(anvil.strike(level, 2, 0), "Forging strikes do not work on finished items");
        helper.succeed();
    }

    /**
     * The sharpening minigame's result: a perfect edge = +3 damage; a loose blade keeps its edge and passes it on to the
     * weapon; overheating takes the temper away; maces have no edge.
     */
    @GameTest
    public void sharpeningMinigame(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack katana = ModItems.FORGED.get(ForgedKind.KATANA).toStack();
        ForgedStats.apply(katana, ForgedKind.KATANA, Metal.IRON, 30, false, registries);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, katana);
        Sharpening.apply(katana, 100, false, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        helper.assertTrue(Sharpening.bonus(katana) == 3.0F && katana.getOrDefault(ModDataComponents.SHARPNESS.get(), 0) == 40, "A perfect edge: +3 for 40 hits");
        Sharpening.apply(katana, 50, false, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        helper.assertTrue(Sharpening.bonus(katana) == 1.5F, "A half edge: +1.5, got " + Sharpening.bonus(katana));
        ItemStack mace = ModItems.FORGED.get(ForgedKind.FLANGED_MACE).toStack();
        helper.assertFalse(Sharpening.canSharpen(mace), "Maces have no edge");
        // A loose blade, tempered straw, sharpened too hot: it loses the temper but keeps the edge for the dagger.
        ItemStack blade = part(Metal.IRON, "dagger_blade", 30, false, 1);
        blade.set(ModDataComponents.TEMPER.get(), com.metallurgia.forging.Temper.STRAW);
        helper.assertTrue(Sharpening.sharpenablePiece(blade), "A forged loose blade can be sharpened");
        Sharpening.apply(blade, 80, true, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        helper.assertTrue(!blade.has(ModDataComponents.TEMPER.get()) && blade.getOrDefault(ModDataComponents.EDGE.get(), 0) == 80, "Too hot: no temper, edge 80");
        ItemStack dagger = AssemblyRecipe.find(List.of(blade, new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(dagger != null && dagger.getOrDefault(ModDataComponents.EDGE.get(), 0) == 80 && dagger.getOrDefault(ModDataComponents.SHARPNESS.get(), 0) == 40,
                "The dagger comes out with the blade's edge");
        helper.assertTrue(Sharpening.useEdge(dagger) == 2.4F, "An 80% edge hits for +2.4");
        helper.succeed();
    }

    /** Folding hot steel with nickel 3 times makes Damascus steel; its sharpened edge lasts twice as long. */
    @GameTest
    public void damascusAndSharpening(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        anvil.setPiece(CastPieces.hot(Metal.STEEL, ModRegistries.shapeKey("longsword_blade"), new Heat(level.getGameTime(), 1500)));
        ItemStack nickel = new ItemStack(ModItems.INGOTS.get(Metal.NICKEL).get(), 3);
        helper.assertTrue(anvil.fold(level, new ItemStack(Items.IRON_INGOT)) == null, "Only nickel folds into steel");
        for (int i = 0; i < ForgingAnvilBlockEntity.DAMASCUS_FOLDS; i++) anvil.fold(level, nickel);
        helper.assertTrue(nickel.isEmpty(), "Each fold uses one ingot");
        helper.assertTrue(anvil.piece().get(ModDataComponents.CAST_METAL.get()) == Metal.DAMASCUS_STEEL, "3 folds should make Damascus steel");

        ItemStack steel = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(steel, ForgedKind.LONGSWORD, Metal.STEEL, 30, false, level.registryAccess());
        ItemStack damascus = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(damascus, ForgedKind.LONGSWORD, Metal.DAMASCUS_STEEL, 30, false, level.registryAccess());
        helper.assertTrue(attack(damascus) > attack(steel), "Damascus should hit harder than steel");
        helper.assertTrue(Sharpening.sharpenable(steel) && Sharpening.hits(steel) == 40 && Sharpening.hits(damascus) == 80, "Edge: 40 hits, 80 for Damascus");
        steel.set(ModDataComponents.SHARPNESS.get(), 1);
        helper.assertTrue(Sharpening.useEdge(steel) == Sharpening.BONUS && Sharpening.useEdge(steel) == 0, "The last sharp hit gives the bonus, then it is dull");
        helper.succeed();
    }

    /** Engraving: a wind rune (emerald) adds +10% speed; a second rune is refused. */
    @GameTest
    public void runes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ItemStack boots = ModItems.FORGED.get(ForgedKind.BOOTS).toStack();
        ForgedStats.apply(boots, ForgedKind.BOOTS, Metal.IRON, 30, false, level.registryAccess());
        anvil.setPiece(boots);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.giveExperienceLevels(10);
        ItemStack emerald = new ItemStack(Items.EMERALD, 2);
        anvil.engrave(level, player, emerald);
        helper.assertTrue(anvil.piece().get(ModDataComponents.RUNE.get()) == Rune.WIND, "Emerald should engrave a wind rune");
        helper.assertTrue(emerald.getCount() == 1 && player.experienceLevel == 7, "Engraving costs the gem and 3 levels");
        boolean speed = anvil.piece().get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS).modifiers().stream()
                .anyMatch(e -> e.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) && e.modifier().amount() == 0.10);
        helper.assertTrue(speed, "Wind rune should add +10% speed");
        anvil.engrave(level, player, emerald);
        helper.assertTrue(emerald.getCount() == 1, "A second rune is refused");
        helper.succeed();
    }

    /** Gear: the shield blocks, the horse armor goes on the body, horseshoes give speed; smith orders check kind and quality. */
    @GameTest
    public void gearAndOrders(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack shield = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 3), new ItemStack(Items.IRON_NUGGET, 2),
                part(Metal.COPPER, "handle", 10, false, 1)), registries);
        helper.assertTrue(shield != null && shield.get(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS) != null, "Forged shield should block");
        ItemStack horseArmor = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 5), new ItemStack(Items.IRON_NUGGET, 4),
                new ItemStack(Items.LEATHER, 3)), registries);
        var equippable = horseArmor == null ? null : horseArmor.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        helper.assertTrue(equippable != null && equippable.slot() == net.minecraft.world.entity.EquipmentSlot.BODY, "Horse armor goes on the body slot");
        ItemStack shoes = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 1), new ItemStack(Items.IRON_NUGGET, 4)), registries);
        helper.assertTrue(shoes != null && Math.abs(HorseGear.speedBonus(shoes, helper.getLevel()) - 0.08) < 0.001,
                "Common iron horseshoes (level 2) should give +8%, got " + (shoes == null ? "none" : HorseGear.speedBonus(shoes, helper.getLevel())));

        var order = new VillagerOrders.Order(ForgedKind.SHIELD, Quality.GOOD, 10);
        helper.assertFalse(VillagerOrders.fulfills(order, shield), "A common shield is below a good order");
        shield.set(ModDataComponents.PURITY.get(), 80);
        helper.assertTrue(VillagerOrders.fulfills(order, shield), "An excellent shield fulfills a good order");
        helper.assertFalse(VillagerOrders.fulfills(order, horseArmor), "Wrong item");
        helper.succeed();
    }

    private static ItemStack part(Metal metal, String shape, int purity, boolean quenched, int count) {
        ItemStack stack = CastPieces.cold(metal, ModRegistries.shapeKey(shape)).copyWithCount(count);
        stack.set(ModDataComponents.PURITY.get(), purity);
        if (quenched) stack.set(ModDataComponents.QUENCHED.get(), true);
        stack.set(ModDataComponents.PIECE_STAGE.get(), com.metallurgia.casting.PieceStage.FORGED); // already beaten on the anvil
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

    /** A forged pickaxe of the given level (Common quality). */
    private static ItemStack pickaxe(MiningTier tier, HolderLookup.Provider registries) {
        Metal metal = switch (tier) {
            case STONE -> Metal.TIN;
            case IRON -> Metal.SILVER;
            case STEEL -> Metal.STEEL;
            case COBALT -> Metal.COBALT;
            case ADAMANTITE -> Metal.ADAMANTITE;
            case ASTRAL -> Metal.ASTRALIUM;
            case LEGENDARY -> Metal.IGNITE;
        };
        ItemStack stack = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(stack, ForgedKind.PICKAXE, metal, 30, false, registries);
        return stack;
    }

    /** A pickaxe one level too weak (a wooden pickaxe below level 1). */
    private static ItemStack pickaxeBelow(MiningTier tier, HolderLookup.Provider registries) {
        return tier.level() == 1 ? new ItemStack(Items.WOODEN_PICKAXE) : pickaxe(MiningTier.ofLevel(tier.level() - 1), registries);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }

    public ModGameTests() {}
}
