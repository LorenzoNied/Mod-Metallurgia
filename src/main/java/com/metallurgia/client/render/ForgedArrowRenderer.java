package com.metallurgia.client.render;

import com.metallurgia.forging.item.ForgedArrowEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;

/** Flight and embedded arrows use the actual item's mesh, atlas and effects. */
public class ForgedArrowRenderer extends EntityRenderer<ForgedArrowEntity, ForgedArrowRenderer.State> {
    private final ItemModelResolver resolver;
    public ForgedArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
        resolver = context.getItemModelResolver();
    }
    public static class State extends ArrowRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(ForgedArrowEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.xRot = entity.getXRot(partialTick);
        state.yRot = entity.getYRot(partialTick);
        state.shake = entity.shakeTime - partialTick;
        resolver.updateForNonLiving(state.item, entity.visualItem(), ItemDisplayContext.NONE, entity);
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, state.yRot - 90F);
        pose.rotateDegrees(Axis.ZP, state.xRot);
        if (state.shake > 0) pose.rotateDegrees(Axis.ZP, -Mth.sin(state.shake * 3F) * state.shake);
        pose.rotateDegrees(Axis.ZP, -90F);
        pose.scale(.9F, .9F, .9F);
        // The shared model tip at (8,8,8) coincides with the entity hit position.
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
    @Override protected AABB getBoundingBoxForCulling(ForgedArrowEntity entity, float partialTick) {
        return super.getBoundingBoxForCulling(entity, partialTick).inflate(3);
    }
}
