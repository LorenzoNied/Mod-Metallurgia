package com.metallurgia.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.metallurgia.accessory.AccessoryContainer;
import com.metallurgia.accessory.AccessoryHolder;

import net.minecraft.world.entity.player.Player;

/** Gives every player an accessory container (created when first asked for, by the inventory menu). */
@Mixin(Player.class)
public abstract class PlayerAccessoryMixin implements AccessoryHolder {
    @Unique
    private AccessoryContainer metallurgia$accessoryContainer;

    @Override
    public AccessoryContainer metallurgia$accessories() {
        if (metallurgia$accessoryContainer == null) metallurgia$accessoryContainer = new AccessoryContainer((Player) (Object) this);
        return metallurgia$accessoryContainer;
    }
}
