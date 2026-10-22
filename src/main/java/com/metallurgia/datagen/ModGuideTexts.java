package com.metallurgia.datagen;

import java.util.function.BiConsumer;

/**
 * Text of the Smith's Manual, in Portuguese and English (keys "guide.metallurgia.*").
 * "\n" starts a new paragraph. Numbers here describe the default config/data values.
 */
public final class ModGuideTexts {
    public static void add(BiConsumer<String, String> add, boolean pt) {
        String p = "guide.metallurgia.";
        add.accept("item.metallurgia.guide_book", pt ? "Manual do Ferreiro" : "Smith's Manual");
        add.accept(p + "index", pt ? "Índice" : "Contents");
        add.accept(p + "diagram.body", pt ? "Corpo" : "Body");
        add.accept(p + "diagram.base", pt ? "Base" : "Base");
        add.accept(p + "diagram.front", pt ? "Embaixo: frente do forno" : "Bottom row: furnace front");

        add.accept(p + "intro.title", pt ? "O Ciclo do Ferreiro" : "The Smith's Cycle");
        add.accept(p + "intro.1", pt
                ? "Bem-vindo, ferreiro! Este manual explica como transformar minério em peças de metal.\nO caminho: minerar, moldar a argila e queimar o molde, construir o forno, derreter o metal, abrir a torneira sobre o molde e retirar a peça quente com a tenaz."
                : "Welcome, smith! This manual explains how to turn ore into metal parts.\nThe path: mine, shape clay and fire the mold, build the furnace, melt the metal, open the faucet over the mold and take the hot piece out with tongs.");
        add.accept(p + "intro.2", pt
                ? "Em versões futuras chegam: fole, ligas, fornos de nível 2 a 5, bigorna com minigame de qualidade, têmpera, ferramentas, armas e armaduras forjadas.\nNo modo criativo, tudo está na aba Metallurgia."
                : "Coming in future versions: bellows, alloys, furnace levels 2 to 5, the anvil quality minigame, quenching, forged tools, weapons and armor.\nIn creative mode, everything is in the Metallurgia tab.");

        add.accept(p + "metals.title", pt ? "Metais e Minérios" : "Metals and Ores");
        add.accept(p + "metals.1", pt
                ? "Picareta de pedra: Estanho (Y 0 a 96), Zinco (Y 0 a 80) e Chumbo (Y -32 a 48).\nPicareta de ferro: Prata (Y -48 a 32) e Níquel (Y -48 a 16).\nPicareta de diamante: Cobalto, Titânio, Platina e Tungstênio (bem fundo, na ardosiabissal), Brasânio (Nether, na altura do mar de lava) e Umbrálio (só no bioma Deep Dark)."
                : "Stone pickaxe: Tin (Y 0 to 96), Zinc (Y 0 to 80) and Lead (Y -32 to 48).\nIron pickaxe: Silver (Y -48 to 32) and Nickel (Y -48 to 16).\nDiamond pickaxe: Cobalt, Titanium, Platinum and Tungsten (deep, in deepslate), Brasanium (Nether, at lava sea level) and Umbralium (Deep Dark biome only).");
        add.accept(p + "metals.2", pt
                ? "Picareta de netherite: Astrálio, nas ilhas externas do End.\nCada minério dá 1 minério bruto (Fortuna aumenta); Toque de Seda devolve o minério.\n9 pepitas = 1 lingote, 9 lingotes = 1 bloco, 9 minérios brutos = 1 bloco bruto."
                : "Netherite pickaxe: Astralium, on the outer End islands.\nEach ore drops 1 raw ore (Fortune adds more); Silk Touch keeps the ore block.\n9 nuggets = 1 ingot, 9 ingots = 1 block, 9 raw ores = 1 raw block.");
        add.accept(p + "metals.3", pt
                ? "Ferro, ouro e cobre funcionam como no Minecraft normal e também derretem no forno.\nO minério bruto ainda vai à fornalha comum, mas no forno de fundição rende mais: 120 mB em vez de 90."
                : "Iron, gold and copper work as in normal Minecraft and also melt in the furnace.\nRaw ore still works in a vanilla furnace, but the smelting furnace gives more: 120 mB instead of 90.");

        add.accept(p + "molten.title", pt ? "Metal Fundido" : "Molten Metal");
        add.accept(p + "molten.1", pt
                ? "Todo metal (e liga) tem versão fundida, com balde. A medida é o mB: 1 lingote = 90 mB, 1 pepita = 10 mB, 1 bloco = 810 mB, 1 balde = 1000 mB."
                : "Every metal (and alloy) has a molten form with a bucket. It is measured in mB: 1 ingot = 90 mB, 1 nugget = 10 mB, 1 block = 810 mB, 1 bucket = 1000 mB.");
        add.accept(p + "molten.2", pt
                ? "O metal fundido age como lava: brilha, espalha devagar (mais rápido no Nether), queima quem entra e pode incendiar madeira por perto.\nCom água, a fonte vira obsidiana e o fluxo vira pedregulho: o metal se perde!"
                : "Molten metal behaves like lava: it glows, spreads slowly (faster in the Nether), burns whoever steps in and can set nearby wood on fire.\nWith water, the source turns into obsidian and the flow into cobblestone: the metal is lost!");

        add.accept(p + "molds.title", pt ? "Moldes de Argila" : "Clay Molds");
        add.accept(p + "molds.1", pt
                ? "O molde dá a forma da peça. Faça uma Mesa de Modelagem:"
                : "The mold gives the piece its shape. Make a Shaping Table:");
        add.accept(p + "molds.2", pt
                ? "Ponha bolas de argila na mesa, escolha a forma na lista e retire o Molde Cru. Peças pequenas custam 1 argila; lingote, placa e cabeças de ferramenta, 2; espadas e hastes, 3; as armas grandes, 4.\nPara metais acima de 2.000 °C use Argila Refratária:"
                : "Put clay balls in the table, pick the shape from the list and take the Unfired Mold. Small parts cost 1 clay; ingot, plate and tool heads 2; swords and polearms 3; big weapons 4.\nFor metals above 2,000 °C use Refractory Clay:");
        add.accept(p + "molds.3", pt
                ? "Queime o molde cru na fornalha (10 s) ou na fogueira (30 s). O Molde de Cerâmica aguenta 10 fundições; o Refratário, 20."
                : "Fire the unfired mold in a furnace (10 s) or on a campfire (30 s). A Ceramic Mold lasts 10 castings; a Refractory one, 20.");

        add.accept(p + "furnace.title", pt ? "Forno de Fundição" : "Smelting Furnace");
        add.accept(p + "furnace.1", pt
                ? "As paredes do forno nível 1 são de Tijolos de Barro: faça Barro, queime até virar Tijolo de Barro e junte 4 num bloco. Depois faça o Controlador e a Boca de Fogo:"
                : "Level 1 furnace walls are Furnace Bricks: make Furnace Clay, fire it into Furnace Bricks and join 4 into a block. Then make the Controller and the Firebox:");
        add.accept(p + "furnace.2", pt
                ? "Base: 3x3 de blocos de tijolo, com a Boca de Fogo no meio de um lado. Em cima, de 1 a 3 anéis de 8 blocos com o centro vazio; um bloco do anel é o Controlador, virado para fora.\nClique no Controlador: se algo estiver errado, partículas vermelhas mostram o bloco e o chat explica."
                : "Base: 3x3 brick blocks, with the Firebox in the middle of one side. On top, 1 to 3 rings of 8 blocks with an empty center; one ring block is the Controller, facing outwards.\nClick the Controller: if something is wrong, red particles mark the block and the chat explains.");
        add.accept(p + "furnace.3", pt
                ? "Ponha combustível na Boca de Fogo (clique ou funil). Cada um esquenta até um limite: madeira 900 °C, carvão vegetal 1.150 °C, carvão 1.300 °C, coque 1.700 °C, vara de blaze 2.400 °C, pó de brasânio 3.000 °C."
                : "Put fuel in the Firebox (click or hopper). Each fuel heats up to a limit: wood 900 °C, charcoal 1,150 °C, coal 1,300 °C, coke 1,700 °C, blaze rod 2,400 °C, brasanium dust 3,000 °C.");
        add.accept(p + "furnace.4", pt
                ? "Cuidado: as paredes de barro aguentam 1.200 °C. Acima disso, a cada 10 segundos um tijolo racha, e um tijolo rachado quebra na vez seguinte. Se uma parede quebrar com metal dentro, o metal derrama!\nTroque os tijolos rachados por novos."
                : "Careful: furnace brick walls hold 1,200 °C. Above that, every 10 seconds a brick cracks, and a cracked brick breaks the next time. If a wall breaks with metal inside, the metal spills!\nReplace cracked bricks with new ones.");
        add.accept(p + "furnace.5", pt
                ? "Ponha os itens nos espaços da tela (3 por bloco oco). Cada metal só derrete acima do ponto de fusão: estanho 232 °C, chumbo 327 °C, zinco 420 °C, prata 962 °C, ouro 1.064 °C, cobre 1.085 °C. Mais quente = mais rápido.\nCapacidade: 1.000 mB por bloco oco."
                : "Put items in the screen's slots (3 per hollow block). Each metal melts only above its melting point: tin 232 °C, lead 327 °C, zinc 420 °C, silver 962 °C, gold 1,064 °C, copper 1,085 °C. Hotter = faster.\nCapacity: 1,000 mB per hollow block.");

        add.accept(p + "casting.title", pt ? "Torneira e Fundição" : "Faucet and Casting");
        add.accept(p + "casting.1", pt
                ? "Coloque a Torneira encostada numa parede do corpo do forno, virada para fora:"
                : "Place the Faucet against a wall of the furnace body, pointing outwards:");
        add.accept(p + "casting.2", pt
                ? "Coloque um Molde de Cerâmica no chão, logo abaixo da torneira. Na tela do forno, clique num metal do tanque para escolher qual sai (contorno branco). Clique na torneira para abrir: o metal escorre até encher o molde e a torneira fecha sozinha."
                : "Place a Ceramic Mold on the ground right below the faucet. In the furnace screen, click a metal in the tank to choose which one comes out (white outline). Click the faucet to open it: metal flows until the mold is full and the faucet closes itself.");
        add.accept(p + "casting.3", pt
                ? "O metal solidifica em 3 segundos e vira uma peça quente. Pegue com a Tenaz na mão (gasta 1 uso). Sem tenaz você se queima e a peça cai! Para carregar peças quentes, tenha uma tenaz no inventário."
                : "The metal solidifies in 3 seconds into a hot piece. Take it with Tongs in hand (1 use). Without tongs you get burned and the piece falls! To carry hot pieces, keep tongs in your inventory.");
        add.accept(p + "casting.4", pt
                ? "A peça esfria sozinha em 1 minuto: molde de lingote vira lingote, de pepita vira pepita; as outras formas viram peças para ferramentas e armas.\nMetais acima de 2.000 °C só saem em molde refratário. Agachado com a mão vazia, você recolhe um molde vazio."
                : "The piece cools by itself in 1 minute: an ingot mold gives an ingot, a nugget mold a nugget; other shapes give parts for tools and weapons.\nMetals above 2,000 °C need a refractory mold. Sneak with an empty hand to pick up an empty mold.");
    }

    private ModGuideTexts() {}
}
