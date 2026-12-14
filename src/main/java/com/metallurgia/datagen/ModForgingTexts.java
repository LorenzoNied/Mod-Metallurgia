package com.metallurgia.datagen;

import java.util.Map;
import java.util.function.BiConsumer;

import com.metallurgia.forging.ForgedKind;

/** Names and messages of phases 9 to 12 (forging, assembly, weapons, armor), in Portuguese and English. */
public final class ModForgingTexts {
    // kind -> {Portuguese with %s = metal, English with %s = metal, Portuguese base name, English base name}
    private static final Map<ForgedKind, String[]> NAMES = Map.ofEntries(
            Map.entry(ForgedKind.PICKAXE, new String[]{"Picareta de %s", "%s Pickaxe", "Picareta Forjada", "Forged Pickaxe"}),
            Map.entry(ForgedKind.AXE, new String[]{"Machado de %s", "%s Axe", "Machado Forjado", "Forged Axe"}),
            Map.entry(ForgedKind.SHOVEL, new String[]{"Pá de %s", "%s Shovel", "Pá Forjada", "Forged Shovel"}),
            Map.entry(ForgedKind.HOE, new String[]{"Enxada de %s", "%s Hoe", "Enxada Forjada", "Forged Hoe"}),
            Map.entry(ForgedKind.HAMMER, new String[]{"Martelo de Ferreiro de %s", "%s Smith's Hammer", "Martelo de Ferreiro Forjado", "Forged Smith's Hammer"}),
            Map.entry(ForgedKind.TONGS, new String[]{"Tenaz de %s", "%s Tongs", "Tenaz Forjada", "Forged Tongs"}),
            Map.entry(ForgedKind.LONGSWORD, new String[]{"Espada Longa de %s", "%s Longsword", "Espada Longa", "Longsword"}),
            Map.entry(ForgedKind.KATANA, new String[]{"Katana de %s", "%s Katana", "Katana", "Katana"}),
            Map.entry(ForgedKind.RAPIER, new String[]{"Rapieira de %s", "%s Rapier", "Rapieira", "Rapier"}),
            Map.entry(ForgedKind.GREATSWORD, new String[]{"Montante de %s", "%s Greatsword", "Montante", "Greatsword"}),
            Map.entry(ForgedKind.DAGGER, new String[]{"Adaga de %s", "%s Dagger", "Adaga", "Dagger"}),
            Map.entry(ForgedKind.STILETTO, new String[]{"Punhal de %s", "%s Stiletto", "Punhal", "Stiletto"}),
            Map.entry(ForgedKind.PIKE, new String[]{"Pique de %s", "%s Pike", "Pique", "Pike"}),
            Map.entry(ForgedKind.HALBERD, new String[]{"Alabarda de %s", "%s Halberd", "Alabarda", "Halberd"}),
            Map.entry(ForgedKind.GLAIVE, new String[]{"Glaive de %s", "%s Glaive", "Glaive", "Glaive"}),
            Map.entry(ForgedKind.FLANGED_MACE, new String[]{"Maça Flangeada de %s", "%s Flanged Mace", "Maça Flangeada", "Flanged Mace"}),
            Map.entry(ForgedKind.WARHAMMER, new String[]{"Martelo de Guerra de %s", "%s Warhammer", "Martelo de Guerra", "Warhammer"}),
            Map.entry(ForgedKind.WAR_AXE, new String[]{"Machado de Guerra de %s", "%s War Axe", "Machado de Guerra", "War Axe"}),
            Map.entry(ForgedKind.CLEAVER, new String[]{"Cutelo de %s", "%s Cleaver", "Cutelo", "Cleaver"}),
            Map.entry(ForgedKind.SAMURAI_HELMET, new String[]{"Capacete Samurai de %s", "%s Samurai Helmet", "Capacete Samurai", "Samurai Helmet"}),
            Map.entry(ForgedKind.SAMURAI_MASK, new String[]{"Máscara Oni de %s", "%s Oni Mask", "Máscara Oni", "Oni Mask"}),
            Map.entry(ForgedKind.SAMURAI_HELMET_MASK, new String[]{"Capacete Samurai com Máscara de %s", "%s Masked Samurai Helmet", "Capacete Samurai com Máscara", "Masked Samurai Helmet"}),
            Map.entry(ForgedKind.HELMET, new String[]{"Capacete de %s", "%s Helmet", "Capacete Forjado", "Forged Helmet"}),
            Map.entry(ForgedKind.CHESTPLATE, new String[]{"Peitoral de %s", "%s Chestplate", "Peitoral Forjado", "Forged Chestplate"}),
            Map.entry(ForgedKind.LEGGINGS, new String[]{"Calças de %s", "%s Leggings", "Calças Forjadas", "Forged Leggings"}),
            Map.entry(ForgedKind.BOOTS, new String[]{"Botas de %s", "%s Boots", "Botas Forjadas", "Forged Boots"}),
            Map.entry(ForgedKind.SHIELD, new String[]{"Escudo de %s", "%s Shield", "Escudo Forjado", "Forged Shield"}),
            Map.entry(ForgedKind.HORSE_ARMOR, new String[]{"Armadura de Cavalo de %s", "%s Horse Armor", "Armadura de Cavalo Forjada", "Forged Horse Armor"}),
            Map.entry(ForgedKind.HORSESHOES, new String[]{"Ferraduras de %s", "%s Horseshoes", "Ferraduras Forjadas", "Forged Horseshoes"}),
            Map.entry(ForgedKind.MAIL_COIF, new String[]{"Coifa de Malha de %s", "%s Mail Coif", "Coifa de Malha", "Mail Coif"}),
            Map.entry(ForgedKind.MAIL_SHIRT, new String[]{"Camisa de Malha de %s", "%s Mail Shirt", "Camisa de Malha", "Mail Shirt"}),
            Map.entry(ForgedKind.MAIL_LEGGINGS, new String[]{"Calças de Malha de %s", "%s Mail Leggings", "Calças de Malha", "Mail Leggings"}),
                        Map.entry(ForgedKind.MAIL_BOOTS, new String[]{"Botas de Malha de %s", "%s Mail Boots", "Botas de Malha", "Mail Boots"}),
            Map.entry(ForgedKind.CROWN, new String[]{"Coroa de %s", "%s Crown", "Coroa Forjada", "Forged Crown"}),
            Map.entry(ForgedKind.HALO, new String[]{"Auréola de %s", "%s Halo", "Auréola Forjada", "Forged Halo"}),
            Map.entry(ForgedKind.HORNS, new String[]{"Chifres de %s", "%s Horns", "Chifres Forjados", "Forged Horns"}),
                        Map.entry(ForgedKind.SCEPTER, new String[]{"Cetro de %s", "%s Scepter", "Cetro Forjado", "Forged Scepter"}),
            Map.entry(ForgedKind.SCYTHE, new String[]{"Foice de %s", "%s Scythe", "Foice", "Scythe"}),
            Map.entry(ForgedKind.FORGED_TRIDENT, new String[]{"Tridente de %s", "%s Trident", "Tridente Forjado", "Forged Trident"}),
            Map.entry(ForgedKind.LANCE, new String[]{"Lança de Cavaleiro de %s", "%s Lance", "Lança de Cavaleiro", "Lance"}),
            Map.entry(ForgedKind.DOUBLE_BLADE, new String[]{"Lâmina Dupla de %s", "%s Double Blade", "Lâmina Dupla", "Double Blade"})
    );

    public static void add(BiConsumer<String, String> add, boolean pt) {
        for (ForgedKind kind : ForgedKind.values()) {
            String[] n = NAMES.get(kind);
            String key = "item.metallurgia." + kind.itemId();
            add.accept(key, pt ? n[2] : n[3]);
            add.accept(key + ".named", pt ? n[0] : n[1]);
        }
        add.accept("item.metallurgia.smith_hammer", pt ? "Martelo de Ferreiro" : "Smith's Hammer");
        add.accept("block.metallurgia.forging_anvil", pt ? "Bigorna de Forja" : "Forging Anvil");
        add.accept("block.metallurgia.smithing_bench", pt ? "Bancada de Armas e Ferramentas" : "Weapon and Tool Bench");
        add.accept("container.metallurgia.forging", pt ? "Martelando" : "Hammering");
        add.accept("container.metallurgia.smithing_bench", pt ? "Bancada de Armas e Ferramentas" : "Weapon and Tool Bench");
        add.accept("block.metallurgia.armor_bench", pt ? "Bancada de Armadura" : "Armor Bench");
        add.accept("container.metallurgia.armor_bench", pt ? "Bancada de Armadura" : "Armor Bench");
        add.accept("metallurgia.bench.other_station", pt ? "Essas peças se montam na %s." : "These parts are put together at the %s.");
        add.accept("gui.metallurgia.bench.rivets", pt ? "Clique nos círculos para rebitar (%s/%s)" : "Click the circles to rivet (%s/%s)");
        add.accept("gui.metallurgia.bench.rings", pt ? "Clique nos círculos para ligar os anéis (%s/%s)" : "Click the circles to link the rings (%s/%s)");
        add.accept("gui.metallurgia.bench.rivet.0", pt ? "Apagou!" : "Too late!");
        add.accept("gui.metallurgia.bench.fit", pt ? "Clique na peça e depois no contorno dela: cabo, guarda e por fim a lâmina" : "Click a part, then its outline: grip, guard and the blade last");
        add.accept("gui.metallurgia.bench.fit_main", pt ? "Clique na peça e depois no contorno dela: a principal primeiro" : "Click a part, then its outline: the main one first");
        add.accept("gui.metallurgia.bench.wrong_order", pt ? "Ordem errada!" : "Wrong order!");
        add.accept("gui.metallurgia.bench.tension", pt ? "Clique nos círculos para esticar a corda (%s/%s)" : "Click the circles to tension the string (%s/%s)");
        add.accept("gui.metallurgia.leave", pt ? "Esc ou Shift: sair" : "Esc or Shift: leave");
        add.accept("container.metallurgia.archery_bench", pt ? "Bancada de Arquearia" : "Archery Bench");
        add.accept("gui.metallurgia.sharpen.tip", pt ? "Ponta" : "Tip");
        add.accept("gui.metallurgia.bench.pins", pt ? "Clique nos círculos para cravar os pinos (%s/%s)" : "Click the circles to drive the pins (%s/%s)");
        add.accept("gui.metallurgia.bench.fit_score", pt ? "Encaixe: %s%%" : "Fit: %s%%");
        add.accept("gui.metallurgia.bench.pin.0", pt ? "Torto!" : "Crooked!");
        add.accept("gui.metallurgia.bench.pin.1", pt ? "Firme" : "Firm");
        add.accept("gui.metallurgia.bench.pin.2", pt ? "Perfeito!" : "Perfect!");

        add.accept("quality.metallurgia.rustic", pt ? "Rústica" : "Rustic");
        add.accept("quality.metallurgia.common", pt ? "Comum" : "Common");
        add.accept("quality.metallurgia.good", pt ? "Boa" : "Good");
        add.accept("quality.metallurgia.excellent", pt ? "Excelente" : "Excellent");
        add.accept("quality.metallurgia.masterwork", pt ? "Obra-prima" : "Masterwork");
        add.accept("tooltip.metallurgia.quality", pt ? "Qualidade: %s (pureza %s%%)" : "Quality: %s (purity %s%%)");
        add.accept("tooltip.metallurgia.quenched", pt ? "Temperado" : "Quenched");
        add.accept("tooltip.metallurgia.streak", pt ? "Sequência perfeita: %s golpes (+%s%%)" : "Perfect streak: %s strikes (+%s%%)");
        add.accept("tooltip.metallurgia.masterwork", pt ? "★ Obra-prima: +1 de dano, +2 de mineração, +1 de armadura" : "★ Masterwork: +1 damage, +2 mining speed, +1 armor");
        add.accept("tooltip.metallurgia.hammer", pt ? "Bigorna: zona +%s%%, marcador -%s%%, perfeito +%s de pureza" : "Anvil: zone +%s%%, marker -%s%%, perfect +%s purity");
        add.accept("gui.metallurgia.forging.streak", pt ? "Sequência x%s!" : "Streak x%s!");
        add.accept("container.metallurgia.metalworking", pt ? "Bancada de Metalurgia" : "Metalworking Table");

        add.accept("metallurgia.anvil.empty", pt ? "Coloque uma peça fundida na bigorna primeiro." : "Put a cast piece on the anvil first.");
        add.accept("metallurgia.anvil.too_cold", pt ? "A peça esfriou demais: reaqueça na forja." : "The piece is too cold: reheat it in the forge.");
        add.accept("metallurgia.anvil.needs_quench", pt ? "Peça recém-fundida: esfrie na água e reaqueça antes de bater." : "A fresh cast: cool it in water and reheat it before beating it.");
        add.accept("metallurgia.anvil.forged", pt ? "Impurezas removidas! A peça está forjada." : "Impurities beaten out! The piece is forged.");
        add.accept("metallurgia.anvil.cracked", pt ? "A peça trincou! (%s/%s)" : "The piece cracked! (%s/%s)");
        add.accept("metallurgia.anvil.broke", pt ? "A peça quebrou! Sobrou um pouco de metal para refundir." : "The piece broke! A little metal is left to melt again.");
        add.accept("gui.metallurgia.forging.impurities", pt ? "Impurezas: faltam %s golpes" : "Impurities: %s strikes to go");
        add.accept("gui.metallurgia.forging.forged", pt ? "Forjada! Pronta para montar" : "Forged! Ready to assemble");
        add.accept("metallurgia.fusion.only", pt ? "%s só faz armadura, cetro, escudo e: %s. Essa peça não serve para ela."
                : "%s only makes armor, a scepter, a shield and: %s. This piece is not one of them.");
        add.accept("metallurgia.bench.rough", pt ? "Peça bruta: forje na bigorna antes de montar." : "A rough piece: forge it on the anvil before assembling it.");
        // The book's bench recipes: where the parts go and where each metal part comes from.
        add.accept("guide.metallurgia.part.how", pt
                ? "Cada receita: as partes, a bancada onde se montam e o item. Ponha as partes em cima da bancada e clique com o martelo. Embaixo, de onde vem cada peça de metal."
                : "Each recipe: the parts, the bench they go on and the item. Put the parts on the bench and click it with the hammer. Below it, where each metal part comes from.");
        add.accept("guide.metallurgia.part.mold", pt ? "• %s: molde %s argila · %s mB · bigorna" : "• %s: %s-clay mold · %s mB · anvil");
        add.accept("guide.metallurgia.part.cast", pt ? "• %s: molde %s argila · %s mB" : "• %s: %s-clay mold · %s mB");
        add.accept("guide.metallurgia.part.small", pt ? "• %s: molde %s argila · %s mB = %s, já prontos" : "• %s: %s-clay mold · %s mB = %s, ready to use");
        add.accept("guide.metallurgia.part.same_metal", pt ? " · mesmo metal" : " · one metal");
        add.accept("guide.metallurgia.part.any_metal", pt ? " · qualquer metal" : " · any metal");
        add.accept("guide.metallurgia.search", pt ? "Pesquisar…" : "Search…");
        add.accept("guide.metallurgia.search.none", pt ? "Nada encontrado" : "Nothing found");
        add.accept("guide.metallurgia.search.results", pt ? "Busca: %s (%s)" : "Search: %s (%s)");
        add.accept("guide.metallurgia.search.found", pt ? "Receitas: %s" : "Recipes: %s");
        add.accept("guide.metallurgia.part.cut", pt ? "• %s: Mesa de Lapidação · %s pedras" : "• %s: Lapidary Table · %s gems");
        add.accept("guide.metallurgia.part.same_gem", pt ? " · mesma pedra" : " · one gem");
        add.accept("guide.metallurgia.part.gem_or_metal", pt ? " · qualquer pedra ou metal" : " · any gem or metal");
        add.accept("guide.metallurgia.gems.recipes", pt
                ? "Armaduras e armas de pedra: as peças lapidadas entram no lugar das de metal, na mesma bancada. Cristais também fazem as peças de fantasia. O que a pedra não tem (o cabo do escudo, os rebites) vem do jeito de sempre."
                : "Gem armor and weapons: cut pieces take the place of the metal ones, at the same bench. Crystals also make the fantasy pieces. What a gem cannot be (the shield handle, the rivets) comes as usual.");
        add.accept("tooltip.metallurgia.stage.cast", pt ? "Recém-fundida: esfrie na água" : "Fresh cast: cool it in water");
        add.accept("tooltip.metallurgia.stage.rough", pt ? "Bruta: reaqueça e bata na bigorna" : "Rough: reheat it and beat it on the anvil");
        add.accept("tooltip.metallurgia.stage.forged", pt ? "Forjada: pronta para montar" : "Forged: ready to assemble");
        add.accept("tooltip.metallurgia.cracks", pt ? "Trincas: %s/%s" : "Cracks: %s/%s");
        add.accept("tooltip.metallurgia.reheats", pt ? "Reaquecida %s×" : "Reheated %s×");
        add.accept("gui.metallurgia.forging.help", pt ? "Clique no círculo quando ele tocar a linha amarela · Esc ou Shift: sair" : "Click the circle when it touches the yellow ring · Esc or Shift: leave");
        add.accept("gui.metallurgia.forging.purity", pt ? "Pureza: %s%%" : "Purity: %s%%");
        add.accept("gui.metallurgia.forging.temperature", pt ? "Temperatura: %s °C" : "Temperature: %s °C");
        add.accept("gui.metallurgia.forging.too_cold", pt ? "Fria demais! Reaqueça na forja." : "Too cold! Reheat it in the forge.");
        add.accept("gui.metallurgia.forging.result.0", pt ? "Errou! Trincou" : "Miss! Cracked");
        add.accept("gui.metallurgia.forging.result.1", pt ? "Bom!" : "Good!");
        add.accept("gui.metallurgia.forging.result.2", pt ? "Perfeito!" : "Perfect!");
    }

    private ModForgingTexts() {}
}
