package com.metallurgia.furnace;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedItem;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.casting.FaucetBlock;
import com.metallurgia.casting.Heat;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalProperties;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModDataMaps;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The brain of the furnace. Every tick (server only) it:
 * 1. re-checks the structure once per second ({@link FurnaceStructure});
 * 2. takes fuel from the firebox and burns it;
 * 3. moves the temperature towards the fuel temperature (or cools down);
 * 4. cracks the walls while the temperature is above their limit;
 * 5. melts the items in its slots into the metal tank;
 * 6. pours the selected metal through open faucets into the molds below them.
 * If a wall goes missing while there is metal inside, the metal spills into the world.
 *
 * The 9 item slots are a Container (shown by {@link FurnaceMenu}); only
 * 3 per interior block are usable. The tank holds each metal separately, in mB.
 */
public class FurnaceControllerBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int MAX_SLOTS = 27;

    public static final int CONTAINER_SIZE = MAX_SLOTS;
    private final NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    private int alloyTimer;
    private int alloyHint = -1; // ordinal of an alloy whose ingredients are all present but not in proportion
    // LinkedHashMap keeps the order metals entered: by default the first one is poured first.
    private final Map<Metal, Integer> tank = new LinkedHashMap<>();
    private @Nullable Metal selectedMetal;
    private final int[] meltProgress = new int[MAX_SLOTS];
    private final int[] meltNeeded = new int[MAX_SLOTS];

    private float temperature = Float.NaN;   // NaN = not initialised yet (set to ambient on first tick)
    private int fuelTemperature;
    private int slag; // 0..MAX_SLAG, see slagOf
    public static final int MAX_SLAG = 100;
    private int burnTime;
    private int burnTimeTotal;
    private int crackTimer;
    private boolean blowing;    // a powered blower is attached: the fuel reaches 100% and heats faster
    private float bellowsBonus; // 0..BELLOWS_MAX: extra temperature on top of the fuel (0.3 = +30%)
    private int validateTimer;
    private FurnaceStructure.Result structure;  // last valid structure, or null when invalid
    private final RecipeManager.CachedCheck<SingleRecipeInput, MeltingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.MELTING.get());
    // What the client draws inside the furnace (sent with block updates): interior box relative to
    // the controller {minX, minY, minZ, maxX, maxY, maxZ}, how full the tank is (0..1) and the mixed color.
    private int[] view = new int[0];
    private float viewFill;
    private int viewColor;
    private int viewTimer;

    public FurnaceControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FURNACE_CONTROLLER.get(), pos, state);
    }

    // =====================================================================
    // Ticking
    // =====================================================================

    public static void serverTick(Level level, BlockPos pos, BlockState state, FurnaceControllerBlockEntity furnace) {
        furnace.tick((ServerLevel) level, state);
    }

    /** Extra fire temperature per chimney block (0.05 = +5% of the fuel temperature). */
    public static final double CHIMNEY_BONUS = 0.05;

    private void tick(ServerLevel level, BlockState state) {
        boolean changed = false;
        if (Float.isNaN(temperature)) temperature = FurnaceConfig.AMBIENT_TEMPERATURE.get();

        if (--validateTimer <= 0) {
            validateTimer = 20;
            revalidate(level, state);
        }

        // Fuel: keep burning while there is fuel and a valid furnace.
        if (burnTime <= 0 && structure != null) {
            changed |= consumeFuel(level);
        }
        boolean burning = burnTime > 0;
        if (burning) burnTime--;
        setFireboxLit(level, burning);

        // Temperature moves towards the target at the configured speed.
        updateBellows(level);
        // Without a blower the fire only reaches part of the fuel temperature (60% by default).
        double share = blowing ? 1.0 : FurnaceConfig.NO_BLOWER_LIMIT.get();
        // A chimney pulls more air: +5% per chimney block (up to 3).
        int chimney = structure == null ? 0 : structure.chimney();
        float target = burning ? (float) (fuelTemperature * (share + bellowsBonus + CHIMNEY_BONUS * chimney)) : FurnaceConfig.AMBIENT_TEMPERATURE.get();
        if (burning && chimney > 0 && level.getGameTime() % 10 == 0) {
            BlockPos top = structure.chimneyTop();
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, top.getX() + 0.5, top.getY() + 1.1, top.getZ() + 0.5, 1, 0.1, 0.0, 0.1, 0.01);
        }
        double perSecond = target > temperature
                ? FurnaceConfig.HEATING_RATE.get() * (blowing ? FurnaceConfig.BLOWER_SPEED.get() : 1.0)
                : FurnaceConfig.COOLING_RATE.get();
        // A 5x5 furnace has more mass: it heats up and cools down at half the speed.
        if (structure != null && structure.size() == 5) perSecond *= 0.5;
        float rate = (float) perSecond / 20F;
        float before = temperature;
        temperature += Math.max(-rate, Math.min(rate, target - temperature));
        changed |= (int) before != (int) temperature;

        if (structure != null) {
            changed |= crackWalls(level);
            if (structure != null) {
                changed |= melt(level);
                changed |= pour(level);
                reheat(level);
                if (++alloyTimer >= 10) {
                    alloyTimer = 0;
                    changed |= mixAlloys(level);
                }
            }
        }
        if (changed) setChanged();
        if (++viewTimer >= 10) {
            viewTimer = 0;
            updateView(level, state);
        }
    }

    // ---- what the client sees inside ----

    /** Sends a block update when the visible metal (box, level or color) changed. */
    private void updateView(ServerLevel level, BlockState state) {
        int[] box = new int[0];
        float fill = 0;
        int color = 0;
        if (structure != null && !structure.interior().isEmpty() && !tank.isEmpty()) {
            box = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
            for (BlockPos p : structure.interior()) {
                BlockPos r = p.subtract(worldPosition);
                box[0] = Math.min(box[0], r.getX());
                box[1] = Math.min(box[1], r.getY());
                box[2] = Math.min(box[2], r.getZ());
                box[3] = Math.max(box[3], r.getX());
                box[4] = Math.max(box[4], r.getY());
                box[5] = Math.max(box[5], r.getZ());
            }
            fill = Math.min(1F, totalFluid() / (float) structure.capacity());
            color = mixedColor();
        }
        if (!java.util.Arrays.equals(box, view) || Math.abs(fill - viewFill) > 0.005F || color != viewColor) {
            view = box;
            viewFill = fill;
            viewColor = color;
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    /** The colors of the metals in the tank, mixed by amount. */
    private int mixedColor() {
        float r = 0, g = 0, b = 0, total = totalFluid();
        for (Map.Entry<Metal, Integer> e : tank.entrySet()) {
            int c = e.getKey().color();
            float w = e.getValue() / total;
            r += ((c >> 16) & 0xFF) * w;
            g += ((c >> 8) & 0xFF) * w;
            b += (c & 0xFF) * w;
        }
        return (Math.round(r) << 16) | (Math.round(g) << 8) | Math.round(b);
    }

    /** Client side: interior box relative to the controller, or an empty array when there is nothing to draw. */
    public int[] view() {
        return view;
    }

    public float viewFill() {
        return viewFill;
    }

    public int viewColor() {
        return viewColor;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Only the drawing data goes to the client; items and tank details are synced by the menu. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("view", view);
        tag.putFloat("view_fill", viewFill);
        tag.putInt("view_color", viewColor);
        return tag;
    }

    // ---- structure ----

    /** Checks the structure. Spills the metal if a wall disappeared from a working furnace. */
    public FurnaceStructure.Result revalidate(ServerLevel level, BlockState state) {
        FurnaceStructure.Result result = FurnaceStructure.check(level, worldPosition, state.getValue(FurnaceControllerBlock.FACING));
        if (result == FurnaceStructure.UNLOADED) {
            return result;
        }
        if (result.valid()) {
            // Plants and snow inside (allowed by the check) are cleared so the metal has room.
            for (BlockPos p : result.interior()) {
                if (!level.getBlockState(p).isAir() && level.getFluidState(p).isEmpty()) level.destroyBlock(p, true);
            }
            structure = result;
        } else {
            if (structure != null && result.wallMissing()) {
                spill(level, result.errorPos(), structure);
            }
            if (structure != null) setFireboxLit(level, false);
            structure = null;
        }
        return result;
    }

    /** Pours out 1 source block per 1000 mB of each metal: first in the hole, then inside the furnace. */
    private void spill(ServerLevel level, @Nullable BlockPos hole, FurnaceStructure.Result lastStructure) {
        java.util.List<BlockPos> spots = new java.util.ArrayList<>();
        if (hole != null) spots.add(hole);
        spots.addAll(lastStructure.interior());
        int spot = 0;
        for (Map.Entry<Metal, Integer> entry : tank.entrySet()) {
            int blocks = entry.getValue() / 1000;
            if (!entry.getKey().hasFluid()) continue; // carbon has no fluid: it is simply lost
            BlockState fluid = ModFluids.MOLTEN.get(entry.getKey()).source.get().defaultFluidState().createLegacyBlock();
            for (int i = 0; i < blocks && spot < spots.size(); i++) {
                BlockPos p = spots.get(spot++);
                if (level.getBlockState(p).canBeReplaced()) {
                    level.setBlockAndUpdate(p, fluid);
                }
            }
        }
        tank.clear(); // anything under 1000 mB is lost
        setChanged();
    }

    // ---- fuel ----

    private boolean consumeFuel(ServerLevel level) {
        if (!(level.getBlockEntity(structure.firebox()) instanceof FireboxBlockEntity firebox) || firebox.isEmpty()) {
            return false;
        }
        ItemStack stack = firebox.getItem(0);
        FurnaceFuel fuel = ModDataMaps.fuel(stack);
        if (fuel == null) return false;
        fuelTemperature = fuel.temperature();
        burnTime = burnTimeTotal = fuel.burnTime();
        stack.shrink(1);
        firebox.setChanged();
        return true;
    }

    private void setFireboxLit(ServerLevel level, boolean lit) {
        if (structure == null || structure.firebox() == null) return;
        BlockState fireboxState = level.getBlockState(structure.firebox());
        if (fireboxState.hasProperty(FireboxBlock.LIT) && fireboxState.getValue(FireboxBlock.LIT) != lit) {
            level.setBlockAndUpdate(structure.firebox(), fireboxState.setValue(FireboxBlock.LIT, lit));
        }
    }

    // ---- cracking ----

    /** Above the wall limit, one random wall cracks every N seconds; a cracked wall breaks. */
    private boolean crackWalls(ServerLevel level) {
        if (temperature <= structure.maxTemperature()) {
            crackTimer = 0;
            return false;
        }
        if (++crackTimer < FurnaceConfig.CRACK_INTERVAL.get() * 20) {
            return false;
        }
        crackTimer = 0;
        var walls = structure.walls();
        BlockPos target = walls.get(level.getRandom().nextInt(walls.size()));
        BlockState state = level.getBlockState(target);
        FurnaceWall wall = ModDataMaps.wall(state);
        if (wall != null && wall.cracksInto().isPresent()) {
            level.setBlockAndUpdate(target, wall.cracksInto().get().value().defaultBlockState());
            level.levelEvent(2001, target, Block.getId(state)); // breaking particles and sound
        } else {
            level.destroyBlock(target, false);
            revalidate(level, getBlockState()); // the hole makes the metal spill right away
        }
        return true;
    }

    // ---- melting ----

    private boolean melt(ServerLevel level) {
        boolean changed = false;
        int usable = structure.itemSlots();
        var metals = level.registryAccess().lookupOrThrow(ModRegistries.METAL);
        for (int i = 0; i < MAX_SLOTS; i++) {
            ItemStack stack = items.get(i);
            if (i >= usable || stack.isEmpty()) {
                meltProgress[i] = meltNeeded[i] = 0;
                continue;
            }
            Melt melt = meltingOf(stack, level);
            Metal metal = melt == null ? null : melt.metal();
            Optional<MetalProperties> props = metal == null ? Optional.empty() : metals.get(ModRegistries.key(metal)).map(h -> h.value());
            if (metal == null || props.isEmpty() || melt.amount() <= 0
                    || temperature < props.get().meltingPoint()
                    || structure.level() < props.get().furnaceLevel()
                    || totalFluid() + melt.amount() > structure.capacity()) {
                meltNeeded[i] = 0; // cannot melt now (too cold, furnace too weak or tank full): progress pauses
                continue;
            }
            int amount = melt.amount();
            meltNeeded[i] = meltTicks(amount, temperature - props.get().meltingPoint());
            if (++meltProgress[i] >= meltNeeded[i]) {
                slag = Math.min(MAX_SLAG, slag + slagOf(stack));
                stack.shrink(1);
                tank.merge(metal, amount, Integer::sum);
                meltProgress[i] = 0;
            }
            changed = true;
        }
        return changed;
    }

    /**
     * Slag left by melting an item: ores and raw ore are dirty (raw ore and ore blocks 4, crushed ore 2,
     * raw ore blocks 30); ingots, nuggets and pieces are clean (0).
     */
    public static int slagOf(ItemStack stack) {
        String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (path.startsWith("crushed_")) return 2;
        if (path.startsWith("raw_") && path.endsWith("_block")) return 30;
        if (path.startsWith("raw_") || path.endsWith("_ore")) return 4;
        return 0;
    }

    /** Slag in the tank, 0-100. Each 5 points cost the next poured piece 1 purity (at most -20). */
    public int slag() {
        return slag;
    }

    /** The skimmer takes up to 25 slag out. Returns how much it took. */
    public int skim() {
        int taken = Math.min(25, slag);
        slag -= taken;
        setChanged();
        return taken;
    }

    /** What an item melts into. */
    public record Melt(Metal metal, int amount) {}

    /**
     * Melting recipe first (JSON). Without one, items that carry their metal in components melt too:
     * cast pieces give back their whole shape, forged items a share of the metal used (recycleRatio).
     */
    private @Nullable Melt meltingOf(ItemStack stack, ServerLevel level) {
        Optional<RecipeHolder<MeltingRecipe>> recipe = recipeCheck.getRecipeFor(new SingleRecipeInput(stack), level);
        if (recipe.isPresent()) {
            Metal metal = recipe.get().value().metal();
            return metal == null ? null : new Melt(metal, recipe.get().value().amount());
        }
        return componentMelting(stack, level.registryAccess());
    }

    public static @Nullable Melt componentMelting(ItemStack stack, HolderLookup.Provider registries) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return null;
        var shapes = registries.lookupOrThrow(ModRegistries.MOLD_SHAPE);
        if (canReheat(stack)) {
            var shape = stack.get(ModDataComponents.MOLD_SHAPE.get());
            return shape == null ? null : shapes.get(shape).map(h -> new Melt(metal, h.value().amount())).orElse(null);
        }
        if (stack.getItem() instanceof ForgedItem) {
            for (var holder : registries.lookupOrThrow(ModRegistries.ASSEMBLY).listElements().toList()) {
                AssemblyRecipe recipe = holder.value();
                if (recipe.result() != stack.getItem()) continue;
                int used = shapes.get(recipe.mainShape()).map(h -> h.value().amount()).orElse(0) * recipe.mainCount() / recipe.count();
                return new Melt(metal, (int) (used * FurnaceConfig.RECYCLE_RATIO.get()));
            }
        }
        return null;
    }

    /** Hotter = faster: base time at 200 °C above the melting point, scaled by the item's size. */
    private static int meltTicks(int amount, float degreesAbove) {
        double ticks = FurnaceConfig.MELT_TICKS_PER_INGOT.get() * (amount / 90.0) * (200.0 / Math.max(10.0, degreesAbove));
        return (int) Math.max(10, Math.min(20 * 60 * 5, ticks));
    }

    public int totalFluid() {
        return tank.values().stream().mapToInt(Integer::intValue).sum();
    }

    // ---- pouring (phase 5) ----

    /** One tank entry when saving: the metal and its amount, in the order it entered. */
    private record TankEntry(Metal metal, int amount) {
        static final Codec<TankEntry> CODEC =
                RecordCodecBuilder.create(i -> i.group(
                        Metal.CODEC.fieldOf("metal").forGetter(TankEntry::metal),
                        Codec.INT.fieldOf("amount").forGetter(TankEntry::amount)
                ).apply(i, TankEntry::new));
    }

    /** The metal that comes out of the faucets: the one selected in the screen, or else the first that entered. */
    public @Nullable Metal pourMetal() {
        if (selectedMetal != null && tank.getOrDefault(selectedMetal, 0) > 0) {
            return selectedMetal;
        }
        return tank.keySet().stream().findFirst().orElse(null);
    }

    /** Called when the player clicks a metal in the tank (server side, through the menu). */
    public void select(Metal metal) {
        selectedMetal = metal;
        setChanged();
    }

    /** Returns a reason key ("empty", "mold_busy", "needs_refractory") or null if the mold can receive metal now. */
    public @Nullable String whyCannotPourInto(ServerLevel level, CastingMoldBlockEntity mold) {
        Metal metal = pourMetal();
        if (metal == null) return "empty";
        if (!metal.hasFluid()) return "not_castable";
        if (!mold.accepts(metal)) return "mold_busy";
        int meltingPoint = level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().meltingPoint()).orElse(0);
        if (meltingPoint > 2000 && !mold.isRefractory()) return "needs_refractory";
        return null;
    }

    /** Moves metal from the tank into the mold under each open faucet; closes faucets that cannot pour. */
    private boolean pour(ServerLevel level) {
        boolean changed = false;
        for (BlockPos faucetPos : structure.faucets()) {
            BlockState faucet = level.getBlockState(faucetPos);
            if (!(faucet.getBlock() instanceof FaucetBlock) || !faucet.getValue(FaucetBlock.OPEN)) {
                continue;
            }
            if (!(level.getBlockEntity(faucetPos.below()) instanceof CastingMoldBlockEntity mold)
                    || whyCannotPourInto(level, mold) != null) {
                FaucetBlock.setOpen(level, faucetPos, faucet, false);
                continue;
            }
            Metal metal = pourMetal();
            int available = tank.getOrDefault(metal, 0);
            if (mold.phase() == CastingMoldBlockEntity.Phase.EMPTY) mold.setPurityLoss(Math.min(20, slag / 5)); // slag makes the piece dirtier
            int accepted = mold.fill(level, metal, Math.min(FurnaceConfig.POUR_RATE.get(), available));
            if (accepted > 0) {
                if (available - accepted <= 0) tank.remove(metal);
                else tank.put(metal, available - accepted);
                changed = true;
            }
                        // The tank ran out of this metal: an ingot or block mold closes with what it got (empties the furnace).
            if (!tank.containsKey(metal) && mold.finishPartial(level)) {
                FaucetBlock.setOpen(level, faucetPos, faucet, false);
                continue;
            }
            if (mold.isFull()) {
                FaucetBlock.setOpen(level, faucetPos, faucet, false); // a full mold closes the faucet
            }
        }
        return changed;
    }

    // ---- alloys (phase 7) ----

    /**
     * Checks every alloy recipe: if all its ingredients are in the tank, in proportion (counting only
     * those ingredients), hot enough and in a strong enough furnace, they all turn into the alloy.
     * If the ingredients are there but something is off, remember it to tell the player.
     */
    private boolean mixAlloys(ServerLevel level) {
        var alloys = level.registryAccess().lookupOrThrow(ModRegistries.ALLOY);
        var metals = level.registryAccess().lookupOrThrow(ModRegistries.METAL);
        boolean changed = false;
        alloyHint = -1;
        for (var holder : alloys.listElements().toList()) {
            Alloy alloy = holder.value();
            int total = alloy.ingredientTotal(tank);
            if (total <= 0) continue; // some ingredient is missing
            boolean inRange = alloy.inProportion(tank);
            MetalProperties props = metals.get(ModRegistries.key(alloy.result())).map(h -> h.value()).orElse(null);
            boolean canForm = props != null && temperature >= props.meltingPoint() && structure.level() >= props.furnaceLevel();
            if (inRange && canForm) {
                alloy.ingredients().forEach(ingredient -> tank.remove(ingredient.metal()));
                tank.merge(alloy.result(), total, Integer::sum);
                changed = true;
            } else {
                alloyHint = alloy.result().ordinal();
            }
        }
        return changed;
    }

    // ---- reheating (phase 9) ----

    /** Cast pieces (hot or cold) can go back into the furnace to be hammered again. */
    public static boolean canReheat(ItemStack stack) {
        return stack.is(ModItems.HOT_PIECE.get()) || stack.is(ModItems.CAST_PIECE.get());
    }

    /** Pieces lying on heating slabs on top of the walls get hot again (see HeatingSlabBlockEntity). */
    private void reheat(ServerLevel level) {
        for (BlockPos p : structure.heatingSlabs()) {
            if (level.getBlockEntity(p) instanceof HeatingSlabBlockEntity slab) slab.heat(level, temperature);
        }
    }

    // ---- bellows (phase 6) ----

    /** A manual bellows was pumped: add a little to the bonus. */
    public void pump() {
        bellowsBonus = (float) Math.min(FurnaceConfig.BELLOWS_MAX.get(), bellowsBonus + FurnaceConfig.BELLOWS_STEP.get());
        setChanged();
    }

    /** Powered mechanical bellows keep the full bonus; otherwise it fades over time. A powered blower sets "blowing". */
    private void updateBellows(ServerLevel level) {
        boolean powered = false;
        boolean blower = false;
        if (structure != null) {
            for (BlockPos p : structure.bellows()) {
                BlockState bellowsState = level.getBlockState(p);
                if (!(bellowsState.getBlock() instanceof BellowsBlock b) || !bellowsState.getValue(BellowsBlock.POWERED)) continue; // turned by the mechanism
                if (b.isMechanical()) powered = true;
                if (b.isBlower()) blower = true;
            }
        }
        blowing = blower;
        if (powered) {
            bellowsBonus = FurnaceConfig.BELLOWS_MAX.get().floatValue();
        } else if (bellowsBonus > 0) {
            bellowsBonus = Math.max(0, bellowsBonus - FurnaceConfig.BELLOWS_DECAY.get().floatValue() / 20F);
        }
    }

    /** Finds the furnace whose base this bellows is attached to. */
    public static @Nullable FurnaceControllerBlockEntity findForBellows(ServerLevel level, BlockPos bellows) {
        for (BlockPos p : BlockPos.betweenClosed(bellows.offset(-5, -1, -5), bellows.offset(5, 5, 5))) {
            if (level.getBlockEntity(p) instanceof FurnaceControllerBlockEntity furnace) {
                if (furnace.structure == null || !furnace.structure.bellows().contains(bellows)) {
                    furnace.revalidate(level, furnace.getBlockState());
                }
                if (furnace.structure != null && furnace.structure.bellows().contains(bellows)) {
                    return furnace;
                }
            }
        }
        return null;
    }

    /** Finds the furnace whose wall this faucet is attached to (searching nearby controllers). */
    public static @Nullable FurnaceControllerBlockEntity findForFaucet(ServerLevel level, BlockPos faucet) {
        for (BlockPos p : BlockPos.betweenClosed(faucet.offset(-5, -5, -5), faucet.offset(5, 5, 5))) {
            if (level.getBlockEntity(p) instanceof FurnaceControllerBlockEntity furnace) {
                // Re-check now: the faucet may have been placed after the last check.
                furnace.revalidate(level, furnace.getBlockState());
                if (furnace.structure != null && furnace.structure.faucets().contains(faucet)) {
                    return furnace;
                }
            }
        }
        return null;
    }

    // =====================================================================
    // Read by the menu, the controller block and the GameTests
    // =====================================================================

    public FurnaceStructure.@Nullable Result structure() {
        return structure;
    }

    public int temperature() {
        return Float.isNaN(temperature) ? FurnaceConfig.AMBIENT_TEMPERATURE.get() : (int) temperature;
    }

    public int fluidAmount(Metal metal) {
        return tank.getOrDefault(metal, 0);
    }

    /** Values synced to the open screen. Indices are described in {@link FurnaceMenu}. */
    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case FurnaceMenu.DATA_TEMPERATURE -> temperature();
                case FurnaceMenu.DATA_MAX_TEMPERATURE -> structure == null ? 0 : structure.maxTemperature();
                case FurnaceMenu.DATA_LEVEL -> structure == null ? 0 : structure.level();
                case FurnaceMenu.DATA_FUEL_TEMPERATURE -> burnTime > 0 ? fuelTemperature : 0;
                case FurnaceMenu.DATA_BURN -> burnTime;
                case FurnaceMenu.DATA_BURN_TOTAL -> burnTimeTotal;
                case FurnaceMenu.DATA_SLOTS -> structure == null ? 0 : structure.itemSlots();
                case FurnaceMenu.DATA_CAPACITY_HI -> (structure == null ? 0 : structure.capacity()) >> 15;
                case FurnaceMenu.DATA_CAPACITY_LO -> (structure == null ? 0 : structure.capacity()) & 0x7FFF;
                case FurnaceMenu.DATA_SELECTED -> pourMetal() == null ? -1 : pourMetal().ordinal();
                case FurnaceMenu.DATA_BELLOWS -> Math.round(bellowsBonus * 1000);
                case FurnaceMenu.DATA_SIZE -> structure == null ? 0 : structure.size();
                case FurnaceMenu.DATA_ALLOY_HINT -> alloyHint;
                case FurnaceMenu.DATA_BLOWER -> blowing ? 1 : 0;
                case FurnaceMenu.DATA_SLAG -> slag;
                default -> {
                    if (index >= FurnaceMenu.DATA_PROGRESS && index < FurnaceMenu.DATA_PROGRESS + MAX_SLOTS) {
                        int i = index - FurnaceMenu.DATA_PROGRESS;
                        yield meltNeeded[i] <= 0 ? 0 : Math.min(1000, meltProgress[i] * 1000 / meltNeeded[i]);
                    }
                    int m = (index - FurnaceMenu.DATA_FLUIDS) / 2;
                    if (m >= 0 && m < Metal.values().length) {
                        int amount = fluidAmount(Metal.values()[m]);
                        // Network data slots are 16-bit, so big numbers travel in two halves.
                        yield (index - FurnaceMenu.DATA_FLUIDS) % 2 == 0 ? amount >> 15 : amount & 0x7FFF;
                    }
                    yield 0;
                }
            };
        }

        @Override
        public void set(int index, int value) {
            // Only the client copy (SimpleContainerData) receives values.
        }

        @Override
        public int getCount() {
            return FurnaceMenu.DATA_COUNT;
        }
    };

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.metallurgia.furnace");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        Container fuel = structure != null && level != null && level.getBlockEntity(structure.firebox()) instanceof FireboxBlockEntity firebox
                ? firebox : new net.minecraft.world.SimpleContainer(1);
        return new FurnaceMenu(containerId, inventory, this, fuel, data);
    }

    // =====================================================================
    // Saving
    // =====================================================================

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        temperature = input.getIntOr("temperature", FurnaceConfig.AMBIENT_TEMPERATURE.get());
        fuelTemperature = input.getIntOr("fuel_temperature", 0);
        slag = input.getIntOr("slag", 0);
        burnTime = input.getIntOr("burn_time", 0);
        burnTimeTotal = input.getIntOr("burn_time_total", 0);
        tank.clear();
        // Saved as a list to keep the order the metals entered.
        input.read("tank", TankEntry.CODEC.listOf()).orElse(List.of()).forEach(e -> tank.put(e.metal(), e.amount()));
        selectedMetal = input.read("selected_metal", Metal.CODEC).orElse(null);
        view = input.getIntArray("view").orElse(new int[0]);
        viewFill = input.getFloatOr("view_fill", 0F);
        viewColor = input.getIntOr("view_color", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("temperature", temperature());
        output.putInt("fuel_temperature", fuelTemperature);
        output.putInt("slag", slag);
        output.putInt("burn_time", burnTime);
        output.putInt("burn_time_total", burnTimeTotal);
        output.store("tank", TankEntry.CODEC.listOf(), tank.entrySet().stream().map(e -> new TankEntry(e.getKey(), e.getValue())).toList());
        if (selectedMetal != null) output.store("selected_metal", Metal.CODEC, selectedMetal);
    }

    // =====================================================================
    // Container (the 9 melting slots)
    // =====================================================================

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack result = ContainerHelper.removeItem(items, slot, count);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < MAX_SLOTS && !ItemStack.isSameItemSameComponents(items.get(slot), stack)) {
            meltProgress[slot] = 0;
        }
        items.set(slot, stack);
        stack.limitSize(getMaxStackSize(stack));
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }
}
