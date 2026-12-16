package com.metallurgia.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Since 26.4 renderers and menu screens live in client registries. */
public final class ClientRegs {
    private ClientRegs() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntity(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
        BlockEntityRenderers.register((WritableRegistry) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, type, provider);
    }

    public static <T extends Entity> void entity(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, provider);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void screen(MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> constructor) {
        MenuScreens.register((WritableRegistry) BuiltInClientRegistries.MENU_SCREEN, type, constructor);
    }
}
