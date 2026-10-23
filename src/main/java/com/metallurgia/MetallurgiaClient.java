package com.metallurgia;

import com.metallurgia.casting.Heat;
import com.metallurgia.client.BlowerRenderer;
import com.metallurgia.client.CastingMoldRenderer;
import com.metallurgia.client.FurnaceMetalRenderer;
import com.metallurgia.client.MetalworkingScreen;
import com.metallurgia.client.HeatingSlabRenderer;
import com.metallurgia.client.ForgingAnvilRenderer;
import com.metallurgia.client.ForgingScreen;
import com.metallurgia.client.FurnaceScreen;
import com.metallurgia.client.GuideScreen;
import com.metallurgia.client.ShapingTableScreen;
import com.metallurgia.client.SmithingBenchScreen;
import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.forging.Quality;
import com.metallurgia.guide.OpenGuidePayload;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModEntities;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModMenus;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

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
        modEventBus.addListener(MetallurgiaClient::registerRenderers);
        // When the server says "open the manual", open the book screen.
        modEventBus.addListener((RegisterClientPayloadHandlersEvent event) -> event.register(OpenGuidePayload.TYPE,
                (payload, context) -> Minecraft.getInstance().gui.setScreen(new GuideScreen(payload))));
        NeoForge.EVENT_BUS.addListener(MetallurgiaClient::addHeatTooltip);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CASTING_MOLD.get(), context -> new CastingMoldRenderer());
        event.registerBlockEntityRenderer(ModBlockEntities.FORGING_ANVIL.get(), ForgingAnvilRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.HEATING_SLAB.get(), HeatingSlabRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BLOWER.get(), context -> new BlowerRenderer());
        event.registerBlockEntityRenderer(ModBlockEntities.FURNACE_CONTROLLER.get(), context -> new FurnaceMetalRenderer());
        event.registerEntityRenderer(ModEntities.THROWING_KNIFE.get(), ThrownItemRenderer::new);
    }

    /** Hot pieces show their current temperature (calculated from the world clock). */
    private static void addHeatTooltip(ItemTooltipEvent event) {
        Heat heat = event.getItemStack().get(ModDataComponents.HEAT.get());
        if (heat != null && event.getEntity() != null) {
            int temperature = heat.temperature(event.getEntity().level().getGameTime());
            event.getToolTip().add(Component.translatable("tooltip.metallurgia.temperature", temperature).withStyle(ChatFormatting.GOLD));
        }
        // Forged pieces and items: quality from purity, and whether they were quenched.
        Integer purity = event.getItemStack().get(ModDataComponents.PURITY.get());
        if (purity != null) {
            event.getToolTip().add(Component.translatable("tooltip.metallurgia.quality", Quality.of(purity).displayName(), purity));
        }
        if (Boolean.TRUE.equals(event.getItemStack().get(ModDataComponents.QUENCHED.get()))) {
            event.getToolTip().add(Component.translatable("tooltip.metallurgia.quenched").withStyle(ChatFormatting.BLUE));
        }
        Integer streak = event.getItemStack().get(ModDataComponents.BEST_STREAK.get());
        if (streak != null && streak > 0) {
            event.getToolTip().add(Component.translatable("tooltip.metallurgia.streak", streak, Math.min(15, streak)).withStyle(ChatFormatting.YELLOW));
        }
        if (purity != null && Quality.of(purity) == Quality.MASTERWORK && event.getItemStack().getItem() instanceof com.metallurgia.forging.ForgedItem) {
            event.getToolTip().add(Component.translatable("tooltip.metallurgia.masterwork").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        // Hammers: what they do on the anvil.
        if (event.getEntity() != null && com.metallurgia.forging.SmithHammerItem.isHammer(event.getItemStack())) {
            var bonus = com.metallurgia.forging.SmithHammerItem.bonus(event.getItemStack(), event.getEntity().level().registryAccess());
            event.getToolTip().add(Component.translatable("tooltip.metallurgia.hammer", Math.round(bonus.zone() * 100),
                    Math.round((1 - bonus.speed()) * 100), bonus.extraPurity()).withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    /** Links each menu type to the screen class that draws it. */
    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.SHAPING_TABLE.get(), ShapingTableScreen::new);
        event.register(ModMenus.FURNACE.get(), FurnaceScreen::new);
        event.register(ModMenus.FORGING.get(), ForgingScreen::new);
        event.register(ModMenus.SMITHING_BENCH.get(), SmithingBenchScreen::new);
        event.register(ModMenus.METALWORKING.get(), MetalworkingScreen::new);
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
