package com.metallurgia.forge;

import net.minecraft.world.item.ItemStack;

/** Something a crucible can sit in: a hearth (small ones), the heating slab, the grill, the ground. */
public interface CrucibleHolder {
    /** The crucible held, or EMPTY. */
    ItemStack crucible();

    /** Puts a crucible in (EMPTY takes it out); saves and updates the clients. */
    void setCrucible(ItemStack crucible);

    /** Whether this crucible fits here (the 1x1 hearth only takes the small one). */
    boolean fits(ItemStack crucible);
}
