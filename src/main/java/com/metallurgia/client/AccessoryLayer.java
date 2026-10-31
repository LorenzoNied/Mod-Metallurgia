package com.metallurgia.client;

import java.util.Set;
import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Approved voxel accessory appearances. Existing accessory powers, timings and slots are unchanged. */
public class AccessoryLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private final AccessoryVisuals visuals=new AccessoryVisuals();
    public AccessoryLayer(RenderLayerParent<AvatarRenderState,PlayerModel> renderer){super(renderer);}
    @Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,AvatarRenderState state,float yRot,float xRot){
        if(state.isInvisible||Minecraft.getInstance().level==null)return;
        if(!(Minecraft.getInstance().level.getEntity(state.id)instanceof Player player))return;
        Set<AccessoryEffect> effects=Accessories.active(player);Metal metal=Accessories.metal(player);
        if(effects.isEmpty())return;
        if(metal==null)metal=Metal.IRON;
        int color=0xFF000000|AccessoryVisuals.brighten(metal.color());float t=state.ageInTicks;
        pose.pushPose();pose.translate(0,1.501,0);pose.scale(-1,-1,1);
        for(AccessoryEffect effect:effects){pose.pushPose();var dyed=Accessories.stackFor(player,effect).get(net.minecraft.core.component.DataComponents.DYED_COLOR);visuals.draw(effect,pose,collector,light,state,metal,color,t,false,dyed==null?effect.defaultDyeColor():dyed.rgb());pose.popPose();}
        pose.popPose();
    }
}
