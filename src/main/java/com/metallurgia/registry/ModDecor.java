package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.display.TapestryBlock;
import com.metallurgia.metal.Metal;
import com.metallurgia.platform.DeferredBlock;
import com.metallurgia.platform.DeferredItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

/**
 * Decorative metalwork: bars, chain, lantern and gate in every mod metal (the 18 ore metals and the
 * alloys). They work like the vanilla blocks; each is assembled on the Smithing Bench from a cast
 * piece of its metal (molds "bars", "chain_link", "lantern_frame", "gate").
 */
public final class ModDecor {
    public enum Kind {
        BARS("bars", "bars", 1, 8, "Grade de %s", "%s Bars"),
        CHAIN("chain", "chain_link", 1, 2, "Corrente de %s", "%s Chain"),
        LANTERN("lantern", "lantern_frame", 1, 1, "Lanterna de %s", "%s Lantern"),
        GATE("gate", "gate", 1, 1, "Portão de %s", "%s Gate");

        public final String id, shape, portuguese, english;
        public final int pieces, count;

        Kind(String id, String shape, int pieces, int count, String portuguese, String english) {
            this.id = id;
            this.shape = shape;
            this.pieces = pieces;
            this.count = count;
            this.portuguese = portuguese;
            this.english = english;
        }

        /** Registry name: "cobalt_bars", "bronze_lantern"... */
        public String blockId(Metal metal) {
            return metal.id() + "_" + id;
        }
    }

    public static final Map<Kind, Map<Metal, DeferredBlock<Block>>> BLOCKS = new EnumMap<>(Kind.class);
    public static final Map<Kind, Map<Metal, DeferredItem<BlockItem>>> ITEMS = new EnumMap<>(Kind.class);

    /** Wall banners (tapestries) with each metal's emblem, in its color. */
    public static final Map<Metal, DeferredBlock<TapestryBlock>> TAPESTRIES = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredItem<BlockItem>> TAPESTRY_ITEMS = new EnumMap<>(Metal.class);

    /** Called from ModBlocks / ModItems static init, so they are registered with the other blocks and items. */
    static void registerBlocks() {
        for (Kind kind : Kind.values()) {
            Map<Metal, DeferredBlock<Block>> blocks = new EnumMap<>(Metal.class);
            for (Metal metal : Metal.ingotMetals()) {
                blocks.put(metal, ModBlocks.BLOCKS.registerBlock(kind.blockId(metal), properties -> create(kind, properties),
                        () -> properties(kind, metal)));
            }
            BLOCKS.put(kind, blocks);
        }
    }

    static void registerTapestries() {
        for (Metal metal : Metal.ingotMetals()) {
            TAPESTRIES.put(metal, ModBlocks.BLOCKS.registerBlock(metal.id() + "_tapestry", TapestryBlock::new,
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.8F).sound(BlockSoundSets.WOOL).noOcclusion().ignitedByLava()));
        }
    }

    static void registerItems() {
        for (Kind kind : Kind.values()) {
            Map<Metal, DeferredItem<BlockItem>> items = new EnumMap<>(Metal.class);
            BLOCKS.get(kind).forEach((metal, block) -> items.put(metal, ModItems.ITEMS.registerSimpleBlockItem(block)));
            ITEMS.put(kind, items);
        }
        TAPESTRIES.forEach((metal, block) -> TAPESTRY_ITEMS.put(metal, ModItems.ITEMS.registerSimpleBlockItem(block)));
    }

    private static Block create(Kind kind, BlockBehaviour.Properties properties) {
        return switch (kind) {
            case BARS -> new IronBarsBlock(properties);
            case CHAIN -> new ChainBlock(properties);
            case LANTERN -> new LanternBlock(properties);
            case GATE -> new FenceGateBlock(WoodType.OAK, properties);
        };
    }

    private static BlockBehaviour.Properties properties(Kind kind, Metal metal) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F);
        return switch (kind) {
            case BARS -> p.sound(BlockSoundSets.IRON).noOcclusion();
            case CHAIN -> p.forceSolidOn().sound(BlockSoundSets.CHAIN).noOcclusion();
            case LANTERN -> p.forceSolidOn().strength(3.5F).sound(BlockSoundSets.LANTERN).lightLevel(state -> 15).noOcclusion();
            case GATE -> p.forceSolidOn().sound(BlockSoundSets.IRON);
        };
    }

    private ModDecor() {}
}
