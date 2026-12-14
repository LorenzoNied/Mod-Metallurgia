package com.metallurgia.client.render;

import com.metallurgia.Metallurgia;
import com.metallurgia.skill.SkillEffectEntity;
import com.metallurgia.skill.SkillProjectile;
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
import net.minecraft.world.entity.Entity;

/**
 * Draws skill effects and magic shots with glowing textures (textures/entity/skill/*.png, light gray
 * so they take the element color): magic circles, shockwave rings, beams, slashes and orbs.
 */
public class SkillEffectRenderer<T extends Entity> extends EntityRenderer<T, SkillEffectRenderer.State> {
    private static final RenderType CIRCLE = type("circle"), RING = type("ring"), BEAM = type("beam"), SLASH = type("slash"), ORB = type("orb");

    public static class State extends EntityRenderState {
        SkillEffectEntity.Shape shape = SkillEffectEntity.Shape.ORB;
        int color = 0xFFFFFF;
        float size = 1, length, yRot, xRot, progress;
    }

    public SkillEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static RenderType type(String name) {
        return RenderTypes.eyes(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/entity/skill/" + name + ".png"));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.yRot = entity.getYRot();
        state.xRot = entity.getXRot();
        if (entity instanceof SkillEffectEntity effect) {
            state.shape = effect.shape();
            state.color = effect.color();
            state.size = effect.size();
            state.length = effect.length();
            state.progress = Math.min(1, (effect.tickCount + partialTicks) / Math.max(1, effect.lifetime()));
        } else if (entity instanceof SkillProjectile shot) {
            state.shape = SkillEffectEntity.Shape.ORB;
            state.color = shot.color();
            state.size = shot.size();
            state.progress = 0;
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        int alpha = (int) (255 * (1 - state.progress * state.progress));
        int color = alpha << 24 | (state.color & 0xFFFFFF);
        float spin = state.ageInTicks * 6;
        pose.pushPose();
        switch (state.shape) {
            case CIRCLE -> { // faces where it points (the archer's look), turning
                pose.rotateDegrees(Axis.YP, -state.yRot);
                pose.rotateDegrees(Axis.XP, state.xRot);
                pose.rotateDegrees(Axis.ZP, spin);
                float grow = Math.min(1, state.ageInTicks / 8F);
                quad(pose, collector, CIRCLE, state.size * grow, state.size * grow, 0xFF000000 | state.color);
            }
            case RING -> { // flat on the ground, growing
                pose.rotateDegrees(Axis.XP, 90);
                float s = state.size * (0.3F + 0.7F * state.progress);
                quad(pose, collector, RING, s, s, color);
            }
            case BEAM -> { // from the entity along its direction, length blocks
                pose.rotateDegrees(Axis.YP, -state.yRot);
                pose.rotateDegrees(Axis.XP, state.xRot);
                pose.translate(0, 0, state.length / 2);
                for (int k = 0; k < 2; k++) { // two crossed planes
                    pose.pushPose();
                    pose.rotateDegrees(Axis.ZP, k * 90);
                    pose.rotateDegrees(Axis.YP, 90);
                    quad(pose, collector, BEAM, state.length, state.size, color);
                    pose.popPose();
                }
            }
            case SLASH -> { // an arc facing forward
                pose.rotateDegrees(Axis.YP, -state.yRot);
                pose.rotateDegrees(Axis.XP, state.xRot);
                pose.rotateDegrees(Axis.ZP, state.length + (state.progress - 0.5F) * 60); // length = tilt of the slash
                quad(pose, collector, SLASH, state.size, state.size * 0.5F, color);
            }
            case ORB -> { // a glowing ball facing the camera
                pose.rotate(camera.orientation);
                pose.rotateDegrees(Axis.ZP, spin);
                quad(pose, collector, ORB, state.size, state.size, 0xFF000000 | state.color);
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
