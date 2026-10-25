package com.metallurgia.datagen;

import java.util.List;

import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.data.worldgen.BootstrapContext;

/**
 * The default mold shapes, written to data/metallurgia/metallurgia/mold_shape/&lt;id&gt;.json.
 * Clay cost by size: small parts 1, ingot/plate/tool heads/light weapons 2,
 * swords, polearms and the flanged mace 3, the largest weapons 4.
 * Metal amount: tools follow vanilla ingot costs, weapons the table in CLAUDE.md (90 mB per ingot).
 */
public final class ModMoldShapes {
    public record Entry(String id, int clayCost, int amount, String english, String portuguese) {}

    // The order in this list is the order of the buttons in the shaping table.
    public static final List<Entry> SHAPES = List.of(
            new Entry("ingot", 2, 90, "Ingot", "Lingote"),
                        new Entry("nugget", 1, 10, "Nugget", "Pepita"),
            new Entry("block", 4, 810, "Block", "Bloco"),
            new Entry("plate", 2, 180, "Plate", "Placa"),
            new Entry("handle", 1, 45, "Handle", "Cabo"),
            new Entry("guard", 1, 90, "Guard", "Guarda"),
            new Entry("pickaxe_head", 2, 270, "Pickaxe Head", "Cabeça de Picareta"),
            new Entry("axe_head", 2, 270, "Axe Head", "Cabeça de Machado"),
            new Entry("shovel_head", 2, 90, "Shovel Head", "Cabeça de Pá"),
            new Entry("hoe_head", 2, 180, "Hoe Head", "Cabeça de Enxada"),
            new Entry("hammer_head", 2, 450, "Smithing Hammer Head", "Cabeça de Martelo de Ferreiro"),
            new Entry("longsword_blade", 3, 270, "Longsword Blade", "Lâmina de Espada Longa"),
            new Entry("katana_blade", 3, 180, "Katana Blade", "Lâmina de Katana"),
            new Entry("rapier_blade", 3, 180, "Rapier Blade", "Lâmina de Rapieira"),
            new Entry("greatsword_blade", 4, 450, "Greatsword Blade", "Lâmina de Montante"),
            new Entry("dagger_blade", 2, 90, "Dagger Blade", "Lâmina de Adaga"),
            new Entry("stiletto_blade", 2, 90, "Stiletto Blade", "Lâmina de Punhal"),
            new Entry("throwing_knife_blade", 2, 90, "Throwing Knife Blade", "Lâmina de Faca de Arremesso"),
            new Entry("spear_head", 3, 180, "Pike Head", "Ponta de Pique"),
            new Entry("halberd_head", 3, 360, "Halberd Head", "Cabeça de Alabarda"),
            new Entry("glaive_blade", 3, 270, "Glaive Blade", "Lâmina de Glaive"),
            new Entry("flanged_mace_head", 3, 270, "Flanged Mace Head", "Cabeça de Maça Flangeada"),
            new Entry("warhammer_head", 4, 450, "Warhammer Head", "Cabeça de Martelo de Guerra"),
            new Entry("war_axe_head", 4, 360, "War Axe Head", "Cabeça de Machado de Guerra"),
                        new Entry("arrowhead", 1, 20, "Arrowhead", "Ponta de Flecha"),
            // Fantasy weapons.
            new Entry("scythe_blade", 3, 270, "Scythe Blade", "Lâmina de Foice"),
            new Entry("trident_head", 3, 270, "Trident Head", "Ponta de Tridente"),
            new Entry("flail_head", 3, 270, "Flail Head", "Bola de Mangual"),
            new Entry("chakram", 2, 180, "Chakram", "Chakram"),
            new Entry("claw_blades", 2, 90, "Claw Blades", "Lâminas de Garra"),
            new Entry("lance_head", 3, 270, "Lance Head", "Ponta de Lança"),
            new Entry("double_blade", 3, 360, "Double Blade", "Lâmina Dupla"),
            new Entry("bow_limb", 2, 90, "Bow Limb", "Braço de Arco"),
            // Heavy throwing weapons.
            new Entry("anchor_head", 4, 540, "Anchor", "Âncora"),
            new Entry("thunder_hammer_head", 4, 450, "Thunder Hammer Head", "Cabeça de Martelo de Trovão"),
            new Entry("throwing_axe_head", 3, 270, "Throwing Axe Head", "Cabeça de Machado de Arremesso"),
            new Entry("accessory_core", 2, 180, "Accessory Core", "Núcleo de Acessório"),
            // Drawn at the drawplate (not molds): 1 ingot = 4 wires, 1 wire = 2 rings.
            new Entry("wire", 1, 22, "Wire", "Arame"),
            new Entry("rings", 1, 11, "Mail Rings", "Anéis de Malha"),
            // Decorative metalwork (assembled into bars, chains, lanterns and gates of the same metal).
            new Entry("bars", 2, 90, "Bars", "Grade"),
            new Entry("chain_link", 1, 30, "Chain Link", "Elo de Corrente"),
            new Entry("lantern_frame", 2, 90, "Lantern Frame", "Armação de Lanterna"),
            new Entry("gate", 3, 180, "Gate", "Portão")
    );

    /** Shapes made at the drawplate instead of in a mold. */
    public static final java.util.Set<String> DRAWN = java.util.Set.of("wire", "rings");

    public static void bootstrap(BootstrapContext<MoldShape> context) {
        for (int i = 0; i < SHAPES.size(); i++) {
            Entry shape = SHAPES.get(i);
            context.register(ModRegistries.shapeKey(shape.id()), new MoldShape(shape.clayCost(), shape.amount(), (i + 1) * 10, DRAWN.contains(shape.id())));
        }
    }

    private ModMoldShapes() {}
}
