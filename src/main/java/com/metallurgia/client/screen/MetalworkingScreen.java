package com.metallurgia.client.screen;

import com.metallurgia.crafting.MetalworkingMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** The Metalworking Table: a dark iron panel with the 4x4 grid, a hammer-and-arrow mark and the result. */
public class MetalworkingScreen extends AbstractContainerScreen<MetalworkingMenu> {
    private static final int PANEL = 0xFF4A4C52, EDGE_LIGHT = 0xFF7A7D86, EDGE_DARK = 0xFF26272B;

    public MetalworkingScreen(MetalworkingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 184);
        inventoryLabelY = 91;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTick = graphics.partialTicks();
        super.extractBackground(graphics);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, PANEL);
        graphics.fill(x, y, x + imageWidth, y + 1, EDGE_LIGHT);
        graphics.fill(x, y, x + 1, y + imageHeight, EDGE_LIGHT);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, EDGE_DARK);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, EDGE_DARK);
        // Rivets in the corners.
        for (int[] r : new int[][]{{4, 4}, {imageWidth - 6, 4}, {4, imageHeight - 6}, {imageWidth - 6, imageHeight - 6}}) {
            graphics.fill(x + r[0], y + r[1], x + r[0] + 2, y + r[1] + 2, 0xFFB0B4BC);
        }
        for (Slot slot : menu.slots) {
            boolean result = slot.index == MetalworkingMenu.GRID;
            int size = result ? 26 : 18;
            int offset = result ? 4 : 0;
            int sx = x + slot.x - 1 - offset, sy = y + slot.y - 1 - offset;
            graphics.fill(sx, sy, sx + size, sy + size, EDGE_DARK);
            graphics.fill(sx + 1, sy + 1, sx + size, sy + size, EDGE_LIGHT);
            graphics.fill(sx + 1, sy + 1, sx + size - 1, sy + size - 1, result ? 0xFF8A5A2A : 0xFF33353A);
        }
        graphics.text(font, "⚒ →", x + 100, y + 49, 0xFFE0A040, false);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY();
        graphics.text(font, title, titleLabelX, titleLabelY, 0xFFE8E8E8, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFE8E8E8, false);
    }
}
