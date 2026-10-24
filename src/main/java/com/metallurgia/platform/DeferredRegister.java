package com.metallurgia.platform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Collects registry entries and registers them all at once when {@link #register()} is called from
 * the mod initializer. The API copies the NeoForge DeferredRegister the mod was first written with
 * (registerBlock, registerItem, registerSimpleBlockItem...), so moving to Fabric only changed imports.
 * In Minecraft 26.x blocks and items must know their id before they are created: the helpers
 * set it on the properties (setId).
 */
public class DeferredRegister<R> {
    protected final ResourceKey<? extends Registry<R>> registryKey;
    protected final String modId;
    private final List<DeferredHolder<R, ?>> entries = new ArrayList<>();
    private boolean registered;

    protected DeferredRegister(ResourceKey<? extends Registry<R>> registryKey, String modId) {
        this.registryKey = registryKey;
        this.modId = modId;
    }

    public static <R> DeferredRegister<R> create(ResourceKey<? extends Registry<R>> registryKey, String modId) {
        return new DeferredRegister<>(registryKey, modId);
    }

    public static Blocks createBlocks(String modId) {
        return new Blocks(modId);
    }

    public static Items createItems(String modId) {
        return new Items(modId);
    }

    public static DataComponents createDataComponents(ResourceKey<Registry<DataComponentType<?>>> key, String modId) {
        return new DataComponents(modId);
    }

    public static Entities createEntities(String modId) {
        return new Entities(modId);
    }

    protected ResourceKey<R> keyOf(String name) {
        return ResourceKey.create(registryKey, Identifier.fromNamespaceAndPath(modId, name));
    }

    protected <H extends DeferredHolder<R, ?>> H add(H holder) {
        if (registered) throw new IllegalStateException("Too late to add " + holder.key() + ": already registered");
        entries.add(holder);
        return holder;
    }

    public <T extends R> DeferredHolder<R, T> register(String name, Supplier<? extends T> factory) {
        return add(new DeferredHolder<>(keyOf(name), factory));
    }

    public <T extends R> DeferredHolder<R, T> register(String name, Function<Identifier, ? extends T> factory) {
        ResourceKey<R> key = keyOf(name);
        return add(new DeferredHolder<>(key, () -> factory.apply(key.identifier())));
    }

    /** Creates and registers every entry, in the order they were added. */
    @SuppressWarnings("unchecked")
    public void register() {
        if (registered) return;
        registered = true;
        Registry<R> registry = (Registry<R>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
        if (registry == null) throw new IllegalStateException("Unknown registry " + registryKey);
        for (DeferredHolder<R, ?> entry : entries) entry.register(registry);
    }

    public List<DeferredHolder<R, ?>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    // ---- specialised registers ----

    public static class Blocks extends DeferredRegister<Block> {
        Blocks(String modId) {
            super(Registries.BLOCK, modId);
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> factory,
                                                               Supplier<BlockBehaviour.Properties> properties) {
            ResourceKey<Block> key = keyOf(name);
            return add(new DeferredBlock<>(key, () -> factory.apply(properties.get().setId(key))));
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> factory) {
            return registerBlock(name, factory, BlockBehaviour.Properties::of);
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, Supplier<BlockBehaviour.Properties> properties) {
            return registerBlock(name, Block::new, properties);
        }
    }

    public static class Items extends DeferredRegister<Item> {
        Items(String modId) {
            super(Registries.ITEM, modId);
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> factory,
                                                            UnaryOperator<Item.Properties> properties) {
            ResourceKey<Item> key = keyOf(name);
            return add(new DeferredItem<>(key, () -> factory.apply(properties.apply(new Item.Properties().setId(key)))));
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> factory) {
            return registerItem(name, factory, UnaryOperator.identity());
        }

        public DeferredItem<Item> registerSimpleItem(String name) {
            return registerItem(name, Item::new);
        }

        public DeferredItem<Item> registerSimpleItem(String name, UnaryOperator<Item.Properties> properties) {
            return registerItem(name, Item::new, properties);
        }

        /** The item of a block, with the same name (and the block's translation key). */
        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredHolder<Block, ? extends Block> block) {
            return registerSimpleBlockItem(block, UnaryOperator.identity());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredHolder<Block, ? extends Block> block, UnaryOperator<Item.Properties> properties) {
            ResourceKey<Item> key = keyOf(block.getId().getPath());
            return add(new DeferredItem<>(key, () -> new BlockItem(block.get(),
                    properties.apply(new Item.Properties().setId(key).useBlockDescriptionPrefix()))));
        }
    }

    public static class DataComponents extends DeferredRegister<DataComponentType<?>> {
        DataComponents(String modId) {
            super(Registries.DATA_COMPONENT_TYPE, modId);
        }

        public <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(String name,
                                                                                                  UnaryOperator<DataComponentType.Builder<D>> builder) {
            return register(name, () -> builder.apply(DataComponentType.builder()).build());
        }
    }

    public static class Entities extends DeferredRegister<EntityType<?>> {
        Entities(String modId) {
            super(Registries.ENTITY_TYPE, modId);
        }

        public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name, EntityType.EntityFactory<E> factory,
                                                                                                MobCategory category, UnaryOperator<EntityType.Builder<E>> builder) {
            ResourceKey<EntityType<?>> key = keyOf(name);
            return add(new DeferredHolder<>(key, () -> builder.apply(EntityType.Builder.of(factory, category)).build(key)));
        }
    }
}
