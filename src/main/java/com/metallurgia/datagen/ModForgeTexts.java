package com.metallurgia.datagen;

import java.util.function.BiConsumer;

import com.metallurgia.forging.legend.LegendNames;
import com.metallurgia.forging.legend.LegendWords;

/**
 * Texts of the forge (hearth, crucibles, the three forges, grill, tuyere): names, messages, tooltips
 * and the Smith's Manual chapters "forge", "heat", "crucible" and "forges". Portuguese and English.
 */
public final class ModForgeTexts {
    private static BiConsumer<String, String> out;
    private static boolean pt;

    private ModForgeTexts() {}

    private static void k(String key, String portuguese, String english) {
        out.accept(key, pt ? portuguese : english);
    }

    private static void g(String key, String portuguese, String english) {
        k("guide.metallurgia." + key, portuguese, english);
    }

    public static void add(BiConsumer<String, String> add, boolean portuguese) {
        out = add;
        pt = portuguese;
        // ---- names ----
        k("block.metallurgia.forge_hearth", "Chão da Forja", "Forge Hearth");
        k("block.metallurgia.netherite_forge_hearth", "Chão da Forja de Netherita", "Netherite Forge Hearth");
        k("block.metallurgia.mechanical_bellows", "Fole Mecânico", "Mechanical Bellows");
        k("metallurgia.hearth.lava_netherite", "Só a Forja de Netherita aceita lava (na de 9 blocos, todos os 9 de netherita).",
                "Only a Netherite Forge takes lava (in a 9-block forge, all nine of netherite).");
        g("forges.netherite", "Feita com 4 lingotes de netherita, sozinha ou nos 9 blocos (os 9 têm que ser de netherita). Esquenta e derrete 10 vezes mais rápido. Sem combustível, esfria em cerca de 3 minutos. Aceita balde de lava, que acende sozinha: 5.000 °C, 2 minutos por balde, 12 vezes mais rápido. Água acaba com a lava. Máximo: 3.750 °C na 1x1, 5.000 °C no leito e na grelha.",
                "Made with 4 netherite ingots, alone or as 9 blocks (all 9 must be netherite). It heats and melts 10 times faster. Out of fuel, it cools in about 3 minutes. It takes lava buckets, which light by themselves: 5,000 °C, 2 minutes a bucket, 12 times faster. Water ends the lava. Maximum: 3,750 °C on the 1x1, 5,000 °C on the bed and the grill.");
        g("bellows.mechanical", "Fole Mecânico: encoste na Ventaneira e ligue redstone. Com sinal, ele sopra sozinho uma vez por segundo.",
                "Mechanical Bellows: put it against the Tuyere and give it redstone. With a signal, it blows by itself once a second.");
        g("anvil.skill", "Do nível 25 de ferreiro em diante, cada nível engrossa a linha e deixa o círculo mais lento. No nível 50: linha cerca de 65% mais grossa e círculo 25% mais lento. Desde o nível 1, quanto maior o nível, mais seguidos vêm os círculos e mais devagar a peça esfria (no nível 50, metade).",
                "From smith level 25 on, each level thickens the ring and slows the circle. At level 50: a ring about 65% thicker and a circle 25% slower. From level 1, the higher the level, the sooner the circles come and the slower the piece cools (at level 50, half).");
        k("block.metallurgia.forge_grill", "Grelha da Forja", "Forge Grill");
        k("block.metallurgia.forge_pulley", "Roldana", "Pulley");
        k("block.metallurgia.forge_crank", "Manivela", "Crank");
        k("block.metallurgia.tuyere", "Ventaneira", "Tuyere");
        String[][] sizes = {{"small", "Pequeno", "Small"}, {"medium", "Médio", "Medium"}, {"large", "Grande", "Large"}};
        for (String[] s : sizes) {
            k("block.metallurgia." + s[0] + "_crucible", "Cadinho " + s[1], s[2] + " Crucible");
            k("item.metallurgia." + s[0] + "_ceramic_crucible", "Cadinho " + s[1] + " de Cerâmica", s[2] + " Ceramic Crucible");
            k("item.metallurgia." + s[0] + "_refractory_crucible", "Cadinho " + s[1] + " Refratário", s[2] + " Refractory Crucible");
            k("item.metallurgia." + s[0] + "_netherite_crucible", "Cadinho " + s[1] + " de Netherita", s[2] + " Netherite Crucible");
        }

        // ---- messages (over the hotbar) ----
        k("metallurgia.crucible.too_big", "Esse cadinho não cabe aqui: no Chão da Forja sozinho só vai o pequeno.", "This crucible does not fit here: a single hearth only takes the small one.");
        k("metallurgia.crucible.full", "O cadinho está cheio.", "The crucible is full.");
        k("metallurgia.crucible.not_meltable", "Isso não vai no cadinho: só minério bruto, triturado, lingote, carvão e peças.",
                "That does not go in a crucible: only raw ore, crushed ore, ingots, coal and pieces.");
        k("metallurgia.crucible.hot", "Está quente! Pegue com a Tenaz.", "It is hot! Take it with Tongs.");
        k("metallurgia.crucible.nether_only", "Este metal só derrete no calor do Nether: leve o cadinho para uma forja de lá.",
                "This metal only melts in the heat of the Nether: take the crucible to a forge there.");
        k("metallurgia.crucible.end_only", "Este metal só derrete no End: leve o cadinho para uma forja de lá.",
                "This metal only melts in the End: take the crucible to a forge there.");
        k("metallurgia.draconite.dragon_alive", "A draconita não se solta: o dragão do End ainda vive.",
                "The draconite will not come loose: the Ender Dragon still lives.");
        k("metallurgia.crucible.need_tongs", "Está quente! Tenha uma Tenaz no inventário para tirar a peça.", "It is hot! Keep Tongs in your inventory to take the piece out.");
        k("metallurgia.hearth.full", "Está cheio (8 peças num Chão da Forja, 64 num leito 3x3).", "It is full (8 pieces on a hearth, 64 on a 3x3 bed).");
        k("metallurgia.hearth.crucible_taken", "O leito já tem um cadinho no meio.", "The bed already has a crucible in its middle.");
        k("metallurgia.hearth.crucible_there", "Há um cadinho aí: tire-o para pôr peças nas brasas.", "There is a crucible there: take it out to lay pieces on the embers.");
        k("metallurgia.hearth.pieces_there", "Há peças nas brasas: tire-as para pôr um cadinho.", "There are pieces on the embers: take them out to put a crucible.");
        k("metallurgia.hearth.pieces_full", "Não cabem mais peças (1 no Chão da Forja, 3 no leito 3x3).", "No room for more pieces (1 on a hearth, 3 on a 3x3 bed).");
        k("metallurgia.hearth.no_fuel", "Não há combustível para acender.", "There is no fuel to light.");
        k("metallurgia.hearth.burning", "Está queimando: espere apagar para tirar o combustível.", "It is burning: wait for it to go out to take the fuel back.");
        k("metallurgia.grill.none", "Não há grelha pendurada nesta roldana.", "No grill hangs from this pulley.");
        k("metallurgia.grill.chain_end", "A corrente acabou: a grelha desce no máximo 8 blocos.", "The chain ends here: the grill goes down 8 blocks at most.");
        k("metallurgia.grill.bottom", "A grelha já está encostada na brasa.", "The grill is already right over the embers.");
        k("metallurgia.grill.top", "A grelha já está lá em cima.", "The grill is already all the way up.");
        k("metallurgia.grill.full", "A grelha está cheia (4 cadinhos e 4 peças).", "The grill is full (4 crucibles and 4 pieces).");
        k("metallurgia.grill.need_pulley", "A grelha se pendura numa Roldana: clique na roldana com ela.", "The grill hangs from a Pulley: click the pulley with it.");
        k("metallurgia.grill.already", "Já há uma grelha nesta roldana.", "A grill already hangs from this pulley.");
        k("metallurgia.grill.no_space", "Não há espaço embaixo da roldana.", "There is no room under the pulley.");
        k("metallurgia.grill.blocked", "Algo está no caminho da grelha.", "Something is in the grill's way.");
        k("metallurgia.grill.crucible_below", "Há um cadinho no meio do leito: tire-o para descer a grelha.", "There is a crucible in the middle of the bed: take it out to lower the grill.");
        k("metallurgia.crank.no_pulley", "A manivela não está ligada a uma Roldana: clique nela com uma corrente de ferro e depois na roldana.",
                "The crank is not linked to a Pulley: click it with an iron chain, then the pulley.");
        k("metallurgia.crank.link_start", "Agora clique na Roldana com a corrente (até 8 blocos).", "Now click the Pulley with the chain (up to 8 blocks away).");
        k("metallurgia.crank.link_first", "Primeiro clique na Manivela com a corrente.", "First click the Crank with the chain.");
        k("metallurgia.crank.too_far", "A roldana está longe demais (até 8 blocos).", "The pulley is too far (up to 8 blocks).");
        k("metallurgia.crank.linked", "Manivela ligada à roldana.", "Crank linked to the pulley.");
        k("metallurgia.bellows.no_tuyere", "O fole precisa de uma Ventaneira encostada no Chão da Forja.", "The bellows need a Tuyere touching the Forge Hearth.");

        // ---- tooltips ----
        k("tooltip.metallurgia.crucible.capacity", "%s / %s mB · %s", "%s / %s mB · %s");
        k("tooltip.metallurgia.crucible.ceramic", "cerâmica, aguenta 1.800 °C", "ceramic, holds 1,800 °C");
        LegendWords.texts(ModForgeTexts::k);
        k(LegendNames.SUN_KING_NAME, "Rapieira do Rei Sol", "Rapier of the Sun King");
        String[][] verses = {{"Em uma noite sem esperança;", "On a night without hope;"}, {"Em uma manhã sem luz;", "On a morning without light;"}, {"Há de levantar-se;", "He shall rise;"},
                {"Dos confins do horizonte;", "From the ends of the horizon;"}, {"O único e apenas ele;", "The one and only;"}, {"Rei Sol.", "Sun King."}};
        for (int i = 0; i < verses.length; i++) k(LegendNames.SUN_KING_LINE + i, verses[i][0], verses[i][1]);
        k("tooltip.metallurgia.trait", "%s: %s", "%s: %s");
        k("metallurgia.temper.progress", "Revenindo: %s · próxima cor em %s s · clique direito com a peça na mão para travar", "Tempering: %s · next color in %s s · right-click with the piece in hand to lock it");
        k("metallurgia.temper.last", "Revenindo: %s, a última cor", "Tempering: %s, the last color");
        String[][] traits = {
                {"sharp", "Afiada", "mais dano", "Sharp", "more damage"}, {"nimble", "Leve", "ataca mais rápido", "Nimble", "attacks faster"},
                {"balanced", "Equilibrada", "mais alcance", "Balanced", "more reach"}, {"tough", "Resistente", "dura mais", "Tough", "lasts longer"},
                {"reinforced", "Reforçada", "mais armadura", "Reinforced", "more armor"}, {"light", "Leve", "anda mais rápido", "Light", "moves faster"},
                {"robust", "Robusta", "mais resistência", "Robust", "more toughness"}, {"firm", "Firme", "menos empurrão", "Firm", "less knockback"},
                {"swift", "Veloz", "minera mais rápido", "Swift", "mines faster"}, {"durable", "Durável", "dura muito mais", "Durable", "lasts much longer"}};
        for (String[] trait : traits) {
            k("trait.metallurgia." + trait[0], trait[1], trait[3]);
            k("trait.metallurgia." + trait[0] + ".desc", trait[2], trait[4]);
        }
        g("mark.variation", "Peças Excelentes e Obras-Primas variam até 8% em força e durabilidade. A Obra-Prima nasce com uma característica sorteada.",
                "Excellent pieces and Masterworks vary up to 8% in strength and durability. A Masterwork is born with a random trait.");
        k("tooltip.metallurgia.crucible.refractory", "refratário, aguenta 5.000 °C", "refractory, holds 5,000 °C");
        k("tooltip.metallurgia.crucible.netherite", "netherita, aguenta qualquer calor", "netherite, holds any heat");
        k("tooltip.metallurgia.crucible.empty", "Vazio", "Empty");
        k("tooltip.metallurgia.crucible.metal", "%s: %s mB", "%s: %s mB");
        k("tooltip.metallurgia.crucible.cracks", "Rachado: %s de %s", "Cracked: %s of %s");
        k("tooltip.metallurgia.tongs.holding", "Segurando: %s", "Holding: %s");

        // ---- the Smith's Manual ----
        g("forge.title", "A Forja", "The Forge");
        g("forge.1", "O Chão da Forja é onde o fogo queima. Clique com combustível: até 8 peças (agachado: o monte todo).",
                "The Forge Hearth is where the fire burns. Click with fuel: up to 8 pieces (sneaking: the whole stack).");
        g("forge.2", "Acenda com isqueiro ou carga de fogo. O fogo passa para os chãos encostados. Cada peça queimada vira cinza: tire com a pá. Água apaga. Forja quente queima quem pisa nela.",
                "Light it with flint and steel or a fire charge. The fire spreads to touching hearths. Each burned piece leaves ash: clear it with a shovel. Water puts it out. A hot forge burns whoever steps on it.");
        g("forge.3", "Combustível: madeira 1.100° · carvão e carvão vegetal 1.600° · coque 2.100° · vara de blaze 3.000° · pó de brasânio 3.600°. Quanto mais quente, mais rápido esquenta.",
                "Fuel: wood 1,100° · coal and charcoal 1,600° · coke 2,100° · blaze rod 3,000° · brasanium dust 3,600°. The hotter, the faster it heats.");
        g("forge.4", "Sozinho, ele é a Forja 1x1: aceita o cadinho pequeno, com 75% do calor, até 2.400 °C.",
                "Alone it is the 1x1 Forge: it takes the small crucible, with 75% of the heat, up to 2,400 °C.");

        g("heat.title", "Cores do Calor", "Heat Colors");
        g("heat.1", "Não há termômetro: o ferreiro lê o calor pela cor da brasa, do cadinho e do metal.",
                "There is no thermometer: a smith reads the heat from the color of the embers, the crucible and the metal.");
        g("heat.2", "O metal derretido brilha forte. Abaixo do ponto de fusão, fica opaco e endurece.",
                "Molten metal shines bright. Below its melting point it turns dull and hardens.");
        String[][] colors = {{"dark_red", "Vermelho escuro", "Dark red"}, {"cherry", "Vermelho cereja", "Cherry red"}, {"red", "Vermelho vivo", "Bright red"},
                {"orange", "Laranja", "Orange"}, {"yellow", "Amarelo", "Yellow"}, {"light_yellow", "Amarelo claro", "Light yellow"},
                {"white", "Branco", "White"}, {"blue_white", "Branco azulado", "Bluish white"}};
        for (String[] c : colors) g("heat.color." + c[0], c[1], c[2]);

        g("crucible.title", "O Cadinho", "The Crucible");
        g("crucible.1", "Pequeno: 3 lingotes (ferramentas e lâminas curtas) · médio: 6 (armas grandes) · grande: 12 (placas de armadura e blocos). Cerâmica aguenta 1.800 °C; refratário, 5.000 °C.",
                "Small: 3 ingots (tools and short blades) · medium: 6 (big weapons) · large: 12 (armor plates and blocks). Ceramic holds 1,800 °C; refractory, 5,000 °C.");
        g("crucible.2", "Clique com minério bruto, triturado ou lingote (agachado: vários). Blocos não entram. Carvão é o carbono do aço: ponha com o cadinho fora da forja. O bruto rende 90 mB e solta escória. O triturado rende mais. Agachado com a mão vazia, tira a última peça não derretida.",
                "Click with raw ore, crushed ore or an ingot (sneaking: several). Blocks do not fit. Coal is the carbon of steel: add it away from the forge. Raw ore gives 90 mB and slag. Crushed gives more. Sneaking with an empty hand takes back the last unmelted piece.");
        g("crucible.3", "Leve-o à forja. As peças derretem uma a uma. Quando tudo derrete, ele borbulha. Só derrete no fogo: no chão, o que é sólido continua sólido.",
                "Take it to the forge. The pieces melt one by one. When all has melted, it bubbles. It only melts in a fire: on the ground, what is solid stays solid.");
        g("crucible.4", "Quente, só com a Tenaz. Clique no cadinho para segurar e no molde para despejar. Fora do fogo ele esfria e o metal endurece.",
                "When hot, use Tongs only. Click the crucible to hold it and the mold to pour. Out of the fire it cools and the metal hardens.");
        g("crucible.5", "Passou do limite? Ele racha 3 vezes e estoura: você perde o cadinho e o metal pega fogo. Água esfria na hora, mas pode rachar a cerâmica.",
                "Past its limit? It cracks 3 times and bursts: you lose the crucible and the metal catches fire. Water cools it at once, but may crack ceramic.");
        g("crucible.6", "Cadinho de Netherita: o refratário forrado de netherita (pequeno 2 lingotes, médio 4, grande 6, na Mesa de Metalurgia). Nenhum calor o racha, nem o de um leito de netherita no Nether, e ele não queima na lava.",
                "Netherite Crucible: the refractory one lined with netherite (small 2 ingots, medium 4, large 6, at the Metalworking Table). No heat cracks it, not even a netherite bed in the Nether, and it does not burn in lava.");

        g("assembly.skill", "Do nível 25 de ferreiro em diante, montar fica um pouco mais fácil. Um martelo melhor também ajuda: faixa maior e tudo mais lento.",
                "From smith level 25 on, assembling gets a little easier. A better hammer helps too: a bigger zone and everything slower.");
        g("forges.title", "As Forjas", "The Forges");
        g("netherite_forge.title", "Forja de Netherita", "Netherite Forge");
        g("forges.build", "Como montar", "How to build it");
        g("forges.build.legend", "1: 9 Chãos da Forja em quadrado.\n2: Ventaneira encostada no leito.\n3: Fole encostado na ventaneira.\n4: Roldana no teto, até 8 blocos acima do leito.\n5: Grelha, pendurada na roldana.\n6: Manivela numa parede, ligada à roldana com corrente de ferro.",
                "1: 9 Forge Hearths in a square.\n2: Tuyere against the bed.\n3: Bellows against the tuyere.\n4: Pulley on the ceiling, up to 8 blocks above the bed.\n5: Grill, hung on the pulley.\n6: Crank on a wall, linked to the pulley with an iron chain.");
        g("forges.netherite.legend", "Monte como a forja comum, com Chãos de Netherita. O Fole Mecânico funciona com sinal de redstone. Para a lava, clique no leito com o balde.",
                "Build it like the normal forge, with Netherite Hearths. The Mechanical Bellows works with a redstone signal. For lava, click the bed with the bucket.");
        g("forges.one", "Forja 1x1", "1x1 Forge");
        g("forges.one.text", "Um Chão da Forja sozinho. Aceita cadinho pequeno ou 1 peça. Recebe 75% do calor, até 2.400 °C.",
                "One Forge Hearth alone. It takes the small crucible or 1 piece. It gets 75% of the heat, up to 2,400 °C.");
        g("forges.bed", "Forja 3x3: o Leito", "3x3 Forge: the Bed");
        g("forges.bed.text", "Junte 9 Chãos da Forja em 3x3. O combustível fica no meio, até 64 peças. Cabe 1 cadinho de qualquer tamanho ou 3 peças. Recebe todo o calor, até 3.500 °C.",
                "Put 9 Forge Hearths in a 3x3. The fuel goes in the middle, up to 64 pieces. It holds 1 crucible of any size or 3 pieces. It gets all the heat, up to 3,500 °C.");
        g("forges.grill", "Forja 3x3: a Grelha", "3x3 Forge: the Grill");
        g("forges.grill.text", "Coloque a Roldana no teto, até 8 blocos acima do leito. Clique nela com a Grelha. Ligue a Manivela à Roldana com corrente de ferro. Cada volta desce 1 bloco; agachado, sobe.",
                "Put the Pulley on the ceiling, up to 8 blocks above the bed. Click it with the Grill. Link the Crank to the Pulley with an iron chain. Each turn lowers it 1 block; sneaking raises it.");
        g("forges.grill.heat", "Logo acima da brasa: 110% do calor. Um bloco acima: 40%. Mais alto: nada. Máximo: 4.000 °C. Cabem 4 cadinhos de qualquer tamanho e 4 peças: sozinhos ficam no meio; com cadinhos, as peças vão para os cantos e os cadinhos para os lados. Cheia, tudo encolhe um pouco para caber. Tire o cadinho do leito antes de descer a grelha.",
                "Right over the embers: 110% of the heat. One block up: 40%. Higher: none. Maximum: 4,000 °C. It holds 4 crucibles of any size and 4 pieces: alone they sit in the middle; with crucibles, the pieces go to the corners and the crucibles to the sides. When full, everything shrinks a little to fit. Take the crucible off the bed before lowering the grill.");
        g("material.crucible_ceramic", "de cerâmica", "ceramic");
        g("material.crucible_refractory", "refratário", "refractory");
    }
}
