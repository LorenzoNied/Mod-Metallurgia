package com.metallurgia.client.render;

import com.metallurgia.forging.item.ForgedTridentEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;

/**
 * A thrown forged trident, drawn with the same model as the item (its metal, its shape, its glow),
 * pointing where it flies. The item models stand upright (tip up) in the "fixed" view, so after
 * turning like the vanilla trident (whose tip points along -Y) the model is turned upside down.
 */
public class ForgedTridentRenderer extends EntityRenderer<ForgedTridentEntity, ForgedTridentRenderer.State> {
    /** The "fixed" view draws weapons at 0.65; in third person poles are drawn at 0.85 (tools/pike_v15.py): same size as in the hand. */
    private static final float SCALE = 0.85F / 0.65F;
    /**
     * How far (in blocks) the middle of the model sits behind the entity, so the prongs, not the middle of the
     * long shaft, are where it hits (like the vanilla trident, whose model starts at its tip). Tune it in game.
     */
    private static final float BACK = 1.3F;

    private final ItemModelResolver itemModelResolver;

    public ForgedTridentRenderer(EntityRendererProvider.Context context) {
        super(context);
        itemModelResolver = context.getItemModelResolver();
    }

    public static class State extends EntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float xRot;
        public float yRot;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ForgedTridentEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.yRot = entity.getYRot(partialTicks);
        state.xRot = entity.getXRot(partialTicks);
        itemModelResolver.updateForNonLiving(state.item, entity.item(), ItemDisplayContext.FIXED, entity);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        // Same turn as the vanilla trident: afterwards -Y points where it flies.
        poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, state.xRot + 90.0F);
        // Upside down: the tip of the upright item model now points where it flies (-Y).
        poseStack.rotateDegrees(Axis.ZP, 180.0F);
        poseStack.translate(0.0F, -BACK, 0.0F);
        poseStack.scale(SCALE, SCALE, SCALE);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(ForgedTridentEntity entity, float partialTicks) {
        return super.getBoundingBoxForCulling(entity, partialTicks).inflate(1.5);
    }
}
