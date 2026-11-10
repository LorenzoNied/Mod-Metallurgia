package com.metallurgia.mixin;

import com.metallurgia.forging.Achievements;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A Grand Smith's name carries the title, in gold: in chat and over the head. */
@Mixin(Player.class)
public class GrandSmithTitleMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void metallurgia$grandSmithTitle(CallbackInfoReturnable<Component> cir) {
        if (Achievements.isGrandSmith((Player) (Object) this)) cir.setReturnValue(Achievements.title().copy().append(cir.getReturnValue()));
    }
}
