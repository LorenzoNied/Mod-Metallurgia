package com.metallurgia.forge;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModBlocks;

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
    /** The corners the pieces take beside crucibles (x, z directions) and each one's turn (degrees). */
    private static final int[][] CORNERS = {{1, 1, 25}, {-1, -1, 25}, {-1, 1, -25}, {1, -1, -25}};
    /**
     * Pieces alone, around the middle, for 1 to 4 of them: x, z (pixels) and turn (degrees). A piece is 7.7 pixels
     * wide, 8.9 across at a turn of 10 degrees, so these never lie on each other (grillLayoutNeverOverlaps).
     */
    private static final float[][][] PIECE_LAYOUTS = {
            {{0, 0, 20}},
            {{-3.6F, -3.6F, 10}, {3.6F, 3.6F, 100}},
            {{0, -5.7F, 10}, {4.95F, 2.9F, 100}, {-4.95F, 2.9F, -10}},
            {{-4.6F, -4.6F, 10}, {4.6F, -4.6F, -10}, {-4.6F, 4.6F, -10}, {4.6F, 4.6F, 10}}};

    /**
     * Where everything lies: how big it is drawn (1: full size), each crucible's middle {x, z} and each piece's {x, z, turn},
     * in pixels from the grill's middle, in the grill's own turn.
     */
    public record Layout(float scale, float[][] crucibles, float[][] pieces) {}

    private final List<ItemStack> crucibles = new ArrayList<>();
    private final List<ItemStack> pieces = new ArrayList<>();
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
            level.playSound(null, pos, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.7F, grill.slideFrom > 0 ? 0.8F : 1.2F);
        } else if (sliding == SLIDE_TICKS) {
            level.playSound(null, pos, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.6F, grill.slideFrom > 0 ? 0.7F : 1.1F);
        }
        int speed = ForgeHeat.meltSpeed(level, pos);
        for (int i = grill.crucibles.size() - 1; i >= 0; i--) {
            if (Crucibles.tick(server, pos, grill.crucibles.get(i), grill.heat, speed)) grill.crucibles.remove(i);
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
        pieces.add(piece);
        progress[pieces.size() - 1] = 0;
        changed();
        return true;
    }

    /** Takes this piece off (the ones after it move up, each keeping how far it has reheated). */
    public ItemStack takePiece(int index) {
        ItemStack piece = Reheat.offFire(pieces.remove(index), level);
        System.arraycopy(progress, index + 1, progress, index, MAX_PIECES - index - 1);
        progress[MAX_PIECES - 1] = 0;
        changed();
        return piece;
    }

    /** How what is on this grill lies now. */
    public Layout layout() {
        int[] widths = new int[crucibles.size()];
        for (int i = 0; i < widths.length; i++) widths[i] = Crucibles.size(crucibles.get(i)).width;
        return layout(widths, pieces.size());
    }

    /**
     * How crucibles this wide (pixels) and this many pieces lie on the grill: the biggest size, from full size down,
     * at which all stays on the grate and nothing touches anything else.
     */
    public static Layout layout(int[] widths, int pieces) {
        int count = Math.min(widths.length, MAX_CRUCIBLES);
        pieces = Math.min(pieces, MAX_PIECES);
        Layout layout = null;
        for (float scale = 1; scale >= SMALLEST - 1e-4F; scale -= SHRINK) {
            layout = layoutAt(widths, count, pieces, scale);
            if (fitsOnGrate(layout, widths)) return layout;
        }
        return layout == null ? layoutAt(widths, count, pieces, SMALLEST) : layout;
    }

    private static Layout layoutAt(int[] widths, int count, int pieceCount, float scale) {
        float[][] crucibles = new float[count][];
        for (int i = 0; i < count; i++) {
            if (count == 1) {
                crucibles[i] = new float[]{0, 0}; // alone: in the middle
            } else { // beside others: in the middle of a side, against the edge
                float out = HALF - widths[i] / 2F * scale;
                crucibles[i] = new float[]{SIDES[i][0] * out, SIDES[i][1] * out};
            }
        }
        float[][] pieces = new float[pieceCount][];
        for (int i = 0; i < pieceCount; i++) {
            if (count == 0) { // alone: around the middle
                float[] spot = PIECE_LAYOUTS[pieceCount - 1][i];
                pieces[i] = new float[]{spot[0] * scale, spot[1] * scale, spot[2]};
            } else { // beside crucibles: in a corner, against the edge
                int[] corner = CORNERS[i];
                float out = HALF - reach(corner[2]) * scale;
                pieces[i] = new float[]{corner[0] * out, corner[1] * out, corner[2]};
            }
        }
        return new Layout(scale, crucibles, pieces);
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
        crucibles.add(crucible);
        changed();
        return true;
    }

    /** What a look lands on: a crucible, or (if {@code piece}) one of the pieces. */
    public record Aim(boolean piece, int index) {}

    /** How far past the edge of a thing a look may pass and still be at it (blocks): a pixel and a half. */
    public static final double AIM_SLACK = 1.5 / 16;

    /**
     * What this line of sight points at: whatever is drawn closest to it (the size of the thing counted, so the edge of a
     * big crucible still is that crucible), if the look is on it. Null if it is on nothing the grill holds (it may be
     * at something under the grill: a lowered grill lets a look at the bed through).
     */
    public @Nullable Aim aimed(Vec3 eye, Vec3 look, boolean cruciblesOnly) {
        Aim best = null;
        double bestOff = Double.MAX_VALUE;
        Layout layout = layout();
        for (int i = 0; i < crucibles.size() && i < layout.crucibles().length; i++) {
            double off = offAim(eye, look, layout.crucibles()[i], 5 * layout.scale()) - Crucibles.size(crucibles.get(i)).width * layout.scale() / 32.0;
            if (off < bestOff) {
                bestOff = off;
                best = new Aim(false, i);
            }
        }
        for (int i = 0; !cruciblesOnly && i < pieces.size() && i < layout.pieces().length; i++) {
            double off = offAim(eye, look, layout.pieces()[i], 3) - 4 * layout.scale() / 16.0;
            if (off < bestOff) {
                bestOff = off;
                best = new Aim(true, i);
            }
        }
        return bestOff <= AIM_SLACK ? best : null;
    }

    /** How far a spot of the grill (pixels from its middle, in the grill's own turn) is from the line of sight. A grill along Z is one along X turned a quarter. */
    private double offAim(Vec3 eye, Vec3 look, float[] spot, float height) {
        boolean alongZ = getBlockState().getValue(GrillBlock.AXIS) == Direction.Axis.Z;
        float x = (alongZ ? -spot[1] : spot[0]) / 16F, z = (alongZ ? spot[0] : spot[1]) / 16F;
        return Grills.offAim(eye, look, worldPosition.getX() + 0.5 + x, worldPosition.getY() + height / 16.0, worldPosition.getZ() + 0.5 + z);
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
                    if (!crucible.isEmpty()) crucibles.add(crucible);
                } else if (crucible.isEmpty()) {
                    crucibles.remove(index);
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
        Contents contents = new Contents(List.copyOf(crucibles), List.copyOf(pieces), heat, pulley);
        crucibles.clear();
        pieces.clear();
        setChanged();
        return contents;
    }

    public void put(Contents contents) {
        crucibles.clear();
        crucibles.addAll(contents.crucibles());
        pieces.clear();
        pieces.addAll(contents.pieces());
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

    public record Contents(List<ItemStack> crucibles, List<ItemStack> pieces, float heat, @Nullable BlockPos pulley) {}

    private void changed() {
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
        crucibles.clear();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        crucibles.clear();
        crucibles.addAll(input.read("crucibles", ItemStack.CODEC.listOf()).orElse(List.of()));
        while (crucibles.size() > MAX_CRUCIBLES) crucibles.remove(crucibles.size() - 1);
        pieces.clear();
        pieces.addAll(input.read("pieces", ItemStack.CODEC.listOf()).orElse(List.of()));
        pulley = input.read("pulley", BlockPos.CODEC).orElse(null);
        heat = input.getFloatOr("heat", 0F);
        slideFrom = input.getFloatOr("slide_from", 0F);
        slideStart = input.getLongOr("slide_start", Long.MIN_VALUE);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("crucibles", ItemStack.CODEC.listOf(), List.copyOf(crucibles));
        output.store("pieces", ItemStack.CODEC.listOf(), List.copyOf(pieces));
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
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
