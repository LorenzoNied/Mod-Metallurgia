package com.metallurgia.client.render;

import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.client.AccessoryVisuals;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;

/** Draws the looks a player wears (hair, cape and wings), in their dye color. */
public class AccessoryLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private final AccessoryVisuals visuals=new AccessoryVisuals();
    public AccessoryLayer(RenderLayerParent<AvatarRenderState,PlayerModel> renderer){super(renderer);}
    @Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,AvatarRenderState state,float yRot,float xRot){
        if(state.isInvisible||Minecraft.getInstance().level==null)return;
        if(!(Minecraft.getInstance().level.getEntity(state.id)instanceof Player player))return;
        var effects=Accessories.active(player);
        if(effects.isEmpty())return;
        pose.pushPose();pose.translate(0,1.501,0);pose.scale(-1,-1,1);
        for(AccessoryEffect effect:effects){
            pose.pushPose();
            var dyed=Accessories.stackFor(player,effect).get(DataComponents.DYED_COLOR);
            visuals.draw(effect,pose,collector,light,state,dyed==null?effect.defaultDyeColor():dyed.rgb());
            pose.popPose();
        }
        pose.popPose();
    }
}
