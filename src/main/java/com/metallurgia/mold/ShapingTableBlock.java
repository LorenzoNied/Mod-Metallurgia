package com.metallurgia.mold;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The shaping table block. Right-clicking it opens the shaping screen
 * ({@link ShapingTableMenu}). The block stores nothing: like the vanilla stonecutter,
 * items left in it go back to the player when the screen closes.
 */
public class ShapingTableBlock extends Block {
    private static final Component TITLE = Component.translatable("container.metallurgia.shaping_table");

    public ShapingTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        // Menus are opened only on the server; NeoForge then tells the client to open the matching screen.
        if (!level.isClientSide()) {
            player.openMenu(state.getMenuProvider(level, pos));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider(
                (containerId, inventory, player) -> new ShapingTableMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
                TITLE);
    }
}
