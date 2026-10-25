package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.crafting.MetalworkingRecipe;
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
    public void buildRecipes() {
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
        wallRecipes();
        vanillaTableRecipes();
        metalworkingRecipes();
    }

    // ---- the Metalworking Table: every block and tool of the mod is made in its 4x4 grid ----

    /** The only mod recipes in the vanilla crafting table: the Metalworking Table itself and the manual. */
    private void vanillaTableRecipes() {
        shaped(RecipeCategory.DECORATIONS, ModItems.METALWORKING_TABLE.get())
                .define('C', Items.COPPER_INGOT)
                .define('I', Items.IRON_INGOT)
                .define('W', Items.CRAFTING_TABLE)
                .define('P', ItemTags.PLANKS)
                .pattern("CIC")
                .pattern("PWP")
                .pattern("P P")
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(output);
        shapeless(RecipeCategory.MISC, ModItems.GUIDE_BOOK.get())
                .requires(Items.BOOK)
                .requires(Items.CLAY_BALL)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);
    }

    private void metalworkingRecipes() {
        // Molds.
        metalworking(ModItems.SHAPING_TABLE.get(), 1).row("CCCC").row("PPPP").row("P  P")
                .key('C', Items.CLAY_BALL).key('P', tag(ItemTags.PLANKS)).save("shaping_table");
        metalworking(ModItems.REFRACTORY_CLAY_BALL.get(), 4)
                .add(Items.CLAY_BALL, 4).add(Items.SAND, 4).add(Items.QUARTZ, 1).save("refractory_clay_ball");

        // Furnace: clay + sand -> furnace clay (fired in a vanilla furnace into bricks), 4 bricks = 1 block.
        metalworking(ModItems.FURNACE_CLAY.get(), 2).add(Items.CLAY_BALL, 1).add(Items.SAND, 1).save("furnace_clay");
        metalworking(ModItems.FURNACE_BRICKS.get(), 1).row("BB").row("BB").key('B', ModItems.FURNACE_BRICK.get()).save("furnace_bricks");
        metalworking(ModItems.CHIMNEY.get(), 2).row("B B").row("B B").row("B B").key('B', ModItems.FURNACE_BRICK.get()).save("chimney");
        metalworking(ModItems.SKIMMER.get(), 1).row("II  ").row("II  ").row("  S ").row("   S")
                .key('I', Items.IRON_INGOT).key('S', Items.STICK).save("skimmer");
        metalworking(ModItems.SLAG_BRICKS.get(), 1).row("SS").row("SS").key('S', ModItems.SLAG.get()).save("slag_bricks");
        metalworking(ModItems.DRAWPLATE.get(), 1).row("IIII").row("I  I").row("IIII").key('I', Items.IRON_INGOT).save("drawplate");
                displayRecipes();
        mannequinRecipe();
        // Tapestries: 5 wool + 1 nugget of the metal = 2 wall banners with its emblem.
        com.metallurgia.registry.ModDecor.TAPESTRY_ITEMS.forEach((metal, item) -> metalworking(item.get(), 2).row("WNW").row("WWW")
                .key('W', tag(ItemTags.WOOL)).key('N', ModItems.NUGGETS.get(metal).get()).save(metal.id() + "_tapestry"));
        metalworking(ModItems.ARCHERY_BENCH.get(), 1).row("FSSF").row("PPPP").row("P  P").key('F', Items.FLINT).key('S', Items.STRING)
                .key('P', tag(ItemTags.PLANKS)).save("archery_bench");
        metalworking(ModItems.CRUSHER.get(), 1).row("SFFS").row("SIIS").row("SSSS")
                .key('S', Items.COBBLESTONE).key('F', Items.FLINT).key('I', Items.IRON_INGOT).save("crusher");
        metalworking(ModItems.FURNACE_CONTROLLER.get(), 1).row("BBBB").row("BGGB").row("BBBB")
                .key('B', ModItems.FURNACE_BRICK.get()).key('G', Items.GLASS).save("furnace_controller");
        metalworking(ModItems.FIREBOX.get(), 1).row("BBBB").row("BIIB").row("BBBB")
                .key('B', ModItems.FURNACE_BRICK.get()).key('I', Items.IRON_BARS).save("firebox");
        metalworking(ModItems.BRASANIUM_DUST.get(), 2).add(ModItems.RAW.get(Metal.BRASANIUM).get(), 1).save("brasanium_dust");
        metalworking(ModItems.COAL_DUST.get(), 2).add(Items.COAL, 1).save("coal_dust_from_coal");
        metalworking(ModItems.COAL_DUST.get(), 2).add(Items.CHARCOAL, 1).save("coal_dust_from_charcoal");

        // Walls of levels 3 to 5.
        metalworking(ModItems.REFRACTORY_BRICKS.get(), 1).row("RR").row("RR").key('R', ModItems.REFRACTORY_BRICK.get()).save("refractory_bricks");
        metalworking(ModItems.NETHER_BASALT_BRICKS.get(), 8).row("BBBB").row("BPPB").row("BBBB")
                .key('B', Items.POLISHED_BASALT).key('P', Items.BLAZE_POWDER).save("nether_basalt_bricks");
        metalworking(ModItems.ASTRAL_BRICK.get(), 1).add(ModItems.REFRACTORY_BRICK.get(), 1)
                .add(ModItems.NUGGETS.get(Metal.ASTRALIUM).get(), 1).save("astral_brick");
        metalworking(ModItems.ASTRAL_BRICKS.get(), 1).row("AA").row("AA").key('A', ModItems.ASTRAL_BRICK.get()).save("astral_bricks");

        // Air for the fire.
        metalworking(ModItems.BELLOWS.get(), 1).row("PPPP").row("LLLL").row("PPPP")
                .key('P', tag(ItemTags.PLANKS)).key('L', Items.LEATHER).save("bellows");
        metalworking(ModItems.MECHANICAL_BELLOWS.get(), 1).add(ModItems.BELLOWS.get(), 1).add(ModItems.KINETIC.get(com.metallurgia.kinetic.KineticBlock.Kind.COGWHEEL).get(), 1)
                .add(Items.IRON_INGOT, 2).save("mechanical_bellows");
        metalworking(ModItems.BLOWER.get(), 1).row("IIII").row("RBPR").row("IIII")
                .key('I', Items.IRON_INGOT).key('R', ModItems.KINETIC.get(com.metallurgia.kinetic.KineticBlock.Kind.SHAFT).get()).key('B', ModItems.BELLOWS.get())
                .key('P', ModItems.KINETIC.get(com.metallurgia.kinetic.KineticBlock.Kind.COGWHEEL).get()).save("blower");
        kineticRecipes();
        metalworking(ModItems.LAPIDARY_TABLE.get(), 1).row("ICCI").row("SSSS").row("P  P")
                .key('I', Items.IRON_INGOT).key('C', ModItems.KINETIC.get(com.metallurgia.kinetic.KineticBlock.Kind.COGWHEEL).get())
                .key('S', Items.SMOOTH_STONE).key('P', tag(ItemTags.PLANKS)).save("lapidary_table");
        metalworking(ModItems.MECHANICAL_HAMMER.get(), 1).row("LSSL").row("L  L").row(" B  ")
                .key('L', Items.STRIPPED_SPRUCE_LOG).key('S', ModItems.KINETIC.get(com.metallurgia.kinetic.KineticBlock.Kind.SHAFT).get()).key('B', Items.IRON_BLOCK).save("mechanical_hammer");
        metalworking(ModItems.CHISEL.get(), 1).row("I").row("S").key('I', Items.IRON_INGOT).key('S', Items.STICK).save("chisel");
        metalworking(ModItems.HEATING_SLAB.get(), 2).row("GGGG").row("RRRR")
                .key('G', Items.IRON_BARS).key('R', ModItems.REFRACTORY_BRICK.get()).save("heating_slab");

        // Casting.
        metalworking(ModItems.FAUCET.get(), 1).row("CCCC").row("   C").key('C', Items.COPPER_INGOT).save("faucet");
        metalworking(ModItems.TONGS.get(), 1).row("C  C").row(" CC ").row(" SS ")
                .key('C', Items.COPPER_INGOT).key('S', Items.STICK).save("tongs");

        // Forging.
        metalworking(ModItems.SMITH_HAMMER.get(), 1).row("CCC ").row("CCC ").row(" S  ").row(" S  ")
                .key('C', Items.COPPER_INGOT).key('S', Items.STICK).save("smith_hammer");
        metalworking(ModItems.FORGING_ANVIL.get(), 1).row("BBBB").row(" II ").row("IIII")
                .key('B', Items.IRON_BLOCK).key('I', Items.IRON_INGOT).save("forging_anvil");
        metalworking(ModItems.SMITHING_BENCH.get(), 1).row("ILLI").row("PPPP").row("P  P")
                .key('I', Items.IRON_INGOT).key('L', Items.LEATHER).key('P', tag(ItemTags.PLANKS)).save("smithing_bench");
    }

    private Metalworking metalworking(ItemLike result, int count) {
        return new Metalworking(new ItemStackTemplate(result.asItem(), count));
    }

    /** Small builder for Metalworking Table recipes: rows + keys (shaped) or add (shapeless). */
    private final class Metalworking {
        private final ItemStackTemplate result;
        private final List<String> rows = new ArrayList<>();
        private final Map<String, Ingredient> key = new LinkedHashMap<>();
        private final List<Ingredient> ingredients = new ArrayList<>();

        Metalworking(ItemStackTemplate result) {
            this.result = result;
        }

        Metalworking row(String row) {
            rows.add(row);
            return this;
        }

        Metalworking key(char symbol, ItemLike item) {
            return key(symbol, Ingredient.of(item));
        }

        Metalworking key(char symbol, Ingredient ingredient) {
            key.put(String.valueOf(symbol), ingredient);
            return this;
        }

        Metalworking add(ItemLike item, int count) {
            for (int i = 0; i < count; i++) ingredients.add(Ingredient.of(item));
            return this;
        }

        void save(String name) {
            output.accept(ResourceKey.create(Registries.RECIPE, Identifier.parse(id(name))),
                    new MetalworkingRecipe(List.copyOf(rows), Map.copyOf(key), List.copyOf(ingredients), result), null);
        }
    }

    // ---- furnace levels 2 to 5 (phase 8) ----

    private void wallRecipes() {
        // Refractory clay fired into refractory bricks (blocks are made in the Metalworking Table).
        cook(SmeltingRecipe::new, ModItems.REFRACTORY_CLAY_BALL.get(), ModItems.REFRACTORY_BRICK.get(), 200, "_from_smelting_");
    }

    // ---- furnace (phase 4) ----

    private void furnaceRecipes() {
        // Furnace clay fired in a vanilla furnace becomes a furnace brick; coke = coal baked in a furnace.
        cook(SmeltingRecipe::new, ModItems.FURNACE_CLAY.get(), ModItems.FURNACE_BRICK.get(), 200, "_from_smelting_");
        cook(SmeltingRecipe::new, Items.COAL, ModItems.COKE.get(), 200, "_from_smelting_");
    }

    private void mannequinRecipe() {
        metalworking(ModItems.MANNEQUIN.get(), 1).add(Items.ARMOR_STAND, 1).add(Items.IRON_INGOT, 2).add(Items.STICK, 2).save("mannequin");
    }

    /** Mechanism (Metalworking Table): shafts from stripped logs, cogwheels from planks around a shaft, the rest from those. */
    private void kineticRecipes() {
        var parts = ModItems.KINETIC;
        java.util.function.Function<com.metallurgia.kinetic.KineticBlock.Kind, net.minecraft.world.item.Item> k = kind -> parts.get(kind).get();
        metalworking(k.apply(com.metallurgia.kinetic.KineticBlock.Kind.SHAFT), 8).row("S").row("S").row("S").key('S', Items.STRIPPED_OAK_LOG).save("shaft");
        metalworking(k.apply(com.metallurgia.kinetic.KineticBlock.Kind.COGWHEEL), 1).row(" P ").row("PSP").row(" P ")
                .key('P', tag(ItemTags.PLANKS)).key('S', k.apply(com.metallurgia.kinetic.KineticBlock.Kind.SHAFT)).save("cogwheel");
        metalworking(k.apply(com.metallurgia.kinetic.KineticBlock.Kind.LARGE_COGWHEEL), 1).row("PPP").row("PCP").row("PPP")
                .key('P', tag(ItemTags.PLANKS)).key('C', k.apply(com.metallurgia.kinetic.KineticBlock.Kind.COGWHEEL)).save("large_cogwheel");
        metalworking(k.apply(com.metallurgia.kinetic.KineticBlock.Kind.GEARBOX), 1).row(" C ").row("CLC").row(" C ")
                .key('C', k.apply(com.metallurgia.kinetic.KineticBlock.Kind.COGWHEEL)).key('L', Items.STRIPPED_SPRUCE_LOG).save("gearbox");
        metalworking(k.apply(com.metallurgia.kinetic.KineticBlock.Kind.CLUTCH), 1).row("ISI").row(" V ")
                .key('I', Items.IRON_INGOT).key('S', k.apply(com.metallurgia.kinetic.KineticBlock.Kind.SHAFT)).key('V', Items.LEVER).save("clutch");
        metalworking(k.apply(com.metallurgia.kinetic.KineticBlock.Kind.WATER_WHEEL), 1).row("PPP").row("PSP").row("PPP")
                .key('P', tag(ItemTags.PLANKS)).key('S', k.apply(com.metallurgia.kinetic.KineticBlock.Kind.SHAFT)).save("water_wheel");
        metalworking(k.apply(com.metallurgia.kinetic.KineticBlock.Kind.WINDMILL), 1).row("WWW").row("WSW").row("WWW")
                .key('W', tag(ItemTags.WOOL)).key('S', k.apply(com.metallurgia.kinetic.KineticBlock.Kind.SHAFT)).save("windmill");
    }

    /** Display blocks (Metalworking Table): wooden ones from planks, sticks and logs; the case from glass; the pedestal from stone bricks. */
    private void displayRecipes() {
        com.metallurgia.registry.ModDisplay.BLOCKS.forEach((name, block) -> {
            var wood = com.metallurgia.registry.ModDisplay.MATERIALS.get(name);
            var item = com.metallurgia.registry.ModDisplay.ITEMS.get(name).get();
            switch (com.metallurgia.registry.ModDisplay.TYPES.get(name)) {
                                case WALL_MOUNT -> metalworking(item, 1).row("PPPP").row(" LL ").key('P', wood.planks()).key('L', wood.log()).save(name);
                case SHIELD_MOUNT -> metalworking(item, 1).row(" PP ").row("PLLP").row(" PP ").key('P', wood.planks()).key('L', wood.log()).save(name);
                case KATANA_RACK -> metalworking(item, 1).row("L  L").row("L  L").row("PPPP").key('P', wood.planks()).key('L', wood.log()).save(name);
                case ARMORY_RACK -> metalworking(item, 1).row("PPPP").row("LLLL").row("PPPP").key('P', wood.planks()).key('L', wood.log()).save(name);
                case INGOT_SHELF -> metalworking(item, 1).row("LPPL").row("L  L").row("LPPL").key('P', wood.planks()).key('L', wood.log()).save(name);
                case DISPLAY_CASE -> metalworking(item, 1).row("GGGG").row("G  G").row("SSSS").key('G', Items.GLASS).key('S', Items.SMOOTH_STONE).save(name);
                case PEDESTAL -> metalworking(item, 1).row(" BB ").row("BBBB").key('B', Items.STONE_BRICKS).save(name);
            }
        });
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
            int raw = metal == Metal.BISMUTH ? 150 : 120; // bismuth ore is rich: more metal per raw ore
            melting("raw_" + m, ModItems.RAW.get(metal).get(), metal, raw);
            melting("raw_" + m + "_block", ModBlocks.RAW_BLOCKS.get(metal).get(), metal, raw * 9);
            ModBlocks.ORES.get(metal).values().forEach(ore -> melting(getItemName(ore.get()), ore.get(), metal, raw));
        }
        for (Metal metal : Metal.alloys()) {
            melting(metal.id() + "_ingot", ModItems.INGOTS.get(metal).get(), metal, 90);
            melting(metal.id() + "_nugget", ModItems.NUGGETS.get(metal).get(), metal, 10);
            melting(metal.id() + "_block", ModBlocks.STORAGE_BLOCKS.get(metal).get(), metal, 810);
        }
        // Crushed ore: half of a raw ore each (washing it instead gives more metal).
        ModItems.CRUSHED.forEach((metal, item) -> melting(getItemName(item.get()), item.get(), metal, metal == Metal.BISMUTH ? 75 : 60));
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
