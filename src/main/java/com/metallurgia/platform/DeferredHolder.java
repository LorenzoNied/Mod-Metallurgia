package com.metallurgia.platform;

import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * A registry entry that is created later (when its {@link DeferredRegister} registers everything in
 * the mod initializer). Same idea as NeoForge's DeferredHolder, kept so the registry classes did not
 * have to change when the mod moved to Fabric.
 */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    private final ResourceKey<R> key;
    private final Supplier<? extends T> factory;
    private T value;

    DeferredHolder(ResourceKey<R> key, Supplier<? extends T> factory) {
        this.key = key;
        this.factory = factory;
    }

    void register(Registry<R> registry) {
        value = factory.get();
        Registry.register(registry, key, value);
    }

    /** The registered object. Calling it before the mod finished registering is a bug. */
    @Override
    public T get() {
        if (value == null) throw new IllegalStateException("Registry entry not created yet: " + key);
        return value;
    }

    public T value() {
        return get();
    }

    public boolean isBound() {
        return value != null;
    }

    public ResourceKey<R> key() {
        return key;
    }

    public ResourceKey<R> getKey() {
        return key;
    }

    public Identifier getId() {
        return key.identifier();
    }
}
