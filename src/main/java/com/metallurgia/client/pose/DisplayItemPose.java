package com.metallurgia.client.pose;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.metallurgia.display.DisplayType;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.AABB;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Display-only fitting in block units. Items retain their actual third-person hand scale. */
public final class DisplayItemPose {
    /** AvatarRenderer.scale for the ordinary adult player in Minecraft 26.3. */
    public static final float PLAYER_SCALE=15f/16f;
    private DisplayItemPose() {}
    public record Profile(AABB bounds, float scale, float upright, boolean pointDown) {}
    public record Placement(Matrix4f matrix, AABB bounds) {}
    public record Box(float x0,float y0,float z0,float x1,float y1,float z1) {}
    public record Enclosure(float half,float top) {}
    public record Layout(Placement[] items,float[] centers,List<Box> supports,Enclosure enclosure) {}

    private static final class Extents implements Consumer<Vector3fc> {
        int count;
        double sx,sy,sz,square;
        double x0=Double.POSITIVE_INFINITY,y0=x0,z0=x0,x1=-x0,y1=-x0,z1=-x0;
        public void accept(Vector3fc p) {
            float x=p.x(),y=p.y(),z=p.z();count++;sx+=x;sy+=y;sz+=z;square+=(double)x*x+(double)y*y+(double)z*z;
            x0=Math.min(x0,x);y0=Math.min(y0,y);z0=Math.min(z0,z);
            x1=Math.max(x1,x);y1=Math.max(y1,y);z1=Math.max(z1,z);
        }
        double variance(){return count==0?0:Math.max(0,square/count-(sx*sx+sy*sy+sz*sz)/(count*(double)count));}
    }

    public static Profile measure(ItemStackRenderState raw,ItemStackRenderState held,float upright,boolean pointDown) {
        var a=new Extents();var b=new Extents();raw.visitExtents(a);held.visitExtents(b);
        if(a.count==0)return null;
        // Both contexts expose the same model extents, transformed by the native item renderer.
        // Variance removes translation and rotation; its ratio is the authored uniform hand scale.
        float scale=a.count==b.count&&a.variance()>1e-10?(float)Math.sqrt(b.variance()/a.variance()):1;
        if(!Float.isFinite(scale)||scale<=0)scale=1;
        return new Profile(new AABB(a.x0,a.y0,a.z0,a.x1,a.y1,a.z1),scale*PLAYER_SCALE,upright,pointDown);
    }

    public static AABB transform(AABB bounds,Matrix4f matrix) {
        var result=new Extents();
        for(int x=0;x<2;x++)for(int y=0;y<2;y++)for(int z=0;z<2;z++)
            result.accept(matrix.transformPosition(new Vector3f((float)(x==0?bounds.minX:bounds.maxX),
                (float)(y==0?bounds.minY:bounds.maxY),(float)(z==0?bounds.minZ:bounds.maxZ))));
        return new AABB(result.x0,result.y0,result.z0,result.x1,result.y1,result.z1);
    }
    private static Matrix4f orientation(Profile p,float rz,float ry) {
        return new Matrix4f().rotationZ((float)Math.toRadians(rz))
            .rotateY((float)Math.toRadians(ry)).rotateZ((float)Math.toRadians(p.upright)).scale(p.scale);
    }
    private static Placement align(Profile p,float rz,float ry,float x,float y,float z,boolean bottom,boolean back) {
        var rotation=orientation(p,rz,ry);var b=transform(p.bounds,rotation);
        float dx=x-(float)((b.minX+b.maxX)/2),dy=y-(float)(bottom?b.minY:(b.minY+b.maxY)/2),
            dz=z-(float)(back?b.maxZ:(b.minZ+b.maxZ)/2);
        var matrix=new Matrix4f().translation(dx,dy,dz).mul(rotation);
        return new Placement(matrix,transform(p.bounds,matrix));
    }

    public static Layout arrange(DisplayType type,Profile[] profiles,int rotation,float time) {
        var items=new Placement[profiles.length];var centers=new float[profiles.length];var supports=new ArrayList<Box>();
        for(int i=0;i<centers.length;i++)centers[i]=.125f+.25f*i;
        if(type==DisplayType.ARMORY_RACK) {
            float[] widths=new float[4];float total=0;
            for(int i=0;i<4;i++) {
                widths[i]=profiles[i]==null?.25f:Math.max(.25f,(float)transform(profiles[i].bounds,orientation(profiles[i],0,180)).getXsize()+.12f);
                total+=widths[i];
            }
            float cursor=.5f-total/2;
            for(int i=0;i<4;i++) {centers[i]=cursor+widths[i]/2;cursor+=widths[i];}
            float left=.5f-total/2,right=.5f+total/2;
            if(left<-.001f)supports.add(new Box(left,0,.25f,0,.125f,.875f));
            if(right>1.001f)supports.add(new Box(1,0,.25f,right,.125f,.875f));
            if(total>1.001f) {
                supports.add(new Box(left,.875f,.8125f,right,1,.9375f));
                supports.add(new Box(left,0,.8125f,left+.09f,1,.9375f));
                supports.add(new Box(right-.09f,0,.8125f,right,1,.9375f));
            }
        }
        float lowerTop=0,postTop=0;
        Enclosure enclosure=type==DisplayType.DISPLAY_CASE?new Enclosure(.9f,2.75f):null;
        for(int i=0;i<Math.min(type.slots,profiles.length);i++) {
            var p=profiles[i];if(p==null)continue;
            switch(type) {
                case WALL_MOUNT -> items[i]=align(p,180+45*rotation,180,.5f,.5f,.775f,false,true);
                case SHIELD_MOUNT -> items[i]=align(p,0,180,.5f,.5f,.86f,false,true);
                case KATANA_RACK -> {
                    float bottom=i==0?.38f:Math.max(.66125f,lowerTop+.10f);
                    items[i]=align(p,90,180,.5f,bottom,.32f,true,true);
                    lowerTop=(float)items[i].bounds.maxY;
                    // Additional cradles follow a raised upper tier instead of leaving the weapon floating.
                    postTop=Math.max(postTop,bottom+.1f);
                    for(float x:new float[]{.1875f,.8125f}) {
                        supports.add(new Box(x-.0625f,bottom-.065f,Math.min(.18f,(float)items[i].bounds.minZ-.01f),x+.0625f,bottom,bottom>.77f?.4375f:.328125f));
                    }
                }
                case ARMORY_RACK -> {
                    items[i]=align(p,0,180,centers[i],.1925f,.735f,true,true);
                    float shaft=items[i].matrix.m30();
                    supports.add(new Box(shaft-.035f,.125f,.8125f,shaft+.035f,1,.875f));
                    supports.add(new Box(shaft-.035f,.625f,.74f,shaft+.035f,.69f,.875f));
                }
                case PEDESTAL -> items[i]=align(p,p.pointDown?180:0,180+45*rotation,.5f,p.pointDown?.53f:.58f,.5f,true,false);
                case DISPLAY_CASE -> {
                    var b=transform(p.bounds,orientation(p,0,0));double radius=Math.hypot(b.getXsize(),b.getZsize())/2;
                    enclosure=new Enclosure(Math.max(.9f,(float)radius+.10f),Math.max(2.75f,.525f+(float)b.getYsize()));
                    items[i]=align(p,0,180+time*1.5f,.5f,.325f+(float)Math.sin(time/20)*.015f,.5f,true,false);
                }
                default -> {}
            }
        }
        if(type==DisplayType.KATANA_RACK&&postTop>.797f)for(float x:new float[]{.1875f,.8125f})
            supports.add(new Box(x-.0625f,.796875f,.4375f,x+.0625f,postTop,.5625f));
        return new Layout(items,centers,List.copyOf(supports),enclosure);
    }
}
