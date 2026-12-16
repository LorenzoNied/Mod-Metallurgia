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
 * The grill over a 3x3 bed: a grate nearly as wide as the bed (46 pixels). It holds up to 4 crucibles of any size and
 * up to 3 cast pieces to reheat, laid out by how many there are: things alone go in the middle; a lone crucible with
 * pieces sits to one side and the pieces to the other; two or more crucibles go to the middle of the sides (left,
 * right, back, front), the pieces between them. The grill's axis turns it to face the player who hung it.
 * It knows the pulley it hangs from (if the pulley goes, the grill falls). Its heat depends on how low
 * it hangs ({@link ForgeHeat#grill}).
 */
public class GrillBlockEntity extends BlockEntity {
    public static final int MAX_CRUCIBLES = 4, MAX_PIECES = 3;
    /** Half the grill's width in pixels: it covers nearly the whole 3x3 bed (models/block/forge_grill.json). */
    public static final float HALF = 23;
    /**
     * How far from the middle crucibles beside others sit (pixels), in the middle of a side: four large ones (12 pixels)
     * fit, with room between them for the pieces.
     */
    public static final float SIDE = 15.5F;
    /** A lone crucible with pieces beside it: the crucible this far to one side, the pieces this far to the other (pixels). */
    public static final float LONE_CRUCIBLE = 8F, LONE_PIECES = 7F;
    /** The middle of each side (x, z in pixels from the grill's middle), in the order crucibles take them: left, right, back, front. */
    private static final float[][] SIDES = {{-SIDE, 0}, {SIDE, 0}, {0, -SIDE}, {0, SIDE}};
    /**
     * The pieces around their middle, for 1, 2 and 3 of them: x, z (pixels) and turn (degrees). A piece is 7.7 pixels wide,
     * 8.9 across at a turn of 10 degrees, so these never lie on each other, and stay clear of four large crucibles.
     */
    private static final float[][][] PIECE_LAYOUTS = {
            {{0, 0, 20}},
            {{-3.4F, -3.4F, 10}, {3.4F, 3.4F, 100}},
            {{0, -4F, 10}, {4.59F, 3.95F, 100}, {-4.59F, 3.95F, -10}}};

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
        ItemStack piece = pieces.remove(index);
        System.arraycopy(progress, index + 1, progress, index, MAX_PIECES - index - 1);
        progress[MAX_PIECES - 1] = 0;
        changed();
        return piece;
    }

    /** Where crucible {@code i} of {@code count} sits, with {@code pieces} pieces beside: x, z in pixels from the grill's middle. */
    public static float[] crucibleSpot(int i, int count, int pieces) {
        if (count == 1) return pieces == 0 ? new float[]{0, 0} : new float[]{-LONE_CRUCIBLE, 0};
        return SIDES[Math.min(i, SIDES.length - 1)];
    }

    /** Where piece {@code i} of {@code count} lies, with {@code crucibles} crucibles beside: x, z in pixels from the grill's middle, and its turn. */
    public static float[] pieceSpot(int i, int count, int crucibles) {
        float[] spot = PIECE_LAYOUTS[Math.min(count, MAX_PIECES) - 1][Math.min(i, MAX_PIECES - 1)];
        return new float[]{spot[0] + (crucibles == 1 ? LONE_PIECES : 0), spot[1], spot[2]};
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

    /**
     * What this line of sight points at: whatever is drawn closest to it (the size of the thing counted, so the edge of a
     * big crucible still is that crucible). Null if the grill holds nothing it could be.
     */
    public @Nullable Aim aimed(Vec3 eye, Vec3 look, boolean cruciblesOnly) {
        Aim best = null;
        double bestOff = Double.MAX_VALUE;
        for (int i = 0; i < crucibles.size(); i++) {
            double off = offAim(eye, look, crucibleSpot(i, crucibles.size(), pieces.size()), 5) - Crucibles.size(crucibles.get(i)).width / 32.0;
            if (off < bestOff) {
                bestOff = off;
                best = new Aim(false, i);
            }
        }
        for (int i = 0; !cruciblesOnly && i < pieces.size(); i++) {
            double off = offAim(eye, look, pieceSpot(i, pieces.size(), crucibles.size()), 3) - 4 / 16.0;
            if (off < bestOff) {
                bestOff = off;
                best = new Aim(true, i);
            }
        }
        return best;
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
        for (ItemStack piece : pieces) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, piece);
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
