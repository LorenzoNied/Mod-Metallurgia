package com.metallurgia.client;

import com.metallurgia.furnace.HeatingSlabBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Shows the piece lying flat on the heating slab, glowing while hot (full brightness), or the crucible standing on it. */
public class HeatingSlabRenderer implements BlockEntityRenderer<HeatingSlabBlockEntity, HeatingSlabRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        boolean hasItem;
        final CrucibleRenderer.View crucible = new CrucibleRenderer.View();
    }

    public HeatingSlabRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HeatingSlabBlockEntity slab, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(slab, state, partialTicks, cameraPosition, breakProgress);
        state.hasItem = !slab.piece().isEmpty();
        if (state.hasItem) {
            itemModelResolver.updateForTopItem(state.item, slab.piece(), ItemDisplayContext.FIXED, slab.getLevel(), null, 0);
        }
        CrucibleRenderer.extract(slab.getLevel(), slab.crucible(), itemModelResolver, state.crucible);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.crucible.present) {
            poseStack.pushPose();
            poseStack.translate(0.5, 8 / 16.0, 0.5);
            CrucibleRenderer.draw(state.crucible, poseStack, collector, state.lightCoords);
            poseStack.popPose();
        }
        if (!state.hasItem) return;
        poseStack.pushPose();
        poseStack.translate(0.5, 8.5 / 16.0, 0.5);
        poseStack.rotateDegrees(Axis.XP, 90.0F);
        poseStack.scale(0.6F, 0.6F, 0.6F);
        state.item.submit(poseStack, collector, 15728880, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
