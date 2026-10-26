package com.metallurgia.forge;

import net.minecraft.util.StringRepresentable;

/**
 * Where a forge hearth sits: alone (a 1x1 forge, or part of no bed), or one of the nine places of a
 * 3x3 bed of hearths joined into one forge. Each part has its own model (the stone rim only on the
 * outside, the floor one piece across the nine) and knows where the center is.
 */
public enum BedPart implements StringRepresentable {
    SINGLE("single", 0, 0),
    NORTH_WEST("north_west", -1, -1), NORTH("north", 0, -1), NORTH_EAST("north_east", 1, -1),
    WEST("west", -1, 0), CENTER("center", 0, 0), EAST("east", 1, 0),
    SOUTH_WEST("south_west", -1, 1), SOUTH("south", 0, 1), SOUTH_EAST("south_east", 1, 1);

    private final String name;
    /** Offset of this part from the center of its bed. */
    public final int dx, dz;

    BedPart(String name, int dx, int dz) {
        this.name = name;
        this.dx = dx;
        this.dz = dz;
    }

    public boolean formed() {
        return this != SINGLE;
    }

    /** The part at this offset from the center (-1..1 each). */
    public static BedPart at(int dx, int dz) {
        for (BedPart part : values()) if (part != SINGLE && part.dx == dx && part.dz == dz) return part;
        throw new IllegalArgumentException(dx + "," + dz);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
