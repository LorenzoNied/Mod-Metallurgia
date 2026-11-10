package com.metallurgia.client;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.forging.ForgingAnvilBlockEntity;
import com.metallurgia.forging.ForgingMenu;
import com.metallurgia.forging.Quality;
import com.metallurgia.forging.SmithSkill;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * The hammering minigame, played on the anvil itself: the camera zooms down on the piece (AnvilFocus)
 * and circles appear on the metal, one at a time, at random spots. Each circle closes towards a ring;
 * clicking it right on the ring is a perfect strike, close to it a good one, anywhere else (too early,
 * too late, or outside the circle) a miss. Harder metals close faster and leave less pause between
 * circles; the smith's level and the hammer slow the circle, thicken the ring and lengthen the pause.
 * A piece that is too cold shows a warning and waits; Esc or Shift leaves.
 */
public class ForgingScreen extends AbstractContainerScreen<ForgingMenu> {
    /** Radius of the ring, in GUI pixels; the circle starts START times bigger. */
    private static final float RING = 12F, START = 3.2F;
    private static final int PANEL_W = 250, PANEL_H = 40;
    private final RandomSource random = RandomSource.create();
    private final List<Vec3> spots = new ArrayList<>();
    private @Nullable BlockPos anvil;
    private @Nullable Vec3 spot;
    private long spotSince, nextAt;
    private String lastResult = "";
    private int lastColor = 0xFFFFFFFF;
    private long resultSince;
    private float resultX, resultY;

    public ForgingScreen(ForgingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 146);
    }

    @Override
    protected void init() {
        super.init();
        if (anvil == null) {
            anvil = findAnvil();
            if (anvil != null) AnvilFocus.begin(anvil, minecraft.player.getYRot());
            nextAt = Util.getMillis() + 700; // the zoom, then a short breath
        }
    }

    @Override
    public void removed() {
        AnvilFocus.end();
        super.removed();
    }

    /** The anvil the smith clicked (or, failing that, the nearest one with a piece). */
    private @Nullable BlockPos findAnvil() {
        if (minecraft.hitResult instanceof BlockHitResult hit && minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof ForgingAnvilBlockEntity) {
            return hit.getBlockPos().immutable();
        }
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(minecraft.player.blockPosition().offset(-5, -3, -5), minecraft.player.blockPosition().offset(5, 3, 5))) {
            if (minecraft.level.getBlockEntity(pos) instanceof ForgingAnvilBlockEntity found && !found.piece().isEmpty()) {
                double distance = pos.distToCenterSqr(minecraft.player.position());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = pos.immutable();
                }
            }
        }
        return best;
    }

    // ---- minigame values (all derived from synced numbers, so the server sees the same rules) ----

    private int difficulty() {
        return Math.max(1, Math.min(5, menu.get(ForgingMenu.DATA_DIFFICULTY)));
    }

    private int skill() {
        return Math.max(1, menu.get(ForgingMenu.DATA_SKILL_LEVEL));
    }

    /** Half-width of the "good" band around the ring, as a fraction of the ring's radius. */
    private float goodBand() {
        float base = Math.max(0.12F, 0.36F - 0.05F * (difficulty() - 1));
        float width = Math.min(0.8F, base * (1 + menu.get(ForgingMenu.DATA_HAMMER_BONUS) / 1000F) * SmithSkill.anvilZone(skill()));
        return width * 0.8F;
    }

    /** Half-width of the ring itself: right on it is a perfect strike. */
    private float perfectBand() {
        return goodBand() * 0.3F;
    }

    /** Seconds a circle takes to close completely; harder metals close faster, a better hammer and skill slower. */
    private float closeSeconds() {
        int hammerSpeed = menu.get(ForgingMenu.DATA_HAMMER_SPEED);
        float speed = (1F + 0.33F * (difficulty() - 1)) * (hammerSpeed > 0 ? hammerSpeed / 1000F : 1F) * SmithSkill.anvilSpeed(skill());
        return 1.6F / Math.max(0.1F, speed);
    }

    /** Pause before the next circle: longer for a skilled smith, shorter for a hard metal. */
    private long pauseMillis() {
        return Math.round(600F * (1F + 0.02F * (skill() - 1)) / (1F + 0.25F * (difficulty() - 1)));
    }

    /** Radius of the closing circle now, in GUI pixels. */
    private float radius(long now) {
        float t = (now - spotSince) / 1000F / closeSeconds();
        return RING * START * (1F - t);
    }

    /** A finished forged item to repair: the panel shows durability and nuggets instead of purity and heat. */
    private boolean repair() {
        return menu.get(ForgingMenu.DATA_HAS_PIECE) == 2;
    }

    private boolean hot() {
        if (repair()) return menu.get(ForgingMenu.DATA_PURITY) < 100 && menu.get(ForgingMenu.DATA_TEMPERATURE) > 0;
        return menu.get(ForgingMenu.DATA_HAS_PIECE) == 1 && menu.get(ForgingMenu.DATA_TEMPERATURE) >= menu.get(ForgingMenu.DATA_WORK_TEMPERATURE);
    }

    // ---- circles ----

    /** Points on the metal of the piece (its opaque pixels, the inner ones first), as the anvil renderer lays it down. */
    private void collectSpots() {
        spots.clear();
        if (anvil == null || !(minecraft.level.getBlockEntity(anvil) instanceof ForgingAnvilBlockEntity found) || found.piece().isEmpty()) return;
        ItemStack piece = found.piece();
        ItemStackRenderState state = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(state, piece, ItemDisplayContext.FIXED, minecraft.level, null, 0);
        var material = state.pickParticleMaterial(random);
        List<Vec3> edge = new ArrayList<>();
        if (material != null) {
            var contents = material.sprite().contents();
            int w = contents.width(), h = contents.height();
            for (int px = 0; px < w; px++) {
                for (int py = 0; py < h; py++) {
                    if (contents.isTransparent(0, px, py)) continue;
                    boolean inner = px > 0 && py > 0 && px < w - 1 && py < h - 1
                            && !contents.isTransparent(0, px - 1, py) && !contents.isTransparent(0, px + 1, py)
                            && !contents.isTransparent(0, px, py - 1) && !contents.isTransparent(0, px, py + 1);
                    // The piece lies flat, scaled 0.6, turned like an item frame item (see ForgingAnvilRenderer).
                    double u = (px + 0.5) / w, v = 1 - (py + 0.5) / h;
                    Vec3 at = new Vec3(anvil.getX() + 0.5 + 0.6 * (0.5 - u), anvil.getY() + AnvilFocus.PIECE_Y, anvil.getZ() + 0.5 + 0.6 * (v - 0.5));
                    (inner ? spots : edge).add(at);
                }
            }
        }
        if (spots.isEmpty()) spots.addAll(edge);
        if (spots.isEmpty()) spots.add(new Vec3(anvil.getX() + 0.5, anvil.getY() + AnvilFocus.PIECE_Y, anvil.getZ() + 0.5));
    }

    private void newCircle(long now, @Nullable Vec3 previous) {
        collectSpots();
        Vec3 chosen = spots.get(random.nextInt(spots.size()));
        for (int tries = 0; tries < 6 && previous != null && spots.size() > 1 && chosen.distanceToSqr(previous) < 0.01; tries++) {
            chosen = spots.get(random.nextInt(spots.size()));
        }
        spot = chosen;
        spotSince = now;
    }

    /** Screen position (GUI pixels, then -1..1 each way) of a point in the world, as the camera sees it; null if behind it. */
    private float @Nullable [] project(Vec3 point) {
        Camera camera = minecraft.gameRenderer.mainCamera();
        Vec3 d = point.subtract(camera.position());
        Vector3fc forward = camera.forwardVector(), up = camera.upVector(), left = camera.leftVector();
        double depth = d.x * forward.x() + d.y * forward.y() + d.z * forward.z();
        if (depth < 0.05) return null;
        double x = -(d.x * left.x() + d.y * left.y() + d.z * left.z());
        double y = d.x * up.x() + d.y * up.y() + d.z * up.z();
        double tan = Math.tan(Math.toRadians(camera.getFov() / 2.0));
        var window = minecraft.getWindow();
        double aspect = window.getHeight() == 0 ? 1 : (double) window.getWidth() / window.getHeight();
        double ndcX = x / (depth * tan * aspect), ndcY = y / (depth * tan);
        return new float[]{(float) ((ndcX + 1) / 2 * width), (float) ((1 - ndcY) / 2 * height), (float) ndcX, (float) ndcY};
    }

    /** Which 1/32 of the block the strike landed on (0 = unknown), for the sparks the server shows. */
    private int cell(Vec3 at) {
        if (anvil == null) return 0;
        int gx = Mth.clamp((int) Math.floor((at.x - anvil.getX()) * 32), 0, 31), gz = Mth.clamp((int) Math.floor((at.z - anvil.getZ()) * 32), 0, 31);
        return 1 + gx + 32 * gz;
    }

    // ---- input ----

    private void strike(double mouseX, double mouseY) {
        long now = Util.getMillis();
        if (spot == null || !hot()) return;
        float[] screen = project(spot);
        float r = radius(now);
        int quality;
        if (screen == null || Math.hypot(mouseX - screen[0], mouseY - screen[1]) > Math.max(r, RING) * 1.15F + 3) {
            quality = 0; // outside the circle
        } else {
            float off = Math.abs(r - RING) / RING;
            quality = off <= perfectBand() ? 2 : off <= goodBand() ? 1 : 0;
        }
        send(quality, now, screen);
    }

    private void send(int quality, long now, float @Nullable [] screen) {
        lastResult = Component.translatable("gui.metallurgia.forging.result." + quality).getString();
        lastColor = quality == 2 ? 0xFFFFE040 : quality == 1 ? 0xFF60E060 : 0xFFE05050;
        resultSince = now;
        resultX = screen == null ? width / 2F : screen[0];
        resultY = screen == null ? height / 2F : screen[1];
        if (screen != null) AnvilFocus.strike(screen[2], screen[3]);
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, quality + 3 * (spot == null ? 0 : cell(spot)));
        lastSpot = spot;
        spot = null;
        nextAt = now + pauseMillis();
    }

    private @Nullable Vec3 lastSpot;

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        strike(event.x(), event.y());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (minecraft.options.keyShift.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        long now = Util.getMillis();
        if (!hot()) {
            spot = null;
            nextAt = Math.max(nextAt, now + 400);
            return;
        }
        if (spot == null && now >= nextAt && AnvilFocus.zoomedIn()) newCircle(now, lastSpot);
        // The circle closed past the ring without a click: a miss.
        if (spot != null && radius(now) < RING * (1 - goodBand())) send(0, now, project(spot));
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long now = Util.getMillis();
        // The circle on the piece: the ring (yellow = perfect, faint green = good) and the white circle closing on it.
        float[] screen = spot == null ? null : project(spot);
        if (screen != null) {
            float good = goodBand(), perfect = perfectBand();
            ring(graphics, screen[0], screen[1], RING * (1 + good), 1F, 0x8060E060);
            ring(graphics, screen[0], screen[1], RING * (1 - good), 1F, 0x8060E060);
            ring(graphics, screen[0], screen[1], RING, Math.max(1.5F, 2 * perfect * RING), 0xFFFFD040);
            ring(graphics, screen[0], screen[1], Math.max(1F, radius(now)), 2F, 0xFFFFFFFF);
        }
        if (!lastResult.isEmpty() && now - resultSince < 700) {
            int alpha = Math.max(16, 255 - (int) ((now - resultSince) * 255 / 700));
            graphics.centeredText(font, lastResult, Math.round(resultX), Math.round(resultY - RING * 2 - 10 - (now - resultSince) / 40F), (alpha << 24) | (lastColor & 0xFFFFFF));
        }

        Component help = Component.translatable(repair() ? "gui.metallurgia.forging.repair_help" : "gui.metallurgia.forging.help");
        graphics.centeredText(font, help, width / 2, 8, 0xFFE0D8C8);
        if (!hot()) {
            Component cold = repair() ? Component.translatable(menu.get(ForgingMenu.DATA_PURITY) >= 100 ? "metallurgia.anvil.not_damaged" : "gui.metallurgia.forging.no_nuggets")
                    : Component.translatable("gui.metallurgia.forging.too_cold");
            graphics.centeredText(font, cold.copy().withStyle(ChatFormatting.RED), width / 2, 22, 0xFFFF5050);
        }
        int streak = menu.get(ForgingMenu.DATA_STREAK);
        if (streak >= 2 && !repair()) graphics.centeredText(font, Component.translatable("gui.metallurgia.forging.streak", streak), width / 2, 34, 0xFFFFE040);
        drawPanel(graphics);
    }

    /** A circle outline made of small squares. */
    private static void ring(GuiGraphicsExtractor graphics, float cx, float cy, float r, float thickness, int color) {
        int size = Math.max(1, Math.round(thickness));
        int points = Math.max(24, Math.round(r * 1.6F));
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            int x = Math.round(cx + (float) Math.cos(a) * r - size / 2F), y = Math.round(cy + (float) Math.sin(a) * r - size / 2F);
            graphics.fill(x, y, x + size, y + size, color);
        }
    }

    /** The strip above the hotbar: purity, heat, impurities and cracks, the smith's level (durability and nuggets when repairing). */
    private void drawPanel(GuiGraphicsExtractor graphics) {
        int x = (width - PANEL_W) / 2, y = height - 26 - PANEL_H, half = (PANEL_W - 12) / 2;
        int lx = x + 4, rx = x + 8 + half;
        graphics.fill(x, y, x + PANEL_W, y + PANEL_H, 0xA0201C18);
        graphics.outline(x, y, PANEL_W, PANEL_H, 0xC06A6058);
        if (repair()) {
            int durability = menu.get(ForgingMenu.DATA_PURITY), nuggets = menu.get(ForgingMenu.DATA_TEMPERATURE);
            graphics.text(font, Component.translatable("gui.metallurgia.forging.durability", durability), lx, y + 3, 0xFFFFFFFF, false);
            bar(graphics, lx, y + 13, half, durability / 100F, 0xFF50D050);
            graphics.text(font, nuggets > 0 ? Component.translatable("gui.metallurgia.forging.nuggets", nuggets)
                    : Component.translatable("gui.metallurgia.forging.no_nuggets").withStyle(ChatFormatting.RED), rx, y + 3, 0xFFFFFFFF, false);
            drawSkill(graphics, lx, y + 21, PANEL_W - 8);
            return;
        }
        int purity = menu.get(ForgingMenu.DATA_PURITY);
        graphics.text(font, Component.translatable("gui.metallurgia.forging.purity", purity).append(" - ").append(Quality.of(purity).displayName()), lx, y + 3, 0xFFFFFFFF, false);
        bar(graphics, lx, y + 13, half, purity / 100F, 0xFFB080FF);

        int temp = menu.get(ForgingMenu.DATA_TEMPERATURE), work = menu.get(ForgingMenu.DATA_WORK_TEMPERATURE), melt = Math.max(1, menu.get(ForgingMenu.DATA_MELTING_POINT));
        graphics.text(font, Component.translatable("gui.metallurgia.forging.temperature", temp), rx, y + 3, hot() ? 0xFFFFFFFF : 0xFFFF6060, false);
        bar(graphics, rx, y + 13, half, (float) temp / melt, hot() ? 0xFFFF7020 : 0xFF606060);
        int workX = rx + half * work / melt;
        graphics.fill(workX, y + 11, workX + 1, y + 19, 0xFFFFFFFF);

        boolean forged = menu.get(ForgingMenu.DATA_FORGED) == 1;
        int needed = Math.max(1, menu.get(ForgingMenu.DATA_WORK_NEEDED));
        int left = forged ? 0 : Math.max(0, needed - menu.get(ForgingMenu.DATA_WORK));
        graphics.text(font, forged ? Component.translatable("gui.metallurgia.forging.forged").withStyle(ChatFormatting.GOLD)
                : Component.translatable("gui.metallurgia.forging.impurities", left), lx, y + 21, 0xFFFFFFFF, false);
        bar(graphics, lx, y + 31, half - 34, (float) left / needed, 0xFF8A6A40);
        int cracks = menu.get(ForgingMenu.DATA_CRACKS);
        for (int i = 0; i < ForgingAnvilBlockEntity.MAX_CRACKS; i++) {
            int cx = lx + half - 8 - i * 10;
            graphics.fill(cx, y + 29, cx + 7, y + 36, i < cracks ? 0xFFE04040 : 0xFF555555);
        }
        drawSkill(graphics, rx, y + 21, half);
    }

    private static void bar(GuiGraphicsExtractor graphics, int x, int y, int w, float fill, int color) {
        graphics.fill(x, y, x + w, y + 5, 0xFF222222);
        graphics.fill(x, y, x + Math.round(w * Mth.clamp(fill, 0F, 1F)), y + 5, color);
    }

    /** The smith's level and a thin bar towards the next one. */
    private void drawSkill(GuiGraphicsExtractor graphics, int x, int y, int w) {
        int skill = menu.get(ForgingMenu.DATA_SKILL_LEVEL), progress = menu.get(ForgingMenu.DATA_SKILL_PROGRESS);
        if (skill <= 0) return;
        graphics.text(font, Component.translatable("gui.metallurgia.forging.skill", skill), x, y, 0xFFFFD060, false);
        graphics.fill(x, y + 10, x + w, y + 12, 0xFF222222);
        graphics.fill(x, y + 10, x + w * progress / 1000, y + 12, 0xFFFFD060);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}
}
