package com.metallurgia.datagen;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonObject;
import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.FurnaceFuel;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Writes the forge fuel data map read by {@link com.metallurgia.registry.ModDataMaps}:
 * data/metallurgia/data_maps/item/furnace_fuel.json.
 */
public class ModDataMapProvider implements DataProvider {
    private final PackOutput.PathProvider paths;
    private final Map<String, FurnaceFuel> fuels = new LinkedHashMap<>();

    public ModDataMapProvider(FabricPackOutput output) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "data_maps");
    }

    private void fuel(ItemLike item, int temperature, int burnTime) {
        fuels.put(BuiltInRegistries.ITEM.getKey(item.asItem()).toString(), new FurnaceFuel(temperature, burnTime));
    }

    private void fuel(TagKey<Item> tag, int temperature, int burnTime) {
        fuels.put("#" + tag.location(), new FurnaceFuel(temperature, burnTime));
    }

    private void gather() {
        // Forge fuels: temperature of the embers (°C; the 3x3 forge with the slab reaches it, the 1x1 75%, the grill 110%)
        // and burn time of one piece (ticks; same as the vanilla furnace where it exists). Hotter fuels also heat faster.
        fuel(ItemTags.LOGS_THAT_BURN, 1100, 300);
        fuel(ItemTags.PLANKS, 1100, 300);
        fuel(Items.CHARCOAL, 1600, 1600);
        fuel(Items.COAL, 1600, 1600);
        fuel(ModItems.COKE, 2100, 1600);
        fuel(Items.BLAZE_ROD, 3000, 2400);
        fuel(ModItems.BRASANIUM_DUST, 3600, 800);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        fuels.clear();
        gather();
        return DataProvider.saveStable(cache, json(fuels, FurnaceFuel.CODEC), paths.json(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "item/furnace_fuel")));
    }

    private static <T> JsonObject json(Map<String, T> entries, Codec<T> codec) {
        JsonObject values = new JsonObject();
        entries.forEach((key, value) -> values.add(key, codec.encodeStart(JsonOps.INSTANCE, value).getOrThrow()));
        JsonObject root = new JsonObject();
        root.add("values", values);
        return root;
    }

    @Override
    public String getName() {
        return "Metallurgia furnace data maps";
    }
}
