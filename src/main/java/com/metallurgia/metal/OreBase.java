package com.metallurgia.metal;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * The rock an ore block is embedded in. It defines the block id prefix
 * (e.g. "deepslate_" + "tin_ore") and the block's hardness and sound,
 * copied from the matching vanilla ores.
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

    public BlockBehaviour.Properties properties() {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops();
        return switch (this) {
            case STONE -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F);
            case DEEPSLATE -> p.mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE);
            case NETHERRACK -> p.mapColor(MapColor.NETHER).strength(3.0F, 3.0F).sound(SoundType.NETHER_ORE);
            case END_STONE -> p.mapColor(MapColor.SAND).strength(4.5F, 9.0F);
        };
    }
}
