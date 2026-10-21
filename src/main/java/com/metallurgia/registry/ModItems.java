package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Items of the new metals: raw ore, nugget and ingot, plus one "block item"
 * (the form a block takes in the inventory) for each ore, raw block and metal block.
 * Molten metal buckets are registered in {@link ModFluids}.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Metallurgia.MODID);

    public static final Map<Metal, DeferredItem<Item>> RAW = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredItem<Item>> NUGGETS = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredItem<Item>> INGOTS = new EnumMap<>(Metal.class);

    static {
        for (Metal metal : Metal.oreMetals()) {
            RAW.put(metal, ITEMS.registerSimpleItem("raw_" + metal.id()));
            NUGGETS.put(metal, ITEMS.registerSimpleItem(metal.id() + "_nugget"));
            INGOTS.put(metal, ITEMS.registerSimpleItem(metal.id() + "_ingot"));
        }
        // Each ore, raw block and metal block gets an item with the same id.
        // (Molten metal blocks get none: they are only placed with a bucket.)
        for (Metal metal : Metal.oreMetals()) {
            ModBlocks.ORES.get(metal).values().forEach(ITEMS::registerSimpleBlockItem);
            ITEMS.registerSimpleBlockItem(ModBlocks.RAW_BLOCKS.get(metal));
            ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_BLOCKS.get(metal));
        }
    }

    private ModItems() {}
}
