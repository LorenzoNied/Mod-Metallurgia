package com.metallurgia.mixin.client;
import com.metallurgia.client.mesh.ArmorSkinCoverage;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Client skin appearance only; equipment, attributes and entity state are unchanged. */
@Mixin(PlayerModel.class)
public abstract class PlayerArmorCoverageMixin {
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",at=@At("TAIL"))
    private void metallurgia$coveredSkin(AvatarRenderState state,CallbackInfo ci){ArmorSkinCoverage.apply((PlayerModel)(Object)this,state);}
}
