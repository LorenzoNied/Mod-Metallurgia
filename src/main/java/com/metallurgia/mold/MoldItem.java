package com.metallurgia.mold;

import com.metallurgia.registry.ModDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * A mold (unfired, ceramic, unfired refractory or refractory). The shape is not part
 * of the item: it is stored on each stack in the {@link ModDataComponents#MOLD_SHAPE}
 * component, so one item covers every shape.
 */
public class MoldItem extends Item {
    public MoldItem(Properties properties) {
        super(properties);
    }

    /** Creates a stack of this mold with the given shape. */
    public ItemStack withShape(ResourceKey<MoldShape> shape) {
        ItemStack stack = new ItemStack(this);
        stack.set(ModDataComponents.MOLD_SHAPE.get(), shape);
        return stack;
    }

    /**
     * The name is built from the item's translation with the shape name inside,
     * e.g. "Molde Cru de %s" + "Lingote" = "Molde Cru de Lingote".
     */
    @Override
    public Component getName(ItemStack stack) {
        ResourceKey<MoldShape> shape = stack.get(ModDataComponents.MOLD_SHAPE.get());
        if (shape == null) {
            return super.getName(stack);
        }
        return Component.translatable(getDescriptionId() + ".shaped", shapeName(shape));
    }

    public static Component shapeName(ResourceKey<MoldShape> shape) {
        Identifier id = shape.identifier();
        return Component.translatable("mold_shape." + id.getNamespace() + "." + id.getPath());
    }
}
