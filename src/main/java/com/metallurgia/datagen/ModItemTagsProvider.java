package com.metallurgia.datagen;

import java.util.concurrent.CompletableFuture;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

/**
 * Item tags: forged tools, weapons and armor join the vanilla tags (pickaxes, swords, head_armor...)
 * so enchantments, repairs and other vanilla rules treat them like the vanilla items.
 */
public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Metallurgia.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (ForgedKind kind : ForgedKind.values()) {
            TagKey<Item> tag = switch (kind) {
                case PICKAXE, HAMMER -> ItemTags.PICKAXES;
                case AXE, WAR_AXE -> ItemTags.AXES;
                case SHOVEL -> ItemTags.SHOVELS;
                case HOE -> ItemTags.HOES;
                case HELMET -> ItemTags.HEAD_ARMOR;
                case CHESTPLATE -> ItemTags.CHEST_ARMOR;
                case LEGGINGS -> ItemTags.LEG_ARMOR;
                case BOOTS -> ItemTags.FOOT_ARMOR;
                case TONGS -> null;
                default -> ItemTags.SWORDS; // every other weapon takes sword enchantments (sharpness, looting...)
            };
            if (tag != null) tag(tag).add(ModItems.FORGED.get(kind).key());
        }
    }
}
