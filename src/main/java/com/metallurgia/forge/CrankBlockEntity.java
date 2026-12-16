package com.metallurgia.forge;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * A crank: the pulley its chain is linked to (or none: then it turns a pulley right beside it), and how
 * far it has turned, so its handle can be drawn going round while the grill moves.
 */
public class CrankBlockEntity extends BlockEntity {
    /** Ticks a turn of the handle takes. */
    public static final int TURN_TICKS = 10;

    private @Nullable BlockPos pulley;
    /** Half turns made (down adds, up takes away) and when the last one started. */
    private int turns;
    private long turnStart = Long.MIN_VALUE;
    private boolean lastDown;

    public CrankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORGE_CRANK.get(), pos, state);
    }

    public @Nullable BlockPos pulley() {
        return pulley;
    }

    public void setPulley(@Nullable BlockPos pulley) {
        this.pulley = pulley == null ? null : pulley.immutable();
        changed();
    }

    /** The handle goes round once more (down or up). */
    public void turn(boolean down, long now) {
        turns += down ? 1 : -1;
        lastDown = down;
        turnStart = now;
        changed();
    }

    /** The handle's angle in degrees at this moment (it eases into each new half turn). */
    public float angle(long now, float partialTick) {
        float progress = Math.min(1F, (now - turnStart + partialTick) / TURN_TICKS);
        if (turnStart == Long.MIN_VALUE) progress = 1F;
        return (turns - (lastDown ? 1 : -1) * (1F - progress)) * 180F;
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    /** Broken: the chain of its link drops. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && pulley != null) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(Items.IRON_CHAIN));
        pulley = null;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        pulley = input.read("pulley", BlockPos.CODEC).orElse(null);
        turns = input.getIntOr("turns", 0);
        turnStart = input.getLongOr("turn_start", Long.MIN_VALUE);
        lastDown = input.getBooleanOr("last_down", true);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (pulley != null) output.store("pulley", BlockPos.CODEC, pulley);
        output.putInt("turns", turns);
        output.putLong("turn_start", turnStart);
        output.putBoolean("last_down", lastDown);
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
