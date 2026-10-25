package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastPieceItem;
import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.config.StartupConfig;
import com.metallurgia.forging.ForgedItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.SmithHammerItem;
import com.metallurgia.forging.ThrowingKnifeItem;
import com.metallurgia.guide.GuideBookItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import com.metallurgia.platform.DeferredItem;
import com.metallurgia.platform.DeferredRegister;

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
    /** Rough gems of the mod (see gem.Gems for the vanilla ones). */
    public static final Map<Metal, DeferredItem<Item>> GEMS = new EnumMap<>(Metal.class);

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
        // Alloys (phase 7): nugget, ingot and metal block, no ore.
        for (Metal metal : Metal.alloys()) {
            NUGGETS.put(metal, ITEMS.registerSimpleItem(metal.id() + "_nugget"));
            INGOTS.put(metal, ITEMS.registerSimpleItem(metal.id() + "_ingot"));
            ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_BLOCKS.get(metal));
        }
        // Gems and crystals with an ore: the rough gem and the ore blocks (the vanilla gems use emerald, amethyst shard and quartz).
        for (Metal gem : Metal.gemOres()) {
            GEMS.put(gem, ITEMS.registerSimpleItem(gem.id()));
            ModBlocks.ORES.get(gem).values().forEach(ITEMS::registerSimpleBlockItem);
        }
    }

    // ---- molds (phase 3) ----

    public static final DeferredItem<Item> REFRACTORY_CLAY_BALL = ITEMS.registerSimpleItem("refractory_clay_ball");
    public static final DeferredItem<BlockItem> SHAPING_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.SHAPING_TABLE);

    // Unfired molds are fragile clay: they stack to 16 and can only be fired.
    public static final DeferredItem<MoldItem> UNFIRED_MOLD =
            ITEMS.registerItem("unfired_mold", MoldItem::new, p -> p.stacksTo(16));
    public static final DeferredItem<MoldItem> UNFIRED_REFRACTORY_MOLD =
            ITEMS.registerItem("unfired_refractory_mold", MoldItem::new, p -> p.stacksTo(16));

    // Fired molds wear out: durability = number of castings (from config/metallurgia-startup.toml).
    // The lambda runs when the item is created, after the startup config has been read.
    public static final DeferredItem<MoldItem> CERAMIC_MOLD =
            ITEMS.registerItem("ceramic_mold", MoldItem::new, p -> p.durability(StartupConfig.CERAMIC_MOLD_USES.get()));
    public static final DeferredItem<MoldItem> REFRACTORY_MOLD =
            ITEMS.registerItem("refractory_mold", MoldItem::new, p -> p.durability(StartupConfig.REFRACTORY_MOLD_USES.get()));

    // ---- furnace (phase 4) ----

    public static final DeferredItem<Item> FURNACE_CLAY = ITEMS.registerSimpleItem("furnace_clay");
    public static final DeferredItem<Item> FURNACE_BRICK = ITEMS.registerSimpleItem("furnace_brick");
    public static final DeferredItem<Item> COKE = ITEMS.registerSimpleItem("coke");
    public static final DeferredItem<Item> BRASANIUM_DUST = ITEMS.registerSimpleItem("brasanium_dust");
    public static final DeferredItem<BlockItem> FURNACE_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.FURNACE_BRICKS);
    public static final DeferredItem<BlockItem> CRACKED_FURNACE_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.CRACKED_FURNACE_BRICKS);
    public static final DeferredItem<BlockItem> CHIMNEY = ITEMS.registerSimpleBlockItem(ModBlocks.CHIMNEY);
    public static final DeferredItem<BlockItem> FURNACE_CONTROLLER = ITEMS.registerSimpleBlockItem(ModBlocks.FURNACE_CONTROLLER);
    public static final DeferredItem<BlockItem> FIREBOX = ITEMS.registerSimpleBlockItem(ModBlocks.FIREBOX);

    // ---- casting (phase 5) ----

    public static final DeferredItem<BlockItem> FAUCET = ITEMS.registerSimpleBlockItem(ModBlocks.FAUCET);
    public static final DeferredItem<TongsItem> TONGS = ITEMS.registerItem("tongs", TongsItem::new, p -> p.durability(250));
    // One hot piece per stack: each has its own heat.
    public static final DeferredItem<HotPieceItem> HOT_PIECE = ITEMS.registerItem("hot_piece", HotPieceItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<CastPieceItem> CAST_PIECE = ITEMS.registerItem("cast_piece", CastPieceItem::new, p -> p.stacksTo(16));

    // ---- furnace levels 2 to 5 (phase 8) ----

    public static final DeferredItem<Item> REFRACTORY_BRICK = ITEMS.registerSimpleItem("refractory_brick");
    public static final DeferredItem<Item> ASTRAL_BRICK = ITEMS.registerSimpleItem("astral_brick");
    public static final DeferredItem<BlockItem> CRACKED_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.CRACKED_BRICKS);
    public static final DeferredItem<BlockItem> REFRACTORY_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.REFRACTORY_BRICKS);
    public static final DeferredItem<BlockItem> CRACKED_REFRACTORY_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.CRACKED_REFRACTORY_BRICKS);
    public static final DeferredItem<BlockItem> NETHER_BASALT_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.NETHER_BASALT_BRICKS);
    public static final DeferredItem<BlockItem> CRACKED_NETHER_BASALT_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.CRACKED_NETHER_BASALT_BRICKS);
    public static final DeferredItem<BlockItem> ASTRAL_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.ASTRAL_BRICKS);
    public static final DeferredItem<BlockItem> CRACKED_ASTRAL_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.CRACKED_ASTRAL_BRICKS);

    // ---- bellows (phase 6) and alloys (phase 7) ----

    public static final DeferredItem<BlockItem> BELLOWS = ITEMS.registerSimpleBlockItem(ModBlocks.BELLOWS);
    public static final DeferredItem<BlockItem> MECHANICAL_BELLOWS = ITEMS.registerSimpleBlockItem(ModBlocks.MECHANICAL_BELLOWS);
    public static final DeferredItem<BlockItem> BLOWER = ITEMS.registerSimpleBlockItem(ModBlocks.BLOWER);
    public static final DeferredItem<BlockItem> MECHANICAL_HAMMER = ITEMS.registerSimpleBlockItem(ModBlocks.MECHANICAL_HAMMER);
    public static final DeferredItem<BlockItem> LAPIDARY_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.LAPIDARY_TABLE);
    /** The chisel: strikes on the Lapidary Table. */
    public static final DeferredItem<Item> CHISEL = ITEMS.registerItem("chisel", Item::new, p -> p.durability(200));
    public static final Map<com.metallurgia.kinetic.KineticBlock.Kind, DeferredItem<BlockItem>> KINETIC = new EnumMap<>(com.metallurgia.kinetic.KineticBlock.Kind.class);
    static {
        ModBlocks.KINETIC.forEach((kind, block) -> KINETIC.put(kind, ITEMS.registerSimpleBlockItem(block)));
    }
    public static final DeferredItem<BlockItem> HEATING_SLAB = ITEMS.registerSimpleBlockItem(ModBlocks.HEATING_SLAB);
    public static final DeferredItem<Item> COAL_DUST = ITEMS.registerSimpleItem("coal_dust");

    // ---- forging (phase 9) ----

    public static final DeferredItem<BlockItem> FORGING_ANVIL = ITEMS.registerSimpleBlockItem(ModBlocks.FORGING_ANVIL);
    public static final DeferredItem<SmithHammerItem> SMITH_HAMMER = ITEMS.registerItem("smith_hammer", SmithHammerItem::new, p -> p.durability(200));

    // ---- assembly (phase 10), weapons (phase 11), armor (phase 12) ----

    public static final DeferredItem<BlockItem> SMITHING_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.SMITHING_BENCH);
    public static final DeferredItem<BlockItem> METALWORKING_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.METALWORKING_TABLE);
    public static final Map<ForgedKind, DeferredItem<? extends ForgedItem>> FORGED = new EnumMap<>(ForgedKind.class);

    static {
        for (ForgedKind kind : ForgedKind.values()) {
                        if (kind == ForgedKind.FORGED_TRIDENT) {
                FORGED.put(kind, ITEMS.registerItem(kind.itemId(), com.metallurgia.forging.ForgedTridentItem::new, p -> p.stacksTo(1)));
            } else if (kind.special == ForgedKind.Special.HEAVY) {
                FORGED.put(kind, ITEMS.registerItem(kind.itemId(), p -> new com.metallurgia.forging.HeavyThrowItem(p, kind), p -> p.stacksTo(1)));
            } else if (kind == ForgedKind.CHAKRAM) {
                FORGED.put(kind, ITEMS.registerItem(kind.itemId(), com.metallurgia.forging.ChakramItem::new, p -> p.stacksTo(1)));
            } else if (kind == ForgedKind.THROWING_KNIFE) {
                FORGED.put(kind, ITEMS.registerItem(kind.itemId(), ThrowingKnifeItem::new, p -> p.stacksTo(16)));
            } else {
                FORGED.put(kind, ITEMS.registerItem(kind.itemId(), p -> new ForgedItem(p, kind), p -> p.stacksTo(1)));
            }
        }
    }

    // ---- ore processing: crusher and crushed ore (mod ores and vanilla iron, gold, copper) ----

    public static final DeferredItem<BlockItem> CRUSHER = ITEMS.registerSimpleBlockItem(ModBlocks.CRUSHER);
    public static final Map<Metal, DeferredItem<Item>> CRUSHED = new EnumMap<>(Metal.class);

    static {
        for (Metal metal : Metal.values()) {
            if (metal.kind() == Metal.Kind.VANILLA || Metal.oreMetals().contains(metal)) CRUSHED.put(metal, ITEMS.registerSimpleItem("crushed_" + metal.id()));
        }
    }

    // ---- slag: skimmer, slag item, slag bricks ----

    public static final DeferredItem<com.metallurgia.furnace.SkimmerItem> SKIMMER = ITEMS.registerItem("skimmer", com.metallurgia.furnace.SkimmerItem::new, p -> p.durability(64));
    public static final DeferredItem<Item> SLAG = ITEMS.registerSimpleItem("slag");
    public static final DeferredItem<BlockItem> SLAG_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.SLAG_BRICKS);

    // ---- forged arrows (head of any metal + stick + feather) ----

    public static final DeferredItem<com.metallurgia.forging.ForgedArrowItem> FORGED_ARROW = ITEMS.registerItem("forged_arrow", com.metallurgia.forging.ForgedArrowItem::new, p -> p);

    public static final DeferredItem<BlockItem> DRAWPLATE = ITEMS.registerSimpleBlockItem(ModBlocks.DRAWPLATE);

    static {
        ModDecor.registerItems();
        ModDisplay.registerItems();
    }

    // Smith's mannequin: a posed armor stand holding a sword in front of it.
    public static final DeferredItem<com.metallurgia.display.MannequinItem> MANNEQUIN = ITEMS.registerItem("mannequin", com.metallurgia.display.MannequinItem::new, p -> p.stacksTo(16));
    /** Accessories (2 inventory slots, with a full legendary armor set): one item per effect. */
    public static final Map<com.metallurgia.accessory.AccessoryEffect, DeferredItem<com.metallurgia.accessory.AccessoryItem>> ACCESSORIES = registerAccessories();

    private static Map<com.metallurgia.accessory.AccessoryEffect, DeferredItem<com.metallurgia.accessory.AccessoryItem>> registerAccessories() {
        Map<com.metallurgia.accessory.AccessoryEffect, DeferredItem<com.metallurgia.accessory.AccessoryItem>> map = new java.util.EnumMap<>(com.metallurgia.accessory.AccessoryEffect.class);
        for (var effect : com.metallurgia.accessory.AccessoryEffect.values()) {
            map.put(effect, ITEMS.registerItem(effect.itemId(), p -> new com.metallurgia.accessory.AccessoryItem(p, effect), p -> p.rarity(net.minecraft.world.item.Rarity.EPIC)));
        }
        return map;
    }

    // Archery: the bench, forged bows and crossbows (metal in components).
    public static final DeferredItem<BlockItem> ARCHERY_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.ARCHERY_BENCH);
    public static final DeferredItem<com.metallurgia.forging.ForgedBowItem> FORGED_BOW = ITEMS.registerItem("forged_bow", com.metallurgia.forging.ForgedBowItem::new, p -> p.durability(384));
    public static final DeferredItem<com.metallurgia.forging.ForgedCrossbowItem> FORGED_CROSSBOW = ITEMS.registerItem("forged_crossbow", com.metallurgia.forging.ForgedCrossbowItem::new,
            p -> p.durability(465).component(net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES, net.minecraft.world.item.component.ChargedProjectiles.EMPTY));

    // ---- guide ----

    public static final DeferredItem<GuideBookItem> GUIDE_BOOK = ITEMS.registerItem("guide_book", GuideBookItem::new, p -> p.stacksTo(1));

    private ModItems() {}
}
