package com.metallurgia.metal;

import com.metallurgia.registry.ModBlocks;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Draconite, the strongest End metal, stays sealed in its ore until the Ender Dragon of this world has been killed once. */
public final class EndOres {
    private EndOres() {}

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (player.isCreative() || mayBreak(level, state)) return true;
            player.sendOverlayMessage(Component.translatable("metallurgia.draconite.dragon_alive").withStyle(ChatFormatting.LIGHT_PURPLE));
            return false;
        });
    }

    /** False only for draconite ore while the dragon has never been killed (a world without a dragon fight never seals it). */
    public static boolean mayBreak(Level level, BlockState state) {
        if (!(level instanceof ServerLevel server)) return true;
        if (ModBlocks.ORES.get(Metal.DRACONITE).values().stream().noneMatch(ore -> state.is(ore.get()))) return true;
        ServerLevel end = server.getServer().getLevel(Level.END);
        var fight = end == null ? null : end.getDragonFight();
        return fight == null || fight.hasPreviouslyKilledDragon();
    }
}
