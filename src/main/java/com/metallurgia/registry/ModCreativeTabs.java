package com.metallurgia.registry;

import java.util.Comparator;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.item.ForgedArrowItem;
import com.metallurgia.forging.item.ForgedBows;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredRegister;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * Four tabs in the creative inventory:
 * Metals and Ores / Smelting (furnace, molds, tables) / Tools / Weapons and Armor.
 * Tools, weapons and armor are shown in every metal, at Common quality.
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Metallurgia.MODID);
    /** Purity shown on creative forged items: Common quality (20-49). */
    private static final int CREATIVE_PURITY = 30;

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> METALS = TABS.register("metals", () -> FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.metallurgia.metals"))
            .icon(() -> ModItems.INGOTS.get(Metal.TIN).toStack())
            .displayItems((parameters, output) -> {
                // Grouped by metal: ores, raw ore, raw block, nugget, ingot, metal block, molten bucket.
                for (Metal metal : Metal.oreMetals()) {
                    ModBlocks.ORES.get(metal).values().forEach(output::accept);
                    output.accept(ModItems.RAW.get(metal));
                    output.accept(ModBlocks.RAW_BLOCKS.get(metal));
                    output.accept(ModItems.NUGGETS.get(metal));
                    output.accept(ModItems.INGOTS.get(metal));
                    output.accept(ModBlocks.STORAGE_BLOCKS.get(metal));
                    output.accept(ModFluids.MOLTEN.get(metal).bucket);
                }
                for (Metal metal : Metal.values()) {
                    if (metal.kind() == Metal.Kind.VANILLA) output.accept(ModFluids.MOLTEN.get(metal).bucket);
                }
                for (Metal metal : Metal.alloys()) {
                    output.accept(ModItems.NUGGETS.get(metal));
                    output.accept(ModItems.INGOTS.get(metal));
                    output.accept(ModBlocks.STORAGE_BLOCKS.get(metal));
                    output.accept(ModFluids.MOLTEN.get(metal).bucket);
                    var mix = ModItems.FUSION_MIXES.get(metal); // fusions: their mix too
                    if (mix != null) output.accept(mix);
                }
                output.accept(ModItems.COKE);
                output.accept(ModItems.BRASANIUM_DUST);
            })
            .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SMELTING = TABS.register("smelting", () -> FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.metallurgia.smelting"))
            .icon(() -> ModItems.FORGE_HEARTH.toStack())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.GUIDE_BOOK);
                output.accept(ModItems.METALWORKING_TABLE);
                output.accept(ModItems.SHAPING_TABLE);
                output.accept(ModItems.SMITHING_BENCH);
                output.accept(ModItems.ARMOR_BENCH);
                output.accept(ModItems.FORGING_ANVIL);
                // The forge: hearth, crucibles, grill on its pulley and crank, tuyere and bellows.
                output.accept(ModItems.FORGE_HEARTH);
                output.accept(ModItems.NETHERITE_HEARTH);
                ModItems.CERAMIC_CRUCIBLES.values().forEach(output::accept);
                output.accept(ModItems.REFRACTORY_BRICK);
                ModItems.REFRACTORY_CRUCIBLES.values().forEach(output::accept);
                ModItems.NETHERITE_CRUCIBLES.values().forEach(output::accept);
                output.accept(ModItems.FORGE_GRILL);
                output.accept(ModItems.FORGE_PULLEY);
                output.accept(ModItems.FORGE_CRANK);
                output.accept(ModItems.TUYERE);
                output.accept(ModItems.BELLOWS);
                output.accept(ModItems.MECHANICAL_BELLOWS);
                output.accept(ModItems.LAPIDARY_TABLE);
                output.accept(ModItems.CHISEL);
                ModItems.GEMS.values().forEach(output::accept); // rough gems
                for (Metal gem : Metal.gemOres()) ModBlocks.ORES.get(gem).values().forEach(output::accept);
                output.accept(ModItems.CRUSHER);
                output.accept(ModItems.SLAG);
                output.accept(ModItems.SLAG_BRICKS);
                ModDecor.ITEMS.values().forEach(map -> map.values().forEach(output::accept)); // decorative metalwork
                ModDisplay.ITEMS.values().forEach(output::accept); // display blocks
                ModSpecimens.SMALL_ITEMS.values().forEach(output::accept); // mineral specimens
                ModSpecimens.LARGE_ITEMS.values().forEach(output::accept); // and showcases
                ModDecor.TAPESTRY_ITEMS.values().forEach(output::accept); // wall banners
                output.accept(ModItems.MANNEQUIN);
                ModItems.ACCESSORIES.values().forEach(output::accept); // accessories
                output.accept(ModItems.ARCHERY_BENCH);
                ModItems.CRUSHED.values().forEach(output::accept);
                // Molds: refractory clay, then every shape in each of the 4 mold states.
                output.accept(ModItems.REFRACTORY_CLAY_BALL);
                parameters.holders().lookup(ModRegistries.MOLD_SHAPE).ifPresent(shapes -> {
                    var sorted = shapes.listElements()
                            .sorted(Comparator.comparingInt((Holder.Reference<MoldShape> h) -> h.value().order())
                                    .thenComparing(h -> h.key().identifier()))
                            .toList();
                    for (var mold : List.of(ModItems.UNFIRED_MOLD, ModItems.CERAMIC_MOLD, ModItems.UNFIRED_REFRACTORY_MOLD, ModItems.REFRACTORY_MOLD)) {
                        sorted.forEach(shape -> output.accept(mold.get().withShape(shape.key())));
                    }
                });
            })
            .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TOOLS = TABS.register("tools", () -> FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.metallurgia.tools"))
            .icon(() -> ModItems.SMITH_HAMMER.toStack())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.SMITH_HAMMER);
                output.accept(ModItems.TONGS);
                output.accept(ModItems.WOODEN_HANDLE);
                output.accept(ModItems.LONG_SHAFT);
                output.accept(ModItems.LEATHER_GRIP);
                forged(parameters.holders(), ForgedKind.Category.TOOL, output);
            })
            .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WEAPONS = TABS.register("weapons", () -> FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.metallurgia.weapons"))
            .icon(() -> ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack())
            .displayItems((parameters, output) -> {
                forged(parameters.holders(), ForgedKind.Category.WEAPON, output);
                forged(parameters.holders(), ForgedKind.Category.ARMOR, output);
                forged(parameters.holders(), ForgedKind.Category.GEAR, output);
                // Forged bows and crossbows in every metal with stats.
                for (Metal metal : Metal.values()) {
                    if (parameters.holders().lookup(ModRegistries.METAL_STATS).isEmpty() || ForgedStats.stats(parameters.holders(), metal) == null) continue;
                    for (var item : List.of(ModItems.FORGED_BOW.get(), ModItems.FORGED_CROSSBOW.get())) {
                        ItemStack stack = new ItemStack(item);
                        ForgedBows.apply(stack, metal, CREATIVE_PURITY, parameters.holders());
                        output.accept(stack);
                    }
                }
                for (Metal metal : Metal.values()) { // forged arrows in every metal with stats
                    if (parameters.holders().lookup(ModRegistries.METAL_STATS).isEmpty() || ForgedStats.stats(parameters.holders(), metal) == null) continue;
                    ItemStack arrows = new ItemStack(ModItems.FORGED_ARROW.get()); // creative tabs only take single items
                    ForgedArrowItem.setMetal(arrows, metal);
                    output.accept(arrows);
                }
            })
            .build());

    /** Every forged item of a category, in every metal that has stats, grouped by item. */
    private static void forged(HolderLookup.Provider registries, ForgedKind.Category category, CreativeModeTab.Output output) {
        if (registries.lookup(ModRegistries.METAL_STATS).isEmpty()) return;
        for (ForgedKind kind : ForgedKind.values()) {
            if (kind.category != category) continue;
            for (Metal metal : Metal.values()) {
                if (ForgedStats.stats(registries, metal) == null) continue;
                if (kind.isFantasy() && !metal.isLegendary()) continue; // fantasy pieces: legendary metals only
                if (!Fusions.allows(metal, kind)) continue; // fusions: their armor and 3 weapons; no Nether / End chainmail, samurai or horse armor
                ItemStack stack = ModItems.FORGED.get(kind).toStack();
                ForgedStats.apply(stack, kind, metal, CREATIVE_PURITY, false, registries);
                output.accept(stack);
            }
        }
    }

    private ModCreativeTabs() {}
}
