package com.metallurgia.metal;

import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * The rock an ore block is embedded in. It defines the block id prefix (e.g. "deepslate_" + "tin_ore"), the
 * name, the texture under the ore and the block's sound; the hardness grows with the pickaxe level the ore needs
 * ({@link MiningTier#oreHardness}), deepslate and end stone a bit harder.
 */
public enum OreBase {
    STONE("", "", "", "stone"),
    DEEPSLATE("deepslate_", " de Ardosiabissal", "Deepslate ", "deepslate"),
    NETHERRACK("nether_", " do Nether", "Nether ", "netherrack"),
    END_STONE("end_", " do End", "End ", "end_stone"),
    BASALT("basalt_", " em Basalto", "Basalt ", "basalt_side"),
    BLACKSTONE("blackstone_", " em Pedra-negra", "Blackstone ", "blackstone");

    private final String prefix;
    private final String portugueseSuffix;
    private final String englishPrefix;
    private final String rockTexture;

    OreBase(String prefix, String portugueseSuffix, String englishPrefix, String rockTexture) {
        this.prefix = prefix;
        this.portugueseSuffix = portugueseSuffix;
        this.englishPrefix = englishPrefix;
        this.rockTexture = rockTexture;
    }

    /** "Minério de Estanho" + this, e.g. " de Ardosiabissal". */
    public String portugueseSuffix() {
        return portugueseSuffix;
    }

    /** This + "Tin Ore", e.g. "Deepslate ". */
    public String englishPrefix() {
        return englishPrefix;
    }

    /** The vanilla block texture under the ore, e.g. "minecraft:block/deepslate". */
    public String rockTexture() {
        return "minecraft:block/" + rockTexture;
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
            case DEEPSLATE -> p.mapColor(MapColor.DEEPSLATE).sound(BlockSoundSets.DEEPSLATE);
            case NETHERRACK -> p.mapColor(MapColor.NETHER).sound(BlockSoundSets.NETHER_ORE);
            case END_STONE -> p.mapColor(MapColor.SAND);
            case BASALT -> p.mapColor(MapColor.COLOR_BLACK).sound(BlockSoundSets.BASALT);
            case BLACKSTONE -> p.mapColor(MapColor.COLOR_BLACK).sound(BlockSoundSets.GILDED_BLACKSTONE);
        };
    }
}
