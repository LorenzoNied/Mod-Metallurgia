package com.metallurgia.forging;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * A forged tool, weapon or armor piece. One item per kind covers every metal: the metal, purity
 * and all the stats are Data Components set when it is assembled (see {@link ForgedStats}).
 * Name: "item.metallurgia.forged_pickaxe.named" = "Picareta de %s" -> "Picareta de Ferro".
 */
public class ForgedItem extends Item {
    private final ForgedKind kind;

    public ForgedItem(Properties properties, ForgedKind kind) {
        super(properties);
        this.kind = kind;
    }

    public ForgedKind kind() {
        return kind;
    }

    /** Sword-like weapons sweep (hit enemies around the target), like vanilla swords. */
    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility ability) {
        if (ability == ItemAbilities.SWORD_SWEEP) {
            return kind == ForgedKind.LONGSWORD || kind == ForgedKind.KATANA || kind == ForgedKind.GREATSWORD || kind == ForgedKind.GLAIVE;
        }
        return super.canPerformAction(stack, ability);
    }

    @Override
    public Component getName(ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return super.getName(stack);
        return Component.translatable(getDescriptionId() + ".named", CastPieces.metalName(metal));
    }
}
