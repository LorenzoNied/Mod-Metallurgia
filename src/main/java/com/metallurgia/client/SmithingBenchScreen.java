package com.metallurgia.client;

import com.metallurgia.forging.SmithingBenchMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Draws the smithing bench like a crafting table: 3x3 grid, an arrow and the result slot. */
public class SmithingBenchScreen extends AbstractContainerScreen<SmithingBenchMenu> {
    public SmithingBenchScreen(SmithingBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.fill(x, y, x + imageWidth, y + 1, 0xFFFFFFFF);
        graphics.fill(x, y, x + 1, y + imageHeight, 0xFFFFFFFF);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, 0xFF555555);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, 0xFF555555);
        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1, sy = y + slot.y - 1;
            int size = slot.index == 9 ? 26 : 18;
            int offset = slot.index == 9 ? 4 : 0;
            graphics.fill(sx - offset, sy - offset, sx - offset + size, sy - offset + size, 0xFF373737);
            graphics.fill(sx - offset + 1, sy - offset + 1, sx - offset + size, sy - offset + size, 0xFFFFFFFF);
            graphics.fill(sx - offset + 1, sy - offset + 1, sx - offset + size - 1, sy - offset + size - 1, 0xFF8B8B8B);
        }
        graphics.text(font, "→", x + 94, y + 39, 0xFF404040, false);
    }
}
