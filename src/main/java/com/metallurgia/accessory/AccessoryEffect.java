package com.metallurgia.accessory;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The looks the player wears in the 3 inventory slots: hair, cape and wings. They do nothing (the wings glide like an
 * elytra). Hair and capes come from the crafting table and can be dyed; wings come from the Armor Bench.
 * (The power accessories, guardians and ornaments were removed: backup/acessorios.)
 */
public enum AccessoryEffect {
    ARMOR_WINGS_IGNITE("armor_wings_ignite", Items.PHANTOM_MEMBRANE, "Asas de Ignita", "Ignite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.IGNITE),
    ARMOR_WINGS_GLACITE("armor_wings_glacite", Items.PHANTOM_MEMBRANE, "Asas de Glaciar", "Glacite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.GLACITE),
    ARMOR_WINGS_UMBRITE("armor_wings_umbrite", Items.PHANTOM_MEMBRANE, "Asas de Umbrita", "Umbrite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.UMBRITE),
    ARMOR_WINGS_SOLARITE("armor_wings_solarite", Items.PHANTOM_MEMBRANE, "Asas de Solarita", "Solarite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.SOLARITE),
    ARMOR_WINGS_FULGURITE("armor_wings_fulgurite", Items.PHANTOM_MEMBRANE, "Asas de Fulgurita", "Fulgurite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.FULGURITE),
    ARMOR_WINGS_ABYSSITE("armor_wings_abyssite", Items.PHANTOM_MEMBRANE, "Asas de Abissita", "Abyssite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ABYSSITE),
    ARMOR_WINGS_RESOLVITE("armor_wings_resolvite", Items.PHANTOM_MEMBRANE, "Asas de Vontadita", "Resolvite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.RESOLVITE),
    ARMOR_WINGS_COURAGITE("armor_wings_couragite", Items.PHANTOM_MEMBRANE, "Asas de Coragita", "Couragite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.COURAGITE),
    ARMOR_WINGS_FURORITE("armor_wings_furorite", Items.PHANTOM_MEMBRANE, "Asas de Furorita", "Furorite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.FURORITE),
    ARMOR_WINGS_ESPERITE("armor_wings_esperite", Items.PHANTOM_MEMBRANE, "Asas de Esperita", "Esperite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ESPERITE),
    ARMOR_WINGS_VAPORITE("armor_wings_vaporite", Items.PHANTOM_MEMBRANE, "Asas de Vaporita", "Vaporite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.VAPORITE),
    ARMOR_WINGS_ECLIPSITE("armor_wings_eclipsite", Items.PHANTOM_MEMBRANE, "Asas de Eclipsita", "Eclipsite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ECLIPSITE),
    ARMOR_WINGS_TEMPESTITE("armor_wings_tempestite", Items.PHANTOM_MEMBRANE, "Asas de Tempestita", "Tempestite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.TEMPESTITE),
    ARMOR_WINGS_ETHEREAL_CRYSTAL("armor_wings_ethereal_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Etéreo", "Ethereal Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ETHEREAL_CRYSTAL),
    ARMOR_WINGS_BLOOD_CRYSTAL("armor_wings_blood_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal de Sangue", "Blood Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.BLOOD_CRYSTAL),
    ARMOR_WINGS_VOID_CRYSTAL("armor_wings_void_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal do Vazio", "Void Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.VOID_CRYSTAL),
    ARMOR_WINGS_SOLAR_CRYSTAL("armor_wings_solar_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Solar", "Solar Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.SOLAR_CRYSTAL),
    ARMOR_WINGS_GLACIAL_CRYSTAL("armor_wings_glacial_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Glacial", "Glacial Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.GLACIAL_CRYSTAL),
    ARMOR_WINGS_SPIRIT_CRYSTAL("armor_wings_spirit_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Espiritual", "Spirit Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.SPIRIT_CRYSTAL),
    // Wings of the 7 fusions (crystals and magic minerals): 2 plates of the fusion.
    ARMOR_WINGS_ASTRAL_CRYSTAL("armor_wings_astral_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Astral", "Astral Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ASTRAL_CRYSTAL),
    ARMOR_WINGS_ANIMIC_CRYSTAL("armor_wings_animic_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Anímico", "Animic Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ANIMIC_CRYSTAL),
    ARMOR_WINGS_PRISMATIC_CRYSTAL("armor_wings_prismatic_crystal", Items.PHANTOM_MEMBRANE, "Asas de Cristal Prismático", "Prismatic Crystal Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.PRISMATIC_CRYSTAL),
    ARMOR_WINGS_ASCENDITE("armor_wings_ascendite", Items.PHANTOM_MEMBRANE, "Asas de Ascendita", "Ascendite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.ASCENDITE),
    ARMOR_WINGS_VALORITE("armor_wings_valorite", Items.PHANTOM_MEMBRANE, "Asas de Valorita", "Valorite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.VALORITE),
    ARMOR_WINGS_CATACLYSMITE("armor_wings_cataclysmite", Items.PHANTOM_MEMBRANE, "Asas de Cataclismita", "Cataclysmite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.CATACLYSMITE),
    ARMOR_WINGS_INFERNITE("armor_wings_infernite", Items.PHANTOM_MEMBRANE, "Asas de Infernita", "Infernite Wings", "Equipe no slot de asas para planar como élitro", "Equip in the wing slot to glide like elytra", com.metallurgia.metal.Metal.INFERNITE),
    ARMOR_CAPE_LEAD("armor_cape_lead", Items.LEATHER, "Capa de Chumbo", "Chumbo Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.LEAD),
    ARMOR_CAPE_SILVER("armor_cape_silver", Items.LEATHER, "Capa de Prata", "Prata Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.SILVER),
    ARMOR_HAIR_COBALT("armor_hair_cobalt", Items.STRING, "Cabelo de Cobalto", "Cobalto Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.COBALT),
    ARMOR_HAIR_TITANIUM("armor_hair_titanium", Items.STRING, "Cabelo de Titânio", "Titânio Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.TITANIUM),
    ARMOR_CAPE_PLATINUM("armor_cape_platinum", Items.LEATHER, "Capa de Platina", "Platina Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.PLATINUM),
    ARMOR_HAIR_BRASANIUM("armor_hair_brasanium", Items.STRING, "Cabelo de Brasânio", "Brasânio Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.BRASANIUM),
    ARMOR_HAIR_ASTRALIUM("armor_hair_astralium", Items.STRING, "Cabelo de Astrálio", "Astrálio Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.ASTRALIUM),
    ARMOR_CAPE_CHROMIUM("armor_cape_chromium", Items.LEATHER, "Capa de Cromo", "Cromo Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.CHROMIUM),
    ARMOR_CAPE_LUMINIUM("armor_cape_luminium", Items.LEATHER, "Capa de Lumínio", "Lumínio Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.LUMINIUM),
    ARMOR_HAIR_UMBRITE("armor_hair_umbrite", Items.STRING, "Cabelo de Umbrita", "Umbrita Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.UMBRITE),
    ARMOR_CAPE_SOLARITE("armor_cape_solarite", Items.LEATHER, "Capa de Solarita", "Solarita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.SOLARITE),
    ARMOR_CAPE_RESOLVITE("armor_cape_resolvite", Items.LEATHER, "Capa de Vontadita", "Vontadita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.RESOLVITE),
    ARMOR_HAIR_COURAGITE("armor_hair_couragite", Items.STRING, "Cabelo de Coragita", "Coragita Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.COURAGITE),
    ARMOR_CAPE_COURAGITE("armor_cape_couragite", Items.LEATHER, "Capa de Coragita", "Coragita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.COURAGITE),
    ARMOR_HAIR_FURORITE("armor_hair_furorite", Items.STRING, "Cabelo de Furorita", "Furorita Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.FURORITE),
    ARMOR_CAPE_ESPERITE("armor_cape_esperite", Items.LEATHER, "Capa de Esperita", "Esperita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ESPERITE),
    ARMOR_CAPE_GOLD("armor_cape_gold", Items.LEATHER, "Capa de Ouro", "Ouro Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.GOLD),
    ARMOR_HAIR_STEEL("armor_hair_steel", Items.STRING, "Cabelo de Aço", "Aço Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.STEEL),
    ARMOR_HAIR_DAMASCUS_STEEL("armor_hair_damascus_steel", Items.STRING, "Cabelo de Aço Damasco", "Aço Damasco Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.DAMASCUS_STEEL),
    ARMOR_CAPE_ECLIPSITE("armor_cape_eclipsite", Items.LEATHER, "Capa de Eclipsita", "Eclipsita Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ECLIPSITE),
    ARMOR_HAIR_JADE("armor_hair_jade", Items.STRING, "Cabelo de Jade", "Jade Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.JADE),
    ARMOR_HAIR_AMETHYST("armor_hair_amethyst", Items.STRING, "Cabelo de Ametista", "Ametista Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.AMETHYST),
    ARMOR_CAPE_QUARTZ("armor_cape_quartz", Items.LEATHER, "Capa de Quartzo", "Quartzo Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.QUARTZ),
    ARMOR_HAIR_ETHEREAL_CRYSTAL("armor_hair_ethereal_crystal", Items.STRING, "Cabelo de Cristal Etéreo", "Cristal Etéreo Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.ETHEREAL_CRYSTAL),
    ARMOR_CAPE_ETHEREAL_CRYSTAL("armor_cape_ethereal_crystal", Items.LEATHER, "Capa de Cristal Etéreo", "Cristal Etéreo Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ETHEREAL_CRYSTAL),
    ARMOR_HAIR_BLOOD_CRYSTAL("armor_hair_blood_crystal", Items.STRING, "Cabelo de Cristal de Sangue", "Cristal de Sangue Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.BLOOD_CRYSTAL),
    ARMOR_HAIR_VOID_CRYSTAL("armor_hair_void_crystal", Items.STRING, "Cabelo de Cristal do Vazio", "Cristal do Vazio Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.VOID_CRYSTAL),
    ARMOR_HAIR_SOLAR_CRYSTAL("armor_hair_solar_crystal", Items.STRING, "Cabelo de Cristal Solar", "Cristal Solar Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.SOLAR_CRYSTAL),
    ARMOR_CAPE_SOLAR_CRYSTAL("armor_cape_solar_crystal", Items.LEATHER, "Capa de Cristal Solar", "Cristal Solar Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.SOLAR_CRYSTAL),
    ARMOR_HAIR_GLACIAL_CRYSTAL("armor_hair_glacial_crystal", Items.STRING, "Cabelo de Cristal Glacial", "Cristal Glacial Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.GLACIAL_CRYSTAL),
    ARMOR_CAPE_GLACIAL_CRYSTAL("armor_cape_glacial_crystal", Items.LEATHER, "Capa de Cristal Glacial", "Cristal Glacial Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.GLACIAL_CRYSTAL),
    ARMOR_HAIR_SPIRIT_CRYSTAL("armor_hair_spirit_crystal", Items.STRING, "Cabelo de Cristal Espiritual", "Cristal Espiritual Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.SPIRIT_CRYSTAL),
    ARMOR_HAIR_STYLE_IMPERIAL_MANE("armor_hair_style_imperial_mane", Items.FEATHER, "Juba Imperial", "Imperial Mane", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_ASCENDING_MANE("armor_hair_style_ascending_mane", Items.AMETHYST_SHARD, "Juba Ascendente", "Ascending Mane", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_WILD_MANE("armor_hair_style_wild_mane", Items.BONE, "Juba Selvagem", "Wild Mane", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_SPECTRAL_MANE("armor_hair_style_spectral_mane", Items.ECHO_SHARD, "Juba Espectral", "Spectral Mane", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_SAMURAI_TAIL("armor_hair_style_samurai_tail", Items.GOLD_NUGGET, "Rabo Samurai", "Samurai Ponytail", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_KNIGHT_TAIL("armor_hair_style_knight_tail", Items.LEATHER, "Rabo de Cavaleiro", "Knight Ponytail", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_BRAIDED_TAIL("armor_hair_style_braided_tail", Items.IRON_NUGGET, "Rabo Trançado", "Braided Ponytail", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_TWIN_TAILS("armor_hair_style_twin_tails", Items.QUARTZ, "Rabos Duplos", "Twin Ponytails", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_ROMAN_MOHAWK("armor_hair_style_roman_mohawk", Items.COPPER_INGOT, "Moicano Romano", "Roman Crest", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_DRACONIC_MOHAWK("armor_hair_style_draconic_mohawk", Items.FLINT, "Moicano Dracônico", "Draconic Mohawk", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_WAR_MOHAWK("armor_hair_style_war_mohawk", Items.BLAZE_POWDER, "Moicano de Guerra", "War Mohawk", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_HAIR_STYLE_SHORT_SPIKES("armor_hair_style_short_spikes", Items.DYE.white(), "Cabelo Curto em Pontas", "Short Spiked Hair", "Cosmético tingível; equipe no slot de cabelo", "Dyeable cosmetic; equip in the hair slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_CAPE_STYLE_VIKING("armor_cape_style_viking", Items.RABBIT_HIDE, "Capa Viking", "Viking Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_CAPE_STYLE_ROYAL("armor_cape_style_royal", Items.GOLD_INGOT, "Capa Real Bordada", "Royal Embroidered Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_CAPE_STYLE_SAMURAI("armor_cape_style_samurai", Items.DYE.red(), "Capa Samurai Dividida", "Split Samurai Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_CAPE_STYLE_SPECTRAL("armor_cape_style_spectral", Items.PHANTOM_MEMBRANE, "Capa Espectral", "Spectral Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_CAPE_STYLE_ASYMMETRIC("armor_cape_style_asymmetric", Items.STRING, "Capa de um Ombro", "One Shoulder Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON),
    ARMOR_CAPE_STYLE_MAGE("armor_cape_style_mage", Items.BOOK, "Manto de Mago", "High Collar Mage Mantle", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.IRON),
    // Capes of the 7 fusions (crystals and magic minerals).
    ARMOR_CAPE_ASTRAL_CRYSTAL("armor_cape_astral_crystal", Items.LEATHER, "Capa de Cristal Astral", "Astral Crystal Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ASTRAL_CRYSTAL),
    ARMOR_CAPE_ANIMIC_CRYSTAL("armor_cape_animic_crystal", Items.LEATHER, "Capa de Cristal Anímico", "Animic Crystal Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ANIMIC_CRYSTAL),
    ARMOR_CAPE_PRISMATIC_CRYSTAL("armor_cape_prismatic_crystal", Items.LEATHER, "Capa de Cristal Prismático", "Prismatic Crystal Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.PRISMATIC_CRYSTAL),
    ARMOR_CAPE_ASCENDITE("armor_cape_ascendite", Items.LEATHER, "Capa de Ascendita", "Ascendite Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.ASCENDITE),
    ARMOR_CAPE_VALORITE("armor_cape_valorite", Items.LEATHER, "Capa de Valorita", "Valorite Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.VALORITE),
    ARMOR_CAPE_CATACLYSMITE("armor_cape_cataclysmite", Items.LEATHER, "Capa de Cataclismita", "Cataclysmite Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.CATACLYSMITE),
    ARMOR_CAPE_INFERNITE("armor_cape_infernite", Items.LEATHER, "Capa de Infernita", "Infernite Cape", "Cosmético tingível; equipe no slot de capa", "Dyeable cosmetic; equip in the cape slot", com.metallurgia.metal.Metal.INFERNITE);

    public final String id;
    /** The item that gives the look its style (its crafting recipe). */
    public final Item extra;
    /** The material of the look (its crafting recipe and color). */
    public final com.metallurgia.metal.Metal armorMetal;
    public final String portuguese, english, portugueseDescription, englishDescription;

    /**
     * The names given here are used only by the styles (Viking Cape, Wild Mane...). A look made of a metal is named after
     * it in both languages ("Capa de Prata", "Silver Cape"), so a new metal or a renamed one never goes out of step.
     */
    AccessoryEffect(String id, Item extra, String portuguese, String english, String portugueseDescription, String englishDescription, com.metallurgia.metal.Metal material) {
        this.armorMetal = material;
        this.id = id;
        this.extra = extra;
        boolean styled = id.contains("_style_");
        String kindPt = id.startsWith("armor_hair_") ? "Cabelo" : id.startsWith("armor_cape_") ? "Capa" : "Asas";
        String kindEn = id.startsWith("armor_hair_") ? "Hair" : id.startsWith("armor_cape_") ? "Cape" : "Wings";
        this.portuguese = styled ? portuguese : kindPt + " de " + material.portugueseName();
        this.english = styled ? english : material.englishName() + " " + kindEn;
        this.portugueseDescription = portugueseDescription;
        this.englishDescription = englishDescription;
    }

    /** The inventory slot of this look: hair, cape or wings. */
    public int cosmeticSlotIndex(){
        if(id.startsWith("armor_hair_"))return Accessories.HAIR_SLOT;
        return id.startsWith("armor_cape_")?Accessories.CAPE_SLOT:Accessories.WINGS_SLOT;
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

    /** Registry name of the accessory item: "accessory_armor_cape_gold"... */
    public String itemId() {
        return "accessory_" + id;
    }
}
