package com.metallurgia.datagen;

import java.util.function.BiConsumer;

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
        g("forges.netherite", "Forja de Netherita: o mesmo chão da forja, sozinho ou nos 9 blocos, feito com 4 lingotes de netherita. Esquenta 10 vezes mais rápido, esfria 10 vezes mais devagar, e o cadinho nela esquenta e derrete 10 vezes mais rápido (12 vezes sobre lava). Só ela aceita balde de lava: forma uma camada de lava que acende sozinha, sem isqueiro, é o fogo mais quente (5.000 °C) e dura 2 minutos por balde. Água apaga e acaba com a lava. Chega a 3.750 °C na 1x1 e a 5.000 °C no leito e na grelha. Na forja de 9 blocos, vale só se os 9 forem de netherita.",
                "Netherite Forge: the same forge hearth, alone or in the 9 blocks, made with 4 netherite ingots. It heats 10 times faster, cools 10 times slower, and a crucible on it heats and melts 10 times faster (12 times over lava). Only it takes a lava bucket: it makes a layer of lava that lights by itself, with no flint, is the hottest fire (5,000 °C) and lasts 2 minutes a bucket. Water puts it out and ends the lava. It reaches 3,750 °C as a 1x1 and 5,000 °C in the bed and on the grill. In a 9-block forge, only when all nine are netherite.");
        g("bellows.mechanical", "Fole Mecânico: encoste na ventaneira como o fole e ligue redstone nele (alavanca, botão, relógio). Enquanto tiver sinal, ele bombeia sozinho uma vez por segundo e segura o fogo no máximo do fole.",
                "Mechanical Bellows: place it against the tuyere like the bellows and give it redstone (a lever, a button, a clock). While powered it pumps by itself once a second and keeps the fire at the bellows' best.");
        g("anvil.skill", "A partir do nível 5 de ferreiro, cada nível deixa a faixa de acerto da bigorna maior e o marcador mais lento (no nível 50: faixa quase o dobro e marcador quase na metade da velocidade).",
                "From smith level 5, each level makes the anvil's hit zone wider and the marker slower (at level 50: almost twice the zone, the marker at almost half speed).");
        k("block.metallurgia.forge_grill", "Grelha da Forja", "Forge Grill");
        k("block.metallurgia.forge_pulley", "Roldana", "Pulley");
        k("block.metallurgia.forge_crank", "Manivela", "Crank");
        k("block.metallurgia.tuyere", "Ventaneira", "Tuyere");
        String[][] sizes = {{"small", "Pequeno", "Small"}, {"medium", "Médio", "Medium"}, {"large", "Grande", "Large"}};
        for (String[] s : sizes) {
            k("block.metallurgia." + s[0] + "_crucible", "Cadinho " + s[1], s[2] + " Crucible");
            k("item.metallurgia." + s[0] + "_ceramic_crucible", "Cadinho " + s[1] + " de Cerâmica", s[2] + " Ceramic Crucible");
            k("item.metallurgia." + s[0] + "_refractory_crucible", "Cadinho " + s[1] + " Refratário", s[2] + " Refractory Crucible");
        }

        // ---- messages (over the hotbar) ----
        k("metallurgia.crucible.too_big", "Esse cadinho não cabe aqui: no Chão da Forja sozinho só vai o pequeno.", "This crucible does not fit here: a single hearth only takes the small one.");
        k("metallurgia.crucible.full", "O cadinho está cheio.", "The crucible is full.");
        k("metallurgia.crucible.not_meltable", "Isso não vai no cadinho: só minério bruto, triturado, lingote, carvão e peças.",
                "That does not go in a crucible: only raw ore, crushed ore, ingots, coal and pieces.");
        k("metallurgia.crucible.hot", "Está quente! Pegue com a Tenaz.", "It is hot! Take it with Tongs.");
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
        k("metallurgia.grill.full", "A grelha está cheia (3 cadinhos e 3 peças).", "The grill is full (3 crucibles and 3 pieces).");
        k("metallurgia.grill.no_room", "Esse cadinho não cabe mais na grelha: cabem 3 médios ou só 2 grandes.", "That crucible no longer fits on the grill: 3 medium or only 2 large fit.");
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
        com.metallurgia.forging.LegendWords.texts(ModForgeTexts::k);
        k(com.metallurgia.forging.LegendNames.SUN_KING_NAME, "Rapieira do Rei Sol", "Rapier of the Sun King");
        String[][] verses = {{"Em uma noite sem esperança;", "On a night without hope;"}, {"Em uma manhã sem luz;", "On a morning without light;"}, {"Há de levantar-se;", "He shall rise;"},
                {"Dos confins do horizonte;", "From the ends of the horizon;"}, {"O único e apenas ele;", "The one and only;"}, {"Rei Sol.", "Sun King."}};
        for (int i = 0; i < verses.length; i++) k(com.metallurgia.forging.LegendNames.SUN_KING_LINE + i, verses[i][0], verses[i][1]);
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
        g("mark.variation", "Peças Excelentes e Obras-Primas nunca saem iguais: a força e a durabilidade variam até 8% para mais ou para menos. A Obra-Prima ainda nasce com uma característica sorteada, escrita no item: Afiada, Leve, Reforçada, Veloz e outras.",
                "Excellent pieces and Masterworks never come out alike: strength and durability vary by up to 8% either way. A Masterwork is also born with a random trait, written on the item: Sharp, Nimble, Reinforced, Swift and others.");
        k("tooltip.metallurgia.crucible.refractory", "refratário, aguenta 5.000 °C", "refractory, holds 5,000 °C");
        k("tooltip.metallurgia.crucible.empty", "Vazio", "Empty");
        k("tooltip.metallurgia.crucible.metal", "%s: %s mB", "%s: %s mB");
        k("tooltip.metallurgia.crucible.cracks", "Rachado: %s de %s", "Cracked: %s of %s");
        k("tooltip.metallurgia.tongs.holding", "Segurando: %s", "Holding: %s");

        // ---- the Smith's Manual ----
        g("forge.title", "A Forja", "The Forge");
        g("forge.1", "O Chão da Forja é onde o fogo queima. Clique com combustível para empilhar até 8 peças (agachado: o monte todo).",
                "The Forge Hearth is where the fire burns. Click with fuel to pile up to 8 pieces (sneaking: the whole stack).");
        g("forge.2", "Acenda com isqueiro ou carga de fogo: o fogo passa para os chãos encostados. Queima uma peça por vez e fica cinza (tire com a pá). Água apaga. Ficar em cima da forja quente queima, mesmo agachado: a partir de 300 °C, 1 de dano por segundo, até 4; acima de 1.000 °C pega fogo.",
                "Light it with flint and steel or a fire charge: the fire spreads to the hearths it touches. It burns one piece at a time and leaves ash (clear it with a shovel). Water puts it out. Standing on a hot forge burns, even sneaking: from 300 °C, 1 damage a second, up to 4; above 1,000 °C you catch fire.");
        g("forge.3", "Combustível: madeira 1.100° · carvão e carvão vegetal 1.600° · coque 2.100° · vara de blaze 3.000° · pó de brasânio 3.600°. Quanto mais quente, mais rápido esquenta.",
                "Fuel: wood 1,100° · coal and charcoal 1,600° · coke 2,100° · blaze rod 3,000° · brasanium dust 3,600°. The hotter, the faster it heats.");
        g("forge.4", "Sozinho ele é a Forja 1x1: o cadinho pequeno vai em cima da brasa e chega a 75% do calor (no máximo 2.400 °C).",
                "Alone it is the 1x1 Forge: the small crucible sits on the embers and gets 75% of the heat (2,400 °C at most).");

        g("heat.title", "Cores do Calor", "Heat Colors");
        g("heat.1", "Não há termômetro: o ferreiro lê o calor pela cor da brasa, do cadinho e do metal.",
                "There is no thermometer: a smith reads the heat from the color of the embers, the crucible and the metal.");
        g("heat.2", "O metal derretido brilha forte. Se esfriar abaixo do ponto de fusão fica opaco e endurece. Compare a cor com a Tabela de Fusão.",
                "Molten metal glows bright. If it cools below its melting point it turns dull and sets. Compare the color with the Melting Table.");
        String[][] colors = {{"dark_red", "Vermelho escuro", "Dark red"}, {"cherry", "Vermelho cereja", "Cherry red"}, {"red", "Vermelho vivo", "Bright red"},
                {"orange", "Laranja", "Orange"}, {"yellow", "Amarelo", "Yellow"}, {"light_yellow", "Amarelo claro", "Light yellow"},
                {"white", "Branco", "White"}, {"blue_white", "Branco azulado", "Bluish white"}};
        for (String[] c : colors) g("heat.color." + c[0], c[1], c[2]);

        g("crucible.title", "O Cadinho", "The Crucible");
        g("crucible.1", "Pequeno: 3 lingotes (ferramentas e lâminas curtas) · médio: 6 (armas grandes) · grande: 12 (placas de armadura e blocos). Cerâmica aguenta 1.800 °C; refratário, 5.000 °C.",
                "Small: 3 ingots (tools and short blades) · medium: 6 (big weapons) · large: 12 (armor plates and blocks). Ceramic holds 1,800 °C; refractory, 5,000 °C.");
        g("crucible.2", "Clique com minério bruto, triturado ou lingote (agachado: vários). Blocos não entram. Carvão é o carbono do aço (na forja ele vira combustível: ponha no cadinho fora dela); peças e itens forjados voltam a metal. O bruto rende 90 mB e solta escória; triturado rende mais. Agachado com a mão vazia, você tira de volta a última peça que ainda não derreteu (quente: tenha a Tenaz no inventário).",
                "Click with raw ore, crushed ore or ingots (sneaking: several). Blocks do not go in. Coal is the carbon for steel (on the forge it is fuel: put it in the crucible away from it); pieces and forged items turn back into metal. Raw ore gives 90 mB and leaves slag; crushed ore gives more. Sneaking with an empty hand takes back the last piece that has not melted (hot: keep Tongs in your inventory).");
        g("crucible.3", "Leve-o à forja. As peças derretem uma a uma e o metal aparece líquido; quando tudo derrete, ele borbulha. Só derrete no fogo: no chão, por mais quente que esteja, o que é sólido continua sólido.",
                "Take it to the forge. The pieces melt one by one and the metal shows liquid; when everything has melted, it bubbles. It only melts in a fire: on the ground, however hot it is, what is solid stays solid.");
        g("crucible.4", "Quente, só com a Tenaz: clique no cadinho para segurar, clique no molde para despejar. Fora do fogo ele esfria e o metal endurece. Com a mão você se queima.",
                "Hot, only with Tongs: click the crucible to hold it, click a mold to pour. Out of the fire it cools and the metal sets. Bare hands get burned.");
        g("crucible.5", "Passou do limite? Ele racha (3 vezes) e estoura: perde o cadinho e o metal pega fogo. Água esfria na hora, mas pode rachar a cerâmica quente.",
                "Over its limit it cracks (3 times) and bursts: the crucible is lost and the metal sets fire. Water cools it at once, but may crack hot ceramic.");

        g("assembly.skill", "Montar fica mais fácil com a prática: do nível 5 de ferreiro em diante, cada nível deixa a faixa maior e o marcador mais lento. O martelo ajuda ainda mais: quanto melhor o metal e a pureza dele, maior a faixa e mais devagar tudo anda. Na armadura, os rebites ficam acesos por mais tempo; na arquearia, o tempo para acertar o ritmo aumenta.",
                "Assembling gets easier with practice: from smith level 5 on, each level makes the zone wider and the marker slower. The hammer helps even more: the better its metal and purity, the wider the zone and the slower everything goes. On armor the rivets stay lit longer; at the archery bench you get longer to hit the beat.");
        g("forges.title", "As Forjas", "The Forges");
        g("netherite_forge.title", "Forja de Netherita", "Netherite Forge");
        g("forges.build", "Como montar", "How to build it");
        g("forges.build.legend", "1: 9 Chãos da Forja em quadrado.\n2: Ventaneira encostada no leito.\n3: Fole encostado na ventaneira.\n4: Roldana no teto, até 8 blocos acima do leito.\n5: Grelha, pendurada na roldana.\n6: Manivela numa parede, ligada à roldana com corrente de ferro.",
                "1: 9 Forge Hearths in a square.\n2: Tuyere against the bed.\n3: Bellows against the tuyere.\n4: Pulley on the ceiling, up to 8 blocks above the bed.\n5: Grill, hung on the pulley.\n6: Crank on a wall, linked to the pulley with an iron chain.");
        g("forges.netherite.legend", "Montagem igual à da forja comum (1: 9 Chãos de Netherita). 3: o Fole Mecânico funciona sozinho com um sinal de redstone (bloco de redstone, alavanca) encostado nele. Para a lava, clique no leito com o balde.",
                "Built like the common forge (1: 9 Netherite Hearths). 3: the Mechanical Bellows work by themselves with a redstone signal (a redstone block, a lever) against them. For the lava, click the bed with the bucket.");
        g("forges.one", "Forja 1x1", "1x1 Forge");
        g("forges.one.text", "Um Chão da Forja: só o cadinho pequeno (ou 1 peça para reaquecer), 75% do calor (até 2.400 °C).",
                "One Forge Hearth: small crucible only (or 1 piece to reheat), 75% of the heat (up to 2,400 °C).");
        g("forges.bed", "Forja 3x3: o Leito", "3x3 Forge: the Bed");
        g("forges.bed.text", "9 Chãos da Forja em 3x3 viram um leito só: a borda de pedra fica por fora e o combustível vai num monte no meio (até 64 peças), clicando em qualquer parte. Um cadinho de qualquer tamanho (ou até 3 peças para reaquecer), só no meio, com todo o calor do leito (até 3.500 °C).",
                "9 Forge Hearths in a 3x3 become one bed: the stone rim goes round the outside and the fuel heaps in the middle (up to 64 pieces), clicking any part. One crucible of any size (or up to 3 pieces to reheat), in the middle only, with all the bed's heat (up to 3,500 °C).");
        g("forges.grill", "Forja 3x3: a Grelha", "3x3 Forge: the Grill");
        g("forges.grill.text", "No teto, a Roldana (até 8 blocos acima do leito). Clique na roldana com a Grelha: ela fica pendurada logo abaixo, presa na corrente. A Manivela pode ficar baixa, numa parede: clique nela com uma corrente de ferro e depois na roldana (até 8 blocos). Cada volta desce a grelha um bloco (agachado: sobe).",
                "On the ceiling, the Pulley (up to 8 blocks over the bed). Click the pulley with the Grill: it hangs right under it, on its chain. The Crank can stay low, on a wall: click it with an iron chain, then the pulley (up to 8 blocks). Each turn lowers the grill a block (sneaking: raises it).");
        g("forges.grill.heat", "Só esquenta perto da brasa: logo em cima, 110% do calor; um bloco acima, 40%; mais alto, nada (até 4.000 °C). Cabem 3 cadinhos médios (ou só 2 grandes), um em cada canto, e 3 peças no quarto canto. Abaixada, a grelha cobre o leito: tire o cadinho do meio antes de descê-la.",
                "It only heats close to the embers: right over them, 110% of the heat; one block higher, 40%; higher, nothing (up to 4,000 °C). It holds 3 medium crucibles (or only 2 large), one in each corner, and 3 pieces in the fourth corner. Lowered, the grill covers the bed: take the crucible out of the middle before lowering it.");
        g("material.crucible_ceramic", "de cerâmica", "ceramic");
        g("material.crucible_refractory", "refratário", "refractory");
    }
}
