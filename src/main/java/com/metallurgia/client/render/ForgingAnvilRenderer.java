package com.metallurgia.client.render;

import com.metallurgia.forging.station.ForgingAnvilBlockEntity;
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

/** Shows the piece lying flat on top of the forging anvil (like items on a campfire). */
public class ForgingAnvilRenderer implements BlockEntityRenderer<ForgingAnvilBlockEntity, ForgingAnvilRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        boolean hasItem;
    }

    public ForgingAnvilRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ForgingAnvilBlockEntity anvil, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(anvil, state, partialTicks, cameraPosition, breakProgress);
        state.hasItem = !anvil.piece().isEmpty();
        if (state.hasItem) {
            itemModelResolver.updateForTopItem(state.item, anvil.piece(), ItemDisplayContext.FIXED, anvil.getLevel(), null, 0);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.hasItem) return;
        poseStack.pushPose();
        poseStack.translate(0.5, 10.5 / 16.0, 0.5);
        poseStack.rotateDegrees(Axis.XP, 90.0F);
        poseStack.scale(0.6F, 0.6F, 0.6F);
        state.item.submit(poseStack, collector, 15728880, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
