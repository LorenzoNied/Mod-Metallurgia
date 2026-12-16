package com.metallurgia.mold;

import java.util.Comparator;
import java.util.List;

import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModMenus;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Logic of the shaping table screen. It runs on BOTH sides: the server copy is the
 * real one, the client copy mirrors it so the screen can draw. (Screen = drawing,
 * Menu = slots and rules.) Modeled on the vanilla StonecutterMenu.
 *
 * Slots: 0 = clay input, 1 = result (unfired mold), 2..37 = player inventory.
 * The list of shapes comes from the "metallurgia:mold_shape" registry, which both
 * sides have, sorted by "order" so both sides agree on what button N means.
 */
public class ShapingTableMenu extends AbstractContainerMenu {
    public static final int INPUT_SLOT = 0;
    public static final int RESULT_SLOT = 1;
    private static final int INV_START = 2;
    private static final int INV_END = 29;
    private static final int HOTBAR_END = 38;

    private final ContainerLevelAccess access;
    private final List<Holder.Reference<MoldShape>> shapes;
    // A DataSlot is an int that the server automatically keeps in sync with the client.
    private final DataSlot selectedShape = DataSlot.standalone();
    private long lastSoundTime;
    private Runnable updateListener = () -> {};

    private final Slot inputSlot;
    private final Slot resultSlot;
    private final ResultContainer resultContainer = new ResultContainer();
    public final Container container = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            ShapingTableMenu.this.slotsChanged(this);
            ShapingTableMenu.this.updateListener.run();
        }
    };

    // Client side: called by NeoForge when the server says "open this menu".
    public ShapingTableMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public ShapingTableMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.SHAPING_TABLE.get(), containerId);
        this.access = access;
        Level level = inventory.player.level();
        this.shapes = level.registryAccess().lookupOrThrow(ModRegistries.MOLD_SHAPE).listElements()
                .sorted(Comparator.comparingInt((Holder.Reference<MoldShape> h) -> h.value().order())
                        .thenComparing(h -> h.key().identifier()))
                .toList();
        this.selectedShape.set(-1);

        this.inputSlot = addSlot(new Slot(container, 0, 20, 33, net.minecraft.world.inventory.Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isClay(stack);
            }
        });
        this.resultSlot = addSlot(new Slot(resultContainer, 1, 143, 33, net.minecraft.world.inventory.Slot.Section.RESULT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack carried) {
                carried.onCraftedBy(player, carried.getCount());
                inputSlot.remove(selectedCost());
                setupResult();
                access.execute((lvl, pos) -> {
                    long time = lvl.getGameTime();
                    if (lastSoundTime != time) {
                        lvl.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
                        lastSoundTime = time;
                    }
                });
                super.onTake(player, carried);
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlot(selectedShape);
    }

    public static boolean isClay(ItemStack stack) {
        return stack.is(Items.CLAY_BALL) || stack.is(ModItems.REFRACTORY_CLAY_BALL.get());
    }

    // ---- read by the screen ----

    public List<Holder.Reference<MoldShape>> shapes() {
        return shapes;
    }

    public int selectedShape() {
        return selectedShape.get();
    }

    public boolean hasClay() {
        return inputSlot.hasItem();
    }

    /** The mold item that the current clay produces (regular or refractory). */
    public MoldItem moldForInput() {
        return inputSlot.getItem().is(ModItems.REFRACTORY_CLAY_BALL.get())
                ? ModItems.UNFIRED_REFRACTORY_MOLD.get()
                : ModItems.UNFIRED_MOLD.get();
    }

    public void registerUpdateListener(Runnable listener) {
        this.updateListener = listener;
    }

    // ---- rules ----

    /** Called when the player clicks shape button N (on the client, then sent to the server). */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId < 0 || buttonId >= shapes.size()) {
            return false;
        }
        selectedShape.set(buttonId);
        setupResult();
        return true;
    }

    private int selectedCost() {
        int index = selectedShape.get();
        return index >= 0 && index < shapes.size() ? shapes.get(index).value().clayCost() : 0;
    }

    /** Shows the mold in the result slot only if there is enough clay for the selected shape. */
    private void setupResult() {
        int index = selectedShape.get();
        if (index >= 0 && index < shapes.size() && hasClay() && inputSlot.getItem().getCount() >= selectedCost()) {
            ResourceKey<MoldShape> shape = shapes.get(index).key();
            resultSlot.set(moldForInput().withShape(shape));
        } else {
            resultSlot.set(ItemStack.EMPTY);
        }
        broadcastChanges();
    }

    @Override
    public void slotsChanged(Container changed) {
        setupResult();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SHAPING_TABLE.get());
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return target.container != resultContainer && super.canTakeItemForPickAll(carried, target);
    }

    /** Shift-click: moves stacks between the table and the inventory. */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (slotIndex == RESULT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
        } else if (slotIndex == INPUT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (isClay(stack)) {
            if (!moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (slotIndex < INV_END) {
            if (!moveItemStackTo(stack, INV_END, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, INV_START, INV_END, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        }
        slot.setChanged();
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        broadcastChanges();
        return original;
    }

    /** Closing the screen gives the clay back to the player. */
    @Override
    public void removed(Player player) {
        super.removed(player);
        resultContainer.removeItemNoUpdate(1);
        access.execute((level, pos) -> clearContainer(player, container));
    }
}
