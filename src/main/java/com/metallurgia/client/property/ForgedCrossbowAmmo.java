package com.metallurgia.client.property;

import com.metallurgia.forging.item.ArrowAppearance;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;

/** Read the latched projectile, even after the inventory ammunition changes. */
public record ForgedCrossbowAmmo() implements RangeSelectItemModelProperty {
    public static final MapCodec<ForgedCrossbowAmmo> CODEC=MapCodec.unit(ForgedCrossbowAmmo::new);
    public static void register() {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, Identifier.fromNamespaceAndPath("metallurgia","crossbow_ammunition"),CODEC);
    }
    @Override public float get(ItemStack crossbow,ClientLevel level,ItemOwner owner,int seed) {
        return ArrowAppearance.code(crossbow.getOrDefault(DataComponents.CHARGED_PROJECTILES,ChargedProjectiles.EMPTY)
                .itemCopies().findFirst().orElse(ItemStack.EMPTY));
    }
    @Override public MapCodec<ForgedCrossbowAmmo> type() { return CODEC; }
}
