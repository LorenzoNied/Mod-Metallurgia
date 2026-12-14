package com.metallurgia.forging.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/** Uses the actual 26.3 iron-spear initializer, including both native attacks and poses. */
public final class NativeLance {
    public static final float ATTACK_DURATION = 0.95F;

    private NativeLance() {}

    public static Item.Properties configure(Item.Properties properties) {
        // Exact arguments used by Items.IRON_SPEAR in the target game version.
        // ForgedStats supplies the metal/quality damage and durability afterwards.
        return properties.spear(ToolMaterial.IRON, ATTACK_DURATION, 0.95F, 0.6F,
                2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F)
                // Keep Metallurgia's existing forged repair workflow for every material.
                .component(DataComponents.REPAIRABLE, null);
    }
}
