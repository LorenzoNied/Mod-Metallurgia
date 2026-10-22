package com.metallurgia.furnace;

import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalProperties;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * "metallurgia:melting": which item melts into which metal, and how much.
 * Example JSON:
 * <pre>
 * { "type": "metallurgia:melting", "ingredient": "minecraft:copper_ingot",
 *   "metal": "metallurgia:copper", "amount": 90 }
 * </pre>
 * The furnace melts one item at a time per slot. Whether it CAN melt (temperature and
 * furnace level) comes from the metal's properties (metallurgia:metal registry).
 */
public record MeltingRecipe(Ingredient ingredient, ResourceKey<MetalProperties> metalKey, int amount) implements Recipe<SingleRecipeInput> {
    public static final MapCodec<MeltingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(MeltingRecipe::ingredient),
            ResourceKey.codec(ModRegistries.METAL).fieldOf("metal").forGetter(MeltingRecipe::metalKey),
            Codec.intRange(1, 100_000).fieldOf("amount").forGetter(MeltingRecipe::amount)
    ).apply(instance, MeltingRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, MeltingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, MeltingRecipe::ingredient,
            ResourceKey.streamCodec(ModRegistries.METAL), MeltingRecipe::metalKey,
            ByteBufCodecs.VAR_INT, MeltingRecipe::amount,
            MeltingRecipe::new);
    public static final RecipeSerializer<MeltingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    /** The metal enum entry, or null if the JSON names an unknown metal. */
    public Metal metal() {
        return Metal.byId(metalKey.identifier().getPath());
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    // Melting produces fluid, not an item.
    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true; // not shown in the recipe book
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<MeltingRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<MeltingRecipe> getType() {
        return ModRecipes.MELTING.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.FURNACE_MISC;
    }
}
