package com.metallurgia.client;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.forge.HearthBlockEntity;
import com.metallurgia.forge.HeatColor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws what lies on a forge hearth: the fuel piled up in 3D (the piece burning at the bottom,
 * shrinking as it burns), glowing in the color of the heat; the ash; and a small crucible on the embers.
 */
public class HearthRenderer implements BlockEntityRenderer<HearthBlockEntity, HearthRenderer.State> {
    private static final Identifier GLOW = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_glow.png");
    private static final Identifier ASH = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_ash.png");
    /** The stone bed where the fuel lies (inside a 2-pixel rim). */
    private static final float BED = 10 / 16F;
    /** Where each piece lies: x, z (pixels) and turn; the second layer sits on the gaps of the first. */
    private static final float[][] SPOTS = {{5, 5, 20}, {11, 5, 110}, {5, 11, 200}, {11, 11, 290}, {8, 8, 65}, {8, 4, 150}, {4, 8, 240}, {12, 9, 330}};

    public static class State extends BlockEntityRenderState {
        final List<ItemStackRenderState> fuel = new ArrayList<>();
        final ItemStackRenderState burning = new ItemStackRenderState();
        boolean hasBurning;
        float burnLeft, temperature;
        int ash;
        final CrucibleRenderer.View crucible = new CrucibleRenderer.View();
    }

    private final ItemModelResolver resolver;

    public HearthRenderer(BlockEntityRendererProvider.Context context) {
        this.resolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HearthBlockEntity hearth, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(hearth, state, partialTicks, cameraPosition, breakProgress);
        state.fuel.clear();
        int seed = 0;
        for (ItemStack piece : hearth.fuel()) {
            ItemStackRenderState item = new ItemStackRenderState();
            resolver.updateForTopItem(item, piece, ItemDisplayContext.FIXED, hearth.getLevel(), null, seed++);
            state.fuel.add(item);
        }
        state.hasBurning = !hearth.burning().isEmpty();
        if (state.hasBurning) resolver.updateForTopItem(state.burning, hearth.burning(), ItemDisplayContext.FIXED, hearth.getLevel(), null, 99);
        state.burnLeft = hearth.burnLeft();
        state.temperature = hearth.temperature();
        state.ash = hearth.ash();
        CrucibleRenderer.extract(hearth.getLevel(), hearth.crucible(), resolver, state.crucible);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        float glow = HeatColor.strength(state.temperature);
        int heat = HeatColor.rgb(state.temperature);
        int light = glow > 0.3F ? ForgeDraw.FULL_BRIGHT : state.lightCoords;
        // Ash on the bed, a little thicker with each burned piece.
        if (state.ash > 0) {
            float top = BED + 0.002F + state.ash * 0.12F / 16F;
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(ASH), (p, b) ->
                    ForgeDraw.quad(p, b, 2 / 16F, top, 2 / 16F, 2 / 16F, top, 14 / 16F, 14 / 16F, top, 14 / 16F, 14 / 16F, top, 2 / 16F,
                            2 / 16F, 2 / 16F, 14 / 16F, 14 / 16F, 0xFFFFFFFF, state.lightCoords, 0, 1, 0));
        }
        float base = BED + (state.ash > 0 ? state.ash * 0.12F / 16F : 0);
        List<ItemStackRenderState> pile = new ArrayList<>();
        if (state.hasBurning) pile.add(state.burning);
        pile.addAll(state.fuel);
        for (int i = 0; i < pile.size() && i < SPOTS.length; i++) {
            float[] spot = SPOTS[i];
            boolean burning = state.hasBurning && i == 0;
            float scale = 0.42F * (burning ? 0.5F + 0.5F * state.burnLeft : 1F);
            pose.pushPose();
            pose.translate(spot[0] / 16F, base + (i < 4 ? 0.6F : 1.9F) / 16F, spot[1] / 16F);
            pose.rotateDegrees(Axis.YP, spot[2]);
            pose.rotateDegrees(Axis.XP, 90 + (i < 4 ? 0 : 18));
            pose.scale(scale, scale, scale);
            pile.get(i).submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        // The glow of the embers over the pile: from dark red to blue-white.
        if (glow > 0 && !pile.isEmpty()) {
            int color = ForgeDraw.argb(heat, 0.2F + glow * 0.4F);
            float height = pile.size() > 4 ? 3.2F / 16F : 1.8F / 16F;
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(GLOW), (p, b) ->
                    ForgeDraw.box(p, b, 2F / 16F, base, 2F / 16F, 14F / 16F, base + height, 14F / 16F, color, ForgeDraw.FULL_BRIGHT, 1));
        }
        // A small crucible sits on the embers.
        if (state.crucible.present) {
            pose.pushPose();
            pose.translate(0.5, base + (pile.size() > 4 ? 2.6F : pile.isEmpty() ? 0 : 1.4F) / 16F, 0.5);
            CrucibleRenderer.draw(state.crucible, pose, collector, state.lightCoords);
            pose.popPose();
        }
    }
}
