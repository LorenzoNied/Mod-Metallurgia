package com.metallurgia.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.metallurgia.furnace.FurnaceControllerBlockEntity;
import com.metallurgia.furnace.FurnaceMenu;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModFluids;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Draws the furnace screen with plain rectangles (placeholder look, final art later):
 * fuel slot with a flame bar on the left, thermometer, 3x3 melting slots with progress
 * bars, and the metal tank on the right with one colored band per metal.
 * Hovering the thermometer or the tank shows the exact numbers.
 */
public class FurnaceScreen extends AbstractContainerScreen<FurnaceMenu> {
    private static final int BG = 0xFFC6C6C6;
    private static final int DARK = 0xFF373737;
    private static final int SLOT = 0xFF8B8B8B;
    private static final int THERMO_X = 30, THERMO_Y = 18, THERMO_W = 10, THERMO_H = 54;
    private static final int TANK_X = 116, TANK_Y = 18, TANK_W = 52, TANK_H = 54;
    private static final int FLAME_X = 9, FLAME_Y = 44, FLAME_SIZE = 14;

    public FurnaceScreen(FurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 186); // taller than the default 166 to fit the tank row
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos, y = topPos;
        // Panel with a light top-left edge and a dark bottom-right edge.
        graphics.fill(x, y, x + imageWidth, y + imageHeight, BG);
        graphics.fill(x, y, x + imageWidth, y + 1, 0xFFFFFFFF);
        graphics.fill(x, y, x + 1, y + imageHeight, 0xFFFFFFFF);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, 0xFF555555);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, 0xFF555555);

        // Slots. Melting slots show one page of 9; unusable ones (furnace too small) are dark.
        int usable = menu.get(FurnaceMenu.DATA_SLOTS);
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            boolean melting = i < FurnaceControllerBlockEntity.MAX_SLOTS;
            if (melting && i / FurnaceMenu.SLOTS_PER_PAGE != menu.page()) continue;
            int sx = x + slot.x - 1, sy = y + slot.y - 1;
            graphics.fill(sx, sy, sx + 18, sy + 18, DARK);
            graphics.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
            graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, melting && i >= usable ? 0xFF5A5A5A : SLOT);
            int progress = melting && i < usable ? menu.get(FurnaceMenu.DATA_PROGRESS + i) : 0;
            if (progress > 0) {
                graphics.fill(sx + 1, sy + 15, sx + 1 + 16 * progress / 1000, sy + 17, 0xFFFF8A1E);
            }
        }
        // Page arrows when the furnace has more than 9 usable slots (5x5 furnaces).
        if (menu.pageCount() > 1) {
            String pages = "< " + (menu.page() + 1) + "/" + menu.pageCount() + " >";
            graphics.text(font, pages, x + 77 - font.width(pages) / 2, y + 74, 0xFF404040, false);
        }

        // Flame: how much of the current fuel item is left.
        graphics.fill(x + FLAME_X, y + FLAME_Y, x + FLAME_X + FLAME_SIZE, y + FLAME_Y + FLAME_SIZE, 0xFF6B6B6B);
        int burnTotal = menu.get(FurnaceMenu.DATA_BURN_TOTAL);
        int burn = menu.get(FurnaceMenu.DATA_BURN);
        if (burn > 0 && burnTotal > 0) {
            int h = Math.max(1, FLAME_SIZE * burn / burnTotal);
            graphics.fill(x + FLAME_X, y + FLAME_Y + FLAME_SIZE - h, x + FLAME_X + FLAME_SIZE, y + FLAME_Y + FLAME_SIZE, 0xFFFF7A00);
        }

        // Thermometer: red column = current temperature; yellow line = wall limit; orange line = fuel target.
        int scale = thermometerScale();
        int tx = x + THERMO_X, ty = y + THERMO_Y;
        graphics.fill(tx, ty, tx + THERMO_W, ty + THERMO_H, DARK);
        int temp = menu.get(FurnaceMenu.DATA_TEMPERATURE);
        int h = Math.min(THERMO_H, THERMO_H * temp / scale);
        graphics.fill(tx + 1, ty + THERMO_H - h, tx + THERMO_W - 1, ty + THERMO_H, 0xFFE02020);
        drawMark(graphics, tx, ty, menu.get(FurnaceMenu.DATA_MAX_TEMPERATURE), scale, 0xFFFFE040);
        drawMark(graphics, tx, ty, menu.get(FurnaceMenu.DATA_FUEL_TEMPERATURE), scale, 0xFFFF9020);

        // Tank: bands stacked from the bottom, each metal in its own color.
        int ax = x + TANK_X, ay = y + TANK_Y;
        graphics.fill(ax, ay, ax + TANK_W, ay + TANK_H, DARK);
        int selected = menu.get(FurnaceMenu.DATA_SELECTED);
        for (Band band : bands()) {
            graphics.fill(ax + 1, y + band.top, ax + TANK_W - 1, y + band.bottom, 0xFF000000 | band.metal.color());
            if (band.metal.ordinal() == selected) {
                // White frame = the metal that comes out of the faucets.
                graphics.outline(ax + 1, y + band.top, TANK_W - 2, band.bottom - band.top, 0xFFFFFFFF);
            }
        }

        // Numbers under the thermometer and the tank.
        graphics.text(font, temp + " °C", x + 8, y + 78, 0xFF404040, false);
        graphics.text(font, totalFluid() + "/" + menu.capacity() + " mB", x + TANK_X, y + 78, 0xFF404040, false);
    }

    /** One colored band of the tank, in screen coordinates relative to topPos. */
    private record Band(Metal metal, int top, int bottom) {}

    /** The tank bands, stacked from the bottom, one per metal with metal in it. */
    private List<Band> bands() {
        List<Band> bands = new ArrayList<>();
        int capacity = Math.max(1, menu.capacity());
        int bottom = TANK_Y + TANK_H;
        for (Metal metal : Metal.values()) {
            int amount = menu.fluid(metal);
            if (amount <= 0) continue;
            int height = Math.max(2, (int) Math.round((double) TANK_H * amount / capacity));
            int top = Math.max(TANK_Y, bottom - height);
            bands.add(new Band(metal, top, bottom));
            bottom = top;
        }
        return bands;
    }

    /** Clicking a band selects that metal for the faucets (sent to the server as a menu button). */
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() - leftPos, my = event.y() - topPos;
        // Page arrows: left half of the label goes back, right half goes forward.
        if (menu.pageCount() > 1 && my >= 72 && my < 84 && mx >= 52 && mx < 102) {
            menu.setPage(menu.page() + (mx < 77 ? -1 : 1));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        if (mx >= TANK_X && mx < TANK_X + TANK_W) {
            for (Band band : bands()) {
                if (my >= band.top && my < band.bottom) {
                    int id = band.metal.ordinal();
                    if (menu.clickMenuButton(minecraft.player, id)) {
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
                        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void drawMark(GuiGraphicsExtractor graphics, int tx, int ty, int value, int scale, int color) {
        if (value <= 0) return;
        int my = ty + THERMO_H - Math.min(THERMO_H, THERMO_H * value / scale);
        graphics.fill(tx - 2, my, tx + THERMO_W + 2, my + 1, color);
    }

    private int thermometerScale() {
        int max = Math.max(menu.get(FurnaceMenu.DATA_MAX_TEMPERATURE) * 5 / 4, menu.get(FurnaceMenu.DATA_FUEL_TEMPERATURE));
        return Math.max(100, Math.max(max, menu.get(FurnaceMenu.DATA_TEMPERATURE)));
    }

    private int totalFluid() {
        int total = 0;
        for (Metal metal : Metal.values()) total += menu.fluid(metal);
        return total;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        int mx = mouseX - leftPos, my = mouseY - topPos;
        List<Component> lines = new ArrayList<>();
        if (mx >= THERMO_X && mx < THERMO_X + THERMO_W && my >= THERMO_Y && my < THERMO_Y + THERMO_H) {
            lines.add(Component.translatable("gui.metallurgia.furnace.temperature", menu.get(FurnaceMenu.DATA_TEMPERATURE)));
            lines.add(Component.translatable("gui.metallurgia.furnace.limit", menu.get(FurnaceMenu.DATA_LEVEL),
                    menu.get(FurnaceMenu.DATA_MAX_TEMPERATURE)).withStyle(ChatFormatting.YELLOW));
            int fuel = menu.get(FurnaceMenu.DATA_FUEL_TEMPERATURE);
            lines.add(fuel > 0
                    ? Component.translatable("gui.metallurgia.furnace.fuel", fuel).withStyle(ChatFormatting.GOLD)
                    : Component.translatable("gui.metallurgia.furnace.no_fuel").withStyle(ChatFormatting.GRAY));
            lines.add(menu.get(FurnaceMenu.DATA_BLOWER) == 1
                    ? Component.translatable("gui.metallurgia.furnace.blower_on").withStyle(ChatFormatting.AQUA)
                    : Component.translatable("gui.metallurgia.furnace.blower_off").withStyle(ChatFormatting.GRAY));
            int bellows = menu.get(FurnaceMenu.DATA_BELLOWS);
            if (bellows > 0) {
                lines.add(Component.translatable("gui.metallurgia.furnace.bellows", bellows / 10).withStyle(ChatFormatting.AQUA));
            }
            if (menu.get(FurnaceMenu.DATA_TEMPERATURE) > menu.get(FurnaceMenu.DATA_MAX_TEMPERATURE)) {
                lines.add(Component.translatable("gui.metallurgia.furnace.cracking").withStyle(ChatFormatting.RED));
            }
        } else if (mx >= TANK_X && mx < TANK_X + TANK_W && my >= TANK_Y && my < TANK_Y + TANK_H) {
            lines.add(Component.translatable("gui.metallurgia.furnace.tank", totalFluid(), menu.capacity()));
            int slag = menu.get(FurnaceMenu.DATA_SLAG);
            if (slag > 0) lines.add(Component.translatable("gui.metallurgia.furnace.slag", slag, Math.min(20, slag / 5))
                    .withStyle(slag >= 40 ? ChatFormatting.RED : ChatFormatting.GRAY));
            int selected = menu.get(FurnaceMenu.DATA_SELECTED);
            for (Metal metal : Metal.values()) {
                int amount = menu.fluid(metal);
                if (amount > 0) {
                    boolean isSelected = metal.ordinal() == selected;
                    int percent = Math.round(100F * amount / Math.max(1, totalFluid()));
                    Component name = metal.hasFluid() ? ModFluids.MOLTEN.get(metal).block.get().getName()
                            : Component.translatable("metal.metallurgia." + metal.id());
                    lines.add(Component.translatable(isSelected ? "gui.metallurgia.furnace.tank_line_selected" : "gui.metallurgia.furnace.tank_line",
                            name, amount, percent)
                            .withStyle(isSelected ? ChatFormatting.WHITE : ChatFormatting.GRAY));
                }
            }
            int hint = menu.get(FurnaceMenu.DATA_ALLOY_HINT);
            if (hint >= 0 && hint < Metal.values().length) {
                lines.add(Component.translatable("gui.metallurgia.furnace.alloy_hint",
                        Component.translatable("metal.metallurgia." + Metal.values()[hint].id())).withStyle(ChatFormatting.YELLOW));
            }
            if (totalFluid() > 0) {
                lines.add(Component.translatable("gui.metallurgia.furnace.tank_hint").withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        if (!lines.isEmpty()) {
            graphics.setTooltipForNextFrame(font, lines, Optional.empty(), mouseX, mouseY);
        }
    }
}
