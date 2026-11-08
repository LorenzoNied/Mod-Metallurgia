package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastingMoldBlock;
import com.metallurgia.crafting.MetalworkingTableBlock;
import com.metallurgia.forging.ForgingAnvilBlock;
import com.metallurgia.furnace.BellowsBlock;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import com.metallurgia.mold.ShapingTableBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import com.metallurgia.platform.DeferredBlock;
import com.metallurgia.platform.DeferredRegister;

/**
 * All blocks of the mod. A DeferredRegister collects the blocks here and hands them
 * to Minecraft at the right moment of game loading.
 *
 * For each of the 12 new metals this creates: the ore blocks (one per rock in
 * {@link Metal#oreBases()}), the raw ore block and the metal storage block.
 * Also the shaping table (phase 3) and the furnace blocks (phase 4).
 * Molten metal blocks are registered in {@link ModFluids}.
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Metallurgia.MODID);

    public static final Map<Metal, Map<OreBase, DeferredBlock<DropExperienceBlock>>> ORES = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredBlock<Block>> RAW_BLOCKS = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredBlock<Block>> STORAGE_BLOCKS = new EnumMap<>(Metal.class);

    static {
        for (Metal metal : Metal.oreMetals()) {
            Map<OreBase, DeferredBlock<DropExperienceBlock>> ores = new EnumMap<>(OreBase.class);
            for (OreBase base : metal.oreBases()) {
                // Experience and hardness grow with the pickaxe level the ore needs (level 1: no experience, like vanilla iron ore).
                ores.put(base, BLOCKS.registerBlock(base.oreId(metal),
                        p -> new DropExperienceBlock(metal.tier().oreExperience(), p), () -> base.properties(metal.tier())));
            }
            ORES.put(metal, ores);

            RAW_BLOCKS.put(metal, BLOCKS.registerSimpleBlock("raw_" + metal.id() + "_block", () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.RAW_IRON).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(5.0F, 6.0F)));

            STORAGE_BLOCKS.put(metal, BLOCKS.registerSimpleBlock(metal.id() + "_block", () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops().strength(5.0F, 6.0F)));
        }
        // Gem and crystal ores (they drop the gem itself, with experience, like diamond ore).
        for (Metal gem : Metal.gemOres()) {
            Map<OreBase, DeferredBlock<DropExperienceBlock>> ores = new EnumMap<>(OreBase.class);
            for (OreBase base : gem.oreBases()) {
                ores.put(base, BLOCKS.registerBlock(base.oreId(gem), p -> new DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(3, 7), p), () -> base.properties(gem.tier())));
            }
            ORES.put(gem, ores);
        }
        // Alloys have no ore: only the metal block (phase 7).
        for (Metal metal : Metal.alloys()) {
            STORAGE_BLOCKS.put(metal, BLOCKS.registerSimpleBlock(metal.id() + "_block", () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops().strength(5.0F, 6.0F)));
        }
    }

    // Wooden table, like a crafting table (axe, burns).
    public static final DeferredBlock<ShapingTableBlock> SHAPING_TABLE = BLOCKS.registerBlock("shaping_table", ShapingTableBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS)
                    .strength(2.5F).sound(SoundType.WOOD).ignitedByLava().noOcclusion());

    // ---- the forge: hearths with fuel, crucibles, the grill on its chain, the tuyere for the bellows ----

    // Forge hearth: a stone bed for up to 8 pieces of fuel; glows with its heat (HEAT 0..6 gives the light).
    public static final DeferredBlock<com.metallurgia.forge.HearthBlock> FORGE_HEARTH = BLOCKS.registerBlock("forge_hearth", com.metallurgia.forge.HearthBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(2.5F, 6.0F).noOcclusion().lightLevel(com.metallurgia.forge.HearthBlock::light));
    // Netherite forge hearth: the same forge (alone or in a 3x3 bed), heating 10x faster, cooling 10x slower, burning lava.
    public static final DeferredBlock<com.metallurgia.forge.HearthBlock> NETHERITE_HEARTH = BLOCKS.registerBlock("netherite_forge_hearth",
            p -> new com.metallurgia.forge.HearthBlock(p, true),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(50.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(com.metallurgia.forge.HearthBlock::light));
    // Placed crucibles (the crucible items place them): no loot table, the block entity drops the crucible with what is inside.
    public static final DeferredBlock<com.metallurgia.forge.CrucibleBlock> SMALL_CRUCIBLE = crucible("small_crucible", com.metallurgia.forge.CrucibleSize.SMALL);
    public static final DeferredBlock<com.metallurgia.forge.CrucibleBlock> MEDIUM_CRUCIBLE = crucible("medium_crucible", com.metallurgia.forge.CrucibleSize.MEDIUM);
    public static final DeferredBlock<com.metallurgia.forge.CrucibleBlock> LARGE_CRUCIBLE = crucible("large_crucible", com.metallurgia.forge.CrucibleSize.LARGE);
    // The grill hangs from the pulley (click the pulley with it); the crank linked to the pulley by a chain lowers and raises it.
    public static final DeferredBlock<com.metallurgia.forge.GrillBlock> FORGE_GRILL = BLOCKS.registerBlock("forge_grill", com.metallurgia.forge.GrillBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()
                    .lightLevel(com.metallurgia.forge.GrillBlock::light));
    public static final DeferredBlock<com.metallurgia.forge.PulleyBlock> FORGE_PULLEY = BLOCKS.registerBlock("forge_pulley", com.metallurgia.forge.PulleyBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredBlock<com.metallurgia.forge.CrankBlock> FORGE_CRANK = BLOCKS.registerBlock("forge_crank", com.metallurgia.forge.CrankBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD).noOcclusion());
    // Tuyere: a stone block with a pipe that takes the air of the bellows into the hearths it touches.
    public static final DeferredBlock<com.metallurgia.forge.TuyereBlock> TUYERE = BLOCKS.registerBlock("tuyere", com.metallurgia.forge.TuyereBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.5F, 6.0F));

    private static DeferredBlock<com.metallurgia.forge.CrucibleBlock> crucible(String name, com.metallurgia.forge.CrucibleSize size) {
        return BLOCKS.registerBlock(name, p -> new com.metallurgia.forge.CrucibleBlock(p, size),
                () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM)
                        .strength(0.6F).sound(SoundType.DECORATED_POT).noOcclusion().noLootTable());
    }

    // ---- casting (phase 5) ----

    // Placed mold: no loot table, its block entity drops the mold item (and the piece) itself.
    public static final DeferredBlock<CastingMoldBlock> CASTING_MOLD = BLOCKS.registerBlock("casting_mold", CastingMoldBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(0.5F).sound(SoundType.DECORATED_POT).noOcclusion().noLootTable());

    // ---- forging (phase 9) ----

    public static final DeferredBlock<ForgingAnvilBlock> FORGING_ANVIL = BLOCKS.registerBlock("forging_anvil", ForgingAnvilBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 1200.0F)
                    .sound(SoundType.ANVIL).noOcclusion());

    // The Metalworking Table: every block and tool of the mod is made in its 4x4 grid.
    public static final DeferredBlock<MetalworkingTableBlock> METALWORKING_TABLE = BLOCKS.registerBlock("metalworking_table", MetalworkingTableBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.BASS).strength(3.0F).sound(SoundType.METAL).noOcclusion());

    // ---- assembly (phase 10) ----

    // The Weapon and Tool Bench (two blocks wide; it kept the old smithing bench id).
    public static final DeferredBlock<com.metallurgia.forging.WeaponBenchBlock> SMITHING_BENCH = BLOCKS.registerBlock("smithing_bench", com.metallurgia.forging.WeaponBenchBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).noOcclusion());

    // ---- bellows (phase 6) ----

    public static final DeferredBlock<BellowsBlock> BELLOWS = BLOCKS.registerBlock("bellows", BellowsBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.WOOD).ignitedByLava().noOcclusion());
    // Mechanical bellows: iron-bound, pumps by itself once a second while powered by redstone.
    public static final DeferredBlock<com.metallurgia.furnace.MechanicalBellowsBlock> MECHANICAL_BELLOWS = BLOCKS.registerBlock("mechanical_bellows",
            com.metallurgia.furnace.MechanicalBellowsBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL).noOcclusion());

    // ---- gems: the Lapidary Table cuts rough gems into pieces ----

    public static final DeferredBlock<com.metallurgia.gem.LapidaryTableBlock> LAPIDARY_TABLE = BLOCKS.registerBlock("lapidary_table", com.metallurgia.gem.LapidaryTableBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5F).sound(SoundType.STONE).noOcclusion());

    // Ore crusher (ore processing): raw ore -> 2 crushed ore, by hand crank.
    public static final DeferredBlock<com.metallurgia.processing.CrusherBlock> CRUSHER = BLOCKS.registerBlock("crusher", com.metallurgia.processing.CrusherBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion());

    // Slag bricks: a building block made of furnace slag.
    public static final DeferredBlock<Block> SLAG_BRICKS = BLOCKS.registerSimpleBlock("slag_bricks", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F));

    // Drawplate: ingot -> wire -> mail rings (chainmail).
    public static final DeferredBlock<com.metallurgia.forging.DrawplateBlock> DRAWPLATE = BLOCKS.registerBlock("drawplate", com.metallurgia.forging.DrawplateBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion());

    static {
        ModDecor.registerBlocks(); // bars, chains, lanterns and gates in every metal
        ModDecor.registerTapestries(); // wall banners with each metal's emblem
        ModDisplay.registerBlocks(); // wall mounts, racks, display case and pedestal
        ModSpecimens.registerBlocks(); // a specimen and a showcase of every mineral
    }

    // Archery Bench: the interactive bench for bows and crossbows.
    /** The Armor Bench: the Weapon Bench's table with a wooden torso, for armor, chainmail, horse gear and accessories. */
    public static final DeferredBlock<com.metallurgia.forging.WeaponBenchBlock> ARMOR_BENCH = BLOCKS.registerBlock("armor_bench",
            p -> new com.metallurgia.forging.WeaponBenchBlock(p, com.metallurgia.forging.BenchStation.ARMOR),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).noOcclusion());

    public static final DeferredBlock<com.metallurgia.forging.SmithingBenchBlock> ARCHERY_BENCH = BLOCKS.registerBlock("archery_bench",
            p -> new com.metallurgia.forging.SmithingBenchBlock(p, true), () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion());

    private ModBlocks() {}
}
