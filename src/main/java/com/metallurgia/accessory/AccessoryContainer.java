package com.metallurgia.accessory;

import java.util.Arrays;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The look slots of a player (hair, cape and wings). On the server they read and write the synced attachment
 * (so other players see the looks and they are saved and kept on death); on the client the
 * inventory screen fills a local copy.
 */
public class AccessoryContainer implements Container {
    private final Player player;
    private final ItemStack[] local = new ItemStack[Accessories.SLOTS];

    public AccessoryContainer(Player player) {
        this.player = player;
        Arrays.fill(local,ItemStack.EMPTY);
    }

    private boolean server() {
        return !player.level().isClientSide();
    }

    @Override
    public int getContainerSize() {
        return Accessories.SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < Accessories.SLOTS; i++) if (!getItem(i).isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return server() ? Accessories.worn(player, slot) : local[slot];
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack stack = getItem(slot);
        if (stack.isEmpty() || count <= 0) return ItemStack.EMPTY;
        ItemStack taken = stack.copyWithCount(Math.min(count, stack.getCount()));
        setItem(slot, stack.copyWithCount(stack.getCount() - taken.getCount()));
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = getItem(slot);
        setItem(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (server()) Accessories.setWorn(player, slot, stack);
        else local[slot] = stack;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return Accessories.accepts(slot,stack);
    }

    @Override
    public void setChanged() {
        // A stack changed in place (its count): write it again so it is synced and saved.
        if (server()) for (int i = 0; i < Accessories.SLOTS; i++) Accessories.setWorn(player, i, Accessories.worn(player, i).copy());
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < Accessories.SLOTS; i++) setItem(i, ItemStack.EMPTY);
    }
}
