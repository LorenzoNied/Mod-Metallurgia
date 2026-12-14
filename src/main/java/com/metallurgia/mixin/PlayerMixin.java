package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.ForgedKind;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/**
 * Vanilla sweeps with every item in the "minecraft:swords" tag. Forged weapons are all in that tag
 * (to take sword enchantments), but only the long sword, katana, greatsword and glaive sweep.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "isSweepAttack", at = @At("HEAD"), cancellable = true)
    private void metallurgia$onlySomeForgedWeaponsSweep(boolean fullStrength, boolean critical, boolean knockback, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ForgedItem forged) {
            ForgedKind kind = forged.kind();
            if (kind != ForgedKind.LONGSWORD && kind != ForgedKind.KATANA && kind != ForgedKind.GREATSWORD && kind != ForgedKind.GLAIVE
                    && kind != ForgedKind.SCYTHE && kind != ForgedKind.DOUBLE_BLADE) {
                cir.setReturnValue(false);
            }
        }
    }
}
