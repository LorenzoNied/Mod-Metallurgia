package com.metallurgia.client.render;
import com.metallurgia.client.AccessoryVisuals;
import com.metallurgia.metal.Metal;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
/** Crisp four-frame material glyph with a soft lifetime fade and gentle drift. */
public final class ArmorAuraParticle extends SingleQuadParticle {
 private final SpriteSet sprites;
 private final float baseSize,spin;
 public ArmorAuraParticle(ClientLevel level,double x,double y,double z,double vx,double vy,double vz,SpriteSet sprites,Metal metal){
  super(level,x,y,z,vx,vy,vz,sprites.first());this.sprites=sprites;this.xd=vx;this.yd=vy;this.zd=vz;hasPhysics=false;gravity=0;friction=.96F;lifetime=metal.isLegendary()?36:22;
  baseSize=metal.isLegendary()?.1F:.055F;quadSize=baseSize;spin=(metal.ordinal()%2==0?1:-1)*.035F;
  int rgb=AccessoryVisuals.brighten(metal.color());setColor(((rgb>>16)&255)/255F,((rgb>>8)&255)/255F,(rgb&255)/255F);alpha=0;setSpriteFromAge(sprites);
 }
 @Override public void tick(){super.tick();oRoll=roll;roll+=spin;setSpriteFromAge(sprites);float t=(float)age/lifetime;alpha=Math.max(0,(float)Math.sin(t*Math.PI))*.85F;quadSize=baseSize*(.65F+.35F*(float)Math.sin(t*Math.PI));}
 @Override protected Layer getLayer(){return Layer.TRANSLUCENT;}
 @Override protected int getLightCoords(float partialTick){return 15728880;}
}
