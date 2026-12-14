"""User-requested demon horns and closed Ascendite breastplate, above V56."""
from pathlib import Path
import argparse
import fusion_armor_v56 as v56
import fusion_armor_v54 as writer
from fusion_armor_epic_v55 import blade
from fusion_armor_v53 import ASSET,read,write

CHANGED={'infernite','ascendite'}
class FusionSuit57(v56.FusionSuit56):
 def build(self):
  super().build();first=len(self.cs)
  if self.mid=='infernite':
   # The two old broad pyramids read as ears rather than volumetric horns.
   self.cs[:]=[c for c in self.cs if not any(k in c['name'] for k in ('infernal56_great_tapered_horn','infernal56_horn_ash_collar','infernal56_horn_ember_vein'))]
   first=len(self.cs)
   for side in (-1,1):
    path=[(side*x,y,z) for x,y,z in ((3.9,-8.1,.8),(6.2,-9.5,-.5),(8.7,-12,-1.1),(9.7,-15.6,-.2),(9.3,-19,1),(7.7,-22,1.9),(6.1,-23.8,2.1))]
    widths=(4.15,3.7,3.1,2.4,1.65)
    for j,(a,b) in enumerate(zip(path[:-2],path[1:-1])):
     q=self.beam('head','head','infernal57_demon_horn_curve',a,b,widths[j],widths[j]*.92,'metal');q['finish']='etched'
    blade(self,'head','head','infernal57_demon_horn_point',path[-2],path[-1],1.35,1.25)
    self.panel('head','head','infernal57_horn_root_ring',(side*4.8,-8.65,.25),(4.5,1.1,4.3),'trim',(0,0,side*39))
    self.path('head','head','infernal57_horn_ember_fissure',[(side*5.5,-9.7,-2.35),(side*7.8,-12.2,-2.7),(side*8.9,-15.3,-1.65)],.32,.28,'accent')
  elif self.mid=='ascendite':
   # Solid overlapping steel behind the separated leaf reliefs and heartstone.
   for side in (-1,1):self.panel('chest','body','ascend57_closed_pectoral_bridge',(side*1.25,3.65,-4.05),(4.25,6.8,2.35),'metal',(0,-side*7,0))
   self.panel('chest','body','ascend57_clavicle_inner_bridge',(0,.85,-3.8),(3.8,1.8,1.95),'metal')
  for j,c in enumerate(self.cs[first:]):c['name']='fusion57_fix_'+str(j)+'_'+c['name']
  return self.cs

def generate(output):
 # Stable seven-material enumeration preserves every other set byte-for-byte.
 writer.generate(output,material_profiles=v56.PROFILES,suit_type=FusionSuit57,painter=v56.paint,revision=57)
 for mid in v56.PROFILES:
  p=Path(output)/ASSET/f'armor_designs/{mid}.json';d=read(p)
  d.update(visual_revision='fusion-refined-v56',texture_revision='moving-runes-polished-v56',independent_outer_shells=True,epic_silhouette=True,enlarged_fauld=True)
  d['authorship']={'geometry':'Original V56 refinements; upright mirrored pyramid gems; fitted helmet ornaments and raised dorsal relief','texture':'Minecraft pixels, selective LabPBR metal and seven distinct moving rune patterns','references':'docs/ARMADURAS_FUSAO_V56.md'}
  d['palette'].update(finish=v56.FINISHES[mid]['color'],enamel=v56.FINISHES[mid]['enamel']);d['color_hierarchy']['auxiliary_finishes']=v56.FINISHES[mid]
  d['integrated_wings']=any('wing55_' in c['name'] for c in d['cubes']);d['animation']={'frames':16,'ticks_per_frame':6};d['animation_pattern']=v56.PATTERNS[v56.PROFILES[mid][3]]
  d['upright_core']=mid in ('astral_crystal','ascendite','cataclysmite')
  if mid in CHANGED:
   d['visual_revision']='fusion-fitted-v57';d['authorship']['geometry']+='; V57 curved volumetric demon horns / closed Ascendite breastplate'
  write(p,d);v56.animate(output,mid,d)

def main():
 p=argparse.ArgumentParser();p.add_argument('--output',type=Path,default=v56.ROOT/'work/weapons_v57/armor-stage');p.add_argument('--apply',action='store_true');a=p.parse_args();generate(a.output)
 if a.apply:
  # Unchanged sets can reuse their exact native icons; changed sets must have
  # their newly rendered icons available, as in the previous generation flow.
  import shutil
  for mid in v56.PROFILES:
   if mid in CHANGED:continue
   for kind in v56.KINDS:
    rel=ASSET/f'textures/item/armor_v4/{mid}/{kind}.png';dest=a.output/rel;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(v56.ROOT/rel,dest)
  v56.install(a.output)
if __name__=='__main__':main()
