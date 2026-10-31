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

    // Power slots 0 and 1 right of the armor, 6 and 7 left of it; the looks in a square further right.
    public static int creativeX(int index){return index<2?CREATIVE_X:index>=6?9:149+(index-2)%2*18;}
    public static int creativeY(int index){return index<2?CREATIVE_Y+index*27:index>=6?CREATIVE_Y+(index-6)*27:15+(index-2)/2*18;}
    public static void drawSlot(GuiGraphicsExtractor graphics, AbstractContainerScreen<?> screen, Slot slot) {
        var pos = (com.metallurgia.mixin.client.AbstractContainerScreenAccessor) screen;
        int x = pos.metallurgia$leftPos() + slot.x - 1, y = pos.metallurgia$topPos() + slot.y - 1;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, x, y, 18, 18);
        if (!slot.hasItem()){
            int i=slot instanceof AccessorySlot?slot.getContainerSlot():creativeAccessoryIndex(slot);
            var icon=com.metallurgia.accessory.Accessories.isPowerSlot(i)?EMPTY_ICON:Identifier.fromNamespaceAndPath("metallurgia","container/slot/"+switch(i){case 2->"hair";case 3->"cape";case 4->"wings";default->"ornament";});
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED,icon,x+1,y+1,16,16);
        }
    }

    /**
     * In the creative inventory tab every slot wraps a slot of the player's inventory menu, at the
     * same index: the accessory index (0..7) if this one wraps an accessory slot, else -1.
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
