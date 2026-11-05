package com.metallurgia.metal;

import com.metallurgia.Metallurgia;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Pickaxe levels, from 1 to 7. A block that needs level N is only mined (with drops) by a pickaxe
 * of level N or higher. Vanilla pickaxes fit in: stone/copper = 1, iron = 2, diamond = 3, netherite = 5.
 * <pre>
 *  level  pickaxes                                           ores that need it
 *    1    stone, copper, tin, zinc, lead, bismuth, bronze     tin, zinc, lead, bismuth
 *    2    iron, silver, nickel, chromium, electrum            silver, nickel, chromium
 *    3    steel, nickel steel, stainless steel, diamond       cobalt, titanium, platinum, orichalcum, mithril, luminium
 *    4    cobalt, titanium, platinum, orichalcum, mithril...  adamantite, brasanium, umbralium, tungsten
 *    5    adamantite, brasanium, umbralium, tungsten, netherite  astralium
 *    6    astralium, aurorite                                 the legendary ores
 *    7    legendary metals, fantasy crystals, fusions         the fantasy crystals
 * </pre>
 * Two block tags per level: needs (put on the ore) and incorrect_for (put on the pickaxe's Tool
 * component: what it cannot mine). Levels 1 and 2 reuse the vanilla tags.
 */
public enum MiningTier {
    STONE(1, BlockTags.NEEDS_STONE_TOOL, BlockTags.INCORRECT_FOR_STONE_TOOL),
    IRON(2, BlockTags.NEEDS_IRON_TOOL, BlockTags.INCORRECT_FOR_IRON_TOOL),
    STEEL(3, mod("needs_tier_3"), mod("incorrect_for_tier_3")),
    COBALT(4, mod("needs_tier_4"), mod("incorrect_for_tier_4")),
    ADAMANTITE(5, mod("needs_tier_5"), mod("incorrect_for_tier_5")),
    ASTRAL(6, mod("needs_tier_6"), mod("incorrect_for_tier_6")),
    LEGENDARY(7, mod("needs_tier_7"), mod("incorrect_for_tier_7"));

    // Ore hardness by level (vanilla iron ore is 3 / 4.5, ancient debris 30): in stone or netherrack, and in deepslate or end stone.
    private static final float[] HARDNESS = {3.0F, 3.5F, 4.5F, 6.0F, 10.0F, 20.0F, 25.0F};
    private static final float[] DEEP_HARDNESS = {4.5F, 5.0F, 6.0F, 8.0F, 10.0F, 20.0F, 25.0F};

    private final int level;
    private final TagKey<Block> needs;
    private final TagKey<Block> incorrect;

    MiningTier(int level, TagKey<Block> needs, TagKey<Block> incorrect) {
        this.level = level;
        this.needs = needs;
        this.incorrect = incorrect;
    }

    public int level() {
        return level;
    }

    /** Put on blocks: they need a pickaxe of this level or higher. */
    public TagKey<Block> tag() {
        return needs;
    }

    /** Put on pickaxes of this level: the blocks they cannot mine. */
    public TagKey<Block> incorrect() {
        return incorrect;
    }

    /** How hard an ore of this level is to break: deep = in deepslate or end stone. */
    public float oreHardness(boolean deep) {
        return (deep ? DEEP_HARDNESS : HARDNESS)[level - 1];
    }

    /** From level 5 on, ores resist explosions like ancient debris (creepers, TNT and fire arrows do not destroy them). */
    public boolean blastProof() {
        return level >= 5;
    }

    /** Experience from mining a metal ore of this level (gem ores give 3-7, like diamond). */
    public net.minecraft.util.valueproviders.IntProvider oreExperience() {
        return switch (level) {
            case 1 -> net.minecraft.util.valueproviders.ConstantInt.of(0);
            case 2 -> net.minecraft.util.valueproviders.UniformInt.of(0, 1);
            case 3 -> net.minecraft.util.valueproviders.UniformInt.of(1, 2);
            case 4 -> net.minecraft.util.valueproviders.UniformInt.of(1, 3);
            case 5 -> net.minecraft.util.valueproviders.UniformInt.of(2, 4);
            default -> net.minecraft.util.valueproviders.UniformInt.of(3, 7);
        };
    }

    public static MiningTier ofLevel(int level) {
        for (MiningTier tier : values()) if (tier.level == level) return tier;
        throw new IllegalArgumentException("No mining tier " + level);
    }

    private static TagKey<Block> mod(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Metallurgia.MODID, name));
    }
}
