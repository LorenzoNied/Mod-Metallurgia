package com.metallurgia.client.render;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.client.mesh.ForgeDraw;
import com.metallurgia.forge.CrucibleBlockEntity;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.HeatColor;
import com.metallurgia.metal.Metal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * Draws a crucible in 3D, the medieval way: walls widening towards a thick rim, a handle on the small
 * one, a spout on the medium, a spout and two lugs for the tongs on the large; the refractory ones with
 * an iron band and rivets. The walls glow in the color of their heat (the lip brightest) and blacken with
 * soot as the crucible is used; inside, the pieces before they melt, then the metal: bubbling and
 * glowing while molten, dull once it set again; and its cracks. The ore and pieces inside are drawn as 3D chunks
 * of the mineral, piled in layers that rise with the amount, always inside the walls and below the rim. Used for a crucible on the ground and
 * by the hearth, slab and grill renderers. The item models (models/item/crucible_*.json) have the same shapes.
 */
public class CrucibleRenderer implements BlockEntityRenderer<CrucibleBlockEntity, CrucibleRenderer.State> {
    private static final Identifier CERAMIC = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/crucible_ceramic.png");
    private static final Identifier REFRACTORY = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/crucible_refractory.png");
    private static final Identifier NETHERITE = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/crucible_netherite.png");
    private static final Identifier IRON = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_iron.png");
    private static final Identifier METAL = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/molten_metal_still.png");
    private static final int METAL_FRAMES = 32, METAL_FRAME_TICKS = 3;
    /** Stand-in look for a piece without its own picture: tuff, tinted in the color of its metal. */
    private static final Identifier ROCK = Identifier.withDefaultNamespace("textures/block/tuff.png");
    /** Gap (pixels) kept between the chunks and the inside of the walls, so nothing ever pokes through. */
    private static final float WALL_GAP = 0.15F;
    /** Each item's own picture (textures/item/<id>.png), or ROCK when it has none; looked up once. */
    private static final Map<Item, Identifier> PICTURES = new HashMap<>();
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
        boolean refractory, netherite;
        float temperature;
        float fill;
        int liquidColor;
        boolean molten;
        int cracks;
        float soot;
        long time;
        /** The minerals inside, bottom (first put in) to top, and how full of them the crucible is (0..1). */
        final List<Mineral> minerals = new ArrayList<>();
        float solidFill;
    }

    /** One mineral in the crucible: its picture, its tint (white = its own colors) and how much of it there is (mB). */
    record Mineral(Identifier texture, int color, int amount) {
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

    /** Copies what to draw from a crucible item. (The resolver is not needed any more: the minerals are drawn as chunks.) */
    public static void extract(@Nullable Level level, ItemStack crucible, ItemModelResolver resolver, View view) {
        view.present = !crucible.isEmpty() && level != null;
        view.minerals.clear();
        view.solidFill = 0;
        if (!view.present) return;
        CrucibleContents c = Crucibles.contents(crucible);
        view.size = Crucibles.size(crucible);
        view.refractory = Crucibles.refractory(crucible);
        view.netherite = Crucibles.netherite(crucible);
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
        int solidAmount = 0;
        for (CrucibleContents.Solid solid : c.solids()) {
            Identifier picture = picture(solid.stack());
            view.minerals.add(new Mineral(picture, picture == ROCK ? solid.metal().color() : 0xFFFFFF, Math.max(1, solid.amount())));
            solidAmount += solid.amount();
        }
        view.solidFill = Math.min(1F, solidAmount / (float) view.size.capacity);
    }

    /** The item's own picture if it has one (raw ores, gems, ingots...), else the tinted rock. */
    private static Identifier picture(ItemStack stack) {
        return PICTURES.computeIfAbsent(stack.getItem(), item -> {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            Identifier png = Identifier.fromNamespaceAndPath(id.getNamespace(), "textures/item/" + id.getPath() + ".png");
            return Minecraft.getInstance().getResourceManager().getResource(png).isPresent() ? png : ROCK;
        });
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
        Identifier texture = view.netherite ? NETHERITE : view.refractory ? REFRACTORY : CERAMIC;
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
        // The ore and pieces inside: 3D chunks of the mineral, filling the crucible layer by layer.
        drawMinerals(view, shape, pose, collector, wallLight);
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

    /**
     * The minerals as chunks on a grid (2x2 in the small crucible, 3x3 in the others), layer on layer from the floor;
     * the more there is, the higher the pile, up to just below the rim. Each chunk is a little smaller than its cell
     * and stays WALL_GAP inside the walls at every height it spans, so it can never stick out of the crucible.
     */
    private static void drawMinerals(View view, Shape shape, PoseStack pose, SubmitNodeCollector collector, int light) {
        if (view.minerals.isEmpty() || view.solidFill <= 0) return;
        int cells = view.size == CrucibleSize.SMALL ? 2 : 3;
        float floor = 1, ceiling = shape.rim[0] - 0.5F;
        float cellPx = (shape.innerHalf(floor) - WALL_GAP) * 2 / cells;
        float rowPx = cellPx * 0.8F; // the chunks settle a little into the layer below
        int rows = Math.max(1, (int) Math.floor((ceiling - floor - cellPx) / rowPx) + 1);
        int perRow = cells * cells, total = Math.max(1, Math.round(rows * perRow * view.solidFill));
        int amount = 0;
        for (Mineral mineral : view.minerals) amount += mineral.amount();
        // Which mineral each chunk is: the first ones put in lie at the bottom.
        int[] owner = new int[total];
        int at = 0, sum = 0;
        for (int m = 0; m < view.minerals.size(); m++) {
            sum += view.minerals.get(m).amount();
            int until = m == view.minerals.size() - 1 ? total : Math.round(total * sum / (float) amount);
            while (at < until && at < total) owner[at++] = m;
        }
        for (int m = 0; m < view.minerals.size(); m++) {
            final int index = m;
            Mineral mineral = view.minerals.get(m);
            int color = ForgeDraw.shade(mineral.color(), 1F);
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(mineral.texture()), (p, b) -> {
                for (int k = 0; k < total; k++) {
                    if (owner[k] != index) continue;
                    int row = k / perRow, cell = k % perRow;
                    float size = cellPx * (0.8F + 0.15F * hash(k, 1));
                    float y0 = floor + row * rowPx + hash(k, 3) * 0.2F * cellPx;
                    float y1 = Math.min(ceiling, y0 + size);
                    // Inside the walls at the narrowest point the chunk spans.
                    float half = Math.min(shape.innerHalf(y0), shape.innerHalf(y1)) - WALL_GAP;
                    float width = half * 2 / cells, side = Math.min(size, width * 0.95F);
                    float cx = -half + width * (cell % cells + 0.5F) + (hash(k, 5) - 0.5F) * (width - side);
                    float cz = -half + width * (cell / cells + 0.5F) + (hash(k, 7) - 0.5F) * (width - side);
                    float x0 = Math.max(-half, cx - side / 2), x1 = Math.min(half, cx + side / 2);
                    float z0 = Math.max(-half, cz - side / 2), z1 = Math.min(half, cz + side / 2);
                    if (y1 <= y0 || x1 <= x0 || z1 <= z0) continue;
                    chunk(p, b, x0 * P, y0 * P, z0 * P, x1 * P, y1 * P, z1 * P, color, light);
                }
            });
        }
    }

    /** A chunk of mineral: a cube showing the middle of the item's picture on every side (where it is solid). */
    private static void chunk(PoseStack.Pose p, VertexConsumer b, float x0, float y0, float z0, float x1, float y1, float z1, int color, int light) {
        float u0 = 0.3F, u1 = 0.7F;
        ForgeDraw.quad(p, b, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, u0, u0, u1, u1, color, light, 0, -1, 0);
        ForgeDraw.quad(p, b, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, u0, u0, u1, u1, color, light, 0, 1, 0);
        ForgeDraw.quad(p, b, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, u0, u0, u1, u1, color, light, 0, 0, -1);
        ForgeDraw.quad(p, b, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, u0, u0, u1, u1, color, light, 0, 0, 1);
        ForgeDraw.quad(p, b, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, u0, u0, u1, u1, color, light, -1, 0, 0);
        ForgeDraw.quad(p, b, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, u0, u0, u1, u1, color, light, 1, 0, 0);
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
