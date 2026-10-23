package com.metallurgia.datagen;

import java.util.List;

import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalStats;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Default forged-item stats per metal (data/metallurgia/metallurgia/metal_stats/*.json).
 * Iron matches vanilla iron tools and armor at Common quality. Rarer metals hit harder (up to +6.5 for aurorite).
 * Edit the JSON (or a datapack) to rebalance.
 */
public final class ModMetalStats {
    private static final TagKey<Block> STONE = BlockTags.INCORRECT_FOR_STONE_TOOL;
    private static final TagKey<Block> GOLD = BlockTags.INCORRECT_FOR_GOLD_TOOL;
    private static final TagKey<Block> COPPER = BlockTags.INCORRECT_FOR_COPPER_TOOL;
    private static final TagKey<Block> IRON = BlockTags.INCORRECT_FOR_IRON_TOOL;
    private static final TagKey<Block> DIAMOND = BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
    private static final TagKey<Block> NETHERITE = BlockTags.INCORRECT_FOR_NETHERITE_TOOL;

    public static void bootstrap(BootstrapContext<MetalStats> context) {
        //   metal                durab speed atk  ench tier       armor h c l b    tough kb    armorDur speed   undead fire undeadX steal kbBonus
        add(context, Metal.TIN, 150, 4.5F, 0.5F, 12, STONE, 1, 4, 3, 1, 0F, 0F, 9, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.LEAD, 180, 3.5F, 1.5F, 6, STONE, 2, 5, 4, 2, 0F, 0.125F, 12, -0.025F, 0F, 0, 1F, 0F, 0.5F);
        add(context, Metal.ZINC, 160, 4.5F, 0.5F, 10, STONE, 1, 4, 3, 1, 0F, 0F, 10, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.SILVER, 200, 6.0F, 1.0F, 20, IRON, 2, 5, 4, 1, 0F, 0F, 12, 0F, 0.05F, 0, 2F, 0F, 0F);
        add(context, Metal.GOLD, 32, 12.0F, 0.0F, 22, GOLD, 2, 5, 3, 1, 0F, 0F, 7, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.COPPER, 190, 5.0F, 1.0F, 13, COPPER, 2, 4, 3, 1, 0F, 0F, 11, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.NICKEL, 280, 6.0F, 2.0F, 12, IRON, 2, 6, 5, 2, 0F, 0F, 15, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.COBALT, 450, 9.0F, 2.5F, 12, DIAMOND, 2, 6, 5, 2, 1F, 0F, 20, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.IRON, 250, 6.0F, 2.0F, 14, IRON, 2, 6, 5, 2, 0F, 0F, 15, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.TITANIUM, 900, 7.5F, 3.0F, 14, DIAMOND, 3, 7, 6, 3, 2F, 0F, 30, 0.02F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.PLATINUM, 600, 7.0F, 3.0F, 25, DIAMOND, 3, 7, 5, 2, 1F, 0F, 25, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BRASANIUM, 1300, 8.5F, 4.5F, 12, NETHERITE, 3, 8, 6, 3, 2.5F, 0.05F, 35, 0F, 0F, 4, 1F, 0F, 0F);
        add(context, Metal.UMBRALIUM, 1500, 8.5F, 4.5F, 15, NETHERITE, 3, 8, 6, 3, 2.5F, 0.05F, 35, 0F, 0F, 0, 1F, 0.1F, 0F);
        add(context, Metal.TUNGSTEN, 2500, 8.0F, 5.0F, 8, NETHERITE, 3, 8, 6, 3, 3F, 0.1F, 40, -0.01F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ASTRALIUM, 2200, 10.0F, 5.5F, 18, NETHERITE, 3, 8, 6, 3, 3.5F, 0.1F, 45, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BRONZE, 300, 6.0F, 2.5F, 12, IRON, 2, 5, 4, 2, 0F, 0F, 14, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.BRASS, 220, 6.5F, 1.5F, 16, IRON, 2, 5, 4, 1, 0F, 0F, 12, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.ELECTRUM, 120, 10.0F, 1.0F, 24, STONE, 2, 4, 3, 1, 0F, 0F, 9, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.STEEL, 600, 7.0F, 3.5F, 12, DIAMOND, 3, 7, 6, 2, 1F, 0F, 25, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.NICKEL_STEEL, 900, 7.5F, 4.0F, 12, DIAMOND, 3, 7, 6, 3, 1.5F, 0F, 30, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.TUNGSTEN_CARBIDE, 3000, 9.5F, 5.5F, 10, NETHERITE, 3, 8, 6, 3, 3.5F, 0.1F, 45, 0F, 0F, 0, 1F, 0F, 0F);
        add(context, Metal.AURORITE, 2600, 11.0F, 6.5F, 22, NETHERITE, 3, 8, 6, 3, 4F, 0.1F, 50, 0F, 0F, 0, 1F, 0F, 0F);
    }

    private static void add(BootstrapContext<MetalStats> context, Metal metal, int durability, float speed, float attack, int enchant,
                            TagKey<Block> incorrect, int helmet, int chest, int legs, int boots, float toughness, float knockback,
                            int armorDurability, float movement, float undeadProtection, int fire, float undeadMultiplier,
                            float lifesteal, float knockbackBonus) {
        context.register(ModRegistries.statsKey(metal), new MetalStats(durability, speed, attack, enchant, incorrect,
                List.of(helmet, chest, legs, boots), toughness, knockback, armorDurability, movement, undeadProtection,
                fire, undeadMultiplier, lifesteal, knockbackBonus));
    }

    private ModMetalStats() {}
}
