package com.metallurgia.client;



import java.util.Set;

import com.metallurgia.accessory.Accessories;

import com.metallurgia.accessory.AccessoryEffect;

import com.metallurgia.forging.ForgedKind;

import com.metallurgia.metal.Metal;

import com.metallurgia.registry.ModDataComponents;

import com.metallurgia.registry.ModItems;

import com.mojang.blaze3d.vertex.PoseStack;

import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;

import net.minecraft.client.model.player.PlayerModel;

import net.minecraft.client.renderer.SubmitNodeCollector;

import net.minecraft.client.renderer.entity.RenderLayerParent;

import net.minecraft.client.renderer.entity.layers.RenderLayer;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

import net.minecraft.world.entity.LivingEntity;

import net.minecraft.client.renderer.item.ItemStackRenderState;

import net.minecraft.client.renderer.texture.OverlayTexture;

import net.minecraft.world.entity.player.Player;

import net.minecraft.world.item.ItemDisplayContext;

import net.minecraft.world.item.ItemStack;



/** Shared client-only appearance; preview mannequins do not gain accessory powers. */

public final class AccessoryVisuals {

    private final FantasyEffectModels visuals=new FantasyEffectModels();
    private final ForgedArmorRenderer.Adornments adornments=new ForgedArmorRenderer.Adornments();

    private void model(String name,PoseStack pose,SubmitNodeCollector collector,HumanoidRenderState state,int color,float scale,float opacity){visuals.draw(name,pose,collector,state,color,scale,opacity);}

    public void draw(AccessoryEffect effect,PoseStack pose,SubmitNodeCollector collector,int light,HumanoidRenderState state,Metal metal,int color,float t,boolean preview){
        draw(effect,pose,collector,light,state,metal,color,t,preview,effect.defaultDyeColor());
    }
    public void draw(AccessoryEffect effect,PoseStack pose,SubmitNodeCollector collector,int light,HumanoidRenderState state,Metal metal,int color,float t,boolean preview,int dyeColor){

        if(effect.isArmorAdornment()){adornments.draw(effect.id,pose,collector,state,light,dyeColor);return;}
        if(effect.isGuardian()) {

            Metal identity=effect.guardianMetal==null?metal:effect.guardianMetal;

            pose.translate(0,.9+Math.sin(t*.025)*.045,1.12);

            model(effect.guardianMetal==null?"guardian":"guardian_"+identity.id(),pose,collector,state,0xFF000000|brighten(identity.color()),1.65F,.62F);

            return;

        }

        switch(effect){

            case CELESTIAL_THRONE->{pose.translate(0,1.6,1.35);model("celestial_throne",pose,collector,state,color,1.25F,.72F);}

            case PHOENIX_MANTLE->{pose.translate(0,2.45,1.1);model("phoenix_mantle",pose,collector,state,0xFFFFFFFF,1.55F,.88F);}

            case ABYSSAL_CROWN->{pose.translate(0,1.9,1.45);model("abyssal_crown",pose,collector,state,color,1.15F,.76F);}

            case RUNIC_MONOLITHS->{pose.translate(0,1.2,1.65);model("runic_monoliths",pose,collector,state,color,1.25F,.82F);}



            case DRAGON_SPIRIT->{pose.translate(-.65,2.05,.55);pose.rotateDegrees(Axis.YP,(float)Math.sin(t*.015)*18);model("dragon_spirit",pose,collector,state,color,.9F,.65F);}

            case CELESTIAL_MANTLE->{pose.translate(0,1.45,.45);model("celestial_mantle",pose,collector,state,color,.75F,.75F);}

            case VOID_RIFT->{pose.translate(0,1.5,1);pose.rotateDegrees(Axis.ZP,t*.25F);model("void_rift",pose,collector,state,color,1.3F,.65F);}

            case CRYSTAL_CHOIR->{pose.translate(0,2.15,0);pose.rotateDegrees(Axis.YP,t*.9F);model("crystal_choir",pose,collector,state,color,1.15F,.9F);}

            case STORM_CROWN->{headAnchor(pose,state);pose.translate(0,.02,0);model("storm_crown",pose,collector,state,color,1,.9F);}

            case ARCANE_BLADES->{for(int j=0;j<6;j++){pose.pushPose();pose.rotateDegrees(Axis.YP,t*1.6F+j*60);pose.translate(1.35,1.25+Math.sin(t*.04+j)*.12,0);pose.rotateDegrees(Axis.ZP,15);model("arcane_blade",pose,collector,state,color,.8F,.9F);pose.popPose();}}

            default->{}

            case ORBITING_SWORDS->{

                var sword=forged(ForgedKind.LONGSWORD,metal);

                for(int k=0;k<3;k++){pose.pushPose();pose.rotateDegrees(Axis.YP,t*4+k*120);pose.translate(1.25,1.1+Math.sin((t+k*20)/12.0)*.08,0);pose.rotateDegrees(Axis.ZP,-45);pose.scale(.95F,.95F,.95F);item(sword,pose,collector,light,k);pose.popPose();}

            }

            case ORBITING_SHIELDS->{

                var shield=forged(ForgedKind.SHIELD,metal);

                for(int k=0;k<3;k++){pose.pushPose();pose.rotateDegrees(Axis.YP,-t*2.5F+k*120);pose.translate(0,1,1.3);pose.scale(.95F,.95F,.95F);item(shield,pose,collector,light,k);pose.popPose();}

            }

            case GUARDIAN_ANGEL->{

                pose.translate(0,.12+Math.sin(t*.035)*.035,1.18);

                model("guardian",pose,collector,state,color,1.8F,.34F+(float)Math.sin(t*.035)*.045F);

            }

            case COMETS->{

                for(int k=0;k<2;k++){pose.pushPose();pose.translate(0,1.1,0);pose.rotateDegrees(Axis.XP,k==0?20:-25);

                    for(int trail=0;trail<6;trail++){pose.pushPose();pose.rotateDegrees(Axis.YP,t*6+k*180-trail*9);pose.translate(1.55,0,0);int alpha=(int)(255*(1-trail*.16F));model("orb",pose,collector,state,(color&0xFFFFFF)|(alpha<<24),.65F*(1-trail*.14F),1);pose.popPose();}pose.popPose();}

            }

            case MAGIC_CIRCLE->{pose.translate(0,.07,0);pose.rotateDegrees(Axis.YP,t*1.2F);pose.rotateDegrees(Axis.XP,90);model("circle",pose,collector,state,color,1.6F,.8F);}

            case ELEMENTAL_ORBS->{

                for(int k=0;k<3;k++){pose.pushPose();pose.rotateDegrees(Axis.YP,t*3+k*120);pose.translate(1.1,1.35+Math.sin((t+k*15)/8.0)*.12,0);pose.rotateDegrees(Axis.YP,t*2);model("orb",pose,collector,state,color,.55F,1);pose.popPose();}

            }

            case WINGS_OF_LIGHT->{pose.translate(0,1.45,.4);model("light_wings",pose,collector,state,color,.8F,.75F);}

            case RUNE_HALO->{headAnchor(pose,state);pose.translate(0,.02,0);pose.rotateDegrees(Axis.XP,90);model("halo",pose,collector,state,color,1.05F,.9F);}

            case GRIMOIRE->{pose.translate(-1,1.5+Math.sin(t/14.0)*.07,-.1);pose.rotateDegrees(Axis.YP,30);pose.rotateDegrees(Axis.XP,-35);model("grimoire",pose,collector,state,color,.85F,1);}

            case CRYSTALS->{

                for(int k=0;k<4;k++){pose.pushPose();pose.rotateDegrees(Axis.YP,t*1.5F+k*90);pose.translate(1.2,.9+Math.sin((t+k*25)/10.0)*.4,0);pose.rotateDegrees(Axis.YP,t*4);model("crystal",pose,collector,state,color,.6F,.95F);pose.popPose();}

            }

            case SPECTRAL_CHAINS->{

                for(int k=0;k<12;k++){pose.pushPose();pose.translate(0,1,0);pose.rotateDegrees(Axis.XP,15);pose.rotateDegrees(Axis.YP,-t*3+k*30);pose.translate(0,0,1.25);model("chain",pose,collector,state,color,1.2F,.8F);pose.popPose();}

            }

            case SPIRIT_LANTERN->{pose.translate(.95,1.9+Math.sin(t/12.0)*.08,.25);pose.rotateDegrees(Axis.ZP,(float)Math.sin(t*.04)*5);model("lantern",pose,collector,state,color,.55F,1);}

            case SHADOW_CLONE->{pose.translate(Math.sin(t/20.0)*.08,0,.9);model("shadow",pose,collector,state,color,.85F,.22F);}

            case FLAME_CROWN->{headAnchor(pose,state);pose.translate(0,.02,0);model("crown",pose,collector,state,color,.95F,.95F);}

            case FALLING_FEATHERS->{

                for(int k=0;k<8;k++){pose.pushPose();float a=k*45+t*.35F;pose.rotateDegrees(Axis.YP,a);pose.translate(.65+(k%3)*.12,2.5-((t*.02+k*.32)%2.5),0);pose.rotateDegrees(Axis.ZP,20+(float)Math.sin((t+k*10)*.05)*25);model("feather",pose,collector,state,color,.22F,.8F);pose.popPose();}

            }

            case FAMILIAR->{pose.rotateDegrees(Axis.YP,(float)Math.sin(t/40.0)*50);pose.translate(-1,2+Math.sin(t/9.0)*.1,.35);model("familiar",pose,collector,state,color,.6F,.95F);}

            case PLANETARY_RINGS->{

                for(int k=0;k<2;k++){pose.pushPose();pose.translate(0,1,0);pose.rotateDegrees(Axis.ZP,k==0?25:-25);pose.rotateDegrees(Axis.YP,t*(k==0?2:-2.5F));pose.rotateDegrees(Axis.XP,90);model("ring",pose,collector,state,color,1,.75F);pose.popPose();}

            }

            case LIGHT_PILLAR->{if(state.walkAnimationSpeed>.05F)return;pose.translate(0,2,0);pose.rotateDegrees(Axis.YP,t*.5F);model("pillar",pose,collector,state,color,1,.5F);}

            case GRAVITY_STONES->{

                for(int k=0;k<5;k++){pose.pushPose();pose.rotateDegrees(Axis.YP,t*1.2F+k*72);pose.translate(1.25+(k%2)*.2,.5+k*.3+Math.sin((t+k*30)/16.0)*.1,0);pose.rotateDegrees(Axis.XP,t*3+k*40);pose.rotateDegrees(Axis.ZP,t*2);model("gravity_stone",pose,collector,state,color,.65F,.9F);pose.popPose();}

            }

            case ELEMENTAL_STEPS->{

                if(!preview&&state.walkAnimationSpeed<.05F)return;

                for(int k=0;k<5;k++){pose.pushPose();pose.translate(k%2==0?-.18:.18,.04,.2+k*.42);pose.rotateDegrees(Axis.XP,90);int alpha=(int)(190*(1-k*.15F));model("footprint",pose,collector,state,(color&0xFFFFFF)|(alpha<<24),.6F,1);pose.popPose();}

            }

        }

    }

    /** Effect space is feet-up; convert the actual animated head bone once. */
    private static void headAnchor(PoseStack pose,HumanoidRenderState state){
        float yaw=state.yRot, pitch=state.xRot;
        if(state instanceof net.minecraft.client.renderer.entity.state.ArmorStandRenderState stand){yaw=stand.headPose.y();pitch=stand.headPose.x();}
        pose.translate(0,state.isCrouching?1.50:1.99,0);
        pose.rotateDegrees(Axis.YP,-yaw);pose.rotateDegrees(Axis.XP,pitch);
    }

    private static ItemStack forged(ForgedKind kind,Metal metal){var stack=new ItemStack(ModItems.FORGED.get(kind).get());stack.set(ModDataComponents.CAST_METAL.get(),metal);return stack;}

    private static void item(ItemStack stack,PoseStack pose,SubmitNodeCollector collector,int light,int seed){var render=new ItemStackRenderState();Minecraft.getInstance().getItemModelResolver().updateForTopItem(render,stack,ItemDisplayContext.FIXED,Minecraft.getInstance().level,null,seed);render.submit(pose,collector,light,OverlayTexture.NO_OVERLAY,0);}

    public static int brighten(int rgb){float[] hsb=java.awt.Color.RGBtoHSB((rgb>>16)&255,(rgb>>8)&255,rgb&255,null);return java.awt.Color.HSBtoRGB(hsb[0],Math.min(hsb[1],.7F),1)&0xFFFFFF;}

}

