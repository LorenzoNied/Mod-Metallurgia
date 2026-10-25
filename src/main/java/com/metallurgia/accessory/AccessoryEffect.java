package com.metallurgia.accessory;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The 20 accessory effects. Each accessory is assembled on the Smithing Bench from a cast accessory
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
            "Pedras flutuam à sua volta: você não é empurrado", "Stones float around you: you are not knocked back");

    public final String id;
    public final Item extra;
    public final String portuguese, english, portugueseDescription, englishDescription;

    AccessoryEffect(String id, Item extra, String portuguese, String english, String portugueseDescription, String englishDescription) {
        this.id = id;
        this.extra = extra;
        this.portuguese = portuguese;
        this.english = english;
        this.portugueseDescription = portugueseDescription;
        this.englishDescription = englishDescription;
    }

    /** Registry name of the accessory item: "accessory_orbiting_swords"... */
    public String itemId() {
        return "accessory_" + id;
    }
}
