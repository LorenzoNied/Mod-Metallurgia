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
        t("intro.1", "Minerar → moldar a argila → derreter no cadinho → despejar no molde → esfriar na água → reaquecer e martelar na bigorna → montar na bancada → afiar.",
                "Mine → shape the clay → melt in a crucible → pour into the mold → cool in water → reheat and hammer on the anvil → assemble on the bench → sharpen.");
        t("intro.2", "Tudo do mod sai da Bancada de Metalurgia (4x4):", "Everything in the mod comes from the Metalworking Table (4x4):");
        t("intro.3", "Clique num capítulo à esquerda. Passe o mouse nos itens para ver o nome.",
                "Click a chapter on the left. Hover over items to see their names.");



        t("melting_table.title", "Tabela de Fusão", "Melting Table");
        // From the metal data (ModMetalProperties), so the table always shows the real melting points.
        t("melting_table.1", "Cadinho de cerâmica (até 1.800°): " + melting(true, false), "Ceramic crucible (up to 1,800°): " + melting(false, false));
        t("melting_table.2", "Cadinho refratário (até 5.000°): " + melting(true, true), "Refractory crucible (up to 5,000°): " + melting(false, true));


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
        t("alloys.1", "Derreta os metais juntos no mesmo cadinho, na proporção certa. Carbono = carvão ou carvão vegetal (10 mB cada), posto no cadinho fora da forja; na forja ele vira combustível.",
                "Melt metals together in the same crucible, in the right proportion. Carbon = coal or charcoal (10 mB each), put in the crucible away from the forge; on the forge it is fuel.");
        t("alloys.3", "Quando tudo derrete na proporção e no calor da liga, o metal vira a liga.", "When everything is molten in proportion and hot enough for the alloy, it turns into the alloy.");

        t("parts.title", "Cabos, Hastes e Empunhaduras", "Handles, Shafts and Grips");
        t("parts.1", "Cada arma é feita de partes. As de metal saem do molde e passam pela bigorna; as de madeira e couro se fazem na mesa de trabalho:",
                "Every weapon is made of parts. Metal parts come from the mold and go through the anvil; wood and leather parts are made at the crafting table:");
        t("parts.2", "Ferramentas, machados, martelos e maças: cabeça + Cabo de Madeira. Pique, alabarda, glaive, foice, tridente e lança de cavaleiro: ponta + Haste Longa.",
                "Tools, axes, hammers and maces: head + Wooden Handle. Pike, halberd, glaive, scythe, trident and lance: head + Long Shaft.");
        t("parts.3", "Espadas e lâmina dupla: lâmina + guarda + Empunhadura de Couro. Adaga, punhal e cutelo: lâmina + Empunhadura.",
                "Swords and double blade: blade + guard + Leather Grip. Dagger, stiletto and cleaver: blade + Grip.");

        t("history.title", "A Fábula de Roguestrange", "The Fable of Roguestrange");
        t("history.1", "Antes das forjas, o ferro dormia dentro da pedra e ninguém sabia acordá-lo.", "Before the forges, iron slept inside the stone and no one knew how to wake it.");
        t("history.2", "Roguestrange era um andarilho sem casa e sem ofício. Numa noite fria, acendeu uma fogueira sobre uma rocha escura. De manhã, achou na cinza uma gota dura e brilhante. Bateu nela com uma pedra. Ela não quebrou: mudou de forma.",
                "Roguestrange was a wanderer with no home and no trade. One cold night he lit a fire on a dark rock. In the morning he found a hard, shining drop in the ashes. He struck it with a stone. It did not break: it changed shape.");
        t("history.3", "Os vizinhos riram. \"Vai passar a vida batendo em pedra?\" Ele respondeu: \"Só até a pedra me responder.\"", "The neighbors laughed. \"Will you spend your life hitting stones?\" He answered: \"Only until the stone answers me.\"");
        t("history.4", "Errou mil vezes. Queimou as mãos, rachou moldes, perdeu invernos inteiros. E guardava cada erro como quem guarda moeda.", "He failed a thousand times. He burned his hands, cracked molds, lost whole winters. And he kept each mistake the way one keeps a coin.");
        t("history.5", "Um dia fez uma enxada. O vizinho que mais riu foi o primeiro a pedir outra.", "One day he made a hoe. The neighbor who had laughed the most was the first to ask for another.");
        t("history.moral", "Moral: o ferro não obedece a quem tem pressa. Obedece a quem volta à bigorna.", "Moral: iron does not obey those in a hurry. It obeys those who return to the anvil.");
        t("section.history", "História", "Story");
        t("section.start", "Começo", "Getting Started");
        t("section.forge", "Forja", "Forge");
        t("section.anvil", "Bigorna", "Anvil");
        t("section.assembly", "Montagem", "Assembly");
        t("section.items", "Itens", "Items");
        t("section.extras", "Extras", "Extras");
        t("cosmetics.wings", "Asas", "Wings");

        t("fusions.title", "Fusões", "Fusions");
        t("fusions.1", "Os materiais mais fortes: dois lendários derretidos juntos, metade e metade, a quase 4.000 °C. Na forja de pedra, só a grelha logo acima dos 9 blocos muito quentes chega lá; a Forja de Netherita de 9 blocos chega no próprio chão. Sempre em cadinho refratário.",
                "The strongest materials: two legendary ones melted together, half and half, at almost 4,000 °C. In a stone forge only the grill right above the 9 very hot blocks gets there; a 9-block Netherite Forge gets there on its own floor. Always in a refractory crucible.");
        t("fusions.2", "Ponha o catalisador no cadinho: Bafo do Dragão para os cristais, Estrela do Nether para os minerais (um por fusão). Rende metade do metal que entrou. Só ferreiro de nível 40 trabalha fusões.",
                "Put the catalyst in the crucible: Dragon's Breath for crystals, a Nether Star for minerals (one per fusion). It gives half of the metal that went in. Only a level 40 smith works fusions.");
        t("fusions.3", "Cristais (derretem a 3.950 °C, mas sozinhos não se despejam): Etéreo + Vazio = Cristal Astral · Sangue + Espiritual = Cristal Anímico · Solar + Glacial = Cristal Prismático.",
                "Crystals (they melt at 3,950 °C, but cannot be poured alone): Ethereal + Void = Astral Crystal · Blood + Spirit = Animic Crystal · Solar + Glacial = Prismatic Crystal.");
        t("fusions.4", "Minerais: Vontadita + Esperita = Ascendita · Coragita + Furorita = Valorita · Vaporita + Tempestita = Cataclismita · Eclipsita + Ignita = Infernita.",
                "Minerals: Resolvite + Esperite = Ascendite · Couragite + Furorite = Valorite · Vaporite + Tempestite = Cataclysmite · Eclipsite + Ignite = Infernite.");
        t("fusions.5", "Cada fusão faz a armadura completa e só 2 ou 3 armas. Astral: glaive, katana · Anímico: lâmina dupla, tridente · Prismático: cutelo, lança de cavaleiro, adaga · Ascendita: pique, martelo de guerra, rapieira · Valorita: alabarda, foice · Cataclismita: montante, espada longa, punhal · Infernita: maça flangeada, machado de guerra, adaga.",
                "Each fusion makes the full armor and only 2 or 3 weapons. Astral: glaive, katana · Animic: double blade, trident · Prismatic: cleaver, lance, dagger · Ascendite: pike, warhammer, rapier · Valorite: halberd, scythe · Cataclysmite: greatsword, longsword, stiletto · Infernite: flanged mace, war axe, dagger.");
        t("fusions.6", "Tudo de uma fusão tem os poderes dos dois materiais: os golpes e os efeitos do conjunto completo. Cerca de 30% mais forte que o melhor lendário.",
                "Everything made of a fusion has the powers of both materials: their hits and their full-set effects. About 30% stronger than the best legendary metal.");

        t("anvil.title", "Bigorna e Qualidade", "Anvil and Quality");
        t("anvil.1", "Reaqueça a Peça Bruta nas brasas até ficar vermelha. Ponha na bigorna e clique com o martelo:", "Reheat the Rough Piece on the embers until it glows red. Put it on the anvil and click with the hammer:");
        t("anvil.2", "Clique ou Espaço no amarelo. Perfeito +8 · bom +3 · erro −5 de pureza e uma trinca. Na 3ª trinca a peça quebra (sobra metade do metal em pepitas).",
                "Click or Space on the yellow. Perfect +8 · good +3 · miss −5 purity and a crack. At the 3rd crack the piece breaks (half the metal is left as nuggets).");
        t("anvil.5", "Cada golpe bom tira impurezas (o perfeito vale 2). Zerou a barra, a peça fica Forjada: só peças forjadas vão para a bancada. Metais mais duros pedem mais golpes.",
                "Every good strike beats impurities out (a perfect one counts twice). Once the bar is empty the piece is Forged: only forged pieces go to the bench. Harder metals need more strikes.");
        t("anvil.3", "Pureza: Rústica <20 · Comum 20 · Boa 50 · Excelente 75 · Obra-prima 95. Fria? Reaqueça nas brasas da forja (onde vai o cadinho) ou na grelha: ela fica 30 s em brasa antes de esfriar. Do 4º reaquecimento em diante, cada um tira 2 de pureza.",
                "Purity: Rustic <20 · Common 20 · Good 50 · Excellent 75 · Masterwork 95. Cold? Reheat it on the forge embers (where the crucible goes) or on the grill: it stays glowing for 30 s before it cools. From the 4th reheat on, each one costs 2 purity.");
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
        t("assembly.3", "O metal da peça principal decide os números; a qualidade multiplica. Peça forjada endurecida na água = +10% de durabilidade. Somados, qualidade, água, revenido e nível do ferreiro multiplicam a durabilidade por no máximo 1,6.", "The main part's metal sets the numbers; quality multiplies them. A forged piece hardened in water = +10% durability. All together, quality, water, temper and the smith's level multiply durability by 1.6 at most.");

        t("weapons.title", "Armas", "Weapons");
        t("weapons.1", "Cada arma tem uma habilidade. Armas de duas mãos ficam lentas com algo na outra mão.",
                "Each weapon has a skill. Two-handed weapons get slow with something in the other hand.");

        t("armor.title", "Armaduras", "Armor");
        t("armor.1", "Placas + rebites (pepitas) + couro, montados na Bancada de Armadura. Fica com a cor do metal.", "Plates + rivets (nuggets) + leather, put together at the Armor Bench. Takes the metal's color.");
        t("cosmetics.title", "Cabelos, Capas e Asas", "Hair, Capes and Wings");
        t("cosmetics.1", "Só visual: vão nos 3 slots do inventário, embaixo da fabricação (cabelo, capa e asas), e funcionam com qualquer armadura. As asas também planam como um élitro. Cabelo e capa podem ser tingidos na mesa de trabalho com corante. Não caem quando você morre.",
                "Looks only: they go in the inventory's 3 slots, under crafting (hair, cape and wings), and work with any armor. The wings also glide like an elytra. Hair and capes can be dyed at the crafting table. They stay with you when you die.");
        t("cosmetics.2", "Mesa de trabalho: 2 do material (lingote ou gema), 2 do item do adorno e uma ametista no meio, mais detalhes forjados de qualquer metal. Cabelo: barbante + 2 anéis de malha. Capa: lã + 1 fecho.",
                "Crafting table: 2 of the material (ingot or gem), 2 of the adornment's item and an amethyst in the middle, plus forged details of any metal. Hair: string + 2 mail rings. Cape: wool + 1 clasp.");
        t("cosmetics.3", "O Fecho sai de um molde (45 mB). Os anéis saem da Fieira: lingote → 4 arames → cada arame, 2 anéis.",
                "The Clasp comes from a mold (45 mB). The rings come from the Drawplate: ingot → 4 wires → each wire, 2 rings.");
        t("cosmetics.4", "Asas: na Bancada de Armadura, 2 placas do metal + 2 membranas de phantom + 4 rebites. As de cristal levam placas de qualquer metal lendário + 2 cristais brutos.",
                "Wings: at the Armor Bench, 2 plates of the metal + 2 phantom membranes + 4 rivets. Crystal wings take plates of any legendary metal + 2 rough crystals.");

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
        t("special.leggings", "3 placas · 4 rebites · 2 couros", "3 plates · 4 rivets · 2 leather");
        t("special.boots", "2 placas · 2 rebites · 1 couro", "2 plates · 2 rivets · 1 leather");
    }

    /**
     * "Estanho 232° · Bismuto 271° · ..." by melting point: the common metals up to 1,800 °C (ceramic crucible) or above it
     * (refractory); after the refractory ones, the legendary metals, crystals and fusions as ranges.
     */
    private static String melting(boolean portuguese, boolean refractory) {
        java.util.Locale locale = portuguese ? java.util.Locale.forLanguageTag("pt-BR") : java.util.Locale.US;
        java.util.function.IntFunction<String> degrees = v -> String.format(locale, "%,d°", v);
        java.util.List<String> parts = new java.util.ArrayList<>();
        java.util.Arrays.stream(com.metallurgia.metal.Metal.values())
                .filter(m -> !m.isLegendary() && !m.isGem() && ModMetalProperties.meltingPoint(m) > 0)
                .filter(m -> ModMetalProperties.meltingPoint(m) > 1800 == refractory)
                .sorted(java.util.Comparator.comparingInt(ModMetalProperties::meltingPoint))
                .forEach(m -> parts.add((portuguese ? m.portugueseName() : m.englishName()) + " " + degrees.apply(ModMetalProperties.meltingPoint(m))));
        if (refractory) {
            String to = portuguese ? " a " : " to ";
            java.util.function.BiFunction<String, java.util.function.Predicate<com.metallurgia.metal.Metal>, String> range = (name, group) -> {
                java.util.IntSummaryStatistics s = java.util.Arrays.stream(com.metallurgia.metal.Metal.values()).filter(group)
                        .mapToInt(ModMetalProperties::meltingPoint).summaryStatistics();
                return name + " " + degrees.apply(s.getMin()) + (s.getMin() == s.getMax() ? "" : to + degrees.apply(s.getMax()));
            };
            parts.add(range.apply(portuguese ? "Lendários" : "Legendary", m -> m.isLegendary() && !m.isGem() && !com.metallurgia.forging.Fusions.isFusion(m)));
            parts.add(range.apply(portuguese ? "Cristais" : "Crystals", m -> m.isLegendary() && m.isGem()));
            parts.add(range.apply(portuguese ? "Fusões" : "Fusions", com.metallurgia.forging.Fusions::isFusion));
        }
        return String.join(" · ", parts);
    }

    private static void t(String key, String portuguese, String english) {
        out.accept("guide.metallurgia." + key, pt ? portuguese : english);
    }

    private ModGuideTexts() {}
}
