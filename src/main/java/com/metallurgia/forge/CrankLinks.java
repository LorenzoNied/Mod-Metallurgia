package com.metallurgia.forge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Linking a crank to a pulley with an iron chain: click the crank with a chain, then the pulley (up to
 * 8 blocks away). The link costs one chain (given back when the crank is broken or linked elsewhere) and
 * is drawn as a chain from the crank to the pulley.
 */
public final class CrankLinks {
    public static final int MAX_DISTANCE = 8;
    /** The crank each player is linking (clicked with a chain, waiting for the pulley). */
    private static final Map<UUID, GlobalPos> PENDING = new HashMap<>();

    private CrankLinks() {}

    /** A player who leaves forgets the crank they clicked. */
    public static void register() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PENDING.remove(handler.player.getUUID()));
    }

    /** Clicked a crank with a chain: now the pulley. */
    public static void start(ServerLevel level, Player player, BlockPos crank) {
        PENDING.put(player.getUUID(), GlobalPos.of(level.dimension(), crank.immutable()));
        level.playSound(null, crank, SoundEvents.CHAIN.hitSound().get().value(), SoundSource.BLOCKS, 0.7F, 1.3F);
        ForgeInteractions.tell(player, "metallurgia.crank.link_start");
    }

    /** Clicked a pulley with a chain: links the crank clicked before, if it is near enough. */
    public static void finish(ServerLevel level, Player player, ItemStack chain, BlockPos pulley) {
        GlobalPos pending = PENDING.get(player.getUUID());
        if (pending == null || !pending.dimension().equals(level.dimension()) || !(level.getBlockEntity(pending.pos()) instanceof CrankBlockEntity crank)) {
            ForgeInteractions.tell(player, "metallurgia.crank.link_first");
            return;
        }
        if (!pending.pos().closerThan(pulley, MAX_DISTANCE + 0.5)) {
            ForgeInteractions.tell(player, "metallurgia.crank.too_far");
            return;
        }
        PENDING.remove(player.getUUID());
        // A crank linked before gives its old chain back.
        if (crank.pulley() != null && !player.isCreative()) player.getInventory().placeItemBackInInventory(new ItemStack(Items.IRON_CHAIN), Prediction.SERVER_ONLY);
        if (!player.isCreative()) chain.shrink(1);
        crank.setPulley(pulley);
        level.playSound(null, pulley, SoundEvents.CHAIN.placeSound().get().value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        ForgeInteractions.tell(player, "metallurgia.crank.linked");
    }
}
