package com.metallurgia.metal;

import com.metallurgia.Metallurgia;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Pickaxe levels, from 1 to 6. A block that needs level N is only mined (with drops) by a pickaxe
 * of level N or higher. Vanilla pickaxes fit in: stone/copper = 1, iron = 2, diamond = 3, netherite = 5.
 * <pre>
 *  level  pickaxes                                           ores that need it
 *    1    stone, copper, tin, zinc, lead, bismuth, bronze     tin, zinc, lead, bismuth
 *    2    iron, silver, nickel, chromium, electrum            silver, nickel, chromium
 *    3    steel, nickel steel, stainless steel, diamond       cobalt, titanium, platinum, orichalcum, mithril, luminium
 *    4    cobalt, titanium, platinum, orichalcum, mithril...  adamantite, brasanium, umbralium, tungsten
 *    5    adamantite, brasanium, umbralium, tungsten, netherite  astralium
 *    6    astralium, aurorite                                 -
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
    ASTRAL(6, mod("needs_tier_6"), mod("incorrect_for_tier_6"));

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

    public static MiningTier ofLevel(int level) {
        for (MiningTier tier : values()) if (tier.level == level) return tier;
        throw new IllegalArgumentException("No mining tier " + level);
    }

    private static TagKey<Block> mod(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Metallurgia.MODID, name));
    }
}
