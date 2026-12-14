package com.metallurgia.forging;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.item.ForgedItem;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;

/** The cosmetic copy observers need, derived solely from the real first hotbar slot. */
public final class WeaponCarry {
    private static final class Sync {
        static final AttachmentType<ItemStack> DISPLAYED = AttachmentRegistry.create(
                Identifier.fromNamespaceAndPath(Metallurgia.MODID, "carried_weapon"),
                builder -> builder.syncWith(ItemStack.OPTIONAL_STREAM_CODEC, AttachmentSyncPredicate.all()));
    }

    private WeaponCarry() {}

    public static void register() {
        var displayed = Sync.DISPLAYED;
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var player : server.getPlayerList().getPlayers()) {
                ItemStack stack = fromInventory(player);
                ItemStack previous = observed(player);
                if (ItemStack.matches(stack, previous)) continue;
                if (stack.isEmpty()) player.removeAttached(displayed);
                else player.setAttached(displayed, stack.copy());
            }
        });
    }

    public static ItemStack fromInventory(Player player) {
        if (player.isSpectator() || !player.isAlive()) return ItemStack.EMPTY;
        return firstStowed(player.getInventory());
    }

    static ItemStack firstStowed(Inventory inventory) {
        if (inventory.getSelectedSlot() == 0) return ItemStack.EMPTY;
        ItemStack first = inventory.getItem(0);
        return canCarry(first) ? first : ItemStack.EMPTY;
    }

    public static ItemStack observed(Player player) {
        ItemStack stack = player.getAttached(Sync.DISPLAYED);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public static boolean canCarry(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.getItem() instanceof ForgedItem weapon) {
            ForgedKind kind = weapon.kind();
            return kind.category == ForgedKind.Category.WEAPON || kind == ForgedKind.AXE
                    || kind == ForgedKind.SCEPTER || kind == ForgedKind.SHIELD;
        }
        return stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof TridentItem || stack.is(ItemTags.SWORDS)
                || stack.is(ItemTags.AXES) || stack.is(ItemTags.SPEARS)
                || stack.is(Items.MACE) || stack.is(Items.SHIELD);
    }
}
