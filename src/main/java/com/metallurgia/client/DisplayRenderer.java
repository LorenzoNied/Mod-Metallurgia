package com.metallurgia.client;

import com.metallurgia.display.DisplayBlock;
import com.metallurgia.display.DisplayBlockEntity;
import com.metallurgia.display.DisplayType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the items on display blocks. Positions are worked out for a block facing north (front
 * towards -z) and then turned with the block. In this pose a +45° turn lays a sword flat and a
 * -45° turn stands it up.
 */
public class DisplayRenderer implements BlockEntityRenderer<DisplayBlockEntity, DisplayRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState[] items = new ItemStackRenderState[DisplayBlockEntity.MAX_SLOTS];
        final boolean[] has = new boolean[DisplayBlockEntity.MAX_SLOTS];
        DisplayType type = DisplayType.WALL_MOUNT;
        Direction facing = Direction.NORTH;
        int rotation;
        float time;

        State() {
            for (int i = 0; i < items.length; i++) items[i] = new ItemStackRenderState();
        }
    }

    public DisplayRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DisplayBlockEntity display, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(display, state, partialTicks, cameraPosition, breakProgress);
        state.type = display.type();
        state.facing = display.getBlockState().hasProperty(DisplayBlock.FACING) ? display.getBlockState().getValue(DisplayBlock.FACING) : Direction.NORTH;
        state.rotation = display.rotation();
        state.time = display.getLevel() == null ? 0 : (display.getLevel().getGameTime() + partialTicks);
        for (int i = 0; i < DisplayBlockEntity.MAX_SLOTS; i++) {
            state.has[i] = i < state.type.slots && !display.item(i).isEmpty();
            if (state.has[i]) itemModelResolver.updateForTopItem(state.items[i], display.item(i), state.type.stacking() ? ItemDisplayContext.NONE : ItemDisplayContext.FIXED, display.getLevel(), null, i);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.type.slots; i++) {
            if (!state.has[i]) continue;
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.rotateDegrees(Axis.YP, 180 - state.facing.toYRot()); // turn the north layout with the block
            pose.translate(-0.5, 0, -0.5);
            place(state, i, pose);
            state.items[i].submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }

    /** Moves and turns the pose to where item number i sits on this kind of block. */
    private static void place(State state, int i, PoseStack pose) {
        switch (state.type) {
            case WALL_MOUNT -> { // flat against the plaque, blade pointing down, turned in 45° steps
                pose.translate(0.5, 0.5, 0.86);
                pose.rotateDegrees(Axis.ZP, 135 + 45 * state.rotation);
                pose.scale(0.75F, 0.75F, 0.75F);
            }
            case SHIELD_MOUNT -> { // a shield hanging flat on the wall plaque, a bit bigger
                pose.translate(0.5, 0.5, 0.82);
                pose.scale(1.1F, 1.1F, 1.1F);
            }
            case KATANA_RACK -> { // lying across the two posts, lower and upper
                pose.translate(0.5, i == 0 ? 0.38 : 0.66, 0.5);
                pose.rotateDegrees(Axis.ZP, 45);
                pose.scale(0.95F, 0.95F, 0.95F);
            }
            case DISPLAY_CASE -> { // floating in the middle, slowly turning and bobbing
                pose.translate(0.5, 0.55 + Math.sin(state.time / 20.0) * 0.03, 0.5);
                pose.rotateDegrees(Axis.YP, state.time * 1.5F);
                pose.scale(0.6F, 0.6F, 0.6F);
            }
            case PEDESTAL -> { // standing in the stone, point down
                pose.translate(0.5, 0.95, 0.5);
                pose.rotateDegrees(Axis.YP, 45 * state.rotation);
                pose.rotateDegrees(Axis.ZP, 135);
                pose.scale(0.9F, 0.9F, 0.9F);
            }
            case ARMORY_RACK -> { // four standing side by side against the back board
                pose.translate(0.125 + 0.25 * i, 0.55, 0.72);
                pose.rotateDegrees(Axis.ZP, -45);
                pose.scale(0.62F, 0.62F, 0.62F);
            }
            case INGOT_SHELF -> { // lying on the boards: 8 per board, 2 layers of 4 (2 across, 2 deep, back row first), a little askew
                int board = i / 8, layer = (i % 8) / 4, column = i % 2, row = (i % 4) / 2;
                pose.translate((column == 0 ? 4.75 : 11.25) / 16, (board * 8 + 1 + 1.25 + 2.5 * layer) / 16, (row == 0 ? 10.5 : 5.0) / 16); // back row first
                pose.rotateDegrees(Axis.YP, ((i * 7) % 5 - 2) * 2.0F);
                pose.scale(0.5F, 0.5F, 0.5F);
                pose.translate(0, 1.0 / 16, 0); // the item renderer centers the model on (8, 8, 8); the 3D ingot sits at y = 7
            }
        }
    }
}
