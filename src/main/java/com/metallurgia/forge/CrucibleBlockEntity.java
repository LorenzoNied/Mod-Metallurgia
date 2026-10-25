package com.metallurgia.forge;

import com.metallurgia.config.FurnaceConfig;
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

/** A crucible on the ground: holds the crucible item; out of the forge it only cools down. */
public class CrucibleBlockEntity extends BlockEntity implements CrucibleHolder {
    private ItemStack crucible = ItemStack.EMPTY;
    private int lastLook = Integer.MIN_VALUE;

    public CrucibleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRUCIBLE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrucibleBlockEntity entity) {
        if (entity.crucible.isEmpty()) {
            level.removeBlock(pos, false);
            return;
        }
        ServerLevel server = (ServerLevel) level;
        if (Crucibles.tick(server, pos, entity.crucible, FurnaceConfig.AMBIENT_TEMPERATURE.get())) {
            entity.crucible = ItemStack.EMPTY;
            level.removeBlock(pos, false);
            return;
        }
        entity.setChanged();
        entity.syncIfChanged(server);
    }

    /** Sends the crucible to the clients when what they draw changed (pieces, metal level, glow, cracks). */
    void syncIfChanged(ServerLevel level) {
        int look = look(level, crucible);
        if (look != lastLook) {
            lastLook = look;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** A number that changes when the drawing of a crucible changes. */
    public static int look(Level level, ItemStack crucible) {
        if (crucible.isEmpty()) return 0;
        CrucibleContents c = Crucibles.contents(crucible);
        int glow = Math.round(HeatColor.strength(Crucibles.temperature(crucible, level.getGameTime())) * 8);
        return 1 + c.solids().size() * 31 + c.liquidAmount() * 7 + glow * 100003 + c.cracks() * 1000003 + (Crucibles.isHot(crucible, level.getGameTime()) ? 17 : 0);
    }

    @Override
    public ItemStack crucible() {
        return crucible;
    }

    @Override
    public void setCrucible(ItemStack stack) {
        crucible = stack;
        setChanged();
        if (level instanceof ServerLevel server) {
            if (stack.isEmpty()) {
                server.removeBlock(worldPosition, false);
            } else {
                lastLook = Integer.MIN_VALUE;
                syncIfChanged(server);
            }
        }
    }

    @Override
    public boolean fits(ItemStack other) {
        return false; // a crucible does not go inside another
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !crucible.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, crucible);
            crucible = ItemStack.EMPTY;
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        crucible = input.read("crucible", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!crucible.isEmpty()) output.store("crucible", ItemStack.CODEC, crucible);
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
