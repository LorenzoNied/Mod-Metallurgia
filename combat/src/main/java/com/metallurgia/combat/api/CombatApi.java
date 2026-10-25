package com.metallurgia.combat.api;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * What other mods use: register which items have a special move (hold the attack button), which
 * items charge while used (a bow drawn: the HUD shows the same bar), and hook into hits (trail
 * color, hit particles, extra effects). Call it from both the common and the client side (in a main
 * entrypoint).
 */
public final class CombatApi {
    /** Extra looks and effects of a weapon's hits. */
    public interface Hooks {
        /** RGB color of the weapon's trail. */
        default int trailColor(ItemStack weapon) {
            return 0xF0F0F0;
        }

        /** Particles where a hit lands, or null. */
        default @Nullable ParticleOptions hitParticle(ItemStack weapon) {
            return null;
        }

        /** After the weapon hit a creature (server). */
        default void onHit(ServerPlayer player, LivingEntity target, ItemStack weapon) {
        }
    }

    private static final List<Function<ItemStack, @Nullable Moveset>> PROVIDERS = new ArrayList<>();
    private static final List<ToIntFunction<ItemStack>> CHARGED_USES = new ArrayList<>();
    private static final List<Hooks> HOOKS = new ArrayList<>();

    private CombatApi() {}

    /** A function giving the move set of an item (or null if it has none). */
    public static void registerMovesets(Function<ItemStack, @Nullable Moveset> provider) {
        PROVIDERS.add(provider);
    }

    /** A function giving how many ticks of use charge an item (a bow's charged shot), or 0. */
    public static void registerChargedUse(ToIntFunction<ItemStack> ticks) {
        CHARGED_USES.add(ticks);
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

    /** Ticks of use that charge this item, or 0 if it does not charge. */
    public static int chargedUseTicks(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        for (var ticks : CHARGED_USES) {
            int t = ticks.applyAsInt(stack);
            if (t > 0) return t;
        }
        return 0;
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

    public static void onHit(ServerPlayer player, LivingEntity target, ItemStack weapon) {
        for (Hooks hooks : HOOKS) hooks.onHit(player, target, weapon);
    }
}
