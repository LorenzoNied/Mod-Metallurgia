package com.metallurgia.forging;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Temper colors. After quenching, a piece slowly changes color (every {@link #STEP_TICKS} ticks):
 * straw -> bronze -> purple -> blue. Right-clicking it locks the color. Harder colors give more
 * damage (and armor, mining speed) but less durability; softer ones the opposite. A piece that is
 * never locked ends up blue.
 */
public enum Temper implements StringRepresentable {
    STRAW("straw", 0xE8C860, 0.08, -0.15),
    BRONZE("bronze", 0xC07838, 0.04, -0.05),
    PURPLE("purple", 0x8A50B0, 0.0, 0.05),
    BLUE("blue", 0x3A68D8, -0.04, 0.15);

    public static final Codec<Temper> CODEC = StringRepresentable.fromEnum(Temper::values);
    public static final StreamCodec<ByteBuf, Temper> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], Temper::ordinal);
    /** Ticks each color lasts (5 seconds). */
    public static final int STEP_TICKS = 100;

    private final String id;
    private final int color;
    private final double statBonus;
    private final double durabilityBonus;

    Temper(String id, int color, double statBonus, double durabilityBonus) {
        this.id = id;
        this.color = color;
        this.statBonus = statBonus;
        this.durabilityBonus = durabilityBonus;
    }

    /** The color a piece quenched at startTime has now. */
    public static Temper at(long startTime, long now) {
        long step = Math.max(0, (now - startTime) / STEP_TICKS);
        return values()[(int) Math.min(values().length - 1, step)];
    }

    public int color() {
        return color;
    }

    /** Added to the stat multiplier (damage, armor, mining speed): +0.08 = +8%. */
    public double statBonus() {
        return statBonus;
    }

    /** Added to the durability multiplier. */
    public double durabilityBonus() {
        return durabilityBonus;
    }

    public Component displayName() {
        return Component.translatable("temper.metallurgia." + id).withStyle(style -> style.withColor(TextColor.fromRgb(color)));
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
