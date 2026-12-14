package com.metallurgia.client.render;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastingMoldBlock;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.client.mesh.MoldCavities;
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
 * Draws a placed mold in 3D with the real shape of its cavity:
 * - the clay walls around the cavity (the block model is only the floor), built pixel by pixel
 *   from the mold texture (see {@link MoldCavities}),
 * - the metal rising inside the cavity while it fills (in the metal's color),
 * - glowing orange while the piece is hot, darker once cold,
 * - a thin stream of metal from the faucet above while it pours.
 *
 * Minecraft 26.x renders in two steps: extractRenderState copies the data the drawing needs
 * from the block entity (this can run on another thread), then submit draws from that copy.
 */
public class CastingMoldRenderer implements BlockEntityRenderer<CastingMoldBlockEntity, CastingMoldRenderer.State> {
    private static final Identifier METAL = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/molten_metal_still.png");
    private static final Identifier CERAMIC = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/ceramic_mold_side.png");
    private static final Identifier REFRACTORY = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/refractory_mold_side.png");
    private static final float V_FRAME = 1F / 32F;   // the metal texture is a strip of 32 animation frames; use the first
    private static final int FULL_BRIGHT = 15728880; // glowing metal ignores darkness
    private static final float P = 1F / 16F;         // one pixel
    private static final float FLOOR = P;
    private static final float TOP = 5 * P;          // the walls are 4 pixels high

    public static class State extends BlockEntityRenderState {
        float fill;
        int color;
        boolean pouring;
        boolean refractory;
        boolean[][] cavity = new boolean[16][16];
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
        state.refractory = mold.getBlockState().hasProperty(CastingMoldBlock.REFRACTORY) && mold.getBlockState().getValue(CastingMoldBlock.REFRACTORY);
        state.cavity = mold.shape() == null ? new boolean[16][16] : MoldCavities.get(mold.shape());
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
        boolean[][] cavity = state.cavity;
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(state.refractory ? REFRACTORY : CERAMIC), (pose, buffer) -> {
            for (int z = 1; z < 15; z++) {
                for (int x = 1; x < 15; x++) {
                    if (cavity[z][x]) continue;
                    float x0 = x * P, z0 = z * P, x1 = x0 + P, z1 = z0 + P;
                    // Top of the wall (texture pixel = grid pixel).
                    quad(pose, buffer, x0, TOP, z0, x0, TOP, z1, x1, TOP, z1, x1, TOP, z0, x0, z0, P, P, light, 0, 1, 0);
                    // Side faces where the neighbour is hollow or outside the mold.
                    if (open(cavity, x, z - 1)) quad(pose, buffer, x1, TOP, z0, x1, FLOOR, z0, x0, FLOOR, z0, x0, TOP, z0, x0, 11 * P, P, 4 * P, light, 0, 0, -1);
                    if (open(cavity, x, z + 1)) quad(pose, buffer, x0, TOP, z1, x0, FLOOR, z1, x1, FLOOR, z1, x1, TOP, z1, x0, 11 * P, P, 4 * P, light, 0, 0, 1);
                    if (open(cavity, x - 1, z)) quad(pose, buffer, x0, TOP, z0, x0, FLOOR, z0, x0, FLOOR, z1, x0, TOP, z1, z0, 11 * P, P, 4 * P, light, -1, 0, 0);
                    if (open(cavity, x + 1, z)) quad(pose, buffer, x1, TOP, z1, x1, FLOOR, z1, x1, FLOOR, z0, x1, TOP, z0, z0, 11 * P, P, 4 * P, light, 1, 0, 0);
                }
            }
        });
        float surface = FLOOR + (TOP - FLOOR) * state.fill;
        if (state.fill > 0) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(METAL), (pose, buffer) -> {
                for (int z = 1; z < 15; z++) {
                    for (int x = 1; x < 15; x++) {
                        if (!cavity[z][x]) continue;
                        float x0 = x * P, z0 = z * P;
                        quad(pose, buffer, x0, surface, z0, x0, surface, z0 + P, x0 + P, surface, z0 + P, x0 + P, surface, z0,
                                x0, z0 * V_FRAME, P, P * V_FRAME, FULL_BRIGHT, 0, 1, 0, state.color);
                    }
                }
            });
        }
        if (state.pouring) {
            // From the faucet spout (in the block above) down to the metal surface.
            float top = 1F + 6 / 16F;
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(METAL), (pose, buffer) ->
                    column(pose, buffer, 7 / 16F, 9 / 16F, surface, top, state.color));
        }
    }

    /** True if the cell at (x, z) is hollow or outside the 1..14 area of the mold. */
    private static boolean open(boolean[][] cavity, int x, int z) {
        return x < 1 || z < 1 || x > 14 || z > 14 || cavity[z][x];
    }

    /** A quad with a white color (texture as is). u0, v0, du, dv = the texture area. */
    private static void quad(PoseStack.Pose pose, VertexConsumer buffer, float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, float u0, float v0, float du, float dv,
                             int light, float nx, float ny, float nz) {
        quad(pose, buffer, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz, u0, v0, du, dv, light, nx, ny, nz, 0xFFFFFFFF);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer buffer, float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, float u0, float v0, float du, float dv,
                             int light, float nx, float ny, float nz, int color) {
        vertex(pose, buffer, ax, ay, az, u0, v0, color, light, nx, ny, nz);
        vertex(pose, buffer, bx, by, bz, u0, v0 + dv, color, light, nx, ny, nz);
        vertex(pose, buffer, cx, cy, cz, u0 + du, v0 + dv, color, light, nx, ny, nz);
        vertex(pose, buffer, dx, dy, dz, u0 + du, v0, color, light, nx, ny, nz);
    }

    /** The four sides of a thin vertical box. */
    private static void column(PoseStack.Pose pose, VertexConsumer buffer, float a, float b, float y0, float y1, int color) {
        float v = V_FRAME * (y1 - y0);
        // north (z = a), south (z = b), west (x = a), east (x = b)
        vertex(pose, buffer, b, y0, a, 0, v, color, FULL_BRIGHT, 0, 0, -1);
        vertex(pose, buffer, a, y0, a, 0.125F, v, color, FULL_BRIGHT, 0, 0, -1);
        vertex(pose, buffer, a, y1, a, 0.125F, 0, color, FULL_BRIGHT, 0, 0, -1);
        vertex(pose, buffer, b, y1, a, 0, 0, color, FULL_BRIGHT, 0, 0, -1);

        vertex(pose, buffer, a, y0, b, 0, v, color, FULL_BRIGHT, 0, 0, 1);
        vertex(pose, buffer, b, y0, b, 0.125F, v, color, FULL_BRIGHT, 0, 0, 1);
        vertex(pose, buffer, b, y1, b, 0.125F, 0, color, FULL_BRIGHT, 0, 0, 1);
        vertex(pose, buffer, a, y1, b, 0, 0, color, FULL_BRIGHT, 0, 0, 1);

        vertex(pose, buffer, a, y0, a, 0, v, color, FULL_BRIGHT, -1, 0, 0);
        vertex(pose, buffer, a, y0, b, 0.125F, v, color, FULL_BRIGHT, -1, 0, 0);
        vertex(pose, buffer, a, y1, b, 0.125F, 0, color, FULL_BRIGHT, -1, 0, 0);
        vertex(pose, buffer, a, y1, a, 0, 0, color, FULL_BRIGHT, -1, 0, 0);

        vertex(pose, buffer, b, y0, b, 0, v, color, FULL_BRIGHT, 1, 0, 0);
        vertex(pose, buffer, b, y0, a, 0.125F, v, color, FULL_BRIGHT, 1, 0, 0);
        vertex(pose, buffer, b, y1, a, 0.125F, 0, color, FULL_BRIGHT, 1, 0, 0);
        vertex(pose, buffer, b, y1, b, 0, 0, color, FULL_BRIGHT, 1, 0, 0);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v,
                               int color, int light, float nx, float ny, float nz) {
        buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, nx, ny, nz);
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
