package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.accessory.AccessorySlot;

import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The creative inventory changes slots on the client and tells the server the menu slot number,
 * but vanilla only accepts slots 1 to 45: the accessory slots (46 and 47) were never saved, so the
 * accessory showed in the slot but did nothing. This accepts them (accessories only, or empty).
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleSetCreativeModeSlot", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V",
            shift = At.Shift.AFTER))
    private void metallurgia$accessorySlots(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        int index = packet.slotNum();
        var slots = player.inventoryMenu.slots;
        if (index < 0 || index >= slots.size() || !(slots.get(index) instanceof AccessorySlot)) return;
        ci.cancel();
        if (!player.hasInfiniteMaterials()) return;
        ItemStack stack = packet.itemStack();
        if (!stack.isEmpty() && !(stack.getItem() instanceof AccessoryItem)) return;
        Slot slot = slots.get(index);
        slot.setByPlayer(stack.copyWithCount(Math.min(1, stack.getCount())));
        player.inventoryMenu.broadcastChanges();
    }
}
