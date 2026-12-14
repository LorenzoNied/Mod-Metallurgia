package com.metallurgia.client.mesh;
import java.util.ArrayList;
import java.util.List;

import com.metallurgia.client.pose.DisplayItemPose;
/** Cut-corner plinth, fine frame and smooth continuous glazing, sized around the actual item. */
public final class DisplayCaseGeometry {
 public static final List<String> MATERIALS=List.of("stone","velvet","iron","brass","glass");
 public record Part(String material,DisplayItemPose.Box box){}
 private static void box(List<Part> out,String mat,float x,float y,float z,float X,float Y,float Z){out.add(new Part(mat,new DisplayItemPose.Box(x,y,z,X,Y,Z)));}
 private static void oct(List<Part> out,String mat,float x,float y,float z,float X,float Y,float Z,float c){
  box(out,mat,x+c,y,z,X-c,Y,Z);box(out,mat,x,y,z+c,x+c,Y,Z-c);box(out,mat,X-c,y,z+c,X,Y,Z-c);
 }
 public static List<Part> build(DisplayItemPose.Enclosure enclosure){
  float l=.5f-enclosure.half(),r=.5f+enclosure.half(),top=enclosure.top();var out=new ArrayList<Part>();
  oct(out,"stone",l-.15f,0,l-.15f,r+.15f,.10f,r+.15f,.13f);oct(out,"brass",l-.105f,.10f,l-.105f,r+.105f,.125f,r+.105f,.115f);
  oct(out,"stone",l-.09f,.125f,l-.09f,r+.09f,.255f,r+.09f,.11f);oct(out,"iron",l-.04f,.255f,l-.04f,r+.04f,.282f,r+.04f,.09f);
  oct(out,"velvet",l+.055f,.282f,l+.055f,r-.055f,.303f,r-.055f,.07f);
  for(float x:new float[]{l,r})for(float z:new float[]{l,r}){
   box(out,"iron",x-.031f,.28f,z-.031f,x+.031f,top+.025f,z+.031f);
   box(out,"brass",x-.057f,.28f,z-.057f,x+.057f,.365f,z+.057f);box(out,"brass",x-.049f,top-.075f,z-.049f,x+.049f,top+.065f,z+.049f);
   box(out,"stone",x-.082f,.13f,z-.082f,x+.082f,.26f,z+.082f);
  }
  for(float y:new float[]{.31f,top-.07f}){
   for(float z:new float[]{l,r}){box(out,"iron",l,y,z-.031f,r,y+.043f,z+.031f);box(out,"brass",l+.05f,y+.043f,z-.024f,r-.05f,y+.055f,z+.024f);}
   for(float x:new float[]{l,r}){box(out,"iron",x-.031f,y,l,x+.031f,y+.043f,r);box(out,"brass",x-.024f,y+.043f,l+.05f,x+.024f,y+.055f,r-.05f);}
  }
  box(out,"brass",.43f,.312f,l-.052f,.57f,.405f,l-.026f);box(out,"iron",.475f,.335f,l-.058f,.525f,.382f,l-.05f);
  for(float z:new float[]{l,r}){box(out,"brass",.43f,top+.025f,z-.025f,.57f,top+.065f,z+.025f);box(out,"brass",.47f,top+.065f,z-.021f,.53f,top+.12f,z+.021f);}
  box(out,"glass",l+.04f,.37f,l-.012f,r-.04f,top-.075f,l+.012f);box(out,"glass",l+.04f,.37f,r-.012f,r-.04f,top-.075f,r+.012f);
  box(out,"glass",l-.012f,.37f,l+.04f,l+.012f,top-.075f,r-.04f);box(out,"glass",r-.012f,.37f,l+.04f,r+.012f,top-.075f,r-.04f);
  box(out,"glass",l+.04f,top-.03f,l+.04f,r-.04f,top-.012f,r-.04f);return List.copyOf(out);
 }
 private DisplayCaseGeometry(){}
}
