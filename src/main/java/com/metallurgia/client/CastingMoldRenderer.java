package com.metallurgia.client;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.metal.Metal;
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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws what happens inside a placed mold:
 * - the metal surface rising while it fills (in the metal's color),
 * - glowing orange while the piece is hot, darker once cold,
 * - a thin stream of metal from the faucet above while it pours.
 *
 * Minecraft 26.x renders in two steps: extractRenderState copies the data the drawing needs
 * from the block entity (this can run on another thread), then submit draws from that copy.
 */
public class CastingMoldRenderer implements BlockEntityRenderer<CastingMoldBlockEntity, CastingMoldRenderer.State> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/molten_metal_still.png");
    private static final float V_FRAME = 1F / 32F;   // the texture is a strip of 32 animation frames; use the first
    private static final int FULL_BRIGHT = 15728880; // glowing metal ignores darkness
    private static final float FLOOR = 1F / 16F;
    private static final float DEPTH = 3.5F / 16F;   // the mold cavity is 3.5 pixels deep

    public static class State extends BlockEntityRenderState {
        float fill;
        int color;
        boolean pouring;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CastingMoldBlockEntity mold, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(mold, state, partialTicks, cameraPosition, breakProgress);
        Metal metal = mold.metal();
        state.fill = mold.fillFraction();
        state.pouring = mold.isPouring() && metal != null;
        int base = metal == null ? 0xFFFFFF : metal.color();
        state.color = 0xFF000000 | switch (mold.phase()) {
            case SOLIDIFYING -> mix(base, 0xFFB040, 0.6F);
            case HOT -> mix(base, 0xFF7020, 0.5F);
            case COLD -> mix(base, 0x000000, 0.25F);
            default -> base;
        };
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float surface = FLOOR + DEPTH * state.fill;
        if (state.fill > 0) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(TEXTURE), (pose, buffer) ->
                    quadUp(pose, buffer, 2 / 16F, surface, 2 / 16F, 14 / 16F, 14 / 16F, state.color));
        }
        if (state.pouring) {
            // From the faucet spout (in the block above) down to the metal surface.
            float top = 1F + 6 / 16F;
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(TEXTURE), (pose, buffer) ->
                    column(pose, buffer, 7 / 16F, 9 / 16F, surface, top, state.color));
        }
    }

    private static void quadUp(PoseStack.Pose pose, VertexConsumer buffer, float x0, float y, float z0, float x1, float z1, int color) {
        vertex(pose, buffer, x0, y, z0, 0, 0, color, 0, 1, 0);
        vertex(pose, buffer, x0, y, z1, 0, V_FRAME, color, 0, 1, 0);
        vertex(pose, buffer, x1, y, z1, 1, V_FRAME, color, 0, 1, 0);
        vertex(pose, buffer, x1, y, z0, 1, 0, color, 0, 1, 0);
    }

    /** The four sides of a thin vertical box. */
    private static void column(PoseStack.Pose pose, VertexConsumer buffer, float a, float b, float y0, float y1, int color) {
        float v = V_FRAME * (y1 - y0);
        // north (z = a), south (z = b), west (x = a), east (x = b)
        vertex(pose, buffer, b, y0, a, 0, v, color, 0, 0, -1);
        vertex(pose, buffer, a, y0, a, 0.125F, v, color, 0, 0, -1);
        vertex(pose, buffer, a, y1, a, 0.125F, 0, color, 0, 0, -1);
        vertex(pose, buffer, b, y1, a, 0, 0, color, 0, 0, -1);

        vertex(pose, buffer, a, y0, b, 0, v, color, 0, 0, 1);
        vertex(pose, buffer, b, y0, b, 0.125F, v, color, 0, 0, 1);
        vertex(pose, buffer, b, y1, b, 0.125F, 0, color, 0, 0, 1);
        vertex(pose, buffer, a, y1, b, 0, 0, color, 0, 0, 1);

        vertex(pose, buffer, a, y0, a, 0, v, color, -1, 0, 0);
        vertex(pose, buffer, a, y0, b, 0.125F, v, color, -1, 0, 0);
        vertex(pose, buffer, a, y1, b, 0.125F, 0, color, -1, 0, 0);
        vertex(pose, buffer, a, y1, a, 0, 0, color, -1, 0, 0);

        vertex(pose, buffer, b, y0, b, 0, v, color, 1, 0, 0);
        vertex(pose, buffer, b, y0, a, 0.125F, v, color, 1, 0, 0);
        vertex(pose, buffer, b, y1, a, 0.125F, 0, color, 1, 0, 0);
        vertex(pose, buffer, b, y1, b, 0, 0, color, 1, 0, 0);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v,
                               int color, float nx, float ny, float nz) {
        buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
