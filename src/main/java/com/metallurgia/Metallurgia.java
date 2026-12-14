package com.metallurgia;

import org.slf4j.Logger;

import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.config.StartupConfig;
import com.metallurgia.forging.ForgedEvents;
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
import com.metallurgia.registry.ModOreGeneration;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;
import com.mojang.logging.LogUtils;

import net.fabricmc.api.ModInitializer;

/**
 * Main mod class. Fabric finds it through "entrypoints.main" in fabric.mod.json and calls
 * onInitialize once while the game is loading (on both client and dedicated server).
 * The value of MODID must match "mod_id" in gradle.properties.
 */
public class Metallurgia implements ModInitializer {
    public static final String MODID = "metallurgia";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        // Config files (config/metallurgia-*.json) are read first: item properties depend on them.
        StartupConfig.load();
        FurnaceConfig.load();

        // Order matters: fluids before blocks (a liquid block needs its fluid), blocks before items.
        ModFluids.register();
        ModBlocks.BLOCKS.register();
        ModItems.ITEMS.register();
        ModDataComponents.COMPONENTS.register();
        ModMenus.MENUS.register();
        ModRecipes.SERIALIZERS.register();
        ModRecipes.TYPES.register();
        ModBlockEntities.register();
        ModEntities.ENTITIES.register();
        ModCreativeTabs.TABS.register();
        ModRegistries.register();
        ModDataMaps.register();
        com.metallurgia.registry.ModArmorParticles.register();
        ModOreGeneration.register();
        GuideEvents.register();
        com.metallurgia.guide.GuideProgress.register(); // the manual grows: found materials, read chapters
        ForgedEvents.register();
        com.metallurgia.forging.Achievements.register(); // achievements (mined ores) and the Grand Smith title
        com.metallurgia.forging.WeaponCarry.register();
        com.metallurgia.accessory.Accessories.register(); // the 3 look slots: hair, cape and wings (the wings glide)
        com.metallurgia.skill.ToolSkills.register(); // area mining, tree felling, harvest
        com.metallurgia.skill.WeaponSkills.register(); // weapon skills (hold the attack button)
        com.metallurgia.forge.CrankLinks.register();
        com.metallurgia.skill.Movesets.register(); // move sets of forged weapons (Metallurgia Combat)
        com.metallurgia.processing.Crushing.register();
    }
}
