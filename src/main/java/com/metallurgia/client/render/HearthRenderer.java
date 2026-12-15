package com.metallurgia.client.render;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.client.mesh.ForgeDraw;
import com.metallurgia.forge.BedPart;
import com.metallurgia.forge.HearthBlockEntity;
import com.metallurgia.forge.HeatColor;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * Draws what lies on a forge hearth.
 * - Alone: the fuel piled up in 3D (the piece burning at the bottom, shrinking as it burns), glowing in
 *   the color of the heat; the ash; and a small crucible on the embers.
 * - Lava (a netherite forge's) is no piece on the pile: it is a layer of real lava over the floor, rising with the buckets.
 * - The middle of a 3x3 bed: one heap of embers in the middle of the nine, built of small columns that
 *   grow with the pile (up to 64 pieces), glowing in the color of the heat, a few pieces of the fuel on
 *   top, the ash on the floor around it and the crucible sitting on the heap. The eight around draw nothing.
 */
public class HearthRenderer implements BlockEntityRenderer<HearthBlockEntity, HearthRenderer.State> {
    private static final Identifier GLOW = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_glow.png");
    private static final Identifier ASH = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_ash.png");
    private static final Identifier EMBERS = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/block/forge_embers.png");
    /** The stone bed where the fuel lies (inside a 2-pixel rim). */
    private static final float BED = 10 / 16F;
    /** Where each piece lies: x, z (pixels) and turn; the second layer sits on the gaps of the first. */
    private static final float[][] SPOTS = {{5, 5, 20}, {11, 5, 110}, {5, 11, 200}, {11, 11, 290}, {8, 8, 65}, {8, 4, 150}, {4, 8, 240}, {12, 9, 330}};
    /** The floor of a 3x3 bed (see models/block/forge_bed_*.json) and its inside, in pixels from the middle block's corner. */
    private static final float BED_FLOOR = 9 / 16F;
    private static final int INSIDE_FROM = -12, INSIDE_TO = 28, CELL = 2;
    /** The game's lava: a strip of frames, each shown for 2 ticks, played forwards and backwards. */
    private static final Identifier LAVA = Identifier.withDefaultNamespace("textures/block/lava_still.png");
    private static final int LAVA_FRAMES = 20, LAVA_FRAME_TICKS = 2;
    /** How many buckets fill a 1x1 forge to just under its rim. */
    private static final float SINGLE_FULL = 4;

    public static class State extends BlockEntityRenderState {
        final List<ItemStackRenderState> fuel = new ArrayList<>();
        final ItemStackRenderState burning = new ItemStackRenderState();
        boolean hasBurning;
        float burnLeft, temperature;
        int ash, pieces, lavaFrame;
        float lava; // buckets of lava on the fire (the one burning counts for what is left of it)
        BedPart part = BedPart.SINGLE;
        final List<ItemStackRenderState> reheating = new ArrayList<>();
        /** Where each reheating piece lies (HearthBlockEntity.spots): x, z in pixels from the middle, and its turn. */
        final List<float[]> spots = new ArrayList<>();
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
    public boolean shouldRenderOffScreen() {
        return true; // a bed's heap spreads over the nine blocks
    }

    @Override
    public void extractRenderState(HearthBlockEntity hearth, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(hearth, state, partialTicks, cameraPosition, breakProgress);
        state.part = hearth.part();
        state.fuel.clear();
        // Lava is drawn as a layer, not as pieces of fuel.
        List<ItemStack> fuel = hearth.fuel().stream().filter(s -> !isLava(s)).toList();
        boolean burningLava = isLava(hearth.burning());
        state.lava = hearth.fuel().size() - fuel.size() + (burningLava ? hearth.burnLeft() : 0);
        int tick = (int) (hearth.getLevel().getGameTime() % (2L * (LAVA_FRAMES - 1) * LAVA_FRAME_TICKS)) / LAVA_FRAME_TICKS;
        state.lavaFrame = tick < LAVA_FRAMES ? tick : 2 * (LAVA_FRAMES - 1) - tick;
        // A bed shows only a few pieces on top of its heap (the heap itself is the rest).
        int shown = state.part == BedPart.CENTER ? Math.min(6, fuel.size()) : fuel.size();
        for (int i = 0; i < shown; i++) {
            ItemStackRenderState item = new ItemStackRenderState();
            resolver.updateForTopItem(item, fuel.get(fuel.size() - 1 - i), ItemDisplayContext.FIXED, hearth.getLevel(), null, i);
            state.fuel.add(item);
        }
        state.hasBurning = !hearth.burning().isEmpty() && !burningLava;
        if (state.hasBurning) resolver.updateForTopItem(state.burning, hearth.burning(), ItemDisplayContext.FIXED, hearth.getLevel(), null, 99);
        state.pieces = fuel.size() + (state.hasBurning ? 1 : 0);
        state.burnLeft = hearth.burnLeft();
        state.temperature = hearth.temperature();
        state.ash = hearth.ash();
        CrucibleRenderer.extract(hearth.getLevel(), hearth.crucible(), resolver, state.crucible);
        state.reheating.clear();
        for (int i = 0; i < hearth.pieces().size(); i++) {
            ItemStackRenderState item = new ItemStackRenderState();
            resolver.updateForTopItem(item, hearth.pieces().get(i), ItemDisplayContext.FIXED, hearth.getLevel(), null, 50 + i);
            state.reheating.add(item);
        }
        state.spots.clear();
        state.spots.addAll(hearth.spots());
    }

    /** A cast piece lying flat on the embers (with some thickness), at this point and turn. */
    private static void submitPiece(ItemStackRenderState piece, PoseStack pose, SubmitNodeCollector collector, float x, float y, float z, float turn) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.rotateDegrees(Axis.YP, turn);
        pose.rotateDegrees(Axis.XP, 90);
        pose.scale(0.4F, 0.4F, 0.4F * 4);
        piece.submit(pose, collector, ForgeDraw.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    /** The spot of a reheating piece (x, z in pixels from the middle, turn); the middle if it has none yet. */
    private static float[] spot(State state, int i) {
        return i < state.spots.size() ? state.spots.get(i) : new float[]{0, 0, 25 + i * 120};
    }

    /** The heap cell under a point (blocks from the middle block's corner), kept inside the heap. */
    private static int cell(float at, int n) {
        return Math.min(n - 1, Math.max(0, (int) Math.floor((at * 16 - INSIDE_FROM) / CELL)));
    }

    private static boolean isLava(ItemStack fuel) {
        return fuel.is(Items.LAVA_BUCKET);
    }

    /** The surface of the lava over a square of the floor (pixels from the block's corner), the texture tiling every block. */
    private static void lava(State state, PoseStack pose, SubmitNodeCollector collector, float top, int from, int to) {
        float y = top / 16F, s = ForgeDraw.P;
        collector.submitCustomGeometry(pose, RenderTypes.entitySolid(LAVA), (p, b) -> {
            for (int bx = Math.floorDiv(from, 16); bx * 16 < to; bx++) {
                for (int bz = Math.floorDiv(from, 16); bz * 16 < to; bz++) {
                    int x0 = Math.max(from, bx * 16), x1 = Math.min(to, (bx + 1) * 16), z0 = Math.max(from, bz * 16), z1 = Math.min(to, (bz + 1) * 16);
                    float v0 = (state.lavaFrame + (z0 - bz * 16) * s) / LAVA_FRAMES, v1 = (state.lavaFrame + (z1 - bz * 16) * s) / LAVA_FRAMES;
                    ForgeDraw.quad(p, b, x0 * s, y, z0 * s, x0 * s, y, z1 * s, x1 * s, y, z1 * s, x1 * s, y, z0 * s,
                            (x0 - bx * 16) * s, v0, (x1 - bx * 16) * s, v1, 0xFFFFFFFF, ForgeDraw.FULL_BRIGHT, 0, 1, 0);
                }
            }
        });
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.part == BedPart.CENTER) submitBed(state, pose, collector);
        else if (!state.part.formed()) submitSingle(state, pose, collector);
    }

    private void submitSingle(State state, PoseStack pose, SubmitNodeCollector collector) {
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
        float lavaTop = HearthBlockEntity.lavaTop(state.lava, SINGLE_FULL, 10, 12);
        if (lavaTop > 0) lava(state, pose, collector, lavaTop, 2, 14);
        List<ItemStackRenderState> pile = new ArrayList<>();
        if (state.hasBurning) pile.add(state.burning);
        for (int i = state.fuel.size() - 1; i >= 0; i--) pile.add(state.fuel.get(i)); // bottom piece first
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
            int color = ForgeDraw.argb(heat, 0.35F + glow * 0.55F);
            float height = pile.size() > 4 ? 3.2F / 16F : 1.8F / 16F;
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(GLOW), (p, b) ->
                    ForgeDraw.box(p, b, 2F / 16F, base, 2F / 16F, 14F / 16F, base + height, 14F / 16F, color, ForgeDraw.FULL_BRIGHT, 1));
        }
        // A small crucible sits on the embers (or a piece lies there to reheat).
        float onTop = Math.max(base + (pile.size() > 4 ? 2.6F : pile.isEmpty() ? 0 : 1.4F) / 16F, (lavaTop - 0.5F) / 16F); // over the lava, its foot sunk in it
        if (state.crucible.present) {
            pose.pushPose();
            pose.translate(0.5, onTop, 0.5);
            CrucibleRenderer.draw(state.crucible, pose, collector, state.lightCoords);
            pose.popPose();
        }
        for (int i = 0; i < state.reheating.size(); i++) submitPiece(state.reheating.get(i), pose, collector, 0.5F, onTop + 0.02F, 0.5F, spot(state, i)[2]);
    }

    // ---- the heap of a 3x3 bed ----

    /** A fixed "random" number 0..1 for a cell of the heap, so the heap looks the same every frame. */
    private static float noise(int x, int z, int salt) {
        int h = x * 73856093 ^ z * 19349663 ^ salt * 83492791;
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        return (h & 0xFFFF) / 65535F;
    }

    /** The heap's radius and height in blocks for this many pieces: it grows wider and taller as the pile does. */
    private static float radius(int pieces) {
        return pieces <= 0 ? 0 : 0.35F + 0.95F * (float) Math.sqrt(pieces / (float) HearthBlockEntity.MAX_BED_FUEL);
    }

    private static float height(int pieces) {
        return HearthBlockEntity.heapHeight(pieces);
    }

    /** The heap for each amount of fuel, worked out once. */
    private static final int[][][] HEIGHTS = new int[HearthBlockEntity.MAX_BED_FUEL + 1][][];

    private static int[][] heights(int pieces) {
        int i = Math.max(0, Math.min(HearthBlockEntity.MAX_BED_FUEL, pieces));
        if (HEIGHTS[i] == null) HEIGHTS[i] = computeHeights(i);
        return HEIGHTS[i];
    }

    /** Height of the heap (pixels over the floor) in each 2-pixel cell of the bed's inside. */
    private static int[][] computeHeights(int pieces) {
        int n = (INSIDE_TO - INSIDE_FROM) / CELL;
        int[][] h = new int[n][n];
        float radius = radius(pieces) * 16, top = height(pieces) * 16;
        if (radius <= 0) return h;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                float cx = INSIDE_FROM + i * CELL + CELL / 2F - 8, cz = INSIDE_FROM + j * CELL + CELL / 2F - 8;
                float d = (float) Math.sqrt(cx * cx + cz * cz) / radius;
                if (d >= 1) continue;
                float y = top * (float) Math.pow(1 - d * d, 0.8) + (noise(i, j, 1) - 0.5F) * 1.6F;
                h[i][j] = Math.max(1, Math.round(y));
            }
        }
        return h;
    }

    private void submitBed(State state, PoseStack pose, SubmitNodeCollector collector) {
        float glow = HeatColor.strength(state.temperature);
        int heat = HeatColor.rgb(state.temperature);
        int light = glow > 0.3F ? ForgeDraw.FULL_BRIGHT : state.lightCoords;
        float ashTop = BED_FLOOR + 0.002F + state.ash * 0.12F / 16F;
        // Ash over the floor, block by block (it shows around the heap).
        if (state.ash > 0) {
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(ASH), (p, b) -> {
                for (int bx = -1; bx <= 1; bx++) {
                    for (int bz = -1; bz <= 1; bz++) {
                        float x0 = Math.max(bx, -13 / 16F), x1 = Math.min(bx + 1, 29 / 16F), z0 = Math.max(bz, -13 / 16F), z1 = Math.min(bz + 1, 29 / 16F);
                        ForgeDraw.quad(p, b, x0, ashTop, z0, x0, ashTop, z1, x1, ashTop, z1, x1, ashTop, z0,
                                x0 - bx, z0 - bz, x1 - bx, z1 - bz, 0xFFFFFFFF, state.lightCoords, 0, 1, 0);
                    }
                }
            });
        }
        float base = state.ash > 0 ? ashTop : BED_FLOOR;
        int[][] h = heights(state.pieces);
        int n = h.length;
        // Lit embers take the color of the heat (dull red, orange, yellow, white, bluish white), brighter the hotter.
        int tint = glow <= 0 ? 0xFFFFFFFF : ForgeDraw.shade(HeatColor.mix(0xFFFFFF, heat, 0.85F), 0.9F + 0.5F * glow);
        // The heap: one column per cell, only the faces that show.
        collector.submitCustomGeometry(pose, RenderTypes.entitySolid(EMBERS), (p, b) -> columns(p, b, h, base, tint, light, -1));
        // Its glow over the top: the color of the heat, hotter in some spots than others.
        if (glow > 0 && state.pieces > 0) {
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(GLOW), (p, b) -> columns(p, b, h, base + 0.003F, heat, ForgeDraw.FULL_BRIGHT, glow));
        }
        int peak = n == 0 ? 0 : h[n / 2][n / 2];
        float lavaTop = HearthBlockEntity.bedLavaTop(state.lava);
        if (lavaTop > 0) lava(state, pose, collector, lavaTop, INSIDE_FROM - 1, INSIDE_TO + 1);
        float lavaFloat = (lavaTop - 0.5F) / 16F; // what stands in the lava floats, its foot sunk in it
        // A few pieces of the fuel on top: the burning one on the peak, the others around it.
        float ring = radius(state.pieces) * 0.4F;
        for (int i = 0; i < state.fuel.size() + (state.hasBurning ? 1 : 0); i++) {
            boolean burning = state.hasBurning && i == 0;
            ItemStackRenderState item = burning ? state.burning : state.fuel.get(i - (state.hasBurning ? 1 : 0));
            double a = Math.toRadians(i * 67 + 20);
            float x = burning ? 0.5F : 0.5F + ring * (float) Math.cos(a), z = burning ? 0.5F : 0.5F + ring * (float) Math.sin(a);
            int ci = Math.min(n - 1, Math.max(0, (int) ((x * 16 - INSIDE_FROM) / CELL))), cj = Math.min(n - 1, Math.max(0, (int) ((z * 16 - INSIDE_FROM) / CELL)));
            float scale = 0.4F * (burning ? 0.5F + 0.5F * state.burnLeft : 1F);
            pose.pushPose();
            pose.translate(x, base + (h[ci][cj] + 0.4F) / 16F, z);
            pose.rotateDegrees(Axis.YP, i * 83 + 15);
            pose.rotateDegrees(Axis.XP, 70 + i * 7 % 30);
            pose.scale(scale, scale, scale);
            item.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        // The crucible sits on the heap, sunk a little into it (two fifths of the heap's height); or the pieces lie on it to reheat.
        if (state.crucible.present) {
            pose.pushPose();
            pose.translate(0.5, Math.max(base + peak * 0.6F / 16F, lavaFloat), 0.5);
            CrucibleRenderer.draw(state.crucible, pose, collector, state.lightCoords);
            pose.popPose();
        }
        // The pieces to reheat, each on its own spot, lying on the heap where it is (sunk a fifth of its height).
        for (int i = 0; i < state.reheating.size(); i++) {
            float[] spot = spot(state, i);
            float x = 0.5F + spot[0] / 16F, z = 0.5F + spot[1] / 16F;
            int under = 0;
            for (float dx = -3 / 16F; dx <= 3 / 16F; dx += 3 / 16F) {
                for (float dz = -3 / 16F; dz <= 3 / 16F; dz += 3 / 16F) under = Math.max(under, h[cell(x + dx, n)][cell(z + dz, n)]);
            }
            submitPiece(state.reheating.get(i), pose, collector, x, Math.max(base + (under * 0.8F + 0.3F) / 16F, lavaFloat + 0.04F), z, spot[2]);
        }
    }

    /**
     * The heap's columns: tops, and the sides where the next column is lower. The texture is taken from
     * where each face lies (it tiles every block). With {@code glow} >= 0 it is the glow pass: the color is
     * the heat's, its strength changing from cell to cell.
     */
    private static void columns(PoseStack.Pose p, VertexConsumer b, int[][] h, float base, int color, int light, float glow) {
        int n = h.length;
        float s = ForgeDraw.P;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (h[i][j] <= 0) continue;
                int px = INSIDE_FROM + i * CELL, pz = INSIDE_FROM + j * CELL;
                float x0 = px * s, x1 = (px + CELL) * s, z0 = pz * s, z1 = (pz + CELL) * s, y1 = base + h[i][j] * s;
                int c = glow < 0 ? color : ForgeDraw.argb(color, (0.25F + 0.55F * glow) * (0.45F + 0.55F * noise(i, j, 7)));
                float u0 = Math.floorMod(px, 16) * s, u1 = u0 + CELL * s, v0 = Math.floorMod(pz, 16) * s, v1 = v0 + CELL * s;
                ForgeDraw.quad(p, b, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, u0, v0, u1, v1, c, light, 0, 1, 0);
                // Sides down to the neighbour's top (or the floor at the heap's edge).
                int west = i > 0 ? h[i - 1][j] : 0, east = i < n - 1 ? h[i + 1][j] : 0, north = j > 0 ? h[i][j - 1] : 0, south = j < n - 1 ? h[i][j + 1] : 0;
                float ty = 1 - (y1 - base) % 1F;
                if (west < h[i][j]) side(p, b, x0, z1, x0, z0, base + west * s, y1, v0, v1, ty, h[i][j] - west, c, light, -1, 0, 0);
                if (east < h[i][j]) side(p, b, x1, z0, x1, z1, base + east * s, y1, v0, v1, ty, h[i][j] - east, c, light, 1, 0, 0);
                if (north < h[i][j]) side(p, b, x0, z0, x1, z0, base + north * s, y1, u0, u1, ty, h[i][j] - north, c, light, 0, 0, -1);
                if (south < h[i][j]) side(p, b, x1, z1, x0, z1, base + south * s, y1, u0, u1, ty, h[i][j] - south, c, light, 0, 0, 1);
            }
        }
    }

    /** A vertical face from (ax, az) to (bx, bz), from y0 up to y1. */
    private static void side(PoseStack.Pose p, VertexConsumer b, float ax, float az, float bx, float bz, float y0, float y1,
                             float u0, float u1, float vTop, int pixels, int color, int light, float nx, float ny, float nz) {
        float v0 = Math.max(0, vTop - 0.0001F), v1 = Math.min(1, v0 + pixels * ForgeDraw.P);
        ForgeDraw.quad(p, b, ax, y1, az, ax, y0, az, bx, y0, bz, bx, y1, bz, u0, v0, u1, v1, color, light, nx, ny, nz);
    }
}
