package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.metallurgia.client.property.TongsHeldCrucible;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.metal.Metal;

import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

/** Same jaw/cup composites as the authored tool generator; no gameplay changes. */
final class HeldTongsModels {
    static ItemModel.Unbaked appearance(Metal material) {
        var entries=new ArrayList<RangeSelectItemModel.Entry>();
        int code=1;
        for (CrucibleSize size:CrucibleSize.values()) for (String kind:new String[]{"ceramic","refractory"}) {
            var jaws=ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia","item/weapons/"+material.id()+"/tongs_"+size.id));
            var cup=ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia","item/tool_accessories/tongs_"+size.id+"_"+kind));
            entries.add(ItemModelUtils.override(ItemModelUtils.composite(jaws,cup),code++));
        }
        var empty=ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia","item/weapons/"+material.id()+"/tongs"));
        return ItemModelUtils.rangeSelect(new TongsHeldCrucible(),empty,entries.toArray(RangeSelectItemModel.Entry[]::new));
    }

    /** Held-crucible icon models already written in each datagen run (keyed by its model output; forged and basic tongs share them). */
    private static final Map<Object, Set<Identifier>> WRITTEN = new WeakHashMap<>();

    /**
     * Inventory picture (ModWeaponModels.flatInGui): the flat tongs, or the tongs gripping the crucible they hold
     * (textures/item/forged/held/tongs_<size>_<kind>_tongs.png in the metal color, _crucible.png as it is).
     */
    static ItemModel.Unbaked flat(ItemModel.Unbaked empty, ItemModelGenerators itemModels,
                                  ItemTintSource metalTint) {
        var entries = new ArrayList<RangeSelectItemModel.Entry>();
        int code = 1;
        for (CrucibleSize size : CrucibleSize.values()) for (String kind : new String[]{"ceramic", "refractory"}) {
            String name = "item/forged/held/tongs_" + size.id + "_" + kind;
            Identifier icon = Identifier.fromNamespaceAndPath("metallurgia", name + "_icon");
            if (WRITTEN.computeIfAbsent(itemModels.modelOutput, output -> new HashSet<>()).add(icon))ModelTemplates.TWO_LAYERED_ITEM.create(icon,
                    TextureMapping.layered(
                            new Material(Identifier.fromNamespaceAndPath("metallurgia", name + "_tongs")),
                            new Material(Identifier.fromNamespaceAndPath("metallurgia", name + "_crucible"))),
                    itemModels.modelOutput);
            entries.add(ItemModelUtils.override(ItemModelUtils.tintedModel(icon, metalTint, ItemModelUtils.constantTint(0xFFFFFF)), code++));
        }
        return ItemModelUtils.rangeSelect(new TongsHeldCrucible(), empty, entries.toArray(RangeSelectItemModel.Entry[]::new));
    }

    private HeldTongsModels() {}
}
