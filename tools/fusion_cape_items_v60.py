"""Recipes, native two-layer dyeable icons and localization for the seven mantles."""
from zipfile import ZipFile
import json
from fusion_armor_v53 import ROOT,write

def resources(stage,profiles):
 with ZipFile(ROOT/'work/capes_v60/baseline-v59.jar') as z:
  for lang in ('pt_br','en_us'):
   name=f'assets/metallurgia/lang/{lang}.json';d=json.loads(z.read(name))
   for mid,p in profiles.items():
    translated={'astral_crystal':'Astral Crystal','animic_crystal':'Animic Crystal','prismatic_crystal':'Prismatic Crystal','ascendite':'Ascendite','valorite':'Valorite','cataclysmite':'Cataclysmite','infernite':'Infernite'}[mid]
    effect='armor_cape_'+mid;d['item.metallurgia.accessory_'+effect]=p[0] if lang=='pt_br' else translated+' Epic Mantle'
    d['accessory.metallurgia.'+effect+'.desc']='Capa épica tingível; equipe no slot de capa' if lang=='pt_br' else 'Dyeable epic mantle; equip in the cape slot'
   write(stage/'src/generated/resources'/name,d)
  name='data/minecraft/tags/item/cauldron_can_remove_dye.json';d=json.loads(z.read(name))
  for mid in profiles:
   item='metallurgia:accessory_armor_cape_'+mid
   if item not in d['values']:d['values'].append(item)
  write(stage/'src/generated/resources'/name,d)
 for mid in profiles:
  name='accessory_armor_cape_'+mid;folder=stage/'src/generated/resources/data/metallurgia/recipe'
  # Keep parity with ModRecipeProvider's current cape pattern and clasp component.
  write(folder/f'{name}.json',{'type':'minecraft:crafting_shaped','pattern':['WMW','ACA','WKW'],
   'key':{'W':'minecraft:white_wool','M':'metallurgia:'+mid+'_ingot','A':'minecraft:leather','C':'minecraft:amethyst_shard',
   'K':{'fabric:type':'fabric:components','base':'metallurgia:cast_piece','components':{'metallurgia:mold_shape':'metallurgia:clasp'}}},'result':{'id':'metallurgia:'+name}})
  write(folder/f'{name}_dyed.json',{'type':'minecraft:crafting_dye','dye':'#minecraft:dyes','group':'dyed_cosmetics','result':{'id':'metallurgia:'+name},'target':'metallurgia:'+name})
