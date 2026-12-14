package com.metallurgia.client.mesh;

import java.util.*;

import com.google.gson.JsonObject;
import com.metallurgia.client.pose.FusionWingPose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;

import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Thin extruded feather/membrane polygons; the original cuboid remains the conservative bound. */
public final class WingPanelMesh {
    public static float[][] read(JsonObject json) {
        if(!json.has("wing_outline"))return null;
        var a=json.getAsJsonArray("wing_outline");
        if(a.size()<3)throw new IllegalArgumentException("Wing outline needs three points");
        float[][] result=new float[a.size()][2];
        for(int i=0;i<a.size();i++)for(int k=0;k<2;k++)result[i][k]=a.get(i).getAsJsonArray().get(k).getAsFloat();
        return result;
    }
    private static float cross(float[] a,float[] b,float[] c){return(b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0]);}
    static List<int[]> triangles(float[][] p) {
        var ids=new ArrayList<Integer>();double area=0;
        for(int i=0;i<p.length;i++){var a=p[i];var b=p[(i+1)%p.length];area+=a[0]*b[1]-a[1]*b[0];}
        for(int i=0;i<p.length;i++)ids.add(area>0?i:p.length-1-i);
        var result=new ArrayList<int[]>();int guard=p.length*p.length;
        while(ids.size()>3&&guard-->0){boolean found=false;
            for(int k=0;k<ids.size();k++){
                int a=ids.get((k+ids.size()-1)%ids.size()),b=ids.get(k),c=ids.get((k+1)%ids.size());
                if(cross(p[a],p[b],p[c])<=.000001F)continue;
                boolean contains=false;
                for(int d:ids)if(d!=a&&d!=b&&d!=c&&cross(p[a],p[b],p[d])>=-.000001F&&cross(p[b],p[c],p[d])>=-.000001F&&cross(p[c],p[a],p[d])>=-.000001F){contains=true;break;}
                if(contains)continue;result.add(new int[]{a,b,c});ids.remove(k);found=true;break;
            }
            if(!found)throw new IllegalArgumentException("Invalid/self-intersecting wing outline");
        }
        if(ids.size()!=3)throw new IllegalArgumentException("Cannot triangulate wing outline");
        result.add(new int[]{ids.get(0),ids.get(1),ids.get(2)});return result;
    }
    private static ModelPart.Vertex vertex(float[] xy,float z,float[] from,float[] origin,int u,int v,int width,int height){
        return new ModelPart.Vertex(xy[0]-origin[0],xy[1]-origin[1],z-origin[2],(u+xy[0]-from[0])/width,(v+xy[1]-from[1])/height);
    }
    public static void apply(ModelPart part,float[][] points,float[] from,float[] to,float[] origin,int u,int v,int width,int height,boolean bend){
        var faces=new ArrayList<ModelPart.Polygon>();var tris=triangles(points);
        for(var t:tris)for(int side:new int[]{-1,1}){
            int a=t[0],b=side>0?t[1]:t[2],c=side>0?t[2]:t[1];float z=side>0?to[2]:from[2];
            var va=vertex(points[a],z,from,origin,u,v,width,height);var vb=vertex(points[b],z,from,origin,u,v,width,height);var vc=vertex(points[c],z,from,origin,u,v,width,height);
            faces.add(new ModelPart.Polygon(new ModelPart.Vertex[]{va,vb,vc,vc},new Vector3f(0,0,side)));
        }
        double area=0;for(int i=0;i<points.length;i++){var a=points[i];var b=points[(i+1)%points.length];area+=a[0]*b[1]-a[1]*b[0];}
        for(int i=0;i<points.length;i++){
            var a=points[i];var b=points[(i+1)%points.length];var normal=new Vector3f(b[1]-a[1],a[0]-b[0],0).normalize();if(area<0)normal.negate();
            faces.add(new ModelPart.Polygon(new ModelPart.Vertex[]{vertex(a,from[2],from,origin,u,v,width,height),vertex(b,from[2],from,origin,u,v,width,height),vertex(b,to[2],from,origin,u,v,width,height),vertex(a,to[2],from,origin,u,v,width,height)},normal));
        }
        var original=HairTipMesh.sourceCubes(part);var output=new ArrayList<ModelPart.Cube>();
        for(var cube:original)output.add(bend?new FlexCube(cube,refine(faces)):HairTipMesh.authoredCube(cube,faces));
        HairTipMesh.setCubes(part,output);
    }
    public static void collect(ModelPart part,List<FlexCube> output){for(var cube:HairTipMesh.sourceCubes(part))if(cube instanceof FlexCube flex)output.add(flex);}
    private static final float REST_RADIUS=29F, REST_LIFT=-6.3F;
    public static void flex(List<FlexCube> panels,float age,float flight){
        float t=flight*flight*(3-2*flight),phase=age*FusionWingPose.SPEED;
        float y=(1-t)*REST_LIFT+t*(float)(3.6*Math.sin(phase-.68F)+.35*Math.sin(2*phase-.9F));
        float z=(1-t)*3.2F+t*(float)(3.4+1.25*Math.sin(phase-.95F));
        float radius=(1-t)*REST_RADIUS+t*(float)(94+2*Math.sin(phase-.95F));
        for(var panel:panels){panel.curveY=y;panel.curveZ=z;panel.radius=radius;}
    }
    private static ModelPart.Vertex midpoint(ModelPart.Vertex a,ModelPart.Vertex b){return new ModelPart.Vertex((a.x()+b.x())*.5F,(a.y()+b.y())*.5F,(a.z()+b.z())*.5F,(a.u()+b.u())*.5F,(a.v()+b.v())*.5F);}
    private static void split(List<ModelPart.Polygon> out,ModelPart.Vertex a,ModelPart.Vertex b,ModelPart.Vertex c,Vector3fc normal,int depth){
        float ab=Math.abs(a.x()-b.x()),bc=Math.abs(b.x()-c.x()),ca=Math.abs(c.x()-a.x());
        if(Math.max(ab,Math.max(bc,ca))<=5||depth>=9){out.add(new ModelPart.Polygon(new ModelPart.Vertex[]{a,b,c,c},normal));return;}
        if(ab>=bc&&ab>=ca){var m=midpoint(a,b);split(out,a,m,c,normal,depth+1);split(out,m,b,c,normal,depth+1);}
        else if(bc>=ca){var m=midpoint(b,c);split(out,a,b,m,normal,depth+1);split(out,a,m,c,normal,depth+1);}
        else{var m=midpoint(c,a);split(out,a,b,m,normal,depth+1);split(out,m,b,c,normal,depth+1);}
    }
    private static List<ModelPart.Polygon> refine(List<ModelPart.Polygon> source){
        var out=new ArrayList<ModelPart.Polygon>();for(var face:source){var v=face.vertices();split(out,v[0],v[1],v[2],face.normal(),0);if(v[3]!=v[2])split(out,v[0],v[2],v[3],face.normal(),0);}return out;
    }
    /** A cylindrical arc cups the wings around the wearer; all layers share its smooth deformation. */
    public static final class FlexCube extends ModelPart.Cube {
        private final List<ModelPart.Polygon> mesh;float curveY=REST_LIFT,curveZ=3.2F,radius=REST_RADIUS;
        FlexCube(ModelPart.Cube source,List<ModelPart.Polygon> mesh){
            super(0,0,source.minX,source.minY,source.minZ,source.maxX-source.minX,source.maxY-source.minY,source.maxZ-source.minZ,0,0,0,false,1,1,EnumSet.allOf(Direction.class));this.mesh=mesh;
        }
        @Override public void compile(PoseStack.Pose pose,VertexConsumer consumer,int light,int overlay,int color){
            var point=new Vector3f();var normal=new Vector3f();var worldNormal=new Vector3f();
            for(var face:mesh)for(var vertex:face.vertices()){
                float x=vertex.x(),weight=x*x/2500F,dy=2*x*curveY/2500F,dz=2*x*curveZ/2500F;
                float z=vertex.z()+weight*curveZ,theta=Math.abs(x)/radius;
                float cosine=(float)Math.cos(theta),sine=Math.copySign((float)Math.sin(theta),x),radial=1+z/radius;
                // Arc length is measured along the authored span, preserving feather/scale spacing.
                pose.pose().transformPosition((radius+z)*sine/16,(vertex.y()+weight*curveY)/16,(radius*(cosine-1)+z*cosine)/16,point);
                var n=face.normal();float nx=(n.x()-dy*n.y()-dz*n.z())/radial;
                normal.set(cosine*nx+sine*n.z(),n.y(),-sine*nx+cosine*n.z()).normalize();pose.transformNormal(normal,worldNormal);
                consumer.addVertex(point.x,point.y,point.z,color,vertex.u(),vertex.v(),overlay,light,worldNormal.x,worldNormal.y,worldNormal.z);
            }
        }
    }
    private WingPanelMesh() { }
}
