package com.metallurgia.mold;

import com.metallurgia.casting.CastingMoldBlock;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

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

    /**
     * Fired molds (the ones with durability) can be placed on the ground, under a faucet.
     * Unfired molds are too fragile: they can only be fired.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        if (!stack.isDamageableItem()) {
            return InteractionResult.PASS;
        }
        BlockPlaceContext place = new BlockPlaceContext(context);
        if (!place.canPlace()) {
            return InteractionResult.FAIL;
        }
        Level level = context.getLevel();
        BlockPos pos = place.getClickedPos();
        if (!level.isClientSide()) {
            BlockState state = ModBlocks.CASTING_MOLD.get().defaultBlockState()
                    .setValue(CastingMoldBlock.REFRACTORY, stack.is(ModItems.REFRACTORY_MOLD.get()));
            level.setBlockAndUpdate(pos, state);
            if (level.getBlockEntity(pos) instanceof CastingMoldBlockEntity mold) {
                mold.setMold(stack);
            }
            level.playSound(null, pos, SoundEvents.DECORATED_POT.placeSound().get().value(), SoundSource.BLOCKS, 1.0F, 1.0F);
            if (context.getPlayer() == null || !context.getPlayer().isCreative()) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    public static Component shapeName(ResourceKey<MoldShape> shape) {
        Identifier id = shape.identifier();
        return Component.translatable("mold_shape." + id.getNamespace() + "." + id.getPath());
    }
}
