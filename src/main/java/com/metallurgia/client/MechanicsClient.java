package com.metallurgia.client;

import com.metallurgia.client.render.AccessoryLayer;
import com.metallurgia.client.render.DisplayRenderer;
import com.metallurgia.client.render.ForgedArrowRenderer;
import com.metallurgia.client.render.ForgedTridentRenderer;
import com.metallurgia.client.render.SkillEffectRenderer;
import com.metallurgia.client.render.SmithingBenchRenderer;
import com.metallurgia.client.render.StandAccessoryLayer;
import com.metallurgia.client.render.WeaponCarryLayer;
import com.metallurgia.client.screen.DisplayHud;
import com.metallurgia.client.screen.GuideToasts;
import com.metallurgia.client.screen.SunKingTooltip;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.Temper;
import com.metallurgia.forging.item.ForgedBowItem;
import com.metallurgia.forging.item.ForgedCrossbowItem;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.guide.GuideProgress;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModEntities;
import com.metallurgia.skill.Element;
import com.metallurgia.skill.Signatures;
import com.metallurgia.skill.ToolSkills;
import com.metallurgia.skill.WeaponSkills;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;

/** Client setup of the later smithing mechanics (forged arrows, temper colors...). A second "client" entrypoint next to MetallurgiaClient. */
public class MechanicsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        com.metallurgia.client.ClientRegs.entity(ModEntities.FORGED_ARROW.get(), ForgedArrowRenderer::new);
        com.metallurgia.client.ClientRegs.entity(ModEntities.FORGED_TRIDENT.get(), ForgedTridentRenderer::new);
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.DISPLAY.get(), DisplayRenderer::new);
        DisplayHud.register();
        // Smith's Manual: a toast when a material gets its page.
        ClientPlayNetworking.registerGlobalReceiver(GuideProgress.ToastPayload.TYPE, (payload, context) -> {
            GuideToasts.show(context.client(), payload); // a new material, recipe or step in the Smith's Manual
        });
        ArmorParticleVisuals.register();
        com.metallurgia.client.ClientRegs.entity(ModEntities.SKILL_EFFECT.get(), SkillEffectRenderer::new);
        com.metallurgia.client.ClientRegs.entity(ModEntities.SKILL_PROJECTILE.get(), SkillEffectRenderer::new);
        ForgeClient.register(); // the forge: hearths with their embers, crucibles, the grill
        // The looks (hair, capes and wings) are drawn on every player and on armor stands.
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof ArmorStandRenderer stand) {
                helper.register(new StandAccessoryLayer(stand));
            }
            if (renderer instanceof AvatarRenderer<?> avatar) {
                @SuppressWarnings("unchecked") // every avatar renderer draws an AvatarRenderState with a PlayerModel
                var parent = (RenderLayerParent<AvatarRenderState, PlayerModel>) (Object) avatar;
                helper.register(new AccessoryLayer(parent));
                helper.register(new WeaponCarryLayer(parent, context));
            }
        });
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.SMITHING_BENCH.get(), SmithingBenchRenderer::new);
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
            var element = Element.of(metal);
            Component elementName = Component.translatable("element.metallurgia." + element.id);
            if (stack.getItem() instanceof ForgedItem forged) {
                var kind = forged.kind();
                if (WeaponSkills.hasSkill(kind) && kind != ForgedKind.SCEPTER) {
                    lines.add(Component.translatable("tooltip.metallurgia.skill",
                            Component.translatable(WeaponSkills.skillKey(kind)), elementName).withStyle(ChatFormatting.AQUA));
                }
                Component area = level == null ? null : ToolSkills.areaTooltip(level, stack, kind);
                if (area != null) lines.add(area.copy().withStyle(ChatFormatting.AQUA));
            }
            if (stack.getItem() instanceof ForgedBowItem) {
                lines.add(Component.translatable("tooltip.metallurgia.bow_charge", elementName).withStyle(ChatFormatting.AQUA));
            }
            if (stack.getItem() instanceof ForgedCrossbowItem) {
                lines.add(Component.translatable("tooltip.metallurgia.skill", Component.translatable("skill.metallurgia.crossbow"), elementName).withStyle(ChatFormatting.AQUA));
            }
            String signature = Signatures.key(metal);
            if (signature != null && (stack.getItem() instanceof ForgedItem f && f.kind().category != ForgedKind.Category.ARMOR
                    || stack.getItem() instanceof ForgedBowItem)) {
                lines.add(Component.translatable("tooltip.metallurgia.signature", Component.translatable(signature)).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            if (Boolean.TRUE.equals(stack.get(ModDataComponents.SUN_KING.get()))) SunKingTooltip.animate(lines);
            var trait = stack.get(ModDataComponents.FORGE_TRAIT.get());
            if (trait != null) lines.add(Component.translatable("tooltip.metallurgia.trait", trait.displayName(), trait.description()).withStyle(ChatFormatting.GOLD));
            Temper temper = stack.get(ModDataComponents.TEMPER.get());
            if (temper != null) {
                lines.add(Component.translatable("tooltip.metallurgia.temper", temper.displayName(),
                        Math.round(temper.statBonus() * 100), Math.round(temper.durabilityBonus() * 100)));
            }
        });
    }
}
