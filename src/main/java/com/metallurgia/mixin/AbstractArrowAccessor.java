package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

/** Lets forged arrows without an element pierce creatures (the game only sets it from the Piercing enchantment). */
@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {
    @Invoker("setPierceLevel")
    void metallurgia$setPierceLevel(byte level);
}
