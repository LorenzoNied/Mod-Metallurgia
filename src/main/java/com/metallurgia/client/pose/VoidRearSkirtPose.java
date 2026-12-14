package com.metallurgia.client.pose;
import java.util.List;

import net.minecraft.client.model.geom.ModelPart;

import org.joml.Quaternionf;
import org.joml.Vector3f;
/** The lower fauld hinges at its fixed waist seam; the belt bridges remain attached. */
public final class VoidRearSkirtPose {
 private static final Quaternionf SWING=new Quaternionf(),REST=new Quaternionf(),RESULT=new Quaternionf();
 private static final Vector3f POINT=new Vector3f(),ANGLES=new Vector3f();
 public static void apply(List<ModelPart> plates,ModelPart rightLeg,ModelPart leftLeg){
  if(plates.isEmpty())return;
  float stride=Math.max(Math.abs(rightLeg.xRot),Math.abs(leftLeg.xRot));
  SWING.rotationX(Math.min(1.45F,.18F+stride*1.2F));
  for(var plate:plates){
   POINT.set(plate.x,plate.y+.1F,plate.z-3.9F);SWING.transform(POINT);
   plate.setPos(POINT.x,POINT.y-.1F,POINT.z+3.9F);
   REST.rotationZYX(plate.zRot,plate.yRot,plate.xRot);RESULT.set(SWING).mul(REST).getEulerAnglesZYX(ANGLES);plate.setRotation(ANGLES.x,ANGLES.y,ANGLES.z);
  }
 }
 private VoidRearSkirtPose(){}
}
