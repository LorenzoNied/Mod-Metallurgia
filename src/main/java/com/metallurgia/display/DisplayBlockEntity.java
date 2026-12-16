package com.metallurgia.display;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** What a display block shows: one item per slot (any item), and how far the item is turned (in 45° steps). */
public class DisplayBlockEntity extends BlockEntity {
    public static final int MAX_SLOTS = 16;
    private final NonNullList<ItemStack> items = NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY);
    private int rotation;

    public DisplayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISPLAY.get(), pos, state);
    }

    public DisplayType type() {
        return getBlockState().getBlock() instanceof DisplayBlock block ? block.type() : DisplayType.WALL_MOUNT;
    }

    public ItemStack item(int slot) {
        return items.get(slot);
    }

    /** First empty slot among the first n (-1 if full). */
    public int firstEmpty(int n) {
        for (int i = 0; i < n; i++) if (items.get(i).isEmpty()) return i;
        return -1;
    }

    /** Last filled slot among the first n (-1 if empty). */
    public int lastFilled(int n) {
        for (int i = n - 1; i >= 0; i--) if (!items.get(i).isEmpty()) return i;
        return -1;
    }

    public int rotation() {
        return rotation;
    }

    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        changed();
    }

    public void turn() {
        rotation = (rotation + 1) % 8;
        changed();
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < MAX_SLOTS; i++) {
            if (!items.get(i).isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, items.get(i));
                items.set(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < MAX_SLOTS; i++) items.set(i, input.read("item" + i, ItemStack.CODEC).orElse(ItemStack.EMPTY));
        rotation = input.getIntOr("rotation", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (int i = 0; i < MAX_SLOTS; i++) {
            if (!items.get(i).isEmpty()) output.store("item" + i, ItemStack.CODEC, items.get(i));
        }
        output.putInt("rotation", rotation);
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
