package com.metallurgia.furnace;

import com.metallurgia.forge.CrucibleBlockEntity;
import com.metallurgia.forge.CrucibleHolder;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.ForgeHeat;
import com.metallurgia.forge.HeatColor;
import com.metallurgia.forge.Reheat;
import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The heating slab in the middle of a 3x3 forge (8 hearths around it). It holds a crucible of any
 * size, or one cast piece to reheat (see {@link Reheat}); its heat is the average of the 8 hearths
 * ({@link ForgeHeat#slab}). Out of a forge it gives no heat.
 */
public class HeatingSlabBlockEntity extends BlockEntity implements CrucibleHolder {
    private ItemStack piece = ItemStack.EMPTY;
    private ItemStack crucible = ItemStack.EMPTY;
    private int progress;
    private float heat;
    private int lastLook = Integer.MIN_VALUE;

    public HeatingSlabBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HEATING_SLAB.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HeatingSlabBlockEntity slab) {
        ServerLevel server = (ServerLevel) level;
        slab.heat = ForgeHeat.slab(level, pos);
        if (!slab.crucible.isEmpty() && Crucibles.tick(server, pos, slab.crucible, slab.heat)) {
            slab.crucible = ItemStack.EMPTY;
        }
        if (!slab.piece.isEmpty()) {
            ItemStack[] hot = new ItemStack[1];
            slab.progress = Reheat.tick(server, pos, slab.piece, slab.heat, slab.progress, hot);
            if (hot[0] != null) slab.setPiece(hot[0]);
        }
        slab.setChanged();
        int look = CrucibleBlockEntity.look(level, slab.crucible) + Math.round(HeatColor.strength(slab.heat) * 8) * 7919 + (slab.piece.isEmpty() ? 0 : slab.piece.hashCode());
        if (look != slab.lastLook) {
            slab.lastLook = look;
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public ItemStack piece() {
        return piece;
    }

    public void setPiece(ItemStack stack) {
        piece = stack;
        progress = 0;
        changed();
    }

    /** The heat it gets from the forge now (server side). */
    public float heat() {
        return heat;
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

    /** Any crucible, if no piece lies on it. */
    @Override
    public boolean fits(ItemStack other) {
        return piece.isEmpty();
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
        if (!piece.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, piece);
        if (!crucible.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, crucible);
        piece = crucible = ItemStack.EMPTY;
    }

    // ---- saving and client sync (the renderer shows the piece or the crucible on the slab) ----

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        piece = input.read("piece", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        crucible = input.read("crucible", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        progress = input.getIntOr("progress", 0);
        heat = input.getFloatOr("heat", 0F);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!piece.isEmpty()) output.store("piece", ItemStack.CODEC, piece);
        if (!crucible.isEmpty()) output.store("crucible", ItemStack.CODEC, crucible);
        output.putInt("progress", progress);
        output.putFloat("heat", heat);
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
