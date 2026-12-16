package com.metallurgia.crafting;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModMenus;
import com.metallurgia.registry.ModRecipes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;

/**
 * The Metalworking Table: a 4x4 grid and a result slot. Taking the result uses one item from
 * every filled grid slot (like the crafting table). Recipes: {@link MetalworkingRecipe}.
 * Slots: 0-15 grid, 16 result, 17-52 player inventory.
 */
public class MetalworkingMenu extends AbstractContainerMenu {
    public static final int GRID = MetalworkingRecipe.SIZE * MetalworkingRecipe.SIZE;
    private static final int RESULT = GRID;
    private static final int INV_START = RESULT + 1;
    private static final int HOTBAR_END = INV_START + 36;

    private final ContainerLevelAccess access;
    private final Level level;
    private final ResultContainer result = new ResultContainer();
    private final Container grid = new SimpleContainer(GRID) {
        @Override
        public void setChanged() {
            super.setChanged();
            MetalworkingMenu.this.slotsChanged(this);
        }
    };

    public MetalworkingMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public MetalworkingMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.METALWORKING.get(), containerId);
        this.access = access;
        this.level = inventory.player.level();
        for (int row = 0; row < MetalworkingRecipe.SIZE; row++) {
            for (int col = 0; col < MetalworkingRecipe.SIZE; col++) {
                addSlot(new Slot(grid, col + row * MetalworkingRecipe.SIZE, 20 + col * 18, 18 + row * 18, net.minecraft.world.inventory.Slot.Section.INPUT));
            }
        }
        addSlot(new Slot(result, 0, 134, 45, net.minecraft.world.inventory.Slot.Section.RESULT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack taken) {
                for (int i = 0; i < GRID; i++) {
                    if (!grid.getItem(i).isEmpty()) grid.removeItem(i, 1);
                }
                super.onTake(player, taken);
            }
        });
        addStandardInventorySlots(inventory, 8, 102);
    }

    /** The grid trimmed to its filled area, as the recipes expect it. */
    private CraftingInput input() {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < GRID; i++) stacks.add(grid.getItem(i));
        return CraftingInput.ofPositioned(MetalworkingRecipe.SIZE, MetalworkingRecipe.SIZE, stacks).input();
    }

    @Override
    public void slotsChanged(Container changed) {
        if (level instanceof ServerLevel server) {
            CraftingInput input = input();
            ItemStack output = server.recipeAccess().getRecipeFor(ModRecipes.METALWORKING.get(), input, server)
                    .map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
            result.setItem(0, output);
            broadcastChanges();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.METALWORKING_TABLE.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((lvl, pos) -> clearContainer(player, grid));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (slotIndex == RESULT) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, original);
        } else if (slotIndex < RESULT) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, RESULT, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }
}
