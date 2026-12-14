package com.metallurgia.client.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import org.joml.Vector3f;

/**
 * Draws an iron chain between two points, like Minecraft's chain block (two crossed strips of the
 * chain texture) but in any direction and sagging a little: the grill's chains and the crank's link.
 */
public final class ChainDraw {
    private static final Identifier CHAIN = Identifier.withDefaultNamespace("textures/block/iron_chain.png");
    private static final float HALF_WIDTH = 1.5F / 16F;

    private ChainDraw() {}

    /** A chain from a to b (block units in the pose's space), its middle hanging {@code sag} blocks lower. */
    public static void chain(PoseStack pose, SubmitNodeCollector collector, Vector3f a, Vector3f b, float sag, int light) {
        float length = a.distance(b);
        int segments = Math.max(1, (int) Math.ceil(length / 0.5F));
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(CHAIN), (p, buffer) -> {
            Vector3f from = new Vector3f(a);
            for (int i = 1; i <= segments; i++) {
                float t = i / (float) segments;
                Vector3f to = new Vector3f(a).lerp(b, t).sub(0, sag * 4 * t * (1 - t), 0);
                segment(p, buffer, from, to, light);
                from = to;
            }
        });
    }

    private static void segment(PoseStack.Pose pose, VertexConsumer buffer, Vector3f from, Vector3f to, int light) {
        Vector3f dir = new Vector3f(to).sub(from);
        float length = dir.length();
        if (length < 1e-4F) return;
        dir.div(length);
        Vector3f u = new Vector3f(dir).cross(0, 1, 0);
        if (u.lengthSquared() < 1e-6F) u.set(1, 0, 0);
        u.normalize().mul(HALF_WIDTH);
        Vector3f v = new Vector3f(dir).cross(u).normalize().mul(HALF_WIDTH);
        float v1 = Math.min(1F, length);
        strip(pose, buffer, from, to, u, 0, 3 / 16F, v1, light);
        strip(pose, buffer, from, to, v, 3 / 16F, 6 / 16F, v1, light);
    }

    /** One flat strip across {@code side}, textured with the columns u0..u1 of the chain texture. */
    private static void strip(PoseStack.Pose pose, VertexConsumer buffer, Vector3f from, Vector3f to, Vector3f side, float u0, float u1, float v1, int light) {
        Vector3f normal = new Vector3f(to).sub(from).cross(side).normalize();
        ForgeDraw.vertex(pose, buffer, from.x - side.x, from.y - side.y, from.z - side.z, u0, 0, 0xFFFFFFFF, light, normal.x, normal.y, normal.z);
        ForgeDraw.vertex(pose, buffer, to.x - side.x, to.y - side.y, to.z - side.z, u0, v1, 0xFFFFFFFF, light, normal.x, normal.y, normal.z);
        ForgeDraw.vertex(pose, buffer, to.x + side.x, to.y + side.y, to.z + side.z, u1, v1, 0xFFFFFFFF, light, normal.x, normal.y, normal.z);
        ForgeDraw.vertex(pose, buffer, from.x + side.x, from.y + side.y, from.z + side.z, u1, 0, 0xFFFFFFFF, light, normal.x, normal.y, normal.z);
    }
}
