package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * All items of the mod: raw ore, nugget and ingot for each new metal, plus one
 * "block item" for every block in {@link ModBlocks} (the form a block takes in the inventory).
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Metallurgia.MODID);

    public static final Map<Metal, DeferredItem<Item>> RAW = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredItem<Item>> NUGGETS = new EnumMap<>(Metal.class);
    public static final Map<Metal, DeferredItem<Item>> INGOTS = new EnumMap<>(Metal.class);

    static {
        for (Metal metal : Metal.modded()) {
            RAW.put(metal, ITEMS.registerSimpleItem("raw_" + metal.id()));
            NUGGETS.put(metal, ITEMS.registerSimpleItem(metal.id() + "_nugget"));
            INGOTS.put(metal, ITEMS.registerSimpleItem(metal.id() + "_ingot"));
        }
        // getEntries() holds every block registered so far; each gets an item with the same id.
        for (var block : ModBlocks.BLOCKS.getEntries()) {
            ITEMS.registerSimpleBlockItem(block);
        }
    }

    private ModItems() {}
}
