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
 * The assembly minigame of the Weapon and Tool Bench and of the Armor Bench, in two steps:
 * 1. Fitting: the parts lie loose on the bench; drag each one onto its outline (the blade top right, the
 *    grip bottom left, like the weapon itself). The closer it is dropped to the outline, the better the fit.
 * 2. Weapons and tools, pins: a marker sweeps over a bar; click (or Space) on the yellow to drive each of the {@link #PINS} pins.
 *    Armor, rivets: the piece's silhouette, where {@link #RIVETS} rivets light up one at a time; click each before it goes out
 *    (quick = perfect). Chainmail has {@link #RINGS} rings instead, lit along a snake so each links to the one before.
 * The score (half fit, half pins or rivets) goes to the server, which makes the item: a good job adds purity, a sloppy
 * one leaves the parts loose.
 */
public class WeaponBenchScreen extends AbstractContainerScreen<WeaponBenchMenu> {
    private static final int W = 200, H = 160, ICON = 24, SNAP = 20, PERFECT_DROP = 3;
    private static final int PINS = 3, BAR_X = 20, BAR_Y = 124, BAR_W = 160, BAR_H = 12;
    private static final int RIVETS = 6, RINGS = 8, RIVET_GAP = 6, HIT = 7;
    /** The armor's silhouette: the finished piece drawn this big, centered here (window coordinates). */
    private static final int SIL_SCALE = 6, SIL_X = W / 2, SIL_Y = 70;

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
    // Armor Bench: where the rivets are (window coordinates), how each went, which one is lit and for how long.
    private final List<int[]> rivets = new ArrayList<>();
    private final List<Float> riveted = new ArrayList<>();
    private int lit = -1, litTicks, litFor, gap = RIVET_GAP;
    private final RandomSource luck = RandomSource.create();
    private int preview = -1;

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

    /** Previews and tests: the parts already fitted, this many rivets driven and the next one lit. */
    public void previewRivets(int done) {
        preview = done;
    }

    // ---- the rivets (Armor Bench) ----

    private boolean armor() {
        return menu.station() == com.metallurgia.forging.BenchStation.ARMOR;
    }

    private boolean mail() {
        return menu.result().getItem() instanceof com.metallurgia.forging.ForgedItem forged && forged.kind().isMail();
    }

    /** How long a rivet stays lit: harder metals go out sooner. */
    private int litWindow() {
        return Math.round(Math.max(12, 30 - 4 * (menu.difficulty() - 1)) / menu.speed());
    }

    /** Rivets around the edge of the silhouette; rings in two rows over it, in a snake (each next to the one before). */
    private void placeRivets() {
        RandomSource random = RandomSource.create();
        if (mail()) {
            for (int i = 0; i < RINGS; i++) {
                int row = i / 4, col = row == 0 ? i % 4 : 3 - i % 4;
                rivets.add(new int[]{SIL_X - 33 + col * 22, SIL_Y - 14 + row * 24});
            }
            return;
        }
        float start = random.nextFloat() * 6.28F;
        for (int i = 0; i < RIVETS; i++) {
            float angle = start + i * 6.2832F / RIVETS;
            // On the piece itself (an armor icon fills the middle of its square, a little wider than tall).
            float reach = 0.55F + random.nextFloat() * 0.45F;
            rivets.add(new int[]{SIL_X + Math.round((float) Math.cos(angle) * 30 * reach) + random.nextInt(5) - 2,
                    SIL_Y - 2 + Math.round((float) Math.sin(angle) * 18 * reach) + random.nextInt(5) - 2});
        }
        net.minecraft.util.Util.shuffle(rivets, random); // they light up in no order
    }

    private int rivetCount() {
        return mail() ? RINGS : RIVETS;
    }

    private void tickRivets() {
        if (sent || fitting() || !armor()) return;
        if (rivets.isEmpty()) placeRivets();
        if (lit < 0) {
            if (--gap <= 0 && riveted.size() < rivetCount()) {
                lit = riveted.size();
                litTicks = 0;
                litFor = Math.max(6, Math.round(litWindow() * (0.7F + luck.nextFloat() * 0.6F))); // each one stays lit for its own time
            }
            return;
        }
        if (++litTicks > litFor) rivetDone(0F); // it went out
    }

    private void rivetDone(float score) {
        riveted.add(score);
        lit = -1;
        gap = 4 + luck.nextInt(17); // from 0.2 to 1 second until the next one
        int quality = score == 1F ? 2 : score > 0 ? 1 : 0;
        lastResult = Component.translatable(quality == 0 ? "gui.metallurgia.bench.rivet.0" : "gui.metallurgia.bench.pin." + quality).getString();
        lastColor = quality == 2 ? 0xFFFFE040 : quality == 1 ? 0xFF60E060 : 0xFFE05050;
        if (quality > 0) {
            minecraft.level.playLocalSound(minecraft.player.blockPosition(), mail() ? net.minecraft.sounds.SoundEvents.CHAIN_PLACE : net.minecraft.sounds.SoundEvents.ANVIL_USE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.4F, quality == 2 ? 1.6F : 1.1F, false);
        }
        if (riveted.size() >= rivetCount()) finish();
    }

    /** A click on the lit rivet: quick (first half of its time) = perfect. */
    private void clickRivet(float mx, float my) {
        if (lit < 0 || sent) return;
        int[] rivet = rivets.get(lit);
        if (Math.abs(mx - rivet[0]) > HIT || Math.abs(my - rivet[1]) > HIT) return;
        rivetDone(litTicks <= litFor / 2 ? 1F : 0.6F);
    }

    // ---- the pins (same rules as the anvil's marker: harder metals sweep faster, smaller zone) ----

    private float goodWidth() {
        return Math.min(0.85F, Math.max(0.14F, 0.34F - 0.04F * (menu.difficulty() - 1)) * menu.zone());
    }

    private float perfectWidth() {
        return goodWidth() * 0.3F;
    }

    private float marker(float partialTick) {
        float speed = (0.7F + 0.2F * (menu.difficulty() - 1)) * menu.speed();
        float t = (minecraft.level.getGameTime() + partialTick) / 20F * speed;
        float frac = t - (float) Math.floor(t);
        return frac < 0.5F ? frac * 2 : 2 - frac * 2;
    }

    private void drivePin() {
        if (cooldown > 0 || fitting() || sent || armor()) return;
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

    /** Half the score is the fit, half the pins (or rivets). */
    private void finish() {
        float fit = 0, pin = 0;
        for (Piece piece : pieces) fit += piece.fit;
        List<Float> driven = armor() ? riveted : pins;
        for (float p : driven) pin += p;
        int score = Math.round(100 * (0.5F * fit / pieces.size() + 0.5F * pin / (armor() ? rivetCount() : PINS)));
        sent = true;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, score);
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!fitting()) {
            if (armor()) clickRivet((float) event.x() - leftPos, (float) event.y() - topPos);
            else drivePin();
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
                // Dropped within a few pixels = a perfect fit (more of them for a better smith and hammer); at the edge of the snap = a poor one.
                float perfectDrop = Math.min(SNAP / 2F, PERFECT_DROP * menu.zone());
                dragged.fit = distance <= perfectDrop ? 1F : 1F - (distance - perfectDrop) / (SNAP - perfectDrop) * 0.8F;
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
        if (preview >= 0 && !pieces.isEmpty()) {
            for (Piece piece : pieces) {
                piece.locked = true;
                piece.fit = 1F;
                piece.x = piece.tx;
                piece.y = piece.ty;
            }
            placeRivets();
            for (int i = 0; i < preview; i++) riveted.add(i % 3 == 2 ? 0.6F : 1F);
            lit = preview;
            preview = -1;
        }
        if (cooldown > 0) cooldown--;
        tickRivets();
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

        if (!fitting() && armor()) {
            extractRivets(graphics, x, y);
            return;
        }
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

    /** The Armor Bench's second step: the piece's silhouette and its rivets (or rings). */
    private void extractRivets(GuiGraphicsExtractor graphics, int x, int y) {
        boolean mail = mail();
        String title = mail ? "gui.metallurgia.bench.rings" : "gui.metallurgia.bench.rivets";
        graphics.text(font, Component.translatable(title, Math.min(rivetCount(), riveted.size() + 1), rivetCount()), x + 8, y + 6, 0xFFFFE8C0, false);
        // The silhouette: the finished piece, big and dark, on a leather pad.
        int half = 8 * SIL_SCALE;
        graphics.fill(x + SIL_X - half - 6, y + SIL_Y - half - 6, x + SIL_X + half + 6, y + SIL_Y + half + 6, 0xFF4A3220);
        if (!menu.result().isEmpty()) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + SIL_X - half, y + SIL_Y - half);
            graphics.pose().scale(SIL_SCALE, SIL_SCALE);
            graphics.item(menu.result(), 0, 0);
            graphics.pose().popMatrix();
            graphics.fill(x + SIL_X - half - 6, y + SIL_Y - half - 6, x + SIL_X + half + 6, y + SIL_Y + half + 6, 0x704A3220);
        }
        if (rivets.isEmpty()) return;
        // Chainmail: the rings already linked are joined to the one before (they follow a snake, so always side by side).
        if (mail) {
            for (int i = 1; i < riveted.size(); i++) {
                if (riveted.get(i) == 0F || riveted.get(i - 1) == 0F) continue;
                int[] a = rivets.get(i - 1), b = rivets.get(i);
                graphics.fill(x + Math.min(a[0], b[0]) - 1, y + Math.min(a[1], b[1]) - 1, x + Math.max(a[0], b[0]) + 1, y + Math.max(a[1], b[1]) + 1, 0xFFC8C8C8);
            }
        }
        for (int i = 0; i < rivets.size(); i++) {
            int rx = x + rivets.get(i)[0], ry = y + rivets.get(i)[1];
            int color;
            if (i < riveted.size()) color = riveted.get(i) == 1F ? 0xFFFFD040 : riveted.get(i) > 0 ? 0xFFB0B0B0 : 0xFFB03030;
            else if (i == lit) color = (litTicks / 3) % 2 == 0 ? 0xFFFFF4A0 : 0xFFFFB040;
            else color = 0xFF2A1A10;
            int r = i == lit ? 5 : 3;
            if (mail) {
                // A ring: a hollow square.
                graphics.outline(rx - r - 1, ry - r - 1, 2 * r + 2, 2 * r + 2, color);
                graphics.outline(rx - r, ry - r, 2 * r, 2 * r, color);
            } else {
                graphics.fill(rx - r, ry - r, rx + r, ry + r, color);
                graphics.outline(rx - r - 1, ry - r - 1, 2 * r + 2, 2 * r + 2, 0xFF1A100A);
            }
            if (i == lit) {
                // How long it stays lit: a shrinking bar under it.
                int left = Math.round(14 * (1 - litTicks / (float) Math.max(1, litFor)));
                graphics.fill(rx - 7, ry + r + 3, rx - 7 + left, ry + r + 5, 0xFFFFE8C0);
            }
        }
        float fit = 0;
        for (Piece piece : pieces) fit += piece.fit;
        graphics.text(font, Component.translatable("gui.metallurgia.bench.fit_score", Math.round(100 * fit / pieces.size())), x + 8, y + H - 14, 0xFFE0D0B0, false);
        if (!lastResult.isEmpty()) graphics.text(font, lastResult, x + W - 8 - font.width(lastResult), y + H - 14, lastColor, false);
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
