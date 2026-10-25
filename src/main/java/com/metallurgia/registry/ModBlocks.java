package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastingMoldBlock;
import com.metallurgia.casting.FaucetBlock;
import com.metallurgia.crafting.MetalworkingTableBlock;
import com.metallurgia.forging.ForgingAnvilBlock;
import com.metallurgia.forging.SmithingBenchBlock;
import com.metallurgia.furnace.BellowsBlock;
import com.metallurgia.furnace.HeatingSlabBlock;
import com.metallurgia.furnace.FireboxBlock;
import com.metallurgia.furnace.FurnaceControllerBlock;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import com.metallurgia.mold.ShapingTableBlock;

import net.minecraft.util.valueproviders.ConstantInt;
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
                // Like vanilla iron ore: no experience when mined.
                ores.put(base, BLOCKS.registerBlock(base.oreId(metal),
                        p -> new DropExperienceBlock(ConstantInt.of(0), p), base::properties));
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
                ores.put(base, BLOCKS.registerBlock(base.oreId(gem), p -> new DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(3, 7), p), base::properties));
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
                    .strength(2.5F).sound(SoundType.WOOD).ignitedByLava());

    // ---- furnace (phase 4) ----

    // Furnace bricks: hardness like vanilla bricks; wall data (level 1, 1200 °C) is in the furnace_wall data map.
    public static final DeferredBlock<Block> FURNACE_BRICKS = BLOCKS.registerSimpleBlock("furnace_bricks", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> CRACKED_FURNACE_BRICKS = BLOCKS.registerSimpleBlock("cracked_furnace_bricks", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 3.0F));
    // Chimney: stacked on a wall of the furnace top ring, +5% fire temperature per block (up to 3).
    public static final DeferredBlock<Block> CHIMNEY = BLOCKS.registerSimpleBlock("chimney", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F));
    public static final DeferredBlock<FurnaceControllerBlock> FURNACE_CONTROLLER = BLOCKS.registerBlock("furnace_controller", FurnaceControllerBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(3.5F));
    public static final DeferredBlock<FireboxBlock> FIREBOX = BLOCKS.registerBlock("firebox", FireboxBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(3.5F).lightLevel(state -> state.getValue(FireboxBlock.LIT) ? 13 : 0));

    // ---- casting (phase 5) ----

    // Placed mold: no loot table, its block entity drops the mold item (and the piece) itself.
    public static final DeferredBlock<CastingMoldBlock> CASTING_MOLD = BLOCKS.registerBlock("casting_mold", CastingMoldBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(0.5F).sound(SoundType.DECORATED_POT).noOcclusion().noLootTable());
    public static final DeferredBlock<FaucetBlock> FAUCET = BLOCKS.registerBlock("faucet", FaucetBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.COPPER).noOcclusion());

    // ---- furnace levels 2 to 5 (phase 8) ----

    // Vanilla bricks are level 2; this is what they crack into.
    public static final DeferredBlock<Block> CRACKED_BRICKS = wall("cracked_bricks", MapColor.COLOR_RED, 1.5F);
    public static final DeferredBlock<Block> REFRACTORY_BRICKS = wall("refractory_bricks", MapColor.SAND, 3.0F);
    public static final DeferredBlock<Block> CRACKED_REFRACTORY_BRICKS = wall("cracked_refractory_bricks", MapColor.SAND, 2.0F);
    public static final DeferredBlock<Block> NETHER_BASALT_BRICKS = wall("nether_basalt_bricks", MapColor.COLOR_BLACK, 4.0F);
    public static final DeferredBlock<Block> CRACKED_NETHER_BASALT_BRICKS = wall("cracked_nether_basalt_bricks", MapColor.COLOR_BLACK, 3.0F);
    public static final DeferredBlock<Block> ASTRAL_BRICKS = wall("astral_bricks", MapColor.COLOR_LIGHT_BLUE, 6.0F);
    public static final DeferredBlock<Block> CRACKED_ASTRAL_BRICKS = wall("cracked_astral_bricks", MapColor.COLOR_LIGHT_BLUE, 4.0F);

    /** A furnace wall material: stone-like, needs a pickaxe. Its furnace level is in the furnace_wall data map. */
    private static DeferredBlock<Block> wall(String name, MapColor color, float hardness) {
        return BLOCKS.registerSimpleBlock(name, () -> BlockBehaviour.Properties.of().mapColor(color)
                .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(hardness, 6.0F));
    }

    // ---- forging (phase 9) ----

    public static final DeferredBlock<ForgingAnvilBlock> FORGING_ANVIL = BLOCKS.registerBlock("forging_anvil", ForgingAnvilBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 1200.0F)
                    .sound(SoundType.ANVIL).noOcclusion());

    // The Metalworking Table: every block and tool of the mod is made in its 4x4 grid.
    public static final DeferredBlock<MetalworkingTableBlock> METALWORKING_TABLE = BLOCKS.registerBlock("metalworking_table", MetalworkingTableBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.BASS).strength(3.0F).sound(SoundType.METAL));

    // ---- assembly (phase 10) ----

    public static final DeferredBlock<SmithingBenchBlock> SMITHING_BENCH = BLOCKS.registerBlock("smithing_bench", SmithingBenchBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD));

    // ---- bellows (phase 6) ----

    public static final DeferredBlock<BellowsBlock> BELLOWS = BLOCKS.registerBlock("bellows", p -> new BellowsBlock(p, BellowsBlock.Type.MANUAL),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.WOOD).ignitedByLava().noOcclusion());
    public static final DeferredBlock<BellowsBlock> MECHANICAL_BELLOWS = BLOCKS.registerBlock("mechanical_bellows", p -> new BellowsBlock(p, BellowsBlock.Type.MECHANICAL),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<BellowsBlock> BLOWER = BLOCKS.registerBlock("blower", p -> new BellowsBlock(p, BellowsBlock.Type.BLOWER),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion());

    public static final DeferredBlock<com.metallurgia.kinetic.MechanicalHammerBlock> MECHANICAL_HAMMER = BLOCKS.registerBlock("mechanical_hammer", com.metallurgia.kinetic.MechanicalHammerBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL).noOcclusion());

    // ---- gems: the Lapidary Table cuts rough gems into pieces ----

    public static final DeferredBlock<com.metallurgia.gem.LapidaryTableBlock> LAPIDARY_TABLE = BLOCKS.registerBlock("lapidary_table", com.metallurgia.gem.LapidaryTableBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5F).sound(SoundType.STONE).noOcclusion());

    // ---- mechanism (like the Create mod): water wheels and windmills turn shafts and cogwheels; they drive the bellows ----

    public static final java.util.Map<com.metallurgia.kinetic.KineticBlock.Kind, DeferredBlock<com.metallurgia.kinetic.KineticBlock>> KINETIC = registerKinetic();

    private static java.util.Map<com.metallurgia.kinetic.KineticBlock.Kind, DeferredBlock<com.metallurgia.kinetic.KineticBlock>> registerKinetic() {
        var map = new java.util.EnumMap<com.metallurgia.kinetic.KineticBlock.Kind, DeferredBlock<com.metallurgia.kinetic.KineticBlock>>(com.metallurgia.kinetic.KineticBlock.Kind.class);
        for (var kind : com.metallurgia.kinetic.KineticBlock.Kind.values()) {
            map.put(kind, BLOCKS.registerBlock(kind.id, p -> new com.metallurgia.kinetic.KineticBlock(p, kind),
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD).noOcclusion()));
        }
        return map;
    }

    // Heating slab: placed on top of a furnace wall; a piece left on it gets hot again.
    public static final DeferredBlock<HeatingSlabBlock> HEATING_SLAB = BLOCKS.registerBlock("heating_slab", HeatingSlabBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion());

    // Ore crusher (ore processing): raw ore -> 2 crushed ore, by hand crank or redstone.
    public static final DeferredBlock<com.metallurgia.processing.CrusherBlock> CRUSHER = BLOCKS.registerBlock("crusher", com.metallurgia.processing.CrusherBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F).sound(SoundType.STONE).requiresCorrectToolForDrops());

    // Slag bricks: a building block made of furnace slag.
    public static final DeferredBlock<Block> SLAG_BRICKS = BLOCKS.registerSimpleBlock("slag_bricks", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F));

    // Drawplate: ingot -> wire -> mail rings (chainmail).
    public static final DeferredBlock<com.metallurgia.forging.DrawplateBlock> DRAWPLATE = BLOCKS.registerBlock("drawplate", com.metallurgia.forging.DrawplateBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());

    static {
        ModDecor.registerBlocks(); // bars, chains, lanterns and gates in every metal
        ModDecor.registerTapestries(); // wall banners with each metal's emblem
        ModDisplay.registerBlocks(); // wall mounts, racks, display case and pedestal
    }

    // Archery Bench: the interactive bench for bows and crossbows.
    public static final DeferredBlock<com.metallurgia.forging.SmithingBenchBlock> ARCHERY_BENCH = BLOCKS.registerBlock("archery_bench",
            p -> new com.metallurgia.forging.SmithingBenchBlock(p, true), () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD));

    private ModBlocks() {}
}
