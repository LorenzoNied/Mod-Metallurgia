package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;

import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Item;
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
