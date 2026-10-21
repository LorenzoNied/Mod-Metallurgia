package com.metallurgia.metal;

import java.util.List;

/**
 * The fixed list of metals the mod knows about.
 *
 * This enum only holds what must be known when the game starts (which items and
 * blocks exist, in which rocks the ore appears, which pickaxe mines it).
 * Numbers meant for balancing (melting point, furnace level) live in data files,
 * see {@link MetalProperties}.
 *
 * Vanilla metals (iron, gold, copper) are here so later phases can treat all
 * 15 metals the same way, but the mod registers no items for them.
 */
public enum Metal {
    TIN("tin", "Tin", "Estanho", 0xC9D1D6, MiningTier.STONE, OreBase.STONE, OreBase.DEEPSLATE),
    LEAD("lead", "Lead", "Chumbo", 0x5E6A80, MiningTier.STONE, OreBase.STONE, OreBase.DEEPSLATE),
    ZINC("zinc", "Zinc", "Zinco", 0xA9B8B0, MiningTier.STONE, OreBase.STONE, OreBase.DEEPSLATE),
    SILVER("silver", "Silver", "Prata", 0xE8EEF2, MiningTier.IRON, OreBase.STONE, OreBase.DEEPSLATE),
    GOLD("gold", 0xFCDB4A),
    COPPER("copper", 0xE77C56),
    NICKEL("nickel", "Nickel", "Níquel", 0xC8C29A, MiningTier.IRON, OreBase.STONE, OreBase.DEEPSLATE),
    COBALT("cobalt", "Cobalt", "Cobalto", 0x3D5FC7, MiningTier.DIAMOND, OreBase.DEEPSLATE),
    IRON("iron", 0xD8D8D8),
    TITANIUM("titanium", "Titanium", "Titânio", 0x9AA3B5, MiningTier.DIAMOND, OreBase.DEEPSLATE),
    PLATINUM("platinum", "Platinum", "Platina", 0xCFE3EA, MiningTier.DIAMOND, OreBase.DEEPSLATE),
    BRASANIUM("brasanium", "Brasanium", "Brasânio", 0xFF6A1A, MiningTier.DIAMOND, OreBase.NETHERRACK),
    UMBRALIUM("umbralium", "Umbralium", "Umbrálio", 0x4B2A6B, MiningTier.DIAMOND, OreBase.DEEPSLATE),
    TUNGSTEN("tungsten", "Tungsten", "Tungstênio", 0x6F6B66, MiningTier.DIAMOND, OreBase.DEEPSLATE),
    ASTRALIUM("astralium", "Astralium", "Astrálio", 0x7FE7FF, MiningTier.NETHERITE, OreBase.END_STONE);

    private final String id;
    private final String englishName;
    private final String portugueseName;
    private final int color;
    private final boolean vanilla;
    private final MiningTier tier;
    private final List<OreBase> oreBases;

    // Metal added by the mod.
    Metal(String id, String englishName, String portugueseName, int color, MiningTier tier, OreBase... oreBases) {
        this.id = id;
        this.englishName = englishName;
        this.portugueseName = portugueseName;
        this.color = color;
        this.vanilla = false;
        this.tier = tier;
        this.oreBases = List.of(oreBases);
    }

    // Metal that already exists in vanilla Minecraft.
    Metal(String id, int color) {
        this.id = id;
        this.englishName = null;
        this.portugueseName = null;
        this.color = color;
        this.vanilla = true;
        this.tier = null;
        this.oreBases = List.of();
    }

    public String id() {
        return id;
    }

    public String englishName() {
        return englishName;
    }

    public String portugueseName() {
        return portugueseName;
    }

    /** RGB color used for placeholder textures and, later, for the molten metal. */
    public int color() {
        return color;
    }

    public boolean isVanilla() {
        return vanilla;
    }

    public MiningTier tier() {
        return tier;
    }

    public List<OreBase> oreBases() {
        return oreBases;
    }

    /** Only the 12 metals added by the mod. */
    public static List<Metal> modded() {
        return java.util.Arrays.stream(values()).filter(m -> !m.vanilla).toList();
    }
}
