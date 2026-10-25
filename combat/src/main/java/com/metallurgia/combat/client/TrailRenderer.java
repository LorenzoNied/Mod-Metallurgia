package com.metallurgia.combat.client;

import com.metallurgia.combat.MetallurgiaCombat;
import com.metallurgia.combat.TrailEntity;
import com.metallurgia.combat.api.Moveset;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

/**
 * Draws strike trails with glowing textures (textures/entity/trail, light gray, tinted with the trail
 * color): a slash arc that sweeps and fades, a thrust line, a ring around the striker, a shockwave
 * spreading on the ground.
 */
public class TrailRenderer extends EntityRenderer<TrailEntity, TrailRenderer.State> {
    private static final RenderType SLASH = type("slash"), THRUST = type("thrust"), RING = type("ring"), SHOCKWAVE = type("shockwave");

    public static class State extends EntityRenderState {
        Moveset.Trail shape = Moveset.Trail.SLASH;
        int color = 0xFFFFFF;
        float size = 2, tilt, yRot, xRot, progress;
    }

    public TrailRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static RenderType type(String name) {
        return RenderTypes.eyes(Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, "textures/entity/trail/" + name + ".png"));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TrailEntity trail, State state, float partialTicks) {
        super.extractRenderState(trail, state, partialTicks);
        state.shape = trail.shape();
        state.color = trail.color();
        state.size = trail.size();
        state.tilt = trail.tilt();
        state.yRot = trail.getYRot();
        state.xRot = trail.getXRot();
        state.progress = Math.min(1, (trail.tickCount + partialTicks) / Math.max(1, trail.lifetime()));
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        int alpha = (int) (255 * Math.max(0, 1 - state.progress * state.progress));
        int color = alpha << 24 | (state.color & 0xFFFFFF);
        pose.pushPose();
        switch (state.shape) {
            case SLASH -> { // an arc in front, sweeping through its tilt
                pose.rotateDegrees(Axis.YP, -state.yRot);
                pose.rotateDegrees(Axis.XP, state.xRot);
                pose.rotateDegrees(Axis.ZP, state.tilt + (state.progress - 0.5F) * 50);
                quad(pose, collector, SLASH, state.size, state.size * 0.55F, color);
            }
            case THRUST -> { // a line forward
                pose.rotateDegrees(Axis.YP, -state.yRot);
                pose.rotateDegrees(Axis.XP, state.xRot);
                pose.translate(0, 0, state.size / 2);
                for (int k = 0; k < 2; k++) {
                    pose.pushPose();
                    pose.rotateDegrees(Axis.ZP, k * 90);
                    pose.rotateDegrees(Axis.YP, 90);
                    quad(pose, collector, THRUST, state.size, 0.35F, color);
                    pose.popPose();
                }
            }
            case RING -> { // flat around you at waist height, growing
                pose.rotateDegrees(Axis.XP, 90);
                float s = state.size * (0.6F + 0.4F * state.progress);
                quad(pose, collector, RING, s, s, color);
            }
            case SLAM -> { // a shockwave on the ground
                pose.rotateDegrees(Axis.XP, 90);
                float s = state.size * (0.2F + 0.8F * state.progress);
                quad(pose, collector, SHOCKWAVE, s, s, color);
            }
            default -> {
            }
        }
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private static void quad(PoseStack pose, SubmitNodeCollector collector, RenderType type, float width, float height, int color) {
        float w = width / 2, h = height / 2;
        collector.submitCustomGeometry(pose, type, (p, buffer) -> {
            vertex(buffer, p, -w, -h, 0, 1, color);
            vertex(buffer, p, w, -h, 1, 1, color);
            vertex(buffer, p, w, h, 1, 0, color);
            vertex(buffer, p, -w, h, 0, 0, color);
            vertex(buffer, p, -w, h, 0, 0, color);
            vertex(buffer, p, w, h, 1, 0, color);
            vertex(buffer, p, w, -h, 1, 1, color);
            vertex(buffer, p, -w, -h, 0, 1, color);
        });
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, int color) {
        buffer.addVertex(pose, x, y, 0).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 0, 1);
    }
}
