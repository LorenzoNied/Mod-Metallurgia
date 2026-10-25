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
        k("metallurgia.crucible.not_meltable", "Isso não vai no cadinho: só minério bruto, triturado, lingote, pó de carvão e peças.",
                "That does not go in a crucible: only raw ore, crushed ore, ingots, coal dust and pieces.");
        k("metallurgia.crucible.hot", "Está quente! Pegue com a Tenaz.", "It is hot! Take it with Tongs.");
        k("metallurgia.hearth.full", "O Chão da Forja está cheio (8 peças).", "The hearth is full (8 pieces).");
        k("metallurgia.hearth.no_fuel", "Não há combustível para acender.", "There is no fuel to light.");
        k("metallurgia.hearth.burning", "Está queimando: espere apagar para tirar o combustível.", "It is burning: wait for it to go out to take the fuel back.");
        k("metallurgia.grill.none", "Não há grelha pendurada nesta roldana.", "No grill hangs from this pulley.");
        k("metallurgia.grill.chain_end", "A corrente acabou: a grelha desce no máximo 5 blocos.", "The chain ends here: the grill goes down 5 blocks at most.");
        k("metallurgia.grill.bottom", "A grelha já está encostada na brasa.", "The grill is already right over the embers.");
        k("metallurgia.grill.top", "A grelha já está lá em cima.", "The grill is already all the way up.");
        k("metallurgia.grill.full", "A grelha já tem 4 peças.", "The grill already holds 4 pieces.");
        k("metallurgia.crank.no_pulley", "A manivela precisa ficar encostada na Roldana.", "The crank must be fixed against the Pulley.");
        k("metallurgia.bellows.no_tuyere", "O fole precisa de uma Ventaneira encostada no Chão da Forja.", "The bellows need a Tuyere touching the Forge Hearth.");

        // ---- tooltips ----
        k("tooltip.metallurgia.crucible.capacity", "%s / %s mB · %s", "%s / %s mB · %s");
        k("tooltip.metallurgia.crucible.ceramic", "cerâmica, aguenta 1.800 °C", "ceramic, holds 1,800 °C");
        k("tooltip.metallurgia.crucible.refractory", "refratário, aguenta 4.000 °C", "refractory, holds 4,000 °C");
        k("tooltip.metallurgia.crucible.empty", "Vazio", "Empty");
        k("tooltip.metallurgia.crucible.metal", "%s: %s mB", "%s: %s mB");
        k("tooltip.metallurgia.crucible.cracks", "Rachado: %s de %s", "Cracked: %s of %s");
        k("tooltip.metallurgia.tongs.holding", "Segurando: %s", "Holding: %s");

        // ---- the Smith's Manual ----
        g("forge.title", "A Forja", "The Forge");
        g("forge.1", "O Chão da Forja é onde o fogo queima. Clique com combustível para empilhar até 8 peças (agachado: o monte todo).",
                "The Forge Hearth is where the fire burns. Click with fuel to pile up to 8 pieces (sneaking: the whole stack).");
        g("forge.2", "Acenda com isqueiro ou carga de fogo: o fogo passa para os chãos encostados. Queima uma peça por vez e fica cinza (tire com a pá). Água apaga. Pisar na brasa queima.",
                "Light it with flint and steel or a fire charge: the fire spreads to the hearths it touches. It burns one piece at a time and leaves ash (clear it with a shovel). Water puts it out. Stepping on the embers burns.");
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
        g("crucible.1", "Pequeno: 3 lingotes (ferramentas e lâminas curtas) · médio: 6 (armas grandes) · grande: 12 (placas de armadura e blocos). Cerâmica aguenta 1.800 °C; refratário, 4.000 °C.",
                "Small: 3 ingots (tools and short blades) · medium: 6 (big weapons) · large: 12 (armor plates and blocks). Ceramic holds 1,800 °C; refractory, 4,000 °C.");
        g("crucible.2", "Clique com minério bruto, triturado ou lingote (agachado: vários). Blocos não entram. Pó de carvão é o carbono do aço; peças e itens forjados voltam a metal. O bruto rende 90 mB e solta escória; triturado rende mais.",
                "Click with raw ore, crushed ore or ingots (sneaking: several). Blocks do not go in. Coal dust is the carbon for steel; pieces and forged items turn back into metal. Raw ore gives 90 mB and leaves slag; crushed ore gives more.");
        g("crucible.3", "Leve-o à forja. As peças derretem uma a uma e o metal aparece líquido; quando tudo derrete, ele borbulha.",
                "Take it to the forge. The pieces melt one by one and the metal shows liquid; when everything has melted, it bubbles.");
        g("crucible.4", "Quente, só com a Tenaz: clique no cadinho para segurar, clique no molde para despejar. Fora do fogo ele esfria e o metal endurece. Com a mão você se queima.",
                "Hot, only with Tongs: click the crucible to hold it, click a mold to pour. Out of the fire it cools and the metal sets. Bare hands get burned.");
        g("crucible.5", "Passou do limite? Ele racha (3 vezes) e estoura: perde o cadinho e o metal pega fogo. Água esfria na hora, mas pode rachar a cerâmica quente.",
                "Over its limit it cracks (3 times) and bursts: the crucible is lost and the metal sets fire. Water cools it at once, but may crack hot ceramic.");

        g("forges.title", "As Três Forjas", "The Three Forges");
        g("forges.one", "Forja 1x1", "1x1 Forge");
        g("forges.one.text", "Um Chão da Forja: só o cadinho pequeno, 75% do calor (até 2.400 °C).", "One Forge Hearth: small crucible only, 75% of the heat (up to 2,400 °C).");
        g("forges.slab", "Forja 3x3 com Laje", "3x3 Forge with Slab");
        g("forges.slab.text", "8 chãos em volta e a Laje de Aquecimento no meio: cadinho de qualquer tamanho ou uma peça para reaquecer. Calor = média dos 8 (até 3.500 °C).",
                "8 hearths around the Heating Slab: a crucible of any size or a piece to reheat. Heat = the average of the 8 (up to 3,500 °C).");
        g("forges.grill", "Forja 3x3 com Grelha", "3x3 Forge with Grill");
        g("forges.grill.text", "9 chãos. No teto, a Roldana (até 5 blocos acima); embaixo dela, a Grelha: a corrente aparece sozinha. A Manivela ao lado da roldana desce a grelha (agachado: sobe).",
                "9 hearths. On the ceiling, the Pulley (up to 5 blocks up); under it, the Grill: the chain hangs by itself. The Crank beside the pulley lowers the grill (sneaking: raises it).");
        g("forges.grill.heat", "Bem em cima da brasa a grelha tem 110% do calor; cada bloco mais alto, 25% a menos (até 4.000 °C). Cabe 1 cadinho e 4 peças.",
                "Right over the embers the grill gets 110% of the heat; each block higher, 25% less (up to 4,000 °C). It holds 1 crucible and 4 pieces.");
        g("material.crucible_ceramic", "de cerâmica", "ceramic");
        g("material.crucible_refractory", "refratário", "refractory");
    }
}
