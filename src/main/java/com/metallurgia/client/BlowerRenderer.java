package com.metallurgia.client;

import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.BellowsBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The blower as a medieval smith's bellows: a bottom board, a top board hinged at the back,
 * a pleated leather bag between them and an iron nozzle pointing into the furnace.
 * While powered the top board opens and closes (one breath every 1.5 seconds).
 * Drawn in "nozzle points north" coordinates, then turned to face the furnace.
 */
public class BlowerRenderer implements BlockEntityRenderer<BellowsBlock.BlowerBlockEntity, BlowerRenderer.State> {
    private static final Identifier WOOD = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/blower_wood.png");
    private static final Identifier LEATHER = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/blower_leather.png");
    private static final Identifier IRON = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/blower_iron.png");
    private static final float P = 1F / 16F;
    private static final float HINGE_Z = 15F, HINGE_Y = 1.5F;  // pixels
    private static final float CLOSED = 6F, OPEN = 24F;         // top board angle, degrees
    private static final int BREATH_TICKS = 30;

    public static class State extends BlockEntityRenderState {
        float angle = CLOSED;
        float yaw;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BellowsBlock.BlowerBlockEntity blower, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blower, state, partialTicks, cameraPosition, breakProgress);
        var block = blower.getBlockState();
        Direction nozzle = block.getValue(BellowsBlock.FACING).getOpposite();
        state.yaw = switch (nozzle) {
            case EAST -> -90F;
            case SOUTH -> 180F;
            case WEST -> 90F;
            default -> 0F;
        };
        if (block.getValue(BellowsBlock.POWERED) && blower.getLevel() != null) {
            float t = ((blower.getLevel().getGameTime() % BREATH_TICKS) + partialTicks) / BREATH_TICKS;
            state.angle = CLOSED + (OPEN - CLOSED) * (0.5F - 0.5F * (float) Math.cos(t * Math.PI * 2));
        } else {
            state.angle = CLOSED;
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.rotateDegrees(Axis.YP, state.yaw);
        poseStack.translate(-0.5, 0, -0.5);

        // Bottom board (with a handle at the back) and the iron nozzle.
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WOOD), (pose, buffer) -> board(pose, buffer, 0F, light));
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(IRON), (pose, buffer) -> {
            box(pose, buffer, 7, 0.4F, 0.6F, 9, 2.2F, 3.5F, light);   // nozzle
            box(pose, buffer, 6.5F, 0, 0, 9.5F, 2.6F, 0.7F, light);   // ring at the tip
            box(pose, buffer, 3.5F, 1, 14.5F, 12.5F, 2, 15.5F, light); // hinge
        });

        // Leather bag: the sides follow the top board. Pleats = alternating light and dark strips.
        float a = (float) Math.toRadians(state.angle);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(LEATHER), (pose, buffer) -> {
            float[] steps = {0, 2.25F, 4.5F, 6.75F, 9};
            for (int i = 0; i < steps.length - 1; i++) {
                float d0 = steps[i], d1 = steps[i + 1];
                int shade = i % 2 == 0 ? 0xFFFFFFFF : 0xFFB0B0B0;
                for (float x : new float[]{3.5F, 12.5F}) {
                    float nx = x < 8 ? -1 : 1;
                    // Leather texture: u along the bag, v = height (the bag is at most 6 pixels tall).
                    quadPx(pose, buffer, x, topY(d0, a), topZ(d0, a), x, HINGE_Y - 0.5F, HINGE_Z - d0, x, HINGE_Y - 0.5F, HINGE_Z - d1,
                            x, topY(d1, a), topZ(d1, a), d0, 4, d1, 10, light, shade, nx, 0, 0, true);
                }
            }
            // Front of the bag.
            float d = 9;
            quadPx(pose, buffer, 12.5F, topY(d, a), topZ(d, a), 12.5F, HINGE_Y - 0.5F, HINGE_Z - d, 3.5F, HINGE_Y - 0.5F, HINGE_Z - d,
                    3.5F, topY(d, a), topZ(d, a), 3.5F, 4, 12.5F, 10, light, 0xFFD8D8D8, 0, 0, -1, true);
        });

        // Top board, turned around the hinge.
        poseStack.translate(0, HINGE_Y * P, HINGE_Z * P);
        poseStack.rotateDegrees(Axis.XP, state.angle);
        poseStack.translate(0, -HINGE_Y * P, -HINGE_Z * P);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WOOD), (pose, buffer) -> board(pose, buffer, HINGE_Y, light));
        poseStack.popPose();
    }

    private static float topY(float d, float angle) {
        return HINGE_Y + d * (float) Math.sin(angle);
    }

    private static float topZ(float d, float angle) {
        return HINGE_Z - d * (float) Math.cos(angle);
    }

    /** A board shaped like a drop: wide at the back, narrow at the front, with a handle behind the hinge. */
    private static void board(PoseStack.Pose pose, VertexConsumer buffer, float y, int light) {
        box(pose, buffer, 3, y, 6, 13, y + 1, 15, light);
        box(pose, buffer, 4, y, 4.5F, 12, y + 1, 6, light);
        box(pose, buffer, 5.5F, y, 3, 10.5F, y + 1, 4.5F, light);
        box(pose, buffer, 7, y, 15, 9, y + 1, 16.5F, light); // handle
    }

    /** A box in pixels; every face shows the texture area of its own size (light from above, darker below). */
    private static void box(PoseStack.Pose pose, VertexConsumer buffer, float x0, float y0, float z0, float x1, float y1, float z1, int light) {
        quadPx(pose, buffer, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, z0, x1, z1, light, 0xFFFFFFFF, 0, 1, 0, false);  // up
        quadPx(pose, buffer, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, z0, x1, z1, light, 0xFF909090, 0, -1, 0, false); // down
        quadPx(pose, buffer, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, x0, 16 - y1, x1, 16 - y0, light, 0xFFD0D0D0, 0, 0, -1, false); // north
        quadPx(pose, buffer, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, 16 - y1, x1, 16 - y0, light, 0xFFD0D0D0, 0, 0, 1, false);  // south
        quadPx(pose, buffer, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, z0, 16 - y1, z1, 16 - y0, light, 0xFFB8B8B8, -1, 0, 0, false); // west
        quadPx(pose, buffer, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, z0, 16 - y1, z1, 16 - y0, light, 0xFFB8B8B8, 1, 0, 0, false);  // east
    }

    /**
     * A quad given in pixels (corners a, b, c, d in order: a top-left, b bottom-left, c bottom-right, d top-right),
     * with its texture area u0,v0 - u1,v1 in pixels. reverse = also draw the back side (thin leather).
     */
    private static void quadPx(PoseStack.Pose pose, VertexConsumer buffer, float ax, float ay, float az, float bx, float by, float bz,
                               float cx, float cy, float cz, float dx, float dy, float dz, float u0, float v0, float u1, float v1,
                               int light, int color, float nx, float ny, float nz, boolean reverse) {
        u0 *= P; v0 *= P; u1 *= P; v1 *= P;
        vertex(pose, buffer, ax, ay, az, u0, v0, color, light, nx, ny, nz);
        vertex(pose, buffer, bx, by, bz, u0, v1, color, light, nx, ny, nz);
        vertex(pose, buffer, cx, cy, cz, u1, v1, color, light, nx, ny, nz);
        vertex(pose, buffer, dx, dy, dz, u1, v0, color, light, nx, ny, nz);
        if (reverse) {
            vertex(pose, buffer, dx, dy, dz, u1, v0, color, light, -nx, -ny, -nz);
            vertex(pose, buffer, cx, cy, cz, u1, v1, color, light, -nx, -ny, -nz);
            vertex(pose, buffer, bx, by, bz, u0, v1, color, light, -nx, -ny, -nz);
            vertex(pose, buffer, ax, ay, az, u0, v0, color, light, -nx, -ny, -nz);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v,
                               int color, int light, float nx, float ny, float nz) {
        buffer.addVertex(pose, x * P, y * P, z * P).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, nx, ny, nz);
    }
}
