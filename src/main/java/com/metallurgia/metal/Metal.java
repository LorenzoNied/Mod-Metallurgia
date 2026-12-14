package com.metallurgia.metal;

import java.util.Arrays;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The fixed list of metals the mod knows about: 18 new ore metals (12 + 6 from other biomes),
 * the 3 vanilla metals (iron, gold, copper) and the 8 alloys.
 *
 * This enum only holds what must be known when the game starts (which items, blocks
 * and fluids exist, in which rocks the ore appears, which pickaxe mines it).
 * Numbers meant for balancing (melting point, furnace level) live in data files,
 * see {@link MetalProperties}.
 *
 * Every metal except additives gets a molten fluid. ORE metals get ores and raw ore;
 * ORE metals and ALLOYS get nugget, ingot and block; vanilla metals already have them.
 * Carbon (ADDITIVE) only exists inside the furnace tank, to make steel and tungsten carbide.
 */
public enum Metal {
    // ---- new metals with ores ----
    TIN("tin", "Tin", "Estanho", 0xC9D1D6, MiningTier.STONE, OreBase.STONE, OreBase.DEEPSLATE),
    LEAD("lead", "Lead", "Chumbo", 0x5E6A80, MiningTier.STONE, OreBase.STONE, OreBase.DEEPSLATE),
    ZINC("zinc", "Zinc", "Zinco", 0xA9B8B0, MiningTier.STONE, OreBase.STONE, OreBase.DEEPSLATE),
    SILVER("silver", "Silver", "Prata", 0xE8EEF2, MiningTier.IRON, OreBase.STONE, OreBase.DEEPSLATE),
    NICKEL("nickel", "Nickel", "Níquel", 0xC8C29A, MiningTier.IRON, OreBase.STONE, OreBase.DEEPSLATE),
    COBALT("cobalt", "Cobalt", "Cobalto", 0x3D5FC7, MiningTier.STEEL, OreBase.DEEPSLATE),
    TITANIUM("titanium", "Titanium", "Titânio", 0x9AA3B5, MiningTier.STEEL, OreBase.DEEPSLATE),
    PLATINUM("platinum", "Platinum", "Platina", 0xCFE3EA, MiningTier.STEEL, OreBase.DEEPSLATE),
    BRASANIUM("brasanium", "Brasanium", "Brasânio", 0xFF6A1A, MiningTier.COBALT, OreBase.NETHERRACK),
    UMBRALIUM("umbralium", "Umbralium", "Umbrálio", 0x4B2A6B, MiningTier.COBALT, OreBase.DEEPSLATE),
    TUNGSTEN("tungsten", "Tungsten", "Tungstênio", 0x6F6B66, MiningTier.COBALT, OreBase.DEEPSLATE),
    ASTRALIUM("astralium", "Astralium", "Astrálio", 0x7FE7FF, MiningTier.ADAMANTITE, OreBase.END_STONE),
    // ---- ores of other biomes ----
    CHROMIUM("chromium", "Chromium", "Cromo", 0xC6CCD8, MiningTier.IRON, OreBase.STONE, OreBase.DEEPSLATE),       // Badlands
    BISMUTH("bismuth", "Bismuth", "Bismuto", 0xD6A6C8, MiningTier.STONE, OreBase.STONE, OreBase.DEEPSLATE),         // swamps
    ORICHALCUM("orichalcum", "Orichalcum", "Oricalco", 0x3FC7A8, MiningTier.STEEL, OreBase.STONE, OreBase.DEEPSLATE), // deep ocean
    MITHRIL("mithril", "Mithril", "Mithril", 0xB8E4F0, MiningTier.STEEL, OreBase.STONE),                           // snowy peaks
    ADAMANTITE("adamantite", "Adamantite", "Adamantita", 0x8C1F2E, MiningTier.COBALT, OreBase.DEEPSLATE),          // dark forest, deep
    LUMINIUM("luminium", "Luminium", "Lumínio", 0xF6F08A, MiningTier.STEEL, OreBase.STONE, OreBase.DEEPSLATE),     // lush caves
    // ---- legendary metals (Nether and End only): elements and feelings. Pickaxe level 6, furnace level 5 (3,500+ °C), smith level 30 ----
    IGNITE("ignite", "Ignite", "Ignita", 0xFF4A10, MiningTier.ASTRAL, OreBase.NETHERRACK),           // fire: basalt deltas
    GLACITE("glacite", "Glacite", "Glacita", 0x9FE8FF, MiningTier.ASTRAL, OreBase.NETHERRACK),        // ice: soul sand valley
    UMBRITE("umbrite", "Umbrite", "Umbrita", 0x2A1F3D, MiningTier.ASTRAL, OreBase.END_STONE),        // shadow: outer End
    SOLARITE("solarite", "Solarite", "Solarita", 0xFFE27A, MiningTier.ASTRAL, OreBase.END_STONE),    // light: outer End, high
    FULGURITE("fulgurite", "Fulgurite", "Fulgurita", 0xC8B8FF, MiningTier.ASTRAL, OreBase.END_STONE), // lightning: End highlands
    ABYSSITE("abyssite", "Abyssite", "Abissita", 0x1C4E8A, MiningTier.ASTRAL, OreBase.END_STONE),    // water/abyss: under the islands
    RESOLVITE("resolvite", "Resolvite", "Vontadita", 0xE8E8F0, MiningTier.ASTRAL, OreBase.END_STONE), // willpower: the main End island
    COURAGITE("couragite", "Couragite", "Coragita", 0xD4AF37, MiningTier.ASTRAL, OreBase.NETHERRACK), // courage: Nether wastes
    FURORITE("furorite", "Furorite", "Furorita", 0xB0102A, MiningTier.ASTRAL, OreBase.NETHERRACK),    // fury: crimson forest
    ESPERITE("esperite", "Esperite", "Esperita", 0x7CFFC8, MiningTier.ASTRAL, OreBase.END_STONE),     // hope: outer End

    // ---- vanilla metals ----
    GOLD(Kind.VANILLA, "gold", "Gold", "Ouro", 0xFCDB4A),
    COPPER(Kind.VANILLA, "copper", "Copper", "Cobre", 0xE77C56),
    IRON(Kind.VANILLA, "iron", "Iron", "Ferro", 0xD8D8D8),

    // ---- alloys ----
    BRONZE(Kind.ALLOY, "bronze", "Bronze", "Bronze", 0xCD7F32),
    BRASS(Kind.ALLOY, "brass", "Brass", "Latão", 0xE1C16E),
    ELECTRUM(Kind.ALLOY, "electrum", "Electrum", "Electrum", 0xE6D98A),
    STEEL(Kind.ALLOY, "steel", "Steel", "Aço", 0x8C929A),
    NICKEL_STEEL(Kind.ALLOY, "nickel_steel", "Nickel Steel", "Aço-níquel", 0xA7ADA8),
    TUNGSTEN_CARBIDE(Kind.ALLOY, "tungsten_carbide", "Tungsten Carbide", "Carbeto de Tungstênio", 0x3E4047),
    AURORITE(Kind.ALLOY, "aurorite", "Aurorite", "Aurorita", 0xB58CFF),
    STAINLESS_STEEL(Kind.ALLOY, "stainless_steel", "Stainless Steel", "Aço Inox", 0xCFD6DD),
    DAMASCUS_STEEL(Kind.ALLOY, "damascus_steel", "Damascus Steel", "Aço Damasco", 0x7E848E), // folded on the anvil, not mixed
    // Legendary alloys: two elements mixed in the furnace.
    VAPORITE(Kind.ALLOY, "vaporite", "Vaporite", "Vaporita", 0xE07AE0),      // fire + ice
    ECLIPSITE(Kind.ALLOY, "eclipsite", "Eclipsite", "Eclipsita", 0x6A4A20),  // shadow + light
    TEMPESTITE(Kind.ALLOY, "tempestite", "Tempestite", "Tempestita", 0x5A7AE0), // lightning + water
    // Fusions (see forging/Fusions): the strongest materials, two legendary ones melted together at almost 4000 °C.
    ASTRAL_CRYSTAL(Kind.ALLOY, "astral_crystal", "Astral Crystal", "Cristal Astral", 0x8C7CE8),          // ethereal + void crystal
    ANIMIC_CRYSTAL(Kind.ALLOY, "animic_crystal", "Animic Crystal", "Cristal Anímico", 0xB0306A),         // blood + spirit crystal
    PRISMATIC_CRYSTAL(Kind.ALLOY, "prismatic_crystal", "Prismatic Crystal", "Cristal Prismático", 0xF4E6B0), // solar + glacial crystal
    ASCENDITE(Kind.ALLOY, "ascendite", "Ascendite", "Ascendita", 0xE6FFF4),                             // willpower + hope
    VALORITE(Kind.ALLOY, "valorite", "Valorite", "Valorita", 0xD8582A),                                  // courage + fury
    CATACLYSMITE(Kind.ALLOY, "cataclysmite", "Cataclysmite", "Cataclismita", 0x8E62E8),                 // vaporite + tempestite
    INFERNITE(Kind.ALLOY, "infernite", "Infernite", "Infernita", 0x5A1E3A),                              // eclipsite + ignite

    // ---- gems and crystals: never melt; cut on the Lapidary Table into plates and blades (then assembled like metal pieces) ----
    JADE(Kind.GEM, "jade", "Jade", "Jade", 0x3FAF6A, MiningTier.STONE, OreBase.STONE, OreBase.DEEPSLATE),             // jungles
    RUBY(Kind.GEM, "ruby", "Ruby", "Rubi", 0xD0203A, MiningTier.IRON, OreBase.STONE, OreBase.DEEPSLATE),             // deserts and badlands
    SAPPHIRE(Kind.GEM, "sapphire", "Sapphire", "Safira", 0x2A55D0, MiningTier.IRON, OreBase.STONE, OreBase.DEEPSLATE), // oceans and beaches
    TOPAZ(Kind.GEM, "topaz", "Topaz", "Topázio", 0xF0A830, MiningTier.IRON, OreBase.STONE, OreBase.DEEPSLATE),       // savannas and windswept hills
    EMERALD(Kind.GEM, "emerald", "Emerald", "Esmeralda", 0x17DD62, null),     // vanilla gem
    AMETHYST(Kind.GEM, "amethyst", "Amethyst", "Ametista", 0x9A5CC6, null),   // vanilla amethyst shards
    QUARTZ(Kind.GEM, "quartz", "Quartz", "Quartzo", 0xEAE4DA, null),          // vanilla Nether quartz
    // Fantasy crystals (legendary: magic armor and swords, accessories).
    ETHEREAL_CRYSTAL(Kind.GEM, "ethereal_crystal", "Ethereal Crystal", "Cristal Etéreo", 0xCFF6FF, MiningTier.LEGENDARY, OreBase.END_STONE),
    BLOOD_CRYSTAL(Kind.GEM, "blood_crystal", "Blood Crystal", "Cristal de Sangue", 0x9A0A1E, MiningTier.LEGENDARY, OreBase.NETHERRACK),
    VOID_CRYSTAL(Kind.GEM, "void_crystal", "Void Crystal", "Cristal do Vazio", 0x3A1A5A, MiningTier.LEGENDARY, OreBase.END_STONE),
    SOLAR_CRYSTAL(Kind.GEM, "solar_crystal", "Solar Crystal", "Cristal Solar", 0xFFC84A, MiningTier.LEGENDARY, OreBase.NETHERRACK),
    GLACIAL_CRYSTAL(Kind.GEM, "glacial_crystal", "Glacial Crystal", "Cristal Glacial", 0xA8E8FF, MiningTier.LEGENDARY, OreBase.DEEPSLATE),
    SPIRIT_CRYSTAL(Kind.GEM, "spirit_crystal", "Spirit Crystal", "Cristal Espiritual", 0x7FE0D0, MiningTier.LEGENDARY, OreBase.NETHERRACK),

    // ---- Nether metals: only in the Nether, and they only melt in a crucible in the Nether (see Crucibles).
    // Above adamantite, below the legendary metals; each one a little better than the one before.
    CINDRITE("cindrite", "Cindrite", "Cinzarita", 0x6B625C, MiningTier.ADAMANTITE, OreBase.NETHERRACK),     // ash: nether wastes
    BASALTIUM("basaltium", "Basaltium", "Basáltio", 0x45434E, MiningTier.ADAMANTITE, OreBase.NETHERRACK, OreBase.BASALT, OreBase.BLACKSTONE),  // basalt deltas
    MAGMARITE("magmarite", "Magmarite", "Magmarita", 0xE0561B, MiningTier.ADAMANTITE, OreBase.NETHERRACK), // low, by the lava sea
    CRIMSONITE("crimsonite", "Crimsonite", "Carmesita", 0xB3123A, MiningTier.ADAMANTITE, OreBase.NETHERRACK), // crimson forest
    WARPITE("warpite", "Warpite", "Distorcita", 0x169C8C, MiningTier.ADAMANTITE, OreBase.NETHERRACK),      // warped forest
    LAMENTITE("lamentite", "Lamentite", "Lamentita", 0x5FC9D6, MiningTier.ASTRAL, OreBase.NETHERRACK),     // soul sand valley
    PYROLITE("pyrolite", "Pyrolite", "Pirolita", 0xFF8A1E, MiningTier.ASTRAL, OreBase.NETHERRACK),         // anywhere, Y 20-40
    NECROSITE("necrosite", "Necrosite", "Necrosita", 0x3B2A33, MiningTier.ASTRAL, OreBase.NETHERRACK),     // soul sand valley, deep
    SPECTRITE("spectrite", "Spectrite", "Espectrita", 0xD8E6F0, MiningTier.ASTRAL, OreBase.NETHERRACK),    // the Nether's ceiling
    TARTARITE("tartarite", "Tartarite", "Tartarita", 0x7A0F0F, MiningTier.ASTRAL, OreBase.NETHERRACK),     // just above the lava sea, very rare

    // ---- End metals: only in the End, and they only melt in a crucible in the End (see Crucibles).
    // Above the Nether metals, below the legendary metals; each one a little better than the one before.
    PURPURITE("purpurite", "Purpurite", "Purpurita", 0xA66CC2, MiningTier.ASTRAL, OreBase.END_STONE),          // outer End, where the cities are
    CHORUSITE("chorusite", "Chorusite", "Corusita", 0xE59AC0, MiningTier.ASTRAL, OreBase.END_STONE),           // chorus forests (End highlands)
    LEVITITE("levitite", "Levitite", "Levitita", 0xBFE6EE, MiningTier.ASTRAL, OreBase.END_STONE),              // outer End, high up
    NEBULITE("nebulite", "Nebulite", "Nebulita", 0x5546B0, MiningTier.ASTRAL, OreBase.END_STONE),              // End midlands
    GRAVITITE("gravitite", "Gravitite", "Gravitita", 0x26223A, MiningTier.LEGENDARY, OreBase.END_STONE),       // End barrens, under the islands
    STELLARITE("stellarite", "Stellarite", "Estelarita", 0xF5DE86, MiningTier.LEGENDARY, OreBase.END_STONE),   // small islands and island tops
    CHRONITE("chronite", "Chronite", "Cronita", 0x3FBFAE, MiningTier.LEGENDARY, OreBase.END_STONE),            // outer End, very rare
    DRACONITE("draconite", "Draconite", "Draconita", 0x3A1640, MiningTier.LEGENDARY, OreBase.END_STONE),       // the main island, sealed until the dragon dies

    // ---- additives: go into the furnace tank to make alloys, but have no fluid or items of their own ----
    CARBON(Kind.ADDITIVE, "carbon", "Carbon", "Carbono", 0x2B2B2B);

    public enum Kind { ORE, VANILLA, ALLOY, ADDITIVE, GEM }

    private final Kind kind;
    private final String id;
    private final String englishName;
    private final String portugueseName;
    private final int color;
    private final MiningTier tier;
    private final List<OreBase> oreBases;

    // New metal with ores.
    Metal(String id, String englishName, String portugueseName, int color, MiningTier tier, OreBase... oreBases) {
        this.kind = Kind.ORE;
        this.id = id;
        this.englishName = englishName;
        this.portugueseName = portugueseName;
        this.color = color;
        this.tier = tier;
        this.oreBases = List.of(oreBases);
    }

    // Gem or crystal (ore bases empty for the vanilla gems).
    Metal(Kind kind, String id, String englishName, String portugueseName, int color, MiningTier tier, OreBase... oreBases) {
        this.kind = kind;
        this.id = id;
        this.englishName = englishName;
        this.portugueseName = portugueseName;
        this.color = color;
        this.tier = tier;
        this.oreBases = List.of(oreBases);
    }

    // Vanilla metal or alloy: no ores.
    Metal(Kind kind, String id, String englishName, String portugueseName, int color) {
        this.kind = kind;
        this.id = id;
        this.englishName = englishName;
        this.portugueseName = portugueseName;
        this.color = color;
        this.tier = null;
        this.oreBases = List.of();
    }

    public Kind kind() {
        return kind;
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

    /** RGB color used for placeholder textures and for the molten metal. */
    public int color() {
        return color;
    }

    public MiningTier tier() {
        return tier;
    }

    public List<OreBase> oreBases() {
        return oreBases;
    }

    /** The 18 new metals that have ores, raw ore, nugget, ingot and block. */
    public static List<Metal> oreMetals() {
        return byKind(Kind.ORE);
    }

    public static List<Metal> alloys() {
        return byKind(Kind.ALLOY);
    }

    /** The 10 Nether metals, weakest first. */
    public static final List<Metal> NETHER_METALS = List.of(CINDRITE, BASALTIUM, MAGMARITE, CRIMSONITE, WARPITE,
            LAMENTITE, PYROLITE, NECROSITE, SPECTRITE, TARTARITE);

    /** A Nether metal: it only melts in a crucible that is in the Nether. */
    public boolean isNether() {
        return NETHER_METALS.contains(this);
    }

    /** Its place among the Nether metals, 1 (cindrite) to 10 (tartarite); 0 for any other metal. */
    public int netherRank() {
        return NETHER_METALS.indexOf(this) + 1;
    }

    /** The 8 End metals, weakest first. */
    public static final List<Metal> END_METALS = List.of(PURPURITE, CHORUSITE, LEVITITE, NEBULITE, GRAVITITE, STELLARITE, CHRONITE, DRACONITE);

    /** An End metal: it only melts in a crucible that is in the End. */
    public boolean isEnd() {
        return END_METALS.contains(this);
    }

    /** Its place among the End metals, 1 (purpurite) to 8 (draconite); 0 for any other metal. */
    public int endRank() {
        return END_METALS.indexOf(this) + 1;
    }

    /** Metals with powers of their own (a weapon skill, hit powers, a full-set bonus): the legendary, the Nether and the End ones. */
    public boolean hasPowers() {
        return isLegendary() || isNether() || isEnd();
    }

    /** Legendary metals (elements, their alloys and feelings): only a level 30 smith can forge them. */
    public boolean isLegendary() {
        return switch (this) {
            case IGNITE, GLACITE, UMBRITE, SOLARITE, FULGURITE, ABYSSITE, RESOLVITE, COURAGITE, FURORITE, ESPERITE,
                 VAPORITE, ECLIPSITE, TEMPESTITE,
                 ASTRAL_CRYSTAL, ANIMIC_CRYSTAL, PRISMATIC_CRYSTAL, ASCENDITE, VALORITE, CATACLYSMITE, INFERNITE,
                 ETHEREAL_CRYSTAL, BLOOD_CRYSTAL, VOID_CRYSTAL, SOLAR_CRYSTAL, GLACIAL_CRYSTAL, SPIRIT_CRYSTAL -> true;
            default -> false;
        };
    }

    /** Metals the mod gives ingots, nuggets and blocks to: the 18 ore metals and the 8 alloys. */
    public static List<Metal> ingotMetals() {
        return Arrays.stream(values()).filter(m -> m.kind == Kind.ORE || m.kind == Kind.ALLOY).toList();
    }

    /** Metals that exist as a fluid (everything but additives such as carbon, and gems). */
    public boolean hasFluid() {
        return kind != Kind.ADDITIVE && kind != Kind.GEM;
    }

    /** Gems and crystals: cut, not melted. */
    public boolean isGem() {
        return kind == Kind.GEM;
    }

    /** The 13 gems and crystals. */
    public static List<Metal> gems() {
        return byKind(Kind.GEM);
    }

    /** Gems with an ore of their own (not the vanilla ones). */
    public static List<Metal> gemOres() {
        return gems().stream().filter(m -> !m.oreBases.isEmpty()).toList();
    }

    /** Saves a metal as its id ("tin") in JSON and in item data. */
    public static final Codec<Metal> CODEC = Codec.STRING.comapFlatMap(
            id -> byId(id) != null ? DataResult.success(byId(id)) : DataResult.error(() -> "Unknown metal: " + id), Metal::id);
    public static final StreamCodec<ByteBuf, Metal> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(Metal::byId, Metal::id);

    /** Finds a metal by its id ("tin", "steel"...), or null. */
    public static Metal byId(String id) {
        for (Metal metal : values()) {
            if (metal.id.equals(id)) {
                return metal;
            }
        }
        return null;
    }

    private static List<Metal> byKind(Kind kind) {
        return Arrays.stream(values()).filter(m -> m.kind == kind).toList();
    }
}
