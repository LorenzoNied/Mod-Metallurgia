package com.metallurgia.mixin.client;

import com.metallurgia.client.HorseArmorVisuals;
import com.metallurgia.client.mesh.HorseArmorRelief;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Keep vanilla horse fitting/animation; select the forged material's equipment texture. */
@Mixin(SimpleEquipmentLayer.class)
public abstract class HorseArmorLayerMixin {
    @Shadow @Final private EquipmentClientInfo.LayerType layer;

    @ModifyVariable(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
            at = @At("STORE"), ordinal = 0)
    private ItemStack metallurgia$horseTexture(ItemStack equipment) {
        return layer == EquipmentClientInfo.LayerType.HORSE_BODY ? HorseArmorVisuals.forRender(equipment) : equipment;
    }

    @ModifyVariable(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
            at = @At("STORE"), ordinal = 0)
    private EntityModel<?> metallurgia$horseRelief(EntityModel<?> model, PoseStack poseStack,
            SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
        if (layer != EquipmentClientInfo.LayerType.HORSE_BODY || !(state instanceof EquineRenderState horse)) return model;
        return HorseArmorRelief.model(model, horse.bodyArmorItem, state);
    }
}
