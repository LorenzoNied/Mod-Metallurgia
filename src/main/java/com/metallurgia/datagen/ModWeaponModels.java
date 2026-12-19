package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.metallurgia.client.property.ForgedBowDraw;
import com.metallurgia.client.property.ForgedVisualCycle;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.item.ArrowAppearance;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.numeric.CrossbowPull;
import net.minecraft.client.renderer.item.properties.select.Charge;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;

/** Native model dispatch for every weapon material; survives a full datagen run. */
final class ModWeaponModels {
    private static ItemModel.Unbaked plain(Metal material, String kind) {
        return ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia", "item/weapons/" + material.id() + "/" + kind));
    }

    private static ItemModel.Unbaked appearance(Metal material, String kind) {
        // Fusion weapons have authored visuals; their unchanged tools retain the iron fallback.
        if (Set.of("pickaxe", "shovel", "hoe", "axe", "smith_hammer", "tongs").contains(kind)
                && Fusions.isFusion(material)) {
            return appearance(Metal.IRON, kind);
        }
        if ((kind.equals("bow") || kind.equals("crossbow") || kind.equals("arrow") || (kind.equals("cleaver") || Set.of("pickaxe","shovel","hoe","axe","smith_hammer","tongs").contains(kind))) && !ArrowAppearance.hasModel(material)) {
            return appearance(Metal.IRON, kind);
        }
        if (kind.equals("tongs")) return HeldTongsModels.appearance(material);
        if (kind.equals("shield")) {
            return ItemModelUtils.conditional(ItemModelUtils.isUsingItem(),
                    plain(material, "shield_blocking"), plain(material, "shield"));
        }
        if (kind.equals("bow") || kind.equals("crossbow")) {
            boolean bow = kind.equals("bow");
            var pulling = bow
                    ? ItemModelUtils.rangeSelect(new ForgedBowDraw(), BowAmmunitionModels.loaded(material, 0),
                        ItemModelUtils.override(BowAmmunitionModels.loaded(material, 1), 1F/7),
                        ItemModelUtils.override(BowAmmunitionModels.loaded(material, 2), 2F/7),
                        ItemModelUtils.override(BowAmmunitionModels.loaded(material, 3), 3F/7),
                        ItemModelUtils.override(BowAmmunitionModels.loaded(material, 4), 4F/7),
                        ItemModelUtils.override(BowAmmunitionModels.loaded(material, 5), 5F/7),
                        ItemModelUtils.override(BowAmmunitionModels.loaded(material, 6), 6F/7),
                        ItemModelUtils.override(BowAmmunitionModels.loaded(material, 7), 1F))
                    : ItemModelUtils.rangeSelect(new CrossbowPull(), plain(material, kind + "_pulling_0"),
                        ItemModelUtils.override(plain(material, kind + "_pulling_1"), .58F),
                        ItemModelUtils.override(plain(material, kind + "_pulling_2"), 1F));
            var using = ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), pulling, plain(material, kind));
            return bow ? using : ItemModelUtils.select(new Charge(), using,
                    ItemModelUtils.when(CrossbowItem.ChargeType.ARROW, CrossbowAmmunitionModels.loaded(material)),
                    ItemModelUtils.when(CrossbowItem.ChargeType.ROCKET, plain(material, "crossbow_firework")));
        }
        if (kind.equals("trident")) {
            ItemModel.Unbaked resting = material.id().endsWith("_crystal")
                    ? ItemModelUtils.rangeSelect(new ForgedVisualCycle(), plain(material, kind),
                        ItemModelUtils.override(plain(material, kind + "_phase0"), 0F),
                        ItemModelUtils.override(plain(material, kind + "_phase1"), 4F),
                        ItemModelUtils.override(plain(material, kind + "_phase2"), 8F),
                        ItemModelUtils.override(plain(material, kind + "_phase3"), 12F))
                    : plain(material, kind);
            return ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), plain(material, "trident_throwing"), resting);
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
            if (!material.hasFluid() && !material.isGem() || !AuthoredArt.weapons(material)) continue;
            if (kind.equals("scepter") && !material.isLegendary()) continue;
            cases.add(ItemModelUtils.when(material, appearance(material, kind)));
        }
        return ItemModelUtils.select(new ComponentContents<>(ModDataComponents.CAST_METAL.get()),
                appearance(kind.equals("scepter") ? Metal.IGNITE : Metal.IRON, kind), cases);
    }

    /** Drawn in one picture, all of it metal (no separate handle and head: textures/item/forged/<kind>.png). */
    private static final Set<String> ONE_PICTURE = Set.of("double_blade", "cleaver", "scythe", "lance", "trident", "tongs",
            "helmet", "boots", "mail_coif", "mail_boots", "samurai_helmet", "halo");
    /** Icon models already written in each datagen run (keyed by its model output): the basic copper hammer and tongs share them with the forged ones. */
    private static final Map<Object, Set<Identifier>> WRITTEN = new WeakHashMap<>();

    /**
     * Inventory and hotbar show the flat picture (handle as is, metal part in the metal color); in the hand, on the ground
     * and on a stand the 3D mesh stays. The meshes have up to ~9500 faces each, and a screen full of them drew them all.
     */
    static ItemModel.Unbaked flatInGui(String kind, ItemModel.Unbaked model, ItemModelGenerators itemModels, ItemTintSource metalTint) {
        return inGui(model, flatIcon(kind, itemModels, metalTint));
    }

    /** The model, with this flat picture in the inventory and hotbar instead (for items whose picture has its own states). */
    static ItemModel.Unbaked inGui(ItemModel.Unbaked model, ItemModel.Unbaked flat) {
        return ItemModelUtils.select(new DisplayContext(), model, ItemModelUtils.when(List.of(ItemDisplayContext.GUI), flat));
    }

    /** Each metal's own picture of the weapon or tool (textures/item/icons/<metal>/<kind>.png); a metal without one shows the fallback. */
    static ItemModel.Unbaked metalIcons(String kind, ItemModel.Unbaked fallback, ItemModelGenerators itemModels) {
        var cases = new ArrayList<SelectItemModel.SwitchCase<Metal>>();
        for (Metal metal : Metal.values()) {
            if (!AuthoredArt.icon(metal, kind)) continue;
            Identifier icon = Identifier.fromNamespaceAndPath("metallurgia", "item/icons/" + metal.id() + "/" + kind);
            ModelTemplates.FLAT_ITEM.create(icon, TextureMapping.layer0(new Material(icon)), itemModels.modelOutput);
            cases.add(ItemModelUtils.when(metal, ItemModelUtils.plainModel(icon)));
        }
        return ItemModelUtils.select(new ComponentContents<>(ModDataComponents.CAST_METAL.get()), fallback, cases);
    }

    /** item/forged/<kind>_icon: <kind>.png in the metal color, or <kind>_handle.png as it is under <kind>_head.png in the metal color. */
    static ItemModel.Unbaked flatIcon(String kind, ItemModelGenerators itemModels, ItemTintSource metalTint) {
        Identifier icon = Identifier.fromNamespaceAndPath("metallurgia", "item/forged/" + kind + "_icon");
        String picture = "item/forged/" + kind;
        boolean write = WRITTEN.computeIfAbsent(itemModels.modelOutput, output -> new HashSet<>()).add(icon);
        if (ONE_PICTURE.contains(kind)) {
            if (write) ModelTemplates.FLAT_ITEM.create(icon, TextureMapping.layer0(new Material(Identifier.fromNamespaceAndPath("metallurgia", picture))), itemModels.modelOutput);
            return ItemModelUtils.tintedModel(icon, metalTint);
        }
        if (write) ModelTemplates.TWO_LAYERED_ITEM.create(icon, TextureMapping.layered(
                new Material(Identifier.fromNamespaceAndPath("metallurgia", picture + "_handle")),
                new Material(Identifier.fromNamespaceAndPath("metallurgia", picture + "_head"))), itemModels.modelOutput);
        return ItemModelUtils.tintedModel(icon, ItemModelUtils.constantTint(0xFFFFFF), metalTint);
    }
}
