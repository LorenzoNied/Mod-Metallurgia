package com.metallurgia.metal;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;

/**
 * Minimum pickaxe needed to mine a block and get its drops.
 * Each tier points to the block tag that Minecraft (or NeoForge, for netherite)
 * uses to enforce the requirement.
 */
public enum MiningTier {
    STONE(BlockTags.NEEDS_STONE_TOOL),
    IRON(BlockTags.NEEDS_IRON_TOOL),
    DIAMOND(BlockTags.NEEDS_DIAMOND_TOOL),
    NETHERITE(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "needs_netherite_tool")));

    private final TagKey<Block> tag;

    MiningTier(TagKey<Block> tag) {
        this.tag = tag;
    }

    public TagKey<Block> tag() {
        return tag;
    }
}
