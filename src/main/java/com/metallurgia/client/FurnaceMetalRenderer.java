package com.metallurgia.client;

import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.FurnaceControllerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the molten metal inside a working furnace: a glowing surface over the whole interior
 * that rises as the tank fills, in the colors of the metals mixed by amount.
 * The data comes from the controller's block updates (see FurnaceControllerBlockEntity#updateView).
 */
public class FurnaceMetalRenderer implements BlockEntityRenderer<FurnaceControllerBlockEntity, FurnaceMetalRenderer.State> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/molten_metal_still.png");
    private static final float V_FRAME = 1F / 32F;
    private static final int FULL_BRIGHT = 15728880;
    private static final float INSET = 0.01F; // keeps the surface off the walls (no flicker)

    public static class State extends BlockEntityRenderState {
        int[] box = new int[0];
        float fill;
        int color;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FurnaceControllerBlockEntity furnace, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(furnace, state, partialTicks, cameraPosition, breakProgress);
        state.box = furnace.view();
        state.fill = furnace.viewFill();
        state.color = 0xFF000000 | furnace.viewColor();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int[] b = state.box;
        if (b.length != 6 || state.fill <= 0) return;
        float x0 = b[0] + INSET, z0 = b[2] + INSET, x1 = b[3] + 1 - INSET, z1 = b[5] + 1 - INSET;
        float y0 = b[1];
        float y = y0 + Math.max(1 / 16F, (b[4] + 1 - y0) * state.fill);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(TEXTURE), (pose, buffer) -> {
            // Top surface, one quad per block so the texture keeps its scale.
            for (int x = b[0]; x <= b[3]; x++) {
                for (int z = b[2]; z <= b[5]; z++) {
                    float ax = Math.max(x, x0), az = Math.max(z, z0), bx = Math.min(x + 1, x1), bz = Math.min(z + 1, z1);
                    vertex(pose, buffer, ax, y, az, 0, 0, state.color, 0, 1, 0);
                    vertex(pose, buffer, ax, y, bz, 0, V_FRAME, state.color, 0, 1, 0);
                    vertex(pose, buffer, bx, y, bz, 1, V_FRAME, state.color, 0, 1, 0);
                    vertex(pose, buffer, bx, y, az, 1, 0, state.color, 0, 1, 0);
                }
            }
        });
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v,
                               int color, float nx, float ny, float nz) {
        buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }

    /** The metal is drawn in the furnace interior, outside the controller block: widen the culling box. */
    @Override
    public AABB getRenderBoundingBox(FurnaceControllerBlockEntity furnace) {
        return new AABB(furnace.getBlockPos()).inflate(5);
    }
}
