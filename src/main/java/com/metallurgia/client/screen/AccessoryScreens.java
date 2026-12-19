package com.metallurgia.client.screen;

import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessorySlot;
import com.metallurgia.mixin.client.AbstractContainerScreenAccessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

/** Drawing the accessory slots on the survival and creative inventories (used by the screen mixins). */
public final class AccessoryScreens {
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    // Creative inventory tab: the 3 looks right of the armor: hair and cape side by side, wings under the hair.
    public static int creativeX(int index){return 149+(index-2)%2*18;}
    public static int creativeY(int index){return 15+(index-2)/2*18;}
    public static void drawSlot(GuiGraphicsExtractor graphics, AbstractContainerScreen<?> screen, Slot slot) {
        var pos = (AbstractContainerScreenAccessor) screen;
        int x = pos.metallurgia$leftPos() + slot.x - 1, y = pos.metallurgia$topPos() + slot.y - 1;
        graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, x, y, 18, 18);
        if (!slot.hasItem()){
            int i=slot instanceof AccessorySlot?slot.getContainerSlot():creativeAccessoryIndex(slot);
            var icon=Identifier.fromNamespaceAndPath("metallurgia","container/slot/"+switch(i){case Accessories.HAIR_SLOT->"hair";case Accessories.CAPE_SLOT->"cape";default->"wings";});
            graphics.blitSprite(GuiPipeline.TEXTURED,icon,x+1,y+1,16,16);
        }
    }

    /**
     * In the creative inventory tab every slot wraps a slot of the player's inventory menu, at the
     * same index: the look slot index (2..4) if this one wraps a look slot, else -1.
     */
    public static int creativeAccessoryIndex(Slot slot) {
        if (slot instanceof com.metallurgia.mixin.client.CreativeSlotWrapperAccessor wrapper) {
            return wrapper.metallurgia$target() instanceof AccessorySlot accessory ? accessory.getContainerSlot() : -1;
        }
        var player = Minecraft.getInstance().player;
        if (player == null) return -1;
        int i = slot.getContainerSlot();
        var slots = player.inventoryMenu.slots;
        if (i < 0 || i >= slots.size() || !(slots.get(i) instanceof AccessorySlot accessory) || slot.container != accessory.container) return -1;
        return accessory.getContainerSlot();
    }

    private AccessoryScreens() {}
}
