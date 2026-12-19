package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.casting.CastPieceItem;
import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.config.StartupConfig;
import com.metallurgia.display.MannequinItem;
import com.metallurgia.forge.CrucibleItem;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.item.ForgedArrowItem;
import com.metallurgia.forging.item.ForgedBowItem;
import com.metallurgia.forging.item.ForgedCrossbowItem;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.item.ForgedTridentItem;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.guide.GuideBookItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldItem;
import com.metallurgia.platform.DeferredItem;
import com.metallurgia.platform.DeferredRegister;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ChargedProjectiles;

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

    // ---- the forge: fuels, hearth, crucibles, grill, tuyere ----

    public static final DeferredItem<Item> COKE = ITEMS.registerSimpleItem("coke");
    public static final DeferredItem<Item> BRASANIUM_DUST = ITEMS.registerSimpleItem("brasanium_dust");
    public static final DeferredItem<BlockItem> FORGE_HEARTH = ITEMS.registerSimpleBlockItem(ModBlocks.FORGE_HEARTH);
    public static final DeferredItem<BlockItem> NETHERITE_HEARTH = ITEMS.registerSimpleBlockItem(ModBlocks.NETHERITE_HEARTH, p -> p.fireResistant());
    public static final DeferredItem<BlockItem> FORGE_GRILL = ITEMS.registerSimpleBlockItem(ModBlocks.FORGE_GRILL);
    public static final DeferredItem<BlockItem> FORGE_PULLEY = ITEMS.registerSimpleBlockItem(ModBlocks.FORGE_PULLEY);
    public static final DeferredItem<BlockItem> FORGE_CRANK = ITEMS.registerSimpleBlockItem(ModBlocks.FORGE_CRANK);
    public static final DeferredItem<BlockItem> TUYERE = ITEMS.registerSimpleBlockItem(ModBlocks.TUYERE);
    /** Crucibles: 3 sizes, ceramic or refractory. They place a crucible block; what is inside travels with the item. */
    public static final Map<CrucibleSize, DeferredItem<CrucibleItem>> CERAMIC_CRUCIBLES = crucibles(false);
    public static final Map<CrucibleSize, DeferredItem<CrucibleItem>> REFRACTORY_CRUCIBLES = crucibles(true);
    /** The netherite crucibles: a refractory crucible lined with netherite, that stands any heat (and does not burn in lava). */
    public static final Map<CrucibleSize, DeferredItem<CrucibleItem>> NETHERITE_CRUCIBLES = netheriteCrucibles();

    private static Map<CrucibleSize, DeferredItem<CrucibleItem>> netheriteCrucibles() {
        Map<CrucibleSize, DeferredItem<CrucibleItem>> map = new EnumMap<>(CrucibleSize.class);
        for (var size : CrucibleSize.values()) {
            map.put(size, ITEMS.registerItem(size.id + "_netherite_crucible",
                    p -> new CrucibleItem(p, size, true, true), p -> p.stacksTo(1).fireResistant()));
        }
        return map;
    }

    private static Map<CrucibleSize, DeferredItem<CrucibleItem>> crucibles(boolean refractory) {
        Map<CrucibleSize, DeferredItem<CrucibleItem>> map = new EnumMap<>(CrucibleSize.class);
        for (var size : CrucibleSize.values()) {
            map.put(size, ITEMS.registerItem(size.id + (refractory ? "_refractory_crucible" : "_ceramic_crucible"),
                    p -> new CrucibleItem(p, size, refractory), p -> p.stacksTo(1)));
        }
        return map;
    }

    // ---- casting (phase 5) ----

    public static final DeferredItem<TongsItem> TONGS = ITEMS.registerItem("tongs", TongsItem::new, p -> p.durability(250));
    // One hot piece per stack: each has its own heat.
    public static final DeferredItem<HotPieceItem> HOT_PIECE = ITEMS.registerItem("hot_piece", HotPieceItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<CastPieceItem> CAST_PIECE = ITEMS.registerItem("cast_piece", CastPieceItem::new, p -> p.stacksTo(16));
    // Parts that are not cast: the grips and hafts that go with blades and heads on the bench.
    public static final DeferredItem<Item> WOODEN_HANDLE = ITEMS.registerSimpleItem("wooden_handle");
    public static final DeferredItem<Item> LONG_SHAFT = ITEMS.registerSimpleItem("long_shaft");
    public static final DeferredItem<Item> LEATHER_GRIP = ITEMS.registerSimpleItem("leather_grip");

    // Refractory brick: for refractory crucibles.
    public static final DeferredItem<Item> REFRACTORY_BRICK = ITEMS.registerSimpleItem("refractory_brick");

    // ---- bellows and alloys ----

    public static final DeferredItem<BlockItem> BELLOWS = ITEMS.registerSimpleBlockItem(ModBlocks.BELLOWS);
    public static final DeferredItem<BlockItem> MECHANICAL_BELLOWS = ITEMS.registerSimpleBlockItem(ModBlocks.MECHANICAL_BELLOWS);
    public static final DeferredItem<BlockItem> LAPIDARY_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.LAPIDARY_TABLE);
    /** The chisel: strikes on the Lapidary Table. */
    public static final DeferredItem<Item> CHISEL = ITEMS.registerItem("chisel", Item::new, p -> p.durability(200));
    public static final DeferredItem<Item> COAL_DUST = ITEMS.registerSimpleItem("coal_dust");

    // ---- forging (phase 9) ----

    public static final DeferredItem<BlockItem> FORGING_ANVIL = ITEMS.registerSimpleBlockItem(ModBlocks.FORGING_ANVIL);
    public static final DeferredItem<SmithHammerItem> SMITH_HAMMER = ITEMS.registerItem("smith_hammer", SmithHammerItem::new, p -> p.durability(200));

    // ---- assembly (phase 10), weapons (phase 11), armor (phase 12) ----

    public static final DeferredItem<BlockItem> SMITHING_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.SMITHING_BENCH);
    public static final DeferredItem<BlockItem> ARMOR_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.ARMOR_BENCH);
    public static final DeferredItem<BlockItem> METALWORKING_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.METALWORKING_TABLE);
    public static final Map<ForgedKind, DeferredItem<? extends ForgedItem>> FORGED = new EnumMap<>(ForgedKind.class);

    static {
        for (ForgedKind kind : ForgedKind.values()) {
                        if (kind == ForgedKind.FORGED_TRIDENT) {
                FORGED.put(kind, ITEMS.registerItem(kind.itemId(), ForgedTridentItem::new, p -> p.stacksTo(1)));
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

    // ---- slag (rises out of crucibles melting raw ore) and slag bricks ----

    public static final DeferredItem<Item> SLAG = ITEMS.registerSimpleItem("slag");
    public static final DeferredItem<BlockItem> SLAG_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.SLAG_BRICKS);

    // ---- forged arrows (head of any metal + stick + feather) ----

    public static final DeferredItem<ForgedArrowItem> FORGED_ARROW = ITEMS.registerItem("forged_arrow", ForgedArrowItem::new, p -> p);


    static {
        ModDecor.registerItems();
        ModDisplay.registerItems();
        ModSpecimens.registerItems();
    }

    // Smith's mannequin: a posed armor stand holding a sword in front of it.
    public static final DeferredItem<MannequinItem> MANNEQUIN = ITEMS.registerItem("mannequin", MannequinItem::new, p -> p.stacksTo(16));
    /** The looks (hair, capes and wings, in their 3 inventory slots): one item each. */
    public static final Map<AccessoryEffect, DeferredItem<AccessoryItem>> ACCESSORIES = registerAccessories();

    private static Map<AccessoryEffect, DeferredItem<AccessoryItem>> registerAccessories() {
        Map<AccessoryEffect, DeferredItem<AccessoryItem>> map = new EnumMap<>(AccessoryEffect.class);
        for (var effect : AccessoryEffect.values()) {
            map.put(effect, ITEMS.registerItem(effect.itemId(), p -> new AccessoryItem(p, effect), p -> p.rarity(Rarity.EPIC)));
        }
        return map;
    }

    // Archery: the bench, forged bows and crossbows (metal in components).
    public static final DeferredItem<BlockItem> ARCHERY_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.ARCHERY_BENCH);
    public static final DeferredItem<ForgedBowItem> FORGED_BOW = ITEMS.registerItem("forged_bow", ForgedBowItem::new, p -> p.durability(384));
    public static final DeferredItem<ForgedCrossbowItem> FORGED_CROSSBOW = ITEMS.registerItem("forged_crossbow", ForgedCrossbowItem::new,
            p -> p.durability(465).component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY));

    /**
     * Fusion mixes ("Mistura de Infernita"): one ingot (or rough crystal) of each material of a fusion, mixed on the
     * Metalworking Table. In the crucible it melts into both materials half and half (90 + 90 mB); the fusion still
     * needs its catalyst and its heat, and gives 90 mB (one ingot).
     */
    public static final Map<Metal, DeferredItem<Item>> FUSION_MIXES = registerFusionMixes();

    private static Map<Metal, DeferredItem<Item>> registerFusionMixes() {
        Map<Metal, DeferredItem<Item>> map = new EnumMap<>(Metal.class);
        for (Metal metal : Metal.alloys()) {
            if (Fusions.isFusion(metal)) map.put(metal, ITEMS.registerSimpleItem(metal.id() + "_mix"));
        }
        return map;
    }

    // ---- guide ----

    public static final DeferredItem<GuideBookItem> GUIDE_BOOK = ITEMS.registerItem("guide_book", GuideBookItem::new, p -> p.stacksTo(1));

    private ModItems() {}
}
