package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.MeltingRecipe;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldFiringRecipe;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.ItemLike;

/**
 * Generates the crafting and furnace recipes of every new metal:
 * 9 nuggets <-> 1 ingot, 9 ingots <-> 1 block, 9 raw ores <-> 1 raw block,
 * and raw ore / ore block -> ingot in the vanilla furnace and blast furnace.
 *
 * The vanilla furnace route is temporary: from phase 4 on the mod's own furnace
 * becomes the main way to obtain ingots.
 *
 * Also the mold recipes (phase 3) and the furnace and melting recipes (phase 4).
 */
public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    protected void buildRecipes() {
        for (Metal metal : Metal.oreMetals()) {
            String m = metal.id();
            Item nugget = ModItems.NUGGETS.get(metal).get();
            Item ingot = ModItems.INGOTS.get(metal).get();
            Item raw = ModItems.RAW.get(metal).get();

            // nineBlockStorageRecipes(unpacked, packed, packing recipe id, group, unpacking recipe id, group)
            nineBlockStorageRecipes(RecipeCategory.MISC, nugget, RecipeCategory.MISC, ingot,
                    id(m + "_ingot_from_nuggets"), null, id(m + "_nugget"), null);
            nineBlockStorageRecipes(RecipeCategory.MISC, ingot, RecipeCategory.BUILDING_BLOCKS, ModBlocks.STORAGE_BLOCKS.get(metal).get(),
                    id(m + "_block"), null, id(m + "_ingot_from_block"), null);
            nineBlockStorageRecipes(RecipeCategory.MISC, raw, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RAW_BLOCKS.get(metal).get(),
                    id("raw_" + m + "_block"), null, id("raw_" + m), null);

            List<ItemLike> smeltables = new ArrayList<>(ModBlocks.ORES.get(metal).values().stream().map(b -> (ItemLike) b.get()).toList());
            smeltables.add(raw);
            for (ItemLike input : smeltables) {
                // Same experience and times as vanilla iron: 200 ticks (10 s) in the furnace, half in the blast furnace.
                cook(SmeltingRecipe::new, input, ingot, 200, "_from_smelting_");
                cook(BlastingRecipe::new, input, ingot, 100, "_from_blasting_");
            }
        }

        // Alloys (phase 7): only packing recipes; alloy metal comes from the furnace.
        for (Metal metal : Metal.alloys()) {
            String m = metal.id();
            nineBlockStorageRecipes(RecipeCategory.MISC, ModItems.NUGGETS.get(metal).get(), RecipeCategory.MISC, ModItems.INGOTS.get(metal).get(),
                    id(m + "_ingot_from_nuggets"), null, id(m + "_nugget"), null);
            nineBlockStorageRecipes(RecipeCategory.MISC, ModItems.INGOTS.get(metal).get(), RecipeCategory.BUILDING_BLOCKS, ModBlocks.STORAGE_BLOCKS.get(metal).get(),
                    id(m + "_block"), null, id(m + "_ingot_from_block"), null);
        }

        moldRecipes();
        furnaceRecipes();
        meltingRecipes();
        castingRecipes();
        wallRecipes();
        forgingRecipes();
    }

    // ---- forging and assembly (phases 9 and 10) ----

    private void forgingRecipes() {
        // Basic smith's hammer: copper head on a stick (forged hammers come from the smithing bench).
        shaped(RecipeCategory.TOOLS, ModItems.SMITH_HAMMER.get())
                .define('C', Items.COPPER_INGOT)
                .define('S', Items.STICK)
                .pattern("CCC")
                .pattern(" S ")
                .pattern(" S ")
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(output);
        // Forging anvil: iron blocks on an iron foot.
        shaped(RecipeCategory.DECORATIONS, ModItems.FORGING_ANVIL.get())
                .define('B', Items.IRON_BLOCK)
                .define('I', Items.IRON_INGOT)
                .pattern("BBB")
                .pattern(" I ")
                .pattern("III")
                .unlockedBy("has_iron_block", has(Items.IRON_BLOCK))
                .save(output);
        // Smithing bench: iron and leather on planks.
        shaped(RecipeCategory.DECORATIONS, ModItems.SMITHING_BENCH.get())
                .define('I', Items.IRON_INGOT)
                .define('L', Items.LEATHER)
                .define('P', ItemTags.PLANKS)
                .pattern("ILI")
                .pattern("PPP")
                .pattern("PPP")
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(output);
    }

    // ---- furnace levels 2 to 5 (phase 8) ----

    private void wallRecipes() {
        // Level 3: refractory clay fired into refractory bricks, 4 = 1 block.
        cook(SmeltingRecipe::new, ModItems.REFRACTORY_CLAY_BALL.get(), ModItems.REFRACTORY_BRICK.get(), 200, "_from_smelting_");
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, ModItems.REFRACTORY_BRICKS.get(), ModItems.REFRACTORY_BRICK.get());
        // Level 4: polished basalt held together with blaze powder.
        shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.NETHER_BASALT_BRICKS.get(), 4)
                .define('B', Items.POLISHED_BASALT)
                .define('P', Items.BLAZE_POWDER)
                .pattern(" B ")
                .pattern("BPB")
                .pattern(" B ")
                .unlockedBy("has_blaze_powder", has(Items.BLAZE_POWDER))
                .save(output);
        // Level 5: a refractory brick with an astralium nugget, 4 = 1 block.
        shapeless(RecipeCategory.MISC, ModItems.ASTRAL_BRICK.get())
                .requires(ModItems.REFRACTORY_BRICK.get())
                .requires(ModItems.NUGGETS.get(Metal.ASTRALIUM).get())
                .unlockedBy("has_astralium_nugget", has(ModItems.NUGGETS.get(Metal.ASTRALIUM).get()))
                .save(output);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, ModItems.ASTRAL_BRICKS.get(), ModItems.ASTRAL_BRICK.get());
    }

    // ---- casting (phase 5) and the manual ----

    private void castingRecipes() {
        // Bellows: planks and leather. Mechanical bellows: bellows + piston + iron ingot.
        shaped(RecipeCategory.DECORATIONS, ModItems.BELLOWS.get())
                .define('P', ItemTags.PLANKS)
                .define('L', Items.LEATHER)
                .pattern("PPP")
                .pattern("LLL")
                .pattern("PPP")
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(output);
        shapeless(RecipeCategory.REDSTONE, ModItems.MECHANICAL_BELLOWS.get())
                .requires(ModItems.BELLOWS.get())
                .requires(Items.PISTON)
                .requires(Items.IRON_INGOT)
                .unlockedBy("has_bellows", has(ModItems.BELLOWS.get()))
                .save(output);
        // Blower: an iron box with a fan turned by redstone.
        shaped(RecipeCategory.REDSTONE, ModItems.BLOWER.get())
                .define('I', Items.IRON_INGOT)
                .define('P', Items.PISTON)
                .define('R', Items.REDSTONE)
                .define('B', ModItems.BELLOWS.get())
                .pattern("IRI")
                .pattern("PBP")
                .pattern("III")
                .unlockedBy("has_bellows", has(ModItems.BELLOWS.get()))
                .save(output);
        // Heating slab: refractory bricks under an iron grate (2 slabs).
        shaped(RecipeCategory.DECORATIONS, ModItems.HEATING_SLAB.get(), 2)
                .define('G', Items.IRON_BARS)
                .define('R', ModItems.REFRACTORY_BRICK.get())
                .pattern("GGG")
                .pattern("RRR")
                .unlockedBy("has_refractory_brick", has(ModItems.REFRACTORY_BRICK.get()))
                .save(output);
        // Coal dust: crushed coal or charcoal (2 each).
        shapeless(RecipeCategory.MISC, ModItems.COAL_DUST.get(), 2)
                .requires(Items.COAL)
                .unlockedBy("has_coal", has(Items.COAL))
                .save(output, id("coal_dust_from_coal"));
        shapeless(RecipeCategory.MISC, ModItems.COAL_DUST.get(), 2)
                .requires(Items.CHARCOAL)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL))
                .save(output, id("coal_dust_from_charcoal"));

        // Faucet: an L-shaped copper pipe.
        shaped(RecipeCategory.DECORATIONS, ModItems.FAUCET.get())
                .define('C', Items.COPPER_INGOT)
                .pattern("CCC")
                .pattern("C  ")
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(output);
        // Tongs: 2 copper ingots on a stick.
        shaped(RecipeCategory.TOOLS, ModItems.TONGS.get())
                .define('C', Items.COPPER_INGOT)
                .define('S', Items.STICK)
                .pattern("C C")
                .pattern(" S ")
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(output);
        // The Smith's Manual: a book and a clay ball.
        shapeless(RecipeCategory.MISC, ModItems.GUIDE_BOOK.get())
                .requires(Items.BOOK)
                .requires(Items.CLAY_BALL)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);
    }

    // ---- furnace (phase 4) ----

    private void furnaceRecipes() {
        // Furnace clay: 1 clay ball + 1 sand = 2. Fired in a vanilla furnace it becomes a furnace brick.
        shapeless(RecipeCategory.MISC, ModItems.FURNACE_CLAY.get(), 2)
                .requires(Items.CLAY_BALL)
                .requires(Items.SAND)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);
        cook(SmeltingRecipe::new, ModItems.FURNACE_CLAY.get(), ModItems.FURNACE_BRICK.get(), 200, "_from_smelting_");
        // 4 bricks = 1 block, like vanilla bricks.
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, ModItems.FURNACE_BRICKS.get(), ModItems.FURNACE_BRICK.get());

        // Controller: bricks around a glass window. Firebox: bricks around an opening.
        shaped(RecipeCategory.DECORATIONS, ModItems.FURNACE_CONTROLLER.get())
                .define('B', ModItems.FURNACE_BRICK.get())
                .define('G', Items.GLASS)
                .pattern("BBB")
                .pattern("BGB")
                .pattern("BBB")
                .unlockedBy("has_furnace_brick", has(ModItems.FURNACE_BRICK.get()))
                .save(output);
        shaped(RecipeCategory.DECORATIONS, ModItems.FIREBOX.get())
                .define('B', ModItems.FURNACE_BRICK.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("BBB")
                .unlockedBy("has_furnace_brick", has(ModItems.FURNACE_BRICK.get()))
                .save(output);

        // Fuels: coke = coal baked in a furnace; brasanium dust = crushed raw brasanium.
        cook(SmeltingRecipe::new, Items.COAL, ModItems.COKE.get(), 200, "_from_smelting_");
        shapeless(RecipeCategory.MISC, ModItems.BRASANIUM_DUST.get(), 2)
                .requires(ModItems.RAW.get(Metal.BRASANIUM).get())
                .unlockedBy("has_raw_brasanium", has(ModItems.RAW.get(Metal.BRASANIUM).get()))
                .save(output);
    }

    /**
     * What melts into how many mB: ingot 90, nugget 10, block 810,
     * raw ore and ore blocks 120 (bonus for using the furnace), raw ore block 1080 (9 x 120).
     */
    private void meltingRecipes() {
        for (Metal metal : Metal.oreMetals()) {
            String m = metal.id();
            melting(m + "_ingot", ModItems.INGOTS.get(metal).get(), metal, 90);
            melting(m + "_nugget", ModItems.NUGGETS.get(metal).get(), metal, 10);
            melting(m + "_block", ModBlocks.STORAGE_BLOCKS.get(metal).get(), metal, 810);
            melting("raw_" + m, ModItems.RAW.get(metal).get(), metal, 120);
            melting("raw_" + m + "_block", ModBlocks.RAW_BLOCKS.get(metal).get(), metal, 1080);
            ModBlocks.ORES.get(metal).values().forEach(ore -> melting(getItemName(ore.get()), ore.get(), metal, 120));
        }
        for (Metal metal : Metal.alloys()) {
            melting(metal.id() + "_ingot", ModItems.INGOTS.get(metal).get(), metal, 90);
            melting(metal.id() + "_nugget", ModItems.NUGGETS.get(metal).get(), metal, 10);
            melting(metal.id() + "_block", ModBlocks.STORAGE_BLOCKS.get(metal).get(), metal, 810);
        }
        // Carbon for steel and tungsten carbide: 1 coal dust = 10 mB.
        melting("coal_dust", ModItems.COAL_DUST.get(), Metal.CARBON, 10);
        vanillaMelting(Metal.IRON, Items.IRON_INGOT, Items.IRON_NUGGET, Items.IRON_BLOCK, Items.RAW_IRON, Items.RAW_IRON_BLOCK,
                Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE);
        vanillaMelting(Metal.GOLD, Items.GOLD_INGOT, Items.GOLD_NUGGET, Items.GOLD_BLOCK, Items.RAW_GOLD, Items.RAW_GOLD_BLOCK,
                Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE);
        vanillaMelting(Metal.COPPER, Items.COPPER_INGOT, Items.COPPER_NUGGET, Items.COPPER_BLOCK.weathering().unaffected(),
                Items.RAW_COPPER, Items.RAW_COPPER_BLOCK, Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE);
        // Oxidized and waxed copper blocks melt too.
        for (Item block : Items.COPPER_BLOCK.asList()) {
            if (block != Items.COPPER_BLOCK.weathering().unaffected()) {
                melting(getItemName(block), block, Metal.COPPER, 810);
            }
        }
        // Vanilla tools and armor give back half of their ingots (45 mB per ingot used).
        vanillaRecycling(Metal.IRON, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE, Items.IRON_SWORD,
                Items.IRON_SPEAR, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
        vanillaRecycling(Metal.GOLD, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_HOE, Items.GOLDEN_SWORD,
                Items.GOLDEN_SPEAR, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
        vanillaRecycling(Metal.COPPER, Items.COPPER_PICKAXE, Items.COPPER_AXE, Items.COPPER_SHOVEL, Items.COPPER_HOE, Items.COPPER_SWORD,
                Items.COPPER_SPEAR, Items.COPPER_HELMET, Items.COPPER_CHESTPLATE, Items.COPPER_LEGGINGS, Items.COPPER_BOOTS);
    }

    /** Ingots in each vanilla recipe: pickaxe 3, axe 3, shovel 1, hoe 2, sword 2, spear 1, helmet 5, chestplate 8, leggings 7, boots 4. */
    private void vanillaRecycling(Metal metal, ItemLike... items) {
        int[] ingots = {3, 3, 1, 2, 2, 1, 5, 8, 7, 4};
        for (int i = 0; i < items.length; i++) {
            melting(getItemName(items[i]), items[i], metal, ingots[i] * 45);
        }
    }

    private void vanillaMelting(Metal metal, ItemLike ingot, ItemLike nugget, ItemLike block, ItemLike raw, ItemLike rawBlock,
                                ItemLike ore, ItemLike deepslateOre) {
        melting(getItemName(ingot), ingot, metal, 90);
        melting(getItemName(nugget), nugget, metal, 10);
        melting(getItemName(block), block, metal, 810);
        melting(getItemName(raw), raw, metal, 120);
        melting(getItemName(rawBlock), rawBlock, metal, 1080);
        melting(getItemName(ore), ore, metal, 120);
        melting(getItemName(deepslateOre), deepslateOre, metal, 120);
    }

    private void melting(String name, ItemLike input, Metal metal, int amount) {
        output.accept(ResourceKey.create(Registries.RECIPE, Identifier.parse(id("melting/" + name))),
                new MeltingRecipe(Ingredient.of(input), ModRegistries.key(metal), amount), null);
    }

    // ---- molds (phase 3) ----

    private void moldRecipes() {
        // Shaping table: 2 clay balls on top of 2 planks.
        shaped(RecipeCategory.DECORATIONS, ModItems.SHAPING_TABLE.get())
                .define('C', Items.CLAY_BALL)
                .define('P', ItemTags.PLANKS)
                .pattern("CC")
                .pattern("PP")
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);

        // Refractory clay: 4 clay + 4 sand + 1 nether quartz = 4 refractory clay balls.
        shapeless(RecipeCategory.MISC, ModItems.REFRACTORY_CLAY_BALL.get(), 4)
                .requires(Items.CLAY_BALL, 4)
                .requires(Items.SAND, 4)
                .requires(Items.QUARTZ)
                .unlockedBy("has_quartz", has(Items.QUARTZ))
                .save(output);

        // Firing: furnace 10 s (200 ticks), campfire 30 s (600 ticks). The shape is kept by MoldFiringRecipe.
        fireMold("ceramic_mold", ModItems.UNFIRED_MOLD.get(), ModItems.CERAMIC_MOLD.get());
        fireMold("refractory_mold", ModItems.UNFIRED_REFRACTORY_MOLD.get(), ModItems.REFRACTORY_MOLD.get());
    }

    private void fireMold(String name, Item unfired, Item fired) {
        var info = new Recipe.CommonInfo(true);
        var book = new AbstractCookingRecipe.CookingBookInfo(CookingBookCategory.MISC, "");
        output.accept(ResourceKey.create(Registries.RECIPE, Identifier.parse(id(name + "_from_firing"))),
                new MoldFiringRecipe.Furnace(info, book, Ingredient.of(unfired), new ItemStackTemplate(fired), 0.1F, 200), null);
        output.accept(ResourceKey.create(Registries.RECIPE, Identifier.parse(id(name + "_from_campfire"))),
                new MoldFiringRecipe.Campfire(info, book, Ingredient.of(unfired), new ItemStackTemplate(fired), 0.1F, 600), null);
    }

    private <T extends AbstractCookingRecipe> void cook(AbstractCookingRecipe.Factory<T> factory, ItemLike input, ItemLike result, int time, String suffix) {
        SimpleCookingRecipeBuilder.generic(Ingredient.of(input), RecipeCategory.MISC, CookingBookCategory.MISC, result, 0.7F, time, factory)
                .unlockedBy(getHasName(input), has(input))
                .save(output, id(getItemName(result) + suffix + getItemName(input)));
    }

    // Recipe ids must carry our namespace, otherwise they would land in "minecraft:".
    private static String id(String path) {
        return Metallurgia.MODID + ":" + path;
    }
}
