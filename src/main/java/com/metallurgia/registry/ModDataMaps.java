package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.FurnaceFuel;
import com.metallurgia.furnace.FurnaceWall;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/**
 * Data maps (NeoForge): extra data attached to existing registry entries through JSON,
 * e.g. "coal burns at 1300 °C". Changing the JSON (or a datapack) rebalances without
 * recompiling, and /reload applies it.
 */
public final class ModDataMaps {
    public static final DataMapType<Block, FurnaceWall> FURNACE_WALL = DataMapType.builder(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "furnace_wall"), Registries.BLOCK, FurnaceWall.CODEC).build();

    public static final DataMapType<Item, FurnaceFuel> FURNACE_FUEL = DataMapType.builder(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "furnace_fuel"), Registries.ITEM, FurnaceFuel.CODEC).build();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterDataMapTypesEvent event) -> {
            event.register(FURNACE_WALL);
            event.register(FURNACE_FUEL);
        });
    }

    private ModDataMaps() {}
}
