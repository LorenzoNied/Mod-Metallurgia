package com.metallurgia.client.mesh;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.client.pose.DisplayItemPose;

import org.joml.Matrix4f;

/** Low rectangular vitrine. Its cushion and glass follow the measured hand-scale item. */
public final class HorizontalCaseGeometry {
    private HorizontalCaseGeometry() {}

    static final float CUSHION = .261f;
    public record Fit(DisplayItemPose.Placement item, float halfX, float halfZ, float lid) {}

    public static Fit fit(DisplayItemPose.Profile profile) {
        if (profile == null) return new Fit(null, 1.35f, .57f, .74f);
        float right = (float)(Math.PI/2);
        var rotation = new Matrix4f().rotationX(right).rotateZ(right).rotateY(2*right)
                .rotateZ((float)Math.toRadians(profile.upright())).scale(profile.scale());
        var b = DisplayItemPose.transform(profile.bounds(), rotation);
        var matrix = new Matrix4f().translation(.5f-(float)b.getCenter().x, CUSHION-(float)b.minY,
                .5f-(float)b.getCenter().z).mul(rotation);
        var placed = DisplayItemPose.transform(profile.bounds(), matrix);
        return new Fit(new DisplayItemPose.Placement(matrix, placed),
                Math.max(1.35f, (float)placed.getXsize()/2+.125f),
                Math.max(.57f, (float)placed.getZsize()/2+.125f),
                Math.max(.74f, (float)placed.maxY+.125f));
    }

    private static void box(List<DisplayCaseGeometry.Part> out, String m, float x,float y,float z,float X,float Y,float Z) {
        out.add(new DisplayCaseGeometry.Part(m, new DisplayItemPose.Box(x,y,z,X,Y,Z)));
    }

    private static void chamfer(List<DisplayCaseGeometry.Part> out,String m,float x,float y,float z,float X,float Y,float Z,float c) {
        box(out,m,x+c,y,z,X-c,Y,Z);
        box(out,m,x,y,z+c,x+c,Y,Z-c);
        box(out,m,X-c,y,z+c,X,Y,Z-c);
    }

    public static List<DisplayCaseGeometry.Part> build(Fit fit) {
        var out = new ArrayList<DisplayCaseGeometry.Part>();
        float l=.5f-fit.halfX, r=.5f+fit.halfX, f=.5f-fit.halfZ, b=.5f+fit.halfZ, t=fit.lid;
        chamfer(out,"stone",l-.15f,0,f-.15f,r+.15f,.072f,b+.15f,.09f);
        chamfer(out,"brass",l-.12f,.072f,f-.12f,r+.12f,.094f,b+.12f,.085f);
        chamfer(out,"stone",l-.10f,.094f,f-.10f,r+.10f,.198f,b+.10f,.082f);
        chamfer(out,"iron",l-.07f,.198f,f-.07f,r+.07f,.221f,b+.07f,.065f);
        chamfer(out,"velvet",l+.033f,.221f,f+.033f,r-.033f,CUSHION-.009f,b-.033f,.075f);
        chamfer(out,"velvet",l+.06f,CUSHION-.009f,f+.06f,r-.06f,CUSHION,b-.06f,.063f);
        for(float x : new float[]{l,r}) for(float z : new float[]{f,b}) {
            box(out,"iron",x-.025f,.22f,z-.025f,x+.025f,t+.014f,z+.025f);
            box(out,"brass",x-.049f,.221f,z-.049f,x+.049f,.305f,z+.049f);
            box(out,"brass",x-.044f,t-.049f,z-.044f,x+.044f,t+.028f,z+.044f);
        }
        for(float y : new float[]{.225f,t-.033f}) {
            for(float z : new float[]{f,b}) {
                box(out,"iron",l+.02f,y,z-.028f,r-.02f,y+.034f,z+.028f);
                box(out,"brass",l+.042f,y+.034f,z-.017f,r-.042f,y+.045f,z+.017f);
            }
            for(float x : new float[]{l,r}) {
                box(out,"iron",x-.028f,y,f+.02f,x+.028f,y+.034f,b-.02f);
                box(out,"brass",x-.017f,y+.034f,f+.042f,x+.017f,y+.045f,b-.042f);
            }
        }
        // Front locks and a recessed bronze plaque on the stone plinth.
        for(float x : new float[]{.5f-fit.halfX*.62f,.5f+fit.halfX*.62f}) {
            box(out,"brass",x-.055f,t-.086f,f-.042f,x+.055f,t+.019f,f-.018f);
            box(out,"iron",x-.016f,t-.067f,f-.049f,x+.016f,t-.043f,f-.041f);
        }
        box(out,"brass",.345f,.101f,f-.109f,.655f,.191f,f-.098f);
        box(out,"iron",.369f,.112f,f-.114f,.631f,.18f,f-.108f);
        box(out,"brass",.427f,.139f,f-.118f,.573f,.151f,f-.113f);
        for(float z : new float[]{f,b})
            box(out,"glass",l+.022f,.27f,z-.01f,r-.022f,t-.024f,z+.01f);
        for(float x : new float[]{l,r})
            box(out,"glass",x-.01f,.27f,f+.022f,x+.01f,t-.024f,b-.022f);
        box(out,"glass",l+.022f,t-.018f,f+.022f,r-.022f,t-.006f,b-.022f);
        return List.copyOf(out);
    }
}
