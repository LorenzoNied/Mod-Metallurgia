package com.metallurgia.client;

import com.metallurgia.forging.SharpeningMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * The sharpening minigame at the grindstone. The mouse's height sets the blade's angle against the wheel; holding the
 * button presses it on. While pressed at the angle in the green band (which wanders, faster and narrower for harder
 * metals) the edge grows; at a wrong angle it is ground away. Pressing heats the steel: let go before the heat bar fills,
 * or the piece loses its temper. It ends with a full edge, when time runs out, or on Esc (keeping what was done).
 */
public class SharpeningScreen extends AbstractContainerScreen<SharpeningMenu> {
    private static final int W = 200, H = 162;
    private static final int WHEEL_X = 62, WHEEL_Y = 74, WHEEL_R = 38;
    private static final int GAUGE_X = 172, GAUGE_TOP = 24, GAUGE_H = 92, BAR_X = 14, BAR_W = 140;
    /** The blade's angle on the wheel goes from 0 to this many degrees. */
    private static final float MAX_ANGLE = 45F;
    private static final int TIME = 400;

    private float angle = 20F;
    private boolean pressing;
    private float edge, heat;
    private boolean overheated;
    private int ticks, flash;
    private float wheel;
    private boolean sent;

    public SharpeningScreen(SharpeningMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, W, H);
    }

    /** Previews and tests: a sharpening half done, pressing, at this distance from the band's middle. */
    public void preview(float edge, float heat, float offAngle) {
        this.edge = edge;
        this.heat = heat;
        this.ticks = 60;
        this.angle = bandCenter(0) + offAngle;
        this.pressing = true;
    }

    // ---- the band ----

    private float bandCenter(float partialTick) {
        float speed = 1F + 0.25F * (menu.difficulty() - 1);
        float t = (ticks + partialTick) * speed;
        return 22F + 11F * Mth.sin(t * 0.045F) + 5F * Mth.sin(t * 0.13F + 1F);
    }

    private float bandHalf() {
        return Math.max(3F, 8.5F - 1.1F * (menu.difficulty() - 1));
    }

    private int gaugeY(float degrees) {
        return GAUGE_TOP + Math.round(degrees / MAX_ANGLE * GAUGE_H);
    }

    // ---- input ----

    @Override
    public void mouseMoved(double x, double y) {
        angle = Mth.clamp((float) (y - topPos - GAUGE_TOP) / GAUGE_H * MAX_ANGLE, 0F, MAX_ANGLE);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        pressing = true;
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        pressing = false;
        return true;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (sent) return;
        ticks++;
        wheel += pressing ? 0.55F : 0.4F;
        if (flash > 0) flash--;
        if (pressing) {
            float off = Math.abs(angle - bandCenter(0));
            if (off <= bandHalf()) edge += 1.6F * (1 - 0.4F * off / bandHalf());
            else edge -= 0.6F;
            edge = Mth.clamp(edge, 0F, 100F);
            heat += 1.8F;
            if (ticks % 6 == 0) {
                minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.25F,
                        off <= bandHalf() ? 1.4F : 0.8F, false);
            }
            if (heat >= 100F) {
                overheated = true;
                heat = 70F;
                flash = 30;
                minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.4F, false);
            }
        } else {
            heat = Math.max(0F, heat - 2.5F);
        }
        if (edge >= 100F || ticks >= TIME) finish();
    }

    private void finish() {
        if (sent) return;
        sent = true;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, Math.round(edge) + (overheated ? SharpeningMenu.OVERHEATED : 0));
    }

    /** Esc keeps what was done (if anything was). */
    @Override
    public void onClose() {
        if (!sent && edge > 0) finish();
        super.onClose();
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + W, y + H, 0xFF5A4630);
        graphics.outline(x, y, W, H, 0xFF2E1F12);
        graphics.text(font, title, x + 8, y + 6, 0xFFFFE8C0, false);
        graphics.centeredText(font, Component.translatable("gui.metallurgia.sharpen.help"), x + W / 2, y + H - 12, 0xFFFFE8C0);

        // The wheel: a sandstone disc, darker rim, marks going round.
        int cx = x + WHEEL_X, cy = y + WHEEL_Y;
        for (int dy = -WHEEL_R; dy <= WHEEL_R; dy++) {
            int half = (int) Math.sqrt(WHEEL_R * WHEEL_R - dy * dy);
            graphics.fill(cx - half, cy + dy, cx + half, cy + dy + 1, 0xFF8C8270);
            int inner = (int) Math.sqrt(Math.max(0, (WHEEL_R - 3) * (WHEEL_R - 3) - dy * dy));
            if (inner > 0) graphics.fill(cx - inner, cy + dy, cx + inner, cy + dy + 1, 0xFFB4A88E);
        }
        float turn = (wheel + (pressing && !sent ? 0.55F : 0.4F) * partialTick);
        for (int k = 0; k < 8; k++) {
            double a = turn + k * Math.PI / 4;
            for (int r = 8; r < WHEEL_R - 4; r += 3) {
                int px = cx + (int) Math.round(Math.cos(a) * r), py = cy + (int) Math.round(Math.sin(a) * r);
                graphics.fill(px, py, px + 1, py + 1, 0xFF7A705E);
            }
        }
        graphics.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFF3A3028);

        // The blade, its tip on the wheel's right side, tilted by the chosen angle (an item icon points to the top right:
        // turned 135 degrees back it points left, at the wheel).
        if (!menu.blade().isEmpty()) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(cx + WHEEL_R + 26, cy + 2);
            graphics.pose().rotate((float) Math.toRadians(-135 + (angle - 22) * 1.5F));
            graphics.pose().scale(3F, 3F);
            graphics.pose().translate(-8, -8);
            graphics.item(menu.blade(), 0, 0);
            graphics.pose().popMatrix();
        }
        // Sparks where it touches.
        if (pressing && !sent) {
            boolean good = Math.abs(angle - bandCenter(partialTick)) <= bandHalf();
            for (int s = 0; s < 6; s++) {
                int sx = cx + WHEEL_R - 4 - (int) ((ticks * 7 + s * 13) % 18), sy = cy + 2 + (int) ((ticks * 5 + s * 11) % 14);
                graphics.fill(sx, sy, sx + 2, sy + 1, good ? 0xFFFFE070 : 0xFFFF7040);
            }
        }

        // The angle gauge: the green band wanders; the white line is the blade.
        int gx = x + GAUGE_X;
        graphics.fill(gx, y + GAUGE_TOP, gx + 12, y + GAUGE_TOP + GAUGE_H, 0xFF7A2A2A);
        float center = bandCenter(partialTick);
        graphics.fill(gx, y + gaugeY(center - bandHalf()), gx + 12, y + gaugeY(center + bandHalf()), 0xFF3A8A3A);
        int line = y + gaugeY(angle);
        graphics.fill(gx - 3, line, gx + 15, line + 2, 0xFFFFFFFF);
        graphics.centeredText(font, Component.translatable("gui.metallurgia.sharpen.angle"), gx + 6, y + GAUGE_TOP - 10, 0xFFE0D0B0);

        // Edge and heat.
        int ey = y + 120, hy = y + 134;
        graphics.fill(x + BAR_X, ey, x + BAR_X + BAR_W, ey + 6, 0xFF2A1A10);
        graphics.fill(x + BAR_X, ey, x + BAR_X + Math.round(BAR_W * edge / 100F), ey + 6, 0xFFE0E8F0);
        graphics.text(font, Component.translatable("gui.metallurgia.sharpen.edge", Math.round(edge)), x + BAR_X + BAR_W + 4, ey - 1, 0xFFE0D0B0, false);
        graphics.fill(x + BAR_X, hy, x + BAR_X + BAR_W, hy + 6, 0xFF2A1A10);
        int heatColor = heat < 60 ? 0xFFE0B040 : heat < 85 ? 0xFFE07030 : 0xFFFF3020;
        graphics.fill(x + BAR_X, hy, x + BAR_X + Math.round(BAR_W * Math.min(100F, heat) / 100F), hy + 6, heatColor);
        graphics.text(font, Component.translatable("gui.metallurgia.sharpen.heat"), x + BAR_X + BAR_W + 4, hy - 1, 0xFFE0D0B0, false);
        int timeLeft = Math.max(0, (TIME - ticks) / 20);
        graphics.text(font, timeLeft + "s", x + 16 + font.width(title), y + 6, 0xFFE0D0B0, false);
        if (flash > 0 || overheated) {
            graphics.text(font, Component.translatable("gui.metallurgia.sharpen.overheated"), x + BAR_X, y + 108,
                    flash > 0 && flash % 6 < 3 ? 0xFFFFFFFF : 0xFFFF5040, false);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // Everything is drawn with the background.
    }
}
