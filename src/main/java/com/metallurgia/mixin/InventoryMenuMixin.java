package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessorySlot;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;

/**
 * The 3 look slots, added after the off-hand slot (menu slots 46..48), under the crafting result: hair and cape side by
 * side, wings under the hair.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void metallurgia$addAccessorySlots(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        for (int i : Accessories.LOOK_SLOTS) {
            int x = 136 + (i - 2) % 2 * 18, y = 46 + (i - 2) / 2 * 18;
            ((AbstractContainerMenuAccessor) this).metallurgia$addSlot(new AccessorySlot(Accessories.container(owner), i, x, y));
        }
    }
    @Inject(method="quickMoveStack",at=@At("HEAD"),cancellable=true)
    private void metallurgia$quickMove(Player player,int index,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.world.item.ItemStack> cir){
        var menu=(InventoryMenu)(Object)this;if(index<0||index>=menu.slots.size())return;
        var source=menu.slots.get(index);var stack=source.getItem();if(stack.isEmpty())return;
        var mover=(AbstractContainerMenuAccessor)this;
        if(source instanceof AccessorySlot){
            var copy=stack.copy();if(!mover.metallurgia$moveItemStackTo(stack,9,45,true)){cir.setReturnValue(net.minecraft.world.item.ItemStack.EMPTY);return;}
            source.setByPlayer(stack.isEmpty()?net.minecraft.world.item.ItemStack.EMPTY:stack);source.onTake(player,stack);cir.setReturnValue(copy);
        }else if(index>=9&&index<45&&stack.getItem() instanceof com.metallurgia.accessory.AccessoryItem){
            for(var target:menu.slots)if(target instanceof AccessorySlot&&target.mayPlace(stack)&&!target.hasItem()){
                var copy=stack.copy();if(mover.metallurgia$moveItemStackTo(stack,target.index,target.index+1,false)){
                    source.setByPlayer(stack.isEmpty()?net.minecraft.world.item.ItemStack.EMPTY:stack);source.onTake(player,stack);cir.setReturnValue(copy);return;
                }
            }
        }
    }
}
