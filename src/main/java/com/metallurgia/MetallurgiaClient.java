package com.metallurgia;

import com.metallurgia.client.FurnaceScreen;
import com.metallurgia.client.ShapingTableScreen;
import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModMenus;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;

/**
 * Client-only entry point. Because of dist = Dist.CLIENT, this class is never loaded
 * on a dedicated server, so it is the safe place for rendering, screens and
 * other code that touches client classes (net.minecraft.client.*).
 */
@Mod(value = Metallurgia.MODID, dist = Dist.CLIENT)
public class MetallurgiaClient {
    // One grayscale animated texture pair shared by every molten metal; the color comes from the tint.
    private static final Material STILL = new Material(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/molten_metal_still"));
    private static final Material FLOW = new Material(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/molten_metal_flow"));

    public MetallurgiaClient(IEventBus modEventBus, ModContainer container) {
        modEventBus.addListener(MetallurgiaClient::registerFluidModels);
        modEventBus.addListener(MetallurgiaClient::registerScreens);
    }

    /** Links each menu type to the screen class that draws it. */
    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.SHAPING_TABLE.get(), ShapingTableScreen::new);
        event.register(ModMenus.FURNACE.get(), FurnaceScreen::new);
    }

    /** Tells the renderer which textures and color to use for each molten fluid. */
    private static void registerFluidModels(RegisterFluidModelsEvent event) {
        for (MoltenMetal molten : ModFluids.MOLTEN.values()) {
            int argb = 0xFF000000 | molten.metal.color(); // fully opaque
            event.register(new FluidModel.Unbaked(STILL, FLOW, null, FluidTintSources.constant(argb)),
                    molten.source, molten.flowing);
        }
    }
}
