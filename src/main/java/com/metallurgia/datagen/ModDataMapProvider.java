package com.metallurgia.datagen;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonObject;
import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.FurnaceFuel;
import com.metallurgia.furnace.FurnaceWall;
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
 * Writes the furnace data maps read by {@link com.metallurgia.registry.ModDataMaps}:
 * data/metallurgia/data_maps/block/furnace_wall.json and data_maps/item/furnace_fuel.json.
 */
public class ModDataMapProvider implements DataProvider {
    private final PackOutput.PathProvider paths;
    private final Map<String, FurnaceWall> walls = new LinkedHashMap<>();
    private final Map<String, FurnaceFuel> fuels = new LinkedHashMap<>();

    public ModDataMapProvider(FabricPackOutput output) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "data_maps");
    }

    /** An intact wall that cracks into its cracked version (which breaks on the next crack). */
    private void wall(Block intact, Block cracked, int level, int maxTemperature) {
        walls.put(id(intact), new FurnaceWall(level, maxTemperature, Optional.of(BuiltInRegistries.BLOCK.wrapAsHolder(cracked))));
        walls.put(id(cracked), new FurnaceWall(level, maxTemperature, Optional.<Holder<Block>>empty()));
    }

    private void fuel(ItemLike item, int temperature, int burnTime) {
        fuels.put(BuiltInRegistries.ITEM.getKey(item.asItem()).toString(), new FurnaceFuel(temperature, burnTime));
    }

    private void fuel(TagKey<Item> tag, int temperature, int burnTime) {
        fuels.put("#" + tag.location(), new FurnaceFuel(temperature, burnTime));
    }

    private static String id(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    private void gather() {
        // Level 1 walls: 1200 °C. Levels 2 to 5: vanilla bricks, refractory, Nether basalt and astral bricks.
        wall(ModBlocks.FURNACE_BRICKS.get(), ModBlocks.CRACKED_FURNACE_BRICKS.get(), 1, 1200);
        wall(Blocks.BRICKS, ModBlocks.CRACKED_BRICKS.get(), 2, 1600);
        wall(ModBlocks.REFRACTORY_BRICKS.get(), ModBlocks.CRACKED_REFRACTORY_BRICKS.get(), 3, 2200);
        wall(ModBlocks.NETHER_BASALT_BRICKS.get(), ModBlocks.CRACKED_NETHER_BASALT_BRICKS.get(), 4, 3500);
        wall(ModBlocks.ASTRAL_BRICKS.get(), ModBlocks.CRACKED_ASTRAL_BRICKS.get(), 5, 4000);

        // Fuels: temperature reached (°C) and burn time (ticks; same as the vanilla furnace where it exists).
        fuel(ItemTags.LOGS_THAT_BURN, 900, 300);
        fuel(ItemTags.PLANKS, 900, 300);
        fuel(Items.CHARCOAL, 1150, 1600);
        fuel(Items.COAL, 1300, 1600);
        fuel(Items.COAL_BLOCK, 1300, 16000);
        fuel(ModItems.COKE, 1700, 1600);
        fuel(Items.BLAZE_ROD, 2400, 2400);
        fuel(ModItems.BRASANIUM_DUST, 3000, 800);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        walls.clear();
        fuels.clear();
        gather();
        return CompletableFuture.allOf(
                DataProvider.saveStable(cache, json(walls, FurnaceWall.CODEC), paths.json(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/furnace_wall"))),
                DataProvider.saveStable(cache, json(fuels, FurnaceFuel.CODEC), paths.json(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "item/furnace_fuel"))));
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
