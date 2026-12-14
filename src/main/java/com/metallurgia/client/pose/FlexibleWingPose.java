package com.metallurgia.client.pose;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.player.Player;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
/** Connected wing bends share one smooth flight sample across solid, dyed and emissive passes. */
public final class FlexibleWingPose {
 public record Joint(ModelPart part,int side,int segment) { }
 private static final class Blend {
  float age=-1,amount;boolean flying;
  final float[] x=new float[3],y=new float[3],z=new float[3];
 }
 private static final Int2ObjectOpenHashMap<Blend> CACHE=new Int2ObjectOpenHashMap<>();
 private static Object world;
 private static final Blend PREVIEW=new Blend();
 public static void apply(List<Joint> joints,HumanoidRenderState state){
  if(joints.isEmpty())return;var b=sample(state);
  for(var j:joints){int k=j.segment();j.part().setRotation(b.x[k],b.y[k]*j.side(),b.z[k]*j.side());}
 }
 private static Blend sample(HumanoidRenderState state){
  var level=Minecraft.getInstance().level;
  if(world!=level){CACHE.clear();world=level;}
  boolean flying=state.isFallFlying;
  int actorId=state instanceof AvatarRenderState avatar?avatar.id:-1;
  if(level!=null&&actorId>=0&&level.getEntity(actorId) instanceof Player p)flying|=p.getAbilities().flying;
  var b=actorId<0?PREVIEW:CACHE.get(actorId);
  if(b==null){if(CACHE.size()>=512)CACHE.remove(CACHE.keySet().iterator().nextInt());b=new Blend();CACHE.put(actorId,b);}
  if(b.age==state.ageInTicks&&b.flying==flying)return b;
  float target=flying?1:0;
  if(state.isFallFlying&&state instanceof AvatarRenderState avatar)target=Math.max(.15F,avatar.fallFlyingScale());
  float dt=b.age<0?0:Math.max(0,Math.min(4,state.ageInTicks-b.age));
  if(b.age<0||state.ageInTicks<b.age)b.amount=target;
  else b.amount+=Math.max(-dt*.13F,Math.min(dt*.13F,target-b.amount));
  b.age=state.ageInTicks;b.flying=flying;
  for(int k=0;k<3;k++){
   // Elbow and wrist fold in three dimensions; the tip trails the root with a delayed elastic twist.
   float wave=(float)Math.sin(state.ageInTicks*.115F-k*.62F),idle=(float)Math.sin(state.ageInTicks*.032F-k*.27F);
   float sweep=k==0?-.08F:k==1?-.22F:-.48F;
   float twist=k==0?.08F:k==1?.20F:.43F;
   float lift=k==0?-.05F:k==1?.12F:-.23F;
   b.x[k]=b.amount*(twist+wave*(.025F+k*.035F));
   b.y[k]=idle*(.018F+k*.012F)*(1-b.amount)+b.amount*(sweep+wave*(.025F+k*.045F));
   b.z[k]=b.amount*(lift+(float)Math.sin(state.ageInTicks*.115F-k*.74F)*(.035F+k*.025F));

  }
  return b;
 }
}
