package com.metallurgia.gametest;
import java.util.*;

import com.metallurgia.accessory.*;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.forging.*;
import com.metallurgia.gem.Gems;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.*;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/** The looks (hair, capes and wings): their recipes, their 3 slots, gliding, and old saves with the removed accessories. */
@SuppressWarnings("removal") // makeMockServerPlayerInLevel: no replacement yet that puts the mock player in the level
public class LookGameTests {
 static void wear(ServerPlayer p,AccessoryEffect e){for(int slot:Accessories.LOOK_SLOTS)Accessories.setWorn(p,slot,ItemStack.EMPTY);Accessories.setWorn(p,e.cosmeticSlotIndex(),new ItemStack(ModItems.ACCESSORIES.get(e).get()));}
 @GameTest public void wingsAreMadeAtTheArmorBench(GameTestHelper h){
  var reg=h.getLevel().registryAccess();int wings=0;
  for(var e:AccessoryEffect.values())if(e.cosmeticSlotIndex()==Accessories.WINGS_SLOT){
   var plates=CastPieces.cold(e.armorMetal.isGem()?Metal.IGNITE:e.armorMetal,ModRegistries.shapeKey("plate")).copyWithCount(2);
   plates.set(ModDataComponents.PIECE_STAGE.get(),PieceStage.FORGED);
   var parts=new ArrayList<ItemStack>(List.of(plates,new ItemStack(e.extra,2),new ItemStack(Items.IRON_NUGGET,4)));
   if(e.armorMetal.isGem())parts.add(new ItemStack(Gems.rough(e.armorMetal),2));
   var made=AssemblyRecipe.find(parts,reg);
   h.assertTrue(made!=null&&made.is(ModItems.ACCESSORIES.get(e).get()),"Wings at the Armor Bench: "+e.id);wings++;
  }
  h.assertTrue(wings==26,"All 26 wings checked (with the 7 fusions): "+wings);
  h.succeed();
 }
 @GameTest public void looksShowWithoutArmorAndGiveNoEffects(GameTestHelper h){
  var p=h.makeMockServerPlayerInLevel();int looks=0;
  for(var e:AccessoryEffect.values()){
   wear(p,e);var active=Accessories.active(p);
   h.assertTrue(active.size()==1&&active.contains(e),"A look shows without armor: "+e.id);
   h.assertTrue(p.getActiveEffects().isEmpty(),"A look gives no effects: "+e.id);looks++;
  }
  wear(p,AccessoryEffect.ARMOR_HAIR_JADE);Accessories.setWorn(p,Accessories.WINGS_SLOT,new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_SOLAR_CRYSTAL).get()));
  h.assertTrue(Accessories.active(p).size()==2,"Two independent slots");Accessories.setWorn(p,Accessories.HAIR_SLOT,ItemStack.EMPTY);
  h.assertTrue(Accessories.active(p).size()==1&&!Accessories.active(p).contains(AccessoryEffect.ARMOR_HAIR_JADE),"Taking it off removes the look");
  h.assertTrue(looks==83,"83 looks (hair, capes and wings): "+looks);h.succeed();
 }
 @GameTest public void threeLookSlotsMoveAndCleanUpOldSaves(GameTestHelper h){
  var p=h.makeMockServerPlayerInLevel();var menu=p.inventoryMenu;
  h.assertTrue(menu.slots.size()==49,"The inventory has 3 look slots: "+menu.slots.size());
  for(var e:AccessoryEffect.values())for(int i=0;i<3;i++){
   int slot=Accessories.LOOK_SLOTS[i];
   h.assertTrue(menu.slots.get(46+i).mayPlace(new ItemStack(ModItems.ACCESSORIES.get(e).get()))==(slot==e.cosmeticSlotIndex()),"Slot category: "+e.id+"/"+slot);
  }
  h.assertFalse(menu.slots.get(46).mayPlace(new ItemStack(Items.DIAMOND)),"Only looks go in the slots");
  for(int i=46;i<49;i++)for(int j=0;j<46;j++){
   var a=menu.slots.get(i);var b=menu.slots.get(j);boolean overlap=a.x<b.x+16&&a.x+16>b.x&&a.y<b.y+16&&a.y+16>b.y;
   h.assertTrue(!overlap,"A look slot does not overlap a vanilla slot: "+i+"/"+j);
  }
  var hair=new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_HAIR_STYLE_IMPERIAL_MANE).get());
  menu.slots.get(9).setByPlayer(hair.copy());menu.quickMoveStack(p,9);
  h.assertTrue(Accessories.worn(p,Accessories.HAIR_SLOT).is(hair.getItem()),"Shift-click equips hair in its own slot");menu.quickMoveStack(p,46);
  h.assertTrue(Accessories.worn(p,Accessories.HAIR_SLOT).isEmpty(),"Shift-click takes it back to the inventory");
  // An old save (8 slots): wings left in a power slot, a cape in its own slot and another in an old power slot, and an old bonus heart.
  p.getInventory().clearContent();
  var wings=new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_ETHEREAL_CRYSTAL).get());
  ItemStack cape=new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_CAPE_GOLD).get()),other=new ItemStack(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_CAPE_INFERNITE).get());
  p.setAttached(Accessories.WORN,List.of(wings,ItemStack.EMPTY,ItemStack.EMPTY,cape,ItemStack.EMPTY,ItemStack.EMPTY,other,ItemStack.EMPTY));
  var health=p.getAttribute(Attributes.MAX_HEALTH);float before=p.getMaxHealth();
  health.addPermanentModifier(new AttributeModifier(Identifier.fromNamespaceAndPath("metallurgia","accessory_slot_7"),2,AttributeModifier.Operation.ADD_VALUE));
  Accessories.cleanUpOldSave(p);
  h.assertTrue(p.getAttached(Accessories.WORN).size()==Accessories.SLOTS,"The old list is cut to the look slots");
  h.assertTrue(Accessories.worn(p,Accessories.WINGS_SLOT).is(wings.getItem())&&Accessories.worn(p,Accessories.CAPE_SLOT).is(cape.getItem()),"The wings go to their slot, the cape stays");
  h.assertTrue(p.getInventory().countItem(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_CAPE_INFERNITE).get())==1,"The second cape goes back to the inventory");
  h.assertTrue(p.getMaxHealth()==before,"The old accessory's bonus heart is taken off: "+p.getMaxHealth());
  h.succeed();
 }
 @GameTest public void fiftySevenCosmeticsCraftAndDyeWithVanillaComponents(GameTestHelper h){
  var manager=h.getLevel().getServer().getRecipeManager();int crafted=0,dyed=0;
  for(var e:AccessoryEffect.values())if(e.isDyeableCosmetic()){
   var metal=e.armorMetal;Item material=switch(metal){case IRON->Items.IRON_INGOT;case GOLD->Items.GOLD_INGOT;case COPPER->Items.COPPER_INGOT;default->metal.isGem()?Gems.rough(metal):ModItems.INGOTS.get(metal).get();};
   // Hair: string + 2 mail rings; cape: wool + a clasp (forged details of any metal).
   boolean hair=e.cosmeticSlotIndex()==Accessories.HAIR_SLOT;
   ItemStack c=new ItemStack(hair?Items.STRING:Items.WOOL.white()),m=new ItemStack(material),a=new ItemStack(e.extra),am=new ItemStack(Items.AMETHYST_SHARD);
   ItemStack ring=CastPieces.cold(Metal.COPPER,ModRegistries.shapeKey("rings")),clasp=CastPieces.cold(Metal.IRON,ModRegistries.shapeKey("clasp"));
   var grid=CraftingInput.of(3,3,hair?List.of(c,m,c,a,am,a,ring,m,ring):List.of(c,m,c,a,am,a,c,clasp,c));
   var recipe=manager.getRecipeFor(RecipeType.CRAFTING,grid,h.getLevel());h.assertTrue(recipe.isPresent(),"Base cosmetic recipe exists: "+e.id);var result=recipe.orElseThrow().value().assemble(grid);h.assertTrue(result.is(ModItems.ACCESSORIES.get(e).get()),"Distinct base recipe output: "+e.id);crafted++;
   for(var color:DyeColor.values()){
    var target=result.copy();target.set(DataComponents.CUSTOM_NAME,Component.literal("Keep name "+e.id));
    var dyeGrid=CraftingInput.of(2,2,List.of(target,new ItemStack(Items.DYE.pick(color)),ItemStack.EMPTY,ItemStack.EMPTY));var dyeRecipe=manager.getRecipeFor(RecipeType.CRAFTING,dyeGrid,h.getLevel());h.assertTrue(dyeRecipe.isPresent(),"Dye recipe: "+e.id+"/"+color);
    var output=dyeRecipe.orElseThrow().value().assemble(dyeGrid);var expected=DyedItemColor.applyDyes(target.get(DataComponents.DYED_COLOR),List.of(color));
    h.assertTrue(output.is(target.getItem())&&output.get(DataComponents.DYED_COLOR).rgb()==expected.rgb(),"Vanilla color blend preserved");h.assertTrue(output.getCustomName().equals(target.getCustomName()),"Dyeing preserves original components");dyed++;
   }
  }
  h.assertTrue(crafted==57&&dyed==912,"Fifty-seven styles (with the 7 fusion capes) and 912 dye outcomes");h.succeed();
 }
 @GameTest public void dedicatedWingsUseVanillaGlidingWithoutAChestItem(GameTestHelper h){
  var p=h.makeMockServerPlayerInLevel();int pairs=0;
  p.setItemSlot(EquipmentSlot.CHEST,ItemStack.EMPTY);p.setOnGround(false);
  for(var e:AccessoryEffect.values())if(e.cosmeticSlotIndex()==Accessories.WINGS_SLOT){
   for(int slot:Accessories.LOOK_SLOTS)Accessories.setWorn(p,slot,ItemStack.EMPTY);
   Accessories.setWorn(p,Accessories.WINGS_SLOT,new ItemStack(ModItems.ACCESSORIES.get(e).get()));
   p.stopFallFlying();p.setOnGround(false);
   h.assertTrue(Accessories.canUseWingSlot(p),"Dedicated pair can glide: "+e.id);
   h.assertTrue(p.tryToStartFallFlying()&&p.isFallFlying(),"Vanilla start input and flying state: "+e.id);
   p.stopFallFlying();p.setOnGround(true);h.assertFalse(Accessories.canUseWingSlot(p),"No flight start on ground");
   p.setOnGround(false);p.addEffect(new MobEffectInstance(MobEffects.LEVITATION,40));
   h.assertFalse(Accessories.canUseWingSlot(p),"Levitation blocks flight");p.removeEffect(MobEffects.LEVITATION);
   p.getAbilities().flying=true;h.assertFalse(Accessories.canUseWingSlot(p),"Creative flying does not start gliding");p.getAbilities().flying=false;
   Accessories.setWorn(p,Accessories.WINGS_SLOT,ItemStack.EMPTY);h.assertFalse(Accessories.canUseWingSlot(p),"Removing wings removes eligibility");pairs++;
  }
  h.assertTrue(pairs==26,"All 26 crafted wing pairs tested");h.succeed();
 }
}
