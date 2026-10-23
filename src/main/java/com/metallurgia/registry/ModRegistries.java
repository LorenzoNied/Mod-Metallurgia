package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.Alloy;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalProperties;
import com.metallurgia.mold.MoldShape;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/**
 * Registries whose contents come from JSON files (datapack registries) instead of Java code.
 * They are loaded on the server when a world starts and sent to every client that joins.
 *
 * - "metallurgia:metal": one {@link MetalProperties} per metal,
 *   from data/metallurgia/metallurgia/metal/&lt;metal&gt;.json;
 * - "metallurgia:mold_shape": one {@link MoldShape} per mold shape,
 *   from data/&lt;namespace&gt;/metallurgia/mold_shape/&lt;shape&gt;.json;
 * - "metallurgia:alloy": alloy recipes (which metals, in which proportions), see {@link Alloy}.
 */
public final class ModRegistries {
    public static final ResourceKey<Registry<MetalProperties>> METAL =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "metal"));
    public static final ResourceKey<Registry<MoldShape>> MOLD_SHAPE =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "mold_shape"));

    public static final ResourceKey<Registry<Alloy>> ALLOY =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "alloy"));

    public static ResourceKey<MetalProperties> key(Metal metal) {
        return ResourceKey.create(METAL, Identifier.fromNamespaceAndPath(Metallurgia.MODID, metal.id()));
    }

    public static ResourceKey<MoldShape> shapeKey(String shape) {
        return ResourceKey.create(MOLD_SHAPE, Identifier.fromNamespaceAndPath(Metallurgia.MODID, shape));
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModRegistries::onNewDatapackRegistries);
    }

    private static void onNewDatapackRegistries(NewDatapackRegistryEvent event) {
        // Second codec = network codec: the data is synced to clients.
        event.worldRegistry(METAL, MetalProperties.CODEC, MetalProperties.CODEC);
        event.worldRegistry(MOLD_SHAPE, MoldShape.CODEC, MoldShape.CODEC);
        event.worldRegistry(ALLOY, Alloy.CODEC, Alloy.CODEC);
    }

    private ModRegistries() {}
}
