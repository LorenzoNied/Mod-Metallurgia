package com.metallurgia.forging;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModMenus;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The smithing bench: a 3x3 grid for the parts and a result slot. When the grid matches an
 * assembly recipe, the finished (forged) item appears; taking it uses up every part.
 * Slots: 0-8 grid, 9 result, 10-45 player inventory. Works like a crafting table.
 */
public class SmithingBenchMenu extends AbstractContainerMenu {
    private static final int RESULT = 9;
    private static final int INV_START = 10;
    private static final int HOTBAR_END = 46;

    private final ContainerLevelAccess access;
    private final Level level;
    private final Player player; // the smith: his name goes on what he forges
    private final ResultContainer result = new ResultContainer();
    private final Container grid = new SimpleContainer(9) {
        @Override
        public void setChanged() {
            super.setChanged();
            SmithingBenchMenu.this.slotsChanged(this);
        }
    };

    public SmithingBenchMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public SmithingBenchMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.SMITHING_BENCH.get(), containerId);
        this.access = access;
        this.level = inventory.player.level();
        this.player = inventory.player;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new Slot(grid, col + row * 3, 30 + col * 18, 17 + row * 18));
            }
        }
        addSlot(new Slot(result, 0, 124, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack taken) {
                // The recipe matched the grid exactly, so all parts are used up.
                for (int i = 0; i < 9; i++) grid.setItem(i, ItemStack.EMPTY);
                // Smithing experience for the finished item (harder metals and better quality give more).
                if (taken.getItem() instanceof ForgedItem && taken.has(com.metallurgia.registry.ModDataComponents.CAST_METAL.get())) {
                    int metalLevel = ForgedStats.metalLevel(level.registryAccess(), taken.get(com.metallurgia.registry.ModDataComponents.CAST_METAL.get()));
                    Quality quality = Quality.of(taken.getOrDefault(com.metallurgia.registry.ModDataComponents.PURITY.get(), 0));
                    SmithSkill.addXp(player, SmithSkill.assemblyXp(metalLevel, quality));
                }
                super.onTake(player, taken);
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }

    @Override
    public void slotsChanged(Container changed) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < 9; i++) stacks.add(grid.getItem(i));
        ItemStack output = AssemblyRecipe.find(stacks, level.registryAccess(), SmithSkill.level(player));
                if (output != null && !SmithSkill.canWork(player, output.get(com.metallurgia.registry.ModDataComponents.CAST_METAL.get()))) output = null; // legendary: level 30
        if (output != null) MakersMark.apply(output, player);
        result.setItem(0, output == null ? ItemStack.EMPTY : output);
        broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SMITHING_BENCH.get());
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
