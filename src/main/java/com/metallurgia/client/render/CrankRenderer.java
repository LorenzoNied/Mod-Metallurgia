package com.metallurgia.client.render;

import com.metallurgia.Metallurgia;
import com.metallurgia.client.mesh.ChainDraw;
import com.metallurgia.client.mesh.ForgeDraw;
import com.metallurgia.forge.CrankBlock;
import com.metallurgia.forge.CrankBlockEntity;
import com.metallurgia.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Draws the crank's arm and wooden handle going round its axle (the axle itself is the block model) and,
 * when it is linked to a pulley, the chain from the crank up to the pulley.
 */
public class CrankRenderer implements BlockEntityRenderer<CrankBlockEntity, CrankRenderer.State> {
    private static final Identifier IRON = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_iron.png");
    private static final Identifier WOOD = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_wood.png");
    private static final float P = ForgeDraw.P;

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        float angle;
        /** The linked pulley, relative to the crank (null: not linked). */
        @Nullable Vector3f pulley;
    }

    public CrankRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true; // the chain reaches the pulley
    }

    @Override
    public void extractRenderState(CrankBlockEntity crank, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(crank, state, partialTicks, cameraPosition, breakProgress);
        state.facing = crank.getBlockState().getValue(CrankBlock.FACING);
        state.angle = crank.getLevel() == null ? 0 : crank.angle(crank.getLevel().getGameTime(), partialTicks);
        BlockPos pulley = crank.pulley();
        state.pulley = pulley != null && crank.getLevel() != null && crank.getLevel().getBlockState(pulley).is(ModBlocks.FORGE_PULLEY.get())
                ? new Vector3f(pulley.getX() - crank.getBlockPos().getX(), pulley.getY() - crank.getBlockPos().getY(), pulley.getZ() - crank.getBlockPos().getZ())
                : null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        // The arm and handle, as in the model facing north, turned to the crank's facing and round the axle (along Z at the middle).
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.rotateDegrees(Axis.YP, -state.facing.toYRot() + 180);
        pose.rotateDegrees(Axis.ZP, state.angle);
        pose.translate(-0.5, -0.5, -0.5);
        int light = state.lightCoords;
        collector.submitCustomGeometry(pose, RenderTypes.entitySolid(IRON), (p, b) -> ForgeDraw.box(p, b, 7 * P, 7 * P, 7 * P, 9 * P, 14 * P, 8 * P, 0xFFFFFFFF, light, 0));
        // The handle: turned wood, rounded (a core, a fatter middle, a knob at the end).
        collector.submitCustomGeometry(pose, RenderTypes.entitySolid(WOOD), (p, b) -> {
            ForgeDraw.box(p, b, 7 * P, 12 * P, 1 * P, 9 * P, 15 * P, 7 * P, 0xFFFFFFFF, light, 0);
            ForgeDraw.box(p, b, 6.5F * P, 12.5F * P, 1.5F * P, 9.5F * P, 14.5F * P, 6.5F * P, 0xFFFFFFFF, light, 0);
            ForgeDraw.box(p, b, 7.5F * P, 13 * P, 0.5F * P, 8.5F * P, 14 * P, 1 * P, 0xFFFFFFFF, light, 0);
        });
        pose.popPose();
        // The chain up to the pulley, from the axle's drum.
        if (state.pulley != null) {
            Vector3f from = new Vector3f(0.5F, 0.5F, 0.5F);
            Vector3f to = new Vector3f(state.pulley).add(0.5F, 0.6F, 0.5F);
            ChainDraw.chain(pose, collector, from, to, 0.04F * from.distance(to), light);
        }
    }
}
