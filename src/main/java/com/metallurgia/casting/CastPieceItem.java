package com.metallurgia.casting;

import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldItem;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * A cold cast piece (blade, tool head, plate...). Metal and shape are stored on the
 * stack, so one item covers every combination. Its name is built from both:
 * "item.metallurgia.cast_piece.shaped" = "%s de %s" -> "Lâmina de Katana de Cobre".
 */
public class CastPieceItem extends Item {
    public CastPieceItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        ResourceKey<MoldShape> shape = stack.get(ModDataComponents.MOLD_SHAPE.get());
        if (metal == null || shape == null) {
            return super.getName(stack);
        }
        return Component.translatable(getDescriptionId() + ".shaped", MoldItem.shapeName(shape), CastPieces.metalName(metal));
    }
}
