package com.metallurgia.client.mesh;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelPart;

/** Maps each face at an exact physical texel density without rounding its geometry. */
public final class PixelUvMapper {
    private PixelUvMapper() { }
    public static float[][] read(JsonObject object) {
        if (!object.has("uv_faces")) return null;
        var values=object.getAsJsonArray("uv_faces");
        if (values.size()!=6) throw new IllegalArgumentException("Expected six face UV origins");
        float[][] result=new float[6][2];
        for (int i=0;i<6;i++) {
            var pair=values.get(i).getAsJsonArray();
            result[i][0]=pair.get(0).getAsFloat();result[i][1]=pair.get(1).getAsFloat();
        }
        return result;
    }
    public static void apply(ModelPart part,float[] from,float[] to,int u,int v,float density,float[][] faces,int width,int height) {
        float w=to[0]-from[0],d=to[2]-from[2];
        float[][] original={{u+d,v},{u+d+w,v},{u,v+d},{u+d,v+d},{u+d+w,v+d},{u+2*d+w,v+d}};
        part.visit(new PoseStack(),(pose,path,index,cube)->{
            for (int i=0;i<cube.polygons.length;i++) {
                var polygon=cube.polygons[i];var vertices=polygon.vertices().clone();
                float minU=Float.POSITIVE_INFINITY,minV=Float.POSITIVE_INFINITY;
                for (var vertex:vertices) {minU=Math.min(minU,vertex.u()*width);minV=Math.min(minV,vertex.v()*height);}
                int face=0;float nearest=Float.POSITIVE_INFINITY;
                for (int k=0;k<6;k++) {
                    float distance=Math.abs(minU-original[k][0])+Math.abs(minV-original[k][1]);
                    if (distance<nearest) {nearest=distance;face=k;}
                }
                for (int k=0;k<vertices.length;k++) {
                    var vertex=vertices[k];
                    vertices[k]=vertex.remap((faces[face][0]+(vertex.u()*width-minU)*density)/width,
                            (faces[face][1]+(vertex.v()*height-minV)*density)/height);
                }
                cube.polygons[i]=new ModelPart.Polygon(vertices,polygon.normal());
            }
        });
    }
}
