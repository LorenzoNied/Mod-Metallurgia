package com.metallurgia.datagen;

import java.util.ArrayList;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;

/** Horse armor inventory icons have the same material identities as the worn textures. */
final class HorseArmorModels {
    private static ItemModel.Unbaked appearance(Metal metal) {
        var icon = ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia", "item/horse_v48/" + metal.id()));
        if (metal.isGem() || metal.id().endsWith("_crystal")) return icon;
        Metal base = switch (metal) {
            case ASTRAL_CRYSTAL -> Metal.ETHEREAL_CRYSTAL;
            case ANIMIC_CRYSTAL -> Metal.BLOOD_CRYSTAL;
            case PRISMATIC_CRYSTAL -> Metal.SOLAR_CRYSTAL;
            case ASCENDITE -> Metal.RESOLVITE;
            case VALORITE -> Metal.COURAGITE;
            case CATACLYSMITE -> Metal.VAPORITE;
            case INFERNITE -> Metal.ECLIPSITE;
            default -> metal;
        };
        var held = ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia", "item/voxel_v4/" + base.id() + "/horse_armor"));
        return ItemModelUtils.select(new DisplayContext(), held, ItemModelUtils.when(ItemDisplayContext.GUI, icon));
    }

    static ItemModel.Unbaked create() {
        var cases = new ArrayList<SelectItemModel.SwitchCase<Metal>>();
        for (Metal metal : Metal.values()) {
            if ((metal.hasFluid() || metal.isGem()) && !metal.isNether() && !metal.isEnd() && AuthoredArt.armor(metal)) cases.add(ItemModelUtils.when(metal, appearance(metal)));
        }
        return ItemModelUtils.select(new ComponentContents<>(ModDataComponents.CAST_METAL.get()), appearance(Metal.IRON), cases);
    }

    private HorseArmorModels() { }
}
