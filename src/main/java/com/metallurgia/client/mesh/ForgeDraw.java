package com.metallurgia.client.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Small drawing helpers for the forge renderers: textured boxes in block units (0..1), with the
 * texture taken pixel by pixel from where the face lies in the block (like a block model).
 */
public final class ForgeDraw {
    public static final int FULL_BRIGHT = 15728880;
    public static final float P = 1F / 16F;

    private ForgeDraw() {}

    /** A box from (x0,y0,z0) to (x1,y1,z1); faces: down, up, north, south, west, east (skip with the mask, bit = face index). */
    public static void box(PoseStack.Pose pose, VertexConsumer b, float x0, float y0, float z0, float x1, float y1, float z1,
                           int color, int light, int skip) {
        if ((skip & 1) == 0) quad(pose, b, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, z0, x1, z1, color, light, 0, -1, 0);
        if ((skip & 2) == 0) quad(pose, b, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, z0, x1, z1, color, light, 0, 1, 0);
        if ((skip & 4) == 0) quad(pose, b, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, 1 - x1, 1 - y1, 1 - x0, 1 - y0, color, light, 0, 0, -1);
        if ((skip & 8) == 0) quad(pose, b, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, 1 - y1, x1, 1 - y0, color, light, 0, 0, 1);
        if ((skip & 16) == 0) quad(pose, b, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, z0, 1 - y1, z1, 1 - y0, color, light, -1, 0, 0);
        if ((skip & 32) == 0) quad(pose, b, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, 1 - z1, 1 - y1, 1 - z0, 1 - y0, color, light, 1, 0, 0);
    }

    /** A quad a-b-c-d with the texture area u0,v0 - u1,v1 (a = u0,v0; b = u0,v1; c = u1,v1; d = u1,v0). */
    public static void quad(PoseStack.Pose pose, VertexConsumer b, float ax, float ay, float az, float bx, float by, float bz,
                            float cx, float cy, float cz, float dx, float dy, float dz, float u0, float v0, float u1, float v1,
                            int color, int light, float nx, float ny, float nz) {
        vertex(pose, b, ax, ay, az, u0, v0, color, light, nx, ny, nz);
        vertex(pose, b, bx, by, bz, u0, v1, color, light, nx, ny, nz);
        vertex(pose, b, cx, cy, cz, u1, v1, color, light, nx, ny, nz);
        vertex(pose, b, dx, dy, dz, u1, v0, color, light, nx, ny, nz);
    }

    public static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v, int color, int light, float nx, float ny, float nz) {
        buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }

    /** ARGB from RGB and an alpha 0..1. */
    public static int argb(int rgb, float alpha) {
        return (Math.round(Math.max(0, Math.min(1, alpha)) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    /** Darkens (t < 0) or keeps an RGB color, as ARGB opaque. */
    public static int shade(int rgb, float factor) {
        int r = Math.min(255, Math.round(((rgb >> 16) & 0xFF) * factor));
        int g = Math.min(255, Math.round(((rgb >> 8) & 0xFF) * factor));
        int b = Math.min(255, Math.round((rgb & 0xFF) * factor));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
