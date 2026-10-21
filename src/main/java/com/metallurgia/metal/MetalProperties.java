package com.metallurgia.metal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Balancing values of a metal, loaded from JSON files in
 * data/metallurgia/metallurgia/metal/&lt;metal&gt;.json (one file per metal).
 * A datapack can override any file to change the numbers without recompiling.
 *
 * @param meltingPoint melting point in degrees Celsius
 * @param furnaceLevel minimum furnace level (1 to 5) able to melt it
 */
public record MetalProperties(int meltingPoint, int furnaceLevel) {
    // A Codec describes how to convert this record to/from JSON (and network data).
    public static final Codec<MetalProperties> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, 10000).fieldOf("melting_point").forGetter(MetalProperties::meltingPoint),
            Codec.intRange(1, 5).fieldOf("furnace_level").forGetter(MetalProperties::furnaceLevel)
    ).apply(instance, MetalProperties::new));
}
