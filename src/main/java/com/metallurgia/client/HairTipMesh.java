package com.metallurgia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/** Client-only pointed hair tips. Triangle UVs preserve one texel per model unit. */
final class HairTipMesh {
    private HairTipMesh() { }
    static void apply(ModelPart part, int textureWidth, int textureHeight, boolean tipAtMinimumY) {
        part.visit(new PoseStack(), (pose,path,index,cube) -> {
            float loX=Float.POSITIVE_INFINITY,loY=loX,loZ=loX;
            float hiX=Float.NEGATIVE_INFINITY,hiY=hiX,hiZ=hiX;
            for (var polygon:cube.polygons) for (var vertex:polygon.vertices()) {
                loX=Math.min(loX,vertex.x());hiX=Math.max(hiX,vertex.x());
                loY=Math.min(loY,vertex.y());hiY=Math.max(hiY,vertex.y());
                loZ=Math.min(loZ,vertex.z());hiZ=Math.max(hiZ,vertex.z());
            }
            float midX=(loX+hiX)*.5F,midZ=(loZ+hiZ)*.5F;
            float height=hiY-loY,width=hiX-loX,depth=hiZ-loZ;
            float tipY=tipAtMinimumY?loY:hiY;
            for(int i=0;i<cube.polygons.length;i++) {
                var polygon=cube.polygons[i];var vertices=polygon.vertices().clone();
                float minU=Float.POSITIVE_INFINITY,maxU=Float.NEGATIVE_INFINITY,minV=minU;
                for(var vertex:vertices){minU=Math.min(minU,vertex.u());maxU=Math.max(maxU,vertex.u());minV=Math.min(minV,vertex.v());}
                var normal=polygon.normal();boolean side=Math.abs(normal.y())<.9F;
                float inset=Math.abs(normal.x())>.5F?width*.5F:depth*.5F;
                float slopedHeight=(float)Math.hypot(height,inset);
                for(int j=0;j<vertices.length;j++) {
                    var v=vertices[j];boolean tip=Math.abs(v.y()-tipY)<.0001F;
                    float u=side&&tip?(minU+maxU)*.5F:v.u();
                    float vv=side?minV+(tip?slopedHeight/textureHeight:0):v.v();
                    vertices[j]=new ModelPart.Vertex(tip?midX:v.x(),v.y(),tip?midZ:v.z(),u,vv);
                }
                var newNormal=new Vector3f(normal);
                if(side) {
                    float ny=(tipAtMinimumY?-1:1)*inset;
                    newNormal.set(normal.x()*height,ny,normal.z()*height).normalize();
                }
                cube.polygons[i]=new ModelPart.Polygon(vertices,newNormal);
            }
        });
    }
    // Sodium caches axis-aligned cuboids before our authored UVs and points are applied.
    // A cube-local override retains the vanilla vertex path only for edited armor meshes.
    private static final Field CUBES;
    static {
        try { CUBES=ModelPart.class.getDeclaredField("cubes");CUBES.setAccessible(true); }
        catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
    }
    @SuppressWarnings("unchecked")
    static void retainAuthoredMesh(ModelPart part) {
        try {
            var original=(List<ModelPart.Cube>)CUBES.get(part);
            var replacement=new ArrayList<ModelPart.Cube>(original.size());
            for(var cube:original)replacement.add(cube instanceof AuthoredCube || cube instanceof WingPanelMesh.FlexCube ?cube:new AuthoredCube(cube));
            CUBES.set(part,replacement);
        } catch(IllegalAccessException e){throw new IllegalStateException("Cannot retain authored armor geometry",e);}
    }
    @SuppressWarnings("unchecked")
    static java.util.List<ModelPart.Cube> sourceCubes(ModelPart part) {
        try { return (java.util.List<ModelPart.Cube>)CUBES.get(part); }
        catch(IllegalAccessException e){throw new IllegalStateException(e);}
    }
    static void setCubes(ModelPart part,java.util.List<ModelPart.Cube> cubes) {
        try { CUBES.set(part,cubes); } catch(IllegalAccessException e){throw new IllegalStateException(e);}
    }
    static ModelPart.Cube authoredCube(ModelPart.Cube source,java.util.List<ModelPart.Polygon> faces) {
        return new AuthoredCube(source,faces.toArray(ModelPart.Polygon[]::new));
    }
    private static final class AuthoredCube extends ModelPart.Cube {
        private final ModelPart.Polygon[] drawn;
        AuthoredCube(ModelPart.Cube source) {this(source,null);}
        AuthoredCube(ModelPart.Cube source,ModelPart.Polygon[] mesh) {
            super(0,0,source.minX,source.minY,source.minZ,
                    source.maxX-source.minX,source.maxY-source.minY,source.maxZ-source.minZ,
                    0,0,0,false,1,1,EnumSet.allOf(Direction.class));
            System.arraycopy(source.polygons,0,polygons,0,source.polygons.length);
            drawn=mesh==null?polygons:mesh;
        }
        @Override public void compile(PoseStack.Pose pose,VertexConsumer consumer,int light,int overlay,int color) {
            var position=new Vector3f();var normal=new Vector3f();
            for(var polygon:drawn){
                pose.transformNormal(polygon.normal(),normal);
                for(var v:polygon.vertices()){
                    pose.pose().transformPosition(v.worldX(),v.worldY(),v.worldZ(),position);
                    consumer.addVertex(position.x(),position.y(),position.z(),color,v.u(),v.v(),overlay,light,normal.x(),normal.y(),normal.z());
                }
            }
        }
    }

}
