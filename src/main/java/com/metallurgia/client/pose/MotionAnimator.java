package com.metallurgia.client.pose;
import java.util.*;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

import org.joml.Quaternionf;
import org.joml.Vector3f;
/** Equal motions share their trigonometry; scratch rotations are reused for every part. */
public final class MotionAnimator {
 private record Motion(String axis,float amplitude,float speed,float phase) { }
 private record Entry(ModelPart part,PartPose rest,Quaternionf rotation) { }
 private final boolean effect;
 public MotionAnimator(){this(false);}
 public MotionAnimator(boolean effect){this.effect=effect;}
 private final Map<Motion,List<Entry>> groups=new LinkedHashMap<>();
 private final Quaternionf motionRotation=new Quaternionf(),combined=new Quaternionf();private final Vector3f angles=new Vector3f();
 public void add(ModelPart part,String axis,float amplitude,float speed,float phase){var rest=part.getInitialPose();groups.computeIfAbsent(new Motion(axis,amplitude,speed,phase),k->new ArrayList<>()).add(new Entry(part,rest,new Quaternionf().rotationZYX(rest.zRot(),rest.yRot(),rest.xRot())));}
 public void apply(float age){for(var group:groups.entrySet()){
  var m=group.getKey();float a=age*m.speed()+m.phase(),value=(float)Math.sin(a)*m.amplitude();
  if(m.axis().equals("wing")||m.axis().equals("spin")||m.axis().equals("crown")||m.axis().equals("wheel")){
   float angle=m.axis().equals("wing")?value:a;if(m.axis().equals("wheel"))motionRotation.rotationZ(angle);else motionRotation.rotationY(angle);
   for(var e:group.getValue()){combined.set(motionRotation).mul(e.rotation()).getEulerAnglesZYX(angles);e.part().setRotation(angles.x,angles.y,angles.z);if(m.axis().equals("crown"))e.part().y=e.rest().y()+(effect?(float)Math.sin(age*.038F+m.phase())*.6F:(float)Math.sin(age*.028F)*m.amplitude());}
  }else for(var e:group.getValue())switch(m.axis()){
   case "orbit"->{e.part().x+=(float)Math.cos(a)*m.amplitude();e.part().z+=(float)Math.sin(a)*m.amplitude();e.part().y+=(float)Math.sin(a*2)*.3F;}
   case "float"->e.part().y+=value;case "x"->e.part().xRot+=value;case "y"->e.part().yRot+=value;case "z"->e.part().zRot+=value;default->{}
  }
 }}
}
