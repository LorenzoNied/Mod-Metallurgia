package com.metallurgia.client;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModArmorParticles;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.accessory.Accessories;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
/** Local ambient choreography, with a distance limit and a shared per-tick particle budget. */
public final class ArmorParticleVisuals {
 public static void register(){
  ModArmorParticles.TYPES.forEach((metal,type)->ParticleProviderRegistry.getInstance().register(type,sprites->(data,level,x,y,z,vx,vy,vz,random)->new ArmorAuraParticle(level,x,y,z,vx,vy,vz,sprites,metal)));
  ClientTickEvents.END_CLIENT_TICK.register(client->{if(client.level==null||client.player==null||client.isPaused())return;var level=client.level;long time=level.getGameTime();int budget=32;
   for(var p:level.players())if(!p.isInvisible()&&p.distanceToSqr(client.player)<4096&&!(p==client.player&&client.options.getCameraType().isFirstPerson()))budget-=emit(level,p,time,budget);
   for(var stand:level.getEntitiesOfClass(ArmorStand.class,client.player.getBoundingBox().inflate(36))){if(budget<=0)break;if(!stand.isInvisible())budget-=emit(level,stand,time,budget);}
  });
 }
 private static Metal metal(LivingEntity e){Metal m=e.getItemBySlot(EquipmentSlot.CHEST).get(ModDataComponents.CAST_METAL.get());if(m==null)return null;for(var slot:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.LEGS,EquipmentSlot.FEET})if(e.getItemBySlot(slot).get(ModDataComponents.CAST_METAL.get())!=m)return null;return m;}
 private static int emit(ClientLevel level,LivingEntity e,long t,int budget){Metal m=metal(e);if(m==null||budget<=0)return 0;int period=m.isLegendary()?6:24;if((t+e.getId()*3)%period!=0)return 0;int count=Math.min(budget,m.isLegendary()?3:1);var type=ModArmorParticles.TYPES.get(m);if(type==null)return 0;
  for(int j=0;j<count;j++){
   double a=t*.055+e.getId()*.3+j*Math.PI*2/count,r=.65+(m.ordinal()%3)*.08,y=.25+((t+j*13+m.ordinal())%45)/45.0*1.65,vx=-Math.sin(a)*.012,vz=Math.cos(a)*.012,vy=.015;
   switch(m){
    case GLACITE,GLACIAL_CRYSTAL->{y=1.7+Math.sin(a)*.4;vy=-.018;r=.85;}
    case UMBRITE,VOID_CRYSTAL,ECLIPSITE->{a=Math.floor(a/.7)*.7;y=1.3+Math.sin(t*.04+j)*.7;vy=-.006;r=.8;}
    case SOLARITE,SOLAR_CRYSTAL,RESOLVITE,ETHEREAL_CRYSTAL->{y=1.4+Math.sin(a)*.5;r=.85;vy=.006;}
    case FULGURITE,TEMPESTITE->{r=.7+(j%2)*.25;y=.4+j*.6;vx*=2;vz*=2;vy=.025;}
    case ESPERITE,SPIRIT_CRYSTAL->{y=1.7+Math.sin(a)*.35;r=.95;vy=-.008;}
    case BLOOD_CRYSTAL->{y=1.5+Math.sin(a)*.3;r=.6;vy=-.025;vx*=.4;vz*=.4;}
    default->{}
   }
   level.addParticle(type,e.getX()+Math.cos(a)*r,e.getY()+y,e.getZ()+Math.sin(a)*r,vx,vy,vz);
  }
  return count;
 }
 private ArmorParticleVisuals(){}
}
