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
import net.minecraft.util.RandomSource;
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
 * The grill over a 3x3 bed: a grate one block and a third of each block around it wide (26 pixels).
 * It holds up to 3 crucibles, each in a corner of its own (three medium ones, or only two large ones),
 * and up to 3 cast pieces to reheat in the fourth corner. The grill's axis turns it to face the player who hung it.
 * It knows the pulley it hangs from (if the pulley goes, the grill falls). Its heat depends on how low
 * it hangs ({@link ForgeHeat#grill}).
 */
public class GrillBlockEntity extends BlockEntity {
    public static final int MAX_CRUCIBLES = 3, MAX_PIECES = 3;
    /** How wide the crucibles can be all together, in pixels (3 medium = 27, 2 large = 24). */
    public static final int WIDTH = 27;
    /** Half the grill's width in pixels (it reaches a third into the blocks beside it). */
    public static final float HALF = 8 + 16 / 3F;
    /** The middle of each corner (pixels in the block): crucibles in the first three, the pieces in the last. */
    private static final float NEAR = 8 - HALF / 2, FAR = 8 + HALF / 2;
    public static final float[][] CORNERS = {{NEAR, NEAR}, {FAR, NEAR}, {NEAR, FAR}, {FAR, FAR}};
    /** Where the pieces lie in the fourth corner (pixels in the block). */
    public static final float[][] PIECE_SPOTS = {{FAR - 4.75F, FAR - 4.75F}, {FAR + 2.75F, FAR - 3.25F}, {FAR - 1.75F, FAR + 2.75F}};

    private final List<ItemStack> crucibles = new ArrayList<>();
    /** The corner (CORNERS, one of the first three) each crucible sits in: the first free one when it is put there, kept until it is taken off, so taking one never moves the others. */
    private final List<Integer> corners = new ArrayList<>();
    private final List<ItemStack> pieces = new ArrayList<>();
    /** The spot (PIECE_SPOTS) each piece lies on: a free one at random when it is laid down, kept until it is taken off, so taking one never moves the others. */
    private final List<Integer> slots = new ArrayList<>();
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
        List<Integer> free = freeSlots();
        pieces.add(piece);
        slots.add(free.get((level == null ? RandomSource.create() : level.getRandom()).nextInt(free.size())));
        progress[pieces.size() - 1] = 0;
        changed();
        return true;
    }

    /** Takes this piece off (the ones after it move up, each keeping how far it has reheated). */
    public ItemStack takePiece(int index) {
        ItemStack piece = pieces.remove(index);
        slots.remove(index); // the others stay where they lie
        System.arraycopy(progress, index + 1, progress, index, MAX_PIECES - index - 1);
        progress[MAX_PIECES - 1] = 0;
        changed();
        return piece;
    }

    /** The spot (index in PIECE_SPOTS) this piece lies on. */
    public int pieceSlot(int index) {
        return slots.get(index);
    }

    private List<Integer> freeSlots() {
        List<Integer> free = new ArrayList<>();
        for (int s = 0; s < PIECE_SPOTS.length; s++) if (!slots.contains(s)) free.add(s);
        return free;
    }

    /** One spot of its own for each piece: bad or repeated ones dropped, missing ones (a world saved before spots) given the free ones in order. */
    private void matchSlots() {
        List<Integer> kept = new ArrayList<>();
        for (int s : slots) if (kept.size() < pieces.size() && s >= 0 && s < PIECE_SPOTS.length && !kept.contains(s)) kept.add(s);
        slots.clear();
        slots.addAll(kept);
        while (slots.size() < pieces.size()) slots.add(freeSlots().get(0));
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

    /** Whether one more crucible of this size fits beside the others. */
    public boolean fits(ItemStack crucible) {
        int width = Crucibles.size(crucible).width;
        for (ItemStack other : crucibles) width += Crucibles.size(other).width;
        return crucibles.size() < MAX_CRUCIBLES && width <= WIDTH;
    }

    /** Puts a crucible in the first free corner; false if it does not fit. */
    public boolean addCrucible(ItemStack crucible) {
        if (!fits(crucible)) return false;
        appendCrucible(crucible);
        changed();
        return true;
    }

    /** The corner (index in CORNERS) this crucible sits in. */
    public int crucibleCorner(int index) {
        return corners.get(index);
    }

    private void appendCrucible(ItemStack crucible) {
        crucibles.add(crucible);
        corners.add(freeCorners().get(0));
    }

    private void removeCrucible(int index) {
        crucibles.remove(index);
        corners.remove(index); // the others stay in their corners
    }

    private List<Integer> freeCorners() {
        List<Integer> free = new ArrayList<>();
        for (int c = 0; c < MAX_CRUCIBLES; c++) if (!corners.contains(c)) free.add(c);
        return free;
    }

    /** A corner of its own for each crucible: bad or repeated ones dropped, missing ones (a world saved before corners) given the free ones in order. */
    private void matchCorners() {
        while (crucibles.size() > MAX_CRUCIBLES) crucibles.remove(crucibles.size() - 1);
        List<Integer> kept = new ArrayList<>();
        for (int c : corners) if (kept.size() < crucibles.size() && c >= 0 && c < MAX_CRUCIBLES && !kept.contains(c)) kept.add(c);
        corners.clear();
        corners.addAll(kept);
        while (corners.size() < crucibles.size()) corners.add(freeCorners().get(0));
    }

    /** What a look lands on: a crucible, or (if {@code piece}) one of the pieces. */
    public record Aim(boolean piece, int index) {}

    /**
     * What this line of sight points at: whatever is drawn closest to it (the size of the thing counted, so the edge of a
     * big crucible still is that crucible). Null if the grill holds nothing it could be.
     */
    public @Nullable Aim aimed(Vec3 eye, Vec3 look, boolean cruciblesOnly) {
        Aim best = null;
        double bestOff = Double.MAX_VALUE;
        for (int i = 0; i < crucibles.size(); i++) {
            double off = offAim(eye, look, CORNERS[corners.get(i)], 5) - Crucibles.size(crucibles.get(i)).width / 32.0;
            if (off < bestOff) {
                bestOff = off;
                best = new Aim(false, i);
            }
        }
        for (int i = 0; !cruciblesOnly && i < pieces.size(); i++) {
            double off = offAim(eye, look, PIECE_SPOTS[slots.get(i)], 3) - 4 / 16.0;
            if (off < bestOff) {
                bestOff = off;
                best = new Aim(true, i);
            }
        }
        return best;
    }

    /** How far a spot of the grill (pixels, in the grill's own turn) is from the line of sight. A grill along Z is one along X turned a quarter. */
    private double offAim(Vec3 eye, Vec3 look, float[] spot, float height) {
        boolean alongZ = getBlockState().getValue(GrillBlock.AXIS) == Direction.Axis.Z;
        float x = (alongZ ? 8 - spot[1] : spot[0] - 8) / 16F, z = (alongZ ? spot[0] - 8 : spot[1] - 8) / 16F;
        return Grills.offAim(eye, look, worldPosition.getX() + 0.5 + x, worldPosition.getY() + height / 16.0, worldPosition.getZ() + 0.5 + z);
    }

    /** Whether this line of sight goes through the grill on its way down (the grill is wider than its block). */
    public boolean crossedBy(Vec3 eye, Vec3 look) {
        if (look.y >= 0 || eye.y <= worldPosition.getY()) return false;
        double t = (worldPosition.getY() + 1 / 16.0 - eye.y) / look.y;
        double x = eye.x + look.x * t - worldPosition.getX() - 0.5, z = eye.z + look.z * t - worldPosition.getZ() - 0.5;
        return Math.abs(x) <= HALF / 16.0 && Math.abs(z) <= HALF / 16.0;
    }

    /** One crucible of the grill (an index past the end: a new one, in the first free corner), as a place a crucible sits in, for the clicks the forge shares. */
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
        Contents contents = new Contents(List.copyOf(crucibles), List.copyOf(corners), List.copyOf(pieces), List.copyOf(slots), heat, pulley);
        crucibles.clear();
        corners.clear();
        pieces.clear();
        slots.clear();
        setChanged();
        return contents;
    }

    public void put(Contents contents) {
        crucibles.clear();
        crucibles.addAll(contents.crucibles());
        corners.clear();
        corners.addAll(contents.corners());
        matchCorners();
        pieces.clear();
        pieces.addAll(contents.pieces());
        slots.clear();
        slots.addAll(contents.slots());
        matchSlots();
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

    public record Contents(List<ItemStack> crucibles, List<Integer> corners, List<ItemStack> pieces, List<Integer> slots, float heat, @Nullable BlockPos pulley) {}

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
        for (ItemStack piece : pieces) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, piece);
        for (ItemStack crucible : crucibles) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, crucible);
        pieces.clear();
        slots.clear();
        crucibles.clear();
        corners.clear();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        crucibles.clear();
        crucibles.addAll(input.read("crucibles", ItemStack.CODEC.listOf()).orElse(List.of()));
        corners.clear();
        corners.addAll(input.read("crucible_corners", Codec.INT.listOf()).orElse(List.of()));
        matchCorners();
        pieces.clear();
        pieces.addAll(input.read("pieces", ItemStack.CODEC.listOf()).orElse(List.of()));
        slots.clear();
        slots.addAll(input.read("piece_slots", Codec.INT.listOf()).orElse(List.of()));
        matchSlots();
        pulley = input.read("pulley", BlockPos.CODEC).orElse(null);
        heat = input.getFloatOr("heat", 0F);
        slideFrom = input.getFloatOr("slide_from", 0F);
        slideStart = input.getLongOr("slide_start", Long.MIN_VALUE);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("crucibles", ItemStack.CODEC.listOf(), List.copyOf(crucibles));
        output.store("crucible_corners", Codec.INT.listOf(), List.copyOf(corners));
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
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
