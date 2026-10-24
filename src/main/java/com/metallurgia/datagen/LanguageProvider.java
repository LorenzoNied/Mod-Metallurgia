package com.metallurgia.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Writes a lang file (assets/metallurgia/lang/&lt;locale&gt;.json) with the add / addBlock / addItem
 * helpers the mod's translations were written with. Duplicate keys are ignored (first one wins).
 */
public abstract class LanguageProvider extends FabricLanguageProvider {
    private TranslationBuilder builder;
    private final java.util.Set<String> keys = new java.util.HashSet<>();

    protected LanguageProvider(FabricPackOutput output, String locale, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, locale, registries);
    }

    protected abstract void addTranslations();

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
        this.builder = builder;
        keys.clear();
        addTranslations();
    }

    protected void add(String key, String value) {
        if (keys.add(key)) builder.add(key, value);
    }

    protected void addBlock(Supplier<? extends Block> block, String name) {
        add(block.get().getDescriptionId(), name);
    }

    protected void addItem(Supplier<? extends Item> item, String name) {
        add(item.get().getDescriptionId(), name);
    }

    protected void addEntityType(Supplier<? extends EntityType<?>> entity, String name) {
        add(entity.get().getDescriptionId(), name);
    }
}
