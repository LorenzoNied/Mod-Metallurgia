package com.metallurgia.datagen;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.metallurgia.furnace.FurnaceFuel;
import com.metallurgia.furnace.FurnaceWall;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataMaps;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.DataMapProvider;

/**
 * Generates the data map JSONs:
 * - data/metallurgia/data_maps/block/furnace_wall.json (wall materials, level and limit);
 * - data/metallurgia/data_maps/item/furnace_fuel.json (fuels, temperature and burn time).
 */
public class ModDataMapProvider extends DataMapProvider {
    public ModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    /** An intact wall that cracks into its cracked version (which breaks on the next crack). */
    private void wall(Holder<Block> intact, Holder<Block> cracked, int level, int maxTemperature) {
        builder(ModDataMaps.FURNACE_WALL)
                .add(intact, new FurnaceWall(level, maxTemperature, Optional.of(cracked)), false)
                .add(cracked, new FurnaceWall(level, maxTemperature, Optional.empty()), false);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        // Level 1 walls: 1200 °C. Intact bricks crack into cracked bricks; cracked bricks break.
        builder(ModDataMaps.FURNACE_WALL)
                .add(ModBlocks.FURNACE_BRICKS, new FurnaceWall(1, 1200, Optional.<Holder<Block>>of(ModBlocks.CRACKED_FURNACE_BRICKS)), false)
                .add(ModBlocks.CRACKED_FURNACE_BRICKS, new FurnaceWall(1, 1200, Optional.empty()), false);

        // Levels 2 to 5 (phase 8): vanilla bricks, refractory, Nether basalt and astral bricks.
        wall(Blocks.BRICKS.builtInRegistryHolder(), ModBlocks.CRACKED_BRICKS, 2, 1600);
        wall(ModBlocks.REFRACTORY_BRICKS, ModBlocks.CRACKED_REFRACTORY_BRICKS, 3, 2200);
        wall(ModBlocks.NETHER_BASALT_BRICKS, ModBlocks.CRACKED_NETHER_BASALT_BRICKS, 4, 3500);
        wall(ModBlocks.ASTRAL_BRICKS, ModBlocks.CRACKED_ASTRAL_BRICKS, 5, 4000);

        // Fuels: temperature reached (°C) and burn time (ticks; same as the vanilla furnace where it exists).
        builder(ModDataMaps.FURNACE_FUEL)
                .add(ItemTags.LOGS_THAT_BURN, new FurnaceFuel(900, 300), false)
                .add(ItemTags.PLANKS, new FurnaceFuel(900, 300), false)
                .add(Items.CHARCOAL.builtInRegistryHolder(), new FurnaceFuel(1150, 1600), false)
                .add(Items.COAL.builtInRegistryHolder(), new FurnaceFuel(1300, 1600), false)
                .add(Items.COAL_BLOCK.builtInRegistryHolder(), new FurnaceFuel(1300, 16000), false)
                .add(ModItems.COKE, new FurnaceFuel(1700, 1600), false)
                .add(Items.BLAZE_ROD.builtInRegistryHolder(), new FurnaceFuel(2400, 2400), false)
                .add(ModItems.BRASANIUM_DUST, new FurnaceFuel(3000, 800), false);
    }
}
