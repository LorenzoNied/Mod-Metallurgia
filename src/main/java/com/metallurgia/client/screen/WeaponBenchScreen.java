package com.metallurgia.client.screen;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.client.WorkFocus;
import com.metallurgia.client.WorkItems;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.station.BenchStation;
import com.metallurgia.forging.station.MinigameTiming;
import com.metallurgia.forging.station.SmithingBenchBlockEntity;
import com.metallurgia.forging.station.WeaponBenchBlock;
import com.metallurgia.forging.station.WeaponBenchMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The assembly minigame of the Weapon and Tool Bench, the Armor Bench and the Archery Bench, played on the bench itself:
 * the camera zooms down on it (WorkFocus), the tools lying on top are put aside (SmithingBenchBlock.WORKING) and the
 * parts lie loose in a column at its left, clear of the hammer in hand and of the outlines.
 * 1. Fitting: click the right part, then its outline. Weapons and tools go grip → guard → blade (the main part last);
 *    armor and bows the main part first (the plates, the bow's body), then the rest (the string...). The wrong part
 *    costs fit; the closer to the middle of its outline, the better it sits.
 * 2. With every part in, the real item lies on the bench and circles close on it, like the anvil's: the pins of a weapon,
 *    the rivets (or rings) of an armor piece, the string's tension on a bow. Right on the ring is perfect.
 * The score (half fit, half circles) goes to the server, which makes the item: a good job adds purity, a sloppy one
 * leaves the parts loose.
 */
public class WeaponBenchScreen extends AbstractContainerScreen<WeaponBenchMenu> {
    private static final float RING = 11F, START = MinigameTiming.CIRCLE_START;
    /** On a one-block work area the item goes this far right, to leave the left side to the loose parts. */
    private static final double NARROW_SHIFT = 0.14;

    /** One part: its place loose on the bench and in the finished item (world points), and how well it was fitted. */
    private static final class Piece {
        final ItemStack stack;
        final WorkFocus.Shape shape;
        final float size;
        Vec3 loose = Vec3.ZERO, target = Vec3.ZERO;
        boolean placed;
        float fit;

        Piece(ItemStack stack, float size) {
            this.stack = stack;
            this.shape = WorkFocus.shape(stack);
            this.size = size;
        }
    }

    private final List<Piece> pieces = new ArrayList<>();
    /** The order the parts must go in (indexes into pieces). */
    private final List<Integer> order = new ArrayList<>();
    private int next, errors;
    private @Nullable Piece selected;
    private final RandomSource random = RandomSource.create();
    private @Nullable BlockPos bench;
    private Vec3 center = Vec3.ZERO, right = new Vec3(1, 0, 0), away = new Vec3(0, 0, -1);
    /** Where the item is put together (its outlines, then the item itself): the middle, a little to the right on a narrow bench. */
    private Vec3 work = Vec3.ZERO;
    private boolean twoBlocks;
    // Step 2: the circles on the finished item.
    private WorkFocus.@Nullable Shape resultShape;
    private float @Nullable [] circle; // where on the item (0..1 of its icon)
    private long circleSince, nextAt, fittedAt = -1;
    private final List<Float> circles = new ArrayList<>();
    private boolean sent;
    private String lastResult = "";
    private int lastColor = 0xFFFFFFFF;
    private long resultSince;
    private float resultX, resultY;
    private int preview = -1;

    public WeaponBenchScreen(WeaponBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 200, 160);
    }

    @Override
    protected void init() {
        super.init();
        if (bench == null && center == Vec3.ZERO) place();
    }

    @Override
    public void removed() {
        WorkFocus.end();
        super.removed();
    }

    /** Finds the bench and looks down at it: the screen's top away from the smith, right towards the bench's right half. */
    private void place() {
        bench = findBench();
        Direction awayDir = Direction.fromYRot(minecraft.player.getYRot());
        if (bench != null) {
            BlockState state = minecraft.level.getBlockState(bench);
            if (state.getBlock() instanceof WeaponBenchBlock) {
                awayDir = state.getValue(WeaponBenchBlock.FACING).getOpposite();
                twoBlocks = true;
            }
            right = Vec3.atLowerCornerOf(awayDir.getClockWise().getUnitVec3i());
            away = Vec3.atLowerCornerOf(awayDir.getUnitVec3i());
            center = Vec3.atCenterOf(bench).add(0, 0.51, 0);
            // The Weapon Bench works on both halves; the Armor Bench on its left half (the right one holds the torso).
            if (twoBlocks && menu.station() != BenchStation.ARMOR) center = center.add(right.scale(0.5));
            WorkFocus.hideBench(bench);
        } else {
            right = Vec3.atLowerCornerOf(awayDir.getClockWise().getUnitVec3i());
            away = Vec3.atLowerCornerOf(awayDir.getUnitVec3i());
            center = minecraft.player.position().add(away.scale(1.2));
        }
        boolean wide = twoBlocks && menu.station() != BenchStation.ARMOR;
        work = wide ? center : center.add(right.scale(NARROW_SHIFT));
        WorkFocus.begin(center, wide ? 1.25 : 0.95, awayDir.toYRot(), 50F, false);
        nextAt = Util.getMillis() + 600;
    }

    /** The bench the smith clicked (its main half), or the nearest one with parts. */
    private @Nullable BlockPos findBench() {
        if (minecraft.hitResult instanceof BlockHitResult hit) {
            BlockPos pos = hit.getBlockPos();
            BlockState state = minecraft.level.getBlockState(pos);
            if (state.getBlock() instanceof WeaponBenchBlock) pos = WeaponBenchBlock.main(state, pos);
            if (minecraft.level.getBlockEntity(pos) instanceof SmithingBenchBlockEntity) return pos.immutable();
        }
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(minecraft.player.blockPosition().offset(-5, -3, -5), minecraft.player.blockPosition().offset(5, 3, 5))) {
            if (minecraft.level.getBlockEntity(pos) instanceof SmithingBenchBlockEntity found && !found.parts().isEmpty()) {
                double distance = pos.distToCenterSqr(minecraft.player.position());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = pos.immutable();
                }
            }
        }
        return best;
    }

    // The parts arrive with the first slot update, a moment after the screen opens.
    private void layOut() {
        List<ItemStack> parts = menu.parts();
        if (!pieces.isEmpty() || parts.isEmpty()) return;
        int n = parts.size();
        boolean wide = twoBlocks && menu.station() != BenchStation.ARMOR;
        // The finished item lies on a diagonal: the main part (blade, head, plates) up and right, the grip down and left.
        Vec3 diagonal = right.add(away).normalize();
        float spacing = wide ? 0.3F : 0.2F;
        for (int i = 0; i < n; i++) {
            Piece piece = new Piece(parts.get(i), i == 0 ? (wide ? 0.55F : 0.45F) : (wide ? 0.4F : 0.32F));
            piece.target = work.add(diagonal.scale(((n - 1) / 2F - i) * spacing));
            pieces.add(piece);
        }
        // Loose in a column at the left (the hammer in hand covers the bottom right), each in its own (shuffled) spot.
        List<Integer> spots = new ArrayList<>();
        for (int i = 0; i < n; i++) spots.add(i);
        Util.shuffle(spots, random);
        double column = wide ? -0.72 : -0.38, reach = wide ? 0.36 : 0.32;
        for (int i = 0; i < n; i++) {
            double up = n == 1 ? 0 : reach - spots.get(i) * 2 * reach / (n - 1);
            pieces.get(i).loose = center.add(right.scale(column + (random.nextFloat() - 0.5F) * 0.04)).add(away.scale(up));
        }
        // Weapons and tools: grip first, the main part last. Armor and bows: the main part first.
        for (int i = 0; i < n; i++) order.add(menu.station() == BenchStation.WEAPONS ? n - 1 - i : i);
    }

    private boolean fitting() {
        return pieces.isEmpty() || next < order.size();
    }

    private boolean armor() {
        return menu.station() == BenchStation.ARMOR;
    }

    private boolean mail() {
        return menu.result().getItem() instanceof ForgedItem forged && forged.kind().isMail();
    }

    private int circleCount() {
        return MinigameTiming.benchCircles(armor(), mail());
    }

    /** Previews and tests: the parts already fitted, this many circles done. */
    public void previewRivets(int done) {
        preview = done;
    }

    // ---- where things are on the screen ----

    /** Pixels per block at the bench's height. */
    private float scale() {
        float[] a = WorkFocus.project(center, width, height), b = WorkFocus.project(center.add(right), width, height);
        return a == null || b == null ? 100F : (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
    }

    private float @Nullable [] screen(Vec3 point) {
        return WorkFocus.project(point, width, height);
    }

    /** The finished item lies in the middle, this many pixels across. */
    private float resultSize() {
        boolean wide = twoBlocks && menu.station() != BenchStation.ARMOR;
        return scale() * (wide ? 0.85F : 0.62F);
    }

    // ---- circles ----

    private float goodBand() {
        return MinigameTiming.benchGoodBand(menu.difficulty(), menu.zone());
    }

    private float perfectBand() {
        return goodBand() * 0.3F;
    }

    private float closeSeconds() {
        return MinigameTiming.benchCloseSeconds(menu.difficulty(), menu.speed());
    }

    /** A better smith (and hammer) gets the next circle sooner; so does a harder metal. */
    private long pauseMillis() {
        return MinigameTiming.benchPauseMillis(menu.difficulty(), menu.speed());
    }

    private float radius(long now) {
        return RING * START * (1F - (now - circleSince) / 1000F / closeSeconds());
    }

    /** Where the current circle is on the screen. */
    private float @Nullable [] circleOnScreen() {
        float[] mid = screen(work);
        if (circle == null || mid == null) return null;
        float size = resultSize();
        return new float[]{mid[0] - size / 2 + circle[0] * size, mid[1] - size / 2 + circle[1] * size};
    }

    private void circleDone(float score, long now, float @Nullable [] at) {
        circles.add(score);
        int quality = score == 1F ? 2 : score > 0 ? 1 : 0;
        lastResult = Component.translatable(quality == 0 && armor() ? "gui.metallurgia.bench.rivet.0" : "gui.metallurgia.bench.pin." + quality).getString();
        lastColor = quality == 2 ? 0xFFFFE040 : quality == 1 ? 0xFF60E060 : 0xFFE05050;
        resultSince = now;
        resultX = at == null ? width / 2F : at[0];
        resultY = at == null ? height / 2F : at[1];
        if (at != null) WorkFocus.strike(at[0] / width * 2 - 1, 1 - at[1] / height * 2);
        minecraft.level.playLocalSound(minecraft.player.blockPosition(), mail() ? SoundEvents.CHAIN.placeSound().get().value() : SoundEvents.ANVIL_USE, SoundSource.BLOCKS,
                0.4F, quality == 2 ? 1.6F : quality == 1 ? 1.2F : 0.7F, false);
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, WeaponBenchMenu.STRIKE); // the arm comes down, for everyone to see
        circle = null;
        nextAt = now + pauseMillis();
        if (circles.size() >= circleCount()) finish();
    }

    /** Half the score is the fit (less for each wrong part), half the circles. */
    private void finish() {
        if (sent) return;
        float fit = 0, done = 0;
        for (Piece piece : pieces) fit += piece.fit;
        for (float c : circles) done += c;
        float fitScore = Math.max(0F, fit / Math.max(1, pieces.size()) - 0.15F * errors);
        int score = Math.round(100 * (0.5F * fitScore + 0.5F * done / circleCount()));
        sent = true;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, com.metallurgia.platform.Clamp.clamp(score, 0, 100));
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (sent || !WorkFocus.zoomedIn()) return true;
        float mx = (float) event.x(), my = (float) event.y();
        long now = Util.getMillis();
        if (!fitting()) {
            if (circle == null) return true;
            float[] at = circleOnScreen();
            float r = radius(now);
            float score = 0F;
            if (at != null && Math.hypot(mx - at[0], my - at[1]) <= Math.max(r, RING) * 1.15F + 3) {
                float off = Math.abs(r - RING) / RING;
                score = off <= perfectBand() ? 1F : off <= goodBand() ? 0.6F : 0F;
            }
            circleDone(score, now, at);
            return true;
        }
        float px = scale();
        // The chosen part on its outline first: the nearer the middle, the better it sits.
        if (selected != null && place(selected, mx, my, px, now)) return true;
        // A loose part under the mouse?
        for (int i = pieces.size() - 1; i >= 0; i--) {
            Piece piece = pieces.get(i);
            float[] at = screen(piece.loose);
            if (piece.placed || at == null || Math.abs(mx - at[0]) > piece.size * px / 2 || Math.abs(my - at[1]) > piece.size * px / 2) continue;
            if (i == order.get(next)) {
                selected = piece;
                minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.4F, false);
            } else {
                errors++;
                selected = null;
                lastResult = Component.translatable("gui.metallurgia.bench.wrong_order").getString();
                lastColor = 0xFFE05050;
                resultSince = now;
                resultX = mx;
                resultY = my;
                minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.4F, 1.2F, false);
            }
            return true;
        }
        selected = null; // a click on nothing lets the part go
        return true;
    }

    /** Puts the chosen part down if the click is on its outline; false if it is not. */
    private boolean place(Piece piece, float mx, float my, float px, long now) {
        float[] target = screen(piece.target);
        float half = piece.size * px / 2;
        float distance = target == null ? Float.MAX_VALUE : (float) Math.hypot(mx - target[0], my - target[1]) / half;
        if (distance > 1F) return false;
        float perfect = Math.min(0.6F, 0.25F * menu.zone());
        piece.fit = distance <= perfect ? 1F : 1F - (distance - perfect) / (1F - perfect) * 0.8F;
        piece.placed = true;
        next++;
        selected = null;
        minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6F, 0.8F + piece.fit * 0.6F, false);
        if (!fitting()) {
            fittedAt = now;
            nextAt = now + 700;
            resultShape = WorkFocus.shape(menu.result());
        }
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
        layOut();
        long now = Util.getMillis();
        if (preview >= 0 && !pieces.isEmpty()) {
            for (Piece piece : pieces) {
                piece.placed = true;
                piece.fit = 1F;
            }
            next = order.size();
            fittedAt = now;
            resultShape = WorkFocus.shape(menu.result());
            for (int i = 0; i < preview; i++) circles.add(i % 3 == 2 ? 0.6F : 1F);
            preview = -1;
        }
        if (sent || fitting() || resultShape == null) return;
        if (circle == null && now >= nextAt) {
            circle = resultShape.pick(random);
            circleSince = now;
        }
        if (circle != null && radius(now) < RING * (1 - goodBand())) circleDone(0F, now, circleOnScreen());
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTick = graphics.partialTicks();
        long now = Util.getMillis();
        float px = scale();
        String help;
        if (fitting()) {
            help = menu.station() == BenchStation.WEAPONS ? "gui.metallurgia.bench.fit" : "gui.metallurgia.bench.fit_main";
            // The outlines: where each part goes (the next one lit), then the parts themselves.
            for (int i = 0; i < pieces.size(); i++) {
                Piece piece = pieces.get(i);
                float[] at = screen(piece.target);
                if (at == null || piece.placed) continue;
                boolean isNext = !order.isEmpty() && order.get(next) == i && selected == piece;
                float size = piece.size * px;
                WorkFocus.silhouette(graphics, piece.shape, at[0] - size / 2, at[1] - size / 2, size, isNext ? 0xC0E0C080 : 0x90201008);
            }
            // The parts themselves, real and 3D on the bench; the chosen one lifted, with a golden ring around it.
            List<WorkItems.Piece> shown = new ArrayList<>();
            for (int i = 0; i < pieces.size(); i++) {
                Piece piece = pieces.get(i);
                Vec3 where = (piece.placed ? piece.target : piece.loose).add(0, 0.01 + i * 0.003 + (piece == selected ? 0.08 : 0), 0);
                shown.add(new WorkItems.Piece(piece.stack, where, piece.size, away));
                float[] at = screen(where);
                if (piece == selected && at != null) WorkFocus.ring(graphics, at[0], at[1], piece.size * px * 0.6F, 1.5F, 0xFFFFE070);
            }
            WorkItems.set(shown);
        } else {
            help = armor() ? (mail() ? "gui.metallurgia.bench.rings" : "gui.metallurgia.bench.rivets")
                    : menu.station() == BenchStation.ARCHERY ? "gui.metallurgia.bench.tension" : "gui.metallurgia.bench.pins";
            // The real item now lies where the parts were.
            float grow = fittedAt < 0 ? 1F : com.metallurgia.platform.Clamp.clamp((now - fittedAt) / 250F, 0F, 1F);
            boolean wide = twoBlocks && menu.station() != BenchStation.ARMOR;
            WorkItems.set(List.of(new WorkItems.Piece(menu.result(), work.add(0, 0.012, 0), (wide ? 0.85F : 0.62F) * Math.max(0.05F, grow), away)));
            float[] at = circleOnScreen();
            if (at != null && !sent) {
                float good = goodBand(), perfect = perfectBand();
                WorkFocus.ring(graphics, at[0], at[1], RING * (1 + good), 1F, 0x8060E060);
                WorkFocus.ring(graphics, at[0], at[1], RING * (1 - good), 1F, 0x8060E060);
                WorkFocus.ring(graphics, at[0], at[1], RING, Math.max(1.5F, 2 * perfect * RING), 0xFFFFD040);
                WorkFocus.ring(graphics, at[0], at[1], Math.max(1F, radius(now)), 2F, 0xFFFFFFFF);
            }
        }
        graphics.centeredText(font, Component.translatable(help, Math.min(circleCount(), circles.size() + 1), circleCount()), width / 2, 8, 0xFFFFE8C0);
        graphics.centeredText(font, Component.translatable("gui.metallurgia.leave"), width / 2, 20, 0xFFB0A890);
        if (!lastResult.isEmpty() && now - resultSince < 700) {
            int alpha = Math.max(16, 255 - (int) ((now - resultSince) * 255 / 700));
            graphics.centeredText(font, lastResult, Math.round(resultX), Math.round(resultY - RING * 2 - 10 - (now - resultSince) / 40F), (alpha << 24) | (lastColor & 0xFFFFFF));
        }
        // The fit so far.
        if (!pieces.isEmpty()) {
            float fit = 0;
            int placed = 0;
            for (Piece piece : pieces) if (piece.placed) {
                fit += piece.fit;
                placed++;
            }
            int fitScore = placed == 0 ? 0 : Math.max(0, Math.round(100 * (fit / placed - 0.15F * errors)));
            graphics.centeredText(font, Component.translatable("gui.metallurgia.bench.fit_score", fitScore), width / 2, height - 60, 0xFFE0D0B0);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {}
}
