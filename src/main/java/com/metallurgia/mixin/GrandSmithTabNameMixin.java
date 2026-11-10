package com.metallurgia.mixin;

import com.metallurgia.forging.Achievements;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In the player list (Tab), a Grand Smith shows with the title too. */
@Mixin(ServerPlayer.class)
public class GrandSmithTabNameMixin {
    @Inject(method = "getTabListDisplayName", at = @At("RETURN"), cancellable = true)
    private void metallurgia$grandSmithTab(CallbackInfoReturnable<Component> cir) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (Achievements.isGrandSmith(self)) cir.setReturnValue(self.getDisplayName());
    }
}
