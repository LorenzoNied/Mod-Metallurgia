package com.metallurgia.client;
import java.util.*;
import com.google.gson.*;
import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.*;
import com.metallurgia.forging.ForgedItem;
import com.metallurgia.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
/** Reuses armor envelopes and transforms only clothing positions: texture pixels are never scaled. */
final class CosmeticFitPose {
 record Node(ModelPart part,String parent,String name,float centerY,float centerZ,int linkSide,int linkIndex) { }
 private record Box(float[] min,float[] max) { }
 private record Support(float top,float back,float[] front) {
  float at(float y){float i=Math.max(0,Math.min(front.length-1,y+12));int a=(int)i,b=Math.min(front.length-1,a+1);return front[a]+(front[b]-front[a])*(i-a);}
 }
 private record Profile(Map<String,Map<String,Box>> slots,Map<String,Support> support) { }
 private static final Support BARE_SUPPORT=new Support(-2,2,createFront());
 private static boolean initialized;
 private static final Map<String,Map<String,Profile>> PROFILES=new HashMap<>();
 private static final it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap BACK_CACHE=new it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap();
 private static final EquipmentSlot[] EQUIPMENT={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 private static final Matrix4f BODY_INVERSE=new Matrix4f(),TRANSFORM=new Matrix4f();
 private static final Quaternionf ROTATION=new Quaternionf();
 private static final Vector3f POINT=new Vector3f();
 static final float DRAPE_ANGLE=.14F;
 private static final float DRAPE_SIN=(float)Math.sin(DRAPE_ANGLE),DRAPE_COS=(float)Math.cos(DRAPE_ANGLE);
 private static final Vector3f[] CORNERS=new Vector3f[8];
 static{for(int i=0;i<8;i++)CORNERS[i]=new Vector3f();}
 private static float[] createFront(){float[] a=new float[26];Arrays.fill(a,-2);return a;}
 static void ensureLoaded(ResourceManager resources){if(!initialized)reload(resources);}
 static void reload(ResourceManager resources){
  PROFILES.clear();BACK_CACHE.clear();initialized=true;
  try(var reader=resources.getResource(Identifier.parse("metallurgia:armor_fit_profiles.json")).orElseThrow().openAsReader()){
   var materials=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("materials");
   for(var metal:materials.entrySet()){
    Map<String,Profile> variants=new HashMap<>();
    for(var mode:metal.getValue().getAsJsonObject().entrySet()){
     Map<String,Map<String,Box>> slots=new HashMap<>();var value=mode.getValue().getAsJsonObject();
     for(var slot:value.getAsJsonObject("slots").entrySet()){
      Map<String,Box> parts=new HashMap<>();for(var part:slot.getValue().getAsJsonObject().entrySet()){
       var a=part.getValue().getAsJsonArray();parts.put(part.getKey(),new Box(vector(a.get(0).getAsJsonArray()),vector(a.get(1).getAsJsonArray())));
      }slots.put(slot.getKey(),Map.copyOf(parts));
     }
     Map<String,Support> support=new HashMap<>();for(var part:value.getAsJsonObject("support").entrySet()){
      var o=part.getValue().getAsJsonObject();var a=o.getAsJsonArray("front");float[] front=new float[a.size()];for(int i=0;i<front.length;i++)front[i]=a.get(i).getAsFloat();support.put(part.getKey(),new Support(o.get("top").getAsFloat(),o.get("back").getAsFloat(),front));
     }variants.put(mode.getKey(),new Profile(Map.copyOf(slots),Map.copyOf(support)));
    }PROFILES.put(metal.getKey(),Map.copyOf(variants));
   }Metallurgia.LOGGER.info("COSMETIC_FIT_PROFILES_LOADED materials={}",PROFILES.size());
  }catch(Exception e){Metallurgia.LOGGER.warn("Could not load cosmetic armor fit profiles; using bare-player envelope",e);}
 }
 private static float[] vector(JsonArray a){return new float[]{a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat()};}
 private static Profile profile(ItemStack stack){
  var metal=stack.get(ModDataComponents.CAST_METAL.get());if(metal==null)return null;
  var modes=PROFILES.get(metal.id());if(modes==null)return null;
  boolean mail=stack.getItem() instanceof ForgedItem f&&f.kind().isMail();return modes.get(mail?"mail":"plate");
 }
 private static Profile source(String metal){var variants=PROFILES.get(metal);return variants==null?null:variants.get("plate");}
 private static Support support(Profile p,String part){return p==null?BARE_SUPPORT:p.support().getOrDefault(part,BARE_SUPPORT);}
 private static ItemStack equipped(HumanoidRenderState state,EquipmentSlot slot){return switch(slot){case HEAD->state.headEquipment;case CHEST->state.chestEquipment;case LEGS->state.legsEquipment;case FEET->state.feetEquipment;default->ItemStack.EMPTY;};}
 private static ModelPart bone(HumanoidModel<?> model,ModelPart waist,String name){if(name.contains("#"))name=name.substring(0,name.indexOf('#'));if(name.startsWith("covered_"))name=name.substring(8);if(name.startsWith("banner_"))name=name.substring(7);return switch(name){case "head"->model.head;case "body"->model.body;case "waist"->waist;case "right_arm"->model.rightArm;case "left_arm"->model.leftArm;case "right_leg"->model.rightLeg;default->model.leftLeg;};}
 private static Matrix4f matrix(Matrix4f out,ModelPart part){
  ROTATION.rotationZYX(part.zRot,part.yRot,part.xRot);return out.translationRotateScale(part.x,part.y,part.z,ROTATION.x,ROTATION.y,ROTATION.z,ROTATION.w,part.xScale,part.yScale,part.zScale);
 }
 private static float transformedBack(Box box,ModelPart part){
  matrix(TRANSFORM,part);BODY_INVERSE.mul(TRANSFORM,TRANSFORM);float result=-Float.MAX_VALUE;
  for(int mask=0;mask<8;mask++){
   POINT.set((mask&1)==0?box.min()[0]:box.max()[0],(mask&2)==0?box.min()[1]:box.max()[1],(mask&4)==0?box.min()[2]:box.max()[2]);TRANSFORM.transformPosition(POINT);
   result=Math.max(result,POINT.z);
  }return result;
 }
 private static float drapeProjection(Box box,ModelPart part){
  matrix(TRANSFORM,part);BODY_INVERSE.mul(TRANSFORM,TRANSFORM);float result=-Float.MAX_VALUE,minX=Float.MAX_VALUE,maxX=-Float.MAX_VALUE;
  for(int i=0;i<8;i++){
   var p=CORNERS[i].set((i&1)==0?box.min()[0]:box.max()[0],(i&2)==0?box.min()[1]:box.max()[1],(i&4)==0?box.min()[2]:box.max()[2]);TRANSFORM.transformPosition(p);
   minX=Math.min(minX,p.x);maxX=Math.max(maxX,p.x);if(p.y>=1)result=Math.max(result,p.z*DRAPE_COS-p.y*DRAPE_SIN);
  }
  if(minX>6.6F||maxX< -6.6F)return -Float.MAX_VALUE;
  // Clip the envelope at the shoulder attachment: upper helmet ornaments cannot push the entire hem backwards.
  for(int i=0;i<8;i++)for(int axis=0;axis<3;axis++){
   int j=i^(1<<axis);if(j<=i)continue;var a=CORNERS[i];var b=CORNERS[j];
   if((a.y<1)==(b.y<1))continue;float t=(1-a.y)/(b.y-a.y),z=a.z+(b.z-a.z)*t;result=Math.max(result,z*DRAPE_COS-DRAPE_SIN);
  }return result;
 }
 private static final Box SKIN_BODY=new Box(new float[]{-4,0,-2},new float[]{4,12,2});
 private static final Box SKIN_RIGHT_ARM=new Box(new float[]{-3,-2,-2},new float[]{1,10,2});
 private static final Box SKIN_LEFT_ARM=new Box(new float[]{-1,-2,-2},new float[]{3,10,2});
 private static final Box SKIN_LEG=new Box(new float[]{-2,0,-2},new float[]{2,12,2});
 private static long mix(long h,float value){return(h^Float.floatToRawIntBits(value))*1099511628211L;}
 private static long poseKey(long h,ModelPart p){h=mix(h,p.x);h=mix(h,p.y);h=mix(h,p.z);h=mix(h,p.xRot);h=mix(h,p.yRot);h=mix(h,p.zRot);h=mix(h,p.xScale);h=mix(h,p.yScale);return mix(h,p.zScale);}
 private static long key(HumanoidModel<?> m,ModelPart waist,HumanoidRenderState state){
  long h=1469598103934665603L;h=poseKey(h,m.head);h=poseKey(h,m.body);h=poseKey(h,waist);h=poseKey(h,m.rightArm);h=poseKey(h,m.leftArm);h=poseKey(h,m.rightLeg);h=poseKey(h,m.leftLeg);
  for(var slot:EQUIPMENT){var stack=equipped(state,slot);var metal=stack.get(ModDataComponents.CAST_METAL.get());h=(h^(metal==null?0:metal.ordinal()+1))*1099511628211L;if(stack.getItem() instanceof ForgedItem f)h=(h^f.kind().ordinal())*1099511628211L;}
  return h^(hairEquipped(state)?0x1A6BC23F:0);
 }
 private static float back(HumanoidModel<?> model,ModelPart waist,HumanoidRenderState state){
  long signature=key(model,waist,state);float cached=BACK_CACHE.getOrDefault(signature,Float.NaN);if(Float.isFinite(cached))return cached;
  matrix(BODY_INVERSE,model.body).invert();float result=2;
  result=Math.max(result,transformedBack(SKIN_BODY,model.body));result=Math.max(result,transformedBack(SKIN_RIGHT_ARM,model.rightArm));result=Math.max(result,transformedBack(SKIN_LEFT_ARM,model.leftArm));result=Math.max(result,transformedBack(SKIN_LEG,model.rightLeg));result=Math.max(result,transformedBack(SKIN_LEG,model.leftLeg));
  for(var slot:EQUIPMENT){
   var p=profile(equipped(state,slot));if(p==null)continue;var parts=p.slots().get(slot.getName());if(parts==null)continue;
   for(var entry:parts.entrySet()){if(entry.getKey().startsWith("banner_")&&hairEquipped(state))continue;result=Math.max(result,transformedBack(entry.getValue(),bone(model,waist,entry.getKey())));}
  }if(BACK_CACHE.size()>=512)BACK_CACHE.clear();BACK_CACHE.put(signature,result);return result;
 }
 private static float drape(HumanoidModel<?> model,ModelPart waist,HumanoidRenderState state){
  long signature=key(model,waist,state)^0x5D4A9C25L;float cached=BACK_CACHE.getOrDefault(signature,Float.NaN);if(Float.isFinite(cached))return cached;
  matrix(BODY_INVERSE,model.body).invert();float result=drapeProjection(SKIN_BODY,model.body);
  result=Math.max(result,drapeProjection(SKIN_RIGHT_ARM,model.rightArm));result=Math.max(result,drapeProjection(SKIN_LEFT_ARM,model.leftArm));result=Math.max(result,drapeProjection(SKIN_LEG,model.rightLeg));result=Math.max(result,drapeProjection(SKIN_LEG,model.leftLeg));
  boolean hideBanner=hairEquipped(state);
  for(var slot:EQUIPMENT){var p=profile(equipped(state,slot));if(p==null)continue;var parts=p.slots().get(slot.getName());if(parts==null)continue;for(var entry:parts.entrySet()){if(entry.getKey().startsWith("covered_")||entry.getKey().startsWith("banner_"))continue;result=Math.max(result,drapeProjection(entry.getValue(),bone(model,waist,entry.getKey())));}}
  if(BACK_CACHE.size()>=512)BACK_CACHE.clear();BACK_CACHE.put(signature,result);return result;
 }
 static boolean hairEquipped(HumanoidRenderState state){return cosmeticEquipped(state,Accessories.HAIR_SLOT);}
 static boolean wingEquipped(HumanoidRenderState state){return cosmeticEquipped(state,Accessories.WINGS_SLOT);}
 static boolean cosmeticEquipped(HumanoidRenderState state,int slot){
  var level=Minecraft.getInstance().level;if(level==null)return false;
  if(state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState avatar&&level.getEntity(avatar.id) instanceof Player player){
   for(int i=0;i<Accessories.SLOTS;i++)if(Accessories.worn(player,i).getItem() instanceof AccessoryItem item&&item.effect().cosmeticSlotIndex()==slot)return true;
  }
  if(state instanceof net.minecraft.client.renderer.entity.state.ArmorStandRenderState stand){
   var stack=stand.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT?stand.leftHandItemStack:stand.rightHandItemStack;
   return stack.getItem() instanceof AccessoryItem item&&item.effect().cosmeticSlotIndex()==slot;
  }
  return false;
 }
 /** The cloth's first hinge contacts the actual chest, independently of the lower hem clearance. */
 static float capeAnchor(HumanoidRenderState state){
  float z=2;var p=profile(state.chestEquipment);if(p==null)return z+.25F;
  var parts=p.slots().get("chest");if(parts==null)return z+.25F;
  for(var e:parts.entrySet())if(e.getKey().startsWith("body#")){
   var b=e.getValue();if(b.min()[1]<=2&&b.max()[1]>=0&&b.min()[0]<=4&&b.max()[0]>=-4)z=Math.max(z,b.max()[2]);
  }return z+.25F;
 }
 private static float foldRequirement(Box box,ModelPart bone,float anchor){
  matrix(TRANSFORM,bone);BODY_INVERSE.mul(TRANSFORM,TRANSFORM);float angle=.14F;
  for(int i=0;i<8;i++){
   POINT.set((i&1)==0?box.min()[0]:box.max()[0],(i&2)==0?box.min()[1]:box.max()[1],(i&4)==0?box.min()[2]:box.max()[2]);TRANSFORM.transformPosition(POINT);
   float width=POINT.y<7?4.5F:7.0F;if(POINT.y<1.8F||Math.abs(POINT.x)>width)continue;
   angle=Math.max(angle,(float)Math.atan2(POINT.z-anchor+.5F,POINT.y-1));
  }return angle;
 }
 static float capeFold(HumanoidModel<?> model,ModelPart waist,HumanoidRenderState state,float anchor){
  long signature=key(model,waist,state)^0x7CA9E61FL;float saved=BACK_CACHE.getOrDefault(signature,Float.NaN);if(Float.isFinite(saved))return saved;
  matrix(BODY_INVERSE,model.body).invert();float total=.14F;
  total=Math.max(total,foldRequirement(SKIN_BODY,model.body,anchor));total=Math.max(total,foldRequirement(SKIN_LEG,model.rightLeg,anchor));total=Math.max(total,foldRequirement(SKIN_LEG,model.leftLeg,anchor));
  for(var slot:EQUIPMENT){var p=profile(equipped(state,slot));if(p==null)continue;var parts=p.slots().get(slot.getName());if(parts==null)continue;
   for(var e:parts.entrySet()){if(e.getKey().startsWith("covered_")||e.getKey().startsWith("banner_"))continue;total=Math.max(total,foldRequirement(e.getValue(),bone(model,waist,e.getKey()),anchor));}}
  float extra=Math.max(.04F,Math.min(.90F,total-.14F));if(BACK_CACHE.size()>=512)BACK_CACHE.clear();BACK_CACHE.put(signature,extra);return extra;
 }
 static void apply(HumanoidModel<?> model,ModelPart waist,HumanoidRenderState state,String category,String sourceMetal,List<Node> nodes,float floatMinZ){
  if(nodes.isEmpty()||category==null)return;
  if(!initialized)reload(Minecraft.getInstance().getResourceManager());
  var target=profile(state.chestEquipment);var original=source(sourceMetal);
  if(category.equals("hair")){
   for(var n:nodes)if(n.name().contains("fitted_forelock")){
    var from=support(original,n.parent());var to=support(target,n.parent());float dy=to.top()-from.top();n.part().y+=dy;
    n.part().z+=n.centerZ()>1.5F?to.back()-from.back():to.at(n.centerY()+dy)-from.at(n.centerY());
   }return;
  }
  if(!category.equals("cape"))return;
  float anchor=capeAnchor(state),shift=anchor-floatMinZ,angle=capeFold(model,waist,state,anchor),sine=(float)Math.sin(angle),cosine=(float)Math.cos(angle);
  for(var n:nodes){
   if(n.linkIndex()>=0){n.part().visible=false;continue;}
   if(n.name().contains("fur")){
    if(n.parent().contains("arm")){
     var from=support(original,n.parent());var to=support(target,n.parent());n.part().y+=to.top()+2.05F;n.part().z+=Math.max(0,to.back()-3.5F)*.25F;
    }else{
     float dy=Math.min(support(target,"right_arm").top()-support(original,"right_arm").top(),support(target,"left_arm").top()-support(original,"left_arm").top());
     n.part().y+=Math.min(0,Math.min(support(target,"right_arm").top(),support(target,"left_arm").top())+3.5F);
    }continue;
   }
   if(n.name().contains("clasp")||n.name().contains("mount")||n.name().contains("fixed_")||n.name().contains("hinge")||n.name().contains("connected_bridge")){n.part().z+=shift;continue;}
   var part=n.part();float y=part.y-1,z=part.z-floatMinZ;
   part.y=1+y*cosine-z*sine;part.z=anchor+y*sine+z*cosine;
   ROTATION.rotationX(angle).rotateZYX(part.zRot,part.yRot,part.xRot).getEulerAnglesZYX(POINT);part.setRotation(POINT.x,POINT.y,POINT.z);
  }
  CapeClothPose.apply(nodes,state,anchor,angle,floatMinZ);
 }
 private CosmeticFitPose() { }
}
