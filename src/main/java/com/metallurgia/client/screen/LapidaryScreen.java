package com.metallurgia.client.screen;

import java.util.List;

import com.metallurgia.client.WorkFocus;
import com.metallurgia.client.WorkItems;
import com.metallurgia.forging.station.MinigameTiming;
import com.metallurgia.gem.LapidaryMenu;
import com.metallurgia.gem.LapidaryTableBlockEntity;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The cutting minigame, played on the Lapidary Table itself: the camera looks down at the table (WorkFocus) and the
 * stone (or crystal) lies on it. On the right a bar: the green band wanders, the mouse's height moves the stone across
 * the table. Holding the button scrapes it: in the green the cut advances, out of it the stone chips and loses life
 * (the bar at the bottom; a skilled lapidary loses less). At 0 life the stone breaks (half the rough stones come back).
 * When the cut is done the view closes by itself and the piece drops on the table. Esc or Shift leaves without cutting.
 */
public class LapidaryScreen extends AbstractContainerScreen<LapidaryMenu> {
    private static final int GAUGE_W = 12, OFF_TICKS_PER_CHIP = 10;

    private float position = 0.5F;
    private boolean pressing, sent;
    private float progress, life = 100F;
    private int ticks, pressedTicks, goodTicks, offTicks, flash;
    private Vec3 top = Vec3.ZERO;

    public LapidaryScreen(LapidaryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 200, 162);
    }

    @Override
    protected void init() {
        super.init();
        if (top == Vec3.ZERO) {
            BlockPos table = findTable();
            top = table == null ? minecraft.player.position().add(minecraft.player.getLookAngle().scale(1.2))
                    : new Vec3(table.getX() + 0.5, table.getY() + 14.0 / 16.0, table.getZ() + 0.5); // the table top is 14 pixels high
            WorkFocus.begin(top, 0.85, Math.round(minecraft.player.getYRot() / 90F) * 90F, 50F, true);
        }
    }

    @Override
    public void removed() {
        WorkFocus.end();
        super.removed();
    }

    private @Nullable BlockPos findTable() {
        if (minecraft.hitResult instanceof BlockHitResult hit && minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof LapidaryTableBlockEntity) {
            return hit.getBlockPos().immutable();
        }
        for (BlockPos pos : BlockPos.betweenClosed(minecraft.player.blockPosition().offset(-4, -2, -4), minecraft.player.blockPosition().offset(4, 2, 4))) {
            if (minecraft.level.getBlockEntity(pos) instanceof LapidaryTableBlockEntity found && found.gem() != null) return pos.immutable();
        }
        return null;
    }

    // ---- the band (like the grindstone's) ----

    private float bandCenter(float partialTick) {
        float speed = 1F + 0.25F * (menu.difficulty() - 1);
        float t = (ticks + partialTick) * speed;
        return com.metallurgia.platform.Clamp.clamp(0.5F + 0.26F * Mth.sin(t * 0.05F + 2F) + 0.1F * Mth.sin(t * 0.15F), 0.05F, 0.95F);
    }

    private float bandHalf() {
        return Math.max(0.07F, 0.18F - 0.025F * (menu.difficulty() - 1));
    }

    /** Life lost on each chip: 10%, less for a skilled lapidary (level 50: about half). */
    private float chipLoss() {
        return 10F * (1F - 0.01F * (menu.skill() - 1));
    }

    private int gaugeTop() {
        return height / 4;
    }

    private int gaugeHeight() {
        return height / 2;
    }

    // ---- input ----

    @Override
    public void mouseMoved(double x, double y) {
        position = com.metallurgia.platform.Clamp.clamp(1F - (float) (y - gaugeTop()) / gaugeHeight(), 0F, 1F);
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
        if (sent) return;
        ticks++;
        if (flash > 0) flash--;
        if (!pressing || !WorkFocus.zoomedIn()) return;
        pressedTicks++;
        float off = Math.abs(position - bandCenter(0));
        boolean good = off <= bandHalf();
        var random = minecraft.level.getRandom();
        Vec3 at = stoneAt(0);
        if (good) {
            goodTicks++;
            progress = Math.min(100F, progress + MinigameTiming.CUT_PER_TICK * (1 - 0.4F * off / bandHalf()));
        } else if (++offTicks >= OFF_TICKS_PER_CHIP) {
            // Out of the green: the stone chips.
            offTicks = 0;
            life = Math.max(0F, life - chipLoss());
            flash = 12;
            minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.STONE.hitSound().get().value(), SoundSource.BLOCKS, 0.6F, 0.8F, false);
        }
        if (!menu.stone().isEmpty() && ticks % 2 == 0) {
            minecraft.level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, menu.stone().getItem()), at.x, at.y + 0.05, at.z,
                    (random.nextDouble() - 0.5) * 0.1, 0.06, (random.nextDouble() - 0.5) * 0.1);
        }
        if (ticks % 6 == 0) {
            minecraft.level.playLocalSound(minecraft.player.blockPosition(), good ? SoundEvents.AMETHYST_BLOCK.hitSound().get().value() : SoundEvents.GRINDSTONE_USE,
                    SoundSource.BLOCKS, 0.3F, good ? 1.5F : 0.9F, false);
        }
        if (ticks % 8 == 0) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, LapidaryMenu.CHIP);
        if (life <= 0F) {
            sent = true;
            minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.AMETHYST_CLUSTER.breakSound().get().value(), SoundSource.BLOCKS, 1F, 0.6F, false);
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, LapidaryMenu.BROKE);
        } else if (progress >= 100F) {
            sent = true;
            int precision = Math.round(100F * goodTicks / Math.max(1, pressedTicks));
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, Math.round(life) * 101 + com.metallurgia.platform.Clamp.clamp(precision, 0, 100));
        }
    }

    /** Where the stone is: moved across the table by the bar, rubbing back and forth while scraped. */
    private Vec3 stoneAt(float partialTick) {
        Direction upDir = Direction.fromYRot(WorkFocus.yaw());
        Vec3 right = Vec3.atLowerCornerOf(upDir.getClockWise().getUnitVec3i());
        float rub = pressing && !sent ? 0.02F * Mth.sin((ticks + partialTick) * 1.9F) : 0F;
        return top.add(right.scale((position - 0.5F) * 0.55F + rub)).add(0, 0.02, 0);
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTick = graphics.partialTicks();
        if (!menu.stone().isEmpty()) {
            Direction upDir = Direction.fromYRot(WorkFocus.yaw());
            WorkItems.set(List.of(new WorkItems.Piece(menu.stone(), stoneAt(partialTick), 0.4F, Vec3.atLowerCornerOf(upDir.getUnitVec3i()))));
        }
        graphics.centeredText(font, Component.translatable("gui.metallurgia.lapidary.help"), width / 2, 8, 0xFFFFE8C0);
        graphics.centeredText(font, Component.translatable("gui.metallurgia.leave"), width / 2, 20, 0xFFB0A890);

        // The bar on the right: the green band wanders; the white line is the stone.
        int gx = width - 40, gtop = gaugeTop(), h = gaugeHeight();
        graphics.fill(gx - 1, gtop - 1, gx + GAUGE_W + 1, gtop + h + 1, 0xFF1A100A);
        graphics.fill(gx, gtop, gx + GAUGE_W, gtop + h, 0xFF7A2A2A);
        float center = bandCenter(partialTick), half = bandHalf();
        graphics.fill(gx, gtop + Math.round((1 - com.metallurgia.platform.Clamp.clamp(center + half, 0F, 1F)) * h), gx + GAUGE_W, gtop + Math.round((1 - com.metallurgia.platform.Clamp.clamp(center - half, 0F, 1F)) * h), 0xFF3A8A3A);
        int line = gtop + Math.round((1 - position) * h);
        graphics.fill(gx - 4, line - 1, gx + GAUGE_W + 4, line + 1, 0xFFFFFFFF);

        // The cut so far and the stone's life, above the hotbar.
        int bw = 160, bx = (width - bw) / 2, py = height - 62, ly = height - 48;
        graphics.fill(bx - 4, py - 4, bx + bw + 80, ly + 10, 0xA0201C18);
        graphics.fill(bx, py, bx + bw, py + 6, 0xFF2A1A10);
        graphics.fill(bx, py, bx + Math.round(bw * progress / 100F), py + 6, 0xFFB0E0FF);
        graphics.text(font, Component.translatable("gui.metallurgia.lapidary.progress", Math.round(progress)), bx + bw + 4, py - 1, 0xFFE0D0B0, false);
        graphics.fill(bx, ly, bx + bw, ly + 6, 0xFF2A1A10);
        int lifeColor = life > 60 ? 0xFF50D050 : life > 30 ? 0xFFE0B040 : 0xFFE04040;
        graphics.fill(bx, ly, bx + Math.round(bw * life / 100F), ly + 6, flash > 0 && flash % 4 < 2 ? 0xFFFFFFFF : lifeColor);
        graphics.text(font, Component.translatable("gui.metallurgia.lapidary.life", Math.round(life)), bx + bw + 4, ly - 1, 0xFFE0D0B0, false);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {}
}
