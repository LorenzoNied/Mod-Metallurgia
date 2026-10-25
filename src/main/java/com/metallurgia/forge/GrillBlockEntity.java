package com.metallurgia.forge;

import java.util.ArrayList;
import java.util.List;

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
 * The grill over a 3x3 bed of hearths: one crucible of any size and up to 4 cast pieces to reheat.
 * Its heat depends on how low it hangs ({@link ForgeHeat#grill}).
 */
public class GrillBlockEntity extends BlockEntity implements CrucibleHolder {
    public static final int MAX_PIECES = 4;

    private ItemStack crucible = ItemStack.EMPTY;
    private final List<ItemStack> pieces = new ArrayList<>();
    private final int[] progress = new int[MAX_PIECES];
    private float heat;
    private int lastLook = Integer.MIN_VALUE;

    public GrillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORGE_GRILL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrillBlockEntity grill) {
        ServerLevel server = (ServerLevel) level;
        grill.heat = ForgeHeat.grill(level, pos);
        if (!grill.crucible.isEmpty() && Crucibles.tick(server, pos, grill.crucible, grill.heat)) grill.crucible = ItemStack.EMPTY;
        ItemStack[] hot = new ItemStack[1];
        for (int i = 0; i < grill.pieces.size(); i++) {
            grill.progress[i] = Reheat.tick(server, pos, grill.pieces.get(i), grill.heat, grill.progress[i], hot);
            if (hot[0] != null) {
                grill.pieces.set(i, hot[0]);
                grill.lastLook = Integer.MIN_VALUE;
            }
        }
        grill.setChanged();
        int look = CrucibleBlockEntity.look(level, grill.crucible) + grill.pieces.size() * 13 + Math.round(HeatColor.strength(grill.heat) * 8) * 7919;
        if (look != grill.lastLook) {
            grill.lastLook = look;
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public float heat() {
        return heat;
    }

    public List<ItemStack> pieces() {
        return pieces;
    }

    public boolean addPiece(ItemStack piece) {
        if (pieces.size() >= MAX_PIECES) return false;
        pieces.add(piece);
        progress[pieces.size() - 1] = 0;
        changed();
        return true;
    }

    public ItemStack takePiece() {
        if (pieces.isEmpty()) return ItemStack.EMPTY;
        ItemStack piece = pieces.remove(pieces.size() - 1);
        changed();
        return piece;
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

    @Override
    public boolean fits(ItemStack other) {
        return true;
    }

    /** Takes everything out (when the grill moves along its chain), to put it in the new grill. */
    public Contents take() {
        Contents contents = new Contents(crucible, List.copyOf(pieces), heat);
        crucible = ItemStack.EMPTY;
        pieces.clear();
        setChanged();
        return contents;
    }

    public void put(Contents contents) {
        crucible = contents.crucible();
        pieces.clear();
        pieces.addAll(contents.pieces());
        heat = contents.heat();
        changed();
    }

    public record Contents(ItemStack crucible, List<ItemStack> pieces, float heat) {}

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
        for (ItemStack piece : pieces) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, piece);
        pieces.clear();
        if (!crucible.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, crucible);
        crucible = ItemStack.EMPTY;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        crucible = input.read("crucible", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        pieces.clear();
        pieces.addAll(input.read("pieces", ItemStack.CODEC.listOf()).orElse(List.of()));
        heat = input.getFloatOr("heat", 0F);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!crucible.isEmpty()) output.store("crucible", ItemStack.CODEC, crucible);
        output.store("pieces", ItemStack.CODEC.listOf(), List.copyOf(pieces));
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
