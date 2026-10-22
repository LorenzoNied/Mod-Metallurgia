package com.metallurgia.mold;

import com.metallurgia.registry.ModDataComponents;
import com.mojang.serialization.MapCodec;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

/**
 * Firing an unfired mold. Works like a normal furnace/campfire recipe (same JSON
 * fields as "minecraft:smelting"), with one difference: the result keeps the shape
 * of the mold that went in. A normal cooking recipe would lose that data component.
 *
 * Two variants exist because the furnace and the campfire look for different recipe types.
 */
public abstract class MoldFiringRecipe extends AbstractCookingRecipe {
    protected MoldFiringRecipe(CommonInfo commonInfo, CookingBookInfo bookInfo, Ingredient ingredient,
                               ItemStackTemplate result, float experience, int cookingTime) {
        super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        ItemStack result = super.assemble(input);
        result.set(ModDataComponents.MOLD_SHAPE.get(), input.item().get(ModDataComponents.MOLD_SHAPE.get()));
        return result;
    }

    /** Vanilla furnace version (recipe type "minecraft:smelting"). */
    public static class Furnace extends MoldFiringRecipe {
        public static final MapCodec<Furnace> MAP_CODEC = cookingMapCodec(Furnace::new);
        public static final StreamCodec<RegistryFriendlyByteBuf, Furnace> STREAM_CODEC = cookingStreamCodec(Furnace::new);
        public static final RecipeSerializer<Furnace> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

        public Furnace(CommonInfo commonInfo, CookingBookInfo bookInfo, Ingredient ingredient,
                       ItemStackTemplate result, float experience, int cookingTime) {
            super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
        }

        @Override
        protected Item furnaceIcon() {
            return Items.FURNACE;
        }

        @Override
        public RecipeSerializer<Furnace> getSerializer() {
            return SERIALIZER;
        }

        @Override
        public RecipeType<? extends AbstractCookingRecipe> getType() {
            return RecipeType.SMELTING;
        }

        @Override
        public RecipeBookCategory recipeBookCategory() {
            return RecipeBookCategories.FURNACE_MISC;
        }
    }

    /** Campfire version (recipe type "minecraft:campfire_cooking"). */
    public static class Campfire extends MoldFiringRecipe {
        public static final MapCodec<Campfire> MAP_CODEC = cookingMapCodec(Campfire::new);
        public static final StreamCodec<RegistryFriendlyByteBuf, Campfire> STREAM_CODEC = cookingStreamCodec(Campfire::new);
        public static final RecipeSerializer<Campfire> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

        public Campfire(CommonInfo commonInfo, CookingBookInfo bookInfo, Ingredient ingredient,
                        ItemStackTemplate result, float experience, int cookingTime) {
            super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
        }

        @Override
        protected Item furnaceIcon() {
            return Items.CAMPFIRE;
        }

        @Override
        public RecipeSerializer<Campfire> getSerializer() {
            return SERIALIZER;
        }

        @Override
        public RecipeType<? extends AbstractCookingRecipe> getType() {
            return RecipeType.CAMPFIRE_COOKING;
        }

        @Override
        public RecipeBookCategory recipeBookCategory() {
            return RecipeBookCategories.CAMPFIRE;
        }
    }
}
