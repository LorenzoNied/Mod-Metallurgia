package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.function.Predicate;

import com.metallurgia.forging.Fusions;
import com.metallurgia.metal.Metal;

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
        t("casting.3", "A peça sai quente. Pegue com a Tenaz e jogue na água (caldeirão, rio ou lago): vira Peça Bruta. Se esfriar no ar, perde 5 de pureza.",
                "The piece comes out hot. Take it with Tongs and drop it in water (cauldron, river or lake): it becomes a Raw Piece. If it cools in the air, it loses 5 purity.");
        t("casting.4", "Esfria em 1 minuto. Acima de 2.000 °C só molde refratário.", "Cools in 1 minute. Above 2,000 °C only refractory molds.");

        t("bellows.title", "Ventaneira e Fole", "Tuyere and Bellows");
        t("bellows.1", "A Ventaneira é uma pedra com um tubo: encoste-a no Chão da Forja.", "The Tuyere is a stone with a pipe: put it against the Forge Hearth.");
        t("bellows.2", "Encoste o Fole na Ventaneira e clique. Cada sopro dá +9% em todos os chãos ligados, até +30%. Parou de soprar, o extra some.",
                "Put the Bellows against the Tuyere and click. Each puff gives +9% to all linked hearths, up to +30%. Stop and the extra fades.");

        t("alloys.title", "Ligas", "Alloys");
        t("alloys.1", "Derreta os metais juntos no mesmo cadinho, na proporção certa. Carbono é carvão ou carvão vegetal (10 mB cada). Coloque-o no cadinho fora da forja.",
                "Melt the metals together in one crucible, in the right proportion. Carbon is coal or charcoal (10 mB each). Put it in the crucible away from the forge.");
        t("alloys.3", "Quando tudo derrete na proporção e no calor da liga, o metal vira a liga.", "When everything is molten in proportion and hot enough for the alloy, it turns into the alloy.");

        t("parts.title", "Cabos, Hastes e Empunhaduras", "Handles, Shafts and Grips");
        t("parts.1", "Cada arma é feita de partes. As de metal saem do molde e passam pela bigorna. As de madeira e couro se fazem na mesa de trabalho.",
                "Each weapon is made of parts. Metal ones come from the mold and go through the anvil. Wood and leather ones are made at the crafting table.");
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
        t("fusions.1", "Os materiais mais fortes: dois lendários derretidos juntos, meio a meio, a quase 4.000 °C. Só em cadinho refratário. Na forja de pedra, use a grelha logo acima dos 9 blocos. Na Forja de Netherita de 9 blocos, basta o chão.",
                "The strongest materials: two legendary ones melted together, half and half, at almost 4,000 °C. Only in a refractory crucible. On a stone forge, use the grill right above the 9 blocks. On a 9-block Netherite Forge, the floor is enough.");
        t("fusions.2", "Ponha o catalisador no cadinho: Bafo do Dragão para cristais, Estrela do Nether para minerais. Rende metade do metal. Exige ferreiro nível 40.",
                "Put the catalyst in the crucible: Dragon's Breath for crystals, a Nether Star for minerals. It gives half the metal. It needs a level 40 smith.");
        t("fusions.3", "Cristais (derretem a 3.950 °C, mas sozinhos não se despejam): Etéreo + Vazio = Cristal Astral · Sangue + Espiritual = Cristal Anímico · Solar + Glacial = Cristal Prismático.",
                "Crystals (they melt at 3,950 °C, but cannot be poured alone): Ethereal + Void = Astral Crystal · Blood + Spirit = Animic Crystal · Solar + Glacial = Prismatic Crystal.");
        t("fusions.4", "Minerais: Vontadita + Esperita = Ascendita · Coragita + Furorita = Valorita · Vaporita + Tempestita = Cataclismita · Eclipsita + Ignita = Infernita.",
                "Minerals: Resolvite + Esperite = Ascendite · Couragite + Furorite = Valorite · Vaporite + Tempestite = Cataclysmite · Eclipsite + Ignite = Infernite.");
        t("fusions.5", "Cada fusão faz a armadura completa e só 2 ou 3 armas. Astral: glaive, katana · Anímico: lâmina dupla, tridente · Prismático: cutelo, lança de cavaleiro, adaga · Ascendita: pique, martelo de guerra, rapieira · Valorita: alabarda, foice · Cataclismita: montante, espada longa, punhal · Infernita: maça flangeada, machado de guerra, adaga.",
                "Each fusion makes the full armor and only 2 or 3 weapons. Astral: glaive, katana · Animic: double blade, trident · Prismatic: cleaver, lance, dagger · Ascendite: pike, warhammer, rapier · Valorite: halberd, scythe · Cataclysmite: greatsword, longsword, stiletto · Infernite: flanged mace, war axe, dagger.");
        t("fusions.6", "Uma fusão tem os poderes dos seus dois materiais e é cerca de 30% mais forte que o melhor lendário.",
                "A fusion has the powers of its two materials and is about 30% stronger than the best legendary.");
        t("fusions.mix", "Para não errar a proporção, faça a Mistura na Bancada de Metalurgia: 1 lingote (ou cristal bruto) de cada material. No cadinho ela vira os dois, meio a meio; o catalisador e o calor continuam valendo.",
                "To get the proportion right, make the Mix on the Metalworking Table: 1 ingot (or rough crystal) of each material. In the crucible it becomes both, half and half; the catalyst and the heat still apply.");

        t("anvil.title", "Bigorna e Qualidade", "Anvil and Quality");
        t("anvil.1", "Reaqueça a Peça Bruta nas brasas até ficar vermelha. Ponha na bigorna e clique com o martelo.", "Reheat the Raw Piece on the embers until it glows red. Put it on the anvil and click with the hammer.");
        t("anvil.2", "A câmera desce até a peça e um círculo aparece sobre o metal, fechando. Clique nele quando tocar a linha amarela. Perfeito: +8 de pureza. Bom: +3. De 75 em diante só o Perfeito sobe: +3, sem bônus. Erro: −5 e uma trinca. Na 3ª trinca a peça quebra e sobra metade do metal em pepitas.",
                "The camera comes down to the piece and a circle appears on the metal, closing. Click it when it touches the yellow ring. Perfect: +8 purity. Good: +3. From 75 on only Perfect raises it: +3, no bonus. Miss: −5 and a crack. At the 3rd crack the piece breaks and half the metal is left as nuggets.");
        t("anvil.5", "Cada golpe bom tira impurezas; o perfeito vale 2. Barra zerada: a peça fica Forjada. Só peça forjada vai para a bancada. Metais duros pedem mais golpes.",
                "Each good strike removes impurities; a perfect one counts as 2. Bar empty: the piece is Forged. Only forged pieces go to the bench. Hard metals take more strikes.");
        t("anvil.3", "Pureza: Rústica abaixo de 20 · Comum 20 · Boa 50 · Excelente 75 · Obra-prima 95. Esfriou? Reaqueça na forja ou na grelha. A peça começa a esfriar assim que sai do fogo. Do 4º reaquecimento em diante, cada um tira 2 de pureza.",
                "Purity: Rustic below 20 · Common 20 · Good 50 · Excellent 75 · Masterwork 95. Cold? Reheat it on the forge or the grill. The piece starts to cool as soon as it leaves the fire. From the 4th reheat on, each one takes 2 purity.");
        t("anvil.4", "Martelo melhor: linha mais grossa e círculo mais lento. Metal duro: círculo rápido e pouca pausa. Ferreiro de nível alto: círculos mais seguidos e a peça esfria mais devagar. Fria demais? Aparece o aviso; reaqueça e volte. Esc ou Shift: sair. Perfeitos seguidos: +1% por golpe, até +15%.",
                "A better hammer: thicker ring and slower circle. Hard metal: fast circle and short pause. A high-level smith: circles come sooner and the piece cools slower. Too cold? A warning shows; reheat and come back. Esc or Shift: leave. Perfect strikes in a row: +1% each, up to +15%.");

        t("armor_bench.title", "Bancada de Armadura", "Armor Bench");
        t("armor_bench.1", "Aqui se montam armaduras, cota de malha, coroas, auréolas, chifres, asas, armadura e ferraduras de cavalo e acessórios. Ocupa 2 blocos. Ponha as partes em cima e clique com o martelo.",
                "Armor, chainmail, crowns, halos, horns, wings, horse armor, horseshoes and accessories are assembled here. It takes 2 blocks. Put the parts on top and click with the hammer.");
        t("armor_bench.2", "A câmera desce sobre a bancada. Clique na placa principal e depois no contorno dela, e assim com as outras. Depois aparecem círculos sobre a armadura: são os rebites, clique quando tocarem a linha. Na cota de malha, os círculos ligam os anéis.",
                "The camera comes down over the bench. Click the main plate, then its outline, and so on with the others. Then circles appear on the armor: they are the rivets, click when they touch the ring. In chainmail, the circles link the rings.");
        t("armor_bench.3", "Metais duros apagam os rebites mais rápido. Montagem perfeita: +4 de pureza. Malfeita: rebites frouxos, até −10% de durabilidade.",
                "Hard metals put rivets out faster. Perfect assembly: +4 purity. Poor: loose rivets, up to −10% durability.");
        t("assembly.title", "Bancada de Armas e Ferramentas", "Weapon and Tool Bench");
        t("assembly.1", "A bancada ocupa 2 blocos. Clique nela com cada parte forjada. Com a mão vazia, você tira a última.",
                "The bench takes 2 blocks. Click it with each forged part. An empty hand takes the last one back.");
        t("assembly.2", "Com as partes certas, clique com o martelo. A câmera desce sobre a bancada: clique na peça e depois no contorno, na ordem cabo, guarda, lâmina. Peça fora de ordem conta como erro. Montada, a arma aparece e 3 círculos cravam os pinos. Perfeita: +4 de pureza. Malfeita: até −10% de durabilidade.",
                "With the right parts, click with the hammer. The camera comes down over the bench: click a part, then its outline, in the order grip, guard, blade. A part out of order counts as a mistake. Once put together, the weapon shows and 3 circles drive the pins. Perfect: +4 purity. Poor: up to −10% durability.");
        t("assembly.3", "O metal da peça principal decide os números. A qualidade multiplica. Endurecer na água dá +10% de durabilidade. Somados, esses bônus param em ×1,6.", "The main part's metal sets the numbers. Quality multiplies them. Hardening in water gives +10% durability. Together, these bonuses stop at x1.6.");

        t("weapons.title", "Armas", "Weapons");
        t("weapons.1", "Cada arma tem uma habilidade. Armas de duas mãos ficam lentas com algo na outra mão.",
                "Each weapon has a skill. Two-handed weapons get slow with something in the other hand.");

        t("armor.title", "Armaduras", "Armor");
        t("armor.1", "Placas + rebites (pepitas) + couro, montados na Bancada de Armadura. Fica com a cor do metal.", "Plates + rivets (nuggets) + leather, put together at the Armor Bench. Takes the metal's color.");
        t("cosmetics.title", "Cabelos, Capas e Asas", "Hair, Capes and Wings");
        t("cosmetics.1", "Só visual: cabelo, capa e asas vão nos 3 slots embaixo da fabricação. As asas planam como élitro. Cabelo e capa aceitam corante. Não caem quando você morre.",
                "Looks only: hair, cape and wings go in the 3 slots under crafting. Wings glide like an elytra. Hair and capes take dye. They stay when you die.");
        t("cosmetics.2", "Mesa de trabalho: 2 do material, 2 do item do adorno e 1 ametista no meio. Cabelo: barbante + 2 anéis. Capa: lã + 1 fecho.",
                "Crafting table: 2 of the material, 2 of the adornment item and 1 amethyst in the middle. Hair: string + 2 rings. Cape: wool + 1 clasp.");
        t("cosmetics.3", "O Fecho sai de um molde (45 mB). Anéis: Molde de Anéis, 1 lingote = 8 anéis.",
                "The Clasp comes from a mold (45 mB). Rings: Mail Rings mold, 1 ingot = 8 rings.");
        t("cosmetics.4", "Asas: na Bancada de Armadura. 2 placas do metal, 2 membranas de phantom e 4 rebites. As de cristal levam placas de metal lendário e 2 cristais brutos.",
                "Wings: at the Armor Bench. 2 plates of the metal, 2 phantom membranes and 4 rivets. Crystal wings take plates of a legendary metal and 2 rough crystals.");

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
        Locale locale = portuguese ? Locale.forLanguageTag("pt-BR") : Locale.US;
        IntFunction<String> degrees = v -> String.format(locale, "%,d°", v);
        List<String> parts = new ArrayList<>();
        Arrays.stream(Metal.values())
                .filter(m -> !m.isLegendary() && !m.isNether() && !m.isEnd() && !m.isGem() && ModMetalProperties.meltingPoint(m) > 0)
                .filter(m -> ModMetalProperties.meltingPoint(m) > 1800 == refractory)
                .sorted(Comparator.comparingInt(ModMetalProperties::meltingPoint))
                .forEach(m -> parts.add((portuguese ? m.portugueseName() : m.englishName()) + " " + degrees.apply(ModMetalProperties.meltingPoint(m))));
        if (refractory) {
            String to = portuguese ? " a " : " to ";
            BiFunction<String, Predicate<Metal>, String> range = (name, group) -> {
                IntSummaryStatistics s = Arrays.stream(Metal.values()).filter(group)
                        .mapToInt(ModMetalProperties::meltingPoint).summaryStatistics();
                return name + " " + degrees.apply(s.getMin()) + (s.getMin() == s.getMax() ? "" : to + degrees.apply(s.getMax()));
            };
            parts.add(range.apply(portuguese ? "Do Nether (só no Nether)" : "Nether (only in the Nether)", Metal::isNether));
            parts.add(range.apply(portuguese ? "Do End (só no End)" : "End (only in the End)", Metal::isEnd));
            parts.add(range.apply(portuguese ? "Lendários" : "Legendary", m -> m.isLegendary() && !m.isGem() && !Fusions.isFusion(m)));
            parts.add(range.apply(portuguese ? "Cristais" : "Crystals", m -> m.isLegendary() && m.isGem()));
            parts.add(range.apply(portuguese ? "Fusões" : "Fusions", Fusions::isFusion));
        }
        return String.join(" · ", parts);
    }

    private static void t(String key, String portuguese, String english) {
        out.accept("guide.metallurgia." + key, pt ? portuguese : english);
    }

    private ModGuideTexts() {}
}
