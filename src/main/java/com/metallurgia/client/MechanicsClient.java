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
        // Smith's Manual: a toast when a material gets its page.
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(com.metallurgia.guide.GuideProgress.ToastPayload.TYPE, (payload, context) -> {
            Component what = payload.kind().equals("material") ? Component.translatable("metal.metallurgia." + payload.id())
                    : Component.translatable("guide.metallurgia." + payload.id() + ".title");
            net.minecraft.client.gui.components.toasts.SystemToast.addOrUpdate(context.client().gui.toastManager(),
                    net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                    Component.translatable("guide.metallurgia.toast.title"), Component.translatable("guide.metallurgia.toast.material", what));
        });
        AccessoryParticles.register();
        EntityRendererRegistry.register(ModEntities.SKILL_EFFECT.get(), SkillEffectRenderer::new);
        EntityRendererRegistry.register(ModEntities.SKILL_PROJECTILE.get(), SkillEffectRenderer::new);
        EntityRendererRegistry.register(ModEntities.HEAVY_THROWN.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(com.metallurgia.registry.ModBlockEntities.KINETIC.get(), KineticRenderer::new);
        // Accessories: their effects are drawn around every player.
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof net.minecraft.client.renderer.entity.ArmorStandRenderer stand) {
                helper.register(new StandAccessoryLayer(stand));
            }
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
            // Weapon skills, the bow's charged shot, the tools' area mining and the exclusive power of magic materials.
            var metal = stack.get(ModDataComponents.CAST_METAL.get());
            var element = com.metallurgia.skill.Element.of(metal);
            Component elementName = Component.translatable("element.metallurgia." + element.id);
            if (stack.getItem() instanceof com.metallurgia.forging.ForgedItem forged) {
                var kind = forged.kind();
                if (com.metallurgia.skill.WeaponSkills.hasSkill(kind) && kind != com.metallurgia.forging.ForgedKind.SCEPTER) {
                    lines.add(Component.translatable("tooltip.metallurgia.skill",
                            Component.translatable(com.metallurgia.skill.WeaponSkills.skillKey(kind)), elementName).withStyle(ChatFormatting.AQUA));
                }
                if (kind.category == com.metallurgia.forging.ForgedKind.Category.TOOL && kind != com.metallurgia.forging.ForgedKind.TONGS
                        && kind != com.metallurgia.forging.ForgedKind.HAMMER) {
                    lines.add(Component.translatable("tooltip.metallurgia.tool_area").withStyle(ChatFormatting.AQUA));
                }
            }
            if (stack.getItem() instanceof com.metallurgia.forging.ForgedBowItem) {
                lines.add(Component.translatable("tooltip.metallurgia.bow_charge", elementName).withStyle(ChatFormatting.AQUA));
            }
            if (stack.getItem() instanceof com.metallurgia.forging.ForgedCrossbowItem) {
                lines.add(Component.translatable("tooltip.metallurgia.skill", Component.translatable("skill.metallurgia.crossbow"), elementName).withStyle(ChatFormatting.AQUA));
            }
            String signature = com.metallurgia.skill.Signatures.key(metal);
            if (signature != null && (stack.getItem() instanceof com.metallurgia.forging.ForgedItem f && f.kind().category != com.metallurgia.forging.ForgedKind.Category.ARMOR
                    || stack.getItem() instanceof com.metallurgia.forging.ForgedBowItem)) {
                lines.add(Component.translatable("tooltip.metallurgia.signature", Component.translatable(signature)).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            Temper temper = stack.get(ModDataComponents.TEMPER.get());
            if (temper != null) {
                lines.add(Component.translatable("tooltip.metallurgia.temper", temper.displayName(),
                        Math.round(temper.statBonus() * 100), Math.round(temper.durabilityBonus() * 100)));
            }
        });
    }
}
