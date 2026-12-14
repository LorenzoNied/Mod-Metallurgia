package com.metallurgia.accessory;

import java.util.Locale;

import com.metallurgia.metal.Metal;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The looks the player wears in the 3 inventory slots: hair, cape and wings. They do nothing (the wings glide like an
 * elytra). Hair and capes come from the crafting table and can be dyed; wings come from the Armor Bench.
 * (The power accessories, guardians and ornaments were removed: backup/acessorios.)
 */
public enum AccessoryEffect {
    // Wings (Armor Bench): they glide like an elytra and are not dyed.
    ARMOR_WINGS_IGNITE(Items.PHANTOM_MEMBRANE, Metal.IGNITE),
    ARMOR_WINGS_GLACITE(Items.PHANTOM_MEMBRANE, Metal.GLACITE),
    ARMOR_WINGS_UMBRITE(Items.PHANTOM_MEMBRANE, Metal.UMBRITE),
    ARMOR_WINGS_SOLARITE(Items.PHANTOM_MEMBRANE, Metal.SOLARITE),
    ARMOR_WINGS_FULGURITE(Items.PHANTOM_MEMBRANE, Metal.FULGURITE),
    ARMOR_WINGS_ABYSSITE(Items.PHANTOM_MEMBRANE, Metal.ABYSSITE),
    ARMOR_WINGS_RESOLVITE(Items.PHANTOM_MEMBRANE, Metal.RESOLVITE),
    ARMOR_WINGS_COURAGITE(Items.PHANTOM_MEMBRANE, Metal.COURAGITE),
    ARMOR_WINGS_FURORITE(Items.PHANTOM_MEMBRANE, Metal.FURORITE),
    ARMOR_WINGS_ESPERITE(Items.PHANTOM_MEMBRANE, Metal.ESPERITE),
    ARMOR_WINGS_VAPORITE(Items.PHANTOM_MEMBRANE, Metal.VAPORITE),
    ARMOR_WINGS_ECLIPSITE(Items.PHANTOM_MEMBRANE, Metal.ECLIPSITE),
    ARMOR_WINGS_TEMPESTITE(Items.PHANTOM_MEMBRANE, Metal.TEMPESTITE),
    ARMOR_WINGS_ETHEREAL_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.ETHEREAL_CRYSTAL),
    ARMOR_WINGS_BLOOD_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.BLOOD_CRYSTAL),
    ARMOR_WINGS_VOID_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.VOID_CRYSTAL),
    ARMOR_WINGS_SOLAR_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.SOLAR_CRYSTAL),
    ARMOR_WINGS_GLACIAL_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.GLACIAL_CRYSTAL),
    ARMOR_WINGS_SPIRIT_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.SPIRIT_CRYSTAL),
    // Wings of the 7 fusions (crystals and magic minerals): 2 plates of the fusion.
    ARMOR_WINGS_ASTRAL_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.ASTRAL_CRYSTAL),
    ARMOR_WINGS_ANIMIC_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.ANIMIC_CRYSTAL),
    ARMOR_WINGS_PRISMATIC_CRYSTAL(Items.PHANTOM_MEMBRANE, Metal.PRISMATIC_CRYSTAL),
    ARMOR_WINGS_ASCENDITE(Items.PHANTOM_MEMBRANE, Metal.ASCENDITE),
    ARMOR_WINGS_VALORITE(Items.PHANTOM_MEMBRANE, Metal.VALORITE),
    ARMOR_WINGS_CATACLYSMITE(Items.PHANTOM_MEMBRANE, Metal.CATACLYSMITE),
    ARMOR_WINGS_INFERNITE(Items.PHANTOM_MEMBRANE, Metal.INFERNITE),
    ARMOR_CAPE_LEAD(Items.LEATHER, Metal.LEAD, 0x262032),
    ARMOR_CAPE_SILVER(Items.LEATHER, Metal.SILVER, 0x22385B),
    ARMOR_HAIR_COBALT(Items.STRING, Metal.COBALT, 0xF2ECE0),
    ARMOR_HAIR_TITANIUM(Items.STRING, Metal.TITANIUM, 0xD9D9D9),
    ARMOR_CAPE_PLATINUM(Items.LEATHER, Metal.PLATINUM, 0x202D4B),
    ARMOR_HAIR_BRASANIUM(Items.STRING, Metal.BRASANIUM, 0xD9D9D9),
    ARMOR_HAIR_ASTRALIUM(Items.STRING, Metal.ASTRALIUM, 0x3C274E),
    ARMOR_CAPE_CHROMIUM(Items.LEATHER, Metal.CHROMIUM, 0x24272D),
    ARMOR_CAPE_LUMINIUM(Items.LEATHER, Metal.LUMINIUM, 0x35533B),
    ARMOR_HAIR_UMBRITE(Items.STRING, Metal.UMBRITE, 0xD9D9D9),
    ARMOR_CAPE_SOLARITE(Items.LEATHER, Metal.SOLARITE, 0x263454),
    ARMOR_CAPE_RESOLVITE(Items.LEATHER, Metal.RESOLVITE, 0x283A4E),
    ARMOR_HAIR_COURAGITE(Items.STRING, Metal.COURAGITE, 0xD9D9D9),
    ARMOR_CAPE_COURAGITE(Items.LEATHER, Metal.COURAGITE, 0x4A2739),
    ARMOR_HAIR_FURORITE(Items.STRING, Metal.FURORITE, 0x1D294B),
    ARMOR_CAPE_ESPERITE(Items.LEATHER, Metal.ESPERITE, 0x183B35),
    ARMOR_CAPE_GOLD(Items.LEATHER, Metal.GOLD, 0x4B2530),
    ARMOR_HAIR_STEEL(Items.STRING, Metal.STEEL, 0xD9D9D9),
    ARMOR_HAIR_DAMASCUS_STEEL(Items.STRING, Metal.DAMASCUS_STEEL, 0xD9DCE6),
    ARMOR_CAPE_ECLIPSITE(Items.LEATHER, Metal.ECLIPSITE, 0x211D2D),
    ARMOR_HAIR_JADE(Items.STRING, Metal.JADE, 0xD9D9D9),
    ARMOR_HAIR_AMETHYST(Items.STRING, Metal.AMETHYST, 0xD9D9D9),
    ARMOR_CAPE_QUARTZ(Items.LEATHER, Metal.QUARTZ, 0x9C3F31),
    ARMOR_HAIR_ETHEREAL_CRYSTAL(Items.STRING, Metal.ETHEREAL_CRYSTAL, 0x6A5D86),
    ARMOR_CAPE_ETHEREAL_CRYSTAL(Items.LEATHER, Metal.ETHEREAL_CRYSTAL, 0x263D64),
    ARMOR_HAIR_BLOOD_CRYSTAL(Items.STRING, Metal.BLOOD_CRYSTAL, 0xF4F0E8),
    ARMOR_HAIR_VOID_CRYSTAL(Items.STRING, Metal.VOID_CRYSTAL, 0xE9D5AC),
    ARMOR_HAIR_SOLAR_CRYSTAL(Items.STRING, Metal.SOLAR_CRYSTAL, 0xF4F0DE),
    ARMOR_CAPE_SOLAR_CRYSTAL(Items.LEATHER, Metal.SOLAR_CRYSTAL, 0xF1E6D1),
    ARMOR_HAIR_GLACIAL_CRYSTAL(Items.STRING, Metal.GLACIAL_CRYSTAL, 0x283957),
    ARMOR_CAPE_GLACIAL_CRYSTAL(Items.LEATHER, Metal.GLACIAL_CRYSTAL, 0x294A83),
    ARMOR_HAIR_SPIRIT_CRYSTAL(Items.STRING, Metal.SPIRIT_CRYSTAL, 0xEAE0CB),
    ARMOR_HAIR_STYLE_IMPERIAL_MANE(Items.FEATHER, "Juba Imperial", "Imperial Mane", 0xE6DDD0),
    ARMOR_HAIR_STYLE_ASCENDING_MANE(Items.AMETHYST_SHARD, "Juba Ascendente", "Ascending Mane", 0xEDCC70),
    ARMOR_HAIR_STYLE_WILD_MANE(Items.BONE, "Juba Selvagem", "Wild Mane", 0x875843),
    ARMOR_HAIR_STYLE_SPECTRAL_MANE(Items.ECHO_SHARD, "Juba Espectral", "Spectral Mane", 0xB5B7DE),
    ARMOR_HAIR_STYLE_SAMURAI_TAIL(Items.GOLD_NUGGET, "Rabo Samurai", "Samurai Ponytail", 0xDDDDE5),
    ARMOR_HAIR_STYLE_KNIGHT_TAIL(Items.LEATHER, "Rabo de Cavaleiro", "Knight Ponytail", 0x9A644E),
    ARMOR_HAIR_STYLE_BRAIDED_TAIL(Items.IRON_NUGGET, "Rabo Trançado", "Braided Ponytail", 0xDFB563),
    ARMOR_HAIR_STYLE_TWIN_TAILS(Items.QUARTZ, "Rabos Duplos", "Twin Ponytails", 0xCED9E8),
    ARMOR_HAIR_STYLE_ROMAN_MOHAWK(Items.COPPER_INGOT, "Moicano Romano", "Roman Crest", 0xB54F43),
    ARMOR_HAIR_STYLE_DRACONIC_MOHAWK(Items.FLINT, "Moicano Dracônico", "Draconic Mohawk", 0x6F9895),
    ARMOR_HAIR_STYLE_WAR_MOHAWK(Items.BLAZE_POWDER, "Moicano de Guerra", "War Mohawk", 0xC08D52),
    ARMOR_HAIR_STYLE_SHORT_SPIKES(Items.DYE.white(), "Cabelo Curto em Pontas", "Short Spiked Hair", 0xC9CFD8),
    ARMOR_CAPE_STYLE_VIKING(Items.RABBIT_HIDE, "Capa Viking", "Viking Cape", 0x425766),
    ARMOR_CAPE_STYLE_ROYAL(Items.GOLD_INGOT, "Capa Real Bordada", "Royal Embroidered Cape", 0xA63657),
    ARMOR_CAPE_STYLE_SAMURAI(Items.DYE.red(), "Capa Samurai Dividida", "Split Samurai Cape", 0x374D79),
    ARMOR_CAPE_STYLE_SPECTRAL(Items.PHANTOM_MEMBRANE, "Capa Espectral", "Spectral Cape", 0x6A568E),
    ARMOR_CAPE_STYLE_ASYMMETRIC(Items.STRING, "Capa de um Ombro", "One Shoulder Cape", 0x5E775A),
    ARMOR_CAPE_STYLE_MAGE(Items.BOOK, "Manto de Mago", "High Collar Mage Mantle", 0x65518E),
    // Capes of the 7 fusions (crystals and magic minerals).
    ARMOR_CAPE_ASTRAL_CRYSTAL(Items.LEATHER, Metal.ASTRAL_CRYSTAL, 0x2B2F6B),
    ARMOR_CAPE_ANIMIC_CRYSTAL(Items.LEATHER, Metal.ANIMIC_CRYSTAL, 0x5A1A2E),
    ARMOR_CAPE_PRISMATIC_CRYSTAL(Items.LEATHER, Metal.PRISMATIC_CRYSTAL, 0x3E6F8F),
    ARMOR_CAPE_ASCENDITE(Items.LEATHER, Metal.ASCENDITE, 0x40466E),
    ARMOR_CAPE_VALORITE(Items.LEATHER, Metal.VALORITE, 0x6B1A22),
    ARMOR_CAPE_CATACLYSMITE(Items.LEATHER, Metal.CATACLYSMITE, 0x2E3A57),
    ARMOR_CAPE_INFERNITE(Items.LEATHER, Metal.INFERNITE, 0x3A1210);

    /** Color of a dyeable look that was never dyed (wings: white, they keep their texture's colors). */
    private static final int UNDYED_WINGS = 0xFFFFFF;

    public final String id;
    /** The item that gives the look its style (its crafting recipe). */
    public final Item extra;
    /** The material of the look (its crafting recipe and color). */
    public final Metal armorMetal;
    public final String portuguese, english, portugueseDescription, englishDescription;
    private final int dyeColor;

    /** A look made of a metal: named after it in both languages ("Capa de Prata", "Silver Cape"), so a renamed metal never goes out of step. */
    AccessoryEffect(Item extra, Metal material, int dyeColor) {
        this(extra, material, null, null, dyeColor);
    }

    /** Wings of a metal: not dyed. */
    AccessoryEffect(Item extra, Metal material) {
        this(extra, material, null, null, UNDYED_WINGS);
    }

    /** A style (Viking Cape, Wild Mane...): its own names; its recipe uses iron. */
    AccessoryEffect(Item extra, String portuguese, String english, int dyeColor) {
        this(extra, Metal.IRON, portuguese, english, dyeColor);
    }

    AccessoryEffect(Item extra, Metal material, String portuguese, String english, int dyeColor) {
        this.id = name().toLowerCase(Locale.ROOT);
        this.extra = extra;
        this.armorMetal = material;
        this.dyeColor = dyeColor;
        boolean hair = id.startsWith("armor_hair_"), cape = id.startsWith("armor_cape_");
        String kindPt = hair ? "Cabelo" : cape ? "Capa" : "Asas";
        String kindEn = hair ? "Hair" : cape ? "Cape" : "Wings";
        this.portuguese = portuguese != null ? portuguese : kindPt + " de " + material.portugueseName();
        this.english = english != null ? english : material.englishName() + " " + kindEn;
        this.portugueseDescription = hair ? "Cosmético tingível; equipe no slot de cabelo"
                : cape ? "Cosmético tingível; equipe no slot de capa"
                : "Equipe no slot de asas para planar como élitro";
        this.englishDescription = hair ? "Dyeable cosmetic; equip in the hair slot"
                : cape ? "Dyeable cosmetic; equip in the cape slot"
                : "Equip in the wing slot to glide like elytra";
    }

    /** The inventory slot of this look: hair, cape or wings. */
    public int cosmeticSlotIndex() {
        if (id.startsWith("armor_hair_")) return Accessories.HAIR_SLOT;
        return id.startsWith("armor_cape_") ? Accessories.CAPE_SLOT : Accessories.WINGS_SLOT;
    }

    /** The color of a hair or cape that was never dyed. */
    public int defaultDyeColor() {
        return dyeColor;
    }

    public boolean isDyeableCosmetic() {
        return cosmeticSlotIndex() == Accessories.HAIR_SLOT || cosmeticSlotIndex() == Accessories.CAPE_SLOT;
    }

    /** Registry name of the accessory item: "accessory_armor_cape_gold"... */
    public String itemId() {
        return "accessory_" + id;
    }
}
