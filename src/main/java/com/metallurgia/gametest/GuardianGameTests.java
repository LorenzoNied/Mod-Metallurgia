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


 @GameTest public void cosmeticRecipesUseExactCraftingGrid(GameTestHelper h){
  var manager=h.getLevel().getServer().getRecipeManager();int count=0;
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:jade"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:prismarine_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:prismarine_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:jade"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_JADE_DRAGON).get()),"Craft exact grid: armor_jade_dragon");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_jade_dragon");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:ethereal_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:ethereal_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_ETHEREAL_AUREOLE).get()),"Craft exact grid: armor_ethereal_aureole");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_ethereal_aureole");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:blood_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:nether_wart"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:nether_wart"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:blood_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_BLOOD_RELIQUARY).get()),"Craft exact grid: armor_blood_reliquary");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_blood_reliquary");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:void_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:echo_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:echo_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:void_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_VOID_CONSTELLATION).get()),"Craft exact grid: armor_void_constellation");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_void_constellation");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:solar_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:sunflower"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:sunflower"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:solar_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_SOLAR_MANDALA).get()),"Craft exact grid: armor_solar_mandala");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_solar_mandala");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:glacial_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:prismarine_crystals"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:prismarine_crystals"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:glacial_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_GLACIAL_FAN).get()),"Craft exact grid: armor_glacial_fan");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_glacial_fan");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:spirit_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:paper"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:paper"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:spirit_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:gold_nugget"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_SPIRIT_TALISMANS).get()),"Craft exact grid: armor_spirit_talismans");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_spirit_talismans");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:ignite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:ignite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_IGNITE).get()),"Craft exact grid: armor_wings_ignite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_ignite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:glacite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:glacite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_GLACITE).get()),"Craft exact grid: armor_wings_glacite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_glacite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:umbrite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:umbrite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_UMBRITE).get()),"Craft exact grid: armor_wings_umbrite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_umbrite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:solarite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:solarite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_SOLARITE).get()),"Craft exact grid: armor_wings_solarite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_solarite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:fulgurite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:fulgurite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_FULGURITE).get()),"Craft exact grid: armor_wings_fulgurite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_fulgurite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:abyssite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:abyssite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_ABYSSITE).get()),"Craft exact grid: armor_wings_abyssite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_abyssite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:resolvite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:resolvite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_RESOLVITE).get()),"Craft exact grid: armor_wings_resolvite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_resolvite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:couragite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:couragite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_COURAGITE).get()),"Craft exact grid: armor_wings_couragite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_couragite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:furorite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:furorite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_FURORITE).get()),"Craft exact grid: armor_wings_furorite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_furorite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:esperite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:esperite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_ESPERITE).get()),"Craft exact grid: armor_wings_esperite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_esperite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:vaporite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:vaporite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_VAPORITE).get()),"Craft exact grid: armor_wings_vaporite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_vaporite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:eclipsite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:eclipsite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_ECLIPSITE).get()),"Craft exact grid: armor_wings_eclipsite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_eclipsite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:tempestite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:tempestite_ingot"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_TEMPESTITE).get()),"Craft exact grid: armor_wings_tempestite");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_tempestite");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:ethereal_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:ethereal_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_ETHEREAL_CRYSTAL).get()),"Craft exact grid: armor_wings_ethereal_crystal");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_ethereal_crystal");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:blood_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:blood_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_BLOOD_CRYSTAL).get()),"Craft exact grid: armor_wings_blood_crystal");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_blood_crystal");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:void_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:void_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_VOID_CRYSTAL).get()),"Craft exact grid: armor_wings_void_crystal");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_void_crystal");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:solar_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:solar_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_SOLAR_CRYSTAL).get()),"Craft exact grid: armor_wings_solar_crystal");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_solar_crystal");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:glacial_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:glacial_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_GLACIAL_CRYSTAL).get()),"Craft exact grid: armor_wings_glacial_crystal");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_glacial_crystal");count++;
  }
  {var grid=new ArrayList<ItemStack>();
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:spirit_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:amethyst_shard"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:phantom_membrane"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("metallurgia:spirit_crystal"))));
   grid.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:feather"))));
   var input=net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid);
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,h.getLevel());
   h.assertTrue(recipe.isPresent()&&recipe.get().value().assemble(input).is(ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_WINGS_SPIRIT_CRYSTAL).get()),"Craft exact grid: armor_wings_spirit_crystal");
   grid.set(1,new ItemStack(Items.DIRT));
   h.assertTrue(manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,net.minecraft.world.item.crafting.CraftingInput.of(3,3,grid),h.getLevel()).isEmpty(),"Wrong material rejected: armor_wings_spirit_crystal");count++;
  }
  h.assertTrue(count==26,"All ornament and wing recipes");h.succeed();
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
  h.assertTrue(cosmetics==76&&old==49,"76 cosmetics plus 49 original powers");h.succeed();
 }

 @GameTest public void sixTypedSlotsMoveAndMigrateWithoutLosingItems(GameTestHelper h){
  var p=h.makeMockServerPlayerInLevel();var menu=p.inventoryMenu;
  h.assertTrue(Accessories.SLOTS==6&&menu.slots.size()==52,"Two power slots plus four typed cosmetics");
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
   Item corners=e.cosmeticSlotIndex()==Accessories.HAIR_SLOT?Items.STRING:Items.WOOL.white();
   var grid=net.minecraft.world.item.crafting.CraftingInput.of(3,3,List.of(new ItemStack(corners),new ItemStack(material),new ItemStack(corners),new ItemStack(e.extra),new ItemStack(Items.AMETHYST_SHARD),new ItemStack(e.extra),new ItemStack(corners),new ItemStack(material),new ItemStack(corners)));
   var recipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,grid,h.getLevel());h.assertTrue(recipe.isPresent(),"Base cosmetic recipe exists: "+e.id);var result=recipe.orElseThrow().value().assemble(grid);h.assertTrue(result.is(ModItems.ACCESSORIES.get(e).get()),"Distinct base recipe output: "+e.id);crafted++;
   for(var color:DyeColor.values()){
    var target=result.copy();target.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Keep name "+e.id));
    var dyeGrid=net.minecraft.world.item.crafting.CraftingInput.of(2,2,List.of(target,new ItemStack(Items.DYE.pick(color)),ItemStack.EMPTY,ItemStack.EMPTY));var dyeRecipe=manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,dyeGrid,h.getLevel());h.assertTrue(dyeRecipe.isPresent(),"Dye recipe: "+e.id+"/"+color);
    var output=dyeRecipe.orElseThrow().value().assemble(dyeGrid);var expected=net.minecraft.world.item.component.DyedItemColor.applyDyes(target.get(net.minecraft.core.component.DataComponents.DYED_COLOR),List.of(color));
    h.assertTrue(output.is(target.getItem())&&output.get(net.minecraft.core.component.DataComponents.DYED_COLOR).rgb()==expected.rgb(),"Vanilla color blend preserved");h.assertTrue(output.getCustomName().equals(target.getCustomName()),"Dyeing preserves original components");dyed++;
   }
  }
  h.assertTrue(crafted==50&&dyed==800,"Fifty styles and 800 dye outcomes");h.succeed();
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
