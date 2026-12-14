package com.metallurgia.client.pose;
import com.metallurgia.forging.item.ForgedItem;

import java.util.*;import java.util.function.IntFunction;
import com.google.gson.*;import com.metallurgia.forging.*;import com.metallurgia.metal.Metal;import com.metallurgia.registry.ModDataComponents;
import net.minecraft.client.Minecraft;import net.minecraft.resources.Identifier;import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import com.metallurgia.Metallurgia;

/** Raise each cradle to the local blade/cable underside, never the remote tip/guard AABB minimum. */
public final class KatanaRackContact {
 private static Map<String,float[][]> surfaces;
 private static Object resources;
 private static Map<String,float[][]> load(){
  var manager=Minecraft.getInstance().getResourceManager();if(manager==resources&&surfaces!=null)return surfaces;resources=manager;var result=new HashMap<String,float[][]>();
  try(var in=manager.getResource(Identifier.parse("metallurgia:katana_contacts_v69.json")).orElseThrow().openAsReader()){
   for(var entry:JsonParser.parseReader(in).getAsJsonObject().entrySet()){
    var a=entry.getValue().getAsJsonArray();float[][] edges=new float[a.size()][4];for(int i=0;i<a.size();i++)for(int j=0;j<4;j++)edges[i][j]=a.get(i).getAsJsonArray().get(j).getAsFloat();result.put(entry.getKey(),edges);
   }
  }catch(Exception error){Metallurgia.LOGGER.warn("Cannot load katana contact surfaces",error);}
  surfaces=Map.copyOf(result);return surfaces;
 }
 public static DisplayItemPose.Layout adjust(DisplayItemPose.Layout layout,DisplayItemPose.Profile[] profiles,IntFunction<ItemStack> stacks){
  float[][][] edges=new float[profiles.length][][];
  for(int i=0;i<Math.min(2,profiles.length);i++){
   var stack=stacks.apply(i);if(stack.getItem() instanceof ForgedItem item&&item.kind()==ForgedKind.KATANA){var metal=stack.getOrDefault(ModDataComponents.CAST_METAL.get(),Metal.IRON);edges[i]=load().get(metal.id());}
  }return adjustSurfaces(layout,edges);
 }
 static float bottomAt(Matrix4f m,float[][] edges,float lo,float hi){
  float bottom=Float.POSITIVE_INFINITY;
  for(var e:edges){
   float ax=m.m00()*e[0]+m.m10()*e[1]+m.m30(),ay=m.m01()*e[0]+m.m11()*e[1]+m.m31();
   float bx=m.m00()*e[2]+m.m10()*e[3]+m.m30(),by=m.m01()*e[2]+m.m11()*e[3]+m.m31();
   if(Math.max(ax,bx)<lo||Math.min(ax,bx)>hi)continue;
   if(Math.abs(bx-ax)<1e-8F){bottom=Math.min(bottom,Math.min(ay,by));continue;}
   float t0=Math.max(0,Math.min((lo-ax)/(bx-ax),(hi-ax)/(bx-ax))),t1=Math.min(1,Math.max((lo-ax)/(bx-ax),(hi-ax)/(bx-ax)));
   if(t0<=t1)bottom=Math.min(bottom,Math.min(ay+(by-ay)*t0,ay+(by-ay)*t1));
  }return bottom;
 }
 static DisplayItemPose.Layout adjustSurfaces(DisplayItemPose.Layout layout,float[][][] edges){
  var boxes=new ArrayList<DisplayItemPose.Box>();var details=new ArrayList<DisplayItemPose.Box>();float postTop=.796875F;int original=0;
  for(int i=0;i<Math.min(2,layout.items().length);i++){
   var placement=layout.items()[i];if(placement==null)continue;
   for(float x:new float[]{.1875F,.8125F}){
    var old=layout.supports().get(original++);float top=edges[i]==null?old.y1():bottomAt(placement.matrix(),edges[i],x-.0525F,x+.0525F);
    if(!Float.isFinite(top))top=old.y1();top=Math.max(old.y1(),top);
    // A shallow padded cradle touches the blade; a narrow rear stem carries it to the post.
    boxes.add(new DisplayItemPose.Box(old.x0(),top-.025F,old.z0(),old.x1(),top+.0005F,.50F));
    details.add(new DisplayItemPose.Box(x-.029F,Math.min(old.y0(),top-.05F),.438F,x+.029F,top-.02F,.545F));
    details.add(new DisplayItemPose.Box(x-.0625F,top-.025F,old.z0()-.018F,x+.0625F,top+.034F,old.z0()+.006F));
    postTop=Math.max(postTop,top+.07F);
   }
  }
  boxes.addAll(details);
  if(postTop>.797F)for(float x:new float[]{.1875F,.8125F})boxes.add(new DisplayItemPose.Box(x-.035F,.796875F,.4375F,x+.035F,postTop,.5625F));
  return new DisplayItemPose.Layout(layout.items(),layout.centers(),List.copyOf(boxes),layout.enclosure());
 }
 private KatanaRackContact(){}
}
