package com.metallurgia.accessory;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The crafted accessory effects. Each accessory is assembled on the Smithing Bench from a cast accessory
 * core (legendary metals only) and the extra item named here. It works only while the player wears a
 * full legendary armor set, and takes that metal's color.
 */
public enum AccessoryEffect {
    ORBITING_SWORDS("orbiting_swords", Items.IRON_SWORD, "Espadas Orbitais", "Orbiting Swords",
            "3 espadas giram à sua volta e cortam quem chegar perto", "3 swords circle you and cut whoever comes close"),
    ORBITING_SHIELDS("orbiting_shields", Items.SHIELD, "Escudos Orbitais", "Orbiting Shields",
            "3 escudos giram à sua volta e desviam flechas", "3 shields circle you and deflect arrows"),
    GUARDIAN_ANGEL("guardian_angel", Items.TOTEM_OF_UNDYING, "Anjo Guardião", "Guardian Angel",
            "Um anjo acima de você salva da morte (1 vez a cada 10 min)", "An angel above you saves you from death (once every 10 min)"),
    COMETS("comets", Items.FIRE_CHARGE, "Cometas", "Comets",
            "2 cometas em órbita queimam o inimigo mais perto", "2 orbiting comets burn the nearest enemy"),
    MAGIC_CIRCLE("magic_circle", Items.LAPIS_BLOCK, "Círculo Mágico", "Magic Circle",
            "Um círculo de runas sob os pés: regeneração leve", "A rune circle under your feet: light regeneration"),
    ELEMENTAL_ORBS("elemental_orbs", Items.ENDER_PEARL, "Esferas Elementais", "Elemental Orbs",
            "3 esferas disparam no inimigo mais perto", "3 orbs shoot at the nearest enemy"),
    WINGS_OF_LIGHT("wings_of_light", Items.PHANTOM_MEMBRANE, "Asas de Luz", "Wings of Light",
            "Asas nas costas: você plana devagar ao cair", "Wings on your back: you glide slowly when falling"),
    RUNE_HALO("rune_halo", Items.GLOWSTONE_DUST, "Auréola de Runas", "Rune Halo",
            "Runas acima da cabeça: -10% de dano recebido", "Runes above your head: -10% damage taken"),
    GRIMOIRE("grimoire", Items.BOOK, "Grimório Flutuante", "Floating Grimoire",
            "Um livro aberto ao lado: pressa para minerar", "An open book at your side: haste for mining"),
    CRYSTALS("crystals", Items.AMETHYST_SHARD, "Cristais Flutuantes", "Floating Crystals",
            "Cristais sobem e descem: absorção a cada 30 s", "Crystals rise and fall: absorption every 30 s"),
    SPECTRAL_CHAINS("spectral_chains", Items.IRON_CHAIN, "Correntes Espectrais", "Spectral Chains",
            "Correntes giram: seus golpes podem prender o alvo (lentidão)", "Chains spin: your hits may bind the target (slowness)"),
    SPIRIT_LANTERN("spirit_lantern", Items.LANTERN, "Lanterna Espírito", "Spirit Lantern",
            "Uma luz que te segue e ilumina de verdade", "A light that follows you and really lights the way"),
    ELEMENTAL_STEPS("elemental_steps", Items.BLAZE_POWDER, "Pegadas Elementais", "Elemental Steps",
            "Um rastro do seu elemento no chão: mais velocidade", "A trail of your element on the ground: more speed"),
    SHADOW_CLONE("shadow_clone", Items.ECHO_SHARD, "Sombra Espelhada", "Mirror Shadow",
            "Um clone translúcido atrás de você: 15% de chance de esquivar", "A see-through clone behind you: 15% chance to dodge"),
    FLAME_CROWN("flame_crown", Items.GOLDEN_HELMET, "Coroa de Chamas", "Flame Crown",
            "Chamas na cabeça: resistência ao fogo", "Flames on your head: fire resistance"),
    FALLING_FEATHERS("falling_feathers", Items.FEATHER, "Penas Caindo", "Falling Feathers",
            "Penas caem à sua volta: pulo mais alto e metade do dano de queda", "Feathers fall around you: higher jumps and half fall damage"),
    FAMILIAR("familiar", Items.GHAST_TEAR, "Familiar", "Familiar",
            "Um espírito pequeno te segue e puxa os itens do chão", "A little spirit follows you and pulls in items from the ground"),
    PLANETARY_RINGS("planetary_rings", Items.ENDER_EYE, "Anéis Planetários", "Planetary Rings",
            "2 anéis inclinados giram: empurram quem te bate", "2 tilted rings spin: they push back whoever hits you"),
    LIGHT_PILLAR("light_pillar", Items.END_ROD, "Pilar de Luz", "Light Pillar",
            "Parado, um pilar de luz sobe: resistência", "Standing still, a pillar of light rises: resistance"),
    GRAVITY_STONES("gravity_stones", Items.OBSIDIAN, "Pedras Gravitacionais", "Gravity Stones",
            "Pedras flutuam à sua volta: você não é empurrado", "Stones float around you: you are not knocked back"),
    GUARDIAN_IGNITE("guardian_ignite", Items.MAGMA_CREAM, "Guardião de Ignita", "Ignite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.IGNITE),
    GUARDIAN_GLACITE("guardian_glacite", Items.BLUE_ICE, "Guardião de Glaciar", "Glacite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.GLACITE),
    GUARDIAN_UMBRITE("guardian_umbrite", Items.ECHO_SHARD, "Guardião de Umbrita", "Umbrite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.UMBRITE),
    GUARDIAN_SOLARITE("guardian_solarite", Items.GLOWSTONE_DUST, "Guardião de Solarita", "Solarite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.SOLARITE),
    GUARDIAN_FULGURITE("guardian_fulgurite", Items.LIGHTNING_ROD.weathering().unaffected(), "Guardião de Fulgurita", "Fulgurite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.FULGURITE),
    GUARDIAN_ABYSSITE("guardian_abyssite", Items.PRISMARINE_CRYSTALS, "Guardião de Abissita", "Abyssite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.ABYSSITE),
    GUARDIAN_RESOLVITE("guardian_resolvite", Items.IRON_BLOCK, "Guardião de Vontadita", "Resolvite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.RESOLVITE),
    GUARDIAN_COURAGITE("guardian_couragite", Items.GOLDEN_APPLE, "Guardião de Coragita", "Couragite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.COURAGITE),
    GUARDIAN_FURORITE("guardian_furorite", Items.BLAZE_POWDER, "Guardião de Furorita", "Furorite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.FURORITE),
    GUARDIAN_ESPERITE("guardian_esperite", Items.GLOW_BERRIES, "Guardião de Esperita", "Esperite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.ESPERITE),
    GUARDIAN_VAPORITE("guardian_vaporite", Items.GHAST_TEAR, "Guardião de Vaporita", "Vaporite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.VAPORITE),
    GUARDIAN_ECLIPSITE("guardian_eclipsite", Items.ENDER_EYE, "Guardião de Eclipsita", "Eclipsite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.ECLIPSITE),
    GUARDIAN_TEMPESTITE("guardian_tempestite", Items.HEART_OF_THE_SEA, "Guardião de Tempestita", "Tempestite Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.TEMPESTITE),
    GUARDIAN_ETHEREAL_CRYSTAL("guardian_ethereal_crystal", Items.PHANTOM_MEMBRANE, "Guardião de Cristal Etéreo", "Ethereal Crystal Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.ETHEREAL_CRYSTAL),
    GUARDIAN_BLOOD_CRYSTAL("guardian_blood_crystal", Items.NETHER_WART, "Guardião de Cristal de Sangue", "Blood Crystal Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.BLOOD_CRYSTAL),
    GUARDIAN_VOID_CRYSTAL("guardian_void_crystal", Items.ENDER_PEARL, "Guardião de Cristal do Vazio", "Void Crystal Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.VOID_CRYSTAL),
    GUARDIAN_SOLAR_CRYSTAL("guardian_solar_crystal", Items.SUNFLOWER, "Guardião de Cristal Solar", "Solar Crystal Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.SOLAR_CRYSTAL),
    GUARDIAN_GLACIAL_CRYSTAL("guardian_glacial_crystal", Items.PACKED_ICE, "Guardião de Cristal Glacial", "Glacial Crystal Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.GLACIAL_CRYSTAL),
    GUARDIAN_SPIRIT_CRYSTAL("guardian_spirit_crystal", Items.SOUL_LANTERN, "Guardião de Cristal Espiritual", "Spirit Crystal Guardian", "Guardião com braços cruzados; proteção com recarga compartilhada", "Cross-armed guardian; protection shares one cooldown", com.metallurgia.metal.Metal.SPIRIT_CRYSTAL),
    DRAGON_SPIRIT("dragon_spirit", Items.DRAGON_BREATH, "Espírito Dracônico", "Dragon Spirit", "Dragão espectral e resistência ao fogo", "Spectral dragon and fire resistance"),
    CELESTIAL_MANTLE("celestial_mantle", Items.WOOL.white(), "Manto Seráfico", "Seraphic Mantle", "Penas protetoras e queda suave", "Protective feathers and slow falling"),
    VOID_RIFT("void_rift", Items.CRYING_OBSIDIAN, "Fenda do Vazio", "Void Rift", "Fenda rúnica e visão noturna", "Runic rift and night vision"),
    CRYSTAL_CHOIR("crystal_choir", Items.AMETHYST_CLUSTER, "Coro Cristalino", "Crystal Choir", "Coro de cristais e absorção periódica", "Crystal choir and periodic absorption"),
    STORM_CROWN("storm_crown", Items.LIGHTNING_ROD.weathering().unaffected(), "Diadema da Tempestade", "Storm Diadem", "Arcos elétricos e velocidade leve", "Electric arcs and light speed"),
    ARCANE_BLADES("arcane_blades", Items.ENCHANTED_BOOK, "Lâminas Arcanas", "Arcane Blades", "Lâminas cerimoniais e pressa para minerar", "Ceremonial blades and mining haste"),
    CELESTIAL_THRONE("celestial_throne", Items.NETHER_STAR, "Trono Celestial", "Celestial Throne", "Arco seráfico monumental atrás de você; efeito visual", "Monumental seraphic arch behind you; cosmetic effect"),
    PHOENIX_MANTLE("phoenix_mantle", Items.BLAZE_ROD, "Fênix Ascendente", "Rising Phoenix", "Uma fênix de chamas protege suas costas; efeito visual", "A fiery phoenix shelters your back; cosmetic effect"),
    ABYSSAL_CROWN("abyssal_crown", Items.ECHO_SHARD, "Soberano Abissal", "Abyssal Sovereign", "Serpente coroada e runas atrás de você; efeito visual", "Crowned serpent and runes behind you; cosmetic effect"),
    RUNIC_MONOLITHS("runic_monoliths", Items.CHISELED_DEEPSLATE, "Monólitos Ancestrais", "Ancestral Monoliths", "Cinco monólitos flutuantes nas costas; efeito visual", "Five floating monoliths at your back; cosmetic effect"),
    ARMOR_JADE_DRAGON("armor_jade_dragon", Items.PRISMARINE_SHARD, "Dragão e Disco de Jade", "Jade Dragon and Bi Disc", "Ornamento cosmético; equipe em um slot de acessório", "Cosmetic ornament; equip in an accessory slot", com.metallurgia.metal.Metal.JADE, true),
    ARMOR_ETHEREAL_AUREOLE("armor_ethereal_aureole", Items.FEATHER, "Auréola Seráfica de Cristal", "Crystal Seraphic Aureole", "Ornamento cosmético; equipe em um slot de acessório", "Cosmetic ornament; equip in an accessory slot", com.metallurgia.metal.Metal.ETHEREAL_CRYSTAL, true),
    ARMOR_BLOOD_RELIQUARY("armor_blood_reliquary", Items.NETHER_WART, "Relicário de Cristal de Sangue", "Blood Crystal Reliquary", "Ornamento cosmético; equipe em um slot de acessório", "Cosmetic ornament; equip in an accessory slot", com.metallurgia.metal.Metal.BLOOD_CRYSTAL, true),
    ARMOR_VOID_CONSTELLATION("armor_void_constellation", Items.ECHO_SHARD, "Constelação do Vazio", "Void Constellation", "Ornamento cosmético; equipe em um slot de acessório", "Cosmetic ornament; equip in an accessory slot", com.metallurgia.metal.Metal.VOID_CRYSTAL, true),
    ARMOR_SOLAR_MANDALA("armor_solar_mandala", Items.SUNFLOWER, "Mandala Imperial Solar", "Solar Imperial Mandala", "Ornamento cosmético; equipe em um slot de acessório", "Cosmetic ornament; equip in an accessory slot", com.metallurgia.metal.Metal.SOLAR_CRYSTAL, true),
    ARMOR_GLACIAL_FAN("armor_glacial_fan", Items.PRISMARINE_CRYSTALS, "Leque Real Glacial", "Glacial Royal Fan", "Ornamento cosmético; equipe em um slot de acessório", "Cosmetic ornament; equip in an accessory slot", com.metallurgia.metal.Metal.GLACIAL_CRYSTAL, true),
    ARMOR_SPIRIT_TALISMANS("armor_spirit_talismans", Items.PAPER, "Roda de Talismãs Espirituais", "Spirit Talisman Wheel", "Ornamento cosmético; equipe em um slot de acessório", "Cosmetic ornament; equip in an accessory slot", com.metallurgia.metal.Metal.SPIRIT_CRYSTAL, true),
    ARMOR_WINGS_IGNITE("armor_wings_ignite", Items.PHANTOM_MEMBRANE, "Asas de Ignita", "Ignite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.IGNITE, true),
    ARMOR_WINGS_GLACITE("armor_wings_glacite", Items.PHANTOM_MEMBRANE, "Asas de Glaciar", "Glacite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.GLACITE, true),
    ARMOR_WINGS_UMBRITE("armor_wings_umbrite", Items.PHANTOM_MEMBRANE, "Asas de Umbrita", "Umbrite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.UMBRITE, true),
    ARMOR_WINGS_SOLARITE("armor_wings_solarite", Items.PHANTOM_MEMBRANE, "Asas de Solarita", "Solarite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.SOLARITE, true),
    ARMOR_WINGS_FULGURITE("armor_wings_fulgurite", Items.PHANTOM_MEMBRANE, "Asas de Fulgurita", "Fulgurite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.FULGURITE, true),
    ARMOR_WINGS_ABYSSITE("armor_wings_abyssite", Items.PHANTOM_MEMBRANE, "Asas de Abissita", "Abyssite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ABYSSITE, true),
    ARMOR_WINGS_RESOLVITE("armor_wings_resolvite", Items.PHANTOM_MEMBRANE, "Asas de Vontadita", "Resolvite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.RESOLVITE, true),
    ARMOR_WINGS_COURAGITE("armor_wings_couragite", Items.PHANTOM_MEMBRANE, "Asas de Coragita", "Couragite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.COURAGITE, true),
    ARMOR_WINGS_FURORITE("armor_wings_furorite", Items.PHANTOM_MEMBRANE, "Asas de Furorita", "Furorite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.FURORITE, true),
    ARMOR_WINGS_ESPERITE("armor_wings_esperite", Items.PHANTOM_MEMBRANE, "Asas de Esperita", "Esperite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ESPERITE, true),
    ARMOR_WINGS_VAPORITE("armor_wings_vaporite", Items.PHANTOM_MEMBRANE, "Asas de Vaporita", "Vaporite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.VAPORITE, true),
    ARMOR_WINGS_ECLIPSITE("armor_wings_eclipsite", Items.PHANTOM_MEMBRANE, "Asas de Eclipsita", "Eclipsite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ECLIPSITE, true),
    ARMOR_WINGS_TEMPESTITE("armor_wings_tempestite", Items.PHANTOM_MEMBRANE, "Asas de Tempestita", "Tempestite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.TEMPESTITE, true),
    ARMOR_WINGS_ETHEREAL_CRYSTAL("armor_wings_ethereal_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Etéreo", "Ethereal Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ETHEREAL_CRYSTAL, true),
    ARMOR_WINGS_BLOOD_CRYSTAL("armor_wings_blood_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal de Sangue", "Blood Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.BLOOD_CRYSTAL, true),
    ARMOR_WINGS_VOID_CRYSTAL("armor_wings_void_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal do Vazio", "Void Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.VOID_CRYSTAL, true),
    ARMOR_WINGS_SOLAR_CRYSTAL("armor_wings_solar_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Solar", "Solar Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.SOLAR_CRYSTAL, true),
    ARMOR_WINGS_GLACIAL_CRYSTAL("armor_wings_glacial_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Glacial", "Glacial Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.GLACIAL_CRYSTAL, true),
    ARMOR_WINGS_SPIRIT_CRYSTAL("armor_wings_spirit_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Espiritual", "Spirit Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.SPIRIT_CRYSTAL, true),
    ARMOR_CAPE_LEAD("armor_cape_lead", Items.LEATHER, "Capa de Chumbo", "Chumbo Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.LEAD, true),
    ARMOR_CAPE_SILVER("armor_cape_silver", Items.LEATHER, "Capa de Prata", "Prata Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.SILVER, true),
    ARMOR_HAIR_COBALT("armor_hair_cobalt", Items.STRING, "Cabelo de Cobalto", "Cobalto Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.COBALT, true),
    ARMOR_HAIR_TITANIUM("armor_hair_titanium", Items.STRING, "Cabelo de Titânio", "Titânio Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.TITANIUM, true),
    ARMOR_CAPE_PLATINUM("armor_cape_platinum", Items.LEATHER, "Capa de Platina", "Platina Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.PLATINUM, true),
    ARMOR_HAIR_BRASANIUM("armor_hair_brasanium", Items.STRING, "Cabelo de Brasânio", "Brasânio Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.BRASANIUM, true),
    ARMOR_HAIR_ASTRALIUM("armor_hair_astralium", Items.STRING, "Cabelo de Astrálio", "Astrálio Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.ASTRALIUM, true),
    ARMOR_CAPE_CHROMIUM("armor_cape_chromium", Items.LEATHER, "Capa de Cromo", "Cromo Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.CHROMIUM, true),
    ARMOR_CAPE_LUMINIUM("armor_cape_luminium", Items.LEATHER, "Capa de Lumínio", "Lumínio Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.LUMINIUM, true),
    ARMOR_HAIR_UMBRITE("armor_hair_umbrite", Items.STRING, "Cabelo de Umbrita", "Umbrita Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.UMBRITE, true),
    ARMOR_CAPE_SOLARITE("armor_cape_solarite", Items.LEATHER, "Capa de Solarita", "Solarita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.SOLARITE, true),
    ARMOR_CAPE_RESOLVITE("armor_cape_resolvite", Items.LEATHER, "Capa de Vontadita", "Vontadita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.RESOLVITE, true),
    ARMOR_HAIR_COURAGITE("armor_hair_couragite", Items.STRING, "Cabelo de Coragita", "Coragita Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.COURAGITE, true),
    ARMOR_CAPE_COURAGITE("armor_cape_couragite", Items.LEATHER, "Capa de Coragita", "Coragita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.COURAGITE, true),
    ARMOR_HAIR_FURORITE("armor_hair_furorite", Items.STRING, "Cabelo de Furorita", "Furorita Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.FURORITE, true),
    ARMOR_CAPE_ESPERITE("armor_cape_esperite", Items.LEATHER, "Capa de Esperita", "Esperita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ESPERITE, true),
    ARMOR_CAPE_GOLD("armor_cape_gold", Items.LEATHER, "Capa de Ouro", "Ouro Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.GOLD, true),
    ARMOR_HAIR_STEEL("armor_hair_steel", Items.STRING, "Cabelo de Aço", "Aço Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.STEEL, true),
    ARMOR_HAIR_DAMASCUS_STEEL("armor_hair_damascus_steel", Items.STRING, "Cabelo de Aço Damasco", "Aço Damasco Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.DAMASCUS_STEEL, true),
    ARMOR_CAPE_ECLIPSITE("armor_cape_eclipsite", Items.LEATHER, "Capa de Eclipsita", "Eclipsita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ECLIPSITE, true),
    ARMOR_HAIR_JADE("armor_hair_jade", Items.STRING, "Cabelo de Jade", "Jade Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.JADE, true),
    ARMOR_HAIR_AMETHYST("armor_hair_amethyst", Items.STRING, "Cabelo de Ametista", "Ametista Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.AMETHYST, true),
    ARMOR_CAPE_QUARTZ("armor_cape_quartz", Items.LEATHER, "Capa de Quartzo", "Quartzo Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.QUARTZ, true),
    ARMOR_HAIR_ETHEREAL_CRYSTAL("armor_hair_ethereal_crystal", Items.STRING, "Cabelo de Cristal Etéreo", "Cristal Etéreo Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.ETHEREAL_CRYSTAL, true),
    ARMOR_CAPE_ETHEREAL_CRYSTAL("armor_cape_ethereal_crystal", Items.LEATHER, "Capa de Cristal Etéreo", "Cristal Etéreo Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ETHEREAL_CRYSTAL, true),
    ARMOR_HAIR_BLOOD_CRYSTAL("armor_hair_blood_crystal", Items.STRING, "Cabelo de Cristal de Sangue", "Cristal de Sangue Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.BLOOD_CRYSTAL, true),
    ARMOR_HAIR_VOID_CRYSTAL("armor_hair_void_crystal", Items.STRING, "Cabelo de Cristal do Vazio", "Cristal do Vazio Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.VOID_CRYSTAL, true),
    ARMOR_HAIR_SOLAR_CRYSTAL("armor_hair_solar_crystal", Items.STRING, "Cabelo de Cristal Solar", "Cristal Solar Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.SOLAR_CRYSTAL, true),
    ARMOR_CAPE_SOLAR_CRYSTAL("armor_cape_solar_crystal", Items.LEATHER, "Capa de Cristal Solar", "Cristal Solar Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.SOLAR_CRYSTAL, true),
    ARMOR_HAIR_GLACIAL_CRYSTAL("armor_hair_glacial_crystal", Items.STRING, "Cabelo de Cristal Glacial", "Cristal Glacial Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.GLACIAL_CRYSTAL, true),
    ARMOR_CAPE_GLACIAL_CRYSTAL("armor_cape_glacial_crystal", Items.LEATHER, "Capa de Cristal Glacial", "Cristal Glacial Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.GLACIAL_CRYSTAL, true),
    ARMOR_HAIR_SPIRIT_CRYSTAL("armor_hair_spirit_crystal", Items.STRING, "Cabelo de Cristal Espiritual", "Cristal Espiritual Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.SPIRIT_CRYSTAL, true),
    ARMOR_HAIR_STYLE_IMPERIAL_MANE("armor_hair_style_imperial_mane", Items.FEATHER, "Juba Imperial", "Imperial Mane", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_ASCENDING_MANE("armor_hair_style_ascending_mane", Items.AMETHYST_SHARD, "Juba Ascendente", "Ascending Mane", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_WILD_MANE("armor_hair_style_wild_mane", Items.BONE, "Juba Selvagem", "Wild Mane", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_SPECTRAL_MANE("armor_hair_style_spectral_mane", Items.ECHO_SHARD, "Juba Espectral", "Spectral Mane", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_SAMURAI_TAIL("armor_hair_style_samurai_tail", Items.GOLD_NUGGET, "Rabo Samurai", "Samurai Ponytail", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_KNIGHT_TAIL("armor_hair_style_knight_tail", Items.LEATHER, "Rabo de Cavaleiro", "Knight Ponytail", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_BRAIDED_TAIL("armor_hair_style_braided_tail", Items.IRON_NUGGET, "Rabo Trançado", "Braided Ponytail", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_TWIN_TAILS("armor_hair_style_twin_tails", Items.QUARTZ, "Rabos Duplos", "Twin Ponytails", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_ROMAN_MOHAWK("armor_hair_style_roman_mohawk", Items.COPPER_INGOT, "Moicano Romano", "Roman Crest", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_DRACONIC_MOHAWK("armor_hair_style_draconic_mohawk", Items.FLINT, "Moicano Dracônico", "Draconic Mohawk", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_WAR_MOHAWK("armor_hair_style_war_mohawk", Items.BLAZE_POWDER, "Moicano de Guerra", "War Mohawk", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_HAIR_STYLE_SHORT_SPIKES("armor_hair_style_short_spikes", Items.DYE.white(), "Cabelo Curto em Pontas", "Short Spiked Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_CAPE_STYLE_VIKING("armor_cape_style_viking", Items.RABBIT_HIDE, "Capa Viking", "Viking Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_CAPE_STYLE_ROYAL("armor_cape_style_royal", Items.GOLD_INGOT, "Capa Real Bordada", "Royal Embroidered Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_CAPE_STYLE_SAMURAI("armor_cape_style_samurai", Items.DYE.red(), "Capa Samurai Dividida", "Split Samurai Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_CAPE_STYLE_SPECTRAL("armor_cape_style_spectral", Items.PHANTOM_MEMBRANE, "Capa Espectral", "Spectral Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_CAPE_STYLE_ASYMMETRIC("armor_cape_style_asymmetric", Items.STRING, "Capa de um Ombro", "One Shoulder Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON, true),
    ARMOR_CAPE_STYLE_MAGE("armor_cape_style_mage", Items.BOOK, "Manto de Mago", "High Collar Mage Mantle", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON, true),
    // Capes of the 7 fusions (crystals and magic minerals).
    ARMOR_CAPE_ASTRAL_CRYSTAL("armor_cape_astral_crystal", Items.LEATHER, "Capa de Cristal Astral", "Astral Crystal Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ASTRAL_CRYSTAL, true),
    ARMOR_CAPE_ANIMIC_CRYSTAL("armor_cape_animic_crystal", Items.LEATHER, "Capa de Cristal Anímico", "Animic Crystal Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ANIMIC_CRYSTAL, true),
    ARMOR_CAPE_PRISMATIC_CRYSTAL("armor_cape_prismatic_crystal", Items.LEATHER, "Capa de Cristal Prismático", "Prismatic Crystal Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.PRISMATIC_CRYSTAL, true),
    ARMOR_CAPE_ASCENDITE("armor_cape_ascendite", Items.LEATHER, "Capa de Ascendita", "Ascendite Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ASCENDITE, true),
    ARMOR_CAPE_VALORITE("armor_cape_valorite", Items.LEATHER, "Capa de Valorita", "Valorite Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.VALORITE, true),
    ARMOR_CAPE_CATACLYSMITE("armor_cape_cataclysmite", Items.LEATHER, "Capa de Cataclismita", "Cataclysmite Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.CATACLYSMITE, true),
    ARMOR_CAPE_INFERNITE("armor_cape_infernite", Items.LEATHER, "Capa de Infernita", "Infernite Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.INFERNITE, true);

    public final String id;
    public final Item extra;
    public final com.metallurgia.metal.Metal guardianMetal;
    public final com.metallurgia.metal.Metal armorMetal;
    public final String portuguese, english, portugueseDescription, englishDescription;

    AccessoryEffect(String id, Item extra, String portuguese, String english, String portugueseDescription, String englishDescription) {
        this(id, extra, portuguese, english, portugueseDescription, englishDescription, null);
    }

    AccessoryEffect(String id, Item extra, String portuguese, String english, String portugueseDescription, String englishDescription, com.metallurgia.metal.Metal guardianMetal) {
        this(id, extra, portuguese, english, portugueseDescription, englishDescription, guardianMetal, false);
    }
    AccessoryEffect(String id, Item extra, String portuguese, String english, String portugueseDescription, String englishDescription, com.metallurgia.metal.Metal identity, boolean adornment) {
        this.guardianMetal = adornment ? null : identity;
        this.armorMetal = adornment ? identity : null;
        this.id = id;
        this.extra = extra;
        this.portuguese = portuguese;
        this.english = english;
        this.portugueseDescription = portugueseDescription;
        this.englishDescription = englishDescription;
    }

    public int cosmeticSlotIndex(){
        if(!isArmorAdornment())return -1;
        if(id.startsWith("armor_hair_"))return Accessories.HAIR_SLOT;
        if(id.startsWith("armor_cape_"))return Accessories.CAPE_SLOT;
        return id.startsWith("armor_wings_")?Accessories.WINGS_SLOT:Accessories.ORNAMENT_SLOT;
    }
    public int defaultDyeColor(){return switch(this){
        case ARMOR_CAPE_LEAD -> 0x262032;
        case ARMOR_CAPE_SILVER -> 0x22385B;
        case ARMOR_HAIR_COBALT -> 0xF2ECE0;
        case ARMOR_HAIR_TITANIUM -> 0xD9D9D9;
        case ARMOR_CAPE_PLATINUM -> 0x202D4B;
        case ARMOR_HAIR_BRASANIUM -> 0xD9D9D9;
        case ARMOR_HAIR_ASTRALIUM -> 0x3C274E;
        case ARMOR_CAPE_CHROMIUM -> 0x24272D;
        case ARMOR_CAPE_LUMINIUM -> 0x35533B;
        case ARMOR_HAIR_UMBRITE -> 0xD9D9D9;
        case ARMOR_CAPE_SOLARITE -> 0x263454;
        case ARMOR_CAPE_RESOLVITE -> 0x283A4E;
        case ARMOR_HAIR_COURAGITE -> 0xD9D9D9;
        case ARMOR_CAPE_COURAGITE -> 0x4A2739;
        case ARMOR_HAIR_FURORITE -> 0x1D294B;
        case ARMOR_CAPE_ESPERITE -> 0x183B35;
        case ARMOR_CAPE_GOLD -> 0x4B2530;
        case ARMOR_HAIR_STEEL -> 0xD9D9D9;
        case ARMOR_HAIR_DAMASCUS_STEEL -> 0xD9DCE6;
        case ARMOR_CAPE_ECLIPSITE -> 0x211D2D;
        case ARMOR_HAIR_JADE -> 0xD9D9D9;
        case ARMOR_HAIR_AMETHYST -> 0xD9D9D9;
        case ARMOR_CAPE_QUARTZ -> 0x9C3F31;
        case ARMOR_HAIR_ETHEREAL_CRYSTAL -> 0x6A5D86;
        case ARMOR_CAPE_ETHEREAL_CRYSTAL -> 0x263D64;
        case ARMOR_HAIR_BLOOD_CRYSTAL -> 0xF4F0E8;
        case ARMOR_HAIR_VOID_CRYSTAL -> 0xE9D5AC;
        case ARMOR_HAIR_SOLAR_CRYSTAL -> 0xF4F0DE;
        case ARMOR_CAPE_SOLAR_CRYSTAL -> 0xF1E6D1;
        case ARMOR_HAIR_GLACIAL_CRYSTAL -> 0x283957;
        case ARMOR_CAPE_GLACIAL_CRYSTAL -> 0x294A83;
        case ARMOR_HAIR_SPIRIT_CRYSTAL -> 0xEAE0CB;
        case ARMOR_HAIR_STYLE_IMPERIAL_MANE -> 0xE6DDD0;
        case ARMOR_HAIR_STYLE_ASCENDING_MANE -> 0xEDCC70;
        case ARMOR_HAIR_STYLE_WILD_MANE -> 0x875843;
        case ARMOR_HAIR_STYLE_SPECTRAL_MANE -> 0xB5B7DE;
        case ARMOR_HAIR_STYLE_SAMURAI_TAIL -> 0xDDDDE5;
        case ARMOR_HAIR_STYLE_KNIGHT_TAIL -> 0x9A644E;
        case ARMOR_HAIR_STYLE_BRAIDED_TAIL -> 0xDFB563;
        case ARMOR_HAIR_STYLE_TWIN_TAILS -> 0xCED9E8;
        case ARMOR_HAIR_STYLE_ROMAN_MOHAWK -> 0xB54F43;
        case ARMOR_HAIR_STYLE_DRACONIC_MOHAWK -> 0x6F9895;
        case ARMOR_HAIR_STYLE_WAR_MOHAWK -> 0xC08D52;
        case ARMOR_HAIR_STYLE_SHORT_SPIKES -> 0xC9CFD8;
        case ARMOR_CAPE_STYLE_VIKING -> 0x425766;
        case ARMOR_CAPE_STYLE_ROYAL -> 0xA63657;
        case ARMOR_CAPE_STYLE_SAMURAI -> 0x374D79;
        case ARMOR_CAPE_STYLE_SPECTRAL -> 0x6A568E;
        case ARMOR_CAPE_STYLE_ASYMMETRIC -> 0x5E775A;
        case ARMOR_CAPE_STYLE_MAGE -> 0x65518E;
        case ARMOR_CAPE_ASTRAL_CRYSTAL -> 0x2B2F6B;
        case ARMOR_CAPE_ANIMIC_CRYSTAL -> 0x5A1A2E;
        case ARMOR_CAPE_PRISMATIC_CRYSTAL -> 0x3E6F8F;
        case ARMOR_CAPE_ASCENDITE -> 0x40466E;
        case ARMOR_CAPE_VALORITE -> 0x6B1A22;
        case ARMOR_CAPE_CATACLYSMITE -> 0x2E3A57;
        case ARMOR_CAPE_INFERNITE -> 0x3A1210;
        default -> 0xFFFFFF;
    };}
    public boolean isDyeableCosmetic(){return cosmeticSlotIndex()==Accessories.HAIR_SLOT||cosmeticSlotIndex()==Accessories.CAPE_SLOT;}
    public boolean isArmorAdornment() { return armorMetal != null; }

    public boolean isGuardian() { return this == GUARDIAN_ANGEL || guardianMetal != null; }

    public int extraCount() { return guardianMetal != null || this == CELESTIAL_THRONE || this == PHOENIX_MANTLE || this == ABYSSAL_CROWN || this == RUNIC_MONOLITHS ? 4 : 1; }

    /** Registry name of the accessory item: "accessory_orbiting_swords"... */
    public String itemId() {
        return "accessory_" + id;
    }
}
