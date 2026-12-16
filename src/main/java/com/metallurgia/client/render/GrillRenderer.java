package com.metallurgia.client.render;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.client.mesh.ChainDraw;
import com.metallurgia.client.mesh.ForgeDraw;
import com.metallurgia.forge.GrillBlock;
import com.metallurgia.forge.GrillBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Draws the grill itself (its block model, which the world does not draw, so it can slide along the chain when it moves),
 * what is on the grill (a crucible in each of three corners, the pieces in the fourth) and its chain: from
 * the pulley straight down to a ring above the grill, and from the ring to the grill's four corners.
 */
public class GrillRenderer implements BlockEntityRenderer<GrillBlockEntity, GrillRenderer.State> {
    private static final float TOP = 2 / 16F;
    /** How high over the grill the four chains meet at the ring. */
    private static final float RING = 0.8F;

    public static class State extends BlockEntityRenderState {
        final List<ItemStackRenderState> pieces = new ArrayList<>();
        /** The spot each piece lies on (GrillBlockEntity.PIECE_SPOTS). */
        final List<Integer> slots = new ArrayList<>();
        final List<CrucibleRenderer.View> crucibles = new ArrayList<>();
        /** The corner each crucible sits in (GrillBlockEntity.CORNERS). */
        final List<Integer> corners = new ArrayList<>();
        boolean alongZ;
        /** How far above the grill the pulley is, in blocks (0: no pulley). */
        int pulleyHeight;
        /** How far above its block it is drawn while it slides. */
        float offset;
        /** The grill's block model (kept, not rebuilt each frame); null when there is no client level. */
        final MovingBlockRenderState grate = new MovingBlockRenderState();
        boolean hasGrate;
        /** The model's parts for the crack overlay while it is being mined (the world skips invisible blocks). */
        final List<BlockStateModelPart> breaking = new ArrayList<>();
        boolean breakingCutout;
    }

    private final RandomSource random = RandomSource.create();

    private final ItemModelResolver resolver;

    public GrillRenderer(BlockEntityRendererProvider.Context context) {
        this.resolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true; // the chain goes up to the pulley
    }

    @Override
    public void extractRenderState(GrillBlockEntity grill, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(grill, state, partialTicks, cameraPosition, breakProgress);
        state.pieces.clear();
        state.slots.clear();
        for (int i = 0; i < grill.pieces().size(); i++) {
            ItemStackRenderState item = new ItemStackRenderState();
            resolver.updateForTopItem(item, grill.pieces().get(i), ItemDisplayContext.FIXED, grill.getLevel(), null, i);
            state.pieces.add(item);
            state.slots.add(grill.pieceSlot(i));
        }
        state.crucibles.clear();
        state.corners.clear();
        for (int i = 0; i < grill.crucibles().size(); i++) {
            CrucibleRenderer.View view = new CrucibleRenderer.View();
            CrucibleRenderer.extract(grill.getLevel(), grill.crucibles().get(i), resolver, view);
            state.crucibles.add(view);
            state.corners.add(grill.crucibleCorner(i));
        }
        state.alongZ = grill.getBlockState().getValue(GrillBlock.AXIS) == Direction.Axis.Z;
        BlockPos pulley = grill.pulley();
        state.pulleyHeight = pulley == null ? 0 : pulley.getY() - grill.getBlockPos().getY();
        state.offset = grill.getLevel() == null ? 0 : grill.slideOffset(grill.getLevel().getGameTime(), partialTicks);
        state.hasGrate = grill.getLevel() instanceof ClientLevel;
        if (grill.getLevel() instanceof ClientLevel level) {
            MovingBlockRenderState grate = state.grate;
            if (!grill.getBlockPos().equals(grate.blockPos) || grill.getBlockState() != grate.blockState) {
                grate.randomSeedPos = grill.getBlockPos();
                grate.blockPos = grill.getBlockPos();
                grate.blockState = grill.getBlockState();
                grate.biome = level.getBiome(grill.getBlockPos());
            }
            grate.cardinalLighting = level.cardinalLighting();
            grate.lightEngine = level.getLightEngine();
        }
        state.breaking.clear();
        if (state.breakProgress != null) {
            BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(grill.getBlockState());
            random.setSeed(grill.getBlockState().getSeed(grill.getBlockPos()));
            model.collectParts(random, state.breaking);
            state.breakingCutout = model.hasMaterialFlag(1);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, state.offset, 0);
        if (state.hasGrate) collector.submitMovingBlock(pose, state.grate, 0);
        if (state.breakProgress != null && !state.breaking.isEmpty()) {
            collector.submitBreakingBlockModel(pose, List.copyOf(state.breaking), state.breakProgress.progress(), state.breakingCutout);
        }
        pose.pushPose();
        // A grill along Z is one along X turned a quarter round its middle.
        if (state.alongZ) {
            pose.translate(0.5, 0, 0.5);
            pose.rotateDegrees(Axis.YP, -90);
            pose.translate(-0.5, 0, -0.5);
        }
        for (int i = 0; i < state.pieces.size() && i < state.slots.size(); i++) {
            int slot = state.slots.get(i); // each piece on its own spot, turned its way
            pose.pushPose();
            pose.translate(GrillBlockEntity.PIECE_SPOTS[slot][0] / 16F, TOP + 0.01F, GrillBlockEntity.PIECE_SPOTS[slot][1] / 16F);
            pose.rotateDegrees(Axis.YP, 20 + slot * 70);
            pose.rotateDegrees(Axis.XP, 90);
            pose.scale(0.48F, 0.48F, 0.48F * 4); // lying flat, with some thickness
            state.pieces.get(i).submit(pose, collector, ForgeDraw.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        for (int i = 0; i < state.crucibles.size() && i < state.corners.size(); i++) {
            int corner = state.corners.get(i); // each crucible in its own corner
            pose.pushPose();
            pose.translate(GrillBlockEntity.CORNERS[corner][0] / 16F, TOP, GrillBlockEntity.CORNERS[corner][1] / 16F);
            CrucibleRenderer.draw(state.crucibles.get(i), pose, collector, state.lightCoords);
            pose.popPose();
        }
        pose.popPose();
        pose.popPose();
        // The chain: pulley down to the ring, ring out to the corners (the pulley stays, the rest slides with the grill).
        if (state.pulleyHeight > 0) {
            Vector3f top = new Vector3f(0.5F, state.pulleyHeight + 7 / 16F, 0.5F);
            Vector3f ring = new Vector3f(0.5F, TOP + RING + state.offset, 0.5F);
            ChainDraw.chain(pose, collector, top, ring, 0, state.lightCoords);
            float corner = (GrillBlockEntity.HALF - 1) / 16F;
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sz = -1; sz <= 1; sz += 2) {
                    ChainDraw.chain(pose, collector, ring, new Vector3f(0.5F + sx * corner, TOP + state.offset, 0.5F + sz * corner), 0, state.lightCoords);
                }
            }
        }
    }
}
