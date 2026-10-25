package com.metallurgia.client;

import com.metallurgia.accessory.AccessorySlot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

/** Drawing the accessory slots on the survival and creative inventories (used by the screen mixins). */
public final class AccessoryScreens {
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final Identifier EMPTY_ICON = Identifier.fromNamespaceAndPath("metallurgia", "container/slot/accessory");
    /** Creative inventory tab: right of the armor slots. */
    public static final int CREATIVE_X = 129, CREATIVE_Y = 6;

    public static void drawSlot(GuiGraphicsExtractor graphics, AbstractContainerScreen<?> screen, Slot slot) {
        var pos = (com.metallurgia.mixin.client.AbstractContainerScreenAccessor) screen;
        int x = pos.metallurgia$leftPos() + slot.x - 1, y = pos.metallurgia$topPos() + slot.y - 1;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, x, y, 18, 18);
        if (!slot.hasItem()) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, EMPTY_ICON, x + 1, y + 1, 16, 16);
    }

    /**
     * In the creative inventory tab every slot wraps a slot of the player's inventory menu, at the
     * same index: the accessory number (0 or 1) if this one wraps an accessory slot, else -1.
     */
    public static int creativeAccessoryIndex(Slot slot) {
        var player = Minecraft.getInstance().player;
        if (player == null) return -1;
        int i = slot.getContainerSlot();
        var slots = player.inventoryMenu.slots;
        if (i < 0 || i >= slots.size() || !(slots.get(i) instanceof AccessorySlot accessory) || slot.container != accessory.container) return -1;
        return accessory.getContainerSlot();
    }

    private AccessoryScreens() {}
}
