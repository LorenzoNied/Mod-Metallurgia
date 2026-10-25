package com.metallurgia.client;

import com.metallurgia.kinetic.KineticBlock;
import com.metallurgia.kinetic.KineticBlockEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the turning mechanism parts (shafts, cogwheels, wheels): the block's own model (made along
 * the Y axis, models/block/kinetic) turned to the block's axis and spun by its speed.
 */
public class KineticRenderer implements BlockEntityRenderer<KineticBlockEntity, KineticRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState model = new ItemStackRenderState();
        boolean spins;
        Direction.Axis axis = Direction.Axis.Y;
        float angle;
    }

    public KineticRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(KineticBlockEntity kinetic, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(kinetic, state, partialTicks, cameraPosition, breakProgress);
        var blockState = kinetic.getBlockState();
        state.spins = blockState.getBlock() instanceof KineticBlock block && block.kind().spins();
        if (!state.spins) return;
        state.axis = blockState.getValue(KineticBlock.AXIS);
        float time = kinetic.getLevel() == null ? 0 : kinetic.getLevel().getGameTime() + partialTicks;
        // RPM -> degrees per tick: x 360 / 1200. Every other block is offset half a tooth, so meshing cogs line up.
        var pos = kinetic.getBlockPos();
        float offset = ((pos.getX() + pos.getY() + pos.getZ()) & 1) == 0 ? 0 : 22.5F;
        state.angle = (time * kinetic.speed() * 0.3F + offset) % 360;
        itemModelResolver.updateForTopItem(state.model, new ItemStack(blockState.getBlock()), ItemDisplayContext.NONE, kinetic.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.spins) return;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        switch (state.axis) { // the model turns around its Y axis
            case X -> pose.rotateDegrees(Axis.ZP, 90);
            case Z -> pose.rotateDegrees(Axis.XP, 90);
            default -> {
            }
        }
        pose.rotateDegrees(Axis.YP, state.angle);
        state.model.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    /** Wheels and large cogwheels reach into the blocks around them: keep drawing when the block itself is off screen. */
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}
