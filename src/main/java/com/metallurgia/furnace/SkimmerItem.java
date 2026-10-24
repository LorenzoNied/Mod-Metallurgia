package com.metallurgia.furnace;

import com.metallurgia.registry.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/**
 * The skimmer: right-click a furnace controller to scoop slag off the molten metal (up to 25% per
 * click). Each scoop gives one Slag item and costs 1 durability.
 */
public class SkimmerItem extends Item {
    public SkimmerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FurnaceControllerBlockEntity furnace)) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level && context.getPlayer() instanceof Player player) {
            int taken = furnace.skim();
            if (taken == 0) {
                player.sendOverlayMessage(Component.translatable("metallurgia.skimmer.clean").withStyle(ChatFormatting.GREEN));
            } else {
                player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.SLAG.get()), Prediction.SERVER_ONLY);
                context.getItemInHand().hurtAndBreak(1, player, context.getHand());
                level.playSound(null, context.getClickedPos(), SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.8F, 1.0F);
                player.sendOverlayMessage(Component.translatable("metallurgia.skimmer.took", furnace.slag()));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
