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

        t("intro.title", "O Ciclo do Ferreiro", "The Smith's Cycle");
        t("intro.1", "Minerar → moldar → derreter no cadinho → despejar → martelar → montar.",
                "Mine → mold → melt in a crucible → pour → hammer → assemble.");
        t("intro.2", "Tudo do mod sai da Bancada de Metalurgia (4x4):", "Everything in the mod comes from the Metalworking Table (4x4):");
        t("intro.3", "Clique num capítulo à esquerda. Passe o mouse nos itens para ver o nome.",
                "Click a chapter on the left. Hover over items to see their names.");

        t("metals.title", "Metais e Minérios", "Metals and Ores");
        t("metals.1", "Pedra: estanho, zinco, chumbo. Ferro: prata, níquel.", "Stone pickaxe: tin, zinc, lead. Iron: silver, nickel.");
        t("metals.2", "Diamante: cobalto, titânio, platina, tungstênio, brasânio (Nether), umbrálio (Deep Dark). Netherite: astrálio (End).",
                "Diamond: cobalt, titanium, platinum, tungsten, brasanium (Nether), umbralium (Deep Dark). Netherite: astralium (End).");
        t("metals.3", "No cadinho: minério bruto rende 90 mB (lingote = 90); triturado, 60 cada (2 por minério = 120).",
                "In a crucible: raw ore gives 90 mB (ingot = 90); crushed ore 60 each (2 per ore = 120).");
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
        t("melting_table.1", "Cadinho de cerâmica (até 1.800°): Estanho 232° · Bismuto 271° · Chumbo 327° · Zinco 420° · Latão 930° · Bronze 950° · Prata 962° · Electrum 1.000° · Ouro 1.064° · Cobre 1.085° · Oricalco 1.350° · Aço 1.450° · Níquel 1.455° · Cobalto 1.495° · Lumínio 1.500° · Ferro 1.538° · Titânio 1.668° · Platina 1.768°",
                "Ceramic crucible (up to 1,800°): Tin 232° · Bismuth 271° · Lead 327° · Zinc 420° · Brass 930° · Bronze 950° · Silver 962° · Electrum 1,000° · Gold 1,064° · Copper 1,085° · Orichalcum 1,350° · Steel 1,450° · Nickel 1,455° · Cobalt 1,495° · Luminium 1,500° · Iron 1,538° · Titanium 1,668° · Platinum 1,768°");
        t("melting_table.2", "Cadinho refratário (até 4.000°): Cromo 1.907° · Mithril 2.100° · Brasânio 2.600° · Carbeto 2.870° · Adamantita 3.100° · Umbrálio 3.200° · Tungstênio 3.422° · Aurorita 3.600° · Astrálio 3.800° · Lendários 3.550° a 3.900°",
                "Refractory crucible (up to 4,000°): Chromium 1,907° · Mithril 2,100° · Brasanium 2,600° · Carbide 2,870° · Adamantite 3,100° · Umbralium 3,200° · Tungsten 3,422° · Aurorite 3,600° · Astralium 3,800° · Legendary 3,550° to 3,900°");

        t("molten.title", "Metal Fundido", "Molten Metal");
        t("molten.1", "Lingote 90 mB · pepita 10 mB · bloco 810 mB · balde 1.000 mB.", "Ingot 90 mB · nugget 10 mB · block 810 mB · bucket 1,000 mB.");
        t("molten.2", "Age como lava. Com água vira pedra: o metal se perde!", "Behaves like lava. With water it turns to stone: the metal is lost!");

        t("molds.title", "Moldes de Argila", "Clay Molds");
        t("molds.1", "Mesa de Modelagem: argila + forma = molde cru.", "Shaping Table: clay + shape = unfired mold.");
        t("molds.2", "Acima de 2.000 °C use argila refratária:", "Above 2,000 °C use refractory clay:");
        t("molds.3", "Queime o molde cru. Cerâmica: 10 usos. Refratário: 20.", "Fire the unfired mold. Ceramic: 10 uses. Refractory: 20.");

        t("casting.title", "Moldes e Fundição", "Molds and Casting");
        t("casting.1", "Ponha o molde queimado no chão. Com o cadinho na Tenaz, clique no molde: o metal desce.",
                "Put the fired mold on the ground. With the crucible in your Tongs, click the mold: the metal pours in.");
        t("casting.2", "Um cadinho enche vários moldes até esvaziar. Lingote e bloco aceitam o que sobrar.",
                "One crucible fills several molds until it is empty. Ingot and block molds take what is left.");
        t("casting.3", "A peça sai quente: pegue com a Tenaz e jogue na água (caldeirão, rio ou lago). Ela vira uma Peça Bruta. Se esfriar no ar, fica tensa: −5 de pureza.",
                "The piece comes out hot: take it with Tongs and plunge it into water (a cauldron, river or lake). It becomes a Rough Piece. Left to cool in the air, it gets stressed: −5 purity.");
        t("casting.4", "Esfria em 1 minuto. Acima de 2.000 °C só molde refratário.", "Cools in 1 minute. Above 2,000 °C only refractory molds.");

        t("bellows.title", "Ventaneira e Fole", "Tuyere and Bellows");
        t("bellows.1", "A Ventaneira é uma pedra com um tubo: encoste-a no Chão da Forja.", "The Tuyere is a stone with a pipe: put it against the Forge Hearth.");
        t("bellows.2", "Ponha o Fole encostado nela e clique: cada sopro vale para todos os chãos ligados (+9% por clique, até +30%). Parou de soprar, o extra some.",
                "Put the Bellows against it and click: each puff goes to every joined hearth (+9% per click, up to +30%). Stop and the extra fades.");

        t("alloys.title", "Ligas", "Alloys");
        t("alloys.1", "Derreta os metais juntos no mesmo cadinho, na proporção certa. Carbono = pó de carvão:",
                "Melt metals together in the same crucible, in the right proportion. Carbon = coal dust:");
        t("alloys.2", "Bronze 9 cobre:1 estanho · Latão 2 cobre:1 zinco · Electrum 1 ouro:1 prata · Aço 98 ferro:2 carbono · Aço-níquel 9 aço:1 níquel · Carbeto 93 tungstênio:7 carbono · Aurorita 3 astrálio:1 platina · Aço inox 85 aço:15 cromo",
                "Bronze 9 copper:1 tin · Brass 2 copper:1 zinc · Electrum 1 gold:1 silver · Steel 98 iron:2 carbon · Nickel steel 9 steel:1 nickel · Carbide 93 tungsten:7 carbon · Aurorite 3 astralium:1 platinum · Stainless steel 85 steel:15 chromium");
        t("alloys.3", "Quando tudo derrete na proporção e no calor da liga, o metal vira a liga.", "When everything is molten in proportion and hot enough for the alloy, it turns into the alloy.");

        t("parts.title", "Cabos, Hastes e Empunhaduras", "Handles, Shafts and Grips");
        t("parts.1", "Cada arma é feita de partes. As de metal saem do molde e passam pela bigorna; as de madeira e couro se fazem na mesa de trabalho:",
                "Every weapon is made of parts. Metal parts come from the mold and go through the anvil; wood and leather parts are made at the crafting table:");
        t("parts.2", "Ferramentas, machados, martelos e maças: cabeça + Cabo de Madeira. Lança, alabarda, glaive, foice, tridente e lança de cavalaria: ponta + Haste Longa.",
                "Tools, axes, hammers and maces: head + Wooden Handle. Pike, halberd, glaive, scythe, trident and lance: head + Long Shaft.");
        t("parts.3", "Espadas e lâmina dupla: lâmina + guarda + Empunhadura de Couro. Adaga, estilete, cutelo, chakram e garras: lâmina + Empunhadura.",
                "Swords and double blade: blade + guard + Leather Grip. Dagger, stiletto, cleaver, chakram and claws: blade + Grip.");

        t("fusions.title", "Fusões", "Fusions");
        t("fusions.1", "Os materiais mais fortes: dois lendários derretidos juntos, metade e metade, a quase 4.000 °C. Só a grelha logo acima de uma forja de 9 blocos muito quente chega lá, e só em cadinho refratário.",
                "The strongest materials: two legendary ones melted together, half and half, at almost 4,000 °C. Only the grill right above a very hot 9-block forge gets there, and only in a refractory crucible.");
        t("fusions.2", "Ponha o catalisador no cadinho: Sopro do Dragão para os cristais, Estrela do Nether para os minerais (um por fusão). Rende metade do metal que entrou. Só ferreiro de nível 40 trabalha fusões.",
                "Put the catalyst in the crucible: Dragon's Breath for crystals, a Nether Star for minerals (one per fusion). It gives half of the metal that went in. Only a level 40 smith works fusions.");
        t("fusions.3", "Cristais (derretem a 3.950 °C, mas sozinhos não se despejam): Etéreo + Vazio = Cristal Astral · Sangue + Espiritual = Cristal Anímico · Solar + Glacial = Cristal Prismático.",
                "Crystals (they melt at 3,950 °C, but cannot be poured alone): Ethereal + Void = Astral Crystal · Blood + Spirit = Animic Crystal · Solar + Glacial = Prismatic Crystal.");
        t("fusions.4", "Minerais: Vontadita + Esperita = Ascendita · Coragita + Furorita = Valorita · Vaporita + Tempestita = Cataclismita · Eclipsita + Ignita = Infernita.",
                "Minerals: Resolvite + Esperite = Ascendite · Couragite + Furorite = Valorite · Vaporite + Tempestite = Cataclysmite · Eclipsite + Ignite = Infernite.");
        t("fusions.5", "Cada fusão faz a armadura completa e só 3 armas. Astral: glaive, katana, chakram · Anímico: garras, lâmina dupla, tridente · Prismático: cutelo, lança de cavalaria, adaga · Ascendita: lança, martelo de guerra, rapieira · Valorita: alabarda, âncora, foice · Cataclismita: montante, espada longa, estilete · Infernita: maça flangeada, machado de guerra, adaga.",
                "Each fusion makes the full armor and only 3 weapons. Astral: glaive, katana, chakram · Animic: claws, double blade, trident · Prismatic: cleaver, lance, dagger · Ascendite: pike, warhammer, rapier · Valorite: halberd, anchor, scythe · Cataclysmite: greatsword, longsword, stiletto · Infernite: flanged mace, war axe, dagger.");
        t("fusions.6", "Tudo de uma fusão tem os poderes dos dois materiais: os golpes e os efeitos do conjunto completo. Cerca de 30% mais forte que o melhor lendário.",
                "Everything made of a fusion has the powers of both materials: their hits and their full-set effects. About 30% stronger than the best legendary metal.");

        t("anvil.title", "Bigorna e Qualidade", "Anvil and Quality");
        t("anvil.1", "Reaqueça a Peça Bruta nas brasas até ficar vermelha. Ponha na bigorna e clique com o martelo:", "Reheat the Rough Piece on the embers until it glows red. Put it on the anvil and click with the hammer:");
        t("anvil.2", "Clique ou Espaço no amarelo. Perfeito +8 · bom +3 · erro −5 de pureza e uma trinca. Na 3ª trinca a peça quebra (sobra metade do metal em pepitas).",
                "Click or Space on the yellow. Perfect +8 · good +3 · miss −5 purity and a crack. At the 3rd crack the piece breaks (half the metal is left as nuggets).");
        t("anvil.5", "Cada golpe bom tira impurezas (o perfeito vale 2). Zerou a barra, a peça fica Forjada: só peças forjadas vão para a bancada. Metais mais duros pedem mais golpes.",
                "Every good strike beats impurities out (a perfect one counts twice). Once the bar is empty the piece is Forged: only forged pieces go to the bench. Harder metals need more strikes.");
        t("anvil.3", "Pureza: Rústica <20 · Comum 20 · Boa 50 · Excelente 75 · Obra-prima 95. Fria? Reaqueça nas brasas da forja (onde vai o cadinho) ou na grelha.",
                "Purity: Rustic <20 · Common 20 · Good 50 · Excellent 75 · Masterwork 95. Cold? Reheat it on the forge embers (where the crucible goes) or on the grill.");
        t("anvil.4", "Martelo de metal melhor = zona maior e marcador lento. Perfeitos seguidos: +1% por golpe (até +15%).",
                "Better metal hammer = wider zone, slower marker. Perfects in a row: +1% each (up to +15%).");

        t("armor_bench.title", "Bancada de Armadura", "Armor Bench");
        t("armor_bench.1", "Armaduras, cota de malha, coroas, auréolas, chifres, asas, armadura e ferraduras de cavalo e acessórios se montam aqui, não na Bancada de Armas. Também ocupa 2 blocos: ponha as partes em cima e clique com o martelo.",
                "Armor, chainmail, crowns, halos, horns, wings, horse armor, horseshoes and accessories are put together here, not at the Weapon Bench. It is two blocks wide too: lay the parts on it and click with the hammer.");
        t("armor_bench.2", "Primeiro encaixe as placas no contorno. Depois os rebites acendem um de cada vez na silhueta da peça: clique em cada um antes de apagar (rápido = perfeito). Na cota de malha são anéis, que vão se ligando.",
                "First fit the plates on their outline. Then the rivets light up one at a time on the piece's silhouette: click each one before it goes out (quick = perfect). On chainmail they are rings, which link up as you go.");
        t("armor_bench.3", "Metais mais duros apagam os rebites mais rápido. Montagem perfeita = +8 de pureza; malfeita = rebites frouxos (até -10% de durabilidade).",
                "Harder metals put the rivets out faster. A perfect job = +8 purity; a sloppy one = loose rivets (down to -10% durability).");
        t("assembly.title", "Bancada de Armas e Ferramentas", "Weapon and Tool Bench");
        t("assembly.1", "A bancada ocupa 2 blocos. Clique nela com cada parte forjada (lâmina, guarda, empunhadura, cabo, haste...) para pôr em cima; mão vazia tira a última.",
                "The bench is 2 blocks wide. Click it with each forged part (blade, guard, grip, handle, shaft...) to lay it on top; an empty hand takes the last one back.");
        t("assembly.2", "Quando as partes formam o item, clique com o martelo: arraste cada parte até o seu contorno (quanto mais perto, melhor) e crave 3 pinos no amarelo. Montagem perfeita = +8 de pureza; malfeita = partes frouxas (até -10% de durabilidade).",
                "When the parts make the item, click with the hammer: drag each part onto its outline (the closer, the better) and drive 3 pins on the yellow. A perfect job = +8 purity; a sloppy one = loose parts (up to -10% durability).");
        t("assembly.3", "O metal da peça principal decide os números; a qualidade multiplica. Peça forjada endurecida na água = +10% de durabilidade.", "The main part's metal sets the numbers; quality multiplies them. A forged piece hardened in water = +10% durability.");

        t("weapons.title", "Armas", "Weapons");
        t("weapons.1", "Cada arma tem uma habilidade. Armas de duas mãos ficam lentas com algo na outra mão.",
                "Each weapon has a skill. Two-handed weapons get slow with something in the other hand.");
        t("weapons.2", "Brasânio põe fogo · prata x2 em mortos-vivos · umbrálio rouba vida · chumbo empurra.",
                "Brasanium burns · silver x2 vs undead · umbralium steals life · lead knocks back.");
        t("weapons.3", "", "");

        t("armor.title", "Armaduras", "Armor");
        t("armor.1", "Placas + rebites (pepitas) + couro, montados na Bancada de Armadura. Fica com a cor do metal.", "Plates + rivets (nuggets) + leather, put together at the Armor Bench. Takes the metal's color.");
        t("cosmetics.title", "Cabelos, Capas, Asas e Enfeites", "Hair, Capes, Wings and Ornaments");
        t("cosmetics.1", "Só visual: vão nos 4 slots de visual do inventário (cabelo, capa, asas e enfeite) e funcionam com qualquer armadura. Cabelo e capa podem ser tingidos na mesa de trabalho com corante.",
                "Looks only: they go in the inventory's 4 looks slots (hair, cape, wings and ornament) and work with any armor. Hair and capes can be dyed at the crafting table.");
        t("cosmetics.2", "Mesa de trabalho: 2 do material (lingote ou gema), 2 do item do adorno e uma ametista no meio, mais detalhes forjados de qualquer metal. Cabelo: barbante + 2 anéis de malha. Capa: lã + 1 fecho. Enfeite: 4 anéis + 1 fecho.",
                "Crafting table: 2 of the material (ingot or gem), 2 of the adornment's item and an amethyst in the middle, plus forged details of any metal. Hair: string + 2 mail rings. Cape: wool + 1 clasp. Ornament: 4 rings + 1 clasp.");
        t("cosmetics.3", "O Fecho sai de um molde (45 mB). Os anéis saem da Fieira: lingote → 4 arames → cada arame, 2 anéis.",
                "The Clasp comes from a mold (45 mB). The rings come from the Drawplate: ingot → 4 wires → each wire, 2 rings.");
        t("cosmetics.4", "Asas: na Bancada de Armadura, 2 placas do metal + 2 membranas de phantom + 4 rebites. As de cristal levam placas de qualquer metal lendário + 2 cristais brutos.",
                "Wings: at the Armor Bench, 2 plates of the metal + 2 phantom membranes + 4 rivets. Crystal wings take plates of any legendary metal + 2 rough crystals.");
        t("armor.2", "Titânio leve · chumbo segura empurrões · prata contra mortos-vivos.", "Titanium light · lead resists knockback · silver vs undead.");

        t("recycling.title", "Reciclagem", "Recycling");
        t("recycling.1", "No cadinho: ferramentas e armaduras vanilla devolvem metade. Peças fundidas voltam inteiras; itens forjados, metade.",
                "In a crucible: vanilla tools and armor give back half. Cast pieces come back whole; forged items, half.");

        t("all_recipes.title", "Todas as Receitas", "All Recipes");
        t("all_recipes.1", "Tudo na Bancada de Metalurgia (4x4).", "Everything in the Metalworking Table (4x4).");

        // Weapon and armor showcase: what each one does.
        t("special.longsword", "Equilibrada, alcance maior", "Balanced, longer reach");
        t("special.katana", "25% de chance de crítico", "25% critical chance");
        t("special.rapier", "Rápida, atravessa armadura", "Fast, pierces armor");
        t("special.greatsword", "Duas mãos, varredura larga", "Two-handed, wide sweep");
        t("special.dagger", "Dano x2 pelas costas", "x2 damage from behind");
        t("special.stiletto", "Na outra mão: +1,5 de dano", "In the off hand: +1.5 damage");
        t("special.cleaver", "Corta parte da armadura; o alvo sangra (1 de dano/s por 3 s)", "Bites through some armor; the target bleeds (1 damage/s for 3 s)");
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
