package com.metallurgia.forge;

import com.metallurgia.registry.ModBlocks;

import net.minecraft.world.level.block.Block;

/**
 * The three crucible sizes: the small one for tools and short blades (fits the 1x1 forge), the
 * medium one for big weapons, the large one for armor plates and blocks.
 *
 * @param capacity how much metal it holds, in mB (90 = one ingot)
 * @param heating  how fast it follows the heat of the forge (a big crucible has more mass)
 * @param width    outer width in pixels (the height is about the same), for its shape and drawing
 */
public enum CrucibleSize {
    SMALL("small", 270, 1.0F, 6),
    MEDIUM("medium", 540, 0.75F, 9),
    LARGE("large", 1080, 0.5F, 12);

    public final String id;
    public final int capacity;
    public final float heating;
    public final int width;

    CrucibleSize(String id, int capacity, float heating, int width) {
        this.id = id;
        this.capacity = capacity;
        this.heating = heating;
        this.width = width;
    }

    /** Outer height in pixels. */
    public int height() {
        return width + 1;
    }

    public Block block() {
        return switch (this) {
            case SMALL -> ModBlocks.SMALL_CRUCIBLE.get();
            case MEDIUM -> ModBlocks.MEDIUM_CRUCIBLE.get();
            case LARGE -> ModBlocks.LARGE_CRUCIBLE.get();
        };
    }
}
