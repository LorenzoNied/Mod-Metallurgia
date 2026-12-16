package com.metallurgia.client.screen;

import java.util.List;

import com.metallurgia.client.WorkFocus;
import com.metallurgia.client.WorkItems;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.station.MinigameTiming;
import com.metallurgia.forging.station.SharpeningMenu;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The sharpening minigame, played on the grindstone itself: the camera looks down at the wheel (WorkFocus) and the blade
 * lies across it. On the right a bar: the green band wanders up and down, and the mouse's height is where the blade
 * touches the stone - the blade slides along the wheel as the mouse moves, over its cutting part only (the whole blade
 * of a sword, just the head of an axe, hoe or scythe). Holding the button presses it on: in the green the edge grows,
 * out of it the edge is ground away. Pressing heats the steel: let go before the heat bar fills, or the piece loses its
 * temper. It ends with a full edge, when time runs out, or on Esc or Shift (keeping what was done).
 */
public class SharpeningScreen extends AbstractContainerScreen<SharpeningMenu> {
    private static final int TIME = 400, GAUGE_W = 12;

    /** Where the mouse is on the bar: 0 = bottom, 1 = top (towards the tip). */
    private float position = 0.5F;
    private boolean pressing;
    private float edge, heat;
    private boolean overheated;
    private int ticks, flash;
    private boolean sent;
    private @Nullable BlockPos grindstone;
    private Vec3 contact = Vec3.ZERO;
    /** The cutting part of the blade, along its icon's diagonal (0 = bottom left, 1 = top right). */
    private float edgeFrom = 0.4F, edgeTo = 0.95F;

    public SharpeningScreen(SharpeningMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 200, 162);
    }

    @Override
    protected void init() {
        super.init();
        if (contact == Vec3.ZERO) {
            grindstone = findGrindstone();
            contact = grindstone == null ? minecraft.player.getEyePosition().add(minecraft.player.getLookAngle().scale(1.2))
                    : new Vec3(grindstone.getX() + 0.5, grindstone.getY() + 1.0, grindstone.getZ() + 0.5);
            WorkFocus.begin(contact, 0.85, Math.round(minecraft.player.getYRot() / 90F) * 90F, 50F, true);
        }
    }

    @Override
    public void removed() {
        WorkFocus.end();
        super.removed();
    }

    private @Nullable BlockPos findGrindstone() {
        if (minecraft.hitResult instanceof BlockHitResult hit && minecraft.level.getBlockState(hit.getBlockPos()).is(Blocks.GRINDSTONE)) {
            return hit.getBlockPos().immutable();
        }
        for (BlockPos pos : BlockPos.betweenClosed(minecraft.player.blockPosition().offset(-4, -2, -4), minecraft.player.blockPosition().offset(4, 2, 4))) {
            if (minecraft.level.getBlockState(pos).is(Blocks.GRINDSTONE)) return pos.immutable();
        }
        return null;
    }

    /** Previews and tests: a sharpening half done, pressing, this far (in degrees of the old gauge) from the band's middle. */
    public void preview(float edge, float heat, float offAngle) {
        this.edge = edge;
        this.heat = heat;
        this.ticks = 60;
        this.position = com.metallurgia.platform.Clamp.clamp(bandCenter(0) + offAngle / 45F, 0F, 1F);
        this.pressing = true;
    }

    // ---- the blade ----

    /** Long blades are sharp along most of their length; axes, hoes, scythes and polearms only at the head. */
    private void cuttingPart(ItemStack blade) {
        if (blade.getItem() instanceof ForgedItem forged) {
            switch (forged.kind()) {
                case LONGSWORD, KATANA, RAPIER, GREATSWORD, DAGGER, STILETTO, DOUBLE_BLADE -> { edgeFrom = 0.42F; edgeTo = 0.95F; }
                case CLEAVER -> { edgeFrom = 0.5F; edgeTo = 0.92F; }
                default -> { edgeFrom = 0.74F; edgeTo = 0.95F; }
            }
            return;
        }
        var shape = blade.get(ModDataComponents.MOLD_SHAPE.get());
        boolean longBlade = shape != null && shape.identifier().getPath().endsWith("_blade");
        edgeFrom = longBlade ? 0.15F : 0.3F;
        edgeTo = longBlade ? 0.9F : 0.8F;
    }

    /** Where on the blade it touches the stone now. */
    private float touch() {
        return Mth.lerp(position, edgeFrom, edgeTo);
    }

    // ---- the band ----

    private float bandCenter(float partialTick) {
        // A skilled sharpener: the band wanders slower (level 50: about half as fast).
        float speed = (1F + 0.25F * (menu.difficulty() - 1)) * (1F - 0.01F * (menu.skill() - 1));
        float t = (ticks + partialTick) * speed;
        return com.metallurgia.platform.Clamp.clamp(0.5F + 0.24F * Mth.sin(t * 0.045F) + 0.11F * Mth.sin(t * 0.13F + 1F), 0.05F, 0.95F);
    }

    private float bandHalf() {
        // ...and is wider (level 50: about twice as wide).
        return Math.min(0.4F, Math.max(0.07F, 0.19F - 0.025F * (menu.difficulty() - 1)) * (1F + 0.02F * (menu.skill() - 1)));
    }

    private int gaugeTop() {
        return height / 4;
    }

    private int gaugeHeight() {
        return height / 2;
    }

    private int gaugeX() {
        return width - 40;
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
        if (ticks == 0) cuttingPart(menu.blade());
        ticks++;
        if (flash > 0) flash--;
        if (pressing && WorkFocus.zoomedIn()) {
            float off = Math.abs(position - bandCenter(0));
            boolean good = off <= bandHalf();
            if (good) edge += MinigameTiming.SHARPEN_EDGE_PER_TICK * (1 - 0.4F * off / bandHalf());
            else edge -= 0.6F;
            edge = com.metallurgia.platform.Clamp.clamp(edge, 0F, 100F);
            heat += 1.8F;
            // Sparks where the blade meets the stone.
            var random = minecraft.level.getRandom();
            minecraft.level.addParticle(good ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.SMOKE, contact.x + (random.nextDouble() - 0.5) * 0.15,
                    contact.y + 0.02, contact.z + (random.nextDouble() - 0.5) * 0.15, (random.nextDouble() - 0.5) * 0.2, 0.08, (random.nextDouble() - 0.5) * 0.2);
            if (ticks % 6 == 0) {
                minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.25F, good ? 1.4F : 0.8F, false);
            }
            if (ticks % 8 == 0) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SharpeningMenu.GRIND); // the arm moves, for everyone to see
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

    /** Esc (or Shift) keeps what was done (if anything was). */
    @Override
    public void onClose() {
        if (!sent && edge > 0) finish();
        super.onClose();
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTick = graphics.partialTicks();
        // The blade lies across the wheel, the point it touches right on the stone.
        // The real blade, 3D, lying on the wheel: its middle placed so that the touching point of its edge is on the stone.
        if (!menu.blade().isEmpty()) {
            Direction upDir = Direction.fromYRot(WorkFocus.yaw());
            Vec3 up = Vec3.atLowerCornerOf(upDir.getUnitVec3i()), right = Vec3.atLowerCornerOf(upDir.getClockWise().getUnitVec3i());
            float size = 0.95F;
            // Pressing, the blade rubs back and forth a little.
            float rub = pressing && !sent ? 0.012F * Mth.sin((ticks + partialTick) * 1.7F) : 0F;
            double along = (touch() + rub - 0.5) * size;
            Vec3 middle = contact.add(0, 0.03, 0).subtract(right.add(up).scale(along));
            WorkItems.set(List.of(new WorkItems.Piece(menu.blade(), middle, size, up)));
        }

        graphics.centeredText(font, Component.translatable("gui.metallurgia.sharpen.help"), width / 2, 8, 0xFFFFE8C0);
        graphics.centeredText(font, Component.translatable("gui.metallurgia.leave"), width / 2, 20, 0xFFB0A890);

        // The bar on the right: the green band wanders; the white line is where the blade touches.
        int gx = gaugeX(), top = gaugeTop(), h = gaugeHeight();
        graphics.fill(gx - 1, top - 1, gx + GAUGE_W + 1, top + h + 1, 0xFF1A100A);
        graphics.fill(gx, top, gx + GAUGE_W, top + h, 0xFF7A2A2A);
        float center = bandCenter(partialTick), half = bandHalf();
        int bandTop = top + Math.round((1 - com.metallurgia.platform.Clamp.clamp(center + half, 0F, 1F)) * h), bandBottom = top + Math.round((1 - com.metallurgia.platform.Clamp.clamp(center - half, 0F, 1F)) * h);
        graphics.fill(gx, bandTop, gx + GAUGE_W, bandBottom, 0xFF3A8A3A);
        int line = top + Math.round((1 - position) * h);
        graphics.fill(gx - 4, line - 1, gx + GAUGE_W + 4, line + 1, 0xFFFFFFFF);
        graphics.centeredText(font, Component.translatable("gui.metallurgia.sharpen.tip"), gx + GAUGE_W / 2, top - 12, 0xFFE0D0B0);

        // Edge, heat and time, above the hotbar.
        int bw = 160, bx = (width - bw) / 2, ey = height - 62, hy = height - 48;
        graphics.fill(bx - 4, ey - 4, bx + bw + 60, hy + 10, 0xA0201C18);
        graphics.fill(bx, ey, bx + bw, ey + 6, 0xFF2A1A10);
        graphics.fill(bx, ey, bx + Math.round(bw * edge / 100F), ey + 6, 0xFFE0E8F0);
        graphics.text(font, Component.translatable("gui.metallurgia.sharpen.edge", Math.round(edge)), bx + bw + 4, ey - 1, 0xFFE0D0B0, false);
        graphics.fill(bx, hy, bx + bw, hy + 6, 0xFF2A1A10);
        int heatColor = heat < 60 ? 0xFFE0B040 : heat < 85 ? 0xFFE07030 : 0xFFFF3020;
        graphics.fill(bx, hy, bx + Math.round(bw * Math.min(100F, heat) / 100F), hy + 6, heatColor);
        graphics.text(font, Component.translatable("gui.metallurgia.sharpen.heat"), bx + bw + 4, hy - 1, 0xFFE0D0B0, false);
        graphics.text(font, Math.max(0, (TIME - ticks) / 20) + "s", bx, ey - 13, 0xFFE0D0B0, false);
        if (flash > 0 || overheated) {
            graphics.centeredText(font, Component.translatable("gui.metallurgia.sharpen.overheated"), width / 2, 34,
                    flash > 0 && flash % 6 < 3 ? 0xFFFFFFFF : 0xFFFF5040);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {}
}
