package com.metallurgia.client;

import com.metallurgia.forging.Temper;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModEntities;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Client setup of the later smithing mechanics (forged arrows, temper colors...). A second "client" entrypoint next to MetallurgiaClient. */
public class MechanicsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.FORGED_ARROW.get(), ForgedArrowRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(com.metallurgia.registry.ModBlockEntities.DISPLAY.get(), DisplayRenderer::new);
        DisplayHud.register();
        AccessoryParticles.register();
        EntityRendererRegistry.register(ModEntities.HEAVY_THROWN.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(com.metallurgia.registry.ModBlockEntities.KINETIC.get(), KineticRenderer::new);
        // Accessories: their effects are drawn around every player.
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof net.minecraft.client.renderer.entity.player.AvatarRenderer<?> avatar) {
                helper.register(new AccessoryLayer((net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel>) (Object) avatar));
            }
        });
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(com.metallurgia.registry.ModBlockEntities.SMITHING_BENCH.get(), SmithingBenchRenderer::new);
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            // Temper: changing color (with a hint to lock it), or the locked color and what it does.
            Long start = stack.get(ModDataComponents.TEMPER_START.get());
            var level = Minecraft.getInstance().level;
            if (start != null && level != null) {
                lines.add(Component.translatable("tooltip.metallurgia.tempering", Temper.at(start, level.getGameTime()).displayName()));
                lines.add(Component.translatable("tooltip.metallurgia.tempering.hint").withStyle(ChatFormatting.DARK_GRAY));
            }
            String forger = stack.get(ModDataComponents.FORGER.get());
            if (forger != null) lines.add(Component.translatable("tooltip.metallurgia.forger", forger).withStyle(ChatFormatting.GRAY));
            Temper temper = stack.get(ModDataComponents.TEMPER.get());
            if (temper != null) {
                lines.add(Component.translatable("tooltip.metallurgia.temper", temper.displayName(),
                        Math.round(temper.statBonus() * 100), Math.round(temper.durabilityBonus() * 100)));
            }
        });
    }
}
