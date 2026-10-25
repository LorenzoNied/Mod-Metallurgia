package com.metallurgia.combat.api;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** The special move of a weapon (hold the attack button, let go). Returns true if it was done (then it plays its animation). */
@FunctionalInterface
public interface SpecialMove {
    boolean perform(ServerPlayer player, ItemStack weapon, boolean charged);
}
