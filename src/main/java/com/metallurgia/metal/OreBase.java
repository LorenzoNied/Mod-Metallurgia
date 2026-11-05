package com.metallurgia.metal;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * The rock an ore block is embedded in. It defines the block id prefix
 * (e.g. "deepslate_" + "tin_ore") and the block's sound; the hardness grows with the pickaxe level
 * the ore needs ({@link MiningTier#oreHardness}), deepslate and end stone a bit harder.
 */
public enum OreBase {
    STONE(""),
    DEEPSLATE("deepslate_"),
    NETHERRACK("nether_"),
    END_STONE("end_");

    private final String prefix;

    OreBase(String prefix) {
        this.prefix = prefix;
    }

    public String oreId(Metal metal) {
        return prefix + metal.id() + "_ore";
    }

    public BlockBehaviour.Properties properties(MiningTier tier) {
        float hardness = tier.oreHardness(this == DEEPSLATE || this == END_STONE);
        float blast = tier.blastProof() ? 1200.0F : this == END_STONE ? 9.0F : 3.0F;
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(hardness, blast);
        return switch (this) {
            case STONE -> p.mapColor(MapColor.STONE);
            case DEEPSLATE -> p.mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE);
            case NETHERRACK -> p.mapColor(MapColor.NETHER).sound(SoundType.NETHER_ORE);
            case END_STONE -> p.mapColor(MapColor.SAND);
        };
    }
}
