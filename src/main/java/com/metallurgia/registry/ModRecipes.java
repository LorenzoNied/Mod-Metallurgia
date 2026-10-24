package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.crafting.MetalworkingRecipe;
import com.metallurgia.furnace.MeltingRecipe;
import com.metallurgia.mold.MoldFiringRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredRegister;

/**
 * Recipe types and serializers. A serializer tells the game how to read a recipe JSON
 * type ("metallurgia:mold_firing"...); a recipe type is the category a machine searches in.
 */
public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Metallurgia.MODID);
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Metallurgia.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MoldFiringRecipe.Furnace>> MOLD_FIRING =
            SERIALIZERS.register("mold_firing", () -> MoldFiringRecipe.Furnace.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MoldFiringRecipe.Campfire>> MOLD_FIRING_CAMPFIRE =
            SERIALIZERS.register("mold_firing_campfire", () -> MoldFiringRecipe.Campfire.SERIALIZER);

    public static final DeferredHolder<RecipeType<?>, RecipeType<MeltingRecipe>> MELTING =
            TYPES.register("melting", () -> simpleType("melting"));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MeltingRecipe>> MELTING_SERIALIZER =
            SERIALIZERS.register("melting", () -> MeltingRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeType<?>, RecipeType<MetalworkingRecipe>> METALWORKING =
            TYPES.register("metalworking", () -> simpleType("metalworking"));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MetalworkingRecipe>> METALWORKING_SERIALIZER =
            SERIALIZERS.register("metalworking", () -> MetalworkingRecipe.SERIALIZER);

    /** A recipe type is only a name the machines search by. */
    private static <T extends net.minecraft.world.item.crafting.Recipe<?>> RecipeType<T> simpleType(String name) {
        String id = Metallurgia.MODID + ":" + name;
        return new RecipeType<>() {
            @Override
            public String toString() {
                return id;
            }
        };
    }

    private ModRecipes() {}
}
