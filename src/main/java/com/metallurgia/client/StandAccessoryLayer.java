package com.metallurgia.client;
import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
/** Purely visual accessory display: put an accessory in a mannequin's off hand. */
public final class StandAccessoryLayer extends RenderLayer<ArmorStandRenderState,ArmorStandArmorModel> {
 private final AccessoryVisuals visuals=new AccessoryVisuals();
 public StandAccessoryLayer(RenderLayerParent<ArmorStandRenderState,ArmorStandArmorModel> parent){super(parent);}
 @Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,ArmorStandRenderState state,float yRot,float xRot){
  if(state.isInvisible||Minecraft.getInstance().level==null)return;
  var accessory=state.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT?state.leftHandItemStack:state.rightHandItemStack;
  if(!(accessory.getItem()instanceof AccessoryItem item))return;
  Metal metal=state.headEquipment.get(ModDataComponents.CAST_METAL.get());
  if(metal==null)metal=state.chestEquipment.get(ModDataComponents.CAST_METAL.get());
  if(metal==null)metal=Metal.ETHEREAL_CRYSTAL;
  pose.pushPose();pose.translate(0,1.501,0);pose.scale(-1,-1,1);
  var dyed=accessory.get(net.minecraft.core.component.DataComponents.DYED_COLOR);
  visuals.draw(item.effect(),pose,collector,light,state,metal,0xFF000000|AccessoryVisuals.brighten(metal.color()),state.ageInTicks,true,dyed==null?item.effect().defaultDyeColor():dyed.rgb());
  pose.popPose();
 }
}
