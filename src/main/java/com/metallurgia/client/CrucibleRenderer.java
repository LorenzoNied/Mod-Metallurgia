package com.metallurgia.client;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.forge.CrucibleBlockEntity;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.HeatColor;
import com.metallurgia.metal.Metal;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws a crucible: its walls (ceramic or refractory), glowing in the color of its heat; the pieces
 * inside before they melt; the metal once molten (bright) or solidified again (dull); and its cracks.
 * Used for a crucible on the ground and by the hearth, slab and grill renderers.
 */
public class CrucibleRenderer implements BlockEntityRenderer<CrucibleBlockEntity, CrucibleRenderer.State> {
    private static final Identifier CERAMIC = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/crucible_ceramic.png");
    private static final Identifier REFRACTORY = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/crucible_refractory.png");
    private static final Identifier METAL = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/molten_metal_still.png");
    private static final float V_FRAME = 1F / 32F; // the metal texture is a strip of 32 frames; use the first
    private static final int MAX_DRAWN = 12;

    /** What to draw of one crucible (copied from its item on the render thread's extract step). */
    public static class View {
        boolean present;
        CrucibleSize size = CrucibleSize.SMALL;
        boolean refractory;
        float temperature;
        float fill;
        int liquidColor;
        boolean molten;
        int cracks;
        final List<ItemStackRenderState> solids = new ArrayList<>();
    }

    public static class State extends BlockEntityRenderState {
        final View crucible = new View();
    }

    private final ItemModelResolver resolver;

    public CrucibleRenderer(BlockEntityRendererProvider.Context context) {
        this.resolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CrucibleBlockEntity entity, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, cameraPosition, breakProgress);
        extract(entity.getLevel(), entity.crucible(), resolver, state.crucible);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        draw(state.crucible, pose, collector, state.lightCoords);
        pose.popPose();
    }

    /** Copies what to draw from a crucible item. */
    public static void extract(@Nullable Level level, ItemStack crucible, ItemModelResolver resolver, View view) {
        view.present = !crucible.isEmpty() && level != null;
        view.solids.clear();
        if (!view.present) return;
        CrucibleContents c = Crucibles.contents(crucible);
        view.size = Crucibles.size(crucible);
        view.refractory = Crucibles.refractory(crucible);
        view.temperature = Crucibles.temperature(crucible, level.getGameTime());
        view.fill = Math.min(1F, c.liquidAmount() / (float) view.size.capacity);
        view.liquidColor = Crucibles.liquidColor(c);
        Metal metal = c.liquid().isEmpty() ? null : c.liquid().get(0).metal();
        int meltingPoint = 1000;
        try {
            if (metal != null) meltingPoint = Crucibles.meltingPoint(level.registryAccess(), metal);
        } catch (RuntimeException ignored) {
            // the metals registry is not there (should not happen): treat it as molten when hot
        }
        view.molten = metal != null && view.temperature >= meltingPoint;
        view.cracks = c.cracks();
        int seed = 0;
        for (CrucibleContents.Solid solid : c.solids()) {
            if (view.solids.size() >= MAX_DRAWN) break;
            ItemStackRenderState item = new ItemStackRenderState();
            resolver.updateForTopItem(item, solid.stack(), ItemDisplayContext.FIXED, level, null, seed++);
            view.solids.add(item);
        }
    }

    /** Draws a crucible standing at the pose origin (center of its bottom), in block units. */
    public static void draw(View view, PoseStack pose, SubmitNodeCollector collector, int light) {
        if (!view.present) return;
        float w = view.size.width * ForgeDraw.P, h = view.size.height() * ForgeDraw.P, t = ForgeDraw.P, half = w / 2;
        float glow = HeatColor.strength(view.temperature);
        int heat = HeatColor.rgb(view.temperature);
        int wallColor = ForgeDraw.shade(HeatColor.mix(0xFFFFFF, heat, glow * 0.75F), 1F);
        int wallLight = glow > 0.4F ? ForgeDraw.FULL_BRIGHT : light;
        Identifier texture = view.refractory ? REFRACTORY : CERAMIC;
        // The boxes are drawn from the block corner, so the texture maps like a block model.
        float lo = 0.5F - half, hi = 0.5F + half;
        pose.pushPose();
        pose.translate(-0.5F, 0, -0.5F);
        collector.submitCustomGeometry(pose, RenderTypes.entitySolid(texture), (p, b) -> {
            ForgeDraw.box(p, b, lo, 0, lo, hi, t, hi, wallColor, wallLight, 0);                     // floor
            ForgeDraw.box(p, b, lo, t, lo, hi, h, lo + t, wallColor, wallLight, 1);                 // north wall
            ForgeDraw.box(p, b, lo, t, hi - t, hi, h, hi, wallColor, wallLight, 1);                 // south wall
            ForgeDraw.box(p, b, lo, t, lo + t, lo + t, h, hi - t, wallColor, wallLight, 1 | 4 | 8); // west wall
            ForgeDraw.box(p, b, hi - t, t, lo + t, hi, h, hi - t, wallColor, wallLight, 1 | 4 | 8); // east wall
        });
        if (glow > 0) {
            // The walls glow in the color of the heat, and the lip glows brightest (it is what a smith watches).
            int color = ForgeDraw.argb(heat, 0.2F + glow * 0.75F);
            int lip = ForgeDraw.argb(HeatColor.mix(heat, 0xFFFFFF, 0.25F), Math.min(1F, 0.45F + glow * 0.55F));
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(texture), (p, b) -> {
                float o = 0.002F;
                ForgeDraw.box(p, b, lo - o, -o, lo - o, hi + o, h + o, hi + o, color, ForgeDraw.FULL_BRIGHT, 1 | 2);
                ForgeDraw.box(p, b, lo - 2 * o, h - t, lo - 2 * o, hi + 2 * o, h + 2 * o, hi + 2 * o, lip, ForgeDraw.FULL_BRIGHT, 1);
            });
        }
        if (view.cracks > 0) {
            // Cracks: the vanilla breaking texture over the walls, deeper with each crack.
            Identifier crack = Identifier.withDefaultNamespace("textures/block/destroy_stage_" + Math.min(9, view.cracks * 3) + ".png");
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(crack), (p, b) -> {
                float o = 0.004F;
                ForgeDraw.box(p, b, lo - o, 0, lo - o, hi + o, h + o, hi + o, 0xC0FFFFFF, light, 1 | 2);
            });
        }
        pose.popPose();
        // The pieces inside, lying in a small pile.
        float inner = w - 2 * t;
        float scale = Math.min(0.5F, inner * 0.55F);
        for (int i = 0; i < view.solids.size(); i++) {
            pose.pushPose();
            int layer = i / 4, spot = i % 4;
            float dx = (spot % 2 == 0 ? -1 : 1) * inner * 0.2F, dz = (spot < 2 ? -1 : 1) * inner * 0.2F;
            pose.translate(dx, t + scale * 0.1F + layer * scale * 0.18F, dz);
            pose.rotateDegrees(Axis.YP, i * 47);
            pose.rotateDegrees(Axis.XP, 90);
            pose.scale(scale, scale, scale);
            view.solids.get(i).submit(pose, collector, wallLight, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        // The metal: bright and glowing while molten, dull once it set again.
        if (view.fill > 0) {
            float surface = t + (h - 2 * t) * view.fill;
            int color = view.molten ? ForgeDraw.shade(HeatColor.mix(view.liquidColor, heat, 0.5F), 1.25F) : ForgeDraw.shade(view.liquidColor, 0.55F);
            int metalLight = view.molten ? ForgeDraw.FULL_BRIGHT : light;
            float a = -half + t, z = half - t;
            collector.submitCustomGeometry(pose, RenderTypes.entitySolid(METAL), (p, b) ->
                    ForgeDraw.quad(p, b, a, surface, a, a, surface, z, z, surface, z, z, surface, a, 0, 0, 1, V_FRAME, color, metalLight, 0, 1, 0));
        }
    }
}
