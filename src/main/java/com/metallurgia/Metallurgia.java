package com.metallurgia;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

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
        modEventBus.addListener(this::commonSetup);
        // DeferredRegisters (blocks, items, fluids...) will be registered here starting in phase 1.
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Metallurgia loaded");
    }
}
