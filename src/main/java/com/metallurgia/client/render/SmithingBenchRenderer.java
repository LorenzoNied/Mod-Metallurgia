package com.metallurgia.client.render;

import com.metallurgia.client.WorkFocus;
import com.metallurgia.forging.station.SmithingBenchBlockEntity;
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

/** Shows the parts lying on top of the smithing bench, spread out in a 3x3 layout. */
public class SmithingBenchRenderer implements BlockEntityRenderer<SmithingBenchBlockEntity, SmithingBenchRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState[] items = new ItemStackRenderState[SmithingBenchBlockEntity.MAX_PARTS];
        int count;

        State() {
            for (int i = 0; i < items.length; i++) items[i] = new ItemStackRenderState();
        }
    }

    public SmithingBenchRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SmithingBenchBlockEntity bench, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(bench, state, partialTicks, cameraPosition, breakProgress);
        // While the smith assembles on this bench, the minigame draws the parts itself.
        state.count = WorkFocus.hidesBench(bench.getBlockPos()) ? 0 : bench.parts().size();
        for (int i = 0; i < state.count; i++) {
            itemModelResolver.updateForTopItem(state.items[i], bench.parts().get(i), ItemDisplayContext.FIXED, bench.getLevel(), null, i);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.count; i++) {
            pose.pushPose();
            // The first part (usually the blade or head) in the middle, the others around it.
            int[][] spots = {{1, 1}, {0, 1}, {2, 1}, {1, 0}, {1, 2}, {0, 0}, {2, 0}, {0, 2}, {2, 2}};
            pose.translate(0.2 + spots[i][0] * 0.3, 1.01 + i * 0.002, 0.2 + spots[i][1] * 0.3);
            pose.rotateDegrees(Axis.XP, 90.0F);
            float scale = i == 0 ? 0.55F : 0.35F;
            pose.scale(scale, scale, scale);
            state.items[i].submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
