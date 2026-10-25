package com.metallurgia.combat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * Metallurgia Combat: special moves for weapons that register a move set (see api.CombatApi). The
 * attacks and animations are Minecraft's own; holding the attack button charges the special move
 * (a bar under the crosshair) and letting go uses it. Hits leave a trail and shake the screen.
 */
public class MetallurgiaCombat implements ModInitializer {
    public static final String MODID = "metallurgia_combat";
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(MODID);
    public static final ResourceKey<EntityType<?>> TRAIL_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "trail"));
    public static final EntityType<TrailEntity> TRAIL = Registry.register(BuiltInRegistries.ENTITY_TYPE, TRAIL_KEY,
            EntityType.Builder.<TrailEntity>of(TrailEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noLootTable().noSave().build(TRAIL_KEY));

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(CombatPayloads.Release.TYPE, CombatPayloads.Release.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CombatPayloads.Feedback.TYPE, CombatPayloads.Feedback.STREAM_CODEC);
        CombatServer.register();
    }
}
