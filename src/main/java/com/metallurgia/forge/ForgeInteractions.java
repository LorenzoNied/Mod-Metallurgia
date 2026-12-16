package com.metallurgia.forge;

import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * The clicks every crucible holder shares:
 * - a crucible item: puts it in (if it fits);
 * - tongs: take the crucible (hot or not), or put down the one they hold;
 * - ore, ingots...: into the crucible;
 * - a water bucket or bottle: cools the crucible at once (a hot ceramic one may crack);
 * - an empty hand: takes a cold crucible; a hot one burns;
 * - sneaking with an empty hand: takes back the last piece that has not melted (a hot crucible needs tongs in the inventory).
 */
public final class ForgeInteractions {
    private ForgeInteractions() {}

    /** A click with an item; null if the click is not about the crucible (the block may use it). */
    public static @Nullable InteractionResult useItem(CrucibleHolder holder, ItemStack stack, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack current = holder.crucible();
        if (TongsItem.isTongs(stack)) {
            ItemStack held = TongsItem.heldCrucible(stack);
            if (!held.isEmpty()) {
                if (!current.isEmpty()) return null;
                if (!holder.fits(held)) {
                    tell(player, "metallurgia.crucible.too_big");
                    return InteractionResult.SUCCESS;
                }
                if (!level.isClientSide()) {
                    holder.setCrucible(held);
                    TongsItem.setHeldCrucible(stack, ItemStack.EMPTY);
                    level.playSound(null, pos, SoundEvents.DECORATED_POT.placeSound().get().value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            }
            if (current.isEmpty()) return null;
            if (!level.isClientSide()) {
                if (Crucibles.isHot(current, level.getGameTime())) stack.hurtAndBreak(1, player, hand);
                TongsItem.setHeldCrucible(stack, current);
                holder.setCrucible(ItemStack.EMPTY);
                level.playSound(null, pos, SoundEvents.CHAIN.hitSound().get().value(), SoundSource.PLAYERS, 0.8F, 1.2F);
            }
            return InteractionResult.SUCCESS;
        }
        if (Crucibles.isCrucible(stack)) {
            if (!current.isEmpty()) return null;
            if (!holder.fits(stack)) {
                tell(player, "metallurgia.crucible.too_big");
                return InteractionResult.SUCCESS;
            }
            if (!level.isClientSide()) {
                holder.setCrucible(stack.copyWithCount(1));
                if (!player.isCreative()) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.DECORATED_POT.placeSound().get().value(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        if (current.isEmpty()) return null;
        if (isWater(stack)) {
            if (level instanceof ServerLevel server) {
                if (Crucibles.quench(server, pos, current)) holder.setCrucible(ItemStack.EMPTY);
                else holder.setCrucible(current);
                ItemStack empty = new ItemStack(stack.is(Items.WATER_BUCKET) ? Items.BUCKET : Items.GLASS_BOTTLE);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, empty));
            }
            return InteractionResult.SUCCESS;
        }
        if (!mightMelt(stack)) return null;
        if (level instanceof ServerLevel server) {
            int put = 0;
            Crucibles.Insert result = Crucibles.Insert.OK;
            Crucibles.Melt melt = Crucibles.meltOf(stack, server);
            // Sneaking: as many as fit.
            do {
                result = Crucibles.insert(server, current, stack);
                if (result == Crucibles.Insert.OK) put++;
            } while (result == Crucibles.Insert.OK && player.isSecondaryUseActive() && !stack.isEmpty());
            if (put > 0) {
                holder.setCrucible(current);
                level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.8F, 1.0F);
                if (melt != null && !Crucibles.meltsHere(level, melt.metal())) tell(player, melt.metal().isEnd() ? "metallurgia.crucible.end_only" : "metallurgia.crucible.nether_only");
            } else {
                tell(player, result == Crucibles.Insert.FULL ? "metallurgia.crucible.full" : "metallurgia.crucible.not_meltable");
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** A click with an empty hand: takes the crucible (cold), or burns; sneaking takes a piece back out. Null if there is no crucible. */
    public static @Nullable InteractionResult useEmpty(CrucibleHolder holder, Level level, BlockPos pos, Player player) {
        ItemStack current = holder.crucible();
        if (current.isEmpty()) return null;
        if (player.isSecondaryUseActive() && !Crucibles.contents(current).solids().isEmpty()) {
            if (level instanceof ServerLevel server) {
                if (Crucibles.isHot(current, level.getGameTime()) && !player.isCreative() && !TongsItem.hasTongs(player)) {
                    HotPieceItem.burn(player);
                    tell(player, "metallurgia.crucible.need_tongs");
                } else {
                    ItemStack taken = Crucibles.takeLast(server, current);
                    holder.setCrucible(current);
                    player.getInventory().placeItemBackInInventory(taken, Prediction.SERVER_ONLY);
                    level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.6F, 1.3F);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide()) {
            if (Crucibles.isHot(current, level.getGameTime()) && !player.isCreative()) {
                HotPieceItem.burn(player);
                tell(player, "metallurgia.crucible.hot");
            } else {
                holder.setCrucible(ItemStack.EMPTY);
                player.getInventory().placeItemBackInInventory(current, Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Could this go into a crucible? (the client cannot check the melting recipes; the server checks again) */
    public static boolean mightMelt(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof BlockItem || Crucibles.isCrucible(stack)) return false;
        if (stack.getItem() instanceof AccessoryItem) return false; // hair, capes and wings do not melt
        if (stack.has(ModDataComponents.CAST_METAL.get())) return true;
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.startsWith("raw_") || path.startsWith("crushed_") || path.endsWith("_ingot") || stack.is(Items.COAL) || stack.is(Items.CHARCOAL)
                || path.endsWith("_nugget") || path.startsWith("rough_");
    }

    public static boolean isWater(ItemStack stack) {
        return stack.is(Items.WATER_BUCKET)
                || stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
    }

    public static void tell(Player player, String key) {
        if (!player.level().isClientSide()) player.sendOverlayMessage(Component.translatable(key).withStyle(ChatFormatting.GOLD));
    }
}
