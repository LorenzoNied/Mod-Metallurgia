package com.metallurgia.forge;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModBlocks;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The grill over a 3x3 bed: a grate one block and a third of each block around it wide (26 pixels). It holds up to 4
 * crucibles of any size and up to 4 cast pieces to reheat, laid out by what is on it ({@link #layout}): pieces alone
 * lie in the middle, a lone crucible sits in the middle; with crucibles the pieces go to the corners, and two or more
 * crucibles go to the middle of the sides (left, right, back, front). When it is too full for all that at full size,
 * everything on it is drawn just small enough to fit, never one thing on another. The grill's axis turns it to face
 * the player who hung it.
 * It knows the pulley it hangs from (if the pulley goes, the grill falls). Its heat depends on how low
 * it hangs ({@link ForgeHeat#grill}).
 */
public class GrillBlockEntity extends BlockEntity {
    public static final int MAX_CRUCIBLES = 4, MAX_PIECES = 4;
    /** Half the grill's width in pixels (it reaches a third into the blocks beside it): nothing on it reaches past this. */
    public static final float HALF = 8 + 16 / 3F;
    /** How wide a piece lies on the grill at full size (pixels): drawn at 0.48 of a block. */
    public static final float PIECE = 16 * 0.48F;
    /** The smallest things on a full grill are drawn, and the step the size shrinks by until they fit. */
    private static final float SMALLEST = 0.4F, SHRINK = 0.01F;
    /** The room kept between two things on the grill (pixels). */
    private static final float GAP = 0.2F;
    /** The middle of each side (x, z directions from the grill's middle), in the order crucibles take them: left, right, back, front. */
    private static final int[][] SIDES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    /**
     * The four places of the pieces (x, z directions from the middle), in the order new pieces take them: in a corner of
     * the grill beside crucibles (turned 25 degrees), in a square around the middle when the pieces are alone (turned 10).
     * A piece keeps its place while it lies there; it only moves when the grill changes from one way to the other.
     */
    private static final int[][] CORNERS = {{1, 1}, {-1, -1}, {-1, 1}, {1, -1}};
    /**
     * How far from the middle the pieces alone lie (pixels, along each side). A piece is 7.7 pixels wide, 8.9 across at a
     * turn of 10 degrees, so they never lie on each other (grillLayoutNeverOverlaps). A lone piece lies right in the middle.
     */
    private static final float MIDDLE_SQUARE = 4.6F, CORNER_TURN = 25, MIDDLE_TURN = 10, LONE_TURN = 20;

    /**
     * Where everything lies: how big it is drawn (1: full size), each crucible's middle {x, z} and each piece's {x, z, turn},
     * in pixels from the grill's middle, in the grill's own turn.
     */
    public record Layout(float scale, float[][] crucibles, float[][] pieces) {}

    private final List<ItemStack> crucibles = new ArrayList<>();
    /** The side (SIDES) each crucible sits at when there are others: the first free one when it is put there, kept until it is taken off. */
    private final List<Integer> sides = new ArrayList<>();
    private final List<ItemStack> pieces = new ArrayList<>();
    /** The place (CORNERS) each piece lies at: the first free one when it is laid down, kept until it is taken off, so taking one never moves the others. */
    private final List<Integer> slots = new ArrayList<>();
    /**
     * How the things lie (layout()), worked out once until something is put on, taken off or loaded. Pieces in these lists
     * are held hot by the fire with their heat set ahead in time (Reheat): every way off the grill goes through
     * Reheat.offFire (takePiece, the drops when it breaks).
     */
    private @Nullable Layout laidOut;
    private final int[] progress = new int[MAX_PIECES];
    private @Nullable BlockPos pulley;
    private float heat;
    private int lastLook = Integer.MIN_VALUE;
    /** Ticks a move along the chain takes on screen: the block jumps at once, its picture slides. */
    public static final int SLIDE_TICKS = 10;
    /** Where the grill was drawn when it last moved, in blocks above its block (negative: below), and when (game time). */
    private float slideFrom;
    private long slideStart = Long.MIN_VALUE;

    public GrillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORGE_GRILL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrillBlockEntity grill) {
        ServerLevel server = (ServerLevel) level;
        // Without its pulley the grill falls.
        if (level.getGameTime() % 20 == 0 && (grill.pulley == null || !level.getBlockState(grill.pulley).is(ModBlocks.FORGE_PULLEY.get()))) {
            level.destroyBlock(pos, true);
            return;
        }
        grill.heat = ForgeHeat.grill(level, pos);
        int step = HeatColor.step(grill.heat);
        if (state.getValue(GrillBlock.HEAT) != step) { // it glows (and lights the forge) with the heat
            state = state.setValue(GrillBlock.HEAT, step);
            level.setBlock(pos, state, 3);
        }
        // While it slides the chain rattles over the pulley; it stops with a jolt.
        long sliding = level.getGameTime() - grill.slideStart;
        if (sliding >= 0 && sliding < SLIDE_TICKS && sliding % 3 == 0) {
            level.playSound(null, pos, SoundEvents.CHAIN.stepSound().get().value(), SoundSource.BLOCKS, 0.7F, grill.slideFrom > 0 ? 0.8F : 1.2F);
        } else if (sliding == SLIDE_TICKS) {
            level.playSound(null, pos, SoundEvents.CHAIN.hitSound().get().value(), SoundSource.BLOCKS, 0.6F, grill.slideFrom > 0 ? 0.7F : 1.1F);
        }
        int speed = ForgeHeat.meltSpeed(level, pos);
        for (int i = grill.crucibles.size() - 1; i >= 0; i--) {
            if (Crucibles.tick(server, pos, grill.crucibles.get(i), grill.heat, speed)) grill.removeCrucible(i);
        }
        ItemStack[] hot = new ItemStack[1];
        for (int i = 0; i < grill.pieces.size(); i++) {
            grill.progress[i] = Reheat.tick(server, pos, grill.pieces.get(i), grill.heat, grill.progress[i], hot);
            if (hot[0] != null) {
                grill.pieces.set(i, hot[0]);
                grill.lastLook = Integer.MIN_VALUE;
            }
        }
        grill.setChanged();
        int look = grill.pieces.size() * 13 + Math.round(HeatColor.strength(grill.heat) * 8) * 7919;
        for (ItemStack crucible : grill.crucibles) look = look * 31 + CrucibleBlockEntity.look(level, crucible);
        if (look != grill.lastLook) {
            grill.lastLook = look;
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public float heat() {
        return heat;
    }

    public @Nullable BlockPos pulley() {
        return pulley;
    }

    public void setPulley(BlockPos pulley) {
        this.pulley = pulley.immutable();
        changed();
    }

    // ---- pieces ----

    public List<ItemStack> pieces() {
        return pieces;
    }

    public boolean addPiece(ItemStack piece) {
        if (pieces.size() >= MAX_PIECES) return false;
        slots.add(free(slots, MAX_PIECES));
        pieces.add(piece);
        progress[pieces.size() - 1] = 0;
        changed();
        return true;
    }

    /** Takes this piece off (the ones after it move up, each keeping how far it has reheated). */
    public ItemStack takePiece(int index) {
        ItemStack piece = Reheat.offFire(pieces.remove(index), level);
        slots.remove(index); // the others stay where they lie
        System.arraycopy(progress, index + 1, progress, index, MAX_PIECES - index - 1);
        progress[MAX_PIECES - 1] = 0;
        changed();
        return piece;
    }

    /** The side (index in SIDES) this crucible sits at when there are others. */
    public int crucibleSide(int index) {
        return sides.get(index);
    }

    /** The place (index in CORNERS) this piece lies at. */
    public int pieceSlot(int index) {
        return slots.get(index);
    }

    /** How what is on this grill lies now. */
    public Layout layout() {
        if (laidOut == null) laidOut = layOut();
        return laidOut;
    }

    private Layout layOut() {
        int[] widths = new int[crucibles.size()];
        for (int i = 0; i < widths.length; i++) widths[i] = Crucibles.size(crucibles.get(i)).width;
        return layout(widths, sides.stream().mapToInt(Integer::intValue).toArray(), slots.stream().mapToInt(Integer::intValue).toArray());
    }

    /** As {@link #layout(int[], int[], int[])}, with the crucibles and pieces in the first places, in order. */
    public static Layout layout(int[] widths, int pieces) {
        int[] sides = new int[Math.min(widths.length, MAX_CRUCIBLES)], slots = new int[Math.min(pieces, MAX_PIECES)];
        for (int i = 0; i < sides.length; i++) sides[i] = i;
        for (int i = 0; i < slots.length; i++) slots[i] = i;
        return layout(widths, sides, slots);
    }

    /**
     * How crucibles this wide (pixels) at these sides and pieces at these places lie on the grill: the biggest size, from
     * full size down, at which all stays on the grate and nothing touches anything else.
     */
    public static Layout layout(int[] widths, int[] sides, int[] slots) {
        Layout layout = null;
        for (float scale = 1; scale >= SMALLEST - 1e-4F; scale -= SHRINK) {
            layout = layoutAt(widths, sides, slots, scale);
            if (fitsOnGrate(layout, widths)) return layout;
        }
        return layout == null ? layoutAt(widths, sides, slots, SMALLEST) : layout;
    }

    private static Layout layoutAt(int[] widths, int[] sides, int[] slots, float scale) {
        int count = sides.length;
        float[][] crucibles = new float[count][];
        for (int i = 0; i < count; i++) {
            if (count == 1) {
                crucibles[i] = new float[]{0, 0}; // alone: in the middle
            } else { // beside others: in the middle of its side, against the edge
                float out = HALF - widths[i] / 2F * scale;
                int[] side = SIDES[sides[i]];
                crucibles[i] = new float[]{side[0] * out, side[1] * out};
            }
        }
        float[][] pieces = new float[slots.length][];
        for (int i = 0; i < slots.length; i++) {
            int[] corner = CORNERS[slots[i]];
            int sign = corner[0] * corner[1];
            if (count == 0 && slots.length == 1) { // a lone piece: right in the middle
                pieces[i] = new float[]{0, 0, LONE_TURN};
            } else if (count == 0) { // pieces alone: in a square around the middle
                pieces[i] = new float[]{corner[0] * MIDDLE_SQUARE * scale, corner[1] * MIDDLE_SQUARE * scale, MIDDLE_TURN * sign};
            } else { // beside crucibles: in its corner, against the edge
                float out = HALF - reach(CORNER_TURN) * scale;
                pieces[i] = new float[]{corner[0] * out, corner[1] * out, CORNER_TURN * sign};
            }
        }
        return new Layout(scale, crucibles, pieces);
    }

    /** The first of these places (0 to {@code count} - 1) nobody holds. */
    private static int free(List<Integer> taken, int count) {
        for (int i = 0; i < count; i++) if (!taken.contains(i)) return i;
        return 0;
    }

    /** One place of its own for each thing: bad or repeated ones dropped, missing ones (a world saved before places) given the free ones in order. */
    private static void match(List<Integer> places, int things, int count) {
        List<Integer> kept = new ArrayList<>();
        for (int p : places) if (kept.size() < things && p >= 0 && p < count && !kept.contains(p)) kept.add(p);
        places.clear();
        places.addAll(kept);
        while (places.size() < things) places.add(free(places, count));
    }

    /** How far a piece at full size lying at this turn reaches from its middle along the grill's sides (pixels). */
    private static float reach(float turn) {
        double a = Math.toRadians(turn);
        return (float) (PIECE / 2 * (Math.abs(Math.cos(a)) + Math.abs(Math.sin(a))));
    }

    /** Whether everything in this layout stays on the grate and nothing touches anything else. */
    private static boolean fitsOnGrate(Layout layout, int[] widths) {
        List<float[][]> shapes = new ArrayList<>();
        for (int i = 0; i < layout.crucibles().length; i++) {
            shapes.add(square(layout.crucibles()[i][0], layout.crucibles()[i][1], widths[i] * layout.scale(), 0));
        }
        for (float[] piece : layout.pieces()) shapes.add(square(piece[0], piece[1], PIECE * layout.scale(), piece[2]));
        for (int i = 0; i < shapes.size(); i++) {
            for (float[] corner : shapes.get(i)) if (Math.abs(corner[0]) > HALF + 1e-3F || Math.abs(corner[1]) > HALF + 1e-3F) return false;
            for (int j = i + 1; j < shapes.size(); j++) if (!apart(shapes.get(i), shapes.get(j))) return false;
        }
        return true;
    }

    /**
     * The corners of a square this wide lying at this middle, turned like the renderer turns things round the Y axis
     * (x' = x cos + z sin, z' = z cos - x sin).
     */
    public static float[][] square(float x, float z, float width, float turn) {
        double a = Math.toRadians(turn), c = Math.cos(a), s = Math.sin(a);
        float h = width / 2;
        float[][] corners = new float[4][];
        int[][] signs = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        for (int k = 0; k < 4; k++) {
            float u = signs[k][0] * h, v = signs[k][1] * h;
            corners[k] = new float[]{(float) (x + u * c + v * s), (float) (z + v * c - u * s)};
        }
        return corners;
    }

    /** Whether two squares (their corners) are at least GAP apart along some side of either (they never overlap). */
    private static boolean apart(float[][] a, float[][] b) {
        for (float[][] shape : List.of(a, b)) {
            for (int k = 0; k < 2; k++) {
                float ax = shape[k + 1][0] - shape[k][0], az = shape[k + 1][1] - shape[k][1];
                float length = (float) Math.sqrt(ax * ax + az * az);
                ax /= length;
                az /= length;
                float aMin = Float.MAX_VALUE, aMax = -Float.MAX_VALUE, bMin = Float.MAX_VALUE, bMax = -Float.MAX_VALUE;
                for (float[] p : a) {
                    float d = p[0] * ax + p[1] * az;
                    aMin = Math.min(aMin, d);
                    aMax = Math.max(aMax, d);
                }
                for (float[] p : b) {
                    float d = p[0] * ax + p[1] * az;
                    bMin = Math.min(bMin, d);
                    bMax = Math.max(bMax, d);
                }
                if (aMax + GAP <= bMin || bMax + GAP <= aMin) return true;
            }
        }
        return false;
    }

    // ---- crucibles ----

    public List<ItemStack> crucibles() {
        return crucibles;
    }

    public boolean hasCrucible() {
        return !crucibles.isEmpty();
    }

    public boolean isEmpty() {
        return crucibles.isEmpty() && pieces.isEmpty();
    }

    /** Whether one more crucible fits (four of any size do). */
    public boolean fits(ItemStack crucible) {
        return crucibles.size() < MAX_CRUCIBLES;
    }

    /** Puts a crucible on the grill; false if there is no room. */
    public boolean addCrucible(ItemStack crucible) {
        if (!fits(crucible)) return false;
        appendCrucible(crucible);
        changed();
        return true;
    }

    private void appendCrucible(ItemStack crucible) {
        sides.add(free(sides, MAX_CRUCIBLES));
        crucibles.add(crucible);
    }

    private void removeCrucible(int index) {
        crucibles.remove(index);
        sides.remove(index); // the others stay at their sides
        laidOut = null;
    }

    /** What a look lands on: a crucible, or (if {@code piece}) one of the pieces. */
    public record Aim(boolean piece, int index) {}

    /** How far past the edge of a thing a look may pass and still be at it (pixels). */
    public static final float AIM_SLACK = 1.5F;
    /** How far a look reaches when finding what it is on (blocks). */
    private static final double AIM_REACH = 8;
    /** Where things stand on the grill and how thick a lying piece is taken to be (pixels over the grill's block). */
    private static final float ON_GRILL = 2, PIECE_BOTTOM = 1.5F, PIECE_TOP = 3.5F;

    /**
     * What this line of sight is on: the first thing it goes into, each taken as the box it is drawn in (a crucible its
     * width and height, a piece a thin plate), a little wider (AIM_SLACK). Null if it is on nothing the grill holds (it
     * may be at something under the grill: a lowered grill lets a look at the bed through).
     */
    public @Nullable Aim aimed(Vec3 eye, Vec3 look, boolean cruciblesOnly) {
        Aim best = null;
        double nearest = Double.MAX_VALUE;
        Layout layout = layout();
        float scale = layout.scale();
        Vec3 end = eye.add(look.scale(AIM_REACH));
        for (int i = 0; i < crucibles.size() && i < layout.crucibles().length; i++) {
            CrucibleSize size = Crucibles.size(crucibles.get(i));
            double at = hit(eye, end, layout.crucibles()[i], size.width * scale / 2 + AIM_SLACK, ON_GRILL, ON_GRILL + size.height() * scale);
            if (at < nearest) {
                nearest = at;
                best = new Aim(false, i);
            }
        }
        for (int i = 0; !cruciblesOnly && i < pieces.size() && i < layout.pieces().length; i++) {
            double at = hit(eye, end, layout.pieces()[i], PIECE * scale / 2 + AIM_SLACK, PIECE_BOTTOM, PIECE_TOP);
            if (at < nearest) {
                nearest = at;
                best = new Aim(true, i);
            }
        }
        return best;
    }

    /**
     * How far (squared, blocks) along the line of sight it goes into the box standing on this spot of the grill (pixels from
     * its middle, in the grill's own turn; a grill along Z is one along X turned a quarter); MAX_VALUE if it misses it.
     */
    private double hit(Vec3 eye, Vec3 end, float[] spot, float half, float bottom, float top) {
        boolean alongZ = getBlockState().getValue(GrillBlock.AXIS) == Direction.Axis.Z;
        double x = worldPosition.getX() + 0.5 + (alongZ ? -spot[1] : spot[0]) / 16.0, z = worldPosition.getZ() + 0.5 + (alongZ ? spot[0] : spot[1]) / 16.0;
        double y = worldPosition.getY();
        var crossed = new AABB(x - half / 16.0, y + bottom / 16.0, z - half / 16.0, x + half / 16.0, y + top / 16.0, z + half / 16.0).clip(eye, end);
        return crossed.isPresent() ? eye.distanceToSqr(crossed.get()) : Double.MAX_VALUE;
    }

    /** Whether this line of sight goes through the grill on its way down (the grill is wider than its block). */
    public boolean crossedBy(Vec3 eye, Vec3 look) {
        if (look.y >= 0 || eye.y <= worldPosition.getY()) return false;
        double t = (worldPosition.getY() + 1 / 16.0 - eye.y) / look.y;
        double x = eye.x + look.x * t - worldPosition.getX() - 0.5, z = eye.z + look.z * t - worldPosition.getZ() - 0.5;
        return Math.abs(x) <= HALF / 16.0 && Math.abs(z) <= HALF / 16.0;
    }

    /** One crucible of the grill (an index past the end: a new one), as a place a crucible sits in, for the clicks the forge shares. */
    public CrucibleHolder slot(int index) {
        return new CrucibleHolder() {
            @Override
            public ItemStack crucible() {
                return index < crucibles.size() ? crucibles.get(index) : ItemStack.EMPTY;
            }

            @Override
            public void setCrucible(ItemStack crucible) {
                if (index >= crucibles.size()) {
                    if (!crucible.isEmpty()) appendCrucible(crucible);
                } else if (crucible.isEmpty()) {
                    removeCrucible(index);
                } else {
                    crucibles.set(index, crucible);
                }
                changed();
            }

            @Override
            public boolean fits(ItemStack crucible) {
                return index < crucibles.size() || GrillBlockEntity.this.fits(crucible);
            }
        };
    }

    // ---- moving along the chain ----

    /** Takes everything out (when the grill moves along its chain), to put it in the new grill. */
    public Contents take() {
        Contents contents = new Contents(List.copyOf(crucibles), List.copyOf(sides), List.copyOf(pieces), List.copyOf(slots), heat, pulley);
        crucibles.clear();
        sides.clear();
        pieces.clear();
        slots.clear();
        laidOut = null;
        setChanged();
        return contents;
    }

    public void put(Contents contents) {
        crucibles.clear();
        crucibles.addAll(contents.crucibles());
        sides.clear();
        sides.addAll(contents.sides());
        match(sides, crucibles.size(), MAX_CRUCIBLES);
        pieces.clear();
        pieces.addAll(contents.pieces());
        slots.clear();
        slots.addAll(contents.slots());
        match(slots, pieces.size(), MAX_PIECES);
        heat = contents.heat();
        pulley = contents.pulley();
        changed();
    }

    /** How far above its block the grill is drawn at this time (game time + partial tick), easing into place. */
    public float slideOffset(long gameTime, float partialTicks) {
        if (slideStart == Long.MIN_VALUE) return 0;
        float t = ((gameTime - slideStart) + partialTicks) / SLIDE_TICKS; // long difference first: game time is too big for a float
        if (t <= 0) return slideFrom;
        if (t >= 1) return 0;
        return slideFrom * (1 - t * t * (3 - 2 * t));
    }

    /** It just moved here from the block above (down) or below: its picture starts where it was drawn and slides in. */
    public void slideIn(boolean down, float wasDrawnAt, long now) {
        slideFrom = wasDrawnAt + (down ? 1 : -1);
        slideStart = now;
        changed();
    }

    public record Contents(List<ItemStack> crucibles, List<Integer> sides, List<ItemStack> pieces, List<Integer> slots, float heat, @Nullable BlockPos pulley) {}

    private void changed() {
        laidOut = null;
        setChanged();
        if (level != null && !level.isClientSide()) {
            lastLook = Integer.MIN_VALUE;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level == null) return;
        for (ItemStack piece : pieces) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, Reheat.offFire(piece, level));
        for (ItemStack crucible : crucibles) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, crucible);
        pieces.clear();
        slots.clear();
        crucibles.clear();
        sides.clear();
        laidOut = null;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        crucibles.clear();
        crucibles.addAll(input.read("crucibles", ItemStack.CODEC.listOf()).orElse(List.of()));
        while (crucibles.size() > MAX_CRUCIBLES) crucibles.remove(crucibles.size() - 1);
        sides.clear();
        sides.addAll(input.read("crucible_sides", Codec.INT.listOf()).orElse(List.of()));
        match(sides, crucibles.size(), MAX_CRUCIBLES);
        pieces.clear();
        pieces.addAll(input.read("pieces", ItemStack.CODEC.listOf()).orElse(List.of()));
        while (pieces.size() > MAX_PIECES) pieces.remove(pieces.size() - 1);
        slots.clear();
        slots.addAll(input.read("piece_slots", Codec.INT.listOf()).orElse(List.of()));
        match(slots, pieces.size(), MAX_PIECES);
        laidOut = null;
        pulley = input.read("pulley", BlockPos.CODEC).orElse(null);
        heat = input.getFloatOr("heat", 0F);
        slideFrom = input.getFloatOr("slide_from", 0F);
        slideStart = input.getLongOr("slide_start", Long.MIN_VALUE);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("crucibles", ItemStack.CODEC.listOf(), List.copyOf(crucibles));
        output.store("crucible_sides", Codec.INT.listOf(), List.copyOf(sides));
        output.store("pieces", ItemStack.CODEC.listOf(), List.copyOf(pieces));
        output.store("piece_slots", Codec.INT.listOf(), List.copyOf(slots));
        if (pulley != null) output.store("pulley", BlockPos.CODEC, pulley);
        output.putFloat("heat", heat);
        output.putFloat("slide_from", slideFrom);
        output.putLong("slide_start", slideStart);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
