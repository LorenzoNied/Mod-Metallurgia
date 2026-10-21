package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;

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
                // Buckets of molten vanilla metals and alloys.
                for (Metal metal : Metal.values()) {
                    if (metal.kind() != Metal.Kind.ORE) {
                        output.accept(ModFluids.MOLTEN.get(metal).bucket);
                    }
                }
            })
            .build());

    private ModCreativeTabs() {}
}
