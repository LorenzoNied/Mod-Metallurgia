package com.metallurgia;

import org.slf4j.Logger;

import com.metallurgia.gametest.ModGameTests;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModCreativeTabs;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Main mod class. NeoForge finds it through the @Mod annotation and calls the
 * constructor once while the game is loading (on both client and dedicated server).
 * The value of MODID must match "mod_id" in gradle.properties.
 */
@Mod(Metallurgia.MODID)
public class Metallurgia {
    public static final String MODID = "metallurgia";
    public static final Logger LOGGER = LogUtils.getLogger();

    // NeoForge injects these parameters automatically.
    // modEventBus: events about mod loading (registries, setup, data generation...).
    public Metallurgia(IEventBus modEventBus, ModContainer modContainer) {
        // Each DeferredRegister must be attached to the mod bus, or its entries are never registered.
        // Blocks first: ModItems creates one item for every block already in ModBlocks.
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModRegistries.register(modEventBus);
        ModGameTests.register(modEventBus);
    }
}
