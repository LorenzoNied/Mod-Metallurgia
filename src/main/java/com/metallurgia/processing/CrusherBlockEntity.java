package com.metallurgia.processing;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The crusher holds raw ore (one stack, also fed by hoppers from the top or the sides). Each turn of
 * the crank (a click with an empty hand, or by itself while the mechanism turns it: every half second at 16 RPM) grinds a
 * little; every {@link #TURNS} turns one raw ore becomes 2 crushed ore, which go into a container
 * below (chest, hopper) or pop out on top.
 */
public class CrusherBlockEntity extends BlockEntity implements WorldlyContainer {
    public static final int TURNS = 4;
    private static final int[] SLOTS = {0};

    private ItemStack input = ItemStack.EMPTY;
    private int turns;
    private int turnTimer;

    public CrusherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRUSHER.get(), pos, state);
    }

    public ItemStack input() {
        return input;
    }

    /** Puts raw ore from the player's hand in; returns how many went in. */
    public int insert(ItemStack stack) {
        if (Crushing.rawMetal(stack) == null) return 0;
        if (!input.isEmpty() && !ItemStack.isSameItemSameComponents(input, stack)) return 0;
        int room = stack.getMaxStackSize() - input.getCount();
        int moved = Math.min(room, stack.getCount());
        if (moved <= 0) return 0;
        if (input.isEmpty()) input = stack.copyWithCount(moved);
        else input.grow(moved);
        stack.shrink(moved);
        changed();
        return moved;
    }

    /** One turn of the crank. Returns false when there is nothing to crush. */
    public boolean turn(ServerLevel level) {
        if (input.isEmpty()) return false;
        level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.5F, 0.7F + turns * 0.1F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRAVEL.defaultBlockState()),
                worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 6, 0.25, 0.05, 0.25, 0.05);
        if (++turns >= TURNS) {
            turns = 0;
            ItemStack result = Crushing.crush(input);
            input.shrink(1);
            output(level, result);
        }
        changed();
        return true;
    }

    /** Into the container below if there is one, else popped out on top. */
    private void output(ServerLevel level, ItemStack result) {
        Container below = HopperBlockEntity.getContainerAt(level, worldPosition.below());
        if (below != null) result = HopperBlockEntity.addItem(null, below, result, Direction.UP);
        if (!result.isEmpty()) Block.popResource(level, worldPosition.above(), result);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrusherBlockEntity crusher) {
        float speed = com.metallurgia.kinetic.Kinetics.machineSpeed(level, pos);
        if (speed <= 0 || crusher.input.isEmpty()) return;
        if (++crusher.turnTimer >= Math.max(2, Math.round(160 / speed))) { // 16 RPM = a turn every 10 ticks
            crusher.turnTimer = 0;
            crusher.turn((ServerLevel) level);
        }
    }

    public void dropContents() {
        if (level != null && !input.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, input);
        input = ItemStack.EMPTY;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    // ---- container (for hoppers): one input slot ----

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && Crushing.rawMetal(stack) != null;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return Crushing.rawMetal(stack) != null && (input.isEmpty() || ItemStack.isSameItemSameComponents(input, stack));
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return input.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return input;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack taken = input.split(count);
        changed();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack taken = input;
        input = ItemStack.EMPTY;
        return taken;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        input = stack;
        changed();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        input = ItemStack.EMPTY;
    }

    // ---- saving and client sync ----

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        input = in.read("input", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        turns = in.getIntOr("turns", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        if (!input.isEmpty()) out.store("input", ItemStack.CODEC, input);
        out.putInt("turns", turns);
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
