package com.metallurgia.client.property;

import com.metallurgia.casting.TongsItem;
import com.metallurgia.forge.CrucibleItem;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

/** Select the jaws and actual cup type from the synchronized held-crucible stack. */
public record TongsHeldCrucible() implements RangeSelectItemModelProperty {
    public static final MapCodec<TongsHeldCrucible> CODEC=MapCodec.unit(TongsHeldCrucible::new);
    public static void register() {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, Identifier.fromNamespaceAndPath("metallurgia","held_crucible"),CODEC);
    }
    public static int code(ItemStack crucible) {
        if (crucible.isEmpty() || !(crucible.getItem() instanceof CrucibleItem item)) return 0;
        return 1+item.size().ordinal()*2+(item.refractory()?1:0);
    }
    @Override public float get(ItemStack tongs,ClientLevel level,ItemOwner owner,int seed) {
        return code(TongsItem.heldCrucible(tongs));
    }
    @Override public MapCodec<TongsHeldCrucible> type() { return CODEC; }
}
