package com.metallurgia.skill;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Effects that armor, gems, accessories and tools keep on while worn or held. They are checked every second (20 ticks);
 * giving the effect again each time sent the player an effect packet every second for each one, so it is only renewed
 * when it is running out.
 */
public final class PassiveEffects {
    private PassiveEffects() {}

    /**
     * Gives the effect (ambient, no particles, with icon), unless our own copy still has time left or a stronger one is on
     * (two sources of one effect, e.g. Strength III of a valorite set and Strength I of its couragite, would swap every second).
     */
    public static void keep(LivingEntity entity, Holder<MobEffect> effect, int ticks, int amplifier) {
        MobEffectInstance current = entity.getEffect(effect);
        if (current != null && current.getAmplifier() > amplifier) return;
        // More than one check (20 ticks) of margin; night vision stays above 200 ticks, where its screen starts to blink.
        int renewBelow = effect == MobEffects.NIGHT_VISION ? 220 : 25;
        if (current != null && current.isAmbient() && current.getAmplifier() == amplifier && current.getDuration() > renewBelow) return;
        entity.addEffect(new MobEffectInstance(effect, ticks, amplifier, true, false, true));
    }
}
