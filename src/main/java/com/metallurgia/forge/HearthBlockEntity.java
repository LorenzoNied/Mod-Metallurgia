package com.metallurgia.forge;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.furnace.FurnaceFuel;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataMaps;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * A forge hearth: the fuel piled on it (bottom piece first), the piece burning now, its temperature
 * and the ash. While lit it burns one piece after the other; the temperature moves towards the fuel's
 * (more with the bellows: up to +30%), faster for hotter fuels. As a 1x1 forge it heats a small
 * crucible on its embers to 75% of its own temperature (at most 2400 °C).
 * In a 3x3 bed ({@link ForgeBeds}) the center hearth holds the one pile (up to 64 pieces) and a crucible
 * of any size, heated to the bed's full temperature (at most 3500 °C); the other eight only show its heat.
 * Instead of a crucible, cast pieces can lie on the embers to be reheated: one on a lone hearth, three in
 * the middle of a bed ({@link Reheat}).
 */
public class HearthBlockEntity extends BlockEntity implements CrucibleHolder {
    public static final int MAX_FUEL = 8, MAX_BED_FUEL = 64, MAX_ASH = 8;
    /** A netherite forge heats this many times faster and, while it has a fire, cools this many times slower (out of fuel it loses heat fast). */
    public static final double NETHERITE_HEATING = 10.0, NETHERITE_COOLING = 0.1;
    /** Cast pieces reheating on the embers: one on a lone hearth, three in the middle of a bed. */
    public static final int MAX_PIECES = 1, MAX_BED_PIECES = 3;
    /** The 1x1 forge: share of the hearth's heat its crucible gets, and the most it can reach. */
    public static final float SINGLE_SHARE = 0.75F;
    public static final int SINGLE_MAX = 2400;
    /** The crucible in the middle of a 3x3 bed: the bed's heat, up to this. */
    public static final int BED_MAX = 3500;

    private final List<ItemStack> fuel = new ArrayList<>();
    private ItemStack burning = ItemStack.EMPTY;
    private int burnTime, burnTotal, burnTemperature;
    private boolean lit;
    private float temperature = Float.NaN;
    private float bellows;
    private int ash;
    private ItemStack crucible = ItemStack.EMPTY;
    /**
     * Pieces lying here to reheat, held hot by the fire with their heat set ahead in time (Reheat): every way off the
     * hearth goes through Reheat.offFire (takePiece, absorb, leftAlone, the drops when it breaks).
     */
    private final List<ItemStack> pieces = new ArrayList<>();
    private final int[] reheat = new int[MAX_BED_PIECES];
    /**
     * Where each piece lies on a bed's heap: x and z (pixels from the middle) and its turn (degrees). Chosen at random
     * when it is laid down and kept until it is taken off, so taking one off never moves the others (a lone hearth
     * draws its one piece in the middle, turned the same).
     */
    private final List<float[]> spots = new ArrayList<>();
    /**
     * The spots lie this far from the middle (pixels), at least a quarter turn apart: two pieces (6.4 pixels wide, 9.1
     * across the corners, however turned) are then at least 9.6 pixels apart and never overlap.
     */
    public static final float SPOT_NEAR = 6.8F, SPOT_FAR = 8F;
    /** The fewest degrees between two spots; the second one also stays within SPOT_MOST of the first, leaving room for a third. */
    private static final int SPOT_GAP = 90, SPOT_MOST = 150;
    private static final Codec<List<List<Float>>> SPOTS_CODEC = Codec.FLOAT.listOf().listOf();
    private int lastLook = Integer.MIN_VALUE;

    public HearthBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORGE_HEARTH.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HearthBlockEntity hearth) {
        hearth.tick((ServerLevel) level, state);
    }

    private void tick(ServerLevel level, BlockState state) {
        int ambient = ForgeHeat.ambient(level); // hotter in the Nether
        if (Float.isNaN(temperature)) temperature = ambient;
        // The eight around the middle of a bed burn nothing themselves: they glow with the middle's heat.
        if (state.getValue(HearthBlock.PART).formed() && state.getValue(HearthBlock.PART) != BedPart.CENTER) {
            HearthBlockEntity middle = master();
            if (middle != this) {
                temperature = middle.temperature();
                lit = middle.lit;
            }
            int heat = HeatColor.step(temperature);
            if (state.getValue(HearthBlock.LIT) != lit || state.getValue(HearthBlock.HEAT) != heat) {
                level.setBlock(worldPosition, state.setValue(HearthBlock.LIT, lit).setValue(HearthBlock.HEAT, heat), 3);
            }
            return;
        }
        // Burning: one piece after the other while lit.
        if (lit && burnTime <= 0) {
            if (!burning.isEmpty()) {
                if (!burning.is(Items.LAVA_BUCKET)) ash = Math.min(MAX_ASH, ash + 1); // lava leaves no ash
                burning = ItemStack.EMPTY;
            }
            // Lava only burns in a netherite forge: in any other (a mixed bed took it in) the bucket comes back out.
            while (!fuel.isEmpty() && fuel.get(0).is(Items.LAVA_BUCKET) && !isNetherite()) {
                Block.popResource(level, worldPosition.above(), fuel.remove(0));
            }
            FurnaceFuel next = fuel.isEmpty() ? null : ModDataMaps.fuel(fuel.get(0));
            if (next == null) {
                lit = false; // burned out
                fuel.clear();
            } else {
                burning = fuel.remove(0);
                burnTime = burnTotal = next.burnTime();
                burnTemperature = next.temperature();
            }
        }
        if (burning.is(Items.LAVA_BUCKET) && burnTime > 0 && !isNetherite()) burnTime = 0; // no longer a netherite forge: the lava goes out
        if (lit && burnTime > 0) burnTime--;
        if (bellows > 0) bellows = Math.max(0, bellows - FurnaceConfig.BELLOWS_DECAY.get().floatValue() / 20F);

        float target = lit && burnTime > 0 ? burnTemperature * (1 + bellows) * ForgeHeat.netherHeat(level) : ambient;
        boolean netherite = isNetherite();
        double perSecond = target > temperature
                ? FurnaceConfig.HEATING_RATE.get() * Math.max(0.4, burnTemperature / 1600.0) * (bellows > 0 ? 1.5 : 1.0) * (netherite ? NETHERITE_HEATING : 1.0)
                : netherite && !(lit && burnTime > 0) ? Math.max(FurnaceConfig.COOLING_RATE.get() * NETHERITE_COOLING, (temperature - ambient) * FurnaceConfig.NETHERITE_OUT_OF_FUEL_COOLING.get())
                : FurnaceConfig.COOLING_RATE.get() * (netherite ? NETHERITE_COOLING : 1.0);
        float rate = (float) perSecond / 20F;
        temperature += Math.max(-rate, Math.min(rate, target - temperature));

        float heat = isBedCenter() ? bedHeat() : singleHeat(); // what the crucible and the pieces get
        if (!crucible.isEmpty() && Crucibles.tick(level, worldPosition, crucible, heat, meltSpeed())) {
            crucible = ItemStack.EMPTY;
        }
        ItemStack[] hot = new ItemStack[1];
        for (int i = 0; i < pieces.size(); i++) {
            reheat[i] = Reheat.tick(level, worldPosition, pieces.get(i), heat, reheat[i], hot);
            if (hot[0] != null) {
                pieces.set(i, hot[0]);
                lastLook = Integer.MIN_VALUE;
            }
        }

        int step = HeatColor.step(temperature);
        if (state.getValue(HearthBlock.LIT) != lit || state.getValue(HearthBlock.HEAT) != step) {
            level.setBlock(worldPosition, state.setValue(HearthBlock.LIT, lit).setValue(HearthBlock.HEAT, step), 3);
        }
        setChanged();
        int look = fuel.size() * 7 + (burning.isEmpty() ? 0 : 3) + ash * 101 + Math.round(HeatColor.strength(temperature) * 16) * 1009
                + Math.round(temperature / 100) * 10007 + CrucibleBlockEntity.look(level, crucible) * 31 + pieces.size() * 7919
                + (burning.is(Items.LAVA_BUCKET) ? Math.round(burnLeft() * 16) * 104729 : 0); // the layer of lava goes down as it burns
        if (look != lastLook) {
            lastLook = look;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** The heat a crucible on this hearth gets (the 1x1 forge). */
    public float singleHeat() {
        return Math.min((isNetherite() ? FurnaceConfig.NETHERITE_SINGLE_MAX.get() : SINGLE_MAX) * netherHeat(), temperature() * SINGLE_SHARE);
    }

    /** The heat the crucible in the middle of a 3x3 bed gets. */
    public float bedHeat() {
        return Math.min((isNetherite() ? FurnaceConfig.NETHERITE_BED_MAX.get() : BED_MAX) * netherHeat(), temperature());
    }

    /** In the Nether the forge's heat limits are higher. */
    private float netherHeat() {
        return level == null ? 1F : ForgeHeat.netherHeat(level);
    }

    /** Lava is on the fire right now. */
    public boolean burningLava() {
        return lit && burnTime > 0 && burning.is(Items.LAVA_BUCKET);
    }

    /** How many times faster than a stone forge this one heats its crucibles and melts what is in them. */
    public int meltSpeed() {
        return !isNetherite() ? 1 : burningLava() ? FurnaceConfig.LAVA_MELTING.get() : FurnaceConfig.NETHERITE_MELTING.get();
    }

    // ---- the 3x3 bed ----

    /** Where this hearth sits (alone, or one of the nine places of a bed). */
    public BedPart part() {
        return getBlockState().getValue(HearthBlock.PART);
    }

    private boolean netherite;
    private long netheriteAt = -1000; // not looked yet (far enough back to look at once)

    /** A netherite forge: this hearth alone, or a bed whose nine hearths are all netherite (looked at again once a second). */
    public boolean isNetherite() {
        if (level == null) return false;
        long now = level.getGameTime();
        if (now - netheriteAt >= 20 || now < netheriteAt) {
            netherite = lookNetherite();
            netheriteAt = now;
        }
        return netherite;
    }

    private boolean lookNetherite() {
        if (!part().formed()) return getBlockState().getBlock() instanceof HearthBlock block && block.netherite();
        BlockPos center = master().getBlockPos();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!(level.getBlockState(center.offset(dx, 0, dz)).getBlock() instanceof HearthBlock block && block.netherite())) return false;
            }
        }
        return true;
    }

    public boolean isBedCenter() {
        return part() == BedPart.CENTER;
    }

    /** The hearth that burns and holds the crucible: the middle of this hearth's bed, or this one. */
    public HearthBlockEntity master() {
        BedPart part = part();
        if (!part.formed() || part == BedPart.CENTER || level == null) return this;
        return level.getBlockEntity(worldPosition.offset(-part.dx, 0, -part.dz)) instanceof HearthBlockEntity middle ? middle : this;
    }

    public int maxFuel() {
        return isBedCenter() ? MAX_BED_FUEL : MAX_FUEL;
    }

    /** The bed formed: this middle hearth takes the fuel, ash and heat of a hearth around it (what does not fit, and its crucible, drop). */
    void absorb(ServerLevel level, HearthBlockEntity side) {
        List<ItemStack> moving = new ArrayList<>();
        if (!side.burning.isEmpty()) moving.add(side.burning);
        moving.addAll(side.fuel);
        for (ItemStack piece : moving) {
            if (fuel.size() + (burning.isEmpty() ? 0 : 1) < MAX_BED_FUEL) fuel.add(piece);
            else Containers.dropItemStack(level, side.worldPosition.getX() + 0.5, side.worldPosition.getY() + 1, side.worldPosition.getZ() + 0.5, piece);
        }
        if (!side.crucible.isEmpty()) Containers.dropItemStack(level, side.worldPosition.getX() + 0.5, side.worldPosition.getY() + 1, side.worldPosition.getZ() + 0.5, side.crucible);
        for (ItemStack piece : side.pieces) Containers.dropItemStack(level, side.worldPosition.getX() + 0.5, side.worldPosition.getY() + 1, side.worldPosition.getZ() + 0.5, Reheat.offFire(piece, level));
        side.pieces.clear();
        side.spots.clear();
        ash = Math.min(MAX_ASH, ash + side.ash);
        lit |= side.lit && !fuel.isEmpty();
        temperature = Math.max(temperature(), side.temperature());
        side.fuel.clear();
        side.burning = ItemStack.EMPTY;
        side.burnTime = 0;
        side.crucible = ItemStack.EMPTY;
        side.ash = 0;
        side.changed();
        changed();
    }

    /** The bed came apart: this hearth keeps what a lone hearth holds (the rest of the pile, and a crucible too big for it, drop). */
    void leftAlone(ServerLevel level) {
        while (fuel.size() + (burning.isEmpty() ? 0 : 1) > MAX_FUEL && !fuel.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, fuel.remove(fuel.size() - 1));
        }
        if (!crucible.isEmpty() && Crucibles.size(crucible) != CrucibleSize.SMALL) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, crucible);
            crucible = ItemStack.EMPTY;
        }
        while (pieces.size() > MAX_PIECES) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, Reheat.offFire(pieces.remove(pieces.size() - 1), level));
        }
        matchSpots();
        changed();
    }

    // ---- pieces to reheat ----

    public List<ItemStack> pieces() {
        return pieces;
    }

    public int maxPieces() {
        return isBedCenter() ? MAX_BED_PIECES : MAX_PIECES;
    }

    /** Lays a cast piece on the embers; false if a crucible is there or there is no room. */
    public boolean addPiece(ItemStack piece) {
        if (!crucible.isEmpty() || pieces.size() >= maxPieces()) return false;
        pieces.add(piece);
        reheat[pieces.size() - 1] = 0;
        spots.add(newSpot(spots, level == null ? RandomSource.create() : level.getRandom()));
        changed();
        return true;
    }

    public ItemStack takePiece() {
        return pieces.isEmpty() ? ItemStack.EMPTY : takePiece(pieces.size() - 1);
    }

    /** Takes this piece off (the ones after it move up, each keeping how far it has reheated). */
    public ItemStack takePiece(int index) {
        ItemStack piece = Reheat.offFire(pieces.remove(index), level);
        spots.remove(index); // the others stay where they lie
        System.arraycopy(reheat, index + 1, reheat, index, MAX_BED_PIECES - index - 1);
        reheat[MAX_BED_PIECES - 1] = 0;
        changed();
        return piece;
    }

    /** Where each piece lies (see {@link #spots}): x and z in pixels from the middle, and its turn. */
    public List<float[]> spots() {
        return spots;
    }

    /**
     * A spot for one more piece, at random, clear of the ones taken: SPOT_NEAR to SPOT_FAR from the middle and at least
     * SPOT_GAP degrees from each other spot (with only one, at most SPOT_MOST from it, so a third always fits).
     */
    public static float[] newSpot(List<float[]> taken, RandomSource random) {
        List<Integer> free = new ArrayList<>();
        int bestGap = -1;
        List<Integer> widest = new ArrayList<>();
        for (int angle = 0; angle < 360; angle++) {
            int nearest = 180;
            boolean ok = true;
            for (float[] spot : taken) {
                int gap = gap(angle, Math.round((float) Math.toDegrees(Math.atan2(spot[1], spot[0]))));
                nearest = Math.min(nearest, gap);
                if (gap < SPOT_GAP || taken.size() == 1 && gap > SPOT_MOST) ok = false;
            }
            if (ok) free.add(angle);
            if (nearest > bestGap) {
                bestGap = nearest;
                widest.clear();
            }
            if (nearest == bestGap) widest.add(angle);
        }
        List<Integer> from = free.isEmpty() ? widest : free; // (never empty with up to three pieces)
        double angle = Math.toRadians(from.get(random.nextInt(from.size())));
        float radius = SPOT_NEAR + random.nextFloat() * (SPOT_FAR - SPOT_NEAR);
        return new float[]{radius * (float) Math.cos(angle), radius * (float) Math.sin(angle), random.nextFloat() * 360F};
    }

    /** Degrees between two directions, 0 to 180. */
    private static int gap(int a, int b) {
        int d = Math.floorMod(a - b, 360);
        return Math.min(d, 360 - d);
    }

    /** One spot for each piece: extra ones dropped, missing ones (a world saved before spots) chosen now. */
    private void matchSpots() {
        while (spots.size() > pieces.size()) spots.remove(spots.size() - 1);
        RandomSource random = RandomSource.create(worldPosition.asLong());
        while (spots.size() < pieces.size()) spots.add(newSpot(spots, random));
    }

    /** Half the width of a piece lying on a bed (drawn at 0.4 of a block), plus the slack a look may miss it by (blocks). */
    private static final double PIECE_REACH = (3.2 + 1.5) / 16;

    /** The piece drawn closest to this line of sight (see HearthRenderer: each on its spot in the middle of a bed), 0 if there is only one. */
    public int pieceAimed(Vec3 eye, Vec3 look) {
        return pieceAimed(eye, look, false);
    }

    /**
     * The piece drawn closest to this line of sight, each measured where HearthRenderer draws it (BedHeap.pieceY). If
     * {@code strict}, -1 unless the look is on that piece (a look through a grill over the bed that is on nothing).
     */
    public int pieceAimed(Vec3 eye, Vec3 look, boolean strict) {
        int lava = (int) fuel.stream().filter(piece -> piece.is(Items.LAVA_BUCKET)).count();
        boolean burningLava = burning.is(Items.LAVA_BUCKET);
        int heap = fuel.size() - lava + (burning.isEmpty() || burningLava ? 0 : 1);
        float lavaTop = bedLavaTop(lava + (burningLava ? burnLeft() : 0));
        int best = pieces.isEmpty() ? -1 : 0;
        double bestOff = Double.MAX_VALUE;
        for (int i = 0; i < pieces.size() && i < spots.size(); i++) {
            float[] spot = spots.get(i);
            double y = worldPosition.getY() + BedHeap.pieceY(heap, ash, lavaTop, spot[0], spot[1]);
            double off = Grills.offAim(eye, look, worldPosition.getX() + 0.5 + spot[0] / 16.0, y, worldPosition.getZ() + 0.5 + spot[1] / 16.0);
            if (off < bestOff) {
                bestOff = off;
                best = i;
            }
        }
        return strict && bestOff > PIECE_REACH ? -1 : best;
    }

    /** Height in blocks of a bed's heap with this many pieces: it grows as the pile does. */
    public static float heapHeight(int pieces) {
        return pieces <= 0 ? 0 : 0.05F + 0.42F * pieces / (float) MAX_BED_FUEL;
    }

    /** Where a layer of lava reaches: a thin layer for the first bit, just under the rim when full. All in pixels; 0 if there is none. */
    public static float lavaTop(float amount, float full, float floor, float rim) {
        return amount <= 0 ? 0 : floor + 0.8F + (rim - floor - 1.2F) * Math.min(1F, amount / full);
    }

    /** The lava's surface in a 3x3 bed, with this many buckets. */
    public static float bedLavaTop(float amount) {
        return lavaTop(amount, 8, 9, 13);
    }

    // ---- fuel ----

    public boolean addFuel(ItemStack piece) {
        if (fuel.size() + (burning.isEmpty() ? 0 : 1) >= maxFuel()) return false;
        fuel.add(piece);
        changed();
        return true;
    }

    /** Takes the top piece back (not the one burning). */
    public ItemStack takeFuel() {
        if (fuel.isEmpty() || lit) return ItemStack.EMPTY;
        ItemStack piece = fuel.remove(fuel.size() - 1);
        changed();
        return piece;
    }

    /** Lights this hearth and every hearth touching it (that has fuel; a bed burns in its middle). Returns false if there is nothing to burn. */
    public boolean light(ServerLevel level) {
        boolean any = false;
        Set<HearthBlockEntity> burners = new LinkedHashSet<>();
        for (HearthBlockEntity hearth : connected(level, worldPosition)) burners.add(hearth.master());
        for (HearthBlockEntity hearth : burners) {
            if (hearth.lit || hearth.fuel.isEmpty() && hearth.burnTime <= 0) continue;
            hearth.lit = true;
            hearth.changed();
            any = true;
        }
        return any;
    }

    /** Lights this forge alone, with no flint: lava is already burning when it lands here. */
    public void ignite() {
        if (lit) return;
        lit = true;
        changed();
    }

    public void extinguish(ServerLevel level) {
        fuel.removeIf(piece -> piece.is(Items.LAVA_BUCKET)); // water turns the lava to stone: it is gone
        lit = false;
        burnTime = 0;
        burning = ItemStack.EMPTY;
        temperature = Math.min(temperature, 300);
        level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        changed();
    }

    public void clearAsh() {
        ash = 0;
        changed();
    }

    /** A pump of the bellows (through a tuyere): a little more heat, fading if you stop. A bed takes it in its middle. */
    public void pump() {
        HearthBlockEntity burner = master();
        burner.bellows = (float) Math.min(FurnaceConfig.BELLOWS_MAX.get(), burner.bellows + FurnaceConfig.BELLOWS_STEP.get());
        burner.setChanged();
    }

    /** The hearths joined to this one side by side (same height), this one included. */
    public static List<HearthBlockEntity> connected(Level level, BlockPos start) {
        List<HearthBlockEntity> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty() && found.size() < 32) {
            BlockPos pos = queue.poll();
            if (!(level.getBlockEntity(pos) instanceof HearthBlockEntity hearth)) continue;
            found.add(hearth);
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(dir);
                if (seen.add(next)) queue.add(next);
            }
        }
        return found;
    }

    // ---- read by forges, renderers and tests ----

    public int temperature() {
        return Float.isNaN(temperature) ? FurnaceConfig.AMBIENT_TEMPERATURE.get() : Math.round(temperature);
    }

    /** For tests: sets the temperature directly. */
    public void setTemperature(float value) {
        temperature = value;
        setChanged();
    }

    public boolean isLit() {
        return lit;
    }

    public float bellows() {
        return master().bellows;
    }

    public List<ItemStack> fuel() {
        return fuel;
    }

    public ItemStack burning() {
        return burning;
    }

    /** 0..1: how much of the burning piece is left (it shrinks as it burns). */
    public float burnLeft() {
        return burnTotal <= 0 ? 0 : burnTime / (float) burnTotal;
    }

    public int ash() {
        return ash;
    }

    @Override
    public ItemStack crucible() {
        return crucible;
    }

    @Override
    public void setCrucible(ItemStack stack) {
        crucible = stack;
        changed();
    }

    /** Only the small crucible fits on the embers of a single hearth; any size in the middle of a bed. */
    @Override
    public boolean fits(ItemStack other) {
        return isBedCenter() || Crucibles.size(other) == CrucibleSize.SMALL;
    }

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
        for (ItemStack piece : fuel) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, piece);
        fuel.clear();
        if (!crucible.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, crucible);
        crucible = ItemStack.EMPTY;
        for (ItemStack piece : pieces) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, Reheat.offFire(piece, level));
        pieces.clear();
        spots.clear();
    }

    // ---- saving and client sync ----

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fuel.clear();
        fuel.addAll(input.read("fuel", ItemStack.CODEC.listOf()).orElse(List.of()));
        burning = input.read("burning", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        burnTime = input.getIntOr("burn_time", 0);
        burnTotal = input.getIntOr("burn_total", 0);
        burnTemperature = input.getIntOr("burn_temperature", 0);
        lit = input.getBooleanOr("lit", false);
        temperature = input.getFloatOr("temperature", FurnaceConfig.AMBIENT_TEMPERATURE.get());
        bellows = input.getFloatOr("bellows", 0F);
        ash = input.getIntOr("ash", 0);
        crucible = input.read("crucible", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        pieces.clear();
        pieces.addAll(input.read("pieces", ItemStack.CODEC.listOf()).orElse(List.of()));
        spots.clear();
        for (List<Float> spot : input.read("piece_spots", SPOTS_CODEC).orElse(List.of())) {
            if (spot.size() == 3) spots.add(new float[]{spot.get(0), spot.get(1), spot.get(2)});
        }
        matchSpots();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("fuel", ItemStack.CODEC.listOf(), List.copyOf(fuel));
        if (!burning.isEmpty()) output.store("burning", ItemStack.CODEC, burning);
        output.putInt("burn_time", burnTime);
        output.putInt("burn_total", burnTotal);
        output.putInt("burn_temperature", burnTemperature);
        output.putBoolean("lit", lit);
        output.putFloat("temperature", temperature());
        output.putFloat("bellows", bellows);
        output.putInt("ash", ash);
        if (!crucible.isEmpty()) output.store("crucible", ItemStack.CODEC, crucible);
        if (!pieces.isEmpty()) output.store("pieces", ItemStack.CODEC.listOf(), List.copyOf(pieces));
        if (!spots.isEmpty()) output.store("piece_spots", SPOTS_CODEC, spots.stream().map(s -> List.of(s[0], s[1], s[2])).toList());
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
