package com.metallurgia.datagen;

import java.util.ArrayList;
import com.metallurgia.client.ForgedVisualCycle;
import com.metallurgia.client.ForgedBowDraw;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.numeric.UseDuration;
import net.minecraft.client.renderer.item.properties.numeric.CrossbowPull;
import net.minecraft.client.renderer.item.properties.select.Charge;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CrossbowItem;

/** Native model dispatch for every weapon material; survives a full datagen run. */
final class ModWeaponModels {
    private static ItemModel.Unbaked plain(Metal material, String kind) {
        return ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia", "item/weapons/" + material.id() + "/" + kind));
    }

    private static ItemModel.Unbaked appearance(Metal material, String kind) {
        if (kind.equals("bow") || kind.equals("crossbow")) {
            boolean bow = kind.equals("bow");
            var pulling = bow
                    ? ItemModelUtils.rangeSelect(new ForgedBowDraw(), plain(material, kind + "_pulling_0"),
                        ItemModelUtils.override(plain(material, kind + "_pulling_1"), 1F/7),
                        ItemModelUtils.override(plain(material, kind + "_pulling_2"), 2F/7),
                        ItemModelUtils.override(plain(material, kind + "_pulling_3"), 3F/7),
                        ItemModelUtils.override(plain(material, kind + "_pulling_4"), 4F/7),
                        ItemModelUtils.override(plain(material, kind + "_pulling_5"), 5F/7),
                        ItemModelUtils.override(plain(material, kind + "_pulling_6"), 6F/7),
                        ItemModelUtils.override(plain(material, kind + "_pulling_7"), 1F))
                    : ItemModelUtils.rangeSelect(new CrossbowPull(), plain(material, kind + "_pulling_0"),
                        ItemModelUtils.override(plain(material, kind + "_pulling_1"), .58F),
                        ItemModelUtils.override(plain(material, kind + "_pulling_2"), 1F));
            var using = ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), pulling, plain(material, kind));
            return bow ? using : ItemModelUtils.select(new Charge(), using,
                    ItemModelUtils.when(CrossbowItem.ChargeType.ARROW, plain(material, "crossbow_arrow")),
                    ItemModelUtils.when(CrossbowItem.ChargeType.ROCKET, plain(material, "crossbow_firework")));
        }
        if (material.id().endsWith("_crystal") && !kind.equals("arrow")) {
            return ItemModelUtils.rangeSelect(new ForgedVisualCycle(), plain(material, kind),
                    ItemModelUtils.override(plain(material, kind + "_phase0"), 0F),
                    ItemModelUtils.override(plain(material, kind + "_phase1"), 4F),
                    ItemModelUtils.override(plain(material, kind + "_phase2"), 8F),
                    ItemModelUtils.override(plain(material, kind + "_phase3"), 12F));
        }
        return plain(material, kind);
    }

    static ItemModel.Unbaked create(String kind) {
        var cases = new ArrayList<SelectItemModel.SwitchCase<Metal>>();
        for (Metal material : Metal.values()) {
            if (!material.hasFluid() && !material.isGem()) continue;
            if (kind.equals("scepter") && !material.isLegendary()) continue;
            cases.add(ItemModelUtils.when(material, appearance(material, kind)));
        }
        return ItemModelUtils.select(new ComponentContents<>(ModDataComponents.CAST_METAL.get()),
                appearance(kind.equals("scepter") ? Metal.IGNITE : Metal.IRON, kind), cases);
    }
}
