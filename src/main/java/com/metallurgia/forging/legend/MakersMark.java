package com.metallurgia.forging.legend;

import com.metallurgia.forging.Quality;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The smith's mark: every item assembled at a bench says who forged it. Masterworks also get a legendary
 * name and a story of the place where they were made ({@link LegendNames}).
 */
public final class MakersMark {
    public static void apply(ItemStack stack, Player smith, ServerLevel level, BlockPos where) {
        if (!(stack.getItem() instanceof ForgedItem forged)) return;
        String name = smith.getName().getString();
        stack.set(ModDataComponents.FORGER.get(), name);
        int purity = stack.getOrDefault(ModDataComponents.PURITY.get(), 0);
        if (Quality.of(purity) != Quality.MASTERWORK) return;
        if (!LegendNames.sunKing(stack, forged.kind(), level, level.getRandom().nextFloat())) LegendNames.name(stack, forged.kind(), level, where, level.getRandom());
    }

    private MakersMark() {}
}
