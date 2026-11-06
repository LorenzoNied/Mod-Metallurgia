package com.metallurgia.gametest;
import java.util.*;
import com.metallurgia.accessory.*;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.forging.*;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.*;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;

/** Integration checks for material-specific crafts and shared guardian protection. */
public class GuardianGameTests {
 static ItemStack core(Metal m){var s=CastPieces.cold(m,ModRegistries.shapeKey("accessory_core"));s.set(ModDataComponents.PIECE_STAGE.get(),com.metallurgia.casting.PieceStage.FORGED);return s;} // beaten on the anvil
 static void suit(ServerPlayer p,Metal m){for(var k:new ForgedKind[]{ForgedKind.HELMET,ForgedKind.CHESTPLATE,ForgedKind.LEGGINGS,ForgedKind.BOOTS}){var s=new ItemStack(ModItems.FORGED.get(k).get());ForgedStats.apply(s,k,m,80,true,p.level().registryAccess());p.setItemSlot(k.slot,s);}}
 static void wear(ServerPlayer p,AccessoryEffect e){for(int slot=0;slot<Accessories.SLOTS;slot++)Accessories.setWorn(p,slot,ItemStack.EMPTY);Accessories.setWorn(p,0,new ItemStack(ModItems.ACCESSORIES.get(e).get()));}
 @GameTest public void guardianCraftsRequireTheirOwnCore(GameTestHelper h){
  var reg=h.getLevel().registryAccess();int count=0;
  for(var e:AccessoryEffect.values())if(e.guardianMetal!=null){
   var grid=List.of(core(e.guardianMetal),new ItemStack(Items.TOTEM_OF_UNDYING),new ItemStack(e.extra,4));var result=AssemblyRecipe.find(grid,reg);
   h.assertTrue(result!=null&&result.is(ModItems.ACCESSORIES.get(e).get()),"Individual guardian craft: "+e.id);
   var wrong=e.guardianMetal==Metal.IGNITE?Metal.GLACITE:Metal.IGNITE;
   h.assertTrue(AssemblyRecipe.find(List.of(core(wrong),new ItemStack(Items.TOTEM_OF_UNDYING),new ItemStack(e.extra,4)),reg)==null,"Wrong material cannot craft "+e.id);
   h.assertTrue(AssemblyRecipe.find(List.of(core(e.guardianMetal),new ItemStack(Items.TOTEM_OF_UNDYING),new ItemStack(e.extra,3)),reg)==null,"Exact ingredient quantity for "+e.id);count++;
  }
  h.assertTrue(count==19,"Nineteen distinct guardian recipes");
  var old=AccessoryEffect.GUARDIAN_ANGEL;var made=AssemblyRecipe.find(List.of(core(Metal.IGNITE),new ItemStack(old.extra)),reg);h.assertTrue(made!=null&&made.is(ModItems.ACCESSORIES.get(old).get()),"Original angel recipe retained");h.succeed();
 }
 @GameTest public void newAccessoriesRequireLegendaryCores(GameTestHelper h){
  for(var e:new AccessoryEffect[]{AccessoryEffect.DRAGON_SPIRIT,AccessoryEffect.CELESTIAL_MANTLE,AccessoryEffect.VOID_RIFT,AccessoryEffect.CRYSTAL_CHOIR,AccessoryEffect.STORM_CROWN,AccessoryEffect.ARCANE_BLADES}){
   var made=AssemblyRecipe.find(List.of(core(Metal.ETHEREAL_CRYSTAL),new ItemStack(e.extra)),h.getLevel().registryAccess());h.assertTrue(made!=null&&made.is(ModItems.ACCESSORIES.get(e).get()),"New accessory craft: "+e.id);
   h.assertTrue(AssemblyRecipe.find(List.of(core(Metal.IRON),new ItemStack(e.extra)),h.getLevel().registryAccess())==null,"Common metal core rejected: "+e.id);
  }h.succeed();
 }
 @GameTest public void guardiansShareCooldownAndNeedFullSet(GameTestHelper h){
  var p=h.makeMockServerPlayerInLevel();wear(p,AccessoryEffect.GUARDIAN_IGNITE);
  h.assertTrue(Accessories.active(p).isEmpty(),"No powers without full armor");suit(p,Metal.VOID_CRYSTAL);
  var source=h.getLevel().damageSources().generic();boolean die=ServerLivingEntityEvents.ALLOW_DEATH.invoker().allowDeath(p,source,1000);h.assertTrue(!die&&p.getHealth()==10,"Guardian prevents fatal hit and restores five hearts");
  long ready=p.getAttachedOrElse(Accessories.ANGEL_READY,0L);h.assertTrue(ready==h.getLevel().getGameTime()+Accessories.ANGEL_COOLDOWN,"Original ten-minute cooldown");
  for(var e:AccessoryEffect.values())if(e.isGuardian()){wear(p,e);h.assertTrue(ServerLivingEntityEvents.ALLOW_DEATH.invoker().allowDeath(p,source,1000),"Swapping guardian cannot bypass cooldown: "+e.id);}
  p.setAttached(Accessories.ANGEL_READY,0L);p.setItemSlot(EquipmentSlot.FEET,ItemStack.EMPTY);h.assertTrue(ServerLivingEntityEvents.ALLOW_DEATH.invoker().allowDeath(p,source,1000),"Missing armor piece disables protection");h.succeed();
 }
 @GameTest public void newAccessoryBuffsFollowEquipmentGate(GameTestHelper h)throws Exception{
  var p=h.makeMockServerPlayerInLevel();var tick=Accessories.class.getDeclaredMethod("tick",ServerPlayer.class,long.class);tick.setAccessible(true);
  AccessoryEffect[] effects={AccessoryEffect.DRAGON_SPIRIT,AccessoryEffect.CELESTIAL_MANTLE,AccessoryEffect.VOID_RIFT,AccessoryEffect.CRYSTAL_CHOIR,AccessoryEffect.STORM_CROWN,AccessoryEffect.ARCANE_BLADES};
  var buffs=List.of(MobEffects.FIRE_RESISTANCE,MobEffects.SLOW_FALLING,MobEffects.NIGHT_VISION,MobEffects.ABSORPTION,MobEffects.SPEED,MobEffects.HASTE);
  p.setOnGround(false);
  for(int i=0;i<effects.length;i++){p.removeAllEffects();wear(p,effects[i]);tick.invoke(null,p,600L);h.assertTrue(!p.hasEffect(buffs.get(i)),"Buff disabled without full set");suit(p,Metal.VOID_CRYSTAL);tick.invoke(null,p,600L);h.assertTrue(p.hasEffect(buffs.get(i)),"Expected accessory buff: "+effects[i].id);p.setItemSlot(EquipmentSlot.FEET,ItemStack.EMPTY);}
  h.succeed();
 }
 @GameTest public void epicBackCraftsAreDistinct(GameTestHelper h){
  var reg=h.getLevel().registryAccess();
  for(var e:new AccessoryEffect[]{AccessoryEffect.CELESTIAL_THRONE,AccessoryEffect.PHOENIX_MANTLE,AccessoryEffect.ABYSSAL_CROWN,AccessoryEffect.RUNIC_MONOLITHS}){
   var made=AssemblyRecipe.find(List.of(core(Metal.SOLAR_CRYSTAL),new ItemStack(e.extra,4)),reg);h.assertTrue(made!=null&&made.is(ModItems.ACCESSORIES.get(e).get()),"Four-part apparition craft: "+e.id);
   var wrong=AssemblyRecipe.find(List.of(core(Metal.SOLAR_CRYSTAL),new ItemStack(e.extra,1)),reg);h.assertTrue(wrong==null||!wrong.is(ModItems.ACCESSORIES.get(e).get()),"Single ingredient cannot craft apparition: "+e.id);
   h.assertTrue(AssemblyRecipe.find(List.of(core(Metal.IRON),new ItemStack(e.extra,4)),reg)==null,"Apparitions require legendary core");
  }
  var old=AssemblyRecipe.find(List.of(core(Metal.SOLAR_CRYSTAL),new ItemStack(Items.ECHO_SHARD)),reg);h.assertTrue(old!=null&&old.is(ModItems.ACCESSORIES.get(AccessoryEffect.SHADOW_CLONE).get()),"Original shadow craft preserved");h.succeed();
 }


 /** 4 power slots (0, 1, 6, 7); an accessory's core metal always gives its small bonus, a Life core +1 heart. */
 @GameTest public void accessoryBonusesInFourPowerSlots(GameTestHelper h){
  var p=h.makeMockServerPlayerInLevel();
  h.assertTrue(Accessories.SLOTS==8&&Accessories.isPowerSlot(0)&&Accessories.isPowerSlot(1)&&Accessories.isPowerSlot(6)&&Accessories.isPowerSlot(7)&&!Accessories.isPowerSlot(2),"Power slots 0, 1, 6, 7");
  var made=AssemblyRecipe.find(List.of(core(Metal.ESPERITE),new ItemStack(AccessoryEffect.MAGIC_CIRCLE.extra,AccessoryEffect.MAGIC_CIRCLE.extraCount())),h.getLevel().registryAccess());
  h.assertTrue(made!=null&&made.get(ModDataComponents.CAST_METAL.get())==Metal.ESPERITE,"The accessory keeps its core's metal");
  h.assertTrue(Accessories.accepts(7,made)&&!Accessories.accepts(2,made),"It goes in a power slot, not a looks slot");
  float before=p.getMaxHealth();
  Accessories.setWorn(p,7,made);AccessoryAttributes.update(p);
  h.assertTrue(p.getMaxHealth()==before+2,"Esperite (Life) in slot 7: +1 heart, got "+p.getMaxHealth());
  Accessories.setWorn(p,7,ItemStack.EMPTY);AccessoryAttributes.update(p);
  h.assertTrue(p.getMaxHealth()==before,"Taken off: the heart goes");
  h.getLevel().getServer().getPlayerList().remove(p);
  h.succeed();
 }
 @GameTest public void cosmeticRecipesUseExactCraftingGrid(GameTestHelper h){
  // Ornaments: 4 mail rings and a clasp (any metal) around the material, its item and an amethyst. Wings: Armor Bench.
  var manager=h.getLevel().getServer().getRecipeManager();var reg=h.getLevel().registryAccess();int ornaments=0,wings=0;
  ItemStack rings=CastPieces.cold(Metal.COPPER,ModRegistries.shapeKey("rings")),clasp=CastPieces.cold(Metal.IRON,ModRegistries.shapeKey("clasp"));
  for(var e:AccessoryEffect.values())if(e.isArmorAdornment()&&e.cosmeticSlotIndex()==Accessories.ORNAMENT_SLOT){
   var metal=e.armorMetal;Item material=switch(metal){case IRON->Items.IRON_INGOT;case GOLD->Items.GOLD_INGOT;case COPPER->Items.COPPER_INGOT;default->metal.isGem()?com.metallurgia.gem.Gems.rough(metal):ModItems.INGOTS.get(metal).get();};
   var grid=new ArrayList<ItemStack>(List.of(rings,new ItemStack(material),rings,new ItemStack(e.extra),new ItemStack(Items.AMETHYST_SHARD),new ItemStack(e.extra),rings,clasp,rings));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(e).get()),"Craft exact grid: "+e.id);
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: "+e.id);
   grid.set(1,new ItemStack(material));grid.set(7,rings);
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"No clasp, no ornament: "+e.id);ornaments++;
  }
  for(var e:AccessoryEffect.values())if(e.isArmorAdornment()&&e.cosmeticSlotIndex()==Accessories.WINGS_SLOT){
   var plates=CastPieces.cold(e.armorMetal.isGem()?Metal.IGNITE:e.armorMetal,ModRegistries.shapeKey("plate")).copyWithCount(2);
   plates.set(ModDataComponents.PIECE_STAGE.get(),com.metallurgia.casting.PieceStage.FORGED);
   var parts=new ArrayList<ItemStack>(List.of(plates,new ItemStack(e.extra,2),new ItemStack(Items.IRON_NUGGET,4)));
   if(e.armorMetal.isGem())parts.add(new ItemStack(com.metallurgia.gem.Gems.rough(e.armorMetal),2));
   var made=AssemblyRecipe.find(parts,reg);
   h.assertTrue(made!=null&&made.is(ModItems.ACCESSORIES.get(e).get()),"Wings at the Armor Bench: "+e.id);wings++;
  }
  h.assertTrue(ornaments>=7&&wings>=19,"All ornaments and wings checked: "+ornaments+", "+wings);
  h.succeed();
 }
 @GameTest public void cosmeticsWorkWithoutLegendaryButDoNotUnlockOldPowers(GameTestHelper h)throws Exception{
  var p=h.makeMockServerPlayerInLevel();int cosmetics=0,old=0;
  var tick=Accessories.class.getDeclaredMethod("tick",ServerPlayer.class,long.class);tick.setAccessible(true);
  for(var e:AccessoryEffect.values()){
   wear(p,e);var active=Accessories.active(p);
   if(e.isArmorAdornment()){
    h.assertTrue(active.size()==1&&active.contains(e),"Cosmetic works without armor: "+e.id);
    h.assertTrue(!e.isGuardian()&&e.guardianMetal==null,"Cosmetic is not a guardian");
    p.removeAllEffects();tick.invoke(null,p,600L);
    h.assertTrue(p.getActiveEffects().isEmpty(),"Cosmetic does not add buffs");cosmetics++;
   }else{h.assertTrue(active.isEmpty(),"Old power still requires full set: "+e.id);old++;}
  }
  wear(p,AccessoryEffect.ARMOR_JADE_DRAGON);Accessories.setWorn(p,1,new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_SOLAR_CRYSTAL).get()));
  h.assertTrue(Accessories.active(p).size()==2,"Two independent slots");Accessories.setWorn(p,0,ItemStack.EMPTY);
  h.assertTrue(Accessories.active(p).size()==1&&!Accessories.active(p).contains(AccessoryEffect.ARMOR_JADE_DRAGON),"Unequip removes cosmetic");
  h.assertTrue(cosmetics==83&&old==49,"83 cosmetics (with the 7 fusion capes) plus 49 original powers");h.succeed();
 }

 @GameTest public void sixTypedSlotsMoveAndMigrateWithoutLosingItems(GameTestHelper h){
  var p=h.makeMockServerPlayerInLevel();var menu=p.inventoryMenu;
  h.assertTrue(Accessories.SLOTS==8&&menu.slots.size()==54,"Four power slots plus four typed cosmetics");
  for(var e:AccessoryEffect.values())for(int slot=0;slot<6;slot++){
   boolean expected=e.isArmorAdornment()?slot==e.cosmeticSlotIndex():slot<2;
   h.assertTrue(menu.slots.get(46+slot).mayPlace(new ItemStack(ModItems.ACCESSORIES.get(e).get()))==expected,"Slot category: "+e.id+"/"+slot);
  }
  for(int i=46;i<52;i++)for(int j=0;j<46;j++){
   var a=menu.slots.get(i);var b=menu.slots.get(j);boolean overlap=a.x<b.x+16&&a.x+16>b.x&&a.y<b.y+16&&a.y+16>b.y;
   h.assertTrue(!overlap,"New slot does not overlap vanilla item slot: "+i+"/"+j);
  }
  var hair=new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_HAIR_STYLE_IMPERIAL_MANE).get());
  menu.slots.get(9).setByPlayer(hair.copy());menu.quickMoveStack(p,9);
  h.assertTrue(Accessories.worn(p,Accessories.HAIR_SLOT).is(hair.getItem()),"Shift-click equips hair in its own slot");menu.quickMoveStack(p,48);
  h.assertTrue(Accessories.worn(p,Accessories.HAIR_SLOT).isEmpty(),"Shift-click removes cosmetic to inventory");
  var old=new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_ETHEREAL_CRYSTAL).get());p.setAttached(Accessories.WORN,List.of(old,ItemStack.EMPTY));Accessories.migrateLegacyCosmetics(p);
  h.assertTrue(Accessories.worn(p,0).isEmpty()&&Accessories.worn(p,4).is(old.getItem()),"Two-entry old save migrated without item loss");
  var other=new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_GLACIAL_CRYSTAL).get());Accessories.setWorn(p,0,other);Accessories.migrateLegacyCosmetics(p);
  h.assertTrue(Accessories.worn(p,0).is(other.getItem())&&Accessories.worn(p,4).is(old.getItem()),"Occupied destination preserves both items");
  h.assertTrue(Accessories.active(p).contains(AccessoryEffect.ARMOR_WINGS_ETHEREAL_CRYSTAL)&&!Accessories.active(p).contains(AccessoryEffect.ARMOR_WINGS_GLACIAL_CRYSTAL),"Dedicated slot takes visual priority over conflicting legacy cosmetic");
  h.succeed();
 }
 @GameTest public void fiftyCosmeticsCraftAndDyeWithVanillaComponents(GameTestHelper h){
  var manager=h.getLevel().getServer().getRecipeManager();int crafted=0,dyed=0;
  for(var e:AccessoryEffect.values())if(e.isDyeableCosmetic()){
   var metal=e.armorMetal;Item material=switch(metal){case IRON->Items.IRON_INGOT;case GOLD->Items.GOLD_INGOT;case COPPER->Items.COPPER_INGOT;default->metal.isGem()?com.metallurgia.gem.Gems.rough(metal):ModItems.INGOTS.get(metal).get();};
   // Hair: string + 2 mail rings; cape: wool + a clasp (forged details of any metal).
   boolean hair=e.cosmeticSlotIndex()==Accessories.HAIR_SLOT;
   ItemStack c=new ItemStack(hair?Items.STRING:Items.WOOL.white()),m=new ItemStack(material),a=new ItemStack(e.extra),am=new ItemStack(Items.AMETHYST_SHARD);
   ItemStack ring=CastPieces.cold(Metal.COPPER,ModRegistries.shapeKey("rings")),clasp=CastPieces.cold(Metal.IRON,ModRegistries.shapeKey("clasp"));
   var grid=net.minecraft.world.item.crafting.CraftingInput.of(3,3,hair?List.of(c,m,c,a,am,a,ring,m,ring):List.of(c,m,c,a,am,a,c,clasp,c));
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,grid,h.getLevel());h.assertTrue(recipe.isPresent(),"Base cosmetic recipe exists: "+e.id);var result=recipe.orElseThrow().value().assemble(grid);h.assertTrue(result.is(ModItems.ACCESSORIES.get(e).get()),"Distinct base recipe output: "+e.id);crafted++;
   for(var color:DyeColor.values()){
    var target=result.copy();target.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Keep name "+e.id));
    var dyeGrid=net.minecraft.world.item.crafting.CraftingInput.of(2,2,List.of(target,new ItemStack(Items.DYE.pick(color)),ItemStack.EMPTY,ItemStack.EMPTY));var dyeRecipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,dyeGrid,h.getLevel());h.assertTrue(dyeRecipe.isPresent(),"Dye recipe: "+e.id+"/"+color);
    var output=dyeRecipe.orElseThrow().value().assemble(dyeGrid);var expected=net.minecraft.world.item.component.DyedItemColor.applyDyes(target.get(net.minecraft.core.component.DataComponents.DYED_COLOR),List.of(color));
    h.assertTrue(output.is(target.getItem())&&output.get(net.minecraft.core.component.DataComponents.DYED_COLOR).rgb()==expected.rgb(),"Vanilla color blend preserved");h.assertTrue(output.getCustomName().equals(target.getCustomName()),"Dyeing preserves original components");dyed++;
   }
  }
  h.assertTrue(crafted==57&&dyed==912,"Fifty-seven styles (with the 7 fusion capes) and 912 dye outcomes");h.succeed();
 }
 @GameTest public void dedicatedWingsUseVanillaGlidingWithoutAChestItem(GameTestHelper h){
  var p=h.makeMockServerPlayerInLevel();int pairs=0;
  p.setItemSlot(EquipmentSlot.CHEST,ItemStack.EMPTY);p.setOnGround(false);
  for(var e:AccessoryEffect.values())if(e.cosmeticSlotIndex()==Accessories.WINGS_SLOT){
   for(int slot=0;slot<Accessories.SLOTS;slot++)Accessories.setWorn(p,slot,ItemStack.EMPTY);
   Accessories.setWorn(p,Accessories.WINGS_SLOT,new ItemStack(ModItems.ACCESSORIES.get(e).get()));
   p.stopFallFlying();p.setOnGround(false);
   h.assertTrue(Accessories.canUseWingSlot(p),"Dedicated pair can glide: "+e.id);
   h.assertTrue(p.tryToStartFallFlying()&&p.isFallFlying(),"Vanilla start input and flying state: "+e.id);
   p.stopFallFlying();p.setOnGround(true);h.assertFalse(Accessories.canUseWingSlot(p),"No flight start on ground");
   p.setOnGround(false);p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION,40));
   h.assertFalse(Accessories.canUseWingSlot(p),"Levitation blocks flight");p.removeEffect(net.minecraft.world.effect.MobEffects.LEVITATION);
   p.getAbilities().flying=true;h.assertFalse(Accessories.canUseWingSlot(p),"Creative flying does not start gliding");p.getAbilities().flying=false;
   Accessories.setWorn(p,Accessories.WINGS_SLOT,ItemStack.EMPTY);h.assertFalse(Accessories.canUseWingSlot(p),"Removing wings removes eligibility");pairs++;
  }
  h.assertTrue(pairs==19,"All nineteen crafted wing pairs tested");h.succeed();
 }
}
