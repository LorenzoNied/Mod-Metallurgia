package com.metallurgia.combat.api;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * What other mods use: register which items fight with a move set, and hook into hits (trail color,
 * hit particles, extra effects). Call it from both the common and the client side (in a main entrypoint).
 */
public final class CombatApi {
    /** Extra looks and effects of a weapon's strikes. */
    public interface Hooks {
        /** RGB color of the blade's trail. */
        default int trailColor(ItemStack weapon) {
            return 0xF0F0F0;
        }

        /** Particles where a strike hits, or null. */
        default @Nullable ParticleOptions hitParticle(ItemStack weapon) {
            return null;
        }

        /** After a strike of the move set hit a creature (server). */
        default void onHit(ServerPlayer player, LivingEntity target, ItemStack weapon, Strike strike) {
        }
    }

    private static final List<Function<ItemStack, @Nullable Moveset>> PROVIDERS = new ArrayList<>();
    private static final List<Hooks> HOOKS = new ArrayList<>();

    private CombatApi() {}

    /** A function giving the move set of an item (or null if it has none). */
    public static void registerMovesets(Function<ItemStack, @Nullable Moveset> provider) {
        PROVIDERS.add(provider);
    }

    public static void registerHooks(Hooks hooks) {
        HOOKS.add(hooks);
    }

    public static @Nullable Moveset moveset(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (var provider : PROVIDERS) {
            Moveset set = provider.apply(stack);
            if (set != null) return set;
        }
        return null;
    }

    public static int trailColor(ItemStack weapon) {
        for (Hooks hooks : HOOKS) {
            int color = hooks.trailColor(weapon);
            if (color != 0xF0F0F0) return color;
        }
        return 0xF0F0F0;
    }

    public static @Nullable ParticleOptions hitParticle(ItemStack weapon) {
        for (Hooks hooks : HOOKS) {
            ParticleOptions particle = hooks.hitParticle(weapon);
            if (particle != null) return particle;
        }
        return null;
    }

    public static void onHit(ServerPlayer player, LivingEntity target, ItemStack weapon, Strike strike) {
        for (Hooks hooks : HOOKS) hooks.onHit(player, target, weapon, strike);
    }
}
