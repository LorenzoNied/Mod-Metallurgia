package com.metallurgia.forging;

import java.util.List;

import com.metallurgia.config.FurnaceConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Quality tiers of a forged piece, decided by its purity (0-100%).
 * Purity limits and the bonuses of each tier come from the config (metallurgia-furnace.toml).
 */
public enum Quality {
    RUSTIC(ChatFormatting.GRAY),
    COMMON(ChatFormatting.WHITE),
    GOOD(ChatFormatting.GREEN),
    EXCELLENT(ChatFormatting.AQUA),
    MASTERWORK(ChatFormatting.LIGHT_PURPLE);

    private final ChatFormatting color;

    Quality(ChatFormatting color) {
        this.color = color;
    }

    public static Quality of(int purity) {
        List<? extends Integer> limits = FurnaceConfig.QUALITY_THRESHOLDS.get();
        Quality quality = RUSTIC;
        for (int i = 0; i < limits.size() && i < 4; i++) {
            if (purity >= limits.get(i)) quality = values()[i + 1];
        }
        return quality;
    }

    /** Durability multiplier (x0.8 to x1.6 by default). */
    public double durability() {
        return value(FurnaceConfig.QUALITY_DURABILITY.get(), 1.0);
    }

    /** Bonus applied to damage, mining speed and protection (-0.1 to +0.15 by default). */
    public double statBonus() {
        return value(FurnaceConfig.QUALITY_STATS.get(), 0.0);
    }

    private double value(List<? extends Double> list, double fallback) {
        return ordinal() < list.size() ? list.get(ordinal()) : fallback;
    }

    public Component displayName() {
        return Component.translatable("quality.metallurgia." + name().toLowerCase()).withStyle(color);
    }
}
