package com.metallurgia.forging;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * Sharpening: sneak + right-click a vanilla grindstone holding a forged weapon or axe. The edge
 * gives +2 damage for the next 40 hits (80 for Damascus steel) and costs 3 durability.
 */
public final class Sharpening {
    public static final float BONUS = 2.0F;
    public static final int HITS = 40;

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!player.isShiftKeyDown() || !sharpenable(stack) || !level.getBlockState(hit.getBlockPos()).is(Blocks.GRINDSTONE)) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel serverLevel) {
                int hits = hits(stack);
                stack.set(ModDataComponents.SHARPNESS.get(), hits);
                stack.hurtAndBreak(3, player, hand);
                serverLevel.playSound(null, hit.getBlockPos(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, 1.2F);
                player.sendOverlayMessage(Component.translatable("metallurgia.sharpen.done", Math.round(BONUS), hits));
            }
            return InteractionResult.SUCCESS;
        });
    }

    /** Forged weapons (but throwing knives, which stack) and axes can be sharpened. */
    public static boolean sharpenable(ItemStack stack) {
        if (!(stack.getItem() instanceof ForgedItem forged)) return false;
        ForgedKind kind = forged.kind();
        return (kind.category == ForgedKind.Category.WEAPON && kind != ForgedKind.THROWING_KNIFE) || kind == ForgedKind.AXE;
    }

    public static int hits(ItemStack stack) {
        return stack.get(ModDataComponents.CAST_METAL.get()) == Metal.DAMASCUS_STEEL ? HITS * 2 : HITS;
    }

    /** Extra damage of this hit, wearing the edge down by one. */
    public static float useEdge(ItemStack weapon) {
        int left = weapon.getOrDefault(ModDataComponents.SHARPNESS.get(), 0);
        if (left <= 0) return 0;
        if (left == 1) weapon.remove(ModDataComponents.SHARPNESS.get());
        else weapon.set(ModDataComponents.SHARPNESS.get(), left - 1);
        return BONUS;
    }

    private Sharpening() {}
}
