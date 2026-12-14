package com.metallurgia.client.pose;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.player.Player;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

/** Shoulder-driven rounded stroke, with a shared sample and continuous distal flex. */
public final class FusionWingPose {
    public static final float SPEED=.13F;
    private static final class Sample {float age=-1,amount;boolean flying,crouching;float[][] angles;}
    private static final Int2ObjectOpenHashMap<Sample> CACHE=new Int2ObjectOpenHashMap<>();
    private static final Sample PREVIEW=new Sample();private static Object world;
    static float[][] angles(float age,float flight,boolean crouching){
        float[][] result=new float[3][4];float t=flight*flight*(3-2*flight),phase=age*SPEED;
        for(int k=0;k<3;k++){
            float wave=(float)(Math.sin(phase-k*.48F)+.12*Math.sin(2*phase-k*.62F));
            float idle=(float)Math.sin(age*.026F-k*.27F);
            result[k][0]=t*(k==0?.025F:.012F)*wave;
            result[k][1]=-(1-t)*(k==0?.11F:.035F)+t*((k==0?-.12F:-.025F)+wave*(k==0?.08F:.025F));
            // Negative local Z lifts the tips; a positive idle rotation used to drive them into the floor.
            result[k][2]=-(1-t)*(k==0?.50F:.025F)+t*((k==0?-.06F:.015F)+wave*(k==0?.245F:.035F));
            if(k==0)result[k][2]+=(1-t)*idle*.008F-(crouching?.06F:0);
            result[k][3]=k==0?-3.5F*(1-t):-.45F*(1-t);
        }return result;
    }
    static void pose(List<FlexibleWingPose.Joint> joints,float[][] angles){
        for(var j:joints){var a=angles[j.segment()];j.part().setRotation(a[0],a[1]*j.side(),a[2]*j.side());j.part().y=j.part().getInitialPose().y()+a[3];}
    }
    static float smooth(float amount,float target,float dt){
        float value=amount+(target-amount)*(1-(float)Math.exp(-Math.max(0,dt)*.18F));
        return Math.abs(value-target)<.0001F?target:value;
    }
    public static float apply(List<FlexibleWingPose.Joint> joints,HumanoidRenderState state){
        if(joints.isEmpty())return 0;var client=Minecraft.getInstance();var level=client==null?null:client.level;
        if(world!=level){CACHE.clear();PREVIEW.age=-1;world=level;}
        int id=state instanceof AvatarRenderState avatar?avatar.id:-1;boolean flying=state.isFallFlying;
        if(level!=null&&id>=0&&level.getEntity(id)instanceof Player player)flying|=player.getAbilities().flying && !player.onGround();
        var s=id<0?PREVIEW:CACHE.get(id);
        if(s==null){if(CACHE.size()>=512)CACHE.remove(CACHE.keySet().iterator().nextInt());s=new Sample();CACHE.put(id,s);}
        if(s.age!=state.ageInTicks||s.flying!=flying||s.crouching!=state.isCrouching||s.angles==null){
            float target=flying?1:0,dt=s.age<0?0:Math.max(0,state.ageInTicks-s.age);
            if(s.age<0||state.ageInTicks<s.age)s.amount=target;else s.amount=smooth(s.amount,target,dt);
            s.age=state.ageInTicks;s.flying=flying;s.crouching=state.isCrouching;s.angles=angles(state.ageInTicks,s.amount,s.crouching);
        }
        pose(joints,s.angles);return s.amount;
    }
    private FusionWingPose() { }
}
