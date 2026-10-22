package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.mold.MoldShape;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Data Components: typed pieces of data stored on an ItemStack (the modern
 * replacement for loose NBT). Each one needs a codec to be saved with the world
 * (persistent) and a stream codec to be sent to clients (networkSynchronized).
 */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Metallurgia.MODID);

    /** Which shape a mold has, e.g. "metallurgia:ingot". */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceKey<MoldShape>>> MOLD_SHAPE =
            COMPONENTS.registerComponentType("mold_shape", builder -> builder
                    .persistent(ResourceKey.codec(ModRegistries.MOLD_SHAPE))
                    .networkSynchronized(ResourceKey.streamCodec(ModRegistries.MOLD_SHAPE)));

    private ModDataComponents() {}
}
