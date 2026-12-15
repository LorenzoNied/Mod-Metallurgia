package com.metallurgia.datagen;

import java.util.function.BiConsumer;

import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.registry.ModDecor;
import com.metallurgia.registry.ModDisplay;
import com.metallurgia.registry.ModItems;
import com.metallurgia.skill.Element;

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
        for (var entry : ModItems.CRUSHED.keySet()) {
            k("item.metallurgia.crushed_" + entry.id(), "Minério de " + entry.portugueseName() + " Triturado", "Crushed " + entry.englishName() + " Ore");
        }
        k("metallurgia.crusher.empty", "Ponha minério bruto no triturador primeiro.", "Put raw ore in the crusher first.");
        g("crushing.title", "Triturar e Lavar", "Crushing and Washing");
        g("crushing.1", "Clique no Triturador com minério bruto. Depois gire a manivela com a mão vazia: 4 voltas = 2 triturados.",
                "Click the Crusher with raw ore. Then turn the crank with an empty hand: 4 turns = 2 crushed.");
        g("crushing.2", "Lave 2 triturados num caldeirão com água: 1 lingote e 4 ou 5 pepitas. Rende uns 50% a mais. Baú ou funil embaixo recolhe tudo.",
                "Wash 2 crushed in a water cauldron: 1 ingot and 4 or 5 nuggets. About 50% more metal. A chest or hopper below collects everything.");
        steps("anim_crushing",
                "1. Minério bruto no triturador", "1. Raw ore in the crusher",
                "2. Gire a manivela 4 vezes", "2. Turn the crank 4 times",
                "3. Saem 2 minérios triturados", "3. Out come 2 crushed ores",
                "4. Lave no caldeirão: lingote + pepitas", "4. Wash in a cauldron: ingot + nuggets");

        // ---- slag ----
        k("item.metallurgia.slag", "Escória", "Slag");
        k("item.metallurgia.wooden_handle", "Cabo de Madeira", "Wooden Handle");
        k("item.metallurgia.long_shaft", "Haste Longa", "Long Shaft");
        k("item.metallurgia.leather_grip", "Empunhadura de Couro", "Leather Grip");
        k("block.metallurgia.slag_bricks", "Tijolos de Escória", "Slag Bricks");

        // ---- forged arrows ----
        k("item.metallurgia.forged_arrow", "Flecha Forjada", "Forged Arrow");
        k("item.metallurgia.forged_arrow.named", "Flecha de %s", "%s Arrow");
        k("entity.metallurgia.forged_arrow", "Flecha Forjada", "Forged Arrow");
        k("entity.metallurgia.forged_trident", "Tridente Forjado", "Forged Trident");
        g("arrows.title", "Flechas Forjadas", "Forged Arrows");
        g("arrows.1", "Funda uma Ponta de Flecha (20 mB). Na Bancada de Armas e Ferramentas: 1 ponta + 1 graveto + 1 pena = 4 flechas.",
                "Cast an Arrowhead (20 mB). At the Weapon and Tool Bench: 1 head + 1 stick + 1 feather = 4 arrows.");
        g("arrows.2", "Cada elemento dá um poder. Metal mais forte, poder maior. Fogo explode · Raio chama um raio · Gelo congela · Luz cega e queima mortos-vivos · Sombra dá Murchar e cura você · Água puxa o alvo.",
                "Each element gives a power. Stronger metal, stronger power. Fire explodes · Lightning calls a bolt · Ice freezes · Light blinds and burns the undead · Shadow withers and heals you · Water pulls the target.");
        g("arrows.3", "Vento joga tudo longe · Terra derruba e deixa lento · Vida cura você e quem está perto · Sangue faz sangrar · Arcano persegue o alvo · Vontade vira 3 flechas (5 do nível 5). Sem elemento, atravessa 1 a 3 criaturas. Explosão, raio e vento pegam você também.",
                "Wind throws everything away · Earth knocks down and slows · Life heals you and those nearby · Blood makes it bleed · Arcane chases the target · Will splits into 3 arrows (5 from level 5). With no element, it pierces 1 to 3 creatures. Explosions, lightning and wind hit you too.");
        steps("anim_arrows",
                "1. Ponta + graveto + pena", "1. Head + stick + feather",
                "2. 4 Flechas Forjadas", "2. 4 Forged Arrows",
                "3. Ponta de brasânio: flecha de fogo!", "3. Brasanium head: fire arrow!");

        // ---- chainmail ----
        k("guide.metallurgia.special.mail_coif", "Leve: +2% de velocidade", "Light: +2% speed");
        k("guide.metallurgia.special.mail_shirt", "Leve: +2% de velocidade", "Light: +2% speed");
        k("guide.metallurgia.special.mail_leggings", "Leve: +2% de velocidade", "Light: +2% speed");
        k("guide.metallurgia.special.mail_boots", "Leve: +2% de velocidade", "Light: +2% speed");
        g("chainmail.title", "Cota de Malha", "Chainmail");
        g("chainmail.1", "Faça o Molde de Anéis na Mesa de Moldar. 1 lingote (90 mB) dá 8 anéis de malha, já prontos, sem bigorna. O Molde de Arame dá 4 arames. Funciona com qualquer metal.",
                "Make the Mail Rings mold at the Shaping Table. 1 ingot (90 mB) makes 8 mail rings, ready to use, no anvil. The Wire mold makes 4 wires. Works with any metal.");
        g("chainmail.2", "Na Bancada de Armadura, anéis + couro fazem a cota de malha. Protege 65% da armadura de placas. Cada peça dá +2% de velocidade.",
                "At the Armor Bench, rings + leather make chainmail. It protects 65% as much as plate. Each piece gives +2% speed.");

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
        g("tempering.1", "Reaqueça a peça forjada e jogue na água de novo. A cor muda a cada 10 s: palha, bronze, roxo, azul. Clique direito para travar a cor.",
                "Reheat the forged piece and drop it in water again. The color changes every 10 s: straw, bronze, purple, blue. Right-click to lock the color.");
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
        g("mark.2", "Obras-primas ganham nome lendário e uma história de duas linhas, conforme o lugar onde foram forjadas.",
                "Masterworks get a legendary name and a two-line story, according to where they were forged.");
        steps("anim_masterwork",
                "1. Peça montada na bancada", "1. Piece assembled on the bench",
                "2. Pureza de obra-prima...", "2. Masterwork purity...",
                "3. Ganha um nome lendário!", "3. It gets a legendary name!");

        // ---- smith skill ----
        k("gui.metallurgia.forging.craft_skill", "%s nível %s", "%s level %s");
        k("metallurgia.craft.weaponsmith", "Armeiro de Armas", "Weaponsmith");
        k("metallurgia.craft.armorsmith", "Armeiro de Armaduras", "Armorsmith");
        k("metallurgia.craft.bowyer", "Arqueiro", "Bowyer");
        k("metallurgia.craft.sharpener", "Afiador", "Sharpener");
        k("metallurgia.craft.lapidary", "Lapidador", "Lapidary");
        k("guide.metallurgia.crafts.level", "Nível %s · %s%% para o próximo", "Level %s · %s%% to the next");
        g("crafts.title", "Ofícios", "Crafts");
        g("crafts.1", "Cada ofício tem seu nível, de 1 a 50. Armeiro de Armas: armas e ferramentas. Armeiro de Armaduras: armaduras, malha e acessórios. Arqueiro: arcos e bestas. Na bigorna conta o ofício da peça (placas e anéis: armaduras; braços de arco: arqueiro). Afiador: sobe afiando; faixa verde maior e mais lenta. Lapidador: sobe lapidando; a pedra perde menos vida e nasce mais pura.",
                "Each craft has its own level, 1 to 50. Weaponsmith: weapons and tools. Armorsmith: armor, mail and accessories. Bowyer: bows and crossbows. On the anvil the piece's craft counts (plates and rings: armor; bow limbs: bowyer). Sharpener: rises by sharpening; a wider, slower green band. Lapidary: rises by cutting; the stone loses less life and comes out purer.");
        // The smith's title (the book's last page): a new one every 10 levels of the best craft.
        k("metallurgia.rank.bronze", "Ferreiro de Bronze", "Bronze Smith");
        k("metallurgia.rank.silver", "Ferreiro de Prata", "Silver Smith");
        k("metallurgia.rank.gold", "Ferreiro de Ouro", "Gold Smith");
        k("metallurgia.rank.mithril", "Ferreiro de Mithril", "Mithril Smith");
        k("metallurgia.rank.adamantite", "Ferreiro de Adamantita", "Adamantite Smith");
        k("metallurgia.rank.grandmaster", "Grão-Mestre Ferreiro", "Grandmaster Smith");
        g("smith_title.title", "Seu Título", "Your Title");
        g("smith_title.1", "Seu título de ferreiro vem do nível do seu melhor ofício (veja Ofícios). A cada 10 níveis você ganha um título novo.",
                "Your smith title comes from the level of your best craft (see Crafts). Every 10 levels you earn a new title.");
        k("guide.metallurgia.smith_title.level", "Nível %s no seu melhor ofício", "Level %s in your best craft");
        k("guide.metallurgia.smith_title.next", "Próximo título: %s, no nível %s.", "Next title: %s, at level %s.");
        k("guide.metallurgia.smith_title.all", "Os títulos", "The titles");
        k("guide.metallurgia.smith_title.range", "%s: nível %s a %s", "%s: level %s to %s");
        k("guide.metallurgia.smith_title.from", "%s: nível %s", "%s: level %s");
        k("metallurgia.skill.level_up", "Você subiu para %s nível %s!", "You reached %s level %s!");
        k("metallurgia.skill.critical", "Golpe crítico! Pureza em dobro", "Critical strike! Double purity");
        k("metallurgia.skill.perk.10", "Nível 10: às vezes o conserto não gasta pepita.", "Level 10: repairs sometimes use no nugget.");
        k("metallurgia.skill.perk.20", "Nível 20: +1 de pureza nos golpes perfeitos.", "Level 20: +1 purity on perfect strikes.");
        k("metallurgia.skill.perk.30", "Nível 30: golpes críticos (pureza em dobro).", "Level 30: critical strikes (double purity).");
        k("metallurgia.skill.perk.40", "Nível 40: +10% de durabilidade no que você forja.", "Level 40: +10% durability on what you forge.");
        k("metallurgia.skill.perk.50", "Nível 50: Grão-Mestre Ferreiro! +1 de pureza a mais.", "Level 50: Grandmaster Smith! Another +1 purity.");
        g("skill.title", "Habilidade de Ferreiro", "Smithing Skill");
        g("skill.1", "Cada ofício (armas, armaduras, arcos) ganha experiência com cada golpe na bigorna e com cada peça montada. Até os erros ensinam um pouco. O nível vai de 1 a 50 e aparece na bigorna. Veja todos em Ofícios.",
                "Each craft (weapons, armor, bows) gains experience from every anvil strike and each piece assembled. Even mistakes teach a little. The level goes from 1 to 50 and shows at the anvil. See them all in Crafts.");
        g("skill.2", "Cada nível: +0,5% em todos os status do que você forja e zona da bigorna maior.\nNível 10: conserto às vezes sem gastar pepita\nNível 20: +1 de pureza no perfeito\nNível 30: golpe crítico (pureza em dobro)\nNível 40: +10% de durabilidade\nNível 50: Grão-Mestre, +1 de pureza a mais",
                "Every level: +0.5% to all stats of what you forge and a wider anvil zone.\nLevel 10: repairs sometimes free\nLevel 20: +1 purity on perfect\nLevel 30: critical strikes (double purity)\nLevel 40: +10% durability\nLevel 50: Grandmaster, another +1 purity");
        steps("anim_skill",
                "1. Martele bem: ganha experiência", "1. Hammer well: gain experience",
                "2. Sobe de nível de ferreiro", "2. Level up as a smith",
                "3. Suas peças saem melhores", "3. Your items come out better");

        // ---- decorative metalwork ----
        for (var kind : ModDecor.Kind.values()) {
            for (var metal : ModDecor.BLOCKS.get(kind).keySet()) {
                k("block.metallurgia." + kind.blockId(metal), String.format(kind.portuguese, metal.portugueseName()), String.format(kind.english, metal.englishName()));
            }
        }
        for (var metal : ModDecor.TAPESTRIES.keySet()) {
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
        for (var element : Element.values()) k("element.metallurgia." + element.id, element.portuguese, element.english);
        k("tooltip.metallurgia.skill", "Segure o clique esquerdo: %s · %s", "Hold left-click: %s · %s");
        k("skill.metallurgia.crossbow", "Virote Explosivo", "Exploding Bolt");
        k("tooltip.metallurgia.signature", "Poder exclusivo: %s", "Exclusive power: %s");
        k("tooltip.metallurgia.bow_charge", "Segure 3 s: círculo mágico e tiro de %s", "Hold 3 s: magic circle and a %s shot");
        k("tooltip.metallurgia.tool_area.pickaxe", "Em pé: minera %s e o veio inteiro (agachado: 1 bloco)", "Standing: mines %s and whole veins (sneaking: 1 block)");
        k("tooltip.metallurgia.tool_area.shovel", "Em pé: cava %s (agachado: 1 bloco)", "Standing: digs %s (sneaking: 1 block)");
        k("tooltip.metallurgia.tool_area.axe", "Em pé: derruba a árvore inteira (agachado: 1 tronco)", "Standing: fells the whole tree (sneaking: 1 log)");
        k("tooltip.metallurgia.tool_area.hoe", "Em pé: colhe %s de plantas maduras (agachado: 1)", "Standing: harvests %s of ripe crops (sneaking: 1)");
        String[][] signatures = {
                {"ignite", "Meteoro", "Meteor"}, {"glacite", "Prisão de Gelo", "Ice Prison"}, {"umbrite", "Buraco Negro", "Black Hole"},
                {"solarite", "Pilar Solar", "Solar Pillar"}, {"fulgurite", "Raio em Cadeia", "Chain Lightning"}, {"abyssite", "Maremoto", "Tidal Wave"},
                {"resolvite", "Vontade Inquebrável", "Unbreakable Will"}, {"couragite", "Grito de Guerra", "War Cry"}, {"furorite", "Fúria", "Frenzy"},
                {"esperite", "Pulso de Esperança", "Pulse of Hope"}, {"vaporite", "Explosão de Vapor", "Steam Blast"}, {"eclipsite", "Eclipse", "Eclipse"},
                {"tempestite", "Tempestade", "Storm"}, {"ethereal_crystal", "Fase Etérea", "Ethereal Phase"}, {"blood_crystal", "Nova de Sangue", "Blood Nova"},
                {"void_crystal", "Fenda do Vazio", "Void Rift"}, {"solar_crystal", "Explosão Solar", "Sunburst"}, {"glacial_crystal", "Nevasca", "Blizzard"},
                {"spirit_crystal", "Espíritos Guardiões", "Guardian Spirits"},
                // the Nether metals
                {"cindrite", "Nuvem de Cinzas", "Ash Cloud"}, {"basaltium", "Pilares de Basalto", "Basalt Pillars"},
                {"magmarite", "Erupção", "Eruption"}, {"crimsonite", "Florescer Carmesim", "Crimson Bloom"},
                {"warpite", "Salto Distorcido", "Warp Strike"}, {"lamentite", "Lamento", "Lament"},
                {"pyrolite", "Chuva de Brasas", "Ember Rain"}, {"necrosite", "Toque Necrótico", "Necrotic Touch"},
                {"spectrite", "Grito Espectral", "Spectral Shriek"}, {"tartarite", "Juízo do Tártaro", "Tartarus' Judgment"},
                // the End metals
                {"purpurite", "Lâmina Púrpura", "Purple Blade"}, {"chorusite", "Passo do Coro", "Chorus Step"},
                {"levitite", "Projétil Levitante", "Levitating Shot"}, {"nebulite", "Névoa", "Nebula"},
                {"gravitite", "Poço Gravitacional", "Gravity Well"}, {"stellarite", "Chuva Estelar", "Star Rain"},
                {"chronite", "Parar o Tempo", "Time Stop"}, {"draconite", "Sopro do Dragão", "Dragon's Breath"}};
        for (String[] s : signatures) k("signature.metallurgia." + s[0], s[1], s[2]);
        g("combat.title", "Combate", "Combat");
        g("combat.1", "Clique para golpear. O golpe forte sai com a barra de ataque cheia. Acerto forte deixa rastro na cor do elemento.",
                "Click to strike. The strong blow needs a full attack bar. A strong hit leaves a trail in the element's color.");
        g("combat.2", "Habilidade: segure o clique esquerdo sem mirar em bloco. Barrinha cinza: carregando. Azul (1 s): já pode soltar. Rosa (2,5 s): carga máxima. Solte para usar. Vale para armas, escudo e besta.",
                "Skill: hold left-click, not aiming at a block. Gray bar: charging. Blue (1 s): you can let go. Pink (2.5 s): full charge. Let go to use it. It works for weapons, shield and crossbow.");
        g("skills.title", "Habilidades", "Skills");
        g("skills.1", "Toda arma forjada tem uma habilidade. Segure o clique esquerdo por 1 s e solte; por 2,5 s sai mais forte. O metal dá o elemento: Fogo queima, Gelo congela, Raio chama raios, Luz atira laser, Sombra abre buraco negro, Água empurra, Vento joga para cima, Terra treme, Vida cura, Sangue rouba vida, Arcano dá dano mágico, Vontade dá escudo.",
                "Every forged weapon has a skill. Hold left-click for 1 s and let go; for 2.5 s it is stronger. The metal gives the element: Fire burns, Ice freezes, Lightning calls bolts, Light shoots lasers, Shadow opens a black hole, Water pushes, Wind throws up, Earth shakes, Life heals, Blood steals life, Arcane deals magic damage, Will gives a shield.");
        g("skills.2", "Katana: avanço; segurando, Iaijutsu (corte em linha). Espada Longa: giro. Montante: onda de lâmina. Rapieira: estocada tripla. Adagas: Passo Sombrio. Maças e martelos: terremoto. Machados e lâmina dupla: giro. Foice: rouba vida. Lanças: investida. Tridente: tempestade. Escudo: investida.",
                "Katana: dash; holding, Iaijutsu (a cut in a line). Longsword: spin. Greatsword: blade wave. Rapier: triple thrust. Daggers: Shadow Step. Maces and hammers: earthquake. Axes and double blade: spin. Scythe: steals life. Spears: charge. Trident: storm. Shield: bash.");
        g("skills.3", "Arco: puxe por 3 segundos e um círculo mágico se forma; solte para o tiro do elemento (bola de fogo, raio, laser, estilhaços de gelo, mísseis arcanos...).",
                "Bow: draw for 3 seconds and a magic circle forms; let go for the element's shot (fireball, lightning, laser, ice shards, arcane missiles...).");
        g("skills.5", "Ferramentas crescem com o nível do metal (agachado, minera 1 bloco). Nível 3: 3x3, veio e árvore inteira. Nível 4: veio e árvore maiores, Pressa I. Nível 5: 3x3 com 2 de fundo, Pressa II, +1 de Fortuna. Nível 6 e lendárias: 5x5 com 2 de fundo, +2 de Fortuna, visão noturna no subterrâneo.",
                "Tools grow with the metal level (sneaking mines 1 block). Level 3: 3x3, whole veins and trees. Level 4: bigger veins and trees, Haste I. Level 5: 3x3 and 2 deep, Haste II, +1 Fortune. Level 6 and legendary: 5x5 and 2 deep, +2 Fortune, night vision underground.");
        g("skills.6", "Pá: mesma área da picareta. Enxada: colhe em volta e replanta. Fogo derrete o que minera, Sombra pega o minério inteiro, Vida dá colheita extra, Terra minera 30% mais rápido.",
                "Shovel: same area as the pickaxe. Hoe: harvests around and replants. Fire smelts what it mines, Shadow takes the whole ore, Life gives extra crops, Earth mines 30% faster.");

        g("skills.7", "Botão direito com a ferramenta liga a habilidade por 20 s; depois ela descansa 60 s. Picareta: Eficiência e Fortuna. Machado: Eficiência e árvores maiores. Pá: Eficiência e área maior. Enxada: colheitas extras e área maior.",
                "Right-click with the tool turns its skill on for 20 s; then it rests for 60 s. Pickaxe: Efficiency and Fortune. Axe: Efficiency and bigger trees. Shovel: Efficiency and a bigger area. Hoe: extra crops and a bigger area.");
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
        k("lapidary.metallurgia.broke", "A pedra quebrou! Voltaram %s pedras brutas.", "The stone broke! %s rough stones came back.");
        k("metallurgia.title.grand_smith", "[Grande Ferreiro]", "[Grand Smith]");
        k("metallurgia.title.grand_smith.announce", "%s agora é um Grande Ferreiro!", "%s is now a Grand Smith!");
        k("advancements.metallurgia.root.title", "Metallurgia", "Metallurgia");
        k("advancements.metallurgia.root.description", "O caminho do ferreiro", "The smith's road");
        k("advancements.metallurgia.ore.title", "Veio Novo", "A New Vein");
        k("advancements.metallurgia.ore.description", "Minere um minério da Metallurgia", "Mine a Metallurgia ore");
        k("advancements.metallurgia.forged.title", "Sem Impurezas", "No Impurities");
        k("advancements.metallurgia.forged.description", "Forje uma peça na bigorna até tirar as impurezas", "Beat a piece on the anvil until it is forged");
        k("advancements.metallurgia.assembled.title", "Peça por Peça", "Piece by Piece");
        k("advancements.metallurgia.assembled.description", "Monte um item numa bancada", "Put an item together at a bench");
        k("advancements.metallurgia.masterwork.title", "Obra-Prima", "Masterwork");
        k("advancements.metallurgia.masterwork.description", "Faça um item de qualidade Obra-prima", "Make an item of Masterwork quality");
        k("advancements.metallurgia.legendary.title", "Metal Lendário", "Legendary Metal");
        k("advancements.metallurgia.legendary.description", "Monte um item de metal lendário", "Put together an item of a legendary metal");
        k("advancements.metallurgia.fusion.title", "Fusão", "Fusion");
        k("advancements.metallurgia.fusion.description", "Monte um item de uma fusão", "Put together an item of a fusion");
        k("advancements.metallurgia.armor_set.title", "Armadura Completa", "Full Armor");
        k("advancements.metallurgia.armor_set.description", "Forje as 4 peças de armadura de um mesmo metal", "Forge all 4 armor pieces of one metal");
        k("advancements.metallurgia.wings.title", "Asas de Metal", "Metal Wings");
        k("advancements.metallurgia.wings.description", "Monte um par de asas", "Put together a pair of wings");
        k("advancements.metallurgia.bowyer.title", "Corda Esticada", "Taut String");
        k("advancements.metallurgia.bowyer.description", "Monte um arco ou uma besta", "Put together a bow or a crossbow");
        k("advancements.metallurgia.edge.title", "Fio na Pedra", "Edge on the Stone");
        k("advancements.metallurgia.edge.description", "Afie uma lâmina no rebolo", "Sharpen a blade on the grindstone");
        k("advancements.metallurgia.razor.title", "Navalha", "Razor");
        k("advancements.metallurgia.razor.description", "Deixe um fio em 100%", "Get an edge to 100%");
        k("advancements.metallurgia.gem.title", "Primeira Lapidação", "First Cut");
        k("advancements.metallurgia.gem.description", "Lapide uma pedra na Mesa de Lapidação", "Cut a stone at the Lapidary Table");
        k("advancements.metallurgia.flawless.title", "Sem Defeito", "Flawless");
        k("advancements.metallurgia.flawless.description", "Lapide uma peça com 95 de pureza ou mais", "Cut a piece of 95 purity or more");
        k("advancements.metallurgia.weaponsmith_10.title", "Armeiro de Armas 10", "Weaponsmith 10");
        k("advancements.metallurgia.weaponsmith_10.description", "Chegue ao nível 10 de Armeiro de Armas", "Reach Weaponsmith level 10");
        k("advancements.metallurgia.weaponsmith_20.title", "Armeiro de Armas 20", "Weaponsmith 20");
        k("advancements.metallurgia.weaponsmith_20.description", "Chegue ao nível 20 de Armeiro de Armas", "Reach Weaponsmith level 20");
        k("advancements.metallurgia.weaponsmith_30.title", "Armeiro de Armas 30", "Weaponsmith 30");
        k("advancements.metallurgia.weaponsmith_30.description", "Chegue ao nível 30 de Armeiro de Armas", "Reach Weaponsmith level 30");
        k("advancements.metallurgia.armorsmith_10.title", "Armeiro de Armaduras 10", "Armorsmith 10");
        k("advancements.metallurgia.armorsmith_10.description", "Chegue ao nível 10 de Armeiro de Armaduras", "Reach Armorsmith level 10");
        k("advancements.metallurgia.armorsmith_20.title", "Armeiro de Armaduras 20", "Armorsmith 20");
        k("advancements.metallurgia.armorsmith_20.description", "Chegue ao nível 20 de Armeiro de Armaduras", "Reach Armorsmith level 20");
        k("advancements.metallurgia.armorsmith_30.title", "Armeiro de Armaduras 30", "Armorsmith 30");
        k("advancements.metallurgia.armorsmith_30.description", "Chegue ao nível 30 de Armeiro de Armaduras", "Reach Armorsmith level 30");
        k("advancements.metallurgia.bowyer_10.title", "Arqueiro 10", "Bowyer 10");
        k("advancements.metallurgia.bowyer_10.description", "Chegue ao nível 10 de Arqueiro", "Reach Bowyer level 10");
        k("advancements.metallurgia.bowyer_20.title", "Arqueiro 20", "Bowyer 20");
        k("advancements.metallurgia.bowyer_20.description", "Chegue ao nível 20 de Arqueiro", "Reach Bowyer level 20");
        k("advancements.metallurgia.bowyer_30.title", "Arqueiro 30", "Bowyer 30");
        k("advancements.metallurgia.bowyer_30.description", "Chegue ao nível 30 de Arqueiro", "Reach Bowyer level 30");
        k("advancements.metallurgia.sharpener_10.title", "Afiador 10", "Sharpener 10");
        k("advancements.metallurgia.sharpener_10.description", "Chegue ao nível 10 de Afiador", "Reach Sharpener level 10");
        k("advancements.metallurgia.sharpener_20.title", "Afiador 20", "Sharpener 20");
        k("advancements.metallurgia.sharpener_20.description", "Chegue ao nível 20 de Afiador", "Reach Sharpener level 20");
        k("advancements.metallurgia.sharpener_30.title", "Afiador 30", "Sharpener 30");
        k("advancements.metallurgia.sharpener_30.description", "Chegue ao nível 30 de Afiador", "Reach Sharpener level 30");
        k("advancements.metallurgia.lapidary_10.title", "Lapidador 10", "Lapidary 10");
        k("advancements.metallurgia.lapidary_10.description", "Chegue ao nível 10 de Lapidador", "Reach Lapidary level 10");
        k("advancements.metallurgia.lapidary_20.title", "Lapidador 20", "Lapidary 20");
        k("advancements.metallurgia.lapidary_20.description", "Chegue ao nível 20 de Lapidador", "Reach Lapidary level 20");
        k("advancements.metallurgia.lapidary_30.title", "Lapidador 30", "Lapidary 30");
        k("advancements.metallurgia.lapidary_30.description", "Chegue ao nível 30 de Lapidador", "Reach Lapidary level 30");
        k("advancements.metallurgia.grand_smith.title", "Grande Ferreiro", "Grand Smith");
        k("advancements.metallurgia.grand_smith.description", "Todos os ofícios no nível 30, uma armadura completa de cada metal e cada tipo de arma forjados por você", "Every craft at level 30, a full armor of every metal and every kind of weapon forged by you");
        k("container.metallurgia.lapidary", "Mesa de Lapidação", "Lapidary Table");
        k("gui.metallurgia.lapidary.help", "Segure o clique e siga a faixa verde com o mouse", "Hold the click and follow the green band with the mouse");
        k("gui.metallurgia.lapidary.progress", "Lapidação %s%%", "Cut %s%%");
        k("gui.metallurgia.lapidary.life", "Vida da pedra %s%%", "Stone's life %s%%");
        k("lapidary.metallurgia.need", "Precisa de %s pedras para: %s", "Needs %s gems for: %s");
        k("lapidary.metallurgia.done", "%s lapidada! Qualidade do corte: %s", "%s cut! Cut quality: %s");
        k("lapidary.metallurgia.gems", "Pedras: %s (o corte precisa de %s) · %s", "Gems: %s (the cut needs %s) · %s");
        k("lapidary.metallurgia.full", "A mesa só aceita até 9 pedras de um tipo", "The table only takes up to 9 gems of one kind");
        k("lapidary.metallurgia.cut", "Corte: %s (%s pedras)", "Cut: %s (%s gems)");
        g("gems.title", "Pedras e Cristais", "Gems and Crystals");
        g("gems.0", "Gema é pedra preciosa ou cristal. Não é metal e não vira lingote. Pedras: Jade, Rubi, Safira, Topázio, Esmeralda, Ametista e Quartzo. Cristais: Etéreo, Sangue, Vazio, Solar, Glacial e Espiritual. Cristais só entram no cadinho para fazer fusão.",
                "A gem is a precious stone or a crystal. It is not a metal and makes no ingots. Stones: Jade, Ruby, Sapphire, Topaz, Emerald, Amethyst and Quartz. Crystals: Ethereal, Blood, Void, Solar, Glacial and Spirit. Crystals only go in the crucible for a fusion.");
        g("gems.1", "Pedras são lapidadas, não derretidas. Coloque pedras brutas na Mesa de Lapidação e clique com o Cinzel: a câmera desce e a pedra raspa na mesa. Segure o clique e siga a faixa verde da barra à direita. Fora dela a pedra lasca e perde vida (barra de baixo). Sem vida, ela quebra e só metade das pedras volta. A pureza começa em 30, sobe com a vida e a precisão, e soma 1 por nível de Lapidador.",
                "Stones are cut, not melted. Put rough stones on the Lapidary Table and strike with the Chisel on the shine: 5 strikes make the piece. On the shine: +8 purity. Off it: −4. It starts at 30 and adds 1 per smith level. 100 only at level 30, with 5 clean cuts.");
        g("gems.2", "Trocar o corte: agachado, mão vazia, clique na mesa. Sem agachar, a mão vazia pega as pedras de volta. Cada 90 mB da peça gasta 1 pedra. Monte as peças como as de metal.",
                "To change the cut: sneak and click the table with an empty hand. Not sneaking, an empty hand takes the stones back. Each 90 mB of the piece uses 1 stone. Assemble the pieces like metal ones.");


        // ---- looks (hair, capes and wings) ----
        for (var effect : AccessoryEffect.values()) {
            k("item.metallurgia." + effect.itemId(), effect.portuguese, effect.english);
            k("accessory.metallurgia." + effect.id + ".desc", effect.portugueseDescription, effect.englishDescription);
        }
        k("accessory.metallurgia.slot.hair", "Slot de cabelo", "Hair slot");
        k("accessory.metallurgia.slot.cape", "Slot de capa", "Cape slot");
        k("accessory.metallurgia.slot.wings", "Slot de asas", "Wings slot");
        k("accessory.metallurgia.cosmetic", "Só visual: funciona com qualquer armadura", "Looks only: works with any armor");
        g("archery.title", "Arcos e Bestas", "Bows and Crossbows");
        g("archery.1", "Funda 2 Braços de Arco. Na Bancada de Arqueiro, coloque as peças e clique com o martelo: encaixe o corpo do arco, depois a corda, e clique nos círculos para esticá-la.",
                "Cast 2 Bow Limbs. At the Archery Bench, place the pieces and click with the hammer: fit the bow's body, then the string, and click the circles to tension it.");
        g("archery.2", "Arco: 2 braços + linha (ou 1 arame) + couro. Besta: 1 braço + linha + gancho + 2 gravetos. Cada nível do metal: +8% de dano na flecha e +6% de velocidade ao puxar.",
                "Bow: 2 limbs + string (or 1 wire) + leather. Crossbow: 1 limb + string + hook + 2 sticks. Each metal level: +8% arrow damage and +6% draw speed.");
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
        steps("anim_bench",
                "1. Lâmina na bancada", "1. Blade on the bench",
                "2. Guarda e couro junto", "2. Guard and leather with it",
                "3. Encaixe as partes e crave os pinos", "3. Fit the parts and drive the pins",
                "4. Espada pronta!", "4. Sword done!");

        // ---- legendary metals ----
        k("metallurgia.skill.too_low", "Só um ferreiro nível %s trabalha metais lendários.", "Only a level %s smith can work legendary metals.");
        k("guide.metallurgia.special.wings", "Plana como um élitro", "Glides like an elytra");
        k("guide.metallurgia.special.crown", "+2 corações", "+2 hearts");
        k("guide.metallurgia.special.halo", "Regeneração", "Regeneration");
        k("guide.metallurgia.special.horns", "Força", "Strength");
        k("guide.metallurgia.special.scepter", "Raio do elemento (recarga 3 s)", "Elemental beam (3 s cooldown)");
        g("intro.book", "Perdeu o manual? Faça outro com um livro e o martelo de ferreiro. Suas anotações e descobertas continuam.",
                "Lost the manual? Make another with a book and the smith's hammer. Your notes and discoveries stay.");
        g("ores.title", "Minérios", "Ores");
        g("ores.1", "Minério forte é mais raro, tem veio menor e é mais duro. Sem a picareta certa, não solta nada.",
                "Stronger ore is rarer, with smaller veins, and harder. Without the right pickaxe it drops nothing.");
        g("ores.2", "Nível que cada minério pede: estanho, zinco, chumbo, bismuto, jade = 1 · prata, níquel, cromo, rubi, safira, topázio = 2 · cobalto, titânio, platina, oricalco, mithril, lumínio = 3 · adamantita, brasânio, umbrálio, tungstênio = 4 · astrálio, Nether 1 a 5 = 5 · lendários, Nether 6 a 10 = 6 · cristais fantásticos = 7.",
                "Level each ore needs: tin, zinc, lead, bismuth, jade = 1 · silver, nickel, chromium, ruby, sapphire, topaz = 2 · cobalt, titanium, platinum, orichalcum, mithril, luminium = 3 · adamantite, brasanium, umbralium, tungsten = 4 · astralium, Nether 1 to 5 = 5 · legendary ores, Nether 6 to 10 = 6 · fantasy crystals = 7.");
        g("ores.3", "Nível das picaretas: pedra, cobre, estanho, zinco, chumbo, bismuto, bronze, latão = 1 · ferro, prata, níquel, cromo, electrum, jade, ametista, quartzo = 2 · aço, aço-níquel, aço inox, damasco, diamante, rubi, safira, topázio = 3 · cobalto, titânio, platina, oricalco, mithril, lumínio, esmeralda = 4 · adamantita, brasânio, umbrálio, tungstênio, carbeto, netherite, Nether 1 a 3 = 5 · astrálio, aurorita, Nether 4 a 10 = 6 · lendários, cristais e fusões = 7.",
                "Pickaxe levels: stone, copper, tin, zinc, lead, bismuth, bronze, brass = 1 · iron, silver, nickel, chromium, electrum, jade, amethyst, quartz = 2 · steel, nickel steel, stainless steel, damascus, diamond, ruby, sapphire, topaz = 3 · cobalt, titanium, platinum, orichalcum, mithril, luminium, emerald = 4 · adamantite, brasanium, umbralium, tungsten, carbide, netherite, Nether 1 to 3 = 5 · astralium, aurorite, Nether 4 to 10 = 6 · legendary metals, crystals and fusions = 7.");
        g("ores.4", "Nível 1: em quase toda caverna. Nível 3 em diante: 1 a 3 veios pequenos por chunk. Lendários: 1 veio a cada 2 chunks do bioma. Cristais: 1 a cada 3. Do nível 5 em diante, explosões não destroem o minério.",
                "Level 1: in almost every cave. Level 3 on: 1 to 3 small veins per chunk. Legendary: 1 vein every 2 chunks of their biome. Crystals: 1 every 3. From level 5 on, explosions do not destroy the ore.");
        g("ores.5", "Nível 1 solta 1 a 3 brutos; os outros, 1 (mais com Fortuna). Chunks já gerados não mudam.",
                "Level 1 drops 1 to 3 raw; the others, 1 (more with Fortune). Chunks already generated do not change.");
        g("fusions.armor", "Armadura de fusão: cada peça dá +2 corações (+8 com as 4, mesmo misturando fusões). Com as 4 da mesma fusão: Regeneração I, Força I e Resistência I sempre, os efeitos dos dois materiais e um poder próprio:",
                "Fusion armor: each piece gives +2 hearts (+8 with all 4, even mixing fusions). With all 4 of the same fusion: Regeneration I, Strength I and Resistance I at all times, the effects of both materials and a power of its own:");
        g("fusions.armor.2", "Astral: Velocidade II, Salto III, sem dano de queda · Anímico: Resistência II, Regeneração II, rouba 30% do dano como vida · Prismático: Absorção II a cada 30 s, Regeneração II no sol · Ascendita: Resistência II, Regeneração II, não morre a cada 30 s · Valorita: Força III, Pressa II · Cataclismita: Força II, Velocidade II, raio em quem te acerta (a cada 5 s) · Infernita: Força II, quem te bate pega fogo, lava e fogo te curam.",
                "Astral: Speed II, Jump Boost III, no fall damage · Animic: Resistance II, Regeneration II, steals 30% of the damage as health · Prismatic: Absorption II every 30 s, Regeneration II in the sun · Ascendite: Resistance II, Regeneration II, does not die every 30 s · Valorite: Strength III, Haste II · Cataclysmite: Strength II, Speed II, lightning on whoever hits you (every 5 s) · Infernite: Strength II, whoever hits you catches fire, lava and fire heal you.");
        g("fusions.gear", "Toda fusão também faz Cetro e Escudo. Cetro: cabo da fusão + lingote de ouro + 1 rebite; o raio dá 11 de dano. Escudo: 3 placas da fusão + 1 cabo + 2 rebites.",
                "Every fusion also makes a Scepter and a Shield. Scepter: fusion handle + gold ingot + 1 rivet; its beam deals 11 damage. Shield: 3 fusion plates + 1 handle + 2 rivets.");
        g("cosmetics.fusions", "As 7 fusões também têm capa e asas. Capa: 2 lingotes da fusão no lugar do metal. Asas: 2 placas da fusão, 2 membranas de phantom e 4 rebites.",
                "The 7 fusions have capes and wings too. Cape: 2 fusion ingots instead of the metal. Wings: 2 fusion plates, 2 phantom membranes and 4 rivets.");
        g("nether_metals.title", "Metais do Nether", "Nether Metals");
        g("nether_metals.1", "Dez metais que só nascem no Nether, cada um melhor que o anterior: mais fortes que a adamantita, mais fracos que os lendários. Onde nascem: 1 Cinzarita (Nether Wastes, Y 10 a 70) · 2 Basáltio (Basalt Deltas, Y 10 a 90, também no basalto e na pedra-negra) · 3 Magmarita (Nether todo, Y 10 a 32, perto do mar de lava) · 4 Carmesita (Crimson Forest, Y 10 a 90) · 5 Distorcita (Warped Forest, Y 10 a 90) · 6 Lamentita (Soul Sand Valley, Y 20 a 90) · 7 Pirolita (Nether todo, Y 20 a 40) · 8 Necrosita (Soul Sand Valley, Y 10 a 40) · 9 Espectrita (Nether todo, no teto, Y 100 a 120) · 10 Tartarita (Nether todo, Y 10 a 20, logo acima da lava).",
                "Ten metals found only in the Nether, each better than the one before: stronger than adamantite, weaker than the legendary metals. Where they are: 1 Cindrite (Nether Wastes, Y 10 to 70) · 2 Basaltium (Basalt Deltas, Y 10 to 90, also in basalt and blackstone) · 3 Magmarite (the whole Nether, Y 10 to 32, by the lava sea) · 4 Crimsonite (Crimson Forest, Y 10 to 90) · 5 Warpite (Warped Forest, Y 10 to 90) · 6 Lamentite (Soul Sand Valley, Y 20 to 90) · 7 Pyrolite (the whole Nether, Y 20 to 40) · 8 Necrosite (Soul Sand Valley, Y 10 to 40) · 9 Spectrite (the whole Nether, at the ceiling, Y 100 to 120) · 10 Tartarite (the whole Nether, Y 10 to 20, just above the lava).");
        g("nether_metals.2", "Picareta: do 1 ao 5, nível 5 (netherite ou adamantita); do 6 ao 10, nível 6. A picareta de Carmesita (4) em diante já minera os do 6 ao 10.",
                "Pickaxe: 1 to 5 need level 5 (netherite or adamantite); 6 to 10 need level 6. From the Crimsonite pickaxe (4) on, it mines 6 to 10.");
        g("nether_metals.3", "Só derretem num cadinho que está no Nether: monte a forja lá. No Nether o ar é 400 °C mais quente e o fogo queima 25% mais forte, com limites 25% maiores. Fundem de 2.700 °C (Cinzarita) a 3.450 °C (Tartarita), em cadinho refratário. Depois de virar lingote ou peça, trabalha-se em qualquer lugar.",
                "They only melt in a crucible that is in the Nether: build the forge there. In the Nether the air is 400 °C hotter and fire burns 25% hotter, with 25% higher limits. They melt from 2,700 °C (Cindrite) to 3,450 °C (Tartarite), in a refractory crucible. Once an ingot or a piece, they can be worked anywhere.");
        g("nether_metals.4", "Ferreiro: nível 15 do 1 ao 3, 20 do 4 ao 7 e 25 do 8 ao 10.",
                "Smith: level 15 for 1 to 3, 20 for 4 to 7 and 25 for 8 to 10.");
        g("nether_metals.items", "Pó, bloco e mostruário", "Dust, block and showcase");
        g("nether_metals.7", "Como os outros minérios: o Triturador faz 2 pós de cada bruto (lavados no caldeirão rendem mais), 9 lingotes fazem o bloco do metal e 9 brutos o bloco bruto. Com 2 brutos sai a Amostra, com 6 o Mostruário, para a sala de troféus. Cada um também tem grade, corrente, portão, lanterna e estandarte. Não viram cota de malha, capacete samurai nem armadura de cavalo.",
                "Like the other ores: the Crusher makes 2 dusts from each raw ore (washed in a cauldron they give more), 9 ingots make the metal block and 9 raw ores the raw block. 2 raw ores make the Specimen, 6 the Showcase, for the trophy room. Each also has bars, chain, gate, lantern and banner. They make no chainmail, samurai helmets or horse armor.");
        g("nether_metals.skills", "Poderes", "Powers");
        g("nether_metals.5", "Habilidade da arma (segure e solte) · ao acertar: Cinzarita: Nuvem de Cinzas, cega e deixa lento · 15% de cegar. Basáltio: Pilares de Basalto, joga para cima · empurra mais. Magmarita: Erupção, 3 ondas de fogo · põe fogo. Carmesita: Florescer Carmesim, fere em volta e cura você · cura 10% do golpe. Distorcita: Salto Distorcido, salta 8 blocos cortando o caminho · 10% de jogar o alvo longe.",
                "Weapon skill (hold and let go) · on hit: Cindrite: Ash Cloud, blinds and slows · 15% to blind. Basaltium: Basalt Pillars, throws up · pushes farther. Magmarite: Eruption, 3 waves of fire · sets on fire. Crimsonite: Crimson Bloom, hurts around and heals you · heals 10% of the hit. Warpite: Warp Strike, leaps 8 blocks cutting the way · 10% to throw the target away.");
        g("nether_metals.6", "Lamentita: Lamento, almas perseguem 4 inimigos · lentidão. Pirolita: Chuva de Brasas · +30% em alvo pegando fogo. Necrosita: Toque Necrótico, murchar em volta e absorção para você · murchar. Espectrita: Grito Espectral, atravessa paredes · até +20% em alvo de armadura. Tartarita: Juízo do Tártaro, explosão sem quebrar blocos e escudo · +1% por bloco abaixo de Y 40. Armadura completa: resistência a fogo (1, 3, 7, 10), sem empurrão (2), lava vira magma sob os pés (3), regeneração abaixo da metade (4), sem dano de queda (5), velocidade na areia das almas (6), força (7), imune a murchar (8), queda lenta (9), força II no Nether (10).",
                "Lamentite: Lament, souls chase 4 enemies · slowness. Pyrolite: Ember Rain · +30% on a burning target. Necrosite: Necrotic Touch, wither around and absorption for you · wither. Spectrite: Spectral Shriek, through walls · up to +20% on armored targets. Tartarite: Tartarus' Judgment, a blast that breaks no blocks and a shield · +1% per block below Y 40. Full armor: fire resistance (1, 3, 7, 10), no knockback (2), lava turns to magma under your feet (3), regeneration below half health (4), no fall damage (5), speed on soul sand (6), strength (7), immune to wither (8), slow falling (9), strength II in the Nether (10).");
        g("end_metals.title", "Metais do End", "End Metals");
        g("end_metals.1", "Oito metais que só nascem na pedra do End, cada um melhor que o anterior: mais fortes que os do Nether, mais fracos que os lendários. Onde nascem: 1 Purpurita (End Highlands e End Midlands, Y 40 a 80) · 2 Corusita (End Highlands, nas florestas de coro, Y 40 a 80) · 3 Levitita (ilhas de fora, Y 45 a 85) · 4 Nebulita (End Midlands, Y 20 a 70) · 5 Gravitita (End Barrens, embaixo das ilhas, Y 0 a 60) · 6 Estelarita (Small End Islands e topo das Highlands, Y 50 a 80) · 7 Cronita (ilhas de fora, Y 10 a 70, rara) · 8 Draconita (só na ilha principal, Y 20 a 70).",
                "Eight metals found only in end stone, each better than the one before: stronger than the Nether metals, weaker than the legendary ones. Where they are: 1 Purpurite (End Highlands and End Midlands, Y 40 to 80) · 2 Chorusite (End Highlands, in the chorus forests, Y 40 to 80) · 3 Levitite (the outer islands, Y 45 to 85) · 4 Nebulite (End Midlands, Y 20 to 70) · 5 Gravitite (End Barrens, under the islands, Y 0 to 60) · 6 Stellarite (Small End Islands and the top of the Highlands, Y 50 to 80) · 7 Chronite (the outer islands, Y 10 to 70, rare) · 8 Draconite (only on the main island, Y 20 to 70).");
        g("end_metals.dragon", "A Draconita não sai da pedra enquanto o dragão estiver vivo: derrote-o primeiro.",
                "Draconite does not come out of the stone while the dragon lives: defeat it first.");
        g("end_metals.2", "Picareta: do 1 ao 4, nível 6; do 5 ao 8, nível 7 (lendária). A picareta de Nebulita (4) em diante já minera os do 5 ao 8.",
                "Pickaxe: 1 to 4 need level 6; 5 to 8 need level 7 (legendary). From the Nebulite pickaxe (4) on, it mines 5 to 8.");
        g("end_metals.3", "Só derretem num cadinho refratário que está no End: monte a forja lá. Fundem de 3.460 °C (Purpurita) a 3.540 °C (Draconita). Depois de virar lingote ou peça, trabalha-se em qualquer lugar.",
                "They only melt in a refractory crucible that is in the End: build the forge there. They melt from 3,460 °C (Purpurite) to 3,540 °C (Draconite). Once an ingot or a piece, they can be worked anywhere.");
        g("end_metals.4", "Ferreiro: nível 25 do 1 ao 4 e 30 do 5 ao 8.", "Smith: level 25 for 1 to 4 and 30 for 5 to 8.");
        g("end_metals.items", "Pó, bloco e mostruário", "Dust, block and showcase");
        g("end_metals.7", "Como os outros minérios: o Triturador faz 2 pós de cada bruto (lavados no caldeirão rendem mais), 9 lingotes fazem o bloco do metal e 9 brutos o bloco bruto. Com 2 brutos sai a Amostra, com 6 o Mostruário, para a sala de troféus; a Estelarita e a Draconita brilham. Cada um também tem grade, corrente, portão, lanterna e estandarte. Não viram cota de malha, capacete samurai nem armadura de cavalo.",
                "Like the other ores: the Crusher makes 2 dusts from each raw ore (washed in a cauldron they give more), 9 ingots make the metal block and 9 raw ores the raw block. 2 raw ores make the Specimen, 6 the Showcase, for the trophy room; Stellarite and Draconite glow. Each also has bars, chain, gate, lantern and banner. They make no chainmail, samurai helmets or horse armor.");
        g("end_metals.skills", "Poderes", "Powers");
        g("end_metals.5", "Habilidade da arma (segure e solte) · ao acertar: Purpurita: Lâmina Púrpura, corte em arco à frente · 30% do golpe em quem está ao lado do alvo. Corusita: Passo do Coro, surge atrás do inimigo mais perto e golpeia · 20% de curar 1 coração. Levitita: Projétil Levitante, os 3 inimigos mais perto flutuam · 15% de fazer o alvo flutuar. Nebulita: Névoa, cega, deixa lento e fraco em volta · 10% de fraqueza.",
                "Weapon skill (hold and let go) · on hit: Purpurite: Purple Blade, an arc cut in front · 30% of the hit to whoever stands next to the target. Chorusite: Chorus Step, appears behind the nearest enemy and strikes · 20% to heal 1 heart. Levitite: Levitating Shot, the 3 nearest enemies float up · 15% to make the target float. Nebulite: Nebula, blinds, slows and weakens around · 10% to weaken.");
        g("end_metals.6", "Gravitita: Poço Gravitacional, puxa tudo para o centro e esmaga · puxa o alvo até você. Estelarita: Chuva Estelar, 6 estrelas caem nos inimigos · marca o alvo, +15% em alvo marcado. Cronita: Parar o Tempo, tudo em volta para por 2 s · 10% de parar o alvo por um instante. Draconita: Sopro do Dragão, nuvem que queima por 2,5 s · +25% em endermen, endermites, shulkers e no dragão. Armadura completa: metade do dano de queda (1), 10% de escapar de um golpe forte com teleporte (2), queda lenta (3), invisível parado (4), sem empurrão (5), visão noturna (6), +15% de velocidade de ataque (7), resistência e impulso no começo do voo de élitro (8).",
                "Gravitite: Gravity Well, pulls everything to the middle and crushes · pulls the target to you. Stellarite: Star Rain, 6 stars fall on the enemies · marks the target, +15% on a marked target. Chronite: Time Stop, everything around stands still for 2 s · 10% to stop the target for a moment. Draconite: Dragon's Breath, a cloud that burns for 2.5 s · +25% on endermen, endermites, shulkers and the dragon. Full armor: half fall damage (1), 10% to blink away from a heavy hit (2), slow falling (3), invisible while standing still (4), no knockback (5), night vision (6), +15% attack speed (7), resistance and a boost at the start of an elytra glide (8).");
        g("legendary.title", "Metais Lendários", "Legendary Metals");
        g("legendary.1", "Minérios dos elementos e dos sentimentos, só no Nether e no End. Pedem picareta nível 6, cadinho refratário a mais de 3.500 °C e ferreiro nível 30.",
                "Ores of the elements and the feelings, only in the Nether and the End. They need a level 6 pickaxe, a refractory crucible above 3,500 °C and a level 30 smith.");
        g("legendary.2", "Para chegar a 3.500 °C: grelha bem baixa, pó de brasânio ou vara de blaze e fole soprando.",
                "To reach 3,500 °C: a very low grill, brasanium dust or blaze rods and the bellows blowing.");
        steps("anim_legendary",
                "1. Minério lendário no Nether ou no End", "1. Legendary ore in the Nether or the End",
                "2. Grelha baixa, bem quente", "2. The grill low, very hot",
                "3. Ferreiro nível 30 na bigorna", "3. Level 30 smith on the anvil",
                "4. Armas com poderes, asas e coroa!", "4. Weapons with powers, wings and crown!");

        // ---- display blocks ----
        ModDisplay.BLOCKS.keySet().forEach(name -> {
            var type = ModDisplay.TYPES.get(name);
            var wood = ModDisplay.MATERIALS.get(name);
            String pt = switch (type) {
                                case WALL_MOUNT -> "Suporte de Parede de " + wood.portuguese();
                case SHIELD_MOUNT -> "Suporte de Escudo de " + wood.portuguese();
                case KATANA_RACK -> "Suporte de Katana de " + wood.portuguese();
                case ARMORY_RACK -> "Armeiro de " + wood.portuguese();
                case INGOT_SHELF -> "Estante de Barras de " + wood.portuguese();
                case DISPLAY_CASE -> "Vitrine";
                case HORIZONTAL_CASE -> "Vitrine Horizontal";
                case PEDESTAL -> "Pedestal de Pedra";
            };
            String en = switch (type) {
                                case WALL_MOUNT -> wood.english() + " Wall Mount";
                case SHIELD_MOUNT -> wood.english() + " Shield Mount";
                case KATANA_RACK -> wood.english() + " Katana Rack";
                case ARMORY_RACK -> wood.english() + " Armory Rack";
                case INGOT_SHELF -> wood.english() + " Ingot Shelf";
                case DISPLAY_CASE -> "Display Case";
                case HORIZONTAL_CASE -> "Horizontal Display Case";
                case PEDESTAL -> "Stone Pedestal";
            };
            k("block.metallurgia." + name, pt, en);
        });
        k("item.metallurgia.mannequin", "Manequim de Ferreiro", "Smith's Mannequin");
        k("entity.metallurgia.mannequin", "Manequim", "Mannequin");
        g("display.3", "Suporte de Escudo: pendure um escudo na parede. Manequim: coloque sobre um bloco e clique com armadura e espada.",
                "Shield Mount: hang a shield on the wall. Mannequin: place it on a block and click with armor and sword.");
        g("display.title", "Expositores", "Display Blocks");
        g("display.4", "Estante de Barras: clique com uma barra do mod. Cabem 16, e pode misturar metais. Mão vazia tira a de cima.",
                "Ingot Shelf: click with one of the mod's bars. It holds 16, and metals can be mixed. An empty hand takes the top one.");
        g("display.1", "Clique com um item para expor; mão vazia tira. Agachado com a mão vazia, gira. Olhe o item para ver nome e qualidade.",
                "Click with an item to display it; an empty hand takes it. Sneaking with an empty hand turns it. Look at the item to see its name and quality.");
        g("display.2", "Suporte de Parede (1 item, na parede) · Suporte de Katana (2 espadas deitadas) · Armeiro (4 em pé) · Vitrine (o item flutua girando) · Vitrine Horizontal (o item deitado no veludo, debaixo do vidro) · Pedestal de Pedra (espada cravada).",
                "Wall Mount (1 item, on a wall) · Katana Rack (2 swords lying) · Armory Rack (4 standing) · Display Case (the item floats, turning) · Horizontal Display Case (the item lying on velvet, under glass) · Stone Pedestal (sword in the stone).");
        steps("anim_display",
                "Suporte de Parede", "Wall Mount",
                "Suporte de Katana", "Katana Rack",
                "Armeiro", "Armory Rack",
                "Vitrine", "Display Case",
                "Pedestal de Pedra", "Stone Pedestal");

        // ---- h) chimney ----

        // ---- a) repair ----
        k("container.metallurgia.repairing", "Consertando", "Repairing");
        k("metallurgia.anvil.not_damaged", "Esse item não está gasto.", "This item is not worn.");
        k("gui.metallurgia.forging.durability", "Durabilidade: %s%%", "Durability: %s%%");
        k("gui.metallurgia.forging.nuggets", "Pepitas do metal: %s", "Nuggets of the metal: %s");
        k("gui.metallurgia.forging.no_nuggets", "Sem pepitas do mesmo metal no inventário!", "No nuggets of the same metal in your inventory!");
        k("gui.metallurgia.forging.repair_help", "Cada golpe usa 1 pepita · Esc ou Shift: sair", "Each strike uses 1 nugget · Esc or Shift: leave");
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
        k("gui.metallurgia.sharpen.help", "Segure o clique e siga a faixa verde com o mouse", "Hold the click and follow the green band with the mouse");
        k("gui.metallurgia.sharpen.edge", "Fio %s%%", "Edge %s%%");
        k("gui.metallurgia.sharpen.heat", "Calor", "Heat");
        k("gui.metallurgia.sharpen.overheated", "Superaqueceu! Solte para esfriar", "Overheated! Let go to cool it");
        k("tooltip.metallurgia.sharpness", "Afiada: +%s de dano (%s golpes)", "Sharp: +%s damage (%s hits)");
        k("tooltip.metallurgia.edge", "Fio: %s%% (passa para a arma)", "Edge: %s%% (passes on to the weapon)");
        g("sharpening.title", "Afiar", "Sharpening");
        g("sharpening.1", "Agachado, clique num Rebolo segurando uma lâmina. Maças, martelos, picaretas e pás não têm fio. Dá para afiar a lâmina solta: o fio passa para a arma.",
                "Sneak and click a Grindstone holding a blade. Maces, hammers, pickaxes and shovels have no edge. A loose blade can be sharpened: the edge passes to the weapon.");
        g("sharpening.2", "A câmera desce até o rebolo e a lâmina deita sobre a pedra. Segure o clique e mova o mouse: a lâmina desliza pela pedra, só na parte que corta. Siga a faixa verde da barra à direita; fora dela o fio se gasta.",
                "The camera comes down to the grindstone and the blade lies on the stone. Hold the click and move the mouse: the blade slides on the stone, only along its cutting part. Follow the green band of the bar on the right; out of it the edge wears away.");
        g("sharpening.3", "Pressionar esquenta o aço: solte antes de encher a barra, ou a peça perde a têmpera. Fio de 100%: +3 de dano por 40 golpes (80 no Damasco).",
                "Pressing heats the steel: let go before the bar fills, or the piece loses its temper. 100% edge: +3 damage for 40 hits (80 on Damascus).");

        // ---- c) Damascus steel ----
        k("metallurgia.anvil.fold", "Dobra %s/%s: aço e níquel em camadas", "Fold %s/%s: steel and nickel in layers");
        k("metallurgia.anvil.damascus", "As camadas se fundiram: Aço Damasco!", "The layers fused: Damascus steel!");
        k("tooltip.metallurgia.folds", "Dobras: %s/%s (Aço Damasco)", "Folds: %s/%s (Damascus steel)");
        g("damascus.title", "Aço Damasco", "Damascus Steel");
        g("damascus.1", "Ponha uma peça quente de Aço na bigorna e clique com um Lingote de Níquel. Cada clique dobra o metal e gasta o lingote.",
                "Put a hot Steel piece on the anvil and click with a Nickel Ingot. Each click folds the metal and uses the ingot.");
        g("damascus.2", "Com 3 dobras ela vira Aço Damasco: mais forte, e o fio dura o dobro. Continue martelando para ganhar pureza.",
                "After 3 folds it becomes Damascus Steel: stronger, and its edge lasts twice as long. Keep hammering for purity.");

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
        g("shields.1", "Escudos forjados bloqueiam como o vanilla. Quanto mais forte o metal, menos tempo o machado deixa o escudo desativado.",
                "Forged shields block like the vanilla one. The stronger the metal, the less time an axe disables the shield.");
        g("horses.1", "Armadura de cavalo forjada: protege cerca de um terço da armadura completa do metal.",
                "Forged horse armor: it protects about a third as much as the metal's full armor.");
        g("horses.2", "Ferraduras: clique direito no cavalo. Ele fica mais rápido para sempre: +4%, mais 2% por nível do metal.",
                "Horseshoes: right-click the horse. It gets faster for good: +4%, plus 2% per metal level.");
        k("guide.metallurgia.special.shield", "Bloqueia ataques; metal forte = desativa menos", "Blocks attacks; strong metal = disabled less");
        k("guide.metallurgia.special.horse_armor", "Protege o cavalo", "Protects the horse");
        k("guide.metallurgia.special.horseshoes", "Cavalo mais rápido", "Faster horse");

        // ---- g) villager orders ----
        k("metallurgia.order.wants", "Encomenda: %s de qualidade %s ou melhor. Pago %s esmeraldas.", "Order: %s of %s quality or better. I pay %s emeralds.");
        k("metallurgia.order.low_quality", "Qualidade baixa! Quero %s de qualidade %s ou melhor (%s esmeraldas).", "Quality too low! I want %s of %s quality or better (%s emeralds).");
        k("metallurgia.order.delivered", "Encomenda entregue: +%s esmeraldas!", "Order delivered: +%s emeralds!");
        g("orders.title", "Encomendas", "Orders");
        g("orders.1", "Armeiros, ferreiros de armaduras e ferramenteiros fazem encomendas. Agachado, clique direito no aldeão.",
                "Weaponsmiths, armorers and toolsmiths place orders. Sneak and right-click the villager.");
        g("orders.2", "Com o item e a qualidade pedidos, ele compra: Boa ~8, Excelente ~16, Obra-prima ~32 esmeraldas.",
                "With the item and quality asked, he buys it: Good ~8, Excellent ~16, Masterwork ~32 emeralds.");
    }

    /** Captions of the animated scenes of the manual, one per frame. */
    private static void animations() {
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
    }

    /** Frame captions: pairs of Portuguese and English texts, frame 0 first. */
    private static void steps(String animation, String... texts) {
        for (int i = 0; i < texts.length / 2; i++) g(animation + "." + i, texts[i * 2], texts[i * 2 + 1]);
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
