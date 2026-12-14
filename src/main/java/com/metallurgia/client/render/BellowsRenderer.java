package com.metallurgia.client.render;

import com.metallurgia.Metallurgia;
import com.metallurgia.client.mesh.ForgeDraw;
import com.metallurgia.furnace.BellowsBlock;
import com.metallurgia.furnace.BellowsBlockEntity;
import com.metallurgia.furnace.MechanicalBellowsBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * Draws the moving part of the bellows: the top board turning on its leather hinge at the nozzle end,
 * and the leather bag between the boards, squeezed flat when pumped and filling again slowly.
 * (The model, nozzle to the north, is turned by FACING like the block model: south = as drawn.)
 */
public class BellowsRenderer implements BlockEntityRenderer<BellowsBlockEntity, BellowsRenderer.State> {
    private static final Identifier WOOD = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_wood.png");
    /** The mechanical bellows' boards are iron. */
    private static final Identifier IRON = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_iron.png");
    private static final Identifier LEATHER = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_leather.png");
    private static final float P = ForgeDraw.P;
    /** The hinge: where the top board turns (y and z, pixels). */
    private static final float HINGE_Y = 2.2F, HINGE_Z = 4.5F, BOTTOM = 1F, BACK = 15F;

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.SOUTH;
        float opening;
        boolean mechanical;
    }

    public BellowsRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BellowsBlockEntity bellows, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(bellows, state, partialTicks, cameraPosition, breakProgress);
        state.facing = bellows.getBlockState().getValue(BellowsBlock.FACING);
        state.mechanical = bellows.getBlockState().getBlock() instanceof MechanicalBellowsBlock;
        state.opening = bellows.getLevel() == null ? BellowsBlockEntity.OPEN : bellows.opening(bellows.getLevel().getGameTime(), partialTicks);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;
        pose.pushPose();
        // Turned like the block model: drawn for SOUTH, a quarter more for each direction clockwise.
        pose.translate(0.5, 0, 0.5);
        pose.rotateDegrees(Axis.YP, -state.facing.toYRot());
        pose.translate(-0.5, 0, -0.5);
        // The leather bag: two sides and the back, from the bottom board up to the top board's underside.
        double tan = Math.tan(Math.toRadians(state.opening));
        float backTop = HINGE_Y + (float) ((BACK - HINGE_Z) * tan);
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(LEATHER), (p, b) -> {
            bag(p, b, 3.5F, HINGE_Z, BACK, backTop, light, -1);
            bag(p, b, 12.5F, HINGE_Z, BACK, backTop, light, 1);
            ForgeDraw.quad(p, b, 12.5F * P, backTop * P, BACK * P, 12.5F * P, BOTTOM * P, BACK * P, 3.5F * P, BOTTOM * P, BACK * P, 3.5F * P, backTop * P, BACK * P,
                    0, 0, 9 * P, Math.min(1, (backTop - BOTTOM) * P * 2), 0xFFFFFFFF, light, 0, 0, 1);
        });
        // The top board, turning up on the hinge.
        pose.translate(0, HINGE_Y * P, HINGE_Z * P);
        pose.rotateDegrees(Axis.XP, -state.opening);
        pose.translate(0, -HINGE_Y * P, -HINGE_Z * P);
        collector.submitCustomGeometry(pose, RenderTypes.entitySolid(state.mechanical ? IRON : WOOD), (p, b) -> {
            ForgeDraw.box(p, b, 3 * P, HINGE_Y * P, 6 * P, 13 * P, (HINGE_Y + 1) * P, 15 * P, 0xFFFFFFFF, light, 0);
            ForgeDraw.box(p, b, 4 * P, HINGE_Y * P, 4.5F * P, 12 * P, (HINGE_Y + 1) * P, 6 * P, 0xFFFFFFFF, light, 0);
            ForgeDraw.box(p, b, 7 * P, HINGE_Y * P, 15 * P, 9 * P, (HINGE_Y + 1) * P, 16 * P, 0xFFFFFFFF, light, 0); // handle
        });
        pose.popPose();
    }

    /** One side of the bag: a wedge from the hinge (thin) to the back (as high as the board is open). */
    private static void bag(PoseStack.Pose p, VertexConsumer b, float x, float z0, float z1, float top1, int light, float nx) {
        float x0 = x * P;
        float a = z0 * P, c = z1 * P;
        if (nx < 0) {
            ForgeDraw.vertex(p, b, x0, HINGE_Y * P, a, 0, 0, 0xFFFFFFFF, light, nx, 0, 0);
            ForgeDraw.vertex(p, b, x0, BOTTOM * P, a, 0, 0.1F, 0xFFFFFFFF, light, nx, 0, 0);
            ForgeDraw.vertex(p, b, x0, BOTTOM * P, c, 0.7F, 0.1F, 0xFFFFFFFF, light, nx, 0, 0);
            ForgeDraw.vertex(p, b, x0, top1 * P, c, 0.7F, 0, 0xFFFFFFFF, light, nx, 0, 0);
        } else {
            ForgeDraw.vertex(p, b, x0, top1 * P, c, 0.7F, 0, 0xFFFFFFFF, light, nx, 0, 0);
            ForgeDraw.vertex(p, b, x0, BOTTOM * P, c, 0.7F, 0.1F, 0xFFFFFFFF, light, nx, 0, 0);
            ForgeDraw.vertex(p, b, x0, BOTTOM * P, a, 0, 0.1F, 0xFFFFFFFF, light, nx, 0, 0);
            ForgeDraw.vertex(p, b, x0, HINGE_Y * P, a, 0, 0, 0xFFFFFFFF, light, nx, 0, 0);
        }
    }
}
