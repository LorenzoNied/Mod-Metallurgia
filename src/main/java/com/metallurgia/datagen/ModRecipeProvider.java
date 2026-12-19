package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.crafting.MetalworkingRecipe;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forging.Fusions;
import com.metallurgia.furnace.MeltingRecipe;
import com.metallurgia.gem.Gems;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldFiringRecipe;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModDecor;
import com.metallurgia.registry.ModDisplay;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;
import com.metallurgia.registry.ModSpecimens;

import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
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
        armorAdornmentRecipes();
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
        // Fusion mixes: one ingot (or rough crystal) of each material, on the Metalworking Table.
        for (var fusion : Fusions.all()) {
            metalworking(ModItems.FUSION_MIXES.get(fusion.result()).get(), 1)
                    .add(Fusions.materialItem(fusion.a()), 1)
                    .add(Fusions.materialItem(fusion.b()), 1)
                    .save(fusion.result().id() + "_mix");
        }

        moldRecipes();
        furnaceRecipes();
        meltingRecipes();
        wallRecipes();
        vanillaTableRecipes();
        metalworkingRecipes();
    }

    // ---- the Metalworking Table: every block and tool of the mod is made in its 4x4 grid ----

    /**
     * Hair and capes at the crafting table: the material, its item and an amethyst, with small forged details of
     * any metal: hair = string + 2 mail rings (drawplate), cape = wool + a clasp (mold).
     * Wings are made at the Armor Bench instead (ModAssembly).
     */
    private void armorAdornmentRecipes() {
        Ingredient rings = forgedDetail("rings"), clasp = forgedDetail("clasp");
        for (var effect : AccessoryEffect.values()) {
            int slot = effect.cosmeticSlotIndex();
            if (slot == Accessories.WINGS_SLOT) continue;
            Metal metal = effect.armorMetal;
            Item material = switch(metal){case IRON->Items.IRON_INGOT;case GOLD->Items.GOLD_INGOT;case COPPER->Items.COPPER_INGOT;default->metal.isGem()?Gems.rough(metal):ModItems.INGOTS.get(metal).get();};
            var recipe = shaped(RecipeCategory.MISC, ModItems.ACCESSORIES.get(effect).get())
                    .define('M', material).define('A', effect.extra).define('C', Items.AMETHYST_SHARD);
            if (slot == Accessories.HAIR_SLOT) {
                recipe.define('S', Items.STRING).define('R', rings).pattern("SMS").pattern("ACA").pattern("RMR");
            } else {
                recipe.define('W', Items.WOOL.white()).define('K', clasp).pattern("WMW").pattern("ACA").pattern("WKW");
            }
            recipe.unlockedBy("has_material", has(material)).save(output);
            if(effect.isDyeableCosmetic())dyedItem(ModItems.ACCESSORIES.get(effect).get(),"dyed_cosmetics");
        }
    }

    /** A small cast piece of this shape, of any metal. */
    private static Ingredient forgedDetail(String shape) {
        return DefaultCustomIngredients.components(Ingredient.of(ModItems.CAST_PIECE.get()),
                builder -> builder.set(ModDataComponents.MOLD_SHAPE.get(), ModRegistries.shapeKey(shape)));
    }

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
        // Weapon parts that are not cast: wooden handle, long shaft and the leather grip around a handle.
        shaped(RecipeCategory.MISC, ModItems.WOODEN_HANDLE.get(), 2)
                .define('S', Items.STICK)
                .define('P', ItemTags.PLANKS)
                .pattern("SPS")
                .unlockedBy("has_stick", has(Items.STICK))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.LONG_SHAFT.get())
                .define('S', Items.STICK)
                .pattern("  S")
                .pattern(" S ")
                .pattern("S  ")
                .unlockedBy("has_stick", has(Items.STICK))
                .save(output);
        shapeless(RecipeCategory.MISC, ModItems.LEATHER_GRIP.get())
                .requires(ModItems.WOODEN_HANDLE.get())
                .requires(Items.LEATHER)
                .unlockedBy("has_wooden_handle", has(ModItems.WOODEN_HANDLE.get()))
                .save(output);
        // The hammer comes back (1 point more worn): SmithHammerItem.getCraftingRemainder.
        shapeless(RecipeCategory.MISC, ModItems.GUIDE_BOOK.get())
                .requires(Items.BOOK)
                .requires(ModItems.SMITH_HAMMER.get())
                .unlockedBy("has_smith_hammer", has(ModItems.SMITH_HAMMER.get()))
                .save(output);
    }

    private void metalworkingRecipes() {
        // Molds.
        metalworking(ModItems.SHAPING_TABLE.get(), 1).row("CCCC").row("PPPP").row("P  P")
                .key('C', Items.CLAY_BALL).key('P', tag(ItemTags.PLANKS)).save("shaping_table");
        metalworking(ModItems.REFRACTORY_CLAY_BALL.get(), 4)
                .add(Items.CLAY_BALL, 4).add(Items.SAND, 4).add(Items.QUARTZ, 1).save("refractory_clay_ball");

        forgeRecipes();
        metalworking(ModItems.SLAG_BRICKS.get(), 1).row("SS").row("SS").key('S', ModItems.SLAG.get()).save("slag_bricks");
                displayRecipes();
        mannequinRecipe();
        // Tapestries: 5 wool + 1 nugget of the metal = 2 wall banners with its emblem.
        ModDecor.TAPESTRY_ITEMS.forEach((metal, item) -> metalworking(item.get(), 2).row("WNW").row("WWW")
                .key('W', tag(ItemTags.WOOL)).key('N', ModItems.NUGGETS.get(metal).get()).save(metal.id() + "_tapestry"));
        metalworking(ModItems.ARCHERY_BENCH.get(), 1).row("FSSF").row("PPPP").row("P  P").key('F', Items.FLINT).key('S', Items.STRING)
                .key('P', tag(ItemTags.PLANKS)).save("archery_bench");
        metalworking(ModItems.CRUSHER.get(), 1).row("SFFS").row("SIIS").row("SSSS")
                .key('S', Items.COBBLESTONE).key('F', Items.FLINT).key('I', Items.IRON_INGOT).save("crusher");
        metalworking(ModItems.BRASANIUM_DUST.get(), 2).add(ModItems.RAW.get(Metal.BRASANIUM).get(), 1).save("brasanium_dust");
        metalworking(ModItems.COAL_DUST.get(), 2).add(Items.COAL, 1).save("coal_dust_from_coal");
        metalworking(ModItems.COAL_DUST.get(), 2).add(Items.CHARCOAL, 1).save("coal_dust_from_charcoal");

        // Air for the fire.
        metalworking(ModItems.BELLOWS.get(), 1).row("PPPP").row("LLLL").row("PPPP")
                .key('P', tag(ItemTags.PLANKS)).key('L', Items.LEATHER).save("bellows");
        metalworking(ModItems.MECHANICAL_BELLOWS.get(), 1).add(ModItems.BELLOWS.get(), 1).add(Items.PISTON, 1).add(Items.REDSTONE, 1).save("mechanical_bellows");
        metalworking(ModItems.LAPIDARY_TABLE.get(), 1).row("ICCI").row("SSSS").row("P  P")
                .key('I', Items.IRON_INGOT).key('C', Items.GRINDSTONE)
                .key('S', Items.SMOOTH_STONE).key('P', tag(ItemTags.PLANKS)).save("lapidary_table");
        metalworking(ModItems.CHISEL.get(), 1).row("I").row("S").key('I', Items.IRON_INGOT).key('S', Items.STICK).save("chisel");

        // Casting.
        metalworking(ModItems.TONGS.get(), 1).row("C  C").row(" CC ").row(" SS ")
                .key('C', Items.COPPER_INGOT).key('S', Items.STICK).save("tongs");

        // Forging.
        metalworking(ModItems.SMITH_HAMMER.get(), 1).row("CCC ").row("CCC ").row(" S  ").row(" S  ")
                .key('C', Items.COPPER_INGOT).key('S', Items.STICK).save("smith_hammer");
        metalworking(ModItems.FORGING_ANVIL.get(), 1).row("BBBB").row(" II ").row("IIII")
                .key('B', Items.IRON_BLOCK).key('I', Items.IRON_INGOT).save("forging_anvil");
        metalworking(ModItems.SMITHING_BENCH.get(), 1).row("ILLI").row("PPPP").row("P  P")
                .key('I', Items.IRON_INGOT).key('L', Items.LEATHER).key('P', tag(ItemTags.PLANKS)).save("smithing_bench");
        metalworking(ModItems.ARMOR_BENCH.get(), 1).row("IAAI").row("PPPP").row("P  P")
                .key('I', Items.IRON_INGOT).key('A', Items.ARMOR_STAND).key('P', tag(ItemTags.PLANKS)).save("armor_bench");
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

    // ---- refractory bricks (refractory crucibles) ----

    private void wallRecipes() {
        // Refractory clay fired into refractory bricks.
        cook(SmeltingRecipe::new, ModItems.REFRACTORY_CLAY_BALL.get(), ModItems.REFRACTORY_BRICK.get(), 200, "_from_smelting_");
    }

    // ---- forge fuel ----

    private void furnaceRecipes() {
        // Coke = coal baked in a furnace (a hotter forge fuel).
        cook(SmeltingRecipe::new, Items.COAL, ModItems.COKE.get(), 200, "_from_smelting_");
    }

    /**
     * The forge (Metalworking Table): the hearth of stone bricks and iron bars, crucibles of fired bricks
     * (vanilla bricks = ceramic, refractory bricks = refractory), the grill, its pulley and crank, the tuyere.
     */
    private void forgeRecipes() {
        metalworking(ModItems.FORGE_HEARTH.get(), 2).row("SSSS").row("SBBS").row("SSSS")
                .key('S', Items.STONE_BRICKS).key('B', Items.IRON_BARS).save("forge_hearth");
        metalworking(ModItems.NETHERITE_HEARTH.get(), 1).add(ModItems.FORGE_HEARTH.get(), 1).add(Items.NETHERITE_INGOT, 4).save("netherite_forge_hearth");
        // The netherite crucibles: the refractory one lined with netherite (2, 4, 6 ingots).
        for (CrucibleSize size : CrucibleSize.values()) {
            metalworking(ModItems.NETHERITE_CRUCIBLES.get(size).get(), 1).add(ModItems.REFRACTORY_CRUCIBLES.get(size).get(), 1)
                    .add(Items.NETHERITE_INGOT, 2 * (size.ordinal() + 1)).save(size.id + "_netherite_crucible");
        }
        for (boolean refractory : new boolean[]{false, true}) {
            var bricks = refractory ? ModItems.REFRACTORY_BRICK.get() : Items.BRICK;
            var crucibles = refractory ? ModItems.REFRACTORY_CRUCIBLES : ModItems.CERAMIC_CRUCIBLES;
            String kind = refractory ? "_refractory_crucible" : "_ceramic_crucible";
            metalworking(crucibles.get(CrucibleSize.SMALL).get(), 1).row("B B").row("BBB")
                    .key('B', bricks).save("small" + kind);
            metalworking(crucibles.get(CrucibleSize.MEDIUM).get(), 1).row("B  B").row("B  B").row("BBBB")
                    .key('B', bricks).save("medium" + kind);
            metalworking(crucibles.get(CrucibleSize.LARGE).get(), 1).row("B  B").row("B  B").row("B  B").row("BBBB")
                    .key('B', bricks).save("large" + kind);
        }
        metalworking(ModItems.FORGE_GRILL.get(), 1).row("IBBI").row("BBBB").row("IBBI")
                .key('I', Items.IRON_INGOT).key('B', Items.IRON_BARS).save("forge_grill");
        metalworking(ModItems.FORGE_PULLEY.get(), 1).row(" I ").row("IPI").row(" C ")
                .key('I', Items.IRON_INGOT).key('P', tag(ItemTags.PLANKS)).key('C', Items.IRON_CHAIN).save("forge_pulley");
        metalworking(ModItems.FORGE_CRANK.get(), 1).row("SS ").row(" S ").row(" PP")
                .key('S', Items.STICK).key('P', tag(ItemTags.PLANKS)).save("forge_crank");
        metalworking(ModItems.TUYERE.get(), 1).row("SSS").row("CCC").row("SSS")
                .key('S', Items.SMOOTH_STONE).key('C', Items.COPPER_INGOT).save("tuyere");
    }

    private void mannequinRecipe() {
        metalworking(ModItems.MANNEQUIN.get(), 1).add(Items.ARMOR_STAND, 1).add(Items.IRON_INGOT, 2).add(Items.STICK, 2).save("mannequin");
    }

    /** Display blocks (Metalworking Table): wooden ones from planks, sticks and logs; the case from glass; the pedestal from stone bricks. */
    private void displayRecipes() {
        ModDisplay.BLOCKS.forEach((name, block) -> {
            var wood = ModDisplay.MATERIALS.get(name);
            var item = ModDisplay.ITEMS.get(name).get();
            switch (ModDisplay.TYPES.get(name)) {
                                case WALL_MOUNT -> metalworking(item, 1).row("PPPP").row(" LL ").key('P', wood.planks()).key('L', wood.log()).save(name);
                case SHIELD_MOUNT -> metalworking(item, 1).row(" PP ").row("PLLP").row(" PP ").key('P', wood.planks()).key('L', wood.log()).save(name);
                case KATANA_RACK -> metalworking(item, 1).row("L  L").row("L  L").row("PPPP").key('P', wood.planks()).key('L', wood.log()).save(name);
                case ARMORY_RACK -> metalworking(item, 1).row("PPPP").row("LLLL").row("PPPP").key('P', wood.planks()).key('L', wood.log()).save(name);
                case INGOT_SHELF -> metalworking(item, 1).row("LPPL").row("L  L").row("LPPL").key('P', wood.planks()).key('L', wood.log()).save(name);
                case DISPLAY_CASE -> metalworking(item, 1).row("GGGG").row("G  G").row("SSSS").key('G', Items.GLASS).key('S', Items.SMOOTH_STONE).save(name);
                case HORIZONTAL_CASE -> metalworking(item, 1).row("GGGG").row("GWWG").row("SSSS").key('G', Items.GLASS)
                        .key('W', Items.WOOL.red()).key('S', Items.SMOOTH_STONE).save(name);
                case PEDESTAL -> metalworking(item, 1).row(" BB ").row("BBBB").key('B', Items.STONE_BRICKS).save(name);
            }
        });
        // Mineral specimens: the raw mineral on a plinth of dark oak; the showcase on a pedestal of polished deepslate.
        ModSpecimens.MINERALS.forEach(metal -> {
            var mineral = ModSpecimens.mineral(metal);
            metalworking(ModSpecimens.SMALL_ITEMS.get(metal).get(), 1).row(" MM ").row("SSSS")
                    .key('M', mineral).key('S', Items.DARK_OAK_SLAB).save(metal.id() + "_specimen");
            metalworking(ModSpecimens.LARGE_ITEMS.get(metal).get(), 1).row(" MM ").row("MMMM").row(" BB ").row("BBBB")
                    .key('M', mineral).key('B', Items.POLISHED_DEEPSLATE).save(metal.id() + "_showcase");
        });
    }

    /**
     * What melts in a crucible, in mB: ingot 90, raw ore 90 (bismuth 110: rich ore), crushed ore 60
     * (2 per raw ore = 120, the reward for crushing), coal and charcoal 10 of carbon, vanilla tools and armor
     * half of their ingots. Blocks and nuggets do not go into a crucible.
     */
    private void meltingRecipes() {
        for (Metal metal : Metal.oreMetals()) {
            String m = metal.id();
            melting(m + "_ingot", ModItems.INGOTS.get(metal).get(), metal, 90);
            int raw = metal == Metal.BISMUTH ? 110 : 90; // bismuth ore is rich: more metal per raw ore
            melting("raw_" + m, ModItems.RAW.get(metal).get(), metal, raw);
        }
        for (Metal metal : Metal.alloys()) {
            melting(metal.id() + "_ingot", ModItems.INGOTS.get(metal).get(), metal, 90);
        }
        // Crushed ore: 2 per raw ore, 60 each (washing it instead gives more metal).
        ModItems.CRUSHED.forEach((metal, item) -> melting(getItemName(item.get()), item.get(), metal, metal == Metal.BISMUTH ? 75 : 60));
        // Carbon for steel and tungsten carbide: 1 coal or charcoal = 10 mB.
        melting("coal", Items.COAL, Metal.CARBON, 10);
        melting("charcoal", Items.CHARCOAL, Metal.CARBON, 10);
        melting("coal_dust", ModItems.COAL_DUST.get(), Metal.CARBON, 10);
        vanillaMelting(Metal.IRON, Items.IRON_INGOT, Items.RAW_IRON);
        vanillaMelting(Metal.GOLD, Items.GOLD_INGOT, Items.RAW_GOLD);
        vanillaMelting(Metal.COPPER, Items.COPPER_INGOT, Items.RAW_COPPER);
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

    private void vanillaMelting(Metal metal, ItemLike ingot, ItemLike raw) {
        melting(getItemName(ingot), ingot, metal, 90);
        melting(getItemName(raw), raw, metal, 90);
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
