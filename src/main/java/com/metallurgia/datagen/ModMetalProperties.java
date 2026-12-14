package com.metallurgia.datagen;

import java.util.Map;

import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalProperties;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.data.worldgen.BootstrapContext;

/**
 * Default balancing values of every metal (melting point in °C and minimum furnace level),
 * written to data/metallurgia/metallurgia/metal/&lt;metal&gt;.json.
 */
public final class ModMetalProperties {
    private static final Map<Metal, MetalProperties> DEFAULTS = Map.ofEntries(
            Map.entry(Metal.TIN, new MetalProperties(232, 1)),
            Map.entry(Metal.LEAD, new MetalProperties(327, 1)),
            Map.entry(Metal.ZINC, new MetalProperties(420, 1)),
            Map.entry(Metal.SILVER, new MetalProperties(962, 1)),
            Map.entry(Metal.GOLD, new MetalProperties(1064, 1)),
            Map.entry(Metal.COPPER, new MetalProperties(1085, 1)),
            Map.entry(Metal.NICKEL, new MetalProperties(1455, 2)),
            Map.entry(Metal.COBALT, new MetalProperties(1495, 2)),
            Map.entry(Metal.IRON, new MetalProperties(1538, 2)),
            Map.entry(Metal.TITANIUM, new MetalProperties(1668, 3)),
            Map.entry(Metal.PLATINUM, new MetalProperties(1768, 3)),
            Map.entry(Metal.BRASANIUM, new MetalProperties(2600, 4)),
            Map.entry(Metal.UMBRALIUM, new MetalProperties(3200, 4)),
            Map.entry(Metal.TUNGSTEN, new MetalProperties(3422, 4)),
            Map.entry(Metal.ASTRALIUM, new MetalProperties(3800, 5)),
            // Ores of other biomes. Bismuth melts very low (and its ore gives more metal); orichalcum, mithril,
            // adamantite and luminium are fantasy metals.
            Map.entry(Metal.CHROMIUM, new MetalProperties(1907, 3)),
            Map.entry(Metal.BISMUTH, new MetalProperties(271, 1)),
            Map.entry(Metal.ORICHALCUM, new MetalProperties(1350, 2)),
            Map.entry(Metal.MITHRIL, new MetalProperties(2100, 3)),
            Map.entry(Metal.ADAMANTITE, new MetalProperties(3100, 4)),
            Map.entry(Metal.LUMINIUM, new MetalProperties(1500, 2)),
            // alloys
            Map.entry(Metal.BRONZE, new MetalProperties(950, 1)),
            Map.entry(Metal.BRASS, new MetalProperties(930, 1)),
            Map.entry(Metal.ELECTRUM, new MetalProperties(1000, 1)),
            Map.entry(Metal.STEEL, new MetalProperties(1450, 2)),
            Map.entry(Metal.NICKEL_STEEL, new MetalProperties(1450, 2)),
            Map.entry(Metal.TUNGSTEN_CARBIDE, new MetalProperties(2870, 4)),
            Map.entry(Metal.AURORITE, new MetalProperties(3600, 5)),
            Map.entry(Metal.STAINLESS_STEEL, new MetalProperties(1510, 2)),
            Map.entry(Metal.DAMASCUS_STEEL, new MetalProperties(1450, 3)),
            // Nether metals: a refractory crucible, and it must be in the Nether (where the forge gets hotter).
            Map.entry(Metal.CINDRITE, new MetalProperties(2700, 4)), Map.entry(Metal.BASALTIUM, new MetalProperties(2780, 4)),
            Map.entry(Metal.MAGMARITE, new MetalProperties(2870, 4)), Map.entry(Metal.CRIMSONITE, new MetalProperties(2950, 4)),
            Map.entry(Metal.WARPITE, new MetalProperties(3030, 4)), Map.entry(Metal.LAMENTITE, new MetalProperties(3120, 5)),
            Map.entry(Metal.PYROLITE, new MetalProperties(3200, 5)), Map.entry(Metal.NECROSITE, new MetalProperties(3280, 5)),
            Map.entry(Metal.SPECTRITE, new MetalProperties(3370, 5)), Map.entry(Metal.TARTARITE, new MetalProperties(3450, 5)),
            // End metals: a refractory crucible, and it must be in the End.
            Map.entry(Metal.PURPURITE, new MetalProperties(3460, 5)), Map.entry(Metal.CHORUSITE, new MetalProperties(3470, 5)),
            Map.entry(Metal.LEVITITE, new MetalProperties(3480, 5)), Map.entry(Metal.NEBULITE, new MetalProperties(3490, 5)),
            Map.entry(Metal.GRAVITITE, new MetalProperties(3500, 5)), Map.entry(Metal.STELLARITE, new MetalProperties(3510, 5)),
            Map.entry(Metal.CHRONITE, new MetalProperties(3520, 5)), Map.entry(Metal.DRACONITE, new MetalProperties(3540, 5)),
            // Legendary metals: only the level 5 furnace with a strong fire gets this hot (brasanium dust + blower + bellows + chimney).
            Map.entry(Metal.IGNITE, new MetalProperties(3550, 5)),
            Map.entry(Metal.GLACITE, new MetalProperties(3550, 5)),
            Map.entry(Metal.UMBRITE, new MetalProperties(3650, 5)),
            Map.entry(Metal.SOLARITE, new MetalProperties(3650, 5)),
            Map.entry(Metal.FULGURITE, new MetalProperties(3600, 5)),
            Map.entry(Metal.ABYSSITE, new MetalProperties(3600, 5)),
            Map.entry(Metal.RESOLVITE, new MetalProperties(3900, 5)),
            Map.entry(Metal.COURAGITE, new MetalProperties(3750, 5)),
            Map.entry(Metal.FURORITE, new MetalProperties(3750, 5)),
            Map.entry(Metal.ESPERITE, new MetalProperties(3900, 5)),
            Map.entry(Metal.VAPORITE, new MetalProperties(3600, 5)),
            Map.entry(Metal.ECLIPSITE, new MetalProperties(3700, 5)),
            Map.entry(Metal.TEMPESTITE, new MetalProperties(3650, 5)),
            // Fusions: almost 4000 °C, only reached on the grill over a very hot bed or in a netherite bed.
            Map.entry(Metal.ASTRAL_CRYSTAL, new MetalProperties(3980, 5)), Map.entry(Metal.ANIMIC_CRYSTAL, new MetalProperties(3980, 5)),
            Map.entry(Metal.PRISMATIC_CRYSTAL, new MetalProperties(3980, 5)), Map.entry(Metal.ASCENDITE, new MetalProperties(3990, 5)),
            Map.entry(Metal.VALORITE, new MetalProperties(3970, 5)), Map.entry(Metal.CATACLYSMITE, new MetalProperties(3980, 5)),
            Map.entry(Metal.INFERNITE, new MetalProperties(3960, 5)),
            // gems never melt (they are cut on the Lapidary Table); the six crystals melt at 3950 °C, but only for a fusion
            Map.entry(Metal.JADE, new MetalProperties(9999, 5)), Map.entry(Metal.RUBY, new MetalProperties(9999, 5)),
            Map.entry(Metal.SAPPHIRE, new MetalProperties(9999, 5)), Map.entry(Metal.TOPAZ, new MetalProperties(9999, 5)),
            Map.entry(Metal.EMERALD, new MetalProperties(9999, 5)), Map.entry(Metal.AMETHYST, new MetalProperties(9999, 5)),
            Map.entry(Metal.QUARTZ, new MetalProperties(9999, 5)), Map.entry(Metal.ETHEREAL_CRYSTAL, new MetalProperties(3950, 5)),
            Map.entry(Metal.BLOOD_CRYSTAL, new MetalProperties(3950, 5)), Map.entry(Metal.VOID_CRYSTAL, new MetalProperties(3950, 5)),
            Map.entry(Metal.SOLAR_CRYSTAL, new MetalProperties(3950, 5)), Map.entry(Metal.GLACIAL_CRYSTAL, new MetalProperties(3950, 5)),
            Map.entry(Metal.SPIRIT_CRYSTAL, new MetalProperties(3950, 5)),
            // additive: "melts" at any temperature as soon as it enters the furnace
            Map.entry(Metal.CARBON, new MetalProperties(0, 1))
    );

    /** The default melting point of a metal, in °C (the Smith's Manual prints its melting table from here). */
    public static int meltingPoint(Metal metal) {
        return DEFAULTS.get(metal).meltingPoint();
    }

    public static void bootstrap(BootstrapContext<MetalProperties> context) {
        for (Metal metal : Metal.values()) {
            context.register(ModRegistries.key(metal), DEFAULTS.get(metal));
        }
    }

    private ModMetalProperties() {}
}
