package com.metallurgia.casting;

import com.metallurgia.config.FurnaceConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Heat of a freshly cast piece (Data Component "metallurgia:heat").
 * Instead of changing the item every tick, it stores WHEN the piece solidified and how
 * hot it was; the current temperature is calculated from the clock whenever needed.
 *
 * @param castTime          game time (ticks) when the piece solidified; a reheated piece puts it a little in the
 *                          future, and keeps its full heat until then
 * @param startTemperature  temperature at that moment (the metal's melting point), °C
 */
public record Heat(long castTime, int startTemperature) {
    public static final Codec<Heat> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("cast_time").forGetter(Heat::castTime),
            Codec.INT.fieldOf("start_temperature").forGetter(Heat::startTemperature)
    ).apply(instance, Heat::new));
    public static final StreamCodec<ByteBuf, Heat> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, Heat::castTime,
            ByteBufCodecs.VAR_INT, Heat::startTemperature,
            Heat::new);

    /** Cools linearly from the start temperature to the ambient temperature over coolTicks. */
    public int temperature(long gameTime) {
        int ambient = FurnaceConfig.AMBIENT_TEMPERATURE.get();
        double progress = Math.min(1.0, Math.max(0, gameTime - castTime) / (double) FurnaceConfig.COOL_TICKS.get());
        return (int) Math.round(startTemperature - (startTemperature - ambient) * progress);
    }

    public boolean isCold(long gameTime) {
        return gameTime - castTime >= FurnaceConfig.COOL_TICKS.get();
    }
}
