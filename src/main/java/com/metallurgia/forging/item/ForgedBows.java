package com.metallurgia.forging.item;

import java.util.List;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.Quality;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalStats;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.level.Level;

/**
 * Forged bows and crossbows (Archery Bench). Their metal decides:
 * - power: arrow damage x (1 + 8% per metal level) and a bit more with quality;
 * - draw speed (bows): +6% per metal level;
 * - durability: the metal's durability x 0.8.
 */
public final class ForgedBows {
    /** Sets the metal, quality and numbers of a freshly assembled bow or crossbow. */
    public static void apply(ItemStack stack, Metal metal, int purity, HolderLookup.Provider registries) {
        MetalStats stats = ForgedStats.stats(registries, metal);
        stack.set(ModDataComponents.CAST_METAL.get(), metal);
        stack.set(ModDataComponents.PURITY.get(), purity);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(metal.color())));
        if (stats != null) {
            stack.set(DataComponents.MAX_DAMAGE, (int) Math.max(50, Math.round(stats.durability() * 0.8 * Quality.of(purity).durability())));
            stack.set(DataComponents.ENCHANTABLE, new Enchantable(stats.enchantability()));
        }
    }

    public static float power(ItemStack bow, Level level) {
        Metal metal = bow.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 1F;
        int metalLevel = ForgedStats.metalLevel(level.registryAccess(), metal);
        return (float) (1 + 0.08 * metalLevel + Quality.of(bow.getOrDefault(ModDataComponents.PURITY.get(), 0)).statBonus());
    }

    public static float drawSpeed(ItemStack bow, Level level) {
        Metal metal = bow.get(ModDataComponents.CAST_METAL.get());
        return metal == null ? 1F : 1 + 0.06F * ForgedStats.metalLevel(level.registryAccess(), metal);
    }

    /** Makes the arrow hit harder by the bow's power (forged arrows keep their own metal bonus). */
    public static Projectile boost(Projectile projectile, ItemStack bow, Level level) {
        if (projectile instanceof AbstractArrow arrow) {
            double base = arrow instanceof ForgedArrowEntity forged ? forged.forgedDamage() : 2.0;
            arrow.setBaseDamage(base * power(bow, level));
        }
        return projectile;
    }

    public static Component name(ItemStack stack, String descriptionId, Component fallback) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        return metal == null ? fallback : Component.translatable(descriptionId + ".named", CastPieces.metalName(metal));
    }

    /** The draw time a bow "feels": a faster bow reaches full power sooner. */
    public static int fasterRemaining(int useDuration, int remaining, float speed) {
        int held = useDuration - remaining;
        return useDuration - Math.round(held * speed);
    }

    private ForgedBows() {}
}
