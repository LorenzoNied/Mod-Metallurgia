package com.metallurgia.client.pose;

import com.metallurgia.forging.ForgedKind;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.AABB;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Sizes refer to the real held weapon. The cosmetic copy is fitted to the avatar's body. */
public final class WeaponCarryPose {
    private static final float MEDIUM_SWORD_LENGTH = 3.65f;
    private static final float MEDIUM_SWORD_WIDTH = .83f;

    private WeaponCarryPose() {}

    public static boolean hip(ForgedKind kind, boolean vanillaSword, DisplayItemPose.Profile profile) {
        if (kind == null) return vanillaSword;
        return switch (kind) {
            case KATANA, RAPIER, DAGGER, STILETTO -> true;
            case LONGSWORD -> profile.bounds().getYsize() * profile.scale() <= MEDIUM_SWORD_LENGTH
                    && profile.bounds().getXsize() * profile.scale() <= MEDIUM_SWORD_WIDTH;
            default -> false;
        };
    }

    static final float HIP_Y = .715f;
    static final float HIP_Z = .015f;

    // AvatarRenderer has already scaled the entire body, including this layer.
    public static float handScale(DisplayItemPose.Profile profile) {
        return profile.scale() / DisplayItemPose.PLAYER_SCALE;
    }

    public static Matrix4f hipPose(AABB weapon, DisplayItemPose.Box root, ForgedKind kind, int side,
                            float bodySide, float scale) {
        float rootX = root == null ? (float)weapon.getCenter().x : (root.x0() + root.x1()) / 2;
        float rootY = root == null ? (float)(weapon.minY + weapon.getYsize() * .32) : root.y0();
        float rootZ = root == null ? (float)weapon.getCenter().z : (root.z0() + root.z1()) / 2;
        float guardDepth = (rootZ - (float)weapon.minZ) * scale;
        // Bury up to one model pixel of the inner guard while keeping the blade axis outside the hip.
        float center = bodySide + Math.max(.008f, guardDepth - 1f / 16f);
        float length = (float)(weapon.maxY - rootY) * scale;
        float lowerEdge = (float)(side > 0 ? weapon.maxX - rootX : rootX - weapon.minX) * scale;
        float minimum = kind == ForgedKind.KATANA ? 62 : kind == ForgedKind.RAPIER ? 55 : 48;
        float tilt = groundClearanceTilt(minimum, HIP_Y, length, lowerEdge);
        return new Matrix4f().translation(side * center, HIP_Y, HIP_Z)
                .rotateX(tilt).rotateY(side * (float)Math.PI / 2).scale(scale)
                .translate(-rootX, -rootY, -rootZ);
    }

    /** Tilt long hip blades just enough to keep the tip above the floor. */
    private static float groundClearanceTilt(float minimum, float anchorY, float length, float lowerEdge) {
        // After rotation, descent is at most axial length times cosine plus the projected blade width.
        float descent = Math.max(0, 1.42f - anchorY - Math.max(0, lowerEdge));
        double tilt = Math.acos(Math.min(1, descent / Math.max(.01f, length)));
        return (float)Math.max(Math.toRadians(minimum), tilt);
    }

    public static Matrix4f backPose(AABB weapon, int side, boolean upright, boolean shield, float rear, float scale) {
        float degrees = upright ? 180 + 12 * side : shield ? 180 : 33 * side;
        var rotation = new Matrix4f().rotationZ((float)Math.toRadians(degrees)).scale(scale);
        var bounds = DisplayItemPose.transform(weapon, rotation);

        float x = -(float)bounds.getCenter().x;
        float y = Math.min((shield ? .54f : .78f) - (float)bounds.getCenter().y, 1.45f - (float)bounds.maxY);
        if (upright) {
            // Set the lower end of long weapons against the lower back, with the head or tip above.
            float heelX = rotation.transformPosition(0, (float)weapon.minY, 0, new Vector3f()).x;
            x = side * .065f - heelX;
            y = 1.085f - (float)bounds.maxY;
        }
        return new Matrix4f().translation(x, y, rear - (float)bounds.minZ).mul(rotation);
    }

    public static void fitBackContact(Matrix4f mount, Matrix4f alignment, ItemStackRenderState model, float rear) {
        var transform = new Matrix4f(mount).mul(alignment);
        var point = new Vector3f();
        float[] depth = {Float.POSITIVE_INFINITY};
        model.visitExtents(vertex -> {
            transform.transformPosition(vertex, point);
            // Measure the surface next to the torso. A thick head well above it should not offset the shaft.
            if (Math.abs(point.x) <= .32f && point.y >= 0 && point.y <= 1.16f)
                depth[0] = Math.min(depth[0], point.z);
        });
        if (Float.isFinite(depth[0])) mount.m32(mount.m32() + rear - depth[0]);
    }
}
