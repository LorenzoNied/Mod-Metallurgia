package com.metallurgia.registry;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.display.ShowcaseBlock;
import com.metallurgia.display.SpecimenBlock;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import com.metallurgia.platform.DeferredBlock;
import com.metallurgia.platform.DeferredItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Mineral specimens: for every mineral found in the world (the mod's ore metals and gems, and iron, gold,
 * copper, emerald, amethyst and quartz) a small specimen on a wooden plinth ("tin_specimen") and a
 * two-block showcase on a stone pedestal ("tin_showcase"), each with the mineral's own look.
 */
public final class ModSpecimens {
    /** The minerals, in the order of {@link Metal}. */
    public static final List<Metal> MINERALS = new ArrayList<>();
    public static final Map<Metal, DeferredBlock<SpecimenBlock>> SMALL = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredBlock<ShowcaseBlock>> LARGE = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredItem<BlockItem>> SMALL_ITEMS = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredItem<BlockItem>> LARGE_ITEMS = new EnumMap<>(Metal.class);
    /** Minerals that glow a little (their specimens give light). */
    private static final List<Metal> GLOWING = List.of(Metal.LUMINIUM, Metal.SOLARITE, Metal.IGNITE, Metal.BRASANIUM, Metal.SOLAR_CRYSTAL, Metal.ESPERITE, Metal.ASTRALIUM);

    static {
        for (Metal metal : Metal.values()) {
            boolean modOre = metal.kind() == Metal.Kind.ORE || metal.isGem() && !metal.oreBases().isEmpty();
            boolean vanilla = metal == Metal.IRON || metal == Metal.GOLD || metal == Metal.COPPER || metal == Metal.EMERALD || metal == Metal.AMETHYST || metal == Metal.QUARTZ;
            if (modOre || vanilla) MINERALS.add(metal);
        }
    }

    private ModSpecimens() {}

    static void registerBlocks() {
        for (Metal metal : MINERALS) {
            int light = GLOWING.contains(metal) ? 6 : 0;
            SMALL.put(metal, ModBlocks.BLOCKS.registerBlock(metal.id() + "_specimen", SpecimenBlock::new,
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.STONE).noOcclusion().lightLevel(s -> light)));
            LARGE.put(metal, ModBlocks.BLOCKS.registerBlock(metal.id() + "_showcase", ShowcaseBlock::new,
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).noOcclusion().lightLevel(s -> light)));
        }
    }

    static void registerItems() {
        SMALL.forEach((metal, block) -> SMALL_ITEMS.put(metal, ModItems.ITEMS.registerSimpleBlockItem(block)));
        LARGE.forEach((metal, block) -> LARGE_ITEMS.put(metal, ModItems.ITEMS.registerSimpleBlockItem(block)));
    }

    /** The piece of the mineral as it comes out of the ground (raw ore or rough gem). */
    public static Item mineral(Metal metal) {
        return switch (metal) {
            case IRON -> Items.RAW_IRON;
            case GOLD -> Items.RAW_GOLD;
            case COPPER -> Items.RAW_COPPER;
            case EMERALD -> Items.EMERALD;
            case AMETHYST -> Items.AMETHYST_SHARD;
            case QUARTZ -> Items.QUARTZ;
            default -> metal.isGem() ? ModItems.GEMS.get(metal).get() : ModItems.RAW.get(metal).get();
        };
    }

    /** The rock the mineral sits in (a vanilla block texture). */
    public static String rock(Metal metal) {
        if (metal == Metal.AMETHYST) return "minecraft:block/calcite";
        if (metal == Metal.QUARTZ) return "minecraft:block/netherrack";
        OreBase base = metal.oreBases().isEmpty() ? OreBase.STONE : metal.oreBases().get(0);
        return switch (base) {
            case DEEPSLATE -> "minecraft:block/deepslate";
            case NETHERRACK -> "minecraft:block/netherrack";
            case END_STONE -> "minecraft:block/end_stone";
            default -> "minecraft:block/stone";
        };
    }
}
