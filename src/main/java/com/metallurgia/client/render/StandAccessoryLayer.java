package com.metallurgia.client.render;
import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.client.AccessoryVisuals;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
/** Purely visual display: a look (hair, cape or wings) put in a mannequin's off hand is worn by it. */
public final class StandAccessoryLayer extends RenderLayer<ArmorStandRenderState,ArmorStandArmorModel> {
 private final AccessoryVisuals visuals=new AccessoryVisuals();
 public StandAccessoryLayer(RenderLayerParent<ArmorStandRenderState,ArmorStandArmorModel> parent){super(parent);}
 @Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,ArmorStandRenderState state,float yRot,float xRot){
  if(state.isInvisible||Minecraft.getInstance().level==null)return;
  var accessory=state.mainArm==HumanoidArm.RIGHT?state.leftHandItemStack:state.rightHandItemStack;
  if(!(accessory.getItem()instanceof AccessoryItem item))return;
  pose.pushPose();pose.translate(0,1.501,0);pose.scale(-1,-1,1);
  var dyed=accessory.get(DataComponents.DYED_COLOR);
  visuals.draw(item.effect(),pose,collector,light,state,dyed==null?item.effect().defaultDyeColor():dyed.rgb());
  pose.popPose();
 }
}
