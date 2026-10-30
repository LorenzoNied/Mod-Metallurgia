package com.metallurgia.client;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.forge.CrucibleBlockEntity;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.HeatColor;
import com.metallurgia.metal.Metal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
 * Draws a crucible in 3D, the medieval way: walls widening towards a thick rim, a handle on the small
 * one, a spout on the medium, a spout and two lugs for the tongs on the large; the refractory ones with
 * an iron band and rivets. The walls glow in the color of their heat (the lip brightest) and blacken with
 * soot as the crucible is used; inside, the pieces before they melt, then the metal: bubbling and
 * glowing while molten, dull once it set again; and its cracks. Used for a crucible on the ground and
 * by the hearth, slab and grill renderers. The item models (models/item/crucible_*.json) have the same shapes.
 */
public class CrucibleRenderer implements BlockEntityRenderer<CrucibleBlockEntity, CrucibleRenderer.State> {
    private static final Identifier CERAMIC = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/crucible_ceramic.png");
    private static final Identifier REFRACTORY = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/crucible_refractory.png");
    private static final Identifier IRON = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_iron.png");
    private static final Identifier METAL = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/molten_metal_still.png");
    private static final int METAL_FRAMES = 32, METAL_FRAME_TICKS = 3;
    private static final int MAX_DRAWN = 12;
    private static final float P = ForgeDraw.P;

    /**
     * The shape of a crucible, in pixels around the middle of its bottom: layers of wall {y0, y1, outer width}
     * from the bottom up (the first is the solid floor), the rim {y0, y1, width}, the height of the iron
     * band of the refractory ones, and the extra parts (handle, spout, lugs) as boxes {x0, y0, z0, x1, y1, z1}.
     */
    private record Shape(float[][] layers, float[] rim, float band, float[][] extras) {
        float height() {
            return rim[1];
        }

        /** Inner half-width (pixels) at a height. */
        float innerHalf(float y) {
            for (float[] layer : layers) if (y < layer[1]) return layer[2] / 2 - 1;
            return (rim[2] - 3) / 2;
        }

        float widthAt(float y) {
            for (float[] layer : layers) if (y < layer[1]) return layer[2];
            return rim[2];
        }
    }

    private static final Map<CrucibleSize, Shape> SHAPES = Map.of(
            CrucibleSize.SMALL, new Shape(new float[][]{{0, 1, 4}, {1, 5, 5}}, new float[]{5, 6, 6}, 2,
                    new float[][]{{2.5F, 3.5F, -0.5F, 4.5F, 4.5F, 0.5F}, {3.5F, 1.5F, -0.5F, 4.5F, 4.5F, 0.5F}, {2.5F, 1.5F, -0.5F, 4.5F, 2.5F, 0.5F}}),
            CrucibleSize.MEDIUM, new Shape(new float[][]{{0, 1, 6}, {1, 3, 7}, {3, 9, 8}}, new float[]{9, 10, 9}, 4,
                    new float[][]{{-5.5F, 8.5F, -1, -4, 9.5F, 1}, {-5.5F, 9.5F, -1, -4, 10, -0.5F}, {-5.5F, 9.5F, 0.5F, -4, 10, 1}}),
            CrucibleSize.LARGE, new Shape(new float[][]{{0, 1, 8}, {1, 3, 9}, {3, 6, 10}, {6, 14, 11}}, new float[]{14, 15, 12}, 7,
                    new float[][]{{-7.5F, 13.5F, -1.5F, -5.5F, 14.5F, 1.5F}, {-7.5F, 14.5F, -1.5F, -5.5F, 15, -1}, {-7.5F, 14.5F, 1, -5.5F, 15, 1.5F},
                            {-1.5F, 9, 5.5F, 1.5F, 11, 7}, {-1.5F, 9, -7, 1.5F, 11, -5.5F}}));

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
        float soot;
        long time;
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
        view.time = level.getGameTime();
        view.temperature = Crucibles.temperature(crucible, view.time);
        view.fill = Math.min(1F, c.liquidAmount() / (float) view.size.capacity);
        view.liquidColor = Crucibles.liquidColor(c);
        view.soot = Crucibles.soot(crucible) / (float) Crucibles.MAX_SOOT;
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

    /** The clay and iron band boxes of each size, built once. */
    private static final Map<CrucibleSize, List<float[]>> CLAY = new EnumMap<>(CrucibleSize.class), BAND = new EnumMap<>(CrucibleSize.class);

    static {
        SHAPES.forEach((size, shape) -> {
            CLAY.put(size, List.copyOf(clay(shape)));
            BAND.put(size, List.copyOf(band(shape)));
        });
    }

    /** The boxes of a crucible's clay (pixels, around the middle of its bottom). */
    private static List<float[]> clay(Shape shape) {
        List<float[]> boxes = new ArrayList<>();
        float w0 = shape.layers[0][2] / 2;
        boxes.add(new float[]{-w0, 0, -w0, w0, 1, w0});
        for (int i = 1; i < shape.layers.length; i++) ring(boxes, shape.layers[i][0], shape.layers[i][1], shape.layers[i][2], shape.layers[i][2] - 2);
        ring(boxes, shape.rim[0], shape.rim[1], shape.rim[2], shape.rim[2] - 3);
        for (float[] extra : shape.extras) boxes.add(extra);
        return boxes;
    }

    /** The iron band of a refractory crucible and its two rivets. */
    private static List<float[]> band(Shape shape) {
        List<float[]> boxes = new ArrayList<>();
        float w = shape.widthAt(shape.band) + 1;
        ring(boxes, shape.band, shape.band + 1, w, w - 1);
        boxes.add(new float[]{-0.5F, shape.band + 0.25F, -w / 2 - 0.5F, 0.5F, shape.band + 0.75F, -w / 2});
        boxes.add(new float[]{-0.5F, shape.band + 0.25F, w / 2, 0.5F, shape.band + 0.75F, w / 2 + 0.5F});
        return boxes;
    }

    private static void ring(List<float[]> boxes, float y0, float y1, float outer, float inner) {
        float o = outer / 2, i = inner / 2;
        boxes.add(new float[]{-o, y0, -o, o, y1, -i});
        boxes.add(new float[]{-o, y0, i, o, y1, o});
        boxes.add(new float[]{-o, y0, -i, -i, y1, i});
        boxes.add(new float[]{i, y0, -i, o, y1, i});
    }

    /** Draws a crucible standing at the pose origin (center of its bottom), in block units. */
    public static void draw(View view, PoseStack pose, SubmitNodeCollector collector, int light) {
        if (!view.present) return;
        Shape shape = SHAPES.get(view.size);
        float h = shape.height();
        float glow = HeatColor.strength(view.temperature);
        int heat = HeatColor.rgb(view.temperature);
        int wallColor = ForgeDraw.shade(HeatColor.mix(0xFFFFFF, heat, glow * 0.75F), 1F);
        int wallLight = glow > 0.4F ? ForgeDraw.FULL_BRIGHT : light;
        Identifier texture = view.refractory ? REFRACTORY : CERAMIC;
        List<float[]> clay = CLAY.get(view.size);
        List<float[]> band = view.refractory ? BAND.get(view.size) : List.of();
        collector.submitCustomGeometry(pose, RenderTypes.entitySolid(texture), (p, b) -> {
            for (float[] box : clay) wallBox(p, b, box, h, 0, wallColor, wallLight);
        });
        if (!band.isEmpty()) {
            int ironColor = ForgeDraw.shade(HeatColor.mix(0xFFFFFF, heat, glow * 0.6F), 1F);
            collector.submitCustomGeometry(pose, RenderTypes.entitySolid(IRON), (p, b) -> {
                for (float[] box : band) wallBox(p, b, box, h, 0, ironColor, wallLight);
            });
        }
        // Soot: the base blackens first, higher up the more the crucible has been used.
        if (view.soot > 0) {
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(texture), (p, b) -> {
                for (float[] box : clay) sootBox(p, b, box, h, view.soot, light);
            });
        }
        if (glow > 0) {
            // The walls glow in the color of the heat, and the lip glows brightest (it is what a smith watches).
            int color = ForgeDraw.argb(heat, 0.2F + glow * 0.75F);
            int lip = ForgeDraw.argb(HeatColor.mix(heat, 0xFFFFFF, 0.25F), Math.min(1F, 0.45F + glow * 0.55F));
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(texture), (p, b) -> {
                for (float[] box : clay) wallBox(p, b, box, h, 0.03F, box[4] >= shape.rim[1] ? lip : color, ForgeDraw.FULL_BRIGHT);
            });
        }
        if (view.cracks > 0) {
            // Cracks: the vanilla breaking texture over the walls, deeper with each crack.
            Identifier crack = Identifier.withDefaultNamespace("textures/block/destroy_stage_" + Math.min(9, view.cracks * 3) + ".png");
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(crack), (p, b) -> {
                for (float[] box : clay) wallBox(p, b, box, h, 0.06F, 0xC0FFFFFF, light);
            });
        }
        // The pieces inside, lying in a small pile.
        float inner = shape.innerHalf(1.5F) * 2 * P;
        float scale = Math.min(0.5F, inner * 0.55F);
        for (int i = 0; i < view.solids.size(); i++) {
            pose.pushPose();
            int layer = i / 4, spot = i % 4;
            float dx = (spot % 2 == 0 ? -1 : 1) * inner * 0.2F, dz = (spot < 2 ? -1 : 1) * inner * 0.2F;
            pose.translate(dx, P + scale * 0.1F + layer * scale * 0.18F, dz);
            pose.rotateDegrees(Axis.YP, i * 47);
            pose.rotateDegrees(Axis.XP, 90);
            pose.scale(scale, scale, scale);
            view.solids.get(i).submit(pose, collector, wallLight, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        // The metal: bubbling and glowing while molten (its texture moves), dull once it set again.
        if (view.fill > 0) {
            float surfacePx = 1 + (shape.rim[0] - 1) * view.fill;
            float surface = surfacePx * P, half = shape.innerHalf(surfacePx) * P;
            int color = view.molten ? ForgeDraw.shade(HeatColor.mix(view.liquidColor, heat, 0.5F), 1.25F) : ForgeDraw.shade(view.liquidColor, 0.55F);
            int metalLight = view.molten ? ForgeDraw.FULL_BRIGHT : light;
            int frame = view.molten ? (int) (view.time / METAL_FRAME_TICKS % METAL_FRAMES) : 0;
            float v0 = frame / (float) METAL_FRAMES, v1 = v0 + 1F / METAL_FRAMES;
            collector.submitCustomGeometry(pose, RenderTypes.entitySolid(METAL), (p, b) -> {
                ForgeDraw.quad(p, b, -half, surface, -half, -half, surface, half, half, surface, half, half, surface, -half, 0, v0, 1, v1, color, metalLight, 0, 1, 0);
                if (view.molten) {
                    // Two bubbles that swell and pop, each at its own place for a while.
                    int bright = ForgeDraw.shade(HeatColor.mix(view.liquidColor, 0xFFFFFF, 0.4F), 1.3F);
                    for (int k = 0; k < 2; k++) {
                        long cycle = (view.time + k * 5) / 10;
                        float phase = ((view.time + k * 5) % 10) / 10F;
                        float bx = (hash(cycle, k) - 0.5F) * half * 1.2F, bz = (hash(cycle, k + 7) - 0.5F) * half * 1.2F;
                        float r = (0.3F + 0.5F * phase) * P;
                        ForgeDraw.box(p, b, bx - r, surface, bz - r, bx + r, surface + r, bz + r, bright, ForgeDraw.FULL_BRIGHT, 1);
                    }
                }
            });
        }
    }

    private static float hash(long a, int b) {
        long h = a * 0x9E3779B97F4A7C15L + b * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 31;
        return (h & 0xFFFF) / 65535F;
    }

    /**
     * A box of a crucible (pixels around its bottom middle), grown by {@code grow} pixels: its sides take the
     * texture by height over the whole crucible (the texture's top row is the rim, its bottom row the base).
     */
    private static void wallBox(PoseStack.Pose p, VertexConsumer b, float[] box, float h, float grow, int color, int light) {
        float x0 = (box[0] - grow) * P, y0 = (box[1] - grow) * P, z0 = (box[2] - grow) * P, x1 = (box[3] + grow) * P, y1 = (box[4] + grow) * P, z1 = (box[5] + grow) * P;
        float u0 = 0.5F + x0, u1 = 0.5F + x1, s0 = 0.5F + z0, s1 = 0.5F + z1;
        float vt = Math.max(0, 1 - box[4] / h), vb = Math.min(1, 1 - box[1] / h);
        ForgeDraw.quad(p, b, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, u0, s0, u1, s1, color, light, 0, -1, 0);
        ForgeDraw.quad(p, b, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, u0, s0, u1, s1, color, light, 0, 1, 0);
        ForgeDraw.quad(p, b, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, 1 - u1, vt, 1 - u0, vb, color, light, 0, 0, -1);
        ForgeDraw.quad(p, b, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, u0, vt, u1, vb, color, light, 0, 0, 1);
        ForgeDraw.quad(p, b, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, s0, vt, s1, vb, color, light, -1, 0, 0);
        ForgeDraw.quad(p, b, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, 1 - s1, vt, 1 - s0, vb, color, light, 1, 0, 0);
    }

    /** Black over the sides of a box, thickest at the base and fading out higher up (higher the sootier). */
    private static void sootBox(PoseStack.Pose p, VertexConsumer b, float[] box, float h, float soot, int light) {
        float reach = h * (0.3F + 0.6F * soot);
        float a0 = soot * 0.8F * Math.max(0, 1 - box[1] / reach), a1 = soot * 0.8F * Math.max(0, 1 - box[4] / reach);
        if (a0 <= 0) return;
        float g = 0.015F;
        float x0 = (box[0] - g) * P, y0 = box[1] * P, z0 = (box[2] - g) * P, x1 = (box[3] + g) * P, y1 = box[4] * P, z1 = (box[5] + g) * P;
        int bottom = ForgeDraw.argb(0, a0), top = ForgeDraw.argb(0, a1);
        float vt = Math.max(0, 1 - box[4] / h), vb = Math.min(1, 1 - box[1] / h);
        sootSide(p, b, x1, z0, x0, z0, y0, y1, vt, vb, bottom, top, light, 0, -1);
        sootSide(p, b, x0, z1, x1, z1, y0, y1, vt, vb, bottom, top, light, 0, 1);
        sootSide(p, b, x0, z0, x0, z1, y0, y1, vt, vb, bottom, top, light, -1, 0);
        sootSide(p, b, x1, z1, x1, z0, y0, y1, vt, vb, bottom, top, light, 1, 0);
    }

    private static void sootSide(PoseStack.Pose p, VertexConsumer b, float ax, float az, float bx, float bz, float y0, float y1,
                                 float vt, float vb, int bottom, int top, int light, float nx, float nz) {
        ForgeDraw.vertex(p, b, ax, y1, az, 0, vt, top, light, nx, 0, nz);
        ForgeDraw.vertex(p, b, ax, y0, az, 0, vb, bottom, light, nx, 0, nz);
        ForgeDraw.vertex(p, b, bx, y0, bz, 1, vb, bottom, light, nx, 0, nz);
        ForgeDraw.vertex(p, b, bx, y1, bz, 1, vt, top, light, nx, 0, nz);
    }
}
