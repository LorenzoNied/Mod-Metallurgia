package com.metallurgia.datagen;

import java.util.List;

import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalStats;
import com.metallurgia.metal.MiningTier;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Default forged-item stats per metal (data/metallurgia/metallurgia/metal_stats/*.json).
 * Iron matches vanilla iron tools and armor at Common quality. Rarer metals hit harder (up to +6 for aurorite); legendary armor is a step above netherite.
 * Edit the JSON (or a datapack) to rebalance.
 */
public final class ModMetalStats {
    // Pickaxe level of each metal (see MiningTier): what its tools cannot mine.
    private static final int IRON_DURABILITY = 250, IRON_ARMOR_DURABILITY = 15;
    private static final float ABOVE_IRON = 0.4F;
    private static final TagKey<Block> GOLD = BlockTags.INCORRECT_FOR_GOLD_TOOL;
    private static final TagKey<Block> COPPER = BlockTags.INCORRECT_FOR_COPPER_TOOL;
    private static final TagKey<Block> L1 = MiningTier.STONE.incorrect();
    private static final TagKey<Block> L2 = MiningTier.IRON.incorrect();
    private static final TagKey<Block> L3 = MiningTier.STEEL.incorrect();
    private static final TagKey<Block> L4 = MiningTier.COBALT.incorrect();
    private static final TagKey<Block> L5 = MiningTier.ADAMANTITE.incorrect();
    private static final TagKey<Block> L6 = MiningTier.ASTRAL.incorrect();
    private static final TagKey<Block> L7 = MiningTier.LEGENDARY.incorrect(); // legendary metals, crystals and fusions: mine the fantasy crystals

    public static void bootstrap(BootstrapContext<MetalStats> context) {
        //   metal                durab speed atk  ench tier       armor h c l b    tough kb    armorDur speed   undead fire undeadX steal kbBonus
        add(context, Metal.TIN, 150, 4.5F, 0.5F, 12, L1, 1, 4, 3, 1, 0F, 0F, 9, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.LEAD, 180, 3.5F, 1.5F, 6, L1, 2, 5, 4, 2, 0F, 0.125F, 12, -0.025F, 0F, 0, 1F, 0F, 0.5F);
        add(context, Metal.ZINC, 160, 4.5F, 0.5F, 10, L1, 1, 4, 3, 1, 0F, 0F, 10, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.SILVER, 200, 6.0F, 1.0F, 20, L2, 2, 5, 4, 1, 0F, 0F, 12, 0F, 0.05F, 0, 2F, 0F, 0F);
        add(context, Metal.GOLD, 32, 12.0F, 0.0F, 22, GOLD, 2, 5, 3, 1, 0F, 0F, 7, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.COPPER, 190, 5.0F, 1.0F, 13, COPPER, 2, 4, 3, 1, 0F, 0F, 11, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.NICKEL, 280, 6.0F, 2.0F, 12, L2, 2, 6, 5, 2, 0F, 0F, 15, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.COBALT, 700, 9.0F, 3.5F, 12, L4, 2, 6, 5, 2, 1F, 0F, 20, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.IRON, 250, 6.0F, 2.0F, 14, L2, 2, 6, 5, 2, 0F, 0F, 15, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.TITANIUM, 900, 7.5F, 3.0F, 14, L4, 3, 7, 6, 3, 2F, 0F, 30, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.PLATINUM, 600, 7.0F, 3.0F, 25, L4, 3, 7, 5, 2, 1F, 0F, 25, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BRASANIUM, 1300, 8.5F, 4.5F, 12, L5, 3, 8, 6, 3, 2.5F, 0.05F, 35, 0F, 0F, 4, 1F, 0F, 0F);
        add(context, Metal.UMBRALIUM, 1500, 8.5F, 4.5F, 15, L5, 3, 8, 6, 3, 2.5F, 0.05F, 35, 0F, 0F, 0, 1F, 0.1F, 0F);
        add(context, Metal.TUNGSTEN, 2500, 8.0F, 5.0F, 8, L5, 3, 8, 6, 3, 3F, 0.1F, 40, -0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ASTRALIUM, 2200, 10.0F, 5.5F, 18, L6, 3, 8, 6, 3, 3.5F, 0.1F, 45, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BRONZE, 300, 6.0F, 2.5F, 12, L1, 2, 5, 4, 2, 0F, 0F, 14, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BRASS, 220, 6.5F, 1.5F, 16, L1, 2, 5, 4, 1, 0F, 0F, 12, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ELECTRUM, 120, 10.0F, 1.0F, 24, L2, 2, 4, 3, 1, 0F, 0F, 9, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.STEEL, 600, 7.0F, 3.5F, 12, L3, 3, 7, 6, 2, 1F, 0F, 25, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.NICKEL_STEEL, 900, 7.5F, 4.0F, 12, L3, 3, 7, 6, 3, 1.5F, 0F, 30, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.TUNGSTEN_CARBIDE, 2000, 9.5F, 5.5F, 10, L5, 3, 8, 6, 3, 3.5F, 0.1F, 45, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.AURORITE, 2100, 11.0F, 6.0F, 22, L6, 3, 8, 6, 3, 4F, 0.1F, 50, 0F, 0F, 0, 1F, 0F, 0F);
        // Ores of other biomes and stainless steel. Mithril: light armor. Adamantite: the toughest before netherite.
        add(context, Metal.CHROMIUM, 320, 6.5F, 2.0F, 10, L2, 2, 6, 5, 2, 0.5F, 0F, 16, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BISMUTH, 120, 5.0F, 0.5F, 18, L1, 1, 4, 3, 1, 0F, 0F, 9, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ORICHALCUM, 700, 7.5F, 3.0F, 20, L4, 3, 7, 6, 3, 1.5F, 0F, 28, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.MITHRIL, 800, 9.0F, 3.0F, 22, L4, 3, 7, 6, 3, 2.0F, 0F, 30, 0.03F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ADAMANTITE, 1800, 8.5F, 4.5F, 12, L5, 3, 8, 6, 3, 3.0F, 0.1F, 40, -0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.LUMINIUM, 650, 8.0F, 3.0F, 18, L4, 3, 7, 5, 2, 1.0F, 0F, 26, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.STAINLESS_STEEL, 700, 7.0F, 3.0F, 12, L3, 3, 7, 6, 2, 1.0F, 0F, 27, 0F, 0F, 0, 1F, 0F, 0F);
        // Damascus steel (steel folded with nickel on the anvil): a sharpened edge lasts twice as long.
        add(context, Metal.DAMASCUS_STEEL, 1100, 8.0F, 4.0F, 14, L3, 3, 7, 6, 3, 1.5F, 0F, 32, 0F, 0F, 0, 1F, 0F, 0F);
        // Nether metals: between adamantite and the legendary metals, each one a step above the one before (powers in LegendaryPowers / Signatures).
        add(context, Metal.CINDRITE, 1850, 8.7F, 4.6F, 13, L5, 3, 8, 6, 3, 3.1F, 0.1F, 41, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BASALTIUM, 1900, 8.8F, 4.75F, 14, L5, 3, 8, 6, 3, 3.2F, 0.15F, 41, -0.01F, 0F, 0, 1F, 0F, 0.2F);
        add(context, Metal.MAGMARITE, 1960, 9.0F, 4.9F, 14, L5, 3, 8, 6, 3, 3.3F, 0.1F, 42, 0F, 0F, 4, 1F, 0F, 0F);
        add(context, Metal.CRIMSONITE, 2010, 9.1F, 5.0F, 15, L6, 3, 8, 7, 3, 3.35F, 0.1F, 43, 0F, 0F, 0, 1F, 0.05F, 0F);
        add(context, Metal.WARPITE, 2060, 9.2F, 5.15F, 16, L6, 3, 8, 7, 3, 3.45F, 0.1F, 43, 0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.LAMENTITE, 2120, 9.4F, 5.3F, 17, L6, 3, 8, 7, 3, 3.55F, 0.1F, 44, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.PYROLITE, 2170, 9.5F, 5.45F, 17, L6, 4, 8, 7, 3, 3.6F, 0.1F, 45, 0F, 0F, 5, 1F, 0F, 0F);
        add(context, Metal.NECROSITE, 2220, 9.6F, 5.6F, 18, L6, 4, 8, 7, 3, 3.7F, 0.1F, 45, 0F, 0F, 0, 1F, 0.03F, 0F);
        add(context, Metal.SPECTRITE, 2280, 9.8F, 5.75F, 19, L6, 4, 9, 7, 3, 3.8F, 0.05F, 46, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.TARTARITE, 2350, 9.9F, 5.9F, 20, L6, 4, 9, 7, 3, 3.9F, 0.15F, 47, 0F, 0F, 0, 1F, 0F, 0F);
        // End metals: above the Nether metals, below the legendary metals. From nebulite (4) on, the pickaxe mines the End ores 5 to 8.
        add(context, Metal.PURPURITE, 2370, 10.0F, 6.0F, 20, L6, 4, 9, 7, 3, 3.9F, 0.1F, 47, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.CHORUSITE, 2390, 10.1F, 6.05F, 21, L6, 4, 9, 7, 3, 3.9F, 0.1F, 48, 0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.LEVITITE, 2410, 10.2F, 6.1F, 21, L6, 4, 9, 7, 3, 3.9F, 0.05F, 48, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.NEBULITE, 2430, 10.2F, 6.15F, 22, L7, 4, 9, 7, 3, 3.95F, 0.1F, 48, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.GRAVITITE, 2450, 10.0F, 6.25F, 21, L7, 4, 9, 7, 4, 3.95F, 0.25F, 49, -0.01F, 0F, 0, 1F, 0F, 0.3F);
        add(context, Metal.STELLARITE, 2470, 10.4F, 6.3F, 23, L7, 4, 9, 7, 4, 3.95F, 0.1F, 49, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.CHRONITE, 2490, 10.6F, 6.4F, 23, L7, 4, 9, 7, 4, 4.0F, 0.1F, 50, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.DRACONITE, 2520, 10.5F, 6.5F, 24, L7, 4, 9, 7, 4, 4.0F, 0.15F, 51, 0F, 0F, 3, 1F, 0F, 0F);
        // Legendary metals: the strongest (their powers are in ForgedEvents / LegendaryPowers).
        add(context, Metal.IGNITE, 2640, 10.0F, 6.6F, 20, L7, 4, 9, 7, 4, 4.0F, 0.1F, 53, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.GLACITE, 2640, 10.0F, 6.6F, 20, L7, 4, 9, 7, 4, 4.0F, 0.1F, 53, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.UMBRITE, 2530, 10.5F, 6.6F, 22, L7, 4, 9, 7, 4, 4.0F, 0.1F, 51, 0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.SOLARITE, 2530, 10.5F, 6.6F, 22, L7, 4, 9, 7, 4, 4.0F, 0.1F, 51, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.FULGURITE, 2420, 11.0F, 6.6F, 20, L7, 4, 9, 7, 4, 4.0F, 0.1F, 50, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ABYSSITE, 2750, 10.0F, 6.6F, 20, L7, 4, 9, 7, 4, 4.0F, 0.15F, 55, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.RESOLVITE, 3080, 10.5F, 7.15F, 24, L7, 4, 9, 7, 4, 4.0F, 0.15F, 61, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.COURAGITE, 2860, 10.5F, 7.15F, 22, L7, 4, 9, 7, 4, 4.0F, 0.2F, 57, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.FURORITE, 2640, 11.0F, 7.7F, 18, L7, 4, 9, 7, 4, 4.0F, 0.1F, 53, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ESPERITE, 3080, 10.5F, 6.6F, 26, L7, 4, 9, 7, 4, 4.0F, 0.1F, 61, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.VAPORITE, 2860, 10.5F, 7.15F, 22, L7, 4, 9, 7, 4, 4.0F, 0.1F, 55, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ECLIPSITE, 2860, 11.0F, 7.15F, 24, L7, 4, 9, 7, 4, 4.0F, 0.1F, 55, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.TEMPESTITE, 2750, 11.5F, 7.15F, 22, L7, 4, 9, 7, 4, 4.0F, 0.1F, 55, 0F, 0F, 0, 1F, 0F, 0F);
        // Fusions: about 30% above the best legendary metals (damage counted with the base 3 of every weapon).
        add(context, Metal.ASTRAL_CRYSTAL, 3600, 13.0F, 9.5F, 32, L7, 5, 12, 9, 5, 5.2F, 0.15F, 72, 0.05F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ANIMIC_CRYSTAL, 3700, 13.0F, 10.0F, 30, L7, 5, 12, 9, 5, 5.2F, 0.15F, 72, 0.03F, 0.1F, 0, 1.5F, 0.08F, 0F);
        add(context, Metal.PRISMATIC_CRYSTAL, 3600, 13.0F, 9.5F, 32, L7, 5, 12, 9, 5, 5.2F, 0.2F, 74, 0.03F, 0F, 6, 1F, 0F, 0F);
        add(context, Metal.ASCENDITE, 3800, 13.5F, 9.5F, 34, L7, 5, 12, 10, 5, 5.5F, 0.2F, 76, 0.02F, 0.1F, 0, 1.5F, 0F, 0F);
        add(context, Metal.VALORITE, 3700, 14.0F, 10.5F, 28, L7, 5, 12, 9, 5, 5.2F, 0.25F, 72, 0.03F, 0F, 0, 1F, 0.05F, 0.2F);
        add(context, Metal.CATACLYSMITE, 3600, 14.5F, 10.0F, 30, L7, 5, 12, 9, 5, 5.0F, 0.15F, 70, 0.04F, 0F, 0, 1F, 0F, 0.1F);
        add(context, Metal.INFERNITE, 3600, 13.5F, 10.5F, 30, L7, 5, 12, 9, 5, 5.2F, 0.15F, 70, 0.02F, 0F, 6, 1F, 0F, 0F);
        // Gems: lighter than metal (a little speed), sharp but more brittle. Fantasy crystals: like the legendary metals.
        add(context, Metal.JADE, 400, 6.5F, 2.5F, 18, L2, 2, 6, 5, 2, 0.5F, 0F, 18, 0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.RUBY, 700, 7.5F, 3.5F, 16, L3, 3, 7, 5, 2, 1.0F, 0F, 24, 0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.SAPPHIRE, 700, 7.5F, 3.0F, 18, L3, 3, 7, 6, 2, 1.0F, 0F, 26, 0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.TOPAZ, 600, 8.0F, 3.0F, 16, L3, 2, 6, 5, 2, 0.5F, 0F, 22, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.EMERALD, 900, 8.0F, 3.5F, 24, L4, 3, 7, 6, 3, 1.5F, 0F, 28, 0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.AMETHYST, 350, 7.0F, 2.5F, 22, L2, 2, 5, 4, 2, 0.5F, 0F, 16, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.QUARTZ, 300, 7.0F, 3.0F, 14, L2, 2, 5, 4, 1, 0F, 0F, 14, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ETHEREAL_CRYSTAL, 2420, 10.5F, 6.6F, 26, L7, 4, 9, 7, 4, 4.0F, 0.05F, 51, 0.03F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BLOOD_CRYSTAL, 2530, 11.0F, 7.15F, 20, L7, 4, 9, 7, 4, 4.0F, 0.1F, 51, 0.02F, 0F, 0, 1F, 0.05F, 0F);
        add(context, Metal.VOID_CRYSTAL, 2530, 10.5F, 7.15F, 22, L7, 4, 9, 7, 4, 4.0F, 0.1F, 53, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.SOLAR_CRYSTAL, 2530, 10.5F, 6.6F, 24, L7, 4, 9, 7, 4, 4.0F, 0.1F, 51, 0.02F, 0F, 4, 1F, 0F, 0F);
        add(context, Metal.GLACIAL_CRYSTAL, 2640, 10.0F, 6.6F, 22, L7, 4, 9, 7, 4, 4.0F, 0.15F, 55, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.SPIRIT_CRYSTAL, 2640, 10.5F, 6.6F, 26, L7, 4, 9, 7, 4, 4.0F, 0.1F, 57, 0.02F, 0.1F, 0, 1.5F, 0F, 0F);
    }

    private static void add(BootstrapContext<MetalStats> context, Metal metal, int durability, float speed, float attack, int enchant,
                            TagKey<Block> incorrect, int helmet, int chest, int legs, int boots, float toughness, float knockback,
                            int armorDurability, float movement, float undeadProtection, int fire, float undeadMultiplier,
                            float lifesteal, float knockbackBonus) {
        context.register(ModRegistries.statsKey(metal), new MetalStats(tamed(durability, IRON_DURABILITY), speed, attack, enchant, incorrect,
                List.of(helmet, chest, legs, boots), toughness, knockback, tamed(armorDurability, IRON_ARMOR_DURABILITY), movement, undeadProtection,
                fire, undeadMultiplier, lifesteal, knockbackBonus));
    }

    /** Iron and below stay as they are; above iron, only {@link #ABOVE_IRON} of what a metal has over iron counts. */
    private static int tamed(int value, int iron) {
        return value <= iron ? value : iron + Math.round((value - iron) * ABOVE_IRON);
    }

    private ModMetalStats() {}
}
