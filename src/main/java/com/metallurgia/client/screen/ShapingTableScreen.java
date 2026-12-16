package com.metallurgia.client.screen;

import java.util.List;
import java.util.Optional;

import com.metallurgia.mold.MoldItem;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.mold.ShapingTableMenu;
import com.mojang.blaze3d.platform.cursor.CursorTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * Draws the shaping table: clay slot on the left, a scrollable grid of shape buttons
 * (4 columns x 3 rows) in the middle, result slot on the right.
 * It reuses the vanilla stonecutter textures and follows the vanilla StonecutterScreen.
 * Only drawing and mouse handling live here; the rules are in {@link ShapingTableMenu}.
 */
public class ShapingTableScreen extends AbstractContainerScreen<ShapingTableMenu> {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/stonecutter.png");
    private static final Identifier SCROLLER = Identifier.withDefaultNamespace("container/stonecutter/scroller");
    private static final Identifier SCROLLER_DISABLED = Identifier.withDefaultNamespace("container/stonecutter/scroller_disabled");
    private static final Identifier BUTTON = Identifier.withDefaultNamespace("container/stonecutter/recipe");
    private static final Identifier BUTTON_SELECTED = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
    private static final Identifier BUTTON_HIGHLIGHTED = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");

    private static final int COLUMNS = 4;
    private static final int ROWS = 3;
    private static final int GRID_X = 52;
    private static final int GRID_Y = 14;
    private static final int BUTTON_W = 16;
    private static final int BUTTON_H = 18;

    private float scrollOffs;
    private boolean scrolling;
    private int startIndex;
    private boolean showShapes;

    public ShapingTableScreen(ShapingTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        menu.registerUpdateListener(this::containerChanged);
        this.titleLabelY--;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTick = graphics.partialTicks();
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);

        int scrollerX = leftPos + 119;
        int scrollerY = topPos + 15;
        graphics.blitSprite(GuiPipeline.TEXTURED, isScrollBarActive() ? SCROLLER : SCROLLER_DISABLED,
                scrollerX, scrollerY + (int) (41.0F * scrollOffs), 12, 15);
        if (mouseX >= scrollerX && mouseY >= scrollerY && mouseX < scrollerX + 12 && mouseY < scrollerY + 54) {
            graphics.requestCursor(isScrollBarActive()
                    ? (scrolling ? CursorTypes.RESIZE_NS : CursorTypes.POINTING_HAND)
                    : CursorTypes.NOT_ALLOWED);
        }

        if (!showShapes) {
            return;
        }
        List<Holder.Reference<MoldShape>> shapes = menu.shapes();
        MoldItem mold = menu.moldForInput();
        for (int index = startIndex; index < startIndex + COLUMNS * ROWS && index < shapes.size(); index++) {
            int x = buttonX(index);
            int y = buttonY(index);
            boolean hovered = mouseX >= x && mouseY >= y - 1 && mouseX < x + BUTTON_W && mouseY < y - 1 + BUTTON_H;
            Identifier sprite = index == menu.selectedShape() ? BUTTON_SELECTED : hovered ? BUTTON_HIGHLIGHTED : BUTTON;
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y - 1, BUTTON_W, BUTTON_H);
            if (hovered) {
                graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
            graphics.item(mold.withShape(shapes.get(index).key()), x, y);
        }
    }

    /** Tooltip over a button: mold name + clay cost (red if there is not enough clay). */
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        moldTooltip(graphics, graphics.mouseX(), graphics.mouseY());
    }

    private void moldTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!showShapes) {
            return;
        }
        List<Holder.Reference<MoldShape>> shapes = menu.shapes();
        int clay = menu.getSlot(ShapingTableMenu.INPUT_SLOT).getItem().getCount();
        for (int index = startIndex; index < startIndex + COLUMNS * ROWS && index < shapes.size(); index++) {
            int x = buttonX(index);
            int y = buttonY(index);
            if (mouseX >= x && mouseY >= y && mouseX < x + BUTTON_W && mouseY < y + BUTTON_H) {
                Holder.Reference<MoldShape> shape = shapes.get(index);
                int cost = shape.value().clayCost();
                Component name = menu.moldForInput().withShape(shape.key()).getHoverName();
                Component costLine = Component.translatable("gui.metallurgia.shaping_table.cost", cost)
                        .withStyle(clay >= cost ? ChatFormatting.GRAY : ChatFormatting.RED);
                graphics.setTooltipForNextFrame(font, List.of(name, costLine), Optional.empty(), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (showShapes) {
            for (int index = startIndex; index < startIndex + COLUMNS * ROWS && index < menu.shapes().size(); index++) {
                double dx = event.x() - buttonX(index);
                double dy = event.y() - (buttonY(index) - 2);
                if (dx >= 0 && dy >= 0 && dx < BUTTON_W && dy < BUTTON_H && menu.clickMenuButton(minecraft.player, index)) {
                    minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F, 1.0F));
                    // Sends "button N clicked" to the server, which runs clickMenuButton there too.
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
                    return true;
                }
            }
            int scrollerX = leftPos + 119;
            int scrollerY = topPos + 9;
            if (event.x() >= scrollerX && event.x() < scrollerX + 12 && event.y() >= scrollerY && event.y() < scrollerY + 54) {
                scrolling = true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (scrolling && isScrollBarActive()) {
            int top = topPos + GRID_Y;
            scrollOffs = com.metallurgia.platform.Clamp.clamp(((float) event.y() - top - 7.5F) / (54 - 15.0F), 0.0F, 1.0F);
            startIndex = (int) (scrollOffs * offscreenRows() + 0.5) * COLUMNS;
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        scrolling = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (super.mouseScrolled(x, y, scrollX, scrollY)) {
            return true;
        }
        if (isScrollBarActive()) {
            scrollOffs = com.metallurgia.platform.Clamp.clamp(scrollOffs - (float) scrollY / offscreenRows(), 0.0F, 1.0F);
            startIndex = (int) (scrollOffs * offscreenRows() + 0.5) * COLUMNS;
        }
        return true;
    }

    private int buttonX(int index) {
        return leftPos + GRID_X + (index - startIndex) % COLUMNS * BUTTON_W;
    }

    private int buttonY(int index) {
        return topPos + GRID_Y + (index - startIndex) / COLUMNS * BUTTON_H + 2;
    }

    private boolean isScrollBarActive() {
        return showShapes && menu.shapes().size() > COLUMNS * ROWS;
    }

    private int offscreenRows() {
        return (menu.shapes().size() + COLUMNS - 1) / COLUMNS - ROWS;
    }

    private void containerChanged() {
        showShapes = menu.hasClay();
        if (!showShapes) {
            scrollOffs = 0.0F;
            startIndex = 0;
        }
    }
}
