package com.metallurgia;

import com.metallurgia.accessory.Accessories;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.config.StartupConfig;
import com.metallurgia.forge.CrankLinks;
import com.metallurgia.forging.Achievements;
import com.metallurgia.forging.ForgedEvents;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.WeaponCarry;
import com.metallurgia.guide.GuideEvents;
import com.metallurgia.guide.GuideProgress;
import com.metallurgia.metal.EndOres;
import com.metallurgia.processing.Crushing;
import com.metallurgia.registry.ModArmorParticles;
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
import com.metallurgia.skill.Movesets;
import com.metallurgia.skill.ToolSkills;
import com.metallurgia.skill.WeaponSkills;
import com.mojang.logging.LogUtils;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;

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
        ModArmorParticles.register();
        ModOreGeneration.register();
        EndOres.register(); // draconite stays in its ore until the dragon dies
        GuideEvents.register();
        GuideProgress.register(); // the manual grows: found materials, read chapters
        ForgedEvents.register();
        Achievements.register(); // achievements (mined ores) and the Grand Smith title
        SmithSkill.register(); // the crafts' levels: known before a world loads, or the saved ones are dropped
        WeaponCarry.register();
        Accessories.register(); // the 3 look slots: hair, cape and wings (the wings glide)
        ToolSkills.register(); // area mining, tree felling, harvest
        WeaponSkills.register(); // weapon skills (hold the attack button)
        CrankLinks.register();
        Movesets.register(); // move sets of forged weapons (Metallurgia Combat)
        Crushing.register();
    }
}
