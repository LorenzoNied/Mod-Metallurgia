package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.mold.MoldFiringRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Recipe serializers: they tell the game how to read our recipe JSON types.
 * "metallurgia:mold_firing" (furnace) and "metallurgia:mold_firing_campfire".
 */
public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Metallurgia.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MoldFiringRecipe.Furnace>> MOLD_FIRING =
            SERIALIZERS.register("mold_firing", () -> MoldFiringRecipe.Furnace.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MoldFiringRecipe.Campfire>> MOLD_FIRING_CAMPFIRE =
            SERIALIZERS.register("mold_firing_campfire", () -> MoldFiringRecipe.Campfire.SERIALIZER);

    private ModRecipes() {}
}
