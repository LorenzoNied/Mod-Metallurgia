package com.metallurgia.furnace;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The bellows: when they were last pumped, so the top board can be drawn squeezing down and rising
 * again slowly as the leather fills with air.
 */
public class BellowsBlockEntity extends BlockEntity {
    /** Ticks the squeeze takes, and then the slow rise. */
    public static final int SQUEEZE_TICKS = 8, RISE_TICKS = 32;
    /** How far the top board opens (degrees), when full and when squeezed. */
    public static final float OPEN = 16F, CLOSED = 3F;

    private long pumpTime = Long.MIN_VALUE;

    public BellowsBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BELLOWS.get(), pos, state);
    }

    public void pump(long now) {
        pumpTime = now;
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    /** The top board's opening (degrees) at this moment: down fast, up slowly. */
    public float opening(long now, float partialTick) {
        if (pumpTime == Long.MIN_VALUE) return OPEN;
        float t = now - pumpTime + partialTick;
        if (t < SQUEEZE_TICKS) {
            float k = t / SQUEEZE_TICKS;
            return OPEN - (OPEN - CLOSED) * k * (2 - k); // eases into the squeeze
        }
        if (t < SQUEEZE_TICKS + RISE_TICKS) return CLOSED + (OPEN - CLOSED) * (t - SQUEEZE_TICKS) / RISE_TICKS;
        return OPEN;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        pumpTime = input.getLongOr("pump_time", Long.MIN_VALUE);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("pump_time", pumpTime);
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
