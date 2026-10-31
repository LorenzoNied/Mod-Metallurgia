package com.metallurgia.gametest;
import java.util.List;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** End-to-end checks for the three new, independent smithing recipes. */
public class SamuraiGameTests {
 private static ItemStack plates(Metal metal,int count){var s=CastPieces.cold(metal,ModRegistries.shapeKey("plate")).copyWithCount(count);s.set(ModDataComponents.PURITY.get(),80);s.set(ModDataComponents.PIECE_STAGE.get(),com.metallurgia.casting.PieceStage.FORGED);return s;}
 private static double armor(ItemStack s){return s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,ItemAttributeModifiers.EMPTY).modifiers().stream().filter(m->m.attribute().equals(Attributes.ARMOR)).mapToDouble(m->m.modifier().amount()).sum();}
 @GameTest public void threeSamuraiRecipes(GameTestHelper h){
  var reg=h.getLevel().registryAccess();
  for(Metal metal:new Metal[]{Metal.IRON,Metal.BRASANIUM,Metal.JADE,Metal.VOID_CRYSTAL}){
   var original=AssemblyRecipe.find(List.of(plates(metal,3),new ItemStack(Items.IRON_NUGGET,2),new ItemStack(Items.LEATHER,1)),reg);
   h.assertTrue(original!=null&&original.is(ModItems.FORGED.get(ForgedKind.HELMET).get()),"Original helmet recipe preserved: "+metal);
   ForgedKind[] kinds={ForgedKind.SAMURAI_HELMET,ForgedKind.SAMURAI_MASK,ForgedKind.SAMURAI_HELMET_MASK};int[] counts={3,2,4},rivets={2,2,4},leather={2,1,2};
   for(int i=0;i<kinds.length;i++){
    var grid=new java.util.ArrayList<ItemStack>();grid.add(plates(metal,counts[i]));grid.add(new ItemStack(Items.IRON_NUGGET,rivets[i]));grid.add(new ItemStack(Items.LEATHER,leather[i]));if(i>0)grid.add(new ItemStack(Items.BONE,2));
    var made=AssemblyRecipe.find(grid,reg);h.assertTrue(made!=null&&made.is(ModItems.FORGED.get(kinds[i]).get()),"Unique recipe makes "+kinds[i]+" / "+metal);
    h.assertTrue(made.get(ModDataComponents.CAST_METAL.get())==metal,"Craft preserves material");h.assertTrue(made.get(DataComponents.EQUIPPABLE).slot()==EquipmentSlot.HEAD,"One head slot per appearance");
    h.assertTrue(Math.abs(armor(made)-armor(original))<.001,"Mask/helmet combination retains helmet protection, without adding two pieces");
    h.assertTrue(made.get(DataComponents.MAX_DAMAGE).equals(original.get(DataComponents.MAX_DAMAGE)),"Existing helmet durability retained");
   }
  }
  var mixed=AssemblyRecipe.find(List.of(plates(Metal.IRON,1),plates(Metal.COPPER,1),new ItemStack(Items.IRON_NUGGET,2),new ItemStack(Items.LEATHER),new ItemStack(Items.BONE,2)),reg);h.assertTrue(mixed==null,"Mixed main plate materials rejected");h.succeed();
 }
}
