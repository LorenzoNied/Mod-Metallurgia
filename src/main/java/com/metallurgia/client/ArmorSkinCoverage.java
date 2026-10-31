package com.metallurgia.client;

import com.google.gson.*;
import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Removes only skin surface cells proven to be behind opaque forged armor. */
public final class ArmorSkinCoverage {
    private static JsonObject data=new JsonObject();
    private static boolean loaded;
    private static final String[] PARTS={"head","body","right_arm","left_arm","right_leg","left_leg"};
    private static final int[][] DIMS={{8,8,8},{8,12,4},{4,12,4},{4,12,4},{4,12,4},{4,12,4}};
    private static final int[] COUNTS={384,352,224,224,224,224};
    private record SkinMesh(List<ModelPart.Cube> original,List<ModelPart.Cube> complete,Map<String,List<ModelPart.Cube>> masks) { }
    private static final Map<ModelPart,SkinMesh> MESHES=new WeakHashMap<>();
    private static final Map<String,BitSet[]> COMBINATIONS=new HashMap<>();
    private ArmorSkinCoverage() { }
    static void ensureLoaded(ResourceManager resources){if(!loaded)reload(resources);}
    static void reload(ResourceManager resources) {
        COMBINATIONS.clear();loaded=true;
        try(var reader=resources.getResource(Identifier.parse("metallurgia:armor_skin_coverage.json")).orElseThrow().openAsReader()) {
            data=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("entries");
        } catch(Exception e){data=new JsonObject();Metallurgia.LOGGER.warn("Armor skin coverage unavailable; keeping skin visible",e);}
    }
    private static String appearance(ItemStack stack) {
        if(stack==null||stack.isEmpty()||!(stack.getItem() instanceof ForgedItem forged))return "";
        Metal metal=stack.get(ModDataComponents.CAST_METAL.get());if(metal==null)metal=Metal.IRON;
        var k=forged.kind();String variant=k.isSamurai()?k.id:k.isMail()?"mail":k.isFantasy()?k.id:"plate";
        return metal.id()+"/"+variant;
    }
    private static BitSet[] coverage(AvatarRenderState state) {
        if(!loaded)reload(net.minecraft.client.Minecraft.getInstance().getResourceManager());
        ItemStack[] equipment={state.headEquipment,state.chestEquipment,state.legsEquipment,state.feetEquipment};
        String[] slots={"head","chest","legs","feet"};String[] looks=new String[4];
        for(int i=0;i<4;i++)looks[i]=appearance(equipment[i]);String key=String.join("|",looks);
        var cached=COMBINATIONS.get(key);if(cached!=null)return cached;
        var masks=new BitSet[6];for(int p=0;p<6;p++)masks[p]=new BitSet(COUNTS[p]);
        for(int i=0;i<4;i++)if(!looks[i].isEmpty()){
            String[] pair=looks[i].split("/");if(!data.has(pair[0]))continue;
            var variants=data.getAsJsonObject(pair[0]);if(!variants.has(pair[1]))continue;
            var variant=variants.getAsJsonObject(pair[1]);if(!variant.has(slots[i]))continue;
            var surface=variant.getAsJsonObject(slots[i]);
            for(int p=0;p<6;p++)if(surface.has(PARTS[p]))masks[p].or(BitSet.valueOf(HexFormat.of().parseHex(surface.get(PARTS[p]).getAsString())));
        }
        // Open kabuto and both Oni forms expose real skin: retain the entire head underneath.
        if(state.headEquipment.getItem() instanceof ForgedItem oni
                &&(oni.kind()==com.metallurgia.forging.ForgedKind.SAMURAI_HELMET
                ||oni.kind()==com.metallurgia.forging.ForgedKind.SAMURAI_MASK
                ||oni.kind()==com.metallurgia.forging.ForgedKind.SAMURAI_HELMET_MASK))masks[0].clear();
        if(COMBINATIONS.size()>256)COMBINATIONS.clear();COMBINATIONS.put(key,masks);return masks;
    }
    public static int coveredCells(AvatarRenderState state,String part) {
        int p=Arrays.asList(PARTS).indexOf(part);return p<0?0:coverage(state)[p].cardinality();
    }
    private static boolean openSamurai(AvatarRenderState state){return state.headEquipment.getItem() instanceof ForgedItem item
            &&(item.kind()==com.metallurgia.forging.ForgedKind.SAMURAI_HELMET||item.kind()==com.metallurgia.forging.ForgedKind.SAMURAI_MASK||item.kind()==com.metallurgia.forging.ForgedKind.SAMURAI_HELMET_MASK);}
    private static SkinMesh remember(ModelPart part){
        var original=List.copyOf(HairTipMesh.sourceCubes(part));var complete=new ArrayList<ModelPart.Cube>();
        // Recreate all six original faces through the authored path, avoiding a stale optimized/cut skin draw.
        for(var cube:original)complete.add(HairTipMesh.authoredCube(cube,Arrays.asList(cube.polygons)));
        return new SkinMesh(original,List.copyOf(complete),new HashMap<>());
    }
    public static void apply(PlayerModel model,AvatarRenderState state) {
        var masks=coverage(state);
        ModelPart[][] parts={{model.head,model.hat},{model.body,model.jacket},{model.rightArm,model.rightSleeve},{model.leftArm,model.leftSleeve},{model.rightLeg,model.rightPants},{model.leftLeg,model.leftPants}};
        model.head.visible=true; // PlayerModel resets the other base parts before every render.
        for(int p=0;p<6;p++)for(var part:parts[p]){
            var saved=MESHES.computeIfAbsent(part,ArmorSkinCoverage::remember);
            if(p==0&&openSamurai(state)){
                part.visible=part==model.head||state.showHat;part.skipDraw=false;
                HairTipMesh.setCubes(part,saved.complete());continue;
            }
            if(masks[p].isEmpty()){HairTipMesh.setCubes(part,saved.original());continue;}
            if(masks[p].cardinality()==COUNTS[p]){part.visible=false;continue;}
            String key=HexFormat.of().formatHex(masks[p].toByteArray());var mesh=saved.masks().get(key);
            if(mesh==null){
                var built=new ArrayList<ModelPart.Cube>();for(var cube:saved.original())built.add(maskCube(cube,masks[p],DIMS[p]));
                mesh=List.copyOf(built);if(saved.masks().size()>64)saved.masks().clear();saved.masks().put(key,mesh);
            }
            HairTipMesh.setCubes(part,mesh);
        }
    }
    private static float coord(ModelPart.Vertex v,int axis){return axis==0?v.x():axis==1?v.y():v.z();}
    private static ModelPart.Vertex interpolate(ModelPart.Vertex a,ModelPart.Vertex b,ModelPart.Vertex d,float s,float t){
        return new ModelPart.Vertex(a.x()+(b.x()-a.x())*s+(d.x()-a.x())*t,a.y()+(b.y()-a.y())*s+(d.y()-a.y())*t,a.z()+(b.z()-a.z())*s+(d.z()-a.z())*t,a.u()+(b.u()-a.u())*s+(d.u()-a.u())*t,a.v()+(b.v()-a.v())*s+(d.v()-a.v())*t);
    }
    private static ModelPart.Cube maskCube(ModelPart.Cube cube,BitSet mask,int[] dims){
        var result=new ArrayList<ModelPart.Polygon>();float[] lo={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY},hi={Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
        for(var polygon:cube.polygons)for(var vertex:polygon.vertices())for(int a=0;a<3;a++){lo[a]=Math.min(lo[a],coord(vertex,a));hi[a]=Math.max(hi[a],coord(vertex,a));}
        for(var face:cube.polygons){
            var n=face.normal();int axis=Math.abs(n.x())>.5?0:Math.abs(n.y())>.5?1:2;float sign=axis==0?n.x():axis==1?n.y():n.z();
            int u=axis==0?1:0,v=axis==2?1:2;int start=0;for(int a=0;a<axis;a++){int other=1;for(int k=0;k<3;k++)if(k!=a)other*=dims[k];start+=other*2;}
            if(sign>0)start+=dims[u]*dims[v];var vs=face.vertices();int first=0,second=0;
            for(int a=0;a<3;a++){if(Math.abs(coord(vs[1],a)-coord(vs[0],a))>.01)first=a;if(Math.abs(coord(vs[3],a)-coord(vs[0],a))>.01)second=a;}
            int nx=dims[first],ny=dims[second];
            for(int x=0;x<nx;x++)for(int y=0;y<ny;y++){
                var center=interpolate(vs[0],vs[1],vs[3],(x+.5F)/nx,(y+.5F)/ny);
                int iu=Math.clamp((int)((coord(center,u)-lo[u])/Math.max(.001F,hi[u]-lo[u])*dims[u]),0,dims[u]-1),iv=Math.clamp((int)((coord(center,v)-lo[v])/Math.max(.001F,hi[v]-lo[v])*dims[v]),0,dims[v]-1);
                if(mask.get(start+iu*dims[v]+iv))continue;
                var q=new ModelPart.Vertex[]{interpolate(vs[0],vs[1],vs[3],(float)x/nx,(float)y/ny),interpolate(vs[0],vs[1],vs[3],(float)(x+1)/nx,(float)y/ny),interpolate(vs[0],vs[1],vs[3],(float)(x+1)/nx,(float)(y+1)/ny),interpolate(vs[0],vs[1],vs[3],(float)x/nx,(float)(y+1)/ny)};
                result.add(new ModelPart.Polygon(q,n));
            }
        }
        return HairTipMesh.authoredCube(cube,result);
    }
}
