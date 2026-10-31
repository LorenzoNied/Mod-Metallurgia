package com.metallurgia.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.metallurgia.Metallurgia;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Client-only models for the approved fantasy accessory appearances. No gameplay or hitboxes. */
public final class FantasyEffectModels {
    private record Motion(String axis,float amplitude,float speed,float phase) { }
    private record Box(String name,float[] from,float[] to,float[] origin,float[] rotation,int u,int v,float density,boolean floor,int pass,float opacity,Motion motion,float[][] uvFaces,boolean tapered,boolean taperMin) { }
    private record Moving(ModelPart part,Motion motion) { }
    private record Pass(EffectModel model,Identifier texture,int pass,float opacity) { }
    private final Map<String,List<Pass>> cache=new HashMap<>();

    public void draw(String name,PoseStack pose,SubmitNodeCollector collector,HumanoidRenderState state,int color,float scale,float opacity) {
        List<Pass> passes=cache.computeIfAbsent(name,this::load);
        if (passes.isEmpty()) return;
        pose.pushPose();pose.scale(scale,scale,scale);
        int alpha=Math.max(0,Math.min(255,Math.round((color>>>24)*opacity)));
        for (Pass pass:passes) {
            int localAlpha=Math.round(alpha*pass.opacity());
            int tint=(localAlpha<<24)|(pass.pass()==1?0xFFFFFF:color&0xFFFFFF);
            collector.order(6).submitModel(pass.model(),state,pose,pass.pass()==2?RenderTypes.entityTranslucentEmissive(pass.texture()):RenderTypes.entityTranslucent(pass.texture()),15728880,OverlayTexture.NO_OVERLAY,tint,null,state.outlineColor);
        }
        pose.popPose();
    }
    private List<Pass> load(String name) {
        try {
            var resource=Minecraft.getInstance().getResourceManager().getResource(id("effect_designs/"+name+".json")).orElseThrow();
            JsonObject data;
            try(var reader=resource.openAsReader()){data=JsonParser.parseReader(reader).getAsJsonObject();}
            var size=data.getAsJsonArray("texture_size");int width=size.get(0).getAsInt(),height=size.get(1).getAsInt();
            Identifier texture=Identifier.parse(data.get("texture").getAsString());List<Box> boxes=new ArrayList<>();
            for(var value:data.getAsJsonArray("cubes")) {
                var c=value.getAsJsonObject();Motion motion=null;
                if(c.has("motion")){var m=c.getAsJsonObject("motion");motion=new Motion(m.get("axis").getAsString(),m.get("amplitude").getAsFloat(),m.get("speed").getAsFloat(),m.get("phase").getAsFloat());}
                String material=c.get("material").getAsString();var uv=c.getAsJsonArray("uv");
                boxes.add(new Box(c.get("name").getAsString(),vec(c,"from"),vec(c,"to"),vec(c,"origin"),vec(c,"rotation"),uv.get(0).getAsInt(),uv.get(1).getAsInt(),c.has("uv_density")?c.get("uv_density").getAsFloat():1,c.has("uv_floor")&&c.get("uv_floor").getAsBoolean(),(material.equals("accent")||material.equals("phoenix_core")||material.equals("phoenix_fire"))?2:material.equals("trim")||material.equals("ivory")?1:0,c.has("opacity")?c.get("opacity").getAsFloat():1F,motion,PixelUvMapper.read(c),c.has("shape")&&c.get("shape").getAsString().equals("hair_taper"),c.has("taper_min")&&c.get("taper_min").getAsBoolean()));
            }
            List<Pass> passes=new ArrayList<>();
            var groups=boxes.stream().map(b->b.pass()+":"+b.opacity()).distinct().toList();
            for(String group:groups) {
                int part=Integer.parseInt(group.substring(0,group.indexOf(':')));
                float opacity=Float.parseFloat(group.substring(group.indexOf(':')+1));
                final int selectedPass=part;var selected=boxes.stream().filter(b->b.pass()==selectedPass&&b.opacity()==opacity).toList();
                var mesh=new MeshDefinition();var root=mesh.getRoot();float rad=(float)Math.PI/180;
                for(Box b:selected){var f=b.from();var t=b.to();var o=b.origin();var r=b.rotation();
                    root.addOrReplaceChild(b.name(),CubeListBuilder.create().texOffs(b.u(),b.v()).addBox(f[0]-o[0],f[1]-o[1],f[2]-o[2],t[0]-f[0],t[1]-f[1],t[2]-f[2]),PartPose.offsetAndRotation(o[0],o[1],o[2],r[0]*rad,r[1]*rad,r[2]*rad));
                }
                var baked=LayerDefinition.create(mesh,width,height).bakeRoot();
                passes.add(new Pass(new EffectModel(baked,selected,width,height),texture,part,opacity));
            }
            return List.copyOf(passes);
        } catch(Exception error) {
            Metallurgia.LOGGER.warn("Could not load fantasy accessory appearance {}",name,error);return List.of();
        }
    }
    private static Identifier id(String path){return Identifier.fromNamespaceAndPath(Metallurgia.MODID,path);}
    private static float[] vec(JsonObject object,String name){if(!object.has(name))return new float[3];JsonArray a=object.getAsJsonArray(name);return new float[]{a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat()};}
    private static float size(float value,float density,boolean floor){float v=value*density;if(!floor)return v;return value>0.00001F?Math.max(1,(float)Math.floor(v+0.00001F)):0;}
    private static float snap(float value,float[] old,float[] correct){int near=0;for(int i=1;i<old.length;i++)if(Math.abs(value-old[i])<Math.abs(value-old[near]))near=i;return correct[near];}
    private static void uv(ModelPart part,Box b,int width,int height){
        if(b.uvFaces()!=null){PixelUvMapper.apply(part,b.from(),b.to(),b.u(),b.v(),b.density(),b.uvFaces(),width,height);return;}
        float w=b.to()[0]-b.from()[0],h=b.to()[1]-b.from()[1],d=b.to()[2]-b.from()[2],fw=size(w,b.density(),b.floor()),fh=size(h,b.density(),b.floor()),fd=size(d,b.density(),b.floor()),u=b.u(),v=b.v();
        float[] oldU={u,u+d,u+d+w,u+2*d+w,u+2*d+2*w,u+d+2*w},newU={u,u+fd,u+fd+fw,u+2*fd+fw,u+2*fd+2*fw,u+fd+2*fw},oldV={v,v+d,v+d+h},newV={v,v+fd,v+fd+fh};
        part.visit(new PoseStack(),(pose,path,index,cube)->{
            for(int i=0;i<cube.polygons.length;i++){
                var polygon=cube.polygons[i];var vertices=polygon.vertices().clone();
                for(int j=0;j<vertices.length;j++){var vertex=vertices[j];vertices[j]=vertex.remap(snap(vertex.u()*width,oldU,newU)/width,snap(vertex.v()*height,oldV,newV)/height);}
                cube.polygons[i]=new ModelPart.Polygon(vertices,polygon.normal());
            }
        });
    }
    private static final class EffectModel extends Model<HumanoidRenderState> {
        private final MotionAnimator animator=new MotionAnimator(true);
        EffectModel(ModelPart root,List<Box> boxes,int width,int height){
            super(root,RenderTypes::entityTranslucent);
            for(Box b:boxes){var child=root.getChild(b.name());uv(child,b,width,height);if(b.tapered())HairTipMesh.apply(child,width,height,b.taperMin());HairTipMesh.retainAuthoredMesh(child);if(b.motion()!=null){var m=b.motion();animator.add(child,m.axis(),m.amplitude(),m.speed(),m.phase());}}
        }
        @Override public void setupAnim(HumanoidRenderState state){
            super.setupAnim(state);
            animator.apply(state.ageInTicks);
        }
    }
}
