package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.furnace.Alloy;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalProperties;
import com.metallurgia.metal.MetalStats;
import com.metallurgia.mold.MoldShape;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;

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

    public static final ResourceKey<Registry<MetalStats>> METAL_STATS =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "metal_stats"));
    public static final ResourceKey<Registry<AssemblyRecipe>> ASSEMBLY =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "assembly"));

    public static ResourceKey<MetalStats> statsKey(Metal metal) {
        return ResourceKey.create(METAL_STATS, Identifier.fromNamespaceAndPath(Metallurgia.MODID, metal.id()));
    }

    public static ResourceKey<MetalProperties> key(Metal metal) {
        return ResourceKey.create(METAL, Identifier.fromNamespaceAndPath(Metallurgia.MODID, metal.id()));
    }

    public static ResourceKey<MoldShape> shapeKey(String shape) {
        return ResourceKey.create(MOLD_SHAPE, Identifier.fromNamespaceAndPath(Metallurgia.MODID, shape));
    }

    /** Datapack registries (JSON in data/metallurgia/metallurgia/...), synced to clients. */
    public static void register() {
        DynamicRegistries.registerSynced(METAL, MetalProperties.CODEC, MetalProperties.CODEC);
        DynamicRegistries.registerSynced(MOLD_SHAPE, MoldShape.CODEC, MoldShape.CODEC);
        DynamicRegistries.registerSynced(ALLOY, Alloy.CODEC, Alloy.CODEC);
        DynamicRegistries.registerSynced(METAL_STATS, MetalStats.CODEC, MetalStats.CODEC);
        DynamicRegistries.registerSynced(ASSEMBLY, AssemblyRecipe.CODEC, AssemblyRecipe.CODEC);
    }

    private ModRegistries() {}
}
