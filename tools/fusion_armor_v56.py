"""V56: aligned faceted gems, epic fitted ornaments and seven moving pixel patterns."""
from pathlib import Path
import argparse,copy,math,shutil
import numpy as np
from PIL import Image
import fusion_armor_v55 as prior
import fusion_armor_v54 as writer
from fusion_armor_v53 import ROOT,ASSET,KINDS,read,write,net_size,tilekey
from fusion_armor_details_v56 import gem,refinements,GOLD
PROFILES=copy.deepcopy(prior.PROFILES)
FINISHES=copy.deepcopy(prior.FINISHES)
FINISHES['animic_crystal']={'name':'ouro ritual e bronze envelhecido','color':GOLD,'enamel':'#987350'}
PATTERNS={'star':'diagonal constellation sweep','seal':'travelling ritual glyphs','prism':'alternating faceted glints','tree':'ascending living veins','fang':'slow ember engraving','storm':'travelling electrical charge','ember':'rising furnace embers'}

class FusionSuit56(prior.FusionSuit55):
 def enamel(self,slot,part,name,center,size,r=(0,0,0),kind='color',mat='trim'):
  c=self.panel(slot,part,name,center,size,mat,r,finish='finish56_'+kind);c['paint_color']=FINISHES[self.mid][kind];return c
 def jewel(self,slot,part,name,center,w,h,mat='accent',tone=0):
  if name in ('epic_fusion_core','elder_heart') and self.theme in ('star','tree','storm'):
   x,y,z=center
   gem(self,slot,part,'fusion56_upright_core_setting',(x,y,z-.05),w+1.25,h+1.45,'metal',1.)
   return gem(self,slot,part,'fusion56_upright_core',(x,y,z-.85),w+.2,h+.5,mat,1.15)
  return super().jewel(slot,part,name,center,w,h,mat,tone)
 def build(self):
  super().build();refinements(self)
  for i,c in enumerate(self.cs):
   c['name']='fusion56_'+str(i)+'_'+c['name'].split('fusion55_',1)[-1]
   c['tone']=0
  return self.cs

def paint(s,cs,mail=False):
 im,sp,no,roles,tones=prior.paint(s,cs,mail)
 # Gilded oni details are reflective metal, rather than the old ivory dielectric finish.
 spec=np.array(sp);done=set()
 for c in cs:
  if not(c.get('gilded_metal') or c['finish']=='finish56_enamel'):continue
  key=tilekey(c)
  if key in done:continue
  done.add(key);u,v=c['uv'];w,h,d=net_size(c)
  rect=(u-2,v-2,u+2*(w+d)+2,v+h+d+2);alpha=np.array(im.crop(rect))[:,:,3]>0
  patch=spec[rect[1]:rect[3],rect[0]:rect[2]];patch[alpha,0]=232 if c.get('gilded_metal') else 215;patch[alpha,1]=230 if c.get('gilded_metal') else 12;patch[alpha,2]=0;patch[alpha,3]=0
 return im,Image.fromarray(spec),no,roles,tones

def animate(output,mid,design):
 a=Path(output)/ASSET;theme=PROFILES[mid][3];index=list(PROFILES).index(mid);size=design['emissive_texture_size']
 albedo=Image.open(a/f'textures/entity/equipment/humanoid/armor_v4/{mid}/plate.png').convert('RGBA')
 frames=[Image.new('RGBA',size) for _ in range(16)];done=set()
 for c in design['cubes']:
  if c['material']!='accent' or tilekey(c) in done:continue
  done.add(tilekey(c));u,v=c['uv'];gu,gv=c['emissive_uv'];w,h,d=net_size(c)
  tile=np.array(albedo.crop((u,v,u+2*(w+d),v+h+d)));yy,xx=np.indices(tile.shape[:2]);mask=tile[:,:,3]>0
  for f in range(16):
   phase=f*math.tau/16
   coord={'star':xx+yy,'seal':yy*1.4-xx*.4,'prism':yy-xx,'tree':yy,'fang':xx*.5+yy,'storm':xx+yy*1.8,'ember':yy-xx*.35}[theme]
   wave=np.sin(coord*.65-phase+index*.6)
   if theme=='star':spark=((xx+2*yy-f)%16==0)
   elif theme=='seal':spark=((yy-f//2)%8==0)&(xx%3!=0)
   elif theme=='prism':spark=((yy-xx-f)%8==0)
   elif theme=='tree':spark=((yy+f)%8==0)&((xx+yy)%3==0)
   elif theme=='fang':spark=((xx+yy-f//2)%8==0)
   elif theme=='storm':spark=((xx+yy*2-f*2)%16==0)
   else:spark=((yy+f)%8==0)&((xx*2+yy)%4==0)
   out=tile.copy();brightness=.71+.13*wave+.16*spark
   out[:,:,:3]=np.clip(tile[:,:,:3]*brightness[:,:,None],0,255).astype(np.uint8)
   out[:,:,3]=np.where(mask,119+22*wave+26*spark,0).astype(np.uint8)
   frames[f].paste(Image.fromarray(out),(gu,gv))
 folder=a/f'textures/entity/armor_fx_v4/{mid}'
 for i,im in enumerate(frames):
  im.save(folder/f'{i}.png');spec=np.zeros((size[1],size[0],4),np.uint8);spec[:,:,1]=12;spec[:,:,3]=np.array(im)[:,:,3];Image.fromarray(spec).save(folder/f'{i}_s.png')

def generate(output):
 report=writer.generate(output,material_profiles=PROFILES,suit_type=FusionSuit56,painter=paint,revision=56)
 for mid in PROFILES:
  path=Path(output)/ASSET/f'armor_designs/{mid}.json';d=read(path)
  d.update(visual_revision='fusion-refined-v56',texture_revision='moving-runes-polished-v56',independent_outer_shells=True,epic_silhouette=True,enlarged_fauld=True)
  d['authorship']={'geometry':'Original V56 refinements; upright mirrored pyramid gems; fitted helmet ornaments and raised dorsal relief','texture':'Minecraft pixels, selective LabPBR metal and seven distinct moving rune patterns','references':'docs/ARMADURAS_FUSAO_V56.md'}
  d['palette'].update(finish=FINISHES[mid]['color'],enamel=FINISHES[mid]['enamel']);d['color_hierarchy']['auxiliary_finishes']=FINISHES[mid]
  d['integrated_wings']=any('wing55_' in c['name'] for c in d['cubes']);d['animation']={'frames':16,'ticks_per_frame':6};d['animation_pattern']=PATTERNS[PROFILES[mid][3]]
  d['upright_core']=mid in ('astral_crystal','ascendite','cataclysmite');write(path,d);animate(output,mid,d)
 write(Path(output)/'fusion_armor_v56_report.json',{'revision':'V56','sets':report,'pieces':28,'game_launched':False});return report

def install(stage):
 stage=Path(stage);owned=[]
 for mid in PROFILES:
  for kind in KINDS:assert (stage/ASSET/f'textures/item/armor_v4/{mid}/{kind}.png').exists(),'Render native inventory icons first'
 for folder in ('src/main/resources','src/generated/resources'):
  for p in (stage/folder).rglob('*'):
   if p.is_file():
    rel=p.relative_to(stage);dest=ROOT/rel;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dest);owned.append(rel.as_posix())
 write(ROOT/'work/armor_v56/installed.json',owned);print('Installed',len(owned),'V56 resources')
def main():
 p=argparse.ArgumentParser();p.add_argument('--output',type=Path,default=ROOT/'work/armor_v56/stage');p.add_argument('--apply',action='store_true');a=p.parse_args();generate(a.output)
 if a.apply:install(a.output)
if __name__=='__main__':main()
