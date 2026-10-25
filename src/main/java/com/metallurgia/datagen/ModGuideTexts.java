package com.metallurgia.datagen;

import java.util.function.BiConsumer;

/**
 * Text of the Smith's Manual, in Portuguese and English (keys "guide.metallurgia.*").
 * Short on purpose: the pictures, recipes and item showcases explain the rest.
 * "\n" starts a new paragraph. Numbers here describe the default config/data values.
 */
public final class ModGuideTexts {
    private static BiConsumer<String, String> out;
    private static boolean pt;

    public static void add(BiConsumer<String, String> add, boolean portuguese) {
        out = add;
        pt = portuguese;
        String p = "guide.metallurgia.";
        add.accept("item.metallurgia.guide_book", pt ? "Manual do Ferreiro" : "Smith's Manual");
        t("index", "Capítulos", "Chapters");
        t("diagram.body", "Anel de cima", "Top ring");
        t("diagram.base", "Anel de baixo", "Bottom ring");
        t("diagram.front", "Embaixo: frente do forno", "Bottom row: furnace front");
        t("diagram.fire", "forno", "smelt");

        t("intro.title", "O Ciclo do Ferreiro", "The Smith's Cycle");
        t("intro.1", "Minerar → moldar → derreter → despejar → martelar → montar.",
                "Mine → mold → melt → pour → hammer → assemble.");
        t("intro.2", "Tudo do mod sai da Bancada de Metalurgia (4x4):", "Everything in the mod comes from the Metalworking Table (4x4):");
        t("intro.3", "Clique num capítulo à esquerda. Passe o mouse nos itens para ver o nome.",
                "Click a chapter on the left. Hover over items to see their names.");

        t("metals.title", "Metais e Minérios", "Metals and Ores");
        t("metals.1", "Pedra: estanho, zinco, chumbo. Ferro: prata, níquel.", "Stone pickaxe: tin, zinc, lead. Iron: silver, nickel.");
        t("metals.2", "Diamante: cobalto, titânio, platina, tungstênio, brasânio (Nether), umbrálio (Deep Dark). Netherite: astrálio (End).",
                "Diamond: cobalt, titanium, platinum, tungsten, brasanium (Nether), umbralium (Deep Dark). Netherite: astralium (End).");
        t("metals.3", "Minério bruto no forno de fundição rende 120 mB (lingote = 90).", "Raw ore in the smelting furnace gives 120 mB (ingot = 90).");
        t("metals.4", "Outros biomas: Cromo (Badlands) · Bismuto (pântanos) · Oricalco (oceano profundo) · Mithril (picos nevados, bem alto) · Adamantita (Floresta Escura, bem fundo) · Lumínio (Cavernas Exuberantes).",
                "Other biomes: Chromium (Badlands) · Bismuth (swamps) · Orichalcum (deep ocean) · Mithril (snowy peaks, high up) · Adamantite (Dark Forest, deep) · Luminium (Lush Caves).");
        t("metals.5", "Poderes: oricalco respira na água · mithril é leve · adamantita é a mais dura · lumínio dá visão noturna e faz brilhar quem você acerta · aço inox não gasta na água · bismuto rende mais metal.",
                "Powers: orichalcum breathes under water · mithril is light · adamantite is the toughest · luminium gives night vision and makes targets glow · stainless steel does not wear in water · bismuth gives more metal.");

        t("pickaxes.title", "Picaretas", "Pickaxes");
        t("pickaxes.1", "Cada minério pede uma picareta de nível mínimo. Forje a picareta do metal certo para avançar!",
                "Each ore needs a minimum pickaxe level. Forge the right metal's pickaxe to move on!");
        t("pickaxes.2", "Nível 1: pedra, cobre, estanho, zinco, chumbo, bismuto, bronze, latão\nNível 2: ferro, prata, níquel, cromo, electrum\nNível 3: aço, aço-níquel, aço inox, diamante\nNível 4: cobalto, titânio, platina, oricalco, mithril, lumínio\nNível 5: adamantita, brasânio, umbrálio, tungstênio, carbeto, netherite\nNível 6: astrálio, aurorita",
                "Level 1: stone, copper, tin, zinc, lead, bismuth, bronze, brass\nLevel 2: iron, silver, nickel, chromium, electrum\nLevel 3: steel, nickel steel, stainless steel, diamond\nLevel 4: cobalt, titanium, platinum, orichalcum, mithril, luminium\nLevel 5: adamantite, brasanium, umbralium, tungsten, carbide, netherite\nLevel 6: astralium, aurorite");
        t("pickaxes.3", "O que cada minério pede: estanho, zinco, chumbo, bismuto = 1 · prata, níquel, cromo = 2 · cobalto, titânio, platina, oricalco, mithril, lumínio = 3 · adamantita, brasânio, umbrálio, tungstênio = 4 · astrálio = 5.",
                "What each ore needs: tin, zinc, lead, bismuth = 1 · silver, nickel, chromium = 2 · cobalt, titanium, platinum, orichalcum, mithril, luminium = 3 · adamantite, brasanium, umbralium, tungsten = 4 · astralium = 5.");

        t("melting_table.title", "Tabela de Fusão", "Melting Table");
        t("melting_table.1", "Nível 1: Estanho 232° · Bismuto 271° · Chumbo 327° · Zinco 420° · Latão 930° · Bronze 950° · Prata 962° · Electrum 1.000° · Ouro 1.064° · Cobre 1.085°",
                "Level 1: Tin 232° · Bismuth 271° · Lead 327° · Zinc 420° · Brass 930° · Bronze 950° · Silver 962° · Electrum 1,000° · Gold 1,064° · Copper 1,085°");
        t("melting_table.2", "Nível 2: Aço 1.450° · Aço-níquel 1.450° · Níquel 1.455° · Cobalto 1.495° · Ferro 1.538°\nNível 3: Titânio 1.668° · Platina 1.768°\nNível 4: Brasânio 2.600° · Carbeto 2.870° · Umbrálio 3.200° · Tungstênio 3.422°\nNível 5: Aurorita 3.600° · Astrálio 3.800°",
                "Level 2: Steel 1,450° · Nickel steel 1,450° · Nickel 1,455° · Cobalt 1,495° · Iron 1,538°\nLevel 3: Titanium 1,668° · Platinum 1,768°\nLevel 4: Brasanium 2,600° · Carbide 2,870° · Umbralium 3,200° · Tungsten 3,422°\nLevel 5: Aurorite 3,600° · Astralium 3,800°");

        t("molten.title", "Metal Fundido", "Molten Metal");
        t("molten.1", "Lingote 90 mB · pepita 10 mB · bloco 810 mB · balde 1.000 mB.", "Ingot 90 mB · nugget 10 mB · block 810 mB · bucket 1,000 mB.");
        t("molten.2", "Age como lava. Com água vira pedra: o metal se perde!", "Behaves like lava. With water it turns to stone: the metal is lost!");

        t("molds.title", "Moldes de Argila", "Clay Molds");
        t("molds.1", "Mesa de Modelagem: argila + forma = molde cru.", "Shaping Table: clay + shape = unfired mold.");
        t("molds.2", "Acima de 2.000 °C use argila refratária:", "Above 2,000 °C use refractory clay:");
        t("molds.3", "Queime o molde cru. Cerâmica: 10 usos. Refratário: 20.", "Fire the unfired mold. Ceramic: 10 uses. Refractory: 20.");

        t("furnace.title", "Forno de Fundição", "Smelting Furnace");
        t("furnace.0", "O forno pronto, com torneira e molde.", "The finished furnace, with faucet and mold.");
        t("furnace.1", "Do barro ao bloco de tijolos:", "From clay to brick block:");
        t("furnace.1a", "1. Argila + areia = 2 barros.", "1. Clay + sand = 2 furnace clay.");
        t("furnace.1b", "2. Queime o barro na fornalha.", "2. Fire the clay in a furnace.");
        t("furnace.1c", "3. 4 tijolos = 1 bloco. São 14 blocos.", "3. 4 bricks = 1 block. You need 14.");
        t("furnace.1d", "4. Controlador e Boca de Fogo:", "4. Controller and Firebox:");
        t("furnace.2", "Dois anéis de tijolos, um em cima do outro. O MEIO FICA OCO: nenhum bloco dentro, até o chão (grama não atrapalha). A boca de fogo vai no meio da frente do anel de baixo; o controlador logo acima dela.",
                "Two rings of bricks, one on top of the other. THE MIDDLE STAYS HOLLOW: no block inside, down to the ground (grass is fine). The firebox goes in the middle of the front of the bottom ring; the controller right above it.");
        t("furnace.3", "Combustível: madeira 900° · carvão 1.300° · coque 1.700° · blaze 2.400° · brasânio 3.000°.",
                "Fuel: wood 900° · coal 1,300° · coke 1,700° · blaze 2,400° · brasanium 3,000°.");
        t("furnace.4", "Acima do limite da parede os tijolos racham. Troque os rachados!", "Above the wall limit bricks crack. Replace cracked ones!");
        t("furnace.5", "3 itens e 1.000 mB por bloco oco. Mais quente = mais rápido.", "3 items and 1,000 mB per hollow block. Hotter = faster.");
        t("furnace.slab", "Laje de Aquecimento: em cima da parede. Ponha a peça fria nela para esquentar de novo (até 3 vezes).",
                "Heating Slab: on top of the wall. Put a cold piece on it to heat it again (up to 3 times).");

        t("furnaces.title", "Os 5 Fornos", "The 5 Furnaces");
        t("furnaces.intro", "Mesmo formato; a parede decide nível e temperatura.", "Same shape; the wall sets the level and temperature.");
        t("furnaces.l1", "Nível 1 · 1.200 °C", "Level 1 · 1,200 °C");
        t("furnaces.l1.text", "Tijolos de Barro.", "Furnace Bricks.");
        t("furnaces.l2", "Nível 2 · 1.600 °C", "Level 2 · 1,600 °C");
        t("furnaces.l2.text", "Tijolos comuns. Libera ferro e aço.", "Vanilla bricks. Unlocks iron and steel.");
        t("furnaces.l3", "Nível 3 · 2.200 °C", "Level 3 · 2,200 °C");
        t("furnaces.l3.text", "Tijolos Refratários. Libera titânio e platina.", "Refractory Bricks. Unlocks titanium and platinum.");
        t("furnaces.l4", "Nível 4 · 3.500 °C", "Level 4 · 3,500 °C");
        t("furnaces.l4.text", "Basalto do Nether. Libera brasânio, umbrálio e tungstênio.", "Nether Basalt. Unlocks brasanium, umbralium and tungsten.");
        t("furnaces.l5", "Nível 5 · 4.000 °C", "Level 5 · 4,000 °C");
        t("furnaces.l5.text", "Tijolos Astrais. Libera astrálio e aurorita.", "Astral Bricks. Unlocks astralium and aurorite.");

        t("casting.title", "Torneira e Fundição", "Faucet and Casting");
        t("casting.1", "Torneira na parede do forno, virada para fora:", "Faucet on the furnace wall, pointing out:");
        t("casting.2", "Molde embaixo da torneira. Escolha o metal na tela e clique na torneira.",
                "Mold under the faucet. Pick the metal on the screen and click the faucet.");
        t("casting.3", "A peça sai quente: pegue com a Tenaz!", "The piece comes out hot: take it with Tongs!");
        t("casting.4", "Esfria em 1 minuto. Acima de 2.000 °C só molde refratário.", "Cools in 1 minute. Above 2,000 °C only refractory molds.");

        t("bellows.title", "Soprador e Fole", "Blower and Bellows");
        t("bellows.1", "Sem soprador o fogo para em 60%. O Soprador (girado pelo mecanismo) leva a 100% e 3x mais rápido:",
                "Without a blower the fire stops at 60%. The Blower (turned by the mechanism) takes it to 100%, 3x faster:");
        t("bellows.2", "Foles somam até +30%. Manual = cliques; mecânico = girado pelo mecanismo (veja Mecanismo).", "Bellows add up to +30%. Manual = clicks; mechanical = turned by the mechanism (see Mechanism).");

        t("alloys.title", "Ligas", "Alloys");
        t("alloys.1", "Derreta os metais juntos na proporção certa. Carbono = pó de carvão:",
                "Melt metals together in the right proportion. Carbon = coal dust:");
        t("alloys.2", "Bronze 9 cobre:1 estanho · Latão 2 cobre:1 zinco · Electrum 1 ouro:1 prata · Aço 98 ferro:2 carbono · Aço-níquel 9 aço:1 níquel · Carbeto 93 tungstênio:7 carbono · Aurorita 3 astrálio:1 platina · Aço inox 85 aço:15 cromo",
                "Bronze 9 copper:1 tin · Brass 2 copper:1 zinc · Electrum 1 gold:1 silver · Steel 98 iron:2 carbon · Nickel steel 9 steel:1 nickel · Carbide 93 tungsten:7 carbon · Aurorite 3 astralium:1 platinum · Stainless steel 85 steel:15 chromium");
        t("alloys.3", "A tela avisa qual liga quase deu certo.", "The screen tells you which alloy almost worked.");

        t("levels.title", "Forno 5x5", "The 5x5 Furnace");
        t("levels.1", "Anéis 5x5, até 5 de altura: mais metal, esquenta mais devagar.", "5x5 rings, up to 5 high: more metal, heats slower.");
        t("levels.2", "O nível é o da parede mais fraca.", "The level is that of the weakest wall.");
        t("levels.3", "Veja \"Os 5 Fornos\" e a \"Tabela de Fusão\".", "See \"The 5 Furnaces\" and the \"Melting Table\".");

        t("anvil.title", "Bigorna e Qualidade", "Anvil and Quality");
        t("anvil.1", "Peça quente na bigorna, clique com o martelo:", "Hot piece on the anvil, click with the hammer:");
        t("anvil.2", "Clique ou Espaço no amarelo. Perfeito +8 · bom +3 · erro −5 de pureza.",
                "Click or Space on the yellow. Perfect +8 · good +3 · miss −5 purity.");
        t("anvil.3", "Pureza: Rústica <20 · Comum 20 · Boa 50 · Excelente 75 · Obra-prima 95. Fria? Laje de Aquecimento:",
                "Purity: Rustic <20 · Common 20 · Good 50 · Excellent 75 · Masterwork 95. Cold? Heating Slab:");
        t("anvil.4", "Martelo de metal melhor = zona maior e marcador lento. Perfeitos seguidos: +1% por golpe (até +15%).",
                "Better metal hammer = wider zone, slower marker. Perfects in a row: +1% each (up to +15%).");

        t("assembly.title", "Têmpera e Montagem", "Quenching and Assembly");
        t("assembly.1", "Peça quente no caldeirão com água = +10% de durabilidade.", "Hot piece in a water cauldron = +10% durability.");
                t("assembly.2", "Na Bancada de Ferreiro: clique com cada peça (lâmina, guarda, couro, gravetos...) para pôr em cima dela. Quando formar o item, sai uma faísca no ritmo: bata 3 rebites com o martelo, um a cada faísca. No tempo = +2 de pureza; fora = rebite frouxo (-5% de durabilidade). Mão vazia tira a última peça.",
                "On the Smithing Bench: click with each part (blade, guard, leather, sticks...) to lay it on top. When they make the item, a spark pulses: strike 3 rivets with the hammer, one per spark. On time = +2 purity; off time = loose rivet (-5% durability). An empty hand takes the last part back.");
        t("assembly.3", "O metal da peça principal decide os números; a qualidade multiplica.", "The main part's metal sets the numbers; quality multiplies them.");

        t("weapons.title", "Armas", "Weapons");
        t("weapons.1", "Cada arma tem uma habilidade. Armas de duas mãos ficam lentas com algo na outra mão.",
                "Each weapon has a skill. Two-handed weapons get slow with something in the other hand.");
        t("weapons.2", "Brasânio põe fogo · prata x2 em mortos-vivos · umbrálio rouba vida · chumbo empurra.",
                "Brasanium burns · silver x2 vs undead · umbralium steals life · lead knocks back.");
        t("weapons.3", "", "");

        t("armor.title", "Armaduras", "Armor");
        t("armor.1", "Placas + rebites (pepitas) + couro. Fica com a cor do metal.", "Plates + rivets (nuggets) + leather. Takes the metal's color.");
        t("armor.2", "Titânio leve · chumbo segura empurrões · prata contra mortos-vivos.", "Titanium light · lead resists knockback · silver vs undead.");

        t("recycling.title", "Reciclagem", "Recycling");
        t("recycling.1", "Ferramentas e armaduras vanilla devolvem metade. Peças fundidas voltam inteiras; itens forjados, metade.",
                "Vanilla tools and armor give back half. Cast pieces come back whole; forged items, half.");

        t("all_recipes.title", "Todas as Receitas", "All Recipes");
        t("all_recipes.1", "Tudo na Bancada de Metalurgia (4x4).", "Everything in the Metalworking Table (4x4).");

        // Weapon and armor showcase: what each one does.
        t("special.longsword", "Equilibrada, alcance maior", "Balanced, longer reach");
        t("special.katana", "25% de chance de crítico", "25% critical chance");
        t("special.rapier", "Rápida, atravessa armadura", "Fast, pierces armor");
        t("special.greatsword", "Duas mãos, varredura larga", "Two-handed, wide sweep");
        t("special.dagger", "Dano x2 pelas costas", "x2 damage from behind");
        t("special.stiletto", "Na outra mão: +1,5 de dano", "In the off hand: +1.5 damage");
        t("special.throwing_knife", "Clique direito para lançar", "Right click to throw");
        t("special.pike", "Alcance de lança", "Spear reach");
        t("special.halberd", "Derruba da montaria", "Knocks riders off mounts");
        t("special.glaive", "Alcance e varredura larga", "Reach and wide sweep");
        t("special.flanged_mace", "Atravessa armadura", "Pierces armor");
        t("special.warhammer", "Atordoa (lentidão)", "Stuns (slowness)");
        t("special.war_axe", "Quebra escudos", "Breaks shields");
        t("special.helmet", "3 placas · 2 rebites · 1 couro", "3 plates · 2 rivets · 1 leather");
        t("special.chestplate", "4 placas · 4 rebites · 2 couros", "4 plates · 4 rivets · 2 leather");
        t("special.leggings", "4 placas · 4 rebites · 2 couros", "4 plates · 4 rivets · 2 leather");
        t("special.boots", "2 placas · 2 rebites · 1 couro", "2 plates · 2 rivets · 1 leather");
    }

    private static void t(String key, String portuguese, String english) {
        out.accept("guide.metallurgia." + key, pt ? portuguese : english);
    }

    private ModGuideTexts() {}
}
