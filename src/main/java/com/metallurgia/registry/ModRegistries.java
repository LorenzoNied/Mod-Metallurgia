package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalProperties;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/**
 * Registries whose contents come from JSON files (datapack registries) instead of Java code.
 *
 * "metallurgia:metal" holds one {@link MetalProperties} per metal, read from
 * data/metallurgia/metallurgia/metal/&lt;metal&gt;.json. It is loaded on the server
 * when a world starts and sent to every client that joins (so screens in later
 * phases can show melting points).
 */
public final class ModRegistries {
    public static final ResourceKey<Registry<MetalProperties>> METAL =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "metal"));

    public static ResourceKey<MetalProperties> key(Metal metal) {
        return ResourceKey.create(METAL, Identifier.fromNamespaceAndPath(Metallurgia.MODID, metal.id()));
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModRegistries::onNewDatapackRegistries);
    }

    private static void onNewDatapackRegistries(NewDatapackRegistryEvent event) {
        // Second codec = network codec: the data is synced to clients.
        event.worldRegistry(METAL, MetalProperties.CODEC, MetalProperties.CODEC);
    }

    private ModRegistries() {}
}
