package com.metallurgia.furnace;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.casting.FaucetBlock;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalProperties;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataMaps;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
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
    public static final int MAX_SLOTS = 9;

    private final NonNullList<ItemStack> items = NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY);
    // LinkedHashMap keeps the order metals entered: by default the first one is poured first.
    private final Map<Metal, Integer> tank = new LinkedHashMap<>();
    private @Nullable Metal selectedMetal;
    private final int[] meltProgress = new int[MAX_SLOTS];
    private final int[] meltNeeded = new int[MAX_SLOTS];

    private float temperature = Float.NaN;   // NaN = not initialised yet (set to ambient on first tick)
    private int fuelTemperature;
    private int burnTime;
    private int burnTimeTotal;
    private int crackTimer;
    private int validateTimer;
    private FurnaceStructure.Result structure;  // last valid structure, or null when invalid
    private final RecipeManager.CachedCheck<SingleRecipeInput, MeltingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.MELTING.get());

    public FurnaceControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FURNACE_CONTROLLER.get(), pos, state);
    }

    // =====================================================================
    // Ticking
    // =====================================================================

    public static void serverTick(Level level, BlockPos pos, BlockState state, FurnaceControllerBlockEntity furnace) {
        furnace.tick((ServerLevel) level, state);
    }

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
        float target = burning ? fuelTemperature : FurnaceConfig.AMBIENT_TEMPERATURE.get();
        double perSecond = target > temperature ? FurnaceConfig.HEATING_RATE.get() : FurnaceConfig.COOLING_RATE.get();
        float rate = (float) perSecond / 20F;
        float before = temperature;
        temperature += Math.max(-rate, Math.min(rate, target - temperature));
        changed |= (int) before != (int) temperature;

        if (structure != null) {
            changed |= crackWalls(level);
            if (structure != null) {
                changed |= melt(level);
                changed |= pour(level);
            }
        }
        if (changed) setChanged();
    }

    // ---- structure ----

    /** Checks the structure. Spills the metal if a wall disappeared from a working furnace. */
    public FurnaceStructure.Result revalidate(ServerLevel level, BlockState state) {
        FurnaceStructure.Result result = FurnaceStructure.check(level, worldPosition, state.getValue(FurnaceControllerBlock.FACING));
        if (result == FurnaceStructure.UNLOADED) {
            return result;
        }
        if (result.valid()) {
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
        FurnaceFuel fuel = stack.getData(ModDataMaps.FURNACE_FUEL);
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
        FurnaceWall wall = state.getData(ModDataMaps.FURNACE_WALL);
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
            Optional<RecipeHolder<MeltingRecipe>> recipe = recipeCheck.getRecipeFor(new SingleRecipeInput(stack), level);
            Metal metal = recipe.map(r -> r.value().metal()).orElse(null);
            Optional<MetalProperties> props = recipe.flatMap(r -> metals.get(r.value().metalKey())).map(h -> h.value());
            if (metal == null || props.isEmpty()
                    || temperature < props.get().meltingPoint()
                    || structure.level() < props.get().furnaceLevel()
                    || totalFluid() + recipe.get().value().amount() > structure.capacity()) {
                meltNeeded[i] = 0; // cannot melt now (too cold, furnace too weak or tank full): progress pauses
                continue;
            }
            int amount = recipe.get().value().amount();
            meltNeeded[i] = meltTicks(amount, temperature - props.get().meltingPoint());
            if (++meltProgress[i] >= meltNeeded[i]) {
                stack.shrink(1);
                tank.merge(metal, amount, Integer::sum);
                meltProgress[i] = 0;
            }
            changed = true;
        }
        return changed;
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
            int accepted = mold.fill(level, metal, Math.min(FurnaceConfig.POUR_RATE.get(), available));
            if (accepted > 0) {
                if (available - accepted <= 0) tank.remove(metal);
                else tank.put(metal, available - accepted);
                changed = true;
            }
            if (mold.isFull()) {
                FaucetBlock.setOpen(level, faucetPos, faucet, false); // a full mold closes the faucet
            }
        }
        return changed;
    }

    /** Finds the furnace whose wall this faucet is attached to (searching nearby controllers). */
    public static @Nullable FurnaceControllerBlockEntity findForFaucet(ServerLevel level, BlockPos faucet) {
        for (BlockPos p : BlockPos.betweenClosed(faucet.offset(-3, -4, -3), faucet.offset(3, 4, 3))) {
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
        burnTime = input.getIntOr("burn_time", 0);
        burnTimeTotal = input.getIntOr("burn_time_total", 0);
        tank.clear();
        // Saved as a list to keep the order the metals entered.
        input.read("tank", TankEntry.CODEC.listOf()).orElse(List.of()).forEach(e -> tank.put(e.metal(), e.amount()));
        selectedMetal = input.read("selected_metal", Metal.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("temperature", temperature());
        output.putInt("fuel_temperature", fuelTemperature);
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
        return MAX_SLOTS;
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
        if (!ItemStack.isSameItemSameComponents(items.get(slot), stack)) {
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
