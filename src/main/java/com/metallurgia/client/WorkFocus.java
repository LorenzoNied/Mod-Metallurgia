package com.metallurgia.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * The work minigames (anvil, benches, grindstone) are played in the world, not in a window: while one is open the
 * camera leaves the head and looks straight down at the work, close up (see WorkCameraMixin), always in first person.
 * The hammer in hand swings down to the spot that was clicked (WorkHandMixin); at the grindstone the hand is hidden,
 * since the blade lies on the stone. Closing the minigame gives the camera back.
 * Also the helpers the minigames share: where a point of the world is on the screen, circles, and item silhouettes.
 */
public final class WorkFocus {
    /** Height of the piece lying on the anvil, inside the block (see ForgingAnvilRenderer). */
    public static final double PIECE_Y = 11.0 / 16.0;
    private static final float ZOOM_MILLIS = 350F, STRIKE_MILLIS = 240F;

    private static @Nullable Vec3 target;
    private static double height;
    private static float yaw, fov;
    private static boolean hideHand;
    private static @Nullable BlockPos hiddenBench;
    private static long since;
    private static @Nullable CameraType previous;
    private static long strikeAt = -1;
    private static float strikeX, strikeY;
    /** A hammer blow on the anvil shakes the camera this long, fading. */
    private static final float SHAKE_MILLIS = 220F;
    private static final float[] NO_SHAKE = {0F, 0F, 0F, 0F};
    private static long shakeAt = -1;
    private static float shakeStrength;

    /** Looks down at this point from this high, the screen's top towards yaw. */
    public static void begin(Vec3 lookAt, double above, float viewYaw, float viewFov, boolean hand) {
        if (lookAt.equals(target)) return;
        target = lookAt;
        height = above;
        yaw = viewYaw;
        fov = viewFov;
        hideHand = hand;
        since = Util.getMillis();
        var options = Minecraft.getInstance().options;
        if (previous == null) previous = options.getCameraType();
        options.setCameraType(CameraType.FIRST_PERSON);
    }

    /** The anvil: the piece seen the way the smith came to it. */
    public static void beginAnvil(BlockPos pos, float playerYaw) {
        begin(new Vec3(pos.getX() + 0.5, pos.getY() + PIECE_Y, pos.getZ() + 0.5), 1.0, Math.round(playerYaw / 90F) * 90F, 50F, false);
    }

    /** The bench whose parts the minigame draws itself (its renderer leaves them out meanwhile). */
    public static void hideBench(@Nullable BlockPos pos) {
        hiddenBench = pos == null ? null : pos.immutable();
    }

    public static boolean hidesBench(BlockPos pos) {
        return pos.equals(hiddenBench);
    }

    public static void end() {
        if (target == null) return;
        target = null;
        hiddenBench = null;
        WorkItems.clear();
        strikeAt = -1;
        shakeAt = -1;
        if (previous != null) Minecraft.getInstance().options.setCameraType(previous);
        previous = null;
    }

    public static boolean active() {
        return target != null;
    }

    public static boolean hidesHand() {
        return target != null && hideHand;
    }

    /** 0 → 1 while the camera flies down to the work. */
    public static float zoom() {
        return Mth.smoothstep(com.metallurgia.platform.Clamp.clamp((Util.getMillis() - since) / ZOOM_MILLIS, 0F, 1F));
    }

    public static boolean zoomedIn() {
        return Util.getMillis() - since >= ZOOM_MILLIS;
    }

    public static Vec3 eye() {
        return target == null ? Vec3.ZERO : target.add(0, height, 0);
    }

    public static float yaw() {
        return yaw;
    }

    public static float fov() {
        return fov;
    }

    // ---- the hammer in hand ----

    /** A strike at this screen point (-1..1 each way, up = +1): the hammer swings down to it. */
    public static void strike(float ndcX, float ndcY) {
        strikeAt = Util.getMillis();
        strikeX = ndcX;
        strikeY = ndcY;
    }

    /** The hammer hits the piece on the anvil: the camera shakes a moment (strength 0-1: harder for a better strike). */
    public static void shake(float strength) {
        shakeAt = Util.getMillis();
        shakeStrength = strength;
    }

    /** How the shake moves the camera now: x, y and z in blocks, then the turn in degrees (all 0 once it has died down). */
    public static float[] shakeOffset() {
        if (target == null || shakeAt < 0) return NO_SHAKE;
        float t = (Util.getMillis() - shakeAt) / SHAKE_MILLIS;
        if (t >= 1F) return NO_SHAKE;
        float fade = (1F - t) * (1F - t) * shakeStrength, wave = t * 40F; // a few quick jolts, dying away
        return new float[]{0.03F * fade * (float) Math.sin(wave), -0.025F * fade * (float) Math.abs(Math.sin(wave * 0.5F)),
                0.03F * fade * (float) Math.cos(wave * 1.3F), 1.5F * fade * (float) Math.sin(wave * 0.9F + 1F)};
    }

    /** Moves the hammer in hand (right hand, first person) towards the strike point and back. */
    public static void applyStrike(PoseStack pose) {
        if (target == null || strikeAt < 0) return;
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

    // ---- shared helpers ----

    /** Screen position (GUI pixels, then -1..1 each way) of a point in the world, as the camera sees it; null if behind it. */
    public static float @Nullable [] project(Vec3 point, int guiWidth, int guiHeight) {
        Minecraft minecraft = Minecraft.getInstance();
        Camera camera = minecraft.gameRenderer.mainCamera();
        Vec3 d = point.subtract(camera.position());
        Vector3fc forward = camera.forwardVector(), up = camera.upVector(), left = camera.leftVector();
        double depth = d.x * forward.x() + d.y * forward.y() + d.z * forward.z();
        if (depth < 0.05) return null;
        double x = -(d.x * left.x() + d.y * left.y() + d.z * left.z());
        double y = d.x * up.x() + d.y * up.y() + d.z * up.z();
        double tan = Math.tan(Math.toRadians(camera.getFov() / 2.0));
        var window = minecraft.getWindow();
        double aspect = window.getHeight() == 0 ? 1 : (double) window.getWidth() / window.getHeight();
        double ndcX = x / (depth * tan * aspect), ndcY = y / (depth * tan);
        return new float[]{(float) ((ndcX + 1) / 2 * guiWidth), (float) ((1 - ndcY) / 2 * guiHeight), (float) ndcX, (float) ndcY};
    }

    /** A circle outline made of small squares. */
    public static void ring(GuiGraphicsExtractor graphics, float cx, float cy, float r, float thickness, int color) {
        int size = Math.max(1, Math.round(thickness));
        int points = Math.max(24, Math.round(r * 1.6F));
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            int x = Math.round(cx + (float) Math.cos(a) * r - size / 2F), y = Math.round(cy + (float) Math.sin(a) * r - size / 2F);
            graphics.fill(x, y, x + size, y + size, color);
        }
    }

    /** The opaque pixels of an item's icon, as fractions of it (0..1, x right, y down): the inner ones, then the edge ones. */
    public record Shape(List<float[]> inner, List<float[]> edge, List<int[]> pixels, int width, int height) {
        public boolean isEmpty() {
            return pixels.isEmpty();
        }

        /** A point on the metal, chosen at random (the inner pixels first); the icon's middle if it has none. */
        public float[] pick(RandomSource random) {
            if (!inner.isEmpty()) return inner.get(random.nextInt(inner.size()));
            if (!edge.isEmpty()) return edge.get(random.nextInt(edge.size()));
            return new float[]{0.5F, 0.5F};
        }
    }

    public static Shape shape(ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        List<float[]> inner = new ArrayList<>(), edge = new ArrayList<>();
        List<int[]> pixels = new ArrayList<>();
        if (stack.isEmpty() || minecraft.level == null) return new Shape(inner, edge, pixels, 16, 16);
        ItemStackRenderState state = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, minecraft.level, null, 0);
        var material = state.pickParticleMaterial(RandomSource.create(0));
        if (material == null) return new Shape(inner, edge, pixels, 16, 16);
        var contents = material.sprite().contents();
        int w = contents.width(), h = contents.height();
        for (int px = 0; px < w; px++) {
            for (int py = 0; py < h; py++) {
                if (contents.isTransparent(0, px, py)) continue;
                pixels.add(new int[]{px, py});
                boolean isInner = px > 0 && py > 0 && px < w - 1 && py < h - 1
                        && !contents.isTransparent(0, px - 1, py) && !contents.isTransparent(0, px + 1, py)
                        && !contents.isTransparent(0, px, py - 1) && !contents.isTransparent(0, px, py + 1);
                (isInner ? inner : edge).add(new float[]{(px + 0.5F) / w, (py + 0.5F) / h});
            }
        }
        return new Shape(inner, edge, pixels, w, h);
    }

    /** The item's silhouette, in one color, in this square of the screen. */
    public static void silhouette(GuiGraphicsExtractor graphics, Shape shape, float x, float y, float size, int color) {
        if (shape.isEmpty()) {
            graphics.fill(Math.round(x), Math.round(y), Math.round(x + size), Math.round(y + size), color);
            return;
        }
        float pw = size / shape.width(), ph = size / shape.height();
        for (int[] p : shape.pixels()) {
            int x0 = Math.round(x + p[0] * pw), y0 = Math.round(y + p[1] * ph);
            graphics.fill(x0, y0, Math.max(x0 + 1, Math.round(x + (p[0] + 1) * pw)), Math.max(y0 + 1, Math.round(y + (p[1] + 1) * ph)), color);
        }
    }

    private WorkFocus() {}
}
