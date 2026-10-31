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
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.registries.Registries;

/**
 * Item tags: forged tools, weapons and armor join the vanilla tags (pickaxes, swords, head_armor...)
 * so enchantments, repairs and other vanilla rules treat them like the vanilla items.
 */
public class ModItemTagsProvider extends FabricTagsProvider<Item> {
    public ModItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.ITEM, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for(var effect:com.metallurgia.accessory.AccessoryEffect.values())if(effect.isDyeableCosmetic())builder(ItemTags.CAULDRON_CAN_REMOVE_DYE).add(ModItems.ACCESSORIES.get(effect).key());
        for (ForgedKind kind : ForgedKind.values()) {
            TagKey<Item> tag = switch (kind) {
                case PICKAXE, HAMMER -> ItemTags.PICKAXES;
                case AXE, WAR_AXE -> ItemTags.AXES;
                case SHOVEL -> ItemTags.SHOVELS;
                case HOE -> ItemTags.HOES;
                                case HELMET, MAIL_COIF, CROWN, HALO, HORNS -> ItemTags.HEAD_ARMOR;
                                case CHESTPLATE, MAIL_SHIRT, WINGS -> ItemTags.CHEST_ARMOR;
                case LEGGINGS, MAIL_LEGGINGS -> ItemTags.LEG_ARMOR;
                case BOOTS, MAIL_BOOTS -> ItemTags.FOOT_ARMOR;
                                                case TONGS, SHIELD, HORSE_ARMOR, HORSESHOES, SCEPTER -> null;
                case FORGED_TRIDENT -> ItemTags.TRIDENT_ENCHANTABLE;
                default -> ItemTags.SWORDS; // every other weapon takes sword enchantments (sharpness, looting...)
            };
            if (tag != null) builder(tag).add(ModItems.FORGED.get(kind).key());
        }
        builder(ItemTags.ARROWS).add(ModItems.FORGED_ARROW.key()); // bows and crossbows shoot them
        builder(ItemTags.BOW_ENCHANTABLE).add(ModItems.FORGED_BOW.key());
        builder(ItemTags.CROSSBOW_ENCHANTABLE).add(ModItems.FORGED_CROSSBOW.key());
        builder(ItemTags.DURABILITY_ENCHANTABLE).add(ModItems.FORGED_BOW.key(), ModItems.FORGED_CROSSBOW.key());
    }
}
