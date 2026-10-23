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
                ? "Depois vêm o fole, as ligas, os fornos de nível 2 a 5, a bigorna (onde a pureza vira qualidade), a têmpera e a montagem de ferramentas, armas e armaduras forjadas.\nNo modo criativo, tudo está na aba Metallurgia."
                : "Then come the bellows, alloys, furnace levels 2 to 5, the anvil (where purity becomes quality), quenching and assembling forged tools, weapons and armor.\nIn creative mode, everything is in the Metallurgia tab.");

        add.accept(p + "intro.3", pt
                ? "Todos os blocos e ferramentas do mod são feitos na Bancada de Metalurgia, com grade 4x4. Ela é a única coisa (junto com este livro) feita na bancada comum:"
                : "Every block and tool of the mod is made in the Metalworking Table, with a 4x4 grid. It is the only thing (besides this book) made in the normal crafting table:");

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

        add.accept(p + "melting_table.title", pt ? "Tabela de Fusão" : "Melting Table");
        add.accept(p + "melting_table.1", pt
                ? "Temperatura de fusão e nível mínimo do forno:\nEstanho 232 °C (nv 1)\nChumbo 327 °C (nv 1)\nZinco 420 °C (nv 1)\nLatão 930 °C (nv 1)\nBronze 950 °C (nv 1)\nPrata 962 °C (nv 1)\nElectrum 1.000 °C (nv 1)\nOuro 1.064 °C (nv 1)\nCobre 1.085 °C (nv 1)"
                : "Melting point and minimum furnace level:\nTin 232 °C (lv 1)\nLead 327 °C (lv 1)\nZinc 420 °C (lv 1)\nBrass 930 °C (lv 1)\nBronze 950 °C (lv 1)\nSilver 962 °C (lv 1)\nElectrum 1,000 °C (lv 1)\nGold 1,064 °C (lv 1)\nCopper 1,085 °C (lv 1)");
        add.accept(p + "melting_table.2", pt
                ? "Aço 1.450 °C (nv 2)\nAço-níquel 1.450 °C (nv 2)\nNíquel 1.455 °C (nv 2)\nCobalto 1.495 °C (nv 2)\nFerro 1.538 °C (nv 2)\nTitânio 1.668 °C (nv 3)\nPlatina 1.768 °C (nv 3)\nBrasânio 2.600 °C (nv 4)\nCarbeto de tungstênio 2.870 °C (nv 4)\nUmbrálio 3.200 °C (nv 4)\nTungstênio 3.422 °C (nv 4)\nAurorita 3.600 °C (nv 5)\nAstrálio 3.800 °C (nv 5)\nLembre: sem soprador o fogo só chega a 60% do combustível!"
                : "Steel 1,450 °C (lv 2)\nNickel steel 1,450 °C (lv 2)\nNickel 1,455 °C (lv 2)\nCobalt 1,495 °C (lv 2)\nIron 1,538 °C (lv 2)\nTitanium 1,668 °C (lv 3)\nPlatinum 1,768 °C (lv 3)\nBrasanium 2,600 °C (lv 4)\nTungsten carbide 2,870 °C (lv 4)\nUmbralium 3,200 °C (lv 4)\nTungsten 3,422 °C (lv 4)\nAurorite 3,600 °C (lv 5)\nAstralium 3,800 °C (lv 5)\nRemember: without a blower the fire only reaches 60% of the fuel!");

        add.accept(p + "furnaces.title", pt ? "Os 5 Fornos" : "The 5 Furnaces");
        add.accept(p + "furnaces.intro", pt
                ? "O forno é sempre igual (base com boca de fogo, anéis de parede, controlador). O que muda é o bloco das paredes: ele decide o nível e a temperatura máxima. Acima dela as paredes racham."
                : "The furnace is always built the same way (base with firebox, rings of wall, controller). What changes is the wall block: it decides the level and the maximum temperature. Above it the walls crack.");
        add.accept(p + "furnaces.l1", pt ? "Nível 1: Tijolos de Barro" : "Level 1: Furnace Bricks");
        add.accept(p + "furnaces.l1.text", pt
                ? "Máximo 1.200 °C. Derrete estanho, chumbo, zinco, prata, ouro, cobre, bronze, latão e electrum."
                : "Up to 1,200 °C. Melts tin, lead, zinc, silver, gold, copper, bronze, brass and electrum.");
        add.accept(p + "furnaces.l2", pt ? "Nível 2: Tijolos comuns" : "Level 2: Bricks");
        add.accept(p + "furnaces.l2.text", pt
                ? "Máximo 1.600 °C. Os tijolos normais do Minecraft. Libera ferro, níquel, cobalto e aço."
                : "Up to 1,600 °C. The normal Minecraft bricks. Unlocks iron, nickel, cobalt and steel.");
        add.accept(p + "furnaces.l3", pt ? "Nível 3: Tijolos Refratários" : "Level 3: Refractory Bricks");
        add.accept(p + "furnaces.l3.text", pt
                ? "Máximo 2.200 °C. Argila refratária queimada vira tijolo refratário; 4 fazem um bloco. Libera titânio e platina."
                : "Up to 2,200 °C. Fired refractory clay becomes a refractory brick; 4 make a block. Unlocks titanium and platinum.");
        add.accept(p + "furnaces.l4", pt ? "Nível 4: Basalto do Nether" : "Level 4: Nether Basalt Bricks");
        add.accept(p + "furnaces.l4.text", pt
                ? "Máximo 3.500 °C. Basalto polido com pó de blaze. Libera brasânio, umbrálio, tungstênio e carbeto de tungstênio."
                : "Up to 3,500 °C. Polished basalt with blaze powder. Unlocks brasanium, umbralium, tungsten and tungsten carbide.");
        add.accept(p + "furnaces.l5", pt ? "Nível 5: Tijolos Astrais" : "Level 5: Astral Bricks");
        add.accept(p + "furnaces.l5.text", pt
                ? "Máximo 4.000 °C. Tijolo refratário + pepita de astrálio. Libera astrálio e aurorita."
                : "Up to 4,000 °C. Refractory brick + astralium nugget. Unlocks astralium and aurorite.");

        add.accept(p + "all_recipes.title", pt ? "Todas as Receitas" : "All Recipes");
        add.accept(p + "all_recipes.1", pt
                ? "Todas as receitas de blocos e ferramentas do mod, na Bancada de Metalurgia (4x4). Passe o mouse sobre um item para ver o nome."
                : "Every block and tool recipe of the mod, in the Metalworking Table (4x4). Hover over an item to see its name.");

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
                ? "As paredes do forno nível 1 são de Tijolos de Barro. O caminho completo, do barro ao bloco:"
                : "Level 1 furnace walls are Furnace Bricks. The whole path, from clay to block:");
        add.accept(p + "furnace.0", pt
                ? "Acima: o forno pronto. Metal derretido dentro, torneira na parede e o molde no chão, embaixo dela."
                : "Above: the finished furnace. Molten metal inside, faucet on the wall and the mold on the ground below it.");
        add.accept(p + "furnace.1a", pt
                ? "Passo 1. Misture 1 bola de argila com 1 areia na Bancada de Metalurgia: saem 2 Barros."
                : "Step 1. Mix 1 clay ball with 1 sand in the Metalworking Table: you get 2 Furnace Clay.");
        add.accept(p + "furnace.1b", pt
                ? "Passo 2. Queime cada Barro na fornalha comum: vira 1 Tijolo de Barro."
                : "Step 2. Fire each Furnace Clay in a normal furnace: it becomes 1 Furnace Brick.");
        add.accept(p + "furnace.1c", pt
                ? "Passo 3. Junte 4 tijolos em quadrado: 1 bloco de Tijolos de Barro. O forno 3x3 com 1 anel usa 16 blocos (64 tijolos)."
                : "Step 3. Put 4 bricks in a square: 1 Furnace Bricks block. A 3x3 furnace with 1 ring needs 16 blocks (64 bricks).");
        add.accept(p + "furnace.1d", pt
                ? "Passo 4. Faça o Controlador (a janela do forno) e a Boca de Fogo (onde vai o combustível):"
                : "Step 4. Make the Controller (the furnace window) and the Firebox (where the fuel goes):");
        add.accept(p + "diagram.fire", pt ? "forno" : "smelt");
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

        add.accept(p + "bellows.title", pt ? "Soprador e Fole" : "Blower and Bellows");
        add.accept(p + "bellows.1", pt
                ? "Sem ajuda, o fogo só chega a 60% da temperatura do combustível e esquenta devagar. O Soprador, ligado na redstone e encostado na base do forno por fora, leva o forno até 100% e esquenta 3x mais rápido."
                : "On its own, the fire only reaches 60% of the fuel temperature and heats slowly. The Blower, powered by redstone and placed against the outside of the furnace base, takes it to 100% and heats 3x faster.");
        add.accept(p + "bellows.2", pt
                ? "Os foles somam até +30% em cima disso. O Fole Manual funciona com cliques (o bônus cai se você parar); o Fole Mecânico sopra sozinho com redstone."
                : "Bellows add up to +30% on top of that. The Manual Bellows work by clicking (the bonus drops if you stop); the Mechanical Bellows blow by themselves with redstone.");

        add.accept(p + "alloys.title", pt ? "Ligas" : "Alloys");
        add.accept(p + "alloys.1", pt
                ? "Derreta dois metais juntos na proporção certa e o forno mistura sozinho a liga. Para o carbono do aço, use Pó de Carvão (10 mB cada):"
                : "Melt two metals together in the right proportion and the furnace mixes the alloy by itself. For the carbon in steel, use Coal Dust (10 mB each):");
        add.accept(p + "alloys.2", pt
                ? "Bronze: 85-92% cobre + 8-15% estanho.\nLatão: 60-70% cobre + 30-40% zinco.\nElectrum: 40-60% ouro + 40-60% prata.\nAço: 97-99% ferro + 1-3% carbono.\nAço-níquel: 85-95% aço + 5-15% níquel.\nCarbeto de tungstênio: 90-96% tungstênio + 4-10% carbono.\nAurorita: 70-80% astrálio + 20-30% platina."
                : "Bronze: 85-92% copper + 8-15% tin.\nBrass: 60-70% copper + 30-40% zinc.\nElectrum: 40-60% gold + 40-60% silver.\nSteel: 97-99% iron + 1-3% carbon.\nNickel steel: 85-95% steel + 5-15% nickel.\nTungsten carbide: 90-96% tungsten + 4-10% carbon.\nAurorite: 70-80% astralium + 20-30% platinum.");
        add.accept(p + "alloys.3", pt
                ? "Se todos os ingredientes estão no tanque mas fora da proporção, a tela do forno avisa qual liga quase deu certo. Ponha mais do metal que falta."
                : "If all ingredients are in the tank but out of proportion, the furnace screen tells you which alloy almost worked. Add more of the missing metal.");

        add.accept(p + "levels.title", pt ? "Níveis e Forno 5x5" : "Levels and the 5x5 Furnace");
        add.accept(p + "levels.1", pt
                ? "O forno também pode ter base 5x5 e até 4 anéis de 16 blocos. Cabe mais metal e mais itens, mas esquenta e esfria na metade da velocidade."
                : "The furnace can also have a 5x5 base and up to 4 rings of 16 blocks. It holds more metal and items, but heats and cools at half the speed.");
        add.accept(p + "levels.2", pt
                ? "O nível do forno é o da parede mais fraca:\n1 Tijolos de Barro, 1.200 °C\n2 Tijolos comuns, 1.600 °C\n3 Tijolos Refratários, 2.200 °C\n4 Tijolos de Basalto do Nether, 3.500 °C\n5 Tijolos Astrais, 4.000 °C"
                : "The furnace level is that of its weakest wall:\n1 Furnace Bricks, 1,200 °C\n2 Vanilla bricks, 1,600 °C\n3 Refractory Bricks, 2,200 °C\n4 Nether Basalt Bricks, 3,500 °C\n5 Astral Bricks, 4,000 °C");
        add.accept(p + "levels.3", pt
                ? "Cada metal pede um nível mínimo: níquel, cobalto, ferro e aço pedem 2; titânio e platina, 3; brasânio, umbrálio e tungstênio, 4; astrálio e aurorita, 5."
                : "Each metal needs a minimum level: nickel, cobalt, iron and steel need 2; titanium and platinum 3; brasanium, umbralium and tungsten 4; astralium and aurorite 5.");

        add.accept(p + "anvil.title", pt ? "Bigorna e Qualidade" : "Anvil and Quality");
        add.accept(p + "anvil.1", pt
                ? "Ponha a peça quente na Bigorna de Forja (com a tenaz) e clique com o Martelo de Ferreiro para abrir o minigame:"
                : "Put the hot piece on the Forging Anvil (with tongs) and click with the Smith's Hammer to open the minigame:");
        add.accept(p + "anvil.2", pt
                ? "Um marcador corre pela barra. Clique ou aperte Espaço quando ele estiver no amarelo: perfeito +8% de pureza, bom +3%, erro -5%. A peça começa com 10%. Metais mais duros têm zona menor; um martelo forjado aumenta a zona."
                : "A marker runs along the bar. Click or press Space when it is on the yellow: perfect +8% purity, good +3%, miss -5%. The piece starts at 10%. Harder metals have a smaller zone; a forged hammer makes it bigger.");
        add.accept(p + "anvil.3", pt
                ? "Cada golpe esfria a peça. Abaixo de 60% do ponto de fusão ela fica fria demais: ponha na Laje de Aquecimento em cima da parede do forno (até 3 vezes).\nQualidade pela pureza: Rústica até 19%, Comum 20%, Boa 50%, Excelente 75%, Obra-prima 95%."
                : "Each strike cools the piece. Below 60% of the melting point it is too cold: put it on a Heating Slab on top of the furnace wall (up to 3 times).\nQuality by purity: Rustic up to 19%, Common 20%, Good 50%, Excellent 75%, Masterwork 95%.");

        add.accept(p + "anvil.4", pt
                ? "Martelos: o básico é de cobre. Monte martelos forjados (cabeça de martelo + graveto) de qualquer metal: quanto melhor o metal, maior a zona, mais lento o marcador e, nos melhores, +1 ou +2 de pureza no perfeito.\nSequência: golpes perfeitos seguidos somam +1% nos atributos do item final (até +15%). Obra-prima ganha +1 de dano, +2 de mineração e +1 de armadura."
                : "Hammers: the basic one is copper. Assemble forged hammers (hammer head + stick) of any metal: the better the metal, the wider the zone, the slower the marker and, for the best ones, +1 or +2 purity on perfect strikes.\nStreak: perfect strikes in a row add +1% to the final item's stats (up to +15%). Masterwork gets +1 damage, +2 mining speed and +1 armor.");

        add.accept(p + "assembly.title", pt ? "Têmpera e Montagem" : "Quenching and Assembly");
        add.accept(p + "assembly.1", pt
                ? "Têmpera: com a peça ainda quente, clique num caldeirão com água. Ela esfria na hora e o item final ganha +10% de durabilidade."
                : "Quenching: while the piece is still hot, click a cauldron with water. It cools at once and the final item gets +10% durability.");
        add.accept(p + "assembly.2", pt
                ? "Na Bancada de Ferreiro, junte as peças frias:\nferramentas = cabeça + graveto\nespadas = lâmina + guarda + couro\nadagas = lâmina + couro\nhastes = cabeça + 2 gravetos"
                : "In the Smithing Bench, join the cold parts:\ntools = head + stick\nswords = blade + guard + leather\ndaggers = blade + leather\npolearms = head + 2 sticks");
        add.accept(p + "assembly.3", pt
                ? "O metal da peça principal decide os números; a qualidade os multiplica (durabilidade de x0,8 a x1,6). Uma picareta de ferro Comum é igual à vanilla."
                : "The main part's metal decides the numbers; quality multiplies them (durability from x0.8 to x1.6). A Common iron pickaxe equals the vanilla one.");

        add.accept(p + "weapons.title", pt ? "Armas" : "Weapons");
        add.accept(p + "weapons.1", pt
                ? "Espada longa: equilibrada, alcance maior.\nKatana: 25% de chance de crítico.\nRapieira: rápida, atravessa armadura.\nMontante: duas mãos, varredura larga.\nAdaga: dano x2 pelas costas.\nEstilete: na mão secundária, +1,5 de dano por golpe.\nFaca de arremesso: clique direito para lançar."
                : "Longsword: balanced, longer reach.\nKatana: 25% critical chance.\nRapier: fast, pierces armor.\nGreatsword: two-handed, wide sweep.\nDagger: x2 damage from behind.\nStiletto: in the off hand, +1.5 damage per hit.\nThrowing knife: right click to throw.");
        add.accept(p + "weapons.2", pt
                ? "Pique: alcance de lança.\nAlabarda: derruba da montaria.\nGlaive: alcance e varredura larga.\nMaça de flanges: atravessa armadura.\nMartelo de guerra: atordoa (lentidão).\nMachado de guerra: quebra escudos.\nArmas de duas mãos atacam 50% mais devagar com algo na outra mão."
                : "Pike: spear reach.\nHalberd: knocks riders off mounts.\nGlaive: reach and wide sweep.\nFlanged mace: pierces armor.\nWarhammer: stuns (slowness).\nWar axe: breaks shields.\nTwo-handed weapons attack 50% slower with something in the other hand.");
        add.accept(p + "weapons.3", pt
                ? "Metais especiais: brasânio põe fogo, prata dá dano x2 em mortos-vivos, umbrálio rouba 10% do dano como vida, chumbo empurra mais longe."
                : "Special metals: brasanium sets on fire, silver deals x2 damage to undead, umbralium steals 10% of the damage as health, lead knocks back further.");

        add.accept(p + "armor.title", pt ? "Armaduras" : "Armor");
        add.accept(p + "armor.1", pt
                ? "Armaduras = placas + rebites (pepitas de qualquer metal) + couro:\ncapacete 3 placas, 2 rebites, 1 couro\npeitoral 4 placas, 4 rebites, 2 couros\ncalças 4 placas, 4 rebites, 2 couros\nbotas 2 placas, 2 rebites, 1 couro"
                : "Armor = plates + rivets (nuggets of any metal) + leather:\nhelmet 3 plates, 2 rivets, 1 leather\nchestplate 4 plates, 4 rivets, 2 leather\nleggings 4 plates, 4 rivets, 2 leather\nboots 2 plates, 2 rivets, 1 leather");
        add.accept(p + "armor.2", pt
                ? "A armadura fica com a cor do metal. Titânio é leve e resistente, chumbo segura empurrões mas pesa, e prata protege contra mortos-vivos."
                : "Armor takes the metal's color. Titanium is light and tough, lead resists knockback but is heavy, and silver protects against undead.");

        add.accept(p + "recycling.title", pt ? "Reciclagem" : "Recycling");
        add.accept(p + "recycling.1", pt
                ? "Nada se perde no forno: ferramentas e armaduras de ferro, ouro e cobre derretem e devolvem metade dos lingotes. Peças fundidas voltam inteiras, e itens forjados velhos devolvem metade do metal da peça principal."
                : "Nothing is wasted in the furnace: iron, gold and copper tools and armor melt back into half of their ingots. Cast pieces come back whole, and old forged items give back half the metal of their main part.");
    }

    private ModGuideTexts() {}
}
