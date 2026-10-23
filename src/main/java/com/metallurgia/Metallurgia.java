package com.metallurgia;

import org.slf4j.Logger;

import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.config.StartupConfig;
import com.metallurgia.forging.ForgedEvents;
import com.metallurgia.gametest.ModGameTests;
import com.metallurgia.guide.GuideEvents;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModCreativeTabs;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModDataMaps;
import com.metallurgia.registry.ModEntities;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModMenus;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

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
        // STARTUP config is read right here, before any item is created.
        modContainer.registerConfig(ModConfig.Type.STARTUP, StartupConfig.SPEC);
        // SYNCED config: lives with the world and is sent to clients.
        modContainer.registerConfig(ModConfig.Type.SYNCED, FurnaceConfig.SPEC, "metallurgia-furnace.toml");

        // Each DeferredRegister must be attached to the mod bus, or its entries are never registered.
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModFluids.register(modEventBus);
        ModDataComponents.COMPONENTS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModRecipes.TYPES.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModDataMaps.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModRegistries.register(modEventBus);
        GuideEvents.register(modEventBus);
        ForgedEvents.register();
        ModGameTests.register(modEventBus);
    }
}
