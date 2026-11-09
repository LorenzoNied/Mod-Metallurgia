package com.metallurgia.client;

import com.metallurgia.forging.ForgingMenu;
import com.metallurgia.forging.Quality;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The hammering minigame: a marker sweeps left and right over a bar. Clicking (or pressing
 * space) while it is inside the yellow strip is a perfect strike, inside the green zone a good
 * strike, anywhere else a miss. Harder metals sweep faster and have a smaller zone; better
 * hammers widen the zone. Below the work temperature the piece must go back to the furnace.
 */
public class ForgingScreen extends AbstractContainerScreen<ForgingMenu> {
    private static final int BAR_X = 13, BAR_Y = 40, BAR_W = 150, BAR_H = 14;
    private int cooldown;
    private String lastResult = "";
    private int lastColor = 0xFFFFFFFF;

    public ForgingScreen(ForgingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 146);
    }

    // ---- minigame values (all derived from synced numbers, so the server sees the same rules) ----

    private int difficulty() {
        return Math.max(1, Math.min(5, menu.get(ForgingMenu.DATA_DIFFICULTY)));
    }

    /** Width of the good zone, as a fraction of the bar. */
    private float goodWidth() {
        float base = Math.max(0.12F, 0.36F - 0.05F * (difficulty() - 1));
        float skill = com.metallurgia.forging.SmithSkill.anvilZone(menu.get(ForgingMenu.DATA_SKILL_LEVEL)); // a skilled smith hits more easily
        return Math.min(0.8F, base * (1 + menu.get(ForgingMenu.DATA_HAMMER_BONUS) / 1000F) * skill);
    }

    private float perfectWidth() {
        return goodWidth() * 0.3F;
    }

    /** Marker position 0..1, bouncing back and forth; faster for harder metals. */
    private float marker(float partialTick) {
        int hammerSpeed = menu.get(ForgingMenu.DATA_HAMMER_SPEED);
        float speed = (0.6F + 0.2F * (difficulty() - 1)) * (hammerSpeed > 0 ? hammerSpeed / 1000F : 1F) // sweeps per second; better hammers slow it
                * com.metallurgia.forging.SmithSkill.anvilSpeed(menu.get(ForgingMenu.DATA_SKILL_LEVEL)); // and so does skill, from level 25
        float t = (minecraft.level.getGameTime() + partialTick) / 20F * speed;
        float frac = t - (float) Math.floor(t);
        return frac < 0.5F ? frac * 2 : 2 - frac * 2;
    }

    /** A finished forged item to repair: the bars show durability and nuggets instead of purity and heat. */
    private boolean repair() {
        return menu.get(ForgingMenu.DATA_HAS_PIECE) == 2;
    }

    private boolean hot() {
        if (repair()) return menu.get(ForgingMenu.DATA_PURITY) < 100 && menu.get(ForgingMenu.DATA_TEMPERATURE) > 0;
        return menu.get(ForgingMenu.DATA_HAS_PIECE) == 1 && menu.get(ForgingMenu.DATA_TEMPERATURE) >= menu.get(ForgingMenu.DATA_WORK_TEMPERATURE);
    }

    // ---- input ----

    private void strike() {
        if (cooldown > 0 || !hot()) return;
        cooldown = 5;
        float m = marker(0);
        float distance = Math.abs(m - 0.5F);
        int quality = distance <= perfectWidth() / 2 ? 2 : distance <= goodWidth() / 2 ? 1 : 0;
        lastResult = Component.translatable("gui.metallurgia.forging.result." + quality).getString();
        lastColor = quality == 2 ? 0xFFFFE040 : quality == 1 ? 0xFF60E060 : 0xFFE05050;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, quality);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        strike();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_SPACE) {
            strike();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (cooldown > 0) cooldown--;
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF3A3530);
        graphics.outline(x, y, imageWidth, imageHeight, 0xFF6A6058);

        // The bar: red = miss, green = good zone, yellow = perfect strip, white line = marker.
        int bx = x + BAR_X, by = y + BAR_Y;
        graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF7A2A2A);
        int goodHalf = Math.round(BAR_W * goodWidth() / 2), perfectHalf = Math.max(1, Math.round(BAR_W * perfectWidth() / 2));
        int center = bx + BAR_W / 2;
        graphics.fill(center - goodHalf, by, center + goodHalf, by + BAR_H, 0xFF3A8A3A);
        graphics.fill(center - perfectHalf, by, center + perfectHalf, by + BAR_H, 0xFFE0C040);
        if (hot()) {
            int mx = bx + Math.round(marker(partialTick) * (BAR_W - 2));
            graphics.fill(mx, by - 3, mx + 2, by + BAR_H + 3, 0xFFFFFFFF);
        }

        if (repair()) {
            int durability = menu.get(ForgingMenu.DATA_PURITY), nuggets = menu.get(ForgingMenu.DATA_TEMPERATURE);
            graphics.fill(bx, y + 70, bx + BAR_W, y + 76, 0xFF222222);
            graphics.fill(bx, y + 70, bx + BAR_W * durability / 100, y + 76, 0xFF50D050);
            graphics.text(font, Component.translatable("gui.metallurgia.forging.durability", durability), bx, y + 60, 0xFFFFFFFF, false);
            graphics.text(font, nuggets > 0 ? Component.translatable("gui.metallurgia.forging.nuggets", nuggets)
                    : Component.translatable("gui.metallurgia.forging.no_nuggets").withStyle(ChatFormatting.RED), bx, y + 82, 0xFFFFFFFF, false);
            graphics.text(font, Component.translatable("gui.metallurgia.forging.repair_help"), bx, y + 18, 0xFFC0B8B0, false);
            drawSkill(graphics, bx, y + 104);
            if (!lastResult.isEmpty()) graphics.text(font, lastResult, bx + BAR_W - font.width(lastResult), y + 28, lastColor, false);
            return;
        }

        // Purity bar and quality name.
        int purity = menu.get(ForgingMenu.DATA_PURITY);
        graphics.fill(bx, y + 70, bx + BAR_W, y + 76, 0xFF222222);
        graphics.fill(bx, y + 70, bx + BAR_W * purity / 100, y + 76, 0xFFB080FF);
        graphics.text(font, Component.translatable("gui.metallurgia.forging.purity", purity).append(" - ").append(Quality.of(purity).displayName()),
                bx, y + 60, 0xFFFFFFFF, false);

        // Temperature against the working temperature.
        int temp = menu.get(ForgingMenu.DATA_TEMPERATURE), work = menu.get(ForgingMenu.DATA_WORK_TEMPERATURE);
        int melt = Math.max(1, menu.get(ForgingMenu.DATA_MELTING_POINT));
        graphics.fill(bx, y + 92, bx + BAR_W, y + 98, 0xFF222222);
        graphics.fill(bx, y + 92, bx + Math.min(BAR_W, BAR_W * temp / melt), y + 98, hot() ? 0xFFFF7020 : 0xFF606060);
        int workX = bx + BAR_W * work / melt;
        graphics.fill(workX, y + 90, workX + 1, y + 100, 0xFFFFFFFF);
        Component tempText = hot()
                ? Component.translatable("gui.metallurgia.forging.temperature", temp)
                : Component.translatable("gui.metallurgia.forging.too_cold").withStyle(ChatFormatting.RED);
        graphics.text(font, tempText, bx, y + 82, 0xFFFFFFFF, false);

        graphics.text(font, Component.translatable("gui.metallurgia.forging.help"), bx, y + 18, 0xFFC0B8B0, false);
        drawWork(graphics, bx, y + 104);
        drawSkill(graphics, bx, y + 128);
        if (!lastResult.isEmpty()) graphics.text(font, lastResult, bx + BAR_W - font.width(lastResult), y + 28, lastColor, false);
        int streak = menu.get(ForgingMenu.DATA_STREAK);
        if (streak >= 2) {
            graphics.text(font, Component.translatable("gui.metallurgia.forging.streak", streak), bx, y + 28, 0xFFFFE040, false);
        }
    }

    /** Impurities still in the piece (they go as good strikes land) and its cracks (misses; the last one breaks it). */
    private void drawWork(GuiGraphicsExtractor graphics, int x, int y) {
        int work = menu.get(ForgingMenu.DATA_WORK), needed = Math.max(1, menu.get(ForgingMenu.DATA_WORK_NEEDED));
        boolean forged = menu.get(ForgingMenu.DATA_FORGED) == 1;
        int left = forged ? 0 : Math.max(0, needed - work);
        graphics.text(font, forged ? Component.translatable("gui.metallurgia.forging.forged").withStyle(ChatFormatting.GOLD)
                : Component.translatable("gui.metallurgia.forging.impurities", left), x, y, 0xFFFFFFFF, false);
        graphics.fill(x, y + 10, x + BAR_W, y + 16, 0xFF222222);
        graphics.fill(x, y + 10, x + BAR_W * left / needed, y + 16, 0xFF8A6A40);
        // One mark per crack the piece can take: red = cracked.
        int cracks = menu.get(ForgingMenu.DATA_CRACKS);
        for (int i = 0; i < com.metallurgia.forging.ForgingAnvilBlockEntity.MAX_CRACKS; i++) {
            int cx = x + BAR_W - 8 - i * 10;
            graphics.fill(cx, y, cx + 7, y + 7, i < cracks ? 0xFFE04040 : 0xFF555555);
        }
    }

    /** The smith's level and a thin bar towards the next one. */
    private void drawSkill(GuiGraphicsExtractor graphics, int x, int y) {
        int skill = menu.get(ForgingMenu.DATA_SKILL_LEVEL), progress = menu.get(ForgingMenu.DATA_SKILL_PROGRESS);
        if (skill <= 0) return;
        graphics.text(font, Component.translatable("gui.metallurgia.forging.skill", skill), x, y, 0xFFFFD060, false);
        graphics.fill(x, y + 10, x + BAR_W, y + 12, 0xFF222222);
        graphics.fill(x, y + 10, x + BAR_W * progress / 1000, y + 12, 0xFFFFD060);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, titleLabelX, titleLabelY, 0xFFFFFFFF, false);
    }
}
