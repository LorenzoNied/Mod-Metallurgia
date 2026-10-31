package com.metallurgia.client;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.forging.WeaponBenchMenu;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * The assembly minigame of the Weapon and Tool Bench, in two steps:
 * 1. Fitting: the parts lie loose on the bench; drag each one onto its outline (the blade top right, the
 *    grip bottom left, like the weapon itself). The closer it is dropped to the outline, the better the fit.
 * 2. Pins: a marker sweeps over a bar; click (or Space) on the yellow to drive each of the {@link #PINS} pins.
 * The score (half fit, half pins) goes to the server, which makes the item: a good job adds purity, a sloppy
 * one leaves the parts loose.
 */
public class WeaponBenchScreen extends AbstractContainerScreen<WeaponBenchMenu> {
    private static final int W = 200, H = 160, ICON = 24, SNAP = 20, PERFECT_DROP = 3;
    private static final int PINS = 3, BAR_X = 20, BAR_Y = 124, BAR_W = 160, BAR_H = 12;

    /** One part on the screen: where it is (top left, relative to the window) and where it belongs. */
    private static final class Piece {
        final ItemStack stack;
        float x, y;
        final int tx, ty;
        boolean locked;
        float fit;

        Piece(ItemStack stack, float x, float y, int tx, int ty) {
            this.stack = stack;
            this.x = x;
            this.y = y;
            this.tx = tx;
            this.ty = ty;
        }
    }

    private final List<Piece> pieces = new ArrayList<>();
    private Piece dragged;
    private float grabX, grabY;
    private final List<Float> pins = new ArrayList<>();
    private int cooldown;
    private boolean sent;
    private String lastResult = "";
    private int lastColor = 0xFFFFFFFF;

    public WeaponBenchScreen(WeaponBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, W, H);
    }

    // The parts arrive with the first slot update, a moment after the screen opens.
    private void layOut() {
        List<ItemStack> parts = menu.parts();
        if (!pieces.isEmpty() || parts.isEmpty()) return;
        RandomSource random = RandomSource.create();
        int n = parts.size();
        List<Integer> spots = new ArrayList<>();
        for (int i = 0; i < n; i++) spots.add(i);
        net.minecraft.util.Util.shuffle(spots, random);
        for (int i = 0; i < n; i++) {
            // Outlines on a diagonal: main part top right ... grip bottom left.
            float t = n == 1 ? 0.5F : i / (float) (n - 1);
            int tx = Math.round(142 - t * 100), ty = Math.round(24 + t * 60);
            // Loose on the bench along the bottom, each in its own (shuffled) spot.
            float x = 10 + spots.get(i) * ((W - 20 - ICON) / (float) Math.max(1, n - 1)) * (n == 1 ? 0 : 1) + random.nextInt(6);
            float y = 112 + random.nextInt(14);
            pieces.add(new Piece(parts.get(i), x, y, tx, ty));
        }
    }

    private boolean fitting() {
        return pieces.isEmpty() || pieces.stream().anyMatch(p -> !p.locked);
    }

    // ---- the pins (same rules as the anvil's marker: harder metals sweep faster, smaller zone) ----

    private float goodWidth() {
        return Math.max(0.14F, 0.34F - 0.04F * (menu.difficulty() - 1));
    }

    private float perfectWidth() {
        return goodWidth() * 0.3F;
    }

    private float marker(float partialTick) {
        float speed = 0.7F + 0.2F * (menu.difficulty() - 1);
        float t = (minecraft.level.getGameTime() + partialTick) / 20F * speed;
        float frac = t - (float) Math.floor(t);
        return frac < 0.5F ? frac * 2 : 2 - frac * 2;
    }

    private void drivePin() {
        if (cooldown > 0 || fitting() || sent) return;
        cooldown = 5;
        float distance = Math.abs(marker(0) - 0.5F);
        float pin = distance <= perfectWidth() / 2 ? 1F : distance <= goodWidth() / 2 ? 0.6F : 0F;
        pins.add(pin);
        int quality = pin == 1F ? 2 : pin > 0 ? 1 : 0;
        lastResult = Component.translatable("gui.metallurgia.bench.pin." + quality).getString();
        lastColor = quality == 2 ? 0xFFFFE040 : quality == 1 ? 0xFF60E060 : 0xFFE05050;
        minecraft.level.playLocalSound(minecraft.player.blockPosition(), net.minecraft.sounds.SoundEvents.ANVIL_USE,
                net.minecraft.sounds.SoundSource.BLOCKS, 0.4F, quality == 2 ? 1.6F : quality == 1 ? 1.2F : 0.7F, false);
        if (pins.size() >= PINS) finish();
    }

    /** Half the score is the fit, half the pins. */
    private void finish() {
        float fit = 0, pin = 0;
        for (Piece piece : pieces) fit += piece.fit;
        for (float p : pins) pin += p;
        int score = Math.round(100 * (0.5F * fit / pieces.size() + 0.5F * pin / PINS));
        sent = true;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, score);
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!fitting()) {
            drivePin();
            return true;
        }
        float mx = (float) event.x() - leftPos, my = (float) event.y() - topPos;
        for (int i = pieces.size() - 1; i >= 0; i--) { // the one drawn on top first
            Piece piece = pieces.get(i);
            if (!piece.locked && mx >= piece.x && mx < piece.x + ICON && my >= piece.y && my < piece.y + ICON) {
                dragged = piece;
                grabX = mx - piece.x;
                grabY = my - piece.y;
                pieces.remove(i);
                pieces.add(piece); // bring it to the top
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragged != null) {
            dragged.x = (float) event.x() - leftPos - grabX;
            dragged.y = (float) event.y() - topPos - grabY;
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragged != null) {
            float distance = (float) Math.hypot(dragged.x - dragged.tx, dragged.y - dragged.ty);
            if (distance <= SNAP) {
                // Dropped within a few pixels = a perfect fit; at the edge of the snap = a poor one.
                dragged.fit = distance <= PERFECT_DROP ? 1F : 1F - (distance - PERFECT_DROP) / (SNAP - PERFECT_DROP) * 0.8F;
                dragged.locked = true;
                dragged.x = dragged.tx;
                dragged.y = dragged.ty;
                minecraft.level.playLocalSound(minecraft.player.blockPosition(), net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, 0.8F + dragged.fit * 0.6F, false);
            }
            dragged = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_SPACE) {
            drivePin();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        layOut();
        if (cooldown > 0) cooldown--;
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos, y = topPos;
        // The bench top: planks of oak.
        graphics.fill(x, y, x + W, y + H, 0xFF6B4A2B);
        for (int row = 0; row < H; row += 16) graphics.fill(x, y + row, x + W, y + row + 1, 0xFF4E3520);
        graphics.outline(x, y, W, H, 0xFF2E1F12);
        graphics.fill(x + 4, y + 104, x + W - 4, y + H - 4, 0x40000000); // where the loose parts lie

        // Outlines: a dark shadow of each part where it belongs.
        for (Piece piece : pieces) {
            int tx = x + piece.tx, ty = y + piece.ty;
            graphics.fill(tx - 1, ty - 1, tx + ICON + 1, ty + ICON + 1, piece.locked ? 0xFF8A7040 : 0xFFE0C080);
            graphics.fill(tx, ty, tx + ICON, ty + ICON, 0xFF3A2816);
            if (!piece.locked) {
                drawItem(graphics, piece.stack, tx, ty);
                graphics.fill(tx, ty, tx + ICON, ty + ICON, 0x983A2816); // only a shadow of it shows
            }
        }
        for (Piece piece : pieces) {
            drawItem(graphics, piece.stack, x + Math.round(piece.x), y + Math.round(piece.y));
        }

        if (fitting()) {
            graphics.text(font, Component.translatable("gui.metallurgia.bench.fit"), x + 8, y + 6, 0xFFFFE8C0, false);
            return;
        }
        // Pins: red = miss, green = good, yellow = perfect, white line = the marker.
        graphics.text(font, Component.translatable("gui.metallurgia.bench.pins", Math.min(PINS, pins.size() + 1), PINS), x + 8, y + 6, 0xFFFFE8C0, false);
        int bx = x + BAR_X, by = y + BAR_Y;
        graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF7A2A2A);
        int goodHalf = Math.round(BAR_W * goodWidth() / 2), perfectHalf = Math.max(1, Math.round(BAR_W * perfectWidth() / 2));
        int center = bx + BAR_W / 2;
        graphics.fill(center - goodHalf, by, center + goodHalf, by + BAR_H, 0xFF3A8A3A);
        graphics.fill(center - perfectHalf, by, center + perfectHalf, by + BAR_H, 0xFFE0C040);
        if (!sent) {
            int mx = bx + Math.round(marker(partialTick) * (BAR_W - 2));
            graphics.fill(mx, by - 3, mx + 2, by + BAR_H + 3, 0xFFFFFFFF);
        }
        float fit = 0;
        for (Piece piece : pieces) fit += piece.fit;
        graphics.text(font, Component.translatable("gui.metallurgia.bench.fit_score", Math.round(100 * fit / pieces.size())), bx, by - 14, 0xFFE0D0B0, false);
        if (!lastResult.isEmpty()) graphics.text(font, lastResult, bx + BAR_W - font.width(lastResult), by - 14, lastColor, false);
    }

    /** An item icon at 1.5x, so the parts are easy to grab. */
    private void drawItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(1.5F, 1.5F);
        graphics.item(stack, 0, 0);
        if (stack.getCount() > 1) graphics.itemDecorations(font, stack, 0, 0);
        graphics.pose().popMatrix();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // The instructions are drawn with the background; no title or inventory labels.
    }
}
