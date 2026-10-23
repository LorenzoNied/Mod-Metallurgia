package com.metallurgia.furnace;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModMenus;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The furnace screen's slots and synced numbers.
 * Slots: 0-26 melting slots (3 per hollow block are usable; shown 9 per page),
 * 27 = fuel (it IS the firebox's slot), 28 = reheat slot, 29-64 = player inventory.
 * Numbers (temperature, tank...) travel in a ContainerData (16-bit values).
 */
public class FurnaceMenu extends AbstractContainerMenu {
    // ContainerData layout
    public static final int DATA_TEMPERATURE = 0;
    public static final int DATA_MAX_TEMPERATURE = 1;
    public static final int DATA_LEVEL = 2;
    public static final int DATA_FUEL_TEMPERATURE = 3;
    public static final int DATA_BURN = 4;
    public static final int DATA_BURN_TOTAL = 5;
    public static final int DATA_SLOTS = 6;
    public static final int DATA_CAPACITY_HI = 7;
    public static final int DATA_CAPACITY_LO = 8;
    public static final int DATA_SELECTED = 9;      // metal ordinal poured by faucets, -1 = none
    public static final int DATA_BELLOWS = 10;      // bellows bonus in thousandths (300 = +30%)
    public static final int DATA_SIZE = 11;         // 3 or 5
    public static final int DATA_ALLOY_HINT = 12;   // ordinal of the alloy the mix is close to, -1 = none
    public static final int DATA_REHEAT = 13;       // reheat progress 0..1000
    public static final int DATA_PROGRESS = 14;     // MAX_SLOTS values, 0..1000
    public static final int DATA_FLUIDS = DATA_PROGRESS + FurnaceControllerBlockEntity.MAX_SLOTS; // 2 per metal
    public static final int DATA_COUNT = DATA_FLUIDS + Metal.values().length * 2;

    public static final int SLOTS_PER_PAGE = 9;
    public static final int FUEL_SLOT = FurnaceControllerBlockEntity.MAX_SLOTS;
    public static final int REHEAT_SLOT = FUEL_SLOT + 1;
    private static final int INV_START = REHEAT_SLOT + 1;
    private static final int INV_END = INV_START + 27;
    private static final int HOTBAR_END = INV_END + 9;

    private final Container container;
    private final ContainerData data;
    /** Which page of melting slots the screen shows (client side only). */
    private int page;

    // Client side: empty copies that the server fills through syncing.
    public FurnaceMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(FurnaceControllerBlockEntity.CONTAINER_SIZE), new SimpleContainer(1),
                new SimpleContainerData(DATA_COUNT));
    }

    public FurnaceMenu(int containerId, Inventory inventory, Container container, Container fuel, ContainerData data) {
        super(ModMenus.FURNACE.get(), containerId);
        this.container = container;
        this.data = data;
        for (int i = 0; i < FurnaceControllerBlockEntity.MAX_SLOTS; i++) {
            final int index = i;
            int onPage = i % SLOTS_PER_PAGE;
            addSlot(new Slot(container, i, 50 + onPage % 3 * 18, 18 + onPage / 3 * 18) {
                @Override
                public boolean isActive() {
                    return index < FurnaceMenu.this.data.get(DATA_SLOTS) && index / SLOTS_PER_PAGE == page;
                }
            });
        }
        addSlot(new Slot(fuel, 0, 8, 62) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return FireboxBlockEntity.isFuel(stack);
            }
        });
        addSlot(new Slot(container, FurnaceControllerBlockEntity.REHEAT_INDEX, 8, 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return FurnaceControllerBlockEntity.canReheat(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addStandardInventorySlots(inventory, 8, 104);
        addDataSlots(data);
    }

    // ---- values for the screen ----

    public int get(int index) {
        return data.get(index);
    }

    /** Reassembles numbers that were split into two 15-bit halves. */
    public int getLarge(int hiIndex) {
        return (data.get(hiIndex) << 15) | data.get(hiIndex + 1);
    }

    public int fluid(Metal metal) {
        return getLarge(DATA_FLUIDS + metal.ordinal() * 2);
    }

    public int capacity() {
        return getLarge(DATA_CAPACITY_HI);
    }

    public int page() {
        return page;
    }

    public int pageCount() {
        return Math.max(1, (data.get(DATA_SLOTS) + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE);
    }

    public void setPage(int page) {
        this.page = Math.max(0, Math.min(pageCount() - 1, page));
    }

    // ---- rules ----

    /** Button id = metal ordinal: clicking a metal in the tank selects it for the faucets. */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId < 0 || buttonId >= Metal.values().length) return false;
        if (container instanceof FurnaceControllerBlockEntity furnace) {
            furnace.select(Metal.values()[buttonId]); // only the server copy has the real controller
        }
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    /** Shift-click: fuel to the fuel slot, cast pieces to the reheat slot, anything else to the melting slots. */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (slotIndex < INV_START) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, true)) return ItemStack.EMPTY;
        } else if (FireboxBlockEntity.isFuel(stack) && moveItemStackTo(stack, FUEL_SLOT, FUEL_SLOT + 1, false)) {
            // moved to the fuel slot
        } else if (FurnaceControllerBlockEntity.canReheat(stack) && moveItemStackTo(stack, REHEAT_SLOT, REHEAT_SLOT + 1, false)) {
            // moved to the reheat slot
        } else if (!moveItemStackTo(stack, 0, Math.min(FurnaceControllerBlockEntity.MAX_SLOTS, data.get(DATA_SLOTS)), false)) {
            if (slotIndex < INV_END) {
                if (!moveItemStackTo(stack, INV_END, HOTBAR_END, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, INV_START, INV_END, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }
}
