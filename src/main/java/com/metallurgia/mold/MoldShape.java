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
 * @param amount   how much molten metal (mB) fills the mold; 90 = one ingot
 * @param order    position in the shaping table list (lower comes first)
 * @param pieces   how many pieces one cast makes: more than 1 for small pieces (wire, mail rings), which come out finished
 */
public record MoldShape(int clayCost, int amount, int order, int pieces) {
    /** A mold that makes one piece. */
    public MoldShape(int clayCost, int amount, int order) {
        this(clayCost, amount, order, 1);
    }

    /** The metal in one piece (mB): what melting it gives back. */
    public int amountPerPiece() {
        return amount / pieces;
    }

    public static final Codec<MoldShape> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 64).fieldOf("clay_cost").forGetter(MoldShape::clayCost),
            Codec.intRange(1, 100_000).fieldOf("amount").forGetter(MoldShape::amount),
            Codec.INT.optionalFieldOf("order", 1000).forGetter(MoldShape::order),
            Codec.intRange(1, 64).optionalFieldOf("pieces", 1).forGetter(MoldShape::pieces)
    ).apply(instance, MoldShape::new));
}
