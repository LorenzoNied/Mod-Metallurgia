package com.metallurgia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * While the smith works a piece on the anvil, the camera leaves the head and looks straight down
 * at the piece, close up (see AnvilCameraMixin), always in first person. The hammer in hand swings
 * down to the spot that was clicked (AnvilHammerStrikeMixin). Closing the minigame gives the camera back.
 */
public final class AnvilFocus {
    /** Field of view while zoomed in (degrees, vertical). */
    public static final float FOV = 50F;
    /** How high above the piece the camera sits (blocks). */
    private static final double HEIGHT = 1.0;
    /** Height of the piece lying on the anvil, inside the block (see ForgingAnvilRenderer). */
    public static final double PIECE_Y = 11.0 / 16.0;
    private static final float ZOOM_MILLIS = 350F, STRIKE_MILLIS = 240F;

    private static @Nullable BlockPos anvil;
    private static float yaw;
    private static long since;
    private static @Nullable CameraType previous;
    private static long strikeAt = -1;
    private static float strikeX, strikeY;

    public static void begin(BlockPos pos, float playerYaw) {
        if (pos.equals(anvil)) return;
        anvil = pos.immutable();
        yaw = Math.round(playerYaw / 90F) * 90F; // the piece is seen the way the smith came to it
        since = Util.getMillis();
        var options = Minecraft.getInstance().options;
        if (previous == null) previous = options.getCameraType();
        options.setCameraType(CameraType.FIRST_PERSON);
    }

    public static void end() {
        if (anvil == null) return;
        anvil = null;
        strikeAt = -1;
        if (previous != null) Minecraft.getInstance().options.setCameraType(previous);
        previous = null;
    }

    public static boolean active() {
        return anvil != null;
    }

    public static @Nullable BlockPos anvil() {
        return anvil;
    }

    /** 0 → 1 while the camera flies down to the piece. */
    public static float zoom() {
        return Mth.smoothstep(Mth.clamp((Util.getMillis() - since) / ZOOM_MILLIS, 0F, 1F));
    }

    public static boolean zoomedIn() {
        return Util.getMillis() - since >= ZOOM_MILLIS;
    }

    public static Vec3 eye() {
        BlockPos pos = anvil == null ? BlockPos.ZERO : anvil;
        return new Vec3(pos.getX() + 0.5, pos.getY() + PIECE_Y + HEIGHT, pos.getZ() + 0.5);
    }

    public static float yaw() {
        return yaw;
    }

    /** A strike at this screen point (-1..1 each way, up = +1): the hammer swings down to it. */
    public static void strike(float ndcX, float ndcY) {
        strikeAt = Util.getMillis();
        strikeX = ndcX;
        strikeY = ndcY;
    }

    /** Moves the hammer in hand (right hand, first person) towards the strike point and back. */
    public static void applyStrike(PoseStack pose) {
        if (anvil == null || strikeAt < 0) return;
        float t = (Util.getMillis() - strikeAt) / STRIKE_MILLIS;
        if (t >= 1F) return;
        float s = t < 0.35F ? Mth.smoothstep(t / 0.35F) : 1F - Mth.smoothstep((t - 0.35F) / 0.65F);
        var window = Minecraft.getInstance().getWindow();
        float aspect = window.getHeight() == 0 ? 1F : (float) window.getWidth() / window.getHeight();
        // Where the clicked point is in front of the hand (the hand is drawn at about 0.56, -0.52, -0.72).
        float dx = strikeX * 0.5F * aspect - 0.56F + 0.12F, dy = strikeY * 0.5F + 0.52F - 0.3F;
        pose.translate(dx * s, dy * s, -0.1F * s);
        pose.rotateDegrees(Axis.XP, -55F * s);
    }

    private AnvilFocus() {}
}
