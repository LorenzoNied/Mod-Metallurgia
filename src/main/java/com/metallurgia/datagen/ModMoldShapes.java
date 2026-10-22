package com.metallurgia.datagen;

import java.util.List;

import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.data.worldgen.BootstrapContext;

/**
 * The default mold shapes, written to data/metallurgia/metallurgia/mold_shape/&lt;id&gt;.json.
 * Clay cost by size: small parts 1, ingot/plate/tool heads/light weapons 2,
 * swords, polearms and the flanged mace 3, the largest weapons 4.
 */
public final class ModMoldShapes {
    public record Entry(String id, int clayCost, String english, String portuguese) {}

    // The order in this list is the order of the buttons in the shaping table.
    public static final List<Entry> SHAPES = List.of(
            new Entry("ingot", 2, "Ingot", "Lingote"),
            new Entry("nugget", 1, "Nugget", "Pepita"),
            new Entry("plate", 2, "Plate", "Placa"),
            new Entry("handle", 1, "Handle", "Cabo"),
            new Entry("guard", 1, "Guard", "Guarda"),
            new Entry("pickaxe_head", 2, "Pickaxe Head", "Cabeça de Picareta"),
            new Entry("axe_head", 2, "Axe Head", "Cabeça de Machado"),
            new Entry("shovel_head", 2, "Shovel Head", "Cabeça de Pá"),
            new Entry("hoe_head", 2, "Hoe Head", "Cabeça de Enxada"),
            new Entry("hammer_head", 2, "Smithing Hammer Head", "Cabeça de Martelo de Ferreiro"),
            new Entry("longsword_blade", 3, "Longsword Blade", "Lâmina de Espada Longa"),
            new Entry("katana_blade", 3, "Katana Blade", "Lâmina de Katana"),
            new Entry("rapier_blade", 3, "Rapier Blade", "Lâmina de Rapieira"),
            new Entry("greatsword_blade", 4, "Greatsword Blade", "Lâmina de Montante"),
            new Entry("dagger_blade", 2, "Dagger Blade", "Lâmina de Adaga"),
            new Entry("stiletto_blade", 2, "Stiletto Blade", "Lâmina de Punhal"),
            new Entry("throwing_knife_blade", 2, "Throwing Knife Blade", "Lâmina de Faca de Arremesso"),
            new Entry("spear_head", 3, "Spearhead", "Ponta de Lança"),
            new Entry("halberd_head", 3, "Halberd Head", "Cabeça de Alabarda"),
            new Entry("glaive_blade", 3, "Glaive Blade", "Lâmina de Glaive"),
            new Entry("flanged_mace_head", 3, "Flanged Mace Head", "Cabeça de Maça Flangeada"),
            new Entry("warhammer_head", 4, "Warhammer Head", "Cabeça de Martelo de Guerra"),
            new Entry("war_axe_head", 4, "War Axe Head", "Cabeça de Machado de Guerra")
    );

    public static void bootstrap(BootstrapContext<MoldShape> context) {
        for (int i = 0; i < SHAPES.size(); i++) {
            Entry shape = SHAPES.get(i);
            context.register(ModRegistries.shapeKey(shape.id()), new MoldShape(shape.clayCost(), (i + 1) * 10));
        }
    }

    private ModMoldShapes() {}
}
