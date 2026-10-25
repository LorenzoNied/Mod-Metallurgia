package com.metallurgia.kinetic;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The turning state of a mechanism part, set by {@link Kinetics} every half second: speed in RPM
 * (the sign is the direction) and the load of its network. Sent to the client to draw it turning.
 */
public class KineticBlockEntity extends BlockEntity {
    private float speed;
    private int stress, capacity;
    private boolean overstressed;

    public KineticBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KINETIC.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KineticBlockEntity kinetic) {
        Kinetics.mark((ServerLevel) level, pos); // the solver only looks at loaded parts
    }

    public float speed() {
        return speed;
    }

    public boolean overstressed() {
        return overstressed;
    }

    void setNetwork(float speed, int stress, int capacity, boolean overstressed) {
        boolean changed = this.speed != speed || this.overstressed != overstressed;
        this.speed = speed;
        this.stress = stress;
        this.capacity = capacity;
        this.overstressed = overstressed;
        if (changed && level != null) {
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** "16 RPM · load 64/128" (or overstressed / stopped), for the sneak-click message. */
    public Component describe() {
        if (overstressed) return Component.translatable("kinetic.metallurgia.overstressed", stress, capacity).withStyle(ChatFormatting.RED);
        if (speed == 0) return Component.translatable("kinetic.metallurgia.stopped").withStyle(ChatFormatting.GRAY);
        return Component.translatable("kinetic.metallurgia.info", Math.round(Math.abs(speed)), stress, capacity).withStyle(ChatFormatting.GOLD);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        speed = input.getFloatOr("speed", 0);
        overstressed = input.getBooleanOr("overstressed", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putFloat("speed", speed);
        output.putBoolean("overstressed", overstressed);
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
