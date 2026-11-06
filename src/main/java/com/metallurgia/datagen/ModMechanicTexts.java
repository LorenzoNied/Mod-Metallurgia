package com.metallurgia.datagen;

import java.util.function.BiConsumer;

/**
 * Names, messages and manual chapters of the smithing mechanics: repair, sharpening, Damascus
 * steel, runes, shields, horse gear, villager orders and the chimney. Portuguese and English.
 */
public final class ModMechanicTexts {
    private static BiConsumer<String, String> out;
    private static boolean pt;

    public static void add(BiConsumer<String, String> add, boolean portuguese) {
        out = add;
        pt = portuguese;
        animations();

        // ---- ore processing: crusher and washing ----
        k("block.metallurgia.crusher", "Triturador", "Crusher");
        for (var entry : com.metallurgia.registry.ModItems.CRUSHED.keySet()) {
            k("item.metallurgia.crushed_" + entry.id(), "Minério de " + entry.portugueseName() + " Triturado", "Crushed " + entry.englishName() + " Ore");
        }
        k("metallurgia.crusher.empty", "Ponha minério bruto no triturador primeiro.", "Put raw ore in the crusher first.");
        g("crushing.title", "Triturar e Lavar", "Crushing and Washing");
        g("crushing.1", "Clique no Triturador com minério bruto para colocar. Depois clique com a mão vazia para girar a manivela: 4 voltas = 1 minério vira 2 triturados.",
                "Click the Crusher with raw ore to put it in. Then click with an empty hand to turn the crank: 4 turns = 1 ore becomes 2 crushed.");
        g("crushing.2", "Lave 2 triturados num caldeirão com água: 1 lingote e 4 ou 5 pepitas. Rende uns 50% a mais que derreter o minério bruto. Um baú ou funil embaixo do triturador recolhe tudo sozinho.",
                "Wash 2 crushed ore in a water cauldron: 1 ingot and 4 or 5 nuggets. About 50% more than melting the raw ore. A chest or hopper under the crusher collects everything by itself.");
        steps("anim_crushing",
                "1. Minério bruto no triturador", "1. Raw ore in the crusher",
                "2. Gire a manivela 4 vezes", "2. Turn the crank 4 times",
                "3. Saem 2 minérios triturados", "3. Out come 2 crushed ores",
                "4. Lave no caldeirão: lingote + pepitas", "4. Wash in a cauldron: ingot + nuggets");

        // ---- slag ----
        k("item.metallurgia.skimmer", "Escumadeira", "Skimmer");
        k("item.metallurgia.slag", "Escória", "Slag");
        k("item.metallurgia.wooden_handle", "Cabo de Madeira", "Wooden Handle");
        k("item.metallurgia.long_shaft", "Haste Longa", "Long Shaft");
        k("item.metallurgia.leather_grip", "Empunhadura de Couro", "Leather Grip");
        k("block.metallurgia.slag_bricks", "Tijolos de Escória", "Slag Bricks");
        k("gui.metallurgia.furnace.slag", "Escória: %s%% (peça sai com -%s de pureza; use a Escumadeira)", "Slag: %s%% (pieces lose %s purity; use the Skimmer)");
        k("metallurgia.skimmer.took", "Escória retirada! Sobrou %s%%", "Slag removed! %s%% left");
        k("metallurgia.skimmer.clean", "O metal está limpo, sem escória.", "The metal is clean, no slag.");
        g("slag.title", "Escória", "Slag");
        g("slag.1", "Minério bruto, minério e triturado soltam escória ao derreter (lingotes não). Passe o mouse no tanque do forno para ver quanto tem.",
                "Raw ore, ores and crushed ore leave slag when they melt (ingots do not). Hover over the furnace tank to see how much.");
        g("slag.2", "Cada 5% de escória tira 1 de pureza da próxima peça (até -20). Clique no controlador com a Escumadeira: tira 25% e vira Escória, que faz Tijolos de Escória.",
                "Every 5% of slag takes 1 purity from the next piece (up to -20). Click the controller with the Skimmer: it removes 25% and gives Slag, which makes Slag Bricks.");
        steps("anim_slag",
                "1. Escória boiando no metal", "1. Slag floating on the metal",
                "2. Escumadeira no controlador", "2. Skimmer on the controller",
                "3. Metal limpo + Escória", "3. Clean metal + Slag");

        // ---- forged arrows ----
        k("item.metallurgia.forged_arrow", "Flecha Forjada", "Forged Arrow");
        k("item.metallurgia.forged_arrow.named", "Flecha de %s", "%s Arrow");
        k("entity.metallurgia.forged_arrow", "Flecha Forjada", "Forged Arrow");
        g("arrows.title", "Flechas Forjadas", "Forged Arrows");
        g("arrows.1", "Funda uma Ponta de Flecha (molde novo, 20 mB). Na Bancada de Armas e Ferramentas: 1 ponta + 1 graveto + 1 pena = 4 flechas. Arco e besta atiram elas.",
                "Cast an Arrowhead (new mold, 20 mB). On the Weapon and Tool Bench: 1 head + 1 stick + 1 feather = 4 arrows. Bows and crossbows shoot them.");
        g("arrows.2", "Cada elemento dá um poder, mais forte quanto mais forte o metal (nível 1 a 6, fusões 7). Fogo explode e quebra blocos · Raio chama um raio · Gelo congela (do nível 5, tudo em volta) · Luz cega e queima mortos-vivos · Sombra dá Murchar e cura você · Água puxa o alvo até você.",
                "Each element gives a power, stronger the stronger the metal (level 1 to 6, fusions 7). Fire explodes and breaks blocks · Lightning calls down lightning · Ice freezes (from level 5, everything around) · Light blinds and burns undead · Shadow withers and heals you · Water pulls the target to you.");
        g("arrows.3", "Vento joga tudo em volta longe · Terra derruba e deixa lento · Vida cura você e os jogadores perto · Sangue faz sangrar · Arcano persegue o alvo · Vontade se divide em 3 flechas (5 do nível 5). Sem elemento, atravessa 1 a 3 criaturas. Cuidado: explosão, raio e vento pegam você também.",
                "Wind throws everything around away · Earth knocks down and slows · Life heals you and the players near you · Blood makes the target bleed · Arcane seeks the target · Will splits into 3 arrows (5 from level 5). With no element it goes through 1 to 3 creatures. Careful: explosions, lightning and gusts hit you too.");
        steps("anim_arrows",
                "1. Ponta + graveto + pena", "1. Head + stick + feather",
                "2. 4 Flechas Forjadas", "2. 4 Forged Arrows",
                "3. Ponta de brasânio: flecha de fogo!", "3. Brasanium head: fire arrow!");

        // ---- chainmail ----
        k("block.metallurgia.drawplate", "Fieira", "Drawplate");
        k("guide.metallurgia.special.mail_coif", "Leve: +2% de velocidade", "Light: +2% speed");
        k("guide.metallurgia.special.mail_shirt", "Leve: +2% de velocidade", "Light: +2% speed");
        k("guide.metallurgia.special.mail_leggings", "Leve: +2% de velocidade", "Light: +2% speed");
        k("guide.metallurgia.special.mail_boots", "Leve: +2% de velocidade", "Light: +2% speed");
        g("chainmail.title", "Cota de Malha", "Chainmail");
        g("chainmail.1", "Clique na Fieira com um lingote: 4 arames. Clique com um arame: 2 anéis de malha. Funciona com qualquer metal.",
                "Click the Drawplate with an ingot: 4 wires. Click it with a wire: 2 mail rings. Works with any metal.");
        g("chainmail.2", "Na Bancada de Armadura, anéis + couro fazem a cota de malha (no minigame, os anéis vão se ligando um no outro). Protege 65% da armadura de placas, mas cada peça dá +2% de velocidade.",
                "On the Armor Bench, rings + leather make chainmail (in the minigame, the rings link up one by one). It protects 65% of plate armor, but each piece gives +2% speed.");
        steps("anim_chainmail",
                "1. Lingote na Fieira", "1. Ingot on the Drawplate",
                "2. Sai arame", "2. Out comes wire",
                "3. Arame vira anéis de malha", "3. Wire becomes mail rings");

        // ---- temper colors ----
        k("temper.metallurgia.straw", "Palha", "Straw");
        k("temper.metallurgia.bronze", "Bronze", "Bronze");
        k("temper.metallurgia.purple", "Roxo", "Purple");
        k("temper.metallurgia.blue", "Azul", "Blue");
        k("tooltip.metallurgia.tempering", "Revenindo: cor %s", "Tempering: %s color");
        k("tooltip.metallurgia.tempering.hint", "Clique direito para travar a cor", "Right-click to lock the color");
        k("tooltip.metallurgia.temper", "Revenido %s: %s%% de força, %s%% de durabilidade", "%s temper: %s%% strength, %s%% durability");
        k("metallurgia.temper.locked", "Cor travada: %s", "Color locked: %s");
        g("tempering.title", "Revenimento", "Tempering");
        g("tempering.1", "Com a peça já forjada, reaqueça e jogue na água de novo: ela endurece e muda de cor a cada 5 segundos: palha, bronze, roxo, azul. Clique direito com ela na mão para travar a cor.",
                "Once the piece is forged, reheat it and plunge it into water again: it hardens and changes color every 5 seconds: straw, bronze, purple, blue. Right-click while holding it to lock the color.");
        g("tempering.2", "Palha: +8% de dano e armadura, -15% de durabilidade · Bronze: +4% / -5% · Roxo: +5% de durabilidade · Azul: -4% de dano, +15% de durabilidade. Sem travar, fica azul.",
                "Straw: +8% damage and armor, -15% durability · Bronze: +4% / -5% · Purple: +5% durability · Blue: -4% damage, +15% durability. Not locked, it ends blue.");
        steps("anim_tempering",
                "Palha: mais dura, corta mais", "Straw: harder, cuts more",
                "Bronze: um pouco mais dura", "Bronze: a bit harder",
                "Roxo: equilibrada", "Purple: balanced",
                "Azul: flexível, dura mais", "Blue: flexible, lasts longer");

        // ---- maker's mark and legendary names ----
        k("tooltip.metallurgia.forger", "Forjada por %s", "Forged by %s");
        k("legend.metallurgia.name", "%s %s", "%s %s");
        String[][] epithets = {
                {"do Inverno Antigo", "of the Ancient Winter"}, {"do Último Juramento", "of the Last Oath"}, {"do Rei Caído", "of the Fallen King"},
                {"da Aurora Rubra", "of the Crimson Dawn"}, {"da Tempestade", "of the Storm"}, {"do Lobo Cinzento", "of the Grey Wolf"},
                {"da Chama Eterna", "of the Eternal Flame"}, {"da Sombra Silenciosa", "of the Silent Shadow"}, {"da Montanha", "of the Mountain"},
                {"da Estrela Partida", "of the Broken Star"}, {"do Dragão Adormecido", "of the Sleeping Dragon"}, {"da Maré Negra", "of the Black Tide"},
                {"do Primeiro Ferreiro", "of the First Smith"}, {"da Coroa de Ferro", "of the Iron Crown"}, {"do Juramento de Sangue", "of the Blood Oath"},
                {"da Última Luz", "of the Last Light"}};
        for (int i = 0; i < epithets.length; i++) k("legend.metallurgia.epithet." + i, epithets[i][0], epithets[i][1]);
        String[][] stories = {
                {"Dizem que foi temperada na neve de um pico sem nome.", "They say it was quenched in the snow of a nameless peak."},
                {"O martelo cantou mil vezes antes de ela nascer.", "The hammer sang a thousand times before it was born."},
                {"Nenhum rei a empunhou que não tenha vencido.", "No king who wielded it ever lost."},
                {"Brilha quando o perigo está perto.", "It gleams when danger is near."},
                {"Feita numa noite de tempestade, com fogo de raio.", "Made on a stormy night, with fire from lightning."},
                {"O ferreiro guardou um pouco da alma nela.", "The smith kept a little of his soul in it."},
                {"Atravessou três guerras e nunca perdeu o fio.", "It went through three wars and never lost its edge."},
                {"Os anões juram que foi roubada de suas forjas.", "The dwarves swear it was stolen from their forges."}};
        for (int i = 0; i < stories.length; i++) k("legend.metallurgia.story." + i, stories[i][0], stories[i][1]);
        g("mark.title", "Marca do Ferreiro", "Smith's Mark");
        g("mark.1", "Tudo que você monta nas bancadas (Armas, Armadura, Arqueiro) leva o seu nome: «Forjada por você».",
                "Everything you assemble at the benches (Weapons, Armor, Archery) carries your name: «Forged by you».");
        g("mark.2", "Obras-primas (pureza alta) ganham um nome lendário em dourado, como «Espada Longa do Inverno Antigo», e uma frase de história.",
                "Masterworks (high purity) get a legendary golden name, like «Longsword of the Ancient Winter», and a line of story.");
        steps("anim_masterwork",
                "1. Peça montada na bancada", "1. Piece assembled on the bench",
                "2. Pureza de obra-prima...", "2. Masterwork purity...",
                "3. Ganha um nome lendário!", "3. It gets a legendary name!");

        // ---- smith skill ----
        k("gui.metallurgia.forging.skill", "Ferreiro nível %s", "Smith level %s");
        k("metallurgia.skill.level_up", "Você subiu para ferreiro nível %s!", "You reached smith level %s!");
        k("metallurgia.skill.critical", "Golpe crítico! Pureza em dobro", "Critical strike! Double purity");
        k("metallurgia.skill.perk.10", "Nível 10: às vezes o conserto não gasta pepita.", "Level 10: repairs sometimes use no nugget.");
        k("metallurgia.skill.perk.20", "Nível 20: +1 de pureza nos golpes perfeitos.", "Level 20: +1 purity on perfect strikes.");
        k("metallurgia.skill.perk.30", "Nível 30: golpes críticos (pureza em dobro).", "Level 30: critical strikes (double purity).");
        k("metallurgia.skill.perk.40", "Nível 40: +10% de durabilidade no que você forja.", "Level 40: +10% durability on what you forge.");
        k("metallurgia.skill.perk.50", "Nível 50: Grão-Mestre Ferreiro! +1 de pureza a mais.", "Level 50: Grandmaster Smith! Another +1 purity.");
        g("skill.title", "Habilidade de Ferreiro", "Smithing Skill");
        g("skill.1", "Você ganha experiência de ferreiro com golpes bons e perfeitos na bigorna e a cada peça montada (metal difícil e obra-prima dão mais). O nível aparece na tela da bigorna, de 1 a 50.",
                "You gain smithing experience from good and perfect strikes on the anvil and for every item assembled (hard metals and masterworks give more). Your level shows on the anvil screen, 1 to 50.");
        g("skill.2", "Cada nível: +0,5% em todos os status do que você forja e zona da bigorna maior.\nNível 10: conserto às vezes sem gastar pepita\nNível 20: +1 de pureza no perfeito\nNível 30: golpe crítico (pureza em dobro)\nNível 40: +10% de durabilidade\nNível 50: Grão-Mestre, +1 de pureza a mais",
                "Every level: +0.5% to all stats of what you forge and a wider anvil zone.\nLevel 10: repairs sometimes free\nLevel 20: +1 purity on perfect\nLevel 30: critical strikes (double purity)\nLevel 40: +10% durability\nLevel 50: Grandmaster, another +1 purity");
        steps("anim_skill",
                "1. Martele bem: ganha experiência", "1. Hammer well: gain experience",
                "2. Sobe de nível de ferreiro", "2. Level up as a smith",
                "3. Suas peças saem melhores", "3. Your items come out better");

        // ---- decorative metalwork ----
        for (var kind : com.metallurgia.registry.ModDecor.Kind.values()) {
            for (var metal : com.metallurgia.registry.ModDecor.BLOCKS.get(kind).keySet()) {
                k("block.metallurgia." + kind.blockId(metal), String.format(kind.portuguese, metal.portugueseName()), String.format(kind.english, metal.englishName()));
            }
        }
        for (var metal : com.metallurgia.registry.ModDecor.TAPESTRIES.keySet()) {
            k("block.metallurgia." + metal.id() + "_tapestry", "Estandarte de " + metal.portugueseName(), metal.englishName() + " Banner");
        }
        g("decor.3", "Estandartes: 5 lãs + 1 pepita do metal = 2 estandartes com o símbolo do metal, na cor dele. Pendure numa parede.",
                "Banners: 5 wool + 1 nugget of the metal = 2 banners with the metal's emblem, in its color. Hang them on a wall.");
        g("decor.title", "Forja Decorativa", "Decorative Metalwork");
        g("decor.1", "Moldes novos: Grade, Elo de Corrente, Armação de Lanterna e Portão. Funda no metal que quiser.",
                "New molds: Bars, Chain Link, Lantern Frame and Gate. Cast them in any metal you like.");
        g("decor.2", "Na Bancada de Armas e Ferramentas: 1 grade = 8 Grades · 1 elo = 2 Correntes · 1 armação + 1 tocha = 1 Lanterna · 1 portão + 2 gravetos = 1 Portão. Cada bloco fica com a cor do metal.",
                "On the Weapon and Tool Bench: 1 bars piece = 8 Bars · 1 link = 2 Chains · 1 frame + 1 torch = 1 Lantern · 1 gate piece + 2 sticks = 1 Gate. Each block has its metal's color.");
        steps("anim_decor",
                "Grades", "Bars",
                "Correntes", "Chains",
                "Lanternas", "Lanterns",
                "Portões", "Gates");

        // ---- archery ----
        k("block.metallurgia.archery_bench", "Bancada de Arqueiro", "Archery Bench");
        k("item.metallurgia.forged_bow", "Arco Forjado", "Forged Bow");
        k("item.metallurgia.forged_bow.named", "Arco de %s", "%s Bow");
        k("item.metallurgia.forged_crossbow", "Besta Forjada", "Forged Crossbow");
        k("item.metallurgia.forged_crossbow.named", "Besta de %s", "%s Crossbow");
        // ---- weapon and tool skills ----
        String[][] skills = {
                {"longsword", "Giro Cortante", "Spinning Slash"}, {"katana", "Avanço (segure: Iaijutsu)", "Dash (hold: Iaijutsu)"},
                {"rapier", "Estocada Relâmpago", "Lightning Thrust"}, {"greatsword", "Onda de Lâmina", "Blade Wave"},
                {"dagger", "Passo Sombrio", "Shadow Step"}, {"stiletto", "Passo Sombrio", "Shadow Step"}, {"cleaver", "Golpe do Açougueiro", "Butcher's Chop"},
                {"pike", "Investida", "Charge"}, {"lance", "Investida", "Charge"}, {"halberd", "Varredura Crescente", "Crescent Sweep"},
                {"glaive", "Varredura Crescente", "Crescent Sweep"}, {"flanged_mace", "Terremoto", "Earthquake"}, {"warhammer", "Terremoto", "Earthquake"},
                {"war_axe", "Giro Berserker", "Berserk Spin"}, {"double_blade", "Redemoinho", "Whirlwind"},
                {"scythe", "Círculo Ceifador", "Reaping Circle"}, {"trident", "Chamado da Tempestade", "Call of the Storm"},
                {"shield", "Investida com Escudo", "Shield Bash"}};
        for (String[] s : skills) k("skill.metallurgia." + s[0], s[1], s[2]);
        for (var element : com.metallurgia.skill.Element.values()) k("element.metallurgia." + element.id, element.portuguese, element.english);
        k("tooltip.metallurgia.skill", "Segure o clique esquerdo: %s · %s", "Hold left-click: %s · %s");
        k("skill.metallurgia.crossbow", "Virote Explosivo", "Exploding Bolt");
        k("tooltip.metallurgia.signature", "Poder exclusivo: %s", "Exclusive power: %s");
        k("tooltip.metallurgia.bow_charge", "Segure 3 s: círculo mágico e tiro de %s", "Hold 3 s: magic circle and a %s shot");
        k("tooltip.metallurgia.tool_area", "Em pé: minera em área (agachado: 1 bloco)", "Standing: mines an area (sneaking: 1 block)");
        String[][] signatures = {
                {"ignite", "Meteoro", "Meteor"}, {"glacite", "Prisão de Gelo", "Ice Prison"}, {"umbrite", "Buraco Negro", "Black Hole"},
                {"solarite", "Pilar Solar", "Solar Pillar"}, {"fulgurite", "Raio em Cadeia", "Chain Lightning"}, {"abyssite", "Maremoto", "Tidal Wave"},
                {"resolvite", "Vontade Inquebrável", "Unbreakable Will"}, {"couragite", "Grito de Guerra", "War Cry"}, {"furorite", "Fúria", "Frenzy"},
                {"esperite", "Pulso de Esperança", "Pulse of Hope"}, {"vaporite", "Explosão de Vapor", "Steam Blast"}, {"eclipsite", "Eclipse", "Eclipse"},
                {"tempestite", "Tempestade", "Storm"}, {"ethereal_crystal", "Fase Etérea", "Ethereal Phase"}, {"blood_crystal", "Nova de Sangue", "Blood Nova"},
                {"void_crystal", "Fenda do Vazio", "Void Rift"}, {"solar_crystal", "Explosão Solar", "Sunburst"}, {"glacial_crystal", "Nevasca", "Blizzard"},
                {"spirit_crystal", "Espíritos Guardiões", "Guardian Spirits"}};
        for (String[] s : signatures) k("signature.metallurgia." + s[0], s[1], s[2]);
        g("combat.title", "Combate", "Combat");
        g("combat.1", "As armas forjadas atacam como no Minecraft: clique para golpear; o golpe forte sai quando a barra de ataque enche. Cada acerto com força total deixa um rastro na cor do elemento da arma e treme a tela (mais forte nas armas pesadas).",
                "Forged weapons attack like in Minecraft: click to strike; the strong blow comes when the attack bar is full. Every full-strength hit leaves a trail in the color of the weapon's element and shakes the screen (harder with heavy weapons).");
        g("combat.2", "Habilidade: segure o clique esquerdo (sem mirar num bloco). Uma barrinha aparece embaixo da mira: cinza enquanto carrega, azul quando já pode soltar (1 segundo) e rosa quando está carregada (2,5 segundos, a versão mais forte). Solte para usar. Vale para as armas, o escudo e a besta. No arco, a barrinha enche enquanto você puxa a corda, até o tiro especial.",
                "Skill: hold left-click (not aiming at a block). A small bar shows under the crosshair: gray while charging, blue when you can let go (1 second) and pink when charged (2.5 seconds, the stronger version). Let go to use it. It works for weapons, the shield and the crossbow. With the bow, the bar fills while you draw, up to the special shot.");
        g("skills.title", "Habilidades", "Skills");
        g("skills.1", "Toda arma forjada tem uma habilidade: segure o clique esquerdo por 1 segundo e solte (a barrinha embaixo da mira mostra a carga). Segurando 2,5 segundos sai a versão carregada (mais forte). Depois a arma descansa alguns segundos (aparece na barra). O metal dá o elemento: Fogo queima, Gelo congela, Raio chama raios, Luz atira laser, Sombra abre buraco negro, Água empurra, Vento joga para cima, Terra treme, Vida cura, Sangue rouba vida, Arcano dá dano mágico, Vontade dá escudo.",
                "Every forged weapon has a skill: hold left-click for 1 second and let go (the bar under the crosshair shows the charge). Held for 2.5 seconds it is the charged version (stronger). Then the weapon rests a few seconds (shown on the hotbar). The metal gives the element: Fire burns, Ice freezes, Lightning calls bolts, Light shoots lasers, Shadow opens a black hole, Water pushes, Wind throws up, Earth shakes, Life heals, Blood steals life, Arcane deals magic damage, Will gives a shield.");
        g("skills.2", "Katana: avanço; segurando, Iaijutsu (corte em linha). Espada Longa: giro. Montante: onda de lâmina. Rapieira: estocada tripla. Adagas: Passo Sombrio. Maças e martelos: terremoto. Machados, mangual e lâmina dupla: giro. Foice: rouba vida. Lanças: investida. Tridente: tempestade. Escudo: investida.",
                "Katana: dash; holding, Iaijutsu (a cut in a line). Longsword: spin. Greatsword: blade wave. Rapier: triple thrust. Daggers: Shadow Step. Maces and hammers: earthquake. Axes, flail and double blade: spin. Scythe: steals life. Spears: charge. Trident: storm. Shield: bash.");
        g("skills.3", "Arco: puxe por 3 segundos e um círculo mágico se forma; solte para o tiro do elemento (bola de fogo, raio, laser, estilhaços de gelo, mísseis arcanos...).",
                "Bow: draw for 3 seconds and a magic circle forms; let go for the element's shot (fireball, lightning, laser, ice shards, arcane missiles...).");
        g("skills.4", "Metais mágicos e cristais têm um poder exclusivo a mais: Ignita = meteoro, Glaciar = prisão de gelo, Umbrita = buraco negro, Solarita = pilar solar, Fulgurita = raio em cadeia, Abissita = maremoto, Vontadita = vontade inquebrável, Coragita = grito de guerra, Furorita = fúria, Esperita = pulso de esperança, Vaporita = vapor, Eclipsita = eclipse, Tempestita = tempestade, Etéreo = fase etérea, Sangue = nova de sangue, Vazio = fenda, Solar = explosão solar, Glacial = nevasca, Espiritual = lobos espirituais.",
                "Magic metals and crystals have one more, exclusive power: Ignite = meteor, Glacite = ice prison, Umbrite = black hole, Solarite = solar pillar, Fulgurite = chain lightning, Abyssite = tidal wave, Resolvite = unbreakable will, Couragite = war cry, Furorite = frenzy, Esperite = pulse of hope, Vaporite = steam, Eclipsite = eclipse, Tempestite = storm, Ethereal = ethereal phase, Blood = blood nova, Void = rift, Solar = sunburst, Glacial = blizzard, Spirit = spirit wolves.");
        g("skills.5", "Ferramentas (em pé; agachado minera 1 bloco) crescem com o nível do metal. Nível 1-2: só mais rápidas. Nível 3: 3x3, veio de minério e árvore inteira. Nível 4: veio e árvore maiores e Pressa I segurando. Nível 5: 3x3 com 2 de profundidade, Pressa II e +1 de Fortuna na picareta. Nível 6 e lendárias: 5x5 com 2 de profundidade, +2 de Fortuna e visão noturna no subterrâneo.",
                "Tools (standing; sneaking mines 1 block) grow with their metal's level. Level 1-2: only faster. Level 3: 3x3, the ore vein and the whole tree. Level 4: bigger vein and tree, and Haste I while held. Level 5: 3x3 two deep, Haste II and +1 Fortune on the pickaxe. Level 6 and legendary: 5x5 two deep, +2 Fortune and night vision underground.");
        g("skills.6", "Pá: a mesma área da picareta. Enxada: colhe em volta (3x3; 5x5 nas lendárias) e replanta, com 10/20/30% de chance de colheita extra nos níveis 4/5/6. Elemento: Fogo derrete o que minera, Sombra pega o minério inteiro, Vida dá colheita extra, Terra minera 30% mais rápido.",
                "Shovel: the same area as the pickaxe. Hoe: harvests around (3x3; 5x5 for legendary) and replants, with a 10/20/30% chance of an extra crop at levels 4/5/6. Element: Fire smelts what it mines, Shadow takes the whole ore, Life gives extra crops, Earth mines 30% faster.");

        g("skills.7", "Botão direito com a ferramenta (no ar, ou num bloco onde ela não faz nada) liga a habilidade por 20 s; depois ela descansa 60 s. Picareta: Eficiência 3 a 10 e, do nível 3 em diante, Fortuna I a IV. Machado: Eficiência e árvores 2x maiores (3x no nível 6). Pá: Eficiência e área 3x3 (5x5 do nível 5). Enxada: +1 a +3 colheitas por planta e área de 3x3 até 9x9.",
                "Right-click with the tool (in the air, or on a block it does nothing to) turns its skill on for 20 s; then it rests 60 s. Pickaxe: Efficiency 3 to 10 and, from level 3, Fortune I to IV. Axe: Efficiency and trees 2x bigger (3x at level 6). Shovel: Efficiency and a 3x3 area (5x5 from level 5). Hoe: +1 to +3 crops per plant and an area from 3x3 up to 9x9.");
        k("metallurgia.tool_skill.plain", "Habilidade ativa por 20 s: Eficiência %s", "Skill on for 20 s: Efficiency %s");
        k("metallurgia.tool_skill.pickaxe", "Habilidade ativa por 20 s: Eficiência %s, Fortuna %s", "Skill on for 20 s: Efficiency %s, Fortune %s");
        k("metallurgia.tool_skill.axe", "Habilidade ativa por 20 s: Eficiência %s, árvores %sx maiores", "Skill on for 20 s: Efficiency %s, trees %sx bigger");
        k("metallurgia.tool_skill.shovel", "Habilidade ativa por 20 s: Eficiência %s, área %s", "Skill on for 20 s: Efficiency %s, %s area");
        k("metallurgia.tool_skill.hoe", "Habilidade ativa por 20 s: +%s colheitas, área %s", "Skill on for 20 s: +%s crops, %s area");
        k("metallurgia.tool_skill.off", "A habilidade da ferramenta acabou.", "The tool's skill has ended.");
        k("metallurgia.tool_skill.ready", "A habilidade da ferramenta está pronta de novo.", "The tool's skill is ready again.");
        k("metallurgia.tool_skill.wait", "A habilidade volta em %s s.", "The skill is back in %s s.");

        // ---- gems ----
        k("block.metallurgia.lapidary_table", "Mesa de Lapidação", "Lapidary Table");
        k("item.metallurgia.chisel", "Cinzel", "Chisel");
        k("lapidary.metallurgia.empty", "Coloque pedras brutas na mesa primeiro", "Put rough gems on the table first");
        k("lapidary.metallurgia.need", "Precisa de %s pedras para: %s", "Needs %s gems for: %s");
        k("lapidary.metallurgia.clean", "Corte limpo! (%s/%s)", "Clean cut! (%s/%s)");
        k("lapidary.metallurgia.chip", "A pedra lascou... (%s/%s)", "The stone chipped... (%s/%s)");
        k("lapidary.metallurgia.done", "%s lapidada! Qualidade do corte: %s", "%s cut! Cut quality: %s");
        k("lapidary.metallurgia.gems", "Pedras: %s (o corte precisa de %s) · %s", "Gems: %s (the cut needs %s) · %s");
        k("lapidary.metallurgia.full", "A mesa só aceita até 9 pedras de um tipo", "The table only takes up to 9 gems of one kind");
        k("lapidary.metallurgia.cut", "Corte: %s (%s pedras)", "Cut: %s (%s gems)");
        g("gems.title", "Pedras e Cristais", "Gems and Crystals");
        g("gems.1", "Pedras não derretem no cadinho: são lapidadas. Coloque pedras brutas na Mesa de Lapidação (um tipo por vez), escolha o corte com agachado + clique e bata com o Cinzel no brilho: 5 golpes fazem a peça. Golpe no brilho = corte limpo (mais qualidade); fora dele a pedra lasca.",
                "Gems do not melt in a crucible: they are cut. Put rough gems on the Lapidary Table (one kind at a time), pick the cut with sneak + click and strike with the Chisel on the sparkle: 5 strikes make the piece. A strike on the sparkle = a clean cut (better quality); off it the stone chips.");
        g("gems.2", "Cortes: placa (2 pedras), guarda, lâminas de espada, adaga, ponta de flecha e núcleo de acessório. Monte as peças como as de metal: placas + rebites + couro = armadura (Bancada de Armadura); lâmina + guarda + empunhadura = espada (Bancada de Armas).",
                "Cuts: plate (2 gems), guard, sword blades, dagger, arrowhead and accessory core. Assemble them like metal pieces: plates + rivets + leather = armor (Armor Bench); blade + guard + grip = sword (Weapon Bench).");
        g("gems.3", "Onde achar: Jade nas selvas, Rubi nos desertos e badlands, Safira nos oceanos e praias, Topázio nas savanas e colinas. Esmeralda, Ametista e Quartzo são os do Minecraft. Cristais mágicos: Sangue (floresta carmesim), Solar (deltas de basalto), Espiritual (vale das almas), Etéreo e do Vazio (ilhas do End), Glacial (picos gelados, bem fundo).",
                "Where to find them: Jade in jungles, Ruby in deserts and badlands, Sapphire in oceans and beaches, Topaz in savannas and hills. Emerald, Amethyst and Quartz are Minecraft's. Magic crystals: Blood (crimson forest), Solar (basalt deltas), Spirit (soul sand valley), Ethereal and Void (End islands), Glacial (frozen peaks, deep down).");
        g("gems.4", "Armadura completa: Jade regenera, Rubi dá força, Safira respira na água e nada rápido, Topázio dá velocidade, Esmeralda dá Herói da Vila, Ametista dá visão noturna, Quartzo dá pressa. Etéreo: pulo alto e plana; Sangue: rouba vida; Vazio: 25% de chance de escapar teleportando; Solar: imune a fogo; Glacial: congela quem bate; Espiritual: resistência.",
                "Full armor: Jade regenerates, Ruby gives strength, Sapphire breathes underwater and swims fast, Topaz gives speed, Emerald gives Hero of the Village, Amethyst night vision, Quartz haste. Ethereal: high jumps and gliding; Blood: steals life; Void: 25% chance to blink away; Solar: immune to fire; Glacial: freezes attackers; Spirit: resistance.");
        g("gems.5", "Armas: Jade cura um pouco, Rubi queima, Safira deixa lento, Topázio e Quartzo batem mais forte, Ametista enfraquece. Cristais: Etéreo faz levitar, Sangue rouba vida, Vazio cega, Solar queima e marca, Glacial congela, Espiritual seca (wither). Os cristais mágicos contam como lendários: precisam de ferreiro nível 30 e servem para acessórios.",
                "Weapons: Jade heals a little, Ruby burns, Sapphire slows, Topaz and Quartz hit harder, Amethyst weakens. Crystals: Ethereal levitates, Blood steals life, Void blinds, Solar burns and marks, Glacial freezes, Spirit withers. The magic crystals count as legendary: they need a level 30 smith and work for accessories.");

        // ---- mechanism ----
        String[][] parts = {{"shaft", "Eixo", "Shaft"}, {"cogwheel", "Engrenagem", "Cogwheel"}, {"large_cogwheel", "Engrenagem Grande", "Large Cogwheel"},
                {"gearbox", "Caixa de Engrenagens", "Gearbox"}, {"clutch", "Embreagem", "Clutch"}, {"water_wheel", "Roda d'Água", "Water Wheel"}, {"windmill", "Moinho de Vento", "Windmill"}};
        for (String[] part : parts) k("block.metallurgia." + part[0], part[1], part[2]);
        k("kinetic.metallurgia.info", "%s RPM · carga %s/%s SU", "%s RPM · load %s/%s SU");
        k("kinetic.metallurgia.stopped", "Parado", "Stopped");
        k("kinetic.metallurgia.overstressed", "Sobrecarregado! %s/%s SU", "Overstressed! %s/%s SU");
        k("kinetic.metallurgia.clutch.locked", "Embreagem travada: a força não passa", "Clutch locked: the power does not pass");
        k("kinetic.metallurgia.clutch.free", "Embreagem solta: a força passa", "Clutch free: the power passes");
        k("block.metallurgia.mechanical_hammer", "Martelo Mecânico", "Mechanical Hammer");
        g("mechanism.5", "Outras máquinas: o Triturador gira sozinho com um eixo num lado (6 SU por RPM). O Martelo Mecânico vai em cima da Bigorna de Forja e bate na peça quente sozinho, uma vez por segundo a 16 RPM (8 SU por RPM). Os golpes dele são sempre bons (+3), nunca perfeitos: o ferreiro na mão ainda é melhor.",
                "Other machines: the Crusher turns by itself with a shaft on one side (6 SU per RPM). The Mechanical Hammer goes on top of the Forging Anvil and strikes the hot piece by itself, once a second at 16 RPM (8 SU per RPM). Its strikes are always good (+3), never perfect: the smith by hand is still better.");
        g("mechanism.title", "Mecanismo", "Mechanism");
        g("mechanism.1", "A Roda d'Água gira com água em volta dela (16 RPM; cada bloco de água nos 8 em volta dá 64 SU de força). O Moinho de Vento precisa de céu aberto e espaço livre em volta das pás; quanto mais alto, mais rápido (até 24 RPM, mais na chuva), e dá 512 SU.",
                "The Water Wheel turns with water around it (16 RPM; each water block among the 8 around it gives 64 SU of power). The Windmill needs open sky and free space around its sails; the higher, the faster (up to 24 RPM, more in rain), and it gives 512 SU.");
        g("mechanism.2", "Eixos levam a força em linha reta. Duas engrenagens lado a lado giram juntas (ao contrário); uma grande na diagonal de uma pequena faz a pequena girar 2x mais rápido. A Caixa de Engrenagens passa a força para os 6 lados.",
                "Shafts carry the power in a straight line. Two cogwheels side by side turn together (the other way); a large one diagonal to a small one makes the small one turn 2x faster. The Gearbox passes the power to all 6 sides.");
        g("mechanism.3", "Embreagem: clique nela para travar ou soltar a alavanca. Travada, a força para ali. Um sinal de redstone também trava.",
                "Clutch: click it to lock or free the lever. Locked, the power stops there. A redstone signal also locks it.");
        g("mechanism.4", "Encoste o eixo no Fole Mecânico (4 SU por RPM) ou no Soprador (8 SU por RPM), por qualquer lado menos o bico. Se as máquinas pedirem mais que a força, tudo para. Agachado + clique em uma peça mostra a velocidade e a carga.",
                "Touch the Mechanical Bellows (4 SU per RPM) or the Blower (8 SU per RPM) with the shaft, on any side but the nozzle. If the machines need more than the power, everything stops. Sneak + click a part to see the speed and the load.");

        // ---- accessories ----
        for (var effect : com.metallurgia.accessory.AccessoryEffect.values()) {
            k("item.metallurgia." + effect.itemId(), effect.portuguese, effect.english);
            k("accessory.metallurgia." + effect.id + ".desc", effect.portugueseDescription, effect.englishDescription);
            g("accessories.effect." + effect.id, effect.portuguese + ": " + effect.portugueseDescription + ". Peça extra: " + extraName(effect, true) + ".",
                    effect.english + ": " + effect.englishDescription + ". Extra part: " + extraName(effect, false) + ".");
        }
        k("accessory.metallurgia.needs_set", "O efeito só funciona com a armadura lendária completa", "The effect works only with a full legendary armor set");
        k("accessory.metallurgia.attribute", "Sempre (%s): %s", "Always (%s): %s");
        k("accessory.metallurgia.attribute.fire", "queima 50% menos", "burns 50% shorter");
        k("accessory.metallurgia.attribute.ice", "+1 de resistência da armadura", "+1 armor toughness");
        k("accessory.metallurgia.attribute.lightning", "+5% de velocidade de ataque", "+5% attack speed");
        k("accessory.metallurgia.attribute.light", "+1 de sorte", "+1 luck");
        k("accessory.metallurgia.attribute.shadow", "anda mais rápido agachado", "faster while sneaking");
        k("accessory.metallurgia.attribute.water", "fôlego maior embaixo d'água", "longer breath underwater");
        k("accessory.metallurgia.attribute.wind", "+5% de velocidade", "+5% speed");
        k("accessory.metallurgia.attribute.earth", "+10% de resistência a empurrão", "+10% knockback resistance");
        k("accessory.metallurgia.attribute.life", "+1 coração", "+1 heart");
        k("accessory.metallurgia.attribute.blood", "+1 de dano", "+1 damage");
        k("accessory.metallurgia.attribute.arcane", "+0,5 de alcance", "+0.5 reach");
        k("accessory.metallurgia.attribute.will", "+2 de armadura", "+2 armor");
        k("accessory.metallurgia.attribute.none", "+1 de armadura", "+1 armor");
        k("accessory.metallurgia.guardian_angel.saved", "Seu anjo guardião te salvou!", "Your guardian angel saved you!");
        g("accessories.title", "Acessórios", "Accessories");
        g("accessories.1", "O inventário tem 4 slots de acessório de poder (em cima da mão secundária e acima da fabricação) e 4 de visual (cabelo, capa, asas e enfeite, veja o próximo capítulo). Um acessório de poder só funciona com a armadura lendária completa (4 peças do mesmo metal lendário), e o efeito aparece em volta de você na cor desse metal. Os acessórios não caem quando você morre.",
                "The inventory has 4 power accessory slots (above the off hand and above crafting) and 4 looks slots (hair, cape, wings and ornament, see the next chapter). A power accessory works only with a full legendary armor set (4 pieces of the same legendary metal), and its effect shows around you in that metal's color. Accessories stay with you when you die.");
        g("accessories.3", "Mesmo sem a armadura completa, todo acessório dá sempre um bônus pequeno pelo elemento do metal do núcleo: Fogo queima menos, Gelo +1 de resistência, Raio +5% de ataque, Luz +1 de sorte, Sombra mais rápido agachado, Água mais fôlego, Vento +5% de velocidade, Terra resiste a empurrão, Vida +1 coração, Sangue +1 de dano, Arcano +0,5 de alcance, Vontade +2 de armadura.",
                "Even without the full set, every accessory always gives a small bonus from its core metal's element: Fire burns shorter, Ice +1 toughness, Lightning +5% attack speed, Light +1 luck, Shadow faster sneaking, Water longer breath, Wind +5% speed, Earth resists knockback, Life +1 heart, Blood +1 damage, Arcane +0.5 reach, Will +2 armor.");
        g("accessories.2", "Funda um Núcleo de Acessório (molde novo) de metal lendário. Na Bancada de Armadura, coloque o núcleo e a peça extra do efeito e clique com o martelo: encaixe e rebites.",
                "Cast an Accessory Core (new mold) of a legendary metal. At the Armor Bench, lay the core and the effect's extra part and click with the hammer: fit them and drive the rivets.");
        g("archery.title", "Arcos e Bestas", "Bows and Crossbows");
        g("archery.1", "Funda 2 Braços de Arco (molde novo). Na Bancada de Arqueiro, coloque as peças e bata os rebites com o martelo quando sair a faísca.",
                "Cast 2 Bow Limbs (new mold). On the Archery Bench, lay the parts and strike the rivets with the hammer when the spark shows.");
        g("archery.2", "Arco: 2 braços + linha (ou 1 arame da Fieira) + couro. Besta: 1 braço + linha + gancho + 2 gravetos. Cada nível do metal: +8% de dano na flecha e +6% de velocidade para puxar.",
                "Bow: 2 limbs + string (or 1 wire from the Drawplate) + leather. Crossbow: 1 limb + string + tripwire hook + 2 sticks. Each metal level: +8% arrow damage and +6% faster draw.");
        steps("anim_archery",
                "1. Dois braços de arco", "1. Two bow limbs",
                "2. Corda e couro na bancada", "2. String and leather on the bench",
                "3. Arco forjado!", "3. Forged bow!");

        // ---- fantasy weapons ----
        k("guide.metallurgia.special.scythe", "Corte largo; rouba um pouco de vida", "Wide cut; steals a little life");
        k("guide.metallurgia.special.trident", "Arremessa e volta (segure e solte)", "Throw it and it comes back (hold and let go)");
        k("guide.metallurgia.special.lance", "Muito mais forte a cavalo", "Much stronger on horseback");
        k("guide.metallurgia.special.double_blade", "Duas lâminas: às vezes acerta duas vezes", "Two blades: sometimes hits twice");

        // ---- interactive smithing bench ----
        k("metallurgia.bench.ready", "Pronto para montar: %s. Clique com o martelo!", "Ready to assemble: %s. Click with the hammer!");
        k("metallurgia.bench.not_ready", "Essas peças ainda não formam nada.", "These parts do not make anything yet.");
        k("metallurgia.bench.rivet_perfect", "Rebite %s/%s: perfeito!", "Rivet %s/%s: perfect!");
        k("metallurgia.bench.rivet_loose", "Rebite %s/%s: frouxo...", "Rivet %s/%s: loose...");
        steps("anim_bench",
                "1. Lâmina na bancada", "1. Blade on the bench",
                "2. Guarda e couro junto", "2. Guard and leather with it",
                "3. Martele os rebites na faísca", "3. Hammer the rivets on the spark",
                "4. Espada pronta!", "4. Sword done!");

        // ---- legendary metals ----
        k("metallurgia.skill.too_low", "Só um ferreiro nível %s trabalha metais lendários.", "Only a level %s smith can work legendary metals.");
        k("guide.metallurgia.special.wings", "Plana como a élitra", "Glides like an elytra");
        k("guide.metallurgia.special.crown", "+2 corações", "+2 hearts");
        k("guide.metallurgia.special.halo", "Regeneração", "Regeneration");
        k("guide.metallurgia.special.horns", "Força", "Strength");
        k("guide.metallurgia.special.scepter", "Raio do elemento (recarga 3 s)", "Elemental beam (3 s cooldown)");
        g("intro.book", "Perdeu o manual? Faça outro com um livro e o martelo de ferreiro (o martelo volta, só um pouco mais gasto). As anotações e o que você descobriu continuam: ficam com você, não com o livro.",
                "Lost the manual? Make another with a book and the smith's hammer (the hammer comes back, just a little more worn). Your notes and what you found stay: they belong to you, not to the book.");
        g("ores.title", "Minérios", "Ores");
        g("ores.1", "Quanto mais forte o minério, mais raro, menor o veio e mais duro de quebrar. Sem a picareta do nível certo ele quebra devagar e não solta nada.",
                "The stronger the ore, the rarer it is, the smaller its veins and the harder it is to break. Without a pickaxe of the right level it breaks slowly and drops nothing.");
        g("ores.2", "Nível que cada minério pede: estanho, zinco, chumbo, bismuto, jade = 1 · prata, níquel, cromo, rubi, safira, topázio = 2 · cobalto, titânio, platina, oricalco, mithril, lumínio = 3 · adamantita, brasânio, umbrálio, tungstênio = 4 · astrálio = 5 · lendários = 6 · cristais fantásticos = 7.",
                "Level each ore needs: tin, zinc, lead, bismuth, jade = 1 · silver, nickel, chromium, ruby, sapphire, topaz = 2 · cobalt, titanium, platinum, orichalcum, mithril, luminium = 3 · adamantite, brasanium, umbralium, tungsten = 4 · astralium = 5 · legendary ores = 6 · fantasy crystals = 7.");
        g("ores.3", "Nível das picaretas: pedra, cobre, estanho, zinco, chumbo, bismuto, bronze, latão = 1 · ferro, prata, níquel, cromo, electrum, jade, ametista, quartzo = 2 · aço, aço-níquel, aço inox, damasco, diamante, rubi, safira, topázio = 3 · cobalto, titânio, platina, oricalco, mithril, lumínio, esmeralda = 4 · adamantita, brasânio, umbrálio, tungstênio, carbeto, netherite = 5 · astrálio, aurorita = 6 · lendários, cristais e fusões = 7.",
                "Pickaxe levels: stone, copper, tin, zinc, lead, bismuth, bronze, brass = 1 · iron, silver, nickel, chromium, electrum, jade, amethyst, quartz = 2 · steel, nickel steel, stainless steel, damascus, diamond, ruby, sapphire, topaz = 3 · cobalt, titanium, platinum, orichalcum, mithril, luminium, emerald = 4 · adamantite, brasanium, umbralium, tungsten, carbide, netherite = 5 · astralium, aurorite = 6 · legendary metals, crystals and fusions = 7.");
        g("ores.4", "Raridade: os de nível 1 aparecem em quase toda caverna; do nível 3 em diante, 1 a 3 veios pequenos por chunk; os lendários, 1 veio a cada 2 chunks do bioma deles, e os cristais, 1 a cada 3. Dureza: de 3 (nível 1) a 20 (lendários) e 25 (cristais), um pouco mais na ardósia. Do nível 5 em diante, explosões não destroem o minério.",
                "Rarity: level 1 ores show up in almost every cave; from level 3 on, 1 to 3 small veins per chunk; legendary ores, 1 vein every 2 chunks of their biome, and crystals 1 every 3. Hardness: from 3 (level 1) to 20 (legendary) and 25 (crystals), a bit more in deepslate. From level 5 on, explosions do not destroy the ore.");
        g("ores.5", "Os minérios de nível 1 soltam 1 a 3 brutos; os outros, 1 (mais com Fortuna). Quanto mais forte o minério, mais experiência ao minerar. Os chunks já gerados do mundo não mudam.",
                "Level 1 ores drop 1 to 3 raw pieces; the others 1 (more with Fortune). The stronger the ore, the more experience mining it gives. Chunks already generated in the world do not change.");
        g("fusions.armor", "Armadura de fusão: cada peça dá +2 corações (+8 com as 4, mesmo misturando fusões). Com as 4 da mesma fusão: Regeneração I, Força I e Resistência I sempre, os efeitos dos dois materiais e um poder próprio:",
                "Fusion armor: each piece gives +2 hearts (+8 with all 4, even mixing fusions). With all 4 of the same fusion: Regeneration I, Strength I and Resistance I at all times, the effects of both materials and a power of its own:");
        g("fusions.armor.2", "Astral: Velocidade II, Salto III, sem dano de queda · Anímico: Resistência II, Regeneração II, rouba 30% do dano como vida · Prismático: Absorção II a cada 30 s, Regeneração II no sol · Ascendita: Resistência II, Regeneração II, não morre a cada 30 s · Valorita: Força III, Pressa II · Cataclismita: Força II, Velocidade II, raio em quem te acerta (a cada 5 s) · Infernita: Força II, quem te bate pega fogo, lava e fogo te curam.",
                "Astral: Speed II, Jump Boost III, no fall damage · Animic: Resistance II, Regeneration II, steals 30% of the damage as health · Prismatic: Absorption II every 30 s, Regeneration II in the sun · Ascendite: Resistance II, Regeneration II, does not die every 30 s · Valorite: Strength III, Haste II · Cataclysmite: Strength II, Speed II, lightning on whoever hits you (every 5 s) · Infernite: Strength II, whoever hits you catches fire, lava and fire heal you.");
        g("fusions.gear", "Toda fusão também faz o Cetro e o Escudo, na bancada como os outros. Cetro: cabo da fusão + lingote de ouro + 1 rebite; o raio dá 11 de dano (8 nos lendários) com os poderes dos dois materiais. Escudo: 3 placas da fusão + 1 cabo + 2 rebites.",
                "Every fusion also makes the Scepter and the Shield, on the bench like the others. Scepter: a handle of the fusion + a gold ingot + 1 rivet; its beam deals 11 damage (8 for legendary metals) with the powers of both materials. Shield: 3 plates of the fusion + 1 handle + 2 rivets.");
        g("cosmetics.fusions", "As 7 fusões também têm capa (Cristal Astral, Anímico e Prismático, Ascendita, Valorita, Cataclismita e Infernita): igual às outras capas, com 2 lingotes da fusão no lugar do metal. Também dá para tingir.",
                "The 7 fusions have a cape too (Astral, Animic and Prismatic Crystal, Ascendite, Valorite, Cataclysmite and Infernite): like the other capes, with 2 ingots of the fusion instead of the metal. They can be dyed as well.");
        g("legendary.title", "Metais Lendários", "Legendary Metals");
        g("legendary.1", "Minérios dos elementos e dos sentimentos, só no Nether e no End. Precisam de picareta nível 6 (astrálio ou aurorita), de um cadinho refratário a mais de 3.500 °C e de ferreiro nível 30.",
                "Ores of the elements and feelings, only in the Nether and the End. They need a level 6 pickaxe (astralium or aurorite), a refractory crucible above 3,500 °C and a level 30 smith.");
        g("legendary.2", "Para chegar a 3.500 °C: forja com grelha bem baixa, pó de brasânio ou vara de blaze e o fole soprando.",
                "To reach 3,500 °C: a forge with the grill right over the embers, brasanium dust or blaze rods and the bellows blowing.");
        g("legendary.elements", "Elementos", "Elements");
        g("legendary.3", "Ignita (fogo, Deltas de Basalto): queima e explode · armadura: imune a fogo\nGlaciar (gelo, Vale das Almas): congela · armadura: anda sobre a água\nUmbrita (sombra, ilhas do End): rouba vida e cega · armadura: invisível agachado\nSolarita (luz, alto nas ilhas do End): forte contra mortos-vivos · armadura: regenera no sol\nFulgurita (raio, Planaltos do End): chama raios · armadura: velocidade\nAbissita (abismo, embaixo das ilhas do End): puxa o alvo · armadura: respira e nada rápido",
                "Ignite (fire, Basalt Deltas): burns and explodes · armor: fire immune\nGlacite (ice, Soul Sand Valley): freezes · armor: walks on water\nUmbrite (shadow, End islands): steals life and blinds · armor: invisible while sneaking\nSolarite (light, high on the End islands): strong against undead · armor: regenerates in the sun\nFulgurite (lightning, End Highlands): calls lightning · armor: speed\nAbyssite (abyss, under the End islands): pulls the target · armor: breathes and swims fast");
        g("legendary.alloys", "Ligas de elementos", "Element alloys");
        g("legendary.4", "No cadinho, meio a meio: Vaporita = Ignita + Glaciar (queima e congela) · Eclipsita = Umbrita + Solarita (+20% de dano) · Tempestita = Fulgurita + Abissita (raio que atinge todos em volta).\nArmadura completa: Vaporita imune a fogo e anda sobre a água · Eclipsita visão noturna e invisível agachado · Tempestita velocidade e respira na água.\nToda armadura lendária completa solta uma aura de partículas do seu elemento.",
                "In the crucible, half and half: Vaporite = Ignite + Glacite (burns and freezes) · Eclipsite = Umbrite + Solarite (+20% damage) · Tempestite = Fulgurite + Abyssite (lightning that hits everyone around).\nFull armor: Vaporite fire immune and walks on water · Eclipsite night vision and invisible while sneaking · Tempestite speed and water breathing.\nEvery full legendary armor gives off an aura of particles of its element.");
        g("legendary.feelings", "Sentimentos", "Feelings");
        g("legendary.5", "Vontadita (força de vontade, ilha do dragão): quanto menos vida, mais forte · armadura: resistência\nCoragita (coragem, Ermos do Nether): mais dano em inimigos maiores · armadura: força\nFurorita (fúria, Floresta Carmesim): cada golpe seguido bate mais · armadura: pressa\nEsperita (esperança, ilhas do End): cada golpe cura um pouco · armadura: regeneração e sobrevive a um golpe mortal por minuto",
                "Resolvite (willpower, the dragon's island): the less health, the stronger · armor: resistance\nCouragite (courage, Nether Wastes): more damage to bigger foes · armor: strength\nFurorite (fury, Crimson Forest): each hit in a row hits harder · armor: haste\nEsperite (hope, End islands): each hit heals a little · armor: regeneration and survives a deadly hit once a minute");
        g("legendary.items", "Peças fantasy", "Fantasy pieces");
        g("legendary.6", "Só em metais lendários: Asas (peitoral que plana), Coroa (+2 corações), Cetro (raio do elemento), Auréola (regeneração) e Chifres (força).",
                "Legendary metals only: Wings (a chestplate that glides), Crown (+2 hearts), Scepter (elemental beam), Halo (regeneration) and Horns (strength).");
        steps("anim_legendary",
                "1. Minério lendário no Nether ou no End", "1. Legendary ore in the Nether or the End",
                "2. Grelha baixa, bem quente", "2. The grill low, very hot",
                "3. Ferreiro nível 30 na bigorna", "3. Level 30 smith on the anvil",
                "4. Armas com poderes, asas e coroa!", "4. Weapons with powers, wings and crown!");

        // ---- display blocks ----
        com.metallurgia.registry.ModDisplay.BLOCKS.keySet().forEach(name -> {
            var type = com.metallurgia.registry.ModDisplay.TYPES.get(name);
            var wood = com.metallurgia.registry.ModDisplay.MATERIALS.get(name);
            String pt = switch (type) {
                                case WALL_MOUNT -> "Suporte de Parede de " + wood.portuguese();
                case SHIELD_MOUNT -> "Suporte de Escudo de " + wood.portuguese();
                case KATANA_RACK -> "Suporte de Katana de " + wood.portuguese();
                case ARMORY_RACK -> "Armeiro de " + wood.portuguese();
                case INGOT_SHELF -> "Estante de Barras de " + wood.portuguese();
                case DISPLAY_CASE -> "Vitrine";
                case PEDESTAL -> "Pedestal de Pedra";
            };
            String en = switch (type) {
                                case WALL_MOUNT -> wood.english() + " Wall Mount";
                case SHIELD_MOUNT -> wood.english() + " Shield Mount";
                case KATANA_RACK -> wood.english() + " Katana Rack";
                case ARMORY_RACK -> wood.english() + " Armory Rack";
                case INGOT_SHELF -> wood.english() + " Ingot Shelf";
                case DISPLAY_CASE -> "Display Case";
                case PEDESTAL -> "Stone Pedestal";
            };
            k("block.metallurgia." + name, pt, en);
        });
        k("item.metallurgia.mannequin", "Manequim de Ferreiro", "Smith's Mannequin");
        k("entity.metallurgia.mannequin", "Manequim", "Mannequin");
        g("display.3", "Suporte de Escudo: pendure um escudo na parede. Manequim de Ferreiro: coloque em cima de um bloco; ele segura a espada no meio, na frente da armadura. Clique nele com armadura e espada para vestir.",
                "Shield Mount: hang a shield on the wall. Smith's Mannequin: place it on top of a block; it holds the sword in the middle, in front of the armor. Click it with armor and a sword to dress it.");
        g("display.title", "Expositores", "Display Blocks");
        g("display.4", "Estante de Barras: clique com uma barra de metal do mod para empilhar (8 em cada prateleira, 16 no total, pode misturar metais). Com a mão vazia, tira a barra de cima.",
                "Ingot Shelf: click with one of the mod's metal ingots to stack it (8 on each board, 16 in all, metals can be mixed). With an empty hand, take the top ingot.");
        g("display.1", "Clique direito com qualquer item para expor; com a mão vazia, tira. Agachado + mão vazia gira o item (suporte de parede e pedestal). Olhe para o item para ver o nome e a qualidade.",
                "Right-click with any item to display it; with an empty hand, take it back. Sneak + empty hand turns the item (wall mount and pedestal). Look at the item to see its name and quality.");
        g("display.2", "Suporte de Parede (1 item, na parede) · Suporte de Katana (2 espadas deitadas) · Armeiro (4 em pé) · Vitrine (o item flutua girando) · Pedestal de Pedra (espada cravada).",
                "Wall Mount (1 item, on a wall) · Katana Rack (2 swords lying) · Armory Rack (4 standing) · Display Case (the item floats, turning) · Stone Pedestal (sword in the stone).");
        steps("anim_display",
                "Suporte de Parede", "Wall Mount",
                "Suporte de Katana", "Katana Rack",
                "Armeiro", "Armory Rack",
                "Vitrine", "Display Case",
                "Pedestal de Pedra", "Stone Pedestal");

        // ---- h) chimney ----
        k("block.metallurgia.chimney", "Chaminé", "Chimney");
        g("chimney.title", "Chaminé", "Chimney");
        g("chimney.1", "Empilhe chaminés em cima de uma parede do anel mais alto do forno. Cada bloco puxa mais ar: +5% na temperatura do fogo, até 3 blocos (+15%).",
                "Stack chimneys on a wall of the furnace's highest ring. Each block pulls more air: +5% fire temperature, up to 3 blocks (+15%).");
        g("chimney.2", "Com o fogo aceso, sai fumaça pelo topo. Assim o carvão chega mais perto do ponto de fusão dos metais difíceis.",
                "While the fire burns, smoke comes out of the top. It helps coal get closer to the melting point of hard metals.");

        // ---- a) repair ----
        k("container.metallurgia.repairing", "Consertando", "Repairing");
        k("metallurgia.anvil.not_damaged", "Esse item não está gasto.", "This item is not worn.");
        k("gui.metallurgia.forging.durability", "Durabilidade: %s%%", "Durability: %s%%");
        k("gui.metallurgia.forging.nuggets", "Pepitas do metal: %s", "Nuggets of the metal: %s");
        k("gui.metallurgia.forging.no_nuggets", "Sem pepitas do mesmo metal no inventário!", "No nuggets of the same metal in your inventory!");
        k("gui.metallurgia.forging.repair_help", "Cada golpe usa 1 pepita", "Each strike uses 1 nugget");
        g("repair.title", "Conserto", "Repair");
        g("repair.1", "Ponha um item forjado gasto na Bigorna de Forja e clique com o martelo. Não precisa esquentar.",
                "Put a worn forged item on the Forging Anvil and click it with the hammer. No heating needed.");
        g("repair.2", "Cada golpe gasta 1 pepita do mesmo metal do inventário: perfeito +15% de durabilidade, bom +8%, errou = pepita perdida.",
                "Each strike uses 1 nugget of the same metal from your inventory: perfect +15% durability, good +8%, miss = nugget lost.");

        // ---- b) sharpening ----
        k("metallurgia.sharpen.done", "Afiada! +%s de dano nos próximos %s golpes", "Sharpened! +%s damage for the next %s hits");
        k("metallurgia.sharpen.piece", "Lâmina afiada: fio de %s%%. Ele passa para a arma montada.", "Blade sharpened: a %s%% edge. It passes on to the weapon.");
        k("metallurgia.sharpen.dull", "A pedra não pegou: sem fio.", "The stone did not bite: no edge.");
        k("metallurgia.sharpen.burnt", "Esquentou demais e não pegou fio: perdeu a têmpera.", "It got too hot and took no edge: the temper is lost.");
        k("metallurgia.sharpen.overheated", "Esquentou demais: perdeu a têmpera.", "It got too hot: the temper is lost.");
        k("container.metallurgia.sharpening", "Rebolo", "Grindstone");
        k("gui.metallurgia.sharpen.help", "Segure o clique: ângulo no verde", "Hold the click: angle in the green");
        k("gui.metallurgia.sharpen.angle", "Ângulo", "Angle");
        k("gui.metallurgia.sharpen.edge", "Fio %s%%", "Edge %s%%");
        k("gui.metallurgia.sharpen.heat", "Calor", "Heat");
        k("gui.metallurgia.sharpen.overheated", "Superaqueceu! Solte para esfriar", "Overheated! Let go to cool it");
        k("tooltip.metallurgia.sharpness", "Afiada: +%s de dano (%s golpes)", "Sharp: +%s damage (%s hits)");
        k("tooltip.metallurgia.edge", "Fio: %s%% (passa para a arma)", "Edge: %s%% (passes on to the weapon)");
        g("sharpening.title", "Afiar", "Sharpening");
        g("sharpening.1", "Agachado, clique num Rebolo (o vanilla) segurando uma lâmina: espadas, adagas, lanças, machados, enxada, foice... Maças, martelos, picaretas e pás não têm fio. Dá para afiar a lâmina solta (forjada) antes de montar: o fio passa para a arma.",
                "Sneak and click a Grindstone (the vanilla one) holding a blade: swords, daggers, spears, axes, hoe, scythe... Maces, hammers, pickaxes and shovels have no edge. A loose (forged) blade can be sharpened before assembly: the edge passes on to the weapon.");
        g("sharpening.2", "Segure o clique para encostar no rebolo e mova o mouse para cima e para baixo: o ângulo da lâmina tem que ficar na faixa verde, que vai se mexendo. Ângulo errado gasta o fio. Metais mais duros têm faixa mais estreita.",
                "Hold the click to press it on the wheel and move the mouse up and down: the blade's angle must stay in the green band, which wanders. A wrong angle grinds the edge away. Harder metals have a narrower band.");
        g("sharpening.3", "Pressionar esquenta o aço: solte antes de a barra de calor encher, ou a peça perde a têmpera (o item pronto perde também 10% de durabilidade). Fio de 100% = +3 de dano por 40 golpes (80 no Aço Damasco); gasta 3 de durabilidade.",
                "Pressing heats the steel: let go before the heat bar fills, or the piece loses its temper (a finished item also loses 10% durability). A 100% edge = +3 damage for 40 hits (80 for Damascus steel); it costs 3 durability.");

        // ---- c) Damascus steel ----
        k("metallurgia.anvil.fold", "Dobra %s/%s: aço e níquel em camadas", "Fold %s/%s: steel and nickel in layers");
        k("metallurgia.anvil.damascus", "As camadas se fundiram: Aço Damasco!", "The layers fused: Damascus steel!");
        k("tooltip.metallurgia.folds", "Dobras: %s/%s (Aço Damasco)", "Folds: %s/%s (Damascus steel)");
        g("damascus.title", "Aço Damasco", "Damascus Steel");
        g("damascus.1", "Ponha uma peça quente de Aço na bigorna e clique com um Lingote de Níquel. Cada clique dobra o metal (gasta o lingote).",
                "Put a hot Steel piece on the anvil and click it with a Nickel Ingot. Each click folds the metal (uses the ingot).");
        g("damascus.2", "Depois de 3 dobras a peça vira Aço Damasco: mais forte que o aço e o fio afiado dura o dobro. Continue martelando para a pureza.",
                "After 3 folds the piece becomes Damascus steel: stronger than steel, and a sharpened edge lasts twice as long. Keep hammering for purity.");

        // ---- d) runes ----
        k("rune.metallurgia.fire", "Fogo", "Fire");
        k("rune.metallurgia.frost", "Gelo", "Frost");
        k("rune.metallurgia.wind", "Vento", "Wind");
        k("rune.metallurgia.life", "Vida", "Life");
        k("tooltip.metallurgia.rune", "Runa: %s", "Rune: %s");
        k("tooltip.metallurgia.rune.fire", "O alvo pega fogo por 4 s", "The target burns for 4 s");
        k("tooltip.metallurgia.rune.frost", "O alvo fica lento por 3 s", "The target is slowed for 3 s");
        k("tooltip.metallurgia.rune.wind", "+10% de velocidade", "+10% speed");
        k("tooltip.metallurgia.rune.life", "+1 coração de vida máxima", "+1 heart of max health");
        k("metallurgia.rune.engraved", "Runa de %s gravada!", "%s rune engraved!");
        k("metallurgia.rune.has", "Essa peça já tem uma runa.", "This item already has a rune.");
        k("metallurgia.rune.xp", "Precisa de %s níveis de experiência.", "You need %s experience levels.");
        g("runes.title", "Runas", "Runes");
        g("runes.1", "Ponha um item forjado (frio) na bigorna e clique com uma gema. Gasta a gema e 3 níveis de experiência. Uma runa por item.",
                "Put a (cold) forged item on the anvil and click it with a gem. It uses the gem and 3 experience levels. One rune per item.");
        g("runes.2", "Quartzo = Fogo (o alvo queima)\nCristais de prismarinho = Gelo (o alvo fica lento)\nEsmeralda = Vento (+10% de velocidade)\nFragmento de ametista = Vida (+1 coração)",
                "Quartz = Fire (the target burns)\nPrismarine crystals = Frost (the target is slowed)\nEmerald = Wind (+10% speed)\nAmethyst shard = Life (+1 heart)");

        // ---- e) shields and f) horse gear ----
        k("metallurgia.horseshoes.applied", "Ferraduras de %s pregadas: +%s%% de velocidade", "%s horseshoes nailed on: +%s%% speed");
        g("shields.title", "Escudos", "Shields");
        g("shields.1", "Escudos forjados bloqueiam como o vanilla. Quanto mais forte o metal, menos tempo o machado deixa o escudo desativado.",
                "Forged shields block like the vanilla one. The stronger the metal, the less time an axe disables the shield.");
        g("horses.title", "Cavalos", "Horses");
        g("horses.1", "Armadura de cavalo forjada: põe no cavalo como a vanilla. Protege cerca de um terço da armadura completa do metal.",
                "Forged horse armor: put it on the horse like the vanilla one. It protects about a third of the metal's full armor.");
        g("horses.2", "Ferraduras: clique com o botão direito no cavalo. Ele fica mais rápido para sempre: +4% e mais 2% por nível do metal. Ferraduras novas trocam as velhas.",
                "Horseshoes: right-click the horse. It runs faster for good: +4% plus 2% per metal level. New horseshoes replace the old ones.");
        k("guide.metallurgia.special.shield", "Bloqueia ataques; metal forte = desativa menos", "Blocks attacks; strong metal = disabled less");
        k("guide.metallurgia.special.horse_armor", "Protege o cavalo", "Protects the horse");
        k("guide.metallurgia.special.horseshoes", "Cavalo mais rápido", "Faster horse");

        // ---- g) villager orders ----
        k("metallurgia.order.wants", "Encomenda: %s de qualidade %s ou melhor. Pago %s esmeraldas.", "Order: %s of %s quality or better. I pay %s emeralds.");
        k("metallurgia.order.low_quality", "Qualidade baixa! Quero %s de qualidade %s ou melhor (%s esmeraldas).", "Quality too low! I want %s of %s quality or better (%s emeralds).");
        k("metallurgia.order.delivered", "Encomenda entregue: +%s esmeraldas!", "Order delivered: +%s emeralds!");
        g("orders.title", "Encomendas", "Orders");
        g("orders.1", "Armeiros, ferreiros de armaduras e ferramenteiros fazem encomendas. Agachado, clique com o botão direito no aldeão para ver o pedido.",
                "Weaponsmiths, armorers and toolsmiths place orders. Sneak and right-click the villager to see what it wants.");
        g("orders.2", "Segurando o item certo, com a qualidade pedida ou melhor, ele compra: Boa ~8, Excelente ~16, Obra-prima ~32 esmeraldas. Depois ele pensa em outra encomenda.",
                "Holding the right item, of the asked quality or better, it buys it: Good ~8, Excellent ~16, Masterwork ~32 emeralds. Then it thinks of a new order.");
    }

    /** Captions of the animated scenes of the manual, one per frame. */
    private static void animations() {
        steps("anim_furnace_build",
                "1. Anel de baixo: fornalha na frente", "1. Bottom ring: firebox in front",
                "2. Anel de cima: controlador sobre a fornalha", "2. Top ring: controller over the firebox",
                "3. Chaminé em cima (opcional)", "3. Chimney on top (optional)",
                "4. Carvão na fornalha: o metal derrete", "4. Coal in the firebox: the metal melts");
        steps("anim_casting",
                "1. Torneira na parede, molde embaixo", "1. Faucet on the wall, mold below",
                "2. Clique na torneira: o metal escorre", "2. Click the faucet: the metal runs",
                "3. O molde vai enchendo", "3. The mold fills up",
                "4. Pegue a peça quente com a tenaz", "4. Take the hot piece with tongs");
        steps("anim_anvil",
                "1. Peça quente na bigorna", "1. Hot piece on the anvil",
                "2. Clique com o martelo", "2. Click it with the hammer",
                "3. Acerte a zona amarela: +pureza", "3. Hit the yellow zone: +purity");
        steps("anim_repair",
                "1. Item gasto + pepitas do metal", "1. Worn item + nuggets of its metal",
                "2. Martele: cada golpe usa 1 pepita", "2. Hammer: each strike uses 1 nugget",
                "3. Durabilidade de volta!", "3. Durability restored!");
        steps("anim_sharpening",
                "1. Agachado, clique no rebolo", "1. Sneak and click the grindstone",
                "2. Ângulo no verde, sem esquentar", "2. Angle in the green, not too hot",
                "3. Afiada: até +3 de dano por 40 golpes", "3. Sharp: up to +3 damage for 40 hits");
        steps("anim_damascus",
                "1. Aço quente + lingote de níquel", "1. Hot steel + nickel ingot",
                "2. Clique: as camadas se juntam", "2. Click: the layers join",
                "3. Repita até 3 dobras", "3. Repeat up to 3 folds",
                "4. Aço Damasco!", "4. Damascus steel!");
        steps("anim_runes",
                "1. Item forjado frio + gema", "1. Cold forged item + gem",
                "2. Clique: 3 níveis de experiência", "2. Click: 3 experience levels",
                "3. A runa brilha na peça", "3. The rune glows on the item");
        steps("anim_chimney",
                "Cada bloco de chaminé: +5% de calor", "Each chimney block: +5% heat",
                "Até 3 blocos (+15%)", "Up to 3 blocks (+15%)",
                "Sai fumaça com o fogo aceso", "Smoke comes out while the fire burns");
    }

    /** Frame captions: pairs of Portuguese and English texts, frame 0 first. */
    private static void steps(String animation, String... texts) {
        for (int i = 0; i < texts.length / 2; i++) g(animation + "." + i, texts[i * 2], texts[i * 2 + 1]);
    }

    /** The extra part of each accessory recipe, by name. */
    private static String extraName(com.metallurgia.accessory.AccessoryEffect effect, boolean portuguese) {
        String[] names = switch (effect) {
            case ORBITING_SWORDS -> new String[]{"Espada de Ferro", "Iron Sword"};
            case ORBITING_SHIELDS -> new String[]{"Escudo", "Shield"};
            case GUARDIAN_ANGEL -> new String[]{"Totem da Imortalidade", "Totem of Undying"};
            case COMETS -> new String[]{"Bola de Fogo", "Fire Charge"};
            case MAGIC_CIRCLE -> new String[]{"Bloco de Lápis-lazúli", "Block of Lapis Lazuli"};
            case ELEMENTAL_ORBS -> new String[]{"Pérola do Ender", "Ender Pearl"};
            case WINGS_OF_LIGHT -> new String[]{"Membrana de Phantom", "Phantom Membrane"};
            case RUNE_HALO -> new String[]{"Pó de Pedra Luminosa", "Glowstone Dust"};
            case GRIMOIRE -> new String[]{"Livro", "Book"};
            case CRYSTALS -> new String[]{"Fragmento de Ametista", "Amethyst Shard"};
            case SPECTRAL_CHAINS -> new String[]{"Corrente de Ferro", "Iron Chain"};
            case SPIRIT_LANTERN -> new String[]{"Lanterna", "Lantern"};
            case ELEMENTAL_STEPS -> new String[]{"Pó de Blaze", "Blaze Powder"};
            case SHADOW_CLONE -> new String[]{"Fragmento de Eco", "Echo Shard"};
            case FLAME_CROWN -> new String[]{"Capacete de Ouro", "Golden Helmet"};
            case FALLING_FEATHERS -> new String[]{"Pena", "Feather"};
            case FAMILIAR -> new String[]{"Lágrima de Ghast", "Ghast Tear"};
            case PLANETARY_RINGS -> new String[]{"Olho do Ender", "Eye of Ender"};
            case LIGHT_PILLAR -> new String[]{"Vara do End", "End Rod"};
            case GRAVITY_STONES -> new String[]{"Obsidiana", "Obsidian"};
            case GUARDIAN_IGNITE -> new String[]{"1 Totem da Imortalidade + 4 Creme de Magma; núcleo de Ignita", "1 Totem of Undying + 4 Magma Cream; Ignite core"};
            case GUARDIAN_GLACITE -> new String[]{"1 Totem da Imortalidade + 4 Gelo Azul; núcleo de Glaciar", "1 Totem of Undying + 4 Blue Ice; Glacite core"};
            case GUARDIAN_UMBRITE -> new String[]{"1 Totem da Imortalidade + 4 Fragmento de Eco; núcleo de Umbrita", "1 Totem of Undying + 4 Echo Shard; Umbrite core"};
            case GUARDIAN_SOLARITE -> new String[]{"1 Totem da Imortalidade + 4 Pó de Pedra Luminosa; núcleo de Solarita", "1 Totem of Undying + 4 Glowstone Dust; Solarite core"};
            case GUARDIAN_FULGURITE -> new String[]{"1 Totem da Imortalidade + 4 Para-raios; núcleo de Fulgurita", "1 Totem of Undying + 4 Lightning Rod; Fulgurite core"};
            case GUARDIAN_ABYSSITE -> new String[]{"1 Totem da Imortalidade + 4 Cristais de Prismarinho; núcleo de Abissita", "1 Totem of Undying + 4 Prismarine Crystals; Abyssite core"};
            case GUARDIAN_RESOLVITE -> new String[]{"1 Totem da Imortalidade + 4 Bloco de Ferro; núcleo de Vontadita", "1 Totem of Undying + 4 Iron Block; Resolvite core"};
            case GUARDIAN_COURAGITE -> new String[]{"1 Totem da Imortalidade + 4 Maçã Dourada; núcleo de Coragita", "1 Totem of Undying + 4 Golden Apple; Couragite core"};
            case GUARDIAN_FURORITE -> new String[]{"1 Totem da Imortalidade + 4 Pó de Blaze; núcleo de Furorita", "1 Totem of Undying + 4 Blaze Powder; Furorite core"};
            case GUARDIAN_ESPERITE -> new String[]{"1 Totem da Imortalidade + 4 Bagas Brilhantes; núcleo de Esperita", "1 Totem of Undying + 4 Glow Berries; Esperite core"};
            case GUARDIAN_VAPORITE -> new String[]{"1 Totem da Imortalidade + 4 Lágrima de Ghast; núcleo de Vaporita", "1 Totem of Undying + 4 Ghast Tear; Vaporite core"};
            case GUARDIAN_ECLIPSITE -> new String[]{"1 Totem da Imortalidade + 4 Olho do Ender; núcleo de Eclipsita", "1 Totem of Undying + 4 Eye of Ender; Eclipsite core"};
            case GUARDIAN_TEMPESTITE -> new String[]{"1 Totem da Imortalidade + 4 Coração do Mar; núcleo de Tempestita", "1 Totem of Undying + 4 Heart of the Sea; Tempestite core"};
            case GUARDIAN_ETHEREAL_CRYSTAL -> new String[]{"1 Totem da Imortalidade + 4 Membrana de Phantom; núcleo de Cristal Etéreo", "1 Totem of Undying + 4 Phantom Membrane; Ethereal Crystal core"};
            case GUARDIAN_BLOOD_CRYSTAL -> new String[]{"1 Totem da Imortalidade + 4 Fungo do Nether; núcleo de Cristal de Sangue", "1 Totem of Undying + 4 Nether Wart; Blood Crystal core"};
            case GUARDIAN_VOID_CRYSTAL -> new String[]{"1 Totem da Imortalidade + 4 Pérola do Ender; núcleo de Cristal do Vazio", "1 Totem of Undying + 4 Ender Pearl; Void Crystal core"};
            case GUARDIAN_SOLAR_CRYSTAL -> new String[]{"1 Totem da Imortalidade + 4 Girassol; núcleo de Cristal Solar", "1 Totem of Undying + 4 Sunflower; Solar Crystal core"};
            case GUARDIAN_GLACIAL_CRYSTAL -> new String[]{"1 Totem da Imortalidade + 4 Gelo Compactado; núcleo de Cristal Glacial", "1 Totem of Undying + 4 Packed Ice; Glacial Crystal core"};
            case GUARDIAN_SPIRIT_CRYSTAL -> new String[]{"1 Totem da Imortalidade + 4 Lanterna das Almas; núcleo de Cristal Espiritual", "1 Totem of Undying + 4 Soul Lantern; Spirit Crystal core"};
            case DRAGON_SPIRIT -> new String[]{"Bafo do Dragão", "Dragon Breath"};
            case CELESTIAL_MANTLE -> new String[]{"Lã Branca", "White Wool"};
            case VOID_RIFT -> new String[]{"Obsidiana Chorona", "Crying Obsidian"};
            case CRYSTAL_CHOIR -> new String[]{"Aglomerado de Ametista", "Amethyst Cluster"};
            case STORM_CROWN -> new String[]{"Para-raios", "Lightning Rod"};
            case ARCANE_BLADES -> new String[]{"Livro Encantado", "Enchanted Book"};
            case CELESTIAL_THRONE -> new String[]{"4 Estrela do Nether", "4 Nether Star"};
            case PHOENIX_MANTLE -> new String[]{"4 Vara de Blaze", "4 Blaze Rod"};
            case ABYSSAL_CROWN -> new String[]{"4 Fragmento de Eco", "4 Echo Shard"};
            case RUNIC_MONOLITHS -> new String[]{"4 Ardósia Talhada", "4 Chiseled Deepslate"};
            default -> new String[]{"Receita própria na Bancada de Trabalho", "Own Crafting Table recipe"};
        };
        return names[portuguese ? 0 : 1];
    }

    /** A plain translation key. */
    private static void k(String key, String portuguese, String english) {
        out.accept(key, pt ? portuguese : english);
    }

    /** A manual text: key "guide.metallurgia.&lt;key&gt;". */
    private static void g(String key, String portuguese, String english) {
        k("guide.metallurgia." + key, portuguese, english);
    }

    private ModMechanicTexts() {}
}
