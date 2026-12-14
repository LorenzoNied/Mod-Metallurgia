package com.metallurgia.client.pose;
import java.util.List;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
/** Connected cloth hinges: the shoulder attachment stays fixed while gait travels down the hem. */
final class CapeClothPose {
 private static final Matrix4f[] DELTA={new Matrix4f(),new Matrix4f(),new Matrix4f(),new Matrix4f()};
 private static final Quaternionf[] TURN={new Quaternionf(),new Quaternionf(),new Quaternionf(),new Quaternionf()};
 private static final Vector3f POINT=new Vector3f(),PIVOT=new Vector3f(),ANGLES=new Vector3f();
 private static final Quaternionf ROTATION=new Quaternionf(),COMBINED=new Quaternionf();
 private static final float[] Y={1,8.2F,15.4F,19.7F},Z={4.2F,5.35F,6.65F,7.45F};
 static int segment(CosmeticFitPose.Node node){
  String n=node.name();if(!node.parent().equals("body")||n.contains("fixed_")||n.contains("clasp")||n.contains("mount")||n.contains("fur")||n.contains("adaptive_link")||n.contains("bridge")||n.contains("hinge"))return -1;
  if(n.contains("cape_V_"))return 3;
  return node.centerY()>=15.4F?2:node.centerY()>=8.2F?1:0;
 }
 static void apply(List<CosmeticFitPose.Node> nodes,HumanoidRenderState state,float anchor,float fold,float minZ){
  apply(nodes,state,anchor,fold,minZ,false);
 }
 static void apply(List<CosmeticFitPose.Node> nodes,HumanoidRenderState state,float anchor,float fold,float minZ,boolean fitted){
  float speed=Math.min(1,Math.abs(state.walkAnimationSpeed)*2.5F);
  float gait=state.ageInTicks*.48F,wind=state.ageInTicks*.055F,s=(float)Math.sin(fold),c=(float)Math.cos(fold);
  DELTA[0].identity();TURN[0].identity();
  for(int k=1;k<4;k++){
   float x=(fitted?0:.012F*k)+speed*(.035F+k*.012F+(.024F+k*.009F)*(float)Math.sin(gait-k*.65F));
   x+=(float)Math.sin(wind-k*.8F)*(fitted?.001F:.004F)*(state.isFallFlying?2:1);
   float sway=speed*.018F*(float)Math.sin(gait*.5F-k*.9F);
   float hinge=fitted?3:1,y=Y[k]-hinge,z=(fitted?4.1F+Math.max(0,Y[k]-3)*.1F:Z[k])-minZ;PIVOT.set(0,hinge+y*c-z*s,anchor+y*s+z*c);
   DELTA[k].set(DELTA[k-1]).translate(PIVOT).rotateX(x).rotateZ(sway).translate(-PIVOT.x,-PIVOT.y,-PIVOT.z);
   DELTA[k].getUnnormalizedRotation(TURN[k]);
  }
  for(var node:nodes){int k=segment(node);if(k<=0)continue;ModelPart p=node.part();
   POINT.set(p.x,p.y,p.z);DELTA[k].transformPosition(POINT);p.setPos(POINT.x,POINT.y,POINT.z);
   ROTATION.rotationZYX(p.zRot,p.yRot,p.xRot);COMBINED.set(TURN[k]).mul(ROTATION).getEulerAnglesZYX(ANGLES);p.setRotation(ANGLES.x,ANGLES.y,ANGLES.z);
  }
 }
 private CapeClothPose(){}
}
