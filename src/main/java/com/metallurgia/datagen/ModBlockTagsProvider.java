package com.metallurgia.datagen;

import java.util.concurrent.CompletableFuture;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.registries.Registries;
import com.metallurgia.metal.MiningTier;
import java.util.List;
import net.minecraft.world.level.block.Block;
import com.metallurgia.platform.DeferredBlock;

/**
 * Block tags are lists of blocks that Minecraft checks for game rules.
 * - minecraft:mineable/pickaxe: the pickaxe breaks it fast;
 * - minecraft:needs_stone_tool / needs_iron_tool / needs_diamond_tool and
 *   neoforge:needs_netherite_tool: the minimum pickaxe that gets drops.
 * Ore, raw block and metal block of a metal all require the same pickaxe.
 */
public class ModBlockTagsProvider extends FabricTagsProvider<Block> {
    public ModBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.BLOCK, lookupProvider);
    }

    /**
     * The pickaxe levels (see MiningTier): a pickaxe of level N cannot mine blocks that need N+1 or more.
     * Vanilla pickaxes: wood/gold/stone/copper/iron stop before level 3, diamond before 4, netherite before 6.
     */
    private void miningTiers() {
        MiningTier[] tiers = MiningTier.values();
        for (MiningTier tier : tiers) {
            if (tier.level() <= 2) continue; // levels 1 and 2: vanilla tags
            var incorrect = builder(tier.incorrect());
            if (tier.level() == 3) incorrect.addTag(BlockTags.INCORRECT_FOR_DIAMOND_TOOL);
            if (tier.level() == 5) incorrect.addTag(BlockTags.INCORRECT_FOR_NETHERITE_TOOL); // (level 6: netherite cannot mine level 6 ores, level 6 pickaxes can)
            for (MiningTier above : tiers) {
                if (above.level() > tier.level() && above.level() >= 3) incorrect.addTag(above.tag());
            }
            builder(tier.tag()); // make sure the "needs" tag exists even when empty
        }
        for (MiningTier above : tiers) {
            if (above.level() < 3) continue;
            for (var vanilla : List.of(BlockTags.INCORRECT_FOR_WOODEN_TOOL, BlockTags.INCORRECT_FOR_GOLD_TOOL, BlockTags.INCORRECT_FOR_STONE_TOOL,
                    BlockTags.INCORRECT_FOR_COPPER_TOOL, BlockTags.INCORRECT_FOR_IRON_TOOL)) {
                builder(vanilla).addTag(above.tag());
            }
            if (above.level() >= 4) builder(BlockTags.INCORRECT_FOR_DIAMOND_TOOL).addTag(above.tag());
            if (above.level() >= 6) builder(BlockTags.INCORRECT_FOR_NETHERITE_TOOL).addTag(above.tag());
        }
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (Metal metal : Metal.oreMetals()) {
            var tierTag = builder(metal.tier().tag());
            var pickaxe = builder(BlockTags.MINEABLE_WITH_PICKAXE);
            for (DeferredBlock<?> block : ModBlocks.ORES.get(metal).values()) {
                tierTag.add(block.key());
                pickaxe.add(block.key());
            }
            for (DeferredBlock<?> block : new DeferredBlock<?>[]{ModBlocks.RAW_BLOCKS.get(metal), ModBlocks.STORAGE_BLOCKS.get(metal)}) {
                tierTag.add(block.key());
                pickaxe.add(block.key());
            }
        }
        for (Metal gem : Metal.gemOres()) {
            for (DeferredBlock<?> block : ModBlocks.ORES.get(gem).values()) {
                builder(gem.tier().tag()).add(block.key());
                builder(BlockTags.MINEABLE_WITH_PICKAXE).add(block.key());
            }
        }
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.LAPIDARY_TABLE.key(), ModBlocks.MECHANICAL_HAMMER.key());
        // Alloy blocks: any pickaxe from stone up.
        for (Metal metal : Metal.alloys()) {
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.STORAGE_BLOCKS.get(metal).key());
            builder(BlockTags.NEEDS_STONE_TOOL).add(ModBlocks.STORAGE_BLOCKS.get(metal).key());
        }
        builder(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.SHAPING_TABLE.key());
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.FURNACE_BRICKS.key(), ModBlocks.CHIMNEY.key(), ModBlocks.CRUSHER.key(), ModBlocks.SLAG_BRICKS.key(), ModBlocks.DRAWPLATE.key(), ModBlocks.CRACKED_FURNACE_BRICKS.key(),
                ModBlocks.FURNACE_CONTROLLER.key(), ModBlocks.FIREBOX.key(), ModBlocks.FAUCET.key(), ModBlocks.MECHANICAL_BELLOWS.key(), ModBlocks.BLOWER.key(), ModBlocks.HEATING_SLAB.key(),
                ModBlocks.CRACKED_BRICKS.key(), ModBlocks.REFRACTORY_BRICKS.key(), ModBlocks.CRACKED_REFRACTORY_BRICKS.key(),
                ModBlocks.NETHER_BASALT_BRICKS.key(), ModBlocks.CRACKED_NETHER_BASALT_BRICKS.key(),
                ModBlocks.ASTRAL_BRICKS.key(), ModBlocks.CRACKED_ASTRAL_BRICKS.key());
        builder(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.BELLOWS.key(), ModBlocks.SMITHING_BENCH.key());
        ModBlocks.KINETIC.values().forEach(block -> builder(BlockTags.MINEABLE_WITH_AXE).add(block.key()));
        builder(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.ARCHERY_BENCH.key());
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.FORGING_ANVIL.key(), ModBlocks.METALWORKING_TABLE.key());
        // Decorative metalwork: pickaxe; gates also join the fence gate tag (fences connect to them).
        com.metallurgia.registry.ModDecor.BLOCKS.forEach((kind, map) -> map.values().forEach(block -> {
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(block.key());
            if (kind == com.metallurgia.registry.ModDecor.Kind.GATE) builder(BlockTags.FENCE_GATES).add(block.key());
        }));
        // Display blocks: wooden ones with an axe, the case and the pedestal with a pickaxe.
        com.metallurgia.registry.ModDisplay.BLOCKS.forEach((name, block) -> builder(com.metallurgia.registry.ModDisplay.MATERIALS.containsKey(name) ? BlockTags.MINEABLE_WITH_AXE : BlockTags.MINEABLE_WITH_PICKAXE).add(block.key()));
        miningTiers();
    }
}
