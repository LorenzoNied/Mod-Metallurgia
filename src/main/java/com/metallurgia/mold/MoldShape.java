package com.metallurgia.mold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * A shape a mold can have (ingot, katana blade...), loaded from
 * data/&lt;namespace&gt;/metallurgia/mold_shape/&lt;shape&gt;.json.
 * Adding a JSON file there adds a new shape to the shaping table, no code needed.
 * The shape's name is translated with the key "mold_shape.&lt;namespace&gt;.&lt;shape&gt;".
 *
 * @param clayCost how many clay balls the shaping table consumes to make it
 * @param order    position in the shaping table list (lower comes first)
 */
public record MoldShape(int clayCost, int order) {
    public static final Codec<MoldShape> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 64).fieldOf("clay_cost").forGetter(MoldShape::clayCost),
            Codec.INT.optionalFieldOf("order", 1000).forGetter(MoldShape::order)
    ).apply(instance, MoldShape::new));
}
