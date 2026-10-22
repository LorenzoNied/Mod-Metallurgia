package com.metallurgia.furnace;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Data attached to an item (data map "metallurgia:furnace_fuel") saying it can feed
 * the firebox. File: data/metallurgia/data_maps/item/furnace_fuel.json.
 *
 * @param temperature the furnace heats up to this temperature (°C) while it burns
 * @param burnTime    how long one item burns, in ticks (20 ticks = 1 second)
 */
public record FurnaceFuel(int temperature, int burnTime) {
    public static final Codec<FurnaceFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, 10000).fieldOf("temperature").forGetter(FurnaceFuel::temperature),
            Codec.intRange(1, 1_000_000).fieldOf("burn_time").forGetter(FurnaceFuel::burnTime)
    ).apply(instance, FurnaceFuel::new));
}
