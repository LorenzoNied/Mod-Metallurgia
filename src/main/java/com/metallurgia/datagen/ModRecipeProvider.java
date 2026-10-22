package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldFiringRecipe;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;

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
 * Also the mold recipes: shaping table, refractory clay and mold firing.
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

        moldRecipes();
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
