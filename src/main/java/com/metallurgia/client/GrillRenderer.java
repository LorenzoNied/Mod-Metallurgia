package com.metallurgia.client;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.forge.GrillBlockEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the crucible in the middle of the grill and the pieces lying at its corners. */
public class GrillRenderer implements BlockEntityRenderer<GrillBlockEntity, GrillRenderer.State> {
    private static final float TOP = 2 / 16F;
    private static final float[][] CORNERS = {{3.5F, 3.5F}, {12.5F, 3.5F}, {3.5F, 12.5F}, {12.5F, 12.5F}};

    public static class State extends BlockEntityRenderState {
        final List<ItemStackRenderState> pieces = new ArrayList<>();
        final CrucibleRenderer.View crucible = new CrucibleRenderer.View();
    }

    private final ItemModelResolver resolver;

    public GrillRenderer(BlockEntityRendererProvider.Context context) {
        this.resolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GrillBlockEntity grill, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(grill, state, partialTicks, cameraPosition, breakProgress);
        state.pieces.clear();
        int seed = 0;
        for (ItemStack piece : grill.pieces()) {
            ItemStackRenderState item = new ItemStackRenderState();
            resolver.updateForTopItem(item, piece, ItemDisplayContext.FIXED, grill.getLevel(), null, seed++);
            state.pieces.add(item);
        }
        CrucibleRenderer.extract(grill.getLevel(), grill.crucible(), resolver, state.crucible);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.pieces.size() && i < CORNERS.length; i++) {
            pose.pushPose();
            pose.translate(CORNERS[i][0] / 16F, TOP + 0.01F, CORNERS[i][1] / 16F);
            pose.rotateDegrees(Axis.YP, 45 + i * 90);
            pose.rotateDegrees(Axis.XP, 90);
            pose.scale(0.38F, 0.38F, 0.38F);
            state.pieces.get(i).submit(pose, collector, ForgeDraw.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        if (state.crucible.present) {
            pose.pushPose();
            pose.translate(0.5, TOP, 0.5);
            CrucibleRenderer.draw(state.crucible, pose, collector, state.lightCoords);
            pose.popPose();
        }
    }
}
