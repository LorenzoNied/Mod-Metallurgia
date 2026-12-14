package com.metallurgia.skill;

import com.metallurgia.forging.Fusions;
import com.metallurgia.metal.Metal;

/**
 * The element of a material: it colors and shapes the special skills of weapons made of it (a fire
 * bow shoots a fireball, a lightning bow a bolt...) and gives tools a little extra.
 */
public enum Element {
    NONE("none", 0xD8D8D8, "Sem elemento", "No element"),
    FIRE("fire", 0xFF5A1A, "Fogo", "Fire"),
    ICE("ice", 0x9FE8FF, "Gelo", "Ice"),
    LIGHTNING("lightning", 0xC8B8FF, "Raio", "Lightning"),
    LIGHT("light", 0xFFF2A0, "Luz", "Light"),
    SHADOW("shadow", 0x5A2A8A, "Sombra", "Shadow"),
    WATER("water", 0x2A7AE0, "Água", "Water"),
    WIND("wind", 0xD8FFF0, "Vento", "Wind"),
    EARTH("earth", 0x8A6A40, "Terra", "Earth"),
    LIFE("life", 0x5AE07A, "Vida", "Life"),
    BLOOD("blood", 0xC0102A, "Sangue", "Blood"),
    ARCANE("arcane", 0xB07AFF, "Arcano", "Arcane"),
    WILL("will", 0xFFE8A0, "Vontade", "Will");

    public final String id;
    public final int color;
    public final String portuguese, english;

    Element(String id, int color, String portuguese, String english) {
        this.id = id;
        this.color = color;
        this.portuguese = portuguese;
        this.english = english;
    }

    public static Element of(Metal metal) {
        if (metal == null) return NONE;
        metal = Fusions.primary(metal); // a fusion: the element of its first material
        return switch (metal) {
            case BRASANIUM, IGNITE, RUBY, SOLAR_CRYSTAL, MAGMARITE, PYROLITE -> FIRE;
            case GLACITE, GLACIAL_CRYSTAL -> ICE;
            case FULGURITE, TEMPESTITE, ELECTRUM, TOPAZ -> LIGHTNING;
            case SOLARITE, LUMINIUM, PLATINUM, QUARTZ, STELLARITE -> LIGHT;
            case UMBRITE, UMBRALIUM, ECLIPSITE, VOID_CRYSTAL, LAMENTITE, NECROSITE, NEBULITE -> SHADOW;
            case ABYSSITE, ORICHALCUM, SAPPHIRE -> WATER;
            case MITHRIL, VAPORITE, ETHEREAL_CRYSTAL, SPECTRITE, LEVITITE -> WIND;
            case TUNGSTEN, ADAMANTITE, TITANIUM, LEAD, TUNGSTEN_CARBIDE, NICKEL_STEEL, CINDRITE, BASALTIUM, GRAVITITE -> EARTH;
            case JADE, EMERALD, ESPERITE, CHORUSITE -> LIFE;
            case BLOOD_CRYSTAL, FURORITE, CRIMSONITE -> BLOOD;
            case AMETHYST, AURORITE, ASTRALIUM, WARPITE, PURPURITE, DRACONITE -> ARCANE;
            case RESOLVITE, COURAGITE, SPIRIT_CRYSTAL, TARTARITE, CHRONITE -> WILL;
            default -> NONE;
        };
    }
}
