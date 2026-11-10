package com.metallurgia.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * The real, 3D items of a work minigame (the parts on a bench, the blade on the grindstone, the stone on the Lapidary
 * Table), drawn lying flat in the world where the minigame puts them. The minigame screen sets them every frame.
 */
public final class WorkItems {
    /**
     * One item lying flat: its middle, how big (blocks across), and turned so that the top of its icon points
     * along {@code up} (a horizontal direction) and the icon's right side to the right of it.
     */
    public record Piece(ItemStack stack, Vec3 at, float size, Vec3 up) {}

    private static final List<Piece> PIECES = new ArrayList<>();
    private static boolean registered;

    public static void set(List<Piece> pieces) {
        register();
        PIECES.clear();
        PIECES.addAll(pieces);
    }

    public static void clear() {
        PIECES.clear();
    }

    private static void register() {
        if (registered) return;
        registered = true;
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            if (PIECES.isEmpty() || !WorkFocus.active()) return;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null) return;
            PoseStack pose = context.poseStack();
            Vec3 camera = minecraft.gameRenderer.mainCamera().position();
            for (Piece piece : PIECES) {
                if (piece.stack().isEmpty()) continue;
                ItemStackRenderState state = new ItemStackRenderState();
                minecraft.getItemModelResolver().updateForTopItem(state, piece.stack(), ItemDisplayContext.FIXED, minecraft.level, null, 0);
                pose.pushPose();
                pose.translate(piece.at().x - camera.x, piece.at().y - camera.y, piece.at().z - camera.z);
                // Lying flat like on the anvil, the icon's top towards "up" (an item frame item turned flat shows its top towards +Z, mirrored).
                pose.rotateDegrees(Axis.YP, (float) Math.toDegrees(Math.atan2(piece.up().x, piece.up().z)));
                pose.rotateDegrees(Axis.XP, 90.0F);
                pose.scale(piece.size(), piece.size(), piece.size());
                state.submit(pose, context.submitNodeCollector(), 15728880, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
        });
    }

    private WorkItems() {}
}
