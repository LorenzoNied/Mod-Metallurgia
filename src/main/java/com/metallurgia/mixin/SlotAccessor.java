package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.inventory.Slot;

/** Lets the creative inventory move the accessory slots (vanilla would put them over the hotbar). */
@Mixin(Slot.class)
public interface SlotAccessor {
    @Mutable
    @Accessor("x")
    void metallurgia$setX(int x);

    @Mutable
    @Accessor("y")
    void metallurgia$setY(int y);
}
