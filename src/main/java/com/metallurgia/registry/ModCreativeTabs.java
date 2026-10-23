package com.metallurgia.registry;

import java.util.Comparator;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldShape;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The "Metallurgia" tab in the creative inventory. */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Metallurgia.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> METALLURGIA = TABS.register("metallurgia", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.metallurgia"))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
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
                // Molten vanilla metals.
                for (Metal metal : Metal.values()) {
                    if (metal.kind() == Metal.Kind.VANILLA) output.accept(ModFluids.MOLTEN.get(metal).bucket);
                }
                // Alloys: nugget, ingot, block and molten bucket.
                for (Metal metal : Metal.alloys()) {
                    output.accept(ModItems.NUGGETS.get(metal));
                    output.accept(ModItems.INGOTS.get(metal));
                    output.accept(ModBlocks.STORAGE_BLOCKS.get(metal));
                    output.accept(ModFluids.MOLTEN.get(metal).bucket);
                }
                // Molds: the table, the refractory clay, then every shape in each of the 4 mold states.
                output.accept(ModItems.GUIDE_BOOK);
                // Furnace blocks and materials.
                output.accept(ModItems.FURNACE_CLAY);
                output.accept(ModItems.FURNACE_BRICK);
                output.accept(ModItems.FURNACE_BRICKS);
                output.accept(ModItems.CRACKED_FURNACE_BRICKS);
                output.accept(ModItems.FURNACE_CONTROLLER);
                output.accept(ModItems.FIREBOX);
                output.accept(ModItems.COKE);
                output.accept(ModItems.BRASANIUM_DUST);
                for (var item : java.util.List.of(ModItems.CRACKED_BRICKS, ModItems.REFRACTORY_BRICK, ModItems.REFRACTORY_BRICKS,
                        ModItems.CRACKED_REFRACTORY_BRICKS, ModItems.NETHER_BASALT_BRICKS, ModItems.CRACKED_NETHER_BASALT_BRICKS,
                        ModItems.ASTRAL_BRICK, ModItems.ASTRAL_BRICKS, ModItems.CRACKED_ASTRAL_BRICKS)) {
                    output.accept(item);
                }
                output.accept(ModItems.BELLOWS);
                output.accept(ModItems.MECHANICAL_BELLOWS);
                output.accept(ModItems.BLOWER);
                output.accept(ModItems.HEATING_SLAB);
                output.accept(ModItems.COAL_DUST);
                output.accept(ModItems.SMITHING_BENCH);
                output.accept(ModItems.FORGING_ANVIL);
                output.accept(ModItems.SMITH_HAMMER);
                // Casting.
                output.accept(ModItems.FAUCET);
                output.accept(ModItems.TONGS);
                output.accept(ModItems.SHAPING_TABLE);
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

    private ModCreativeTabs() {}
}
