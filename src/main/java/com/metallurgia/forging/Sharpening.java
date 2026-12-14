package com.metallurgia.forging;

import java.util.EnumSet;
import java.util.Set;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.station.SharpeningMenu;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * Sharpening: sneak + right-click a vanilla grindstone holding a forged blade (or axe, hoe, scythe), or a loose forged
 * blade, opens the sharpening minigame ({@link SharpeningMenu}). How well it went sets the edge (0-100%): up to
 * +{@link #MAX_BONUS} damage for the next 40 hits (80 for Damascus steel). A loose blade keeps its edge and passes it on
 * to the weapon it is assembled into. Pressing too hard heats the steel and loses its temper.
 */
public final class Sharpening {
    /** Damage of a perfect edge. */
    public static final float MAX_BONUS = 3.0F;
    /** Damage of an edge from before the minigame (no edge value). */
    public static final float BONUS = 2.0F;
    public static final int HITS = 40;
    /** Below this the stone did not bite: no edge at all. */
    public static final int MIN_EDGE = 10;
    /** Blades, points and cutting tools; maces, warhammers, picks and shovels have no edge. */
    private static final Set<ForgedKind> KINDS = EnumSet.of(ForgedKind.AXE, ForgedKind.HOE,
            ForgedKind.LONGSWORD, ForgedKind.KATANA, ForgedKind.RAPIER, ForgedKind.GREATSWORD, ForgedKind.DAGGER, ForgedKind.STILETTO,
            ForgedKind.PIKE, ForgedKind.HALBERD, ForgedKind.GLAIVE, ForgedKind.WAR_AXE, ForgedKind.CLEAVER, ForgedKind.SCYTHE,
            ForgedKind.FORGED_TRIDENT, ForgedKind.LANCE, ForgedKind.DOUBLE_BLADE);
    /** The loose parts that carry those edges. */
    private static final Set<String> SHAPES = Set.of("axe_head", "hoe_head", "longsword_blade", "katana_blade", "rapier_blade",
            "greatsword_blade", "dagger_blade", "stiletto_blade", "spear_head", "halberd_head", "glaive_blade", "war_axe_head",
            "cleaver_blade", "scythe_blade", "trident_head", "lance_head", "double_blade");

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!player.isShiftKeyDown() || !canSharpen(stack) || !level.getBlockState(hit.getBlockPos()).is(Blocks.GRINDSTONE)) {
                return InteractionResult.PASS;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new SharpeningMenu(id, inventory, hand, hit.getBlockPos()),
                        Component.translatable("container.metallurgia.sharpening")));
            }
            return InteractionResult.SUCCESS;
        });
    }

    /** A finished blade (weapon or cutting tool) can be sharpened. */
    public static boolean sharpenable(ItemStack stack) {
        return stack.getItem() instanceof ForgedItem forged && KINDS.contains(forged.kind());
    }

    /** A loose blade or head, beaten on the anvil, can be sharpened before it is assembled. */
    public static boolean sharpenablePiece(ItemStack stack) {
        if (!stack.is(ModItems.CAST_PIECE.get()) || !CastPieces.isForged(stack)) return false;
        var shape = stack.get(ModDataComponents.MOLD_SHAPE.get());
        return shape != null && SHAPES.contains(shape.identifier().getPath());
    }

    public static boolean canSharpen(ItemStack stack) {
        return sharpenable(stack) || sharpenablePiece(stack);
    }

    public static int hits(ItemStack stack) {
        return stack.get(ModDataComponents.CAST_METAL.get()) == Metal.DAMASCUS_STEEL ? HITS * 2 : HITS;
    }

    /** The damage this edge adds on each hit (0.1 steps). */
    public static float bonus(ItemStack weapon) {
        Integer edge = weapon.get(ModDataComponents.EDGE.get());
        if (edge == null) return BONUS;
        return Math.round(MAX_BONUS * edge / 10F) / 10F;
    }

    /**
     * The sharpening minigame is over: edge 0-100 and whether the steel got too hot. A loose blade keeps the edge for
     * later; a finished item gets it for its next hits and loses 3 durability. Overheating takes the temper away (from a
     * finished item, 10% of its durability with it). Returns the message for the smith.
     */
    public static Component apply(ItemStack stack, int edge, boolean overheated, Player smith, InteractionHand hand) {
        edge = Math.max(0, Math.min(100, edge));
        SmithSkill.addXp(smith, SmithSkill.Craft.SHARPENING, 1 + edge / 10); // the sharpener learns, even from a try that left no edge
        if (edge >= MIN_EDGE && smith instanceof ServerPlayer serverPlayer) {
            Achievements.award(serverPlayer, "edge");
            if (edge >= 100) Achievements.award(serverPlayer, "razor");
        }
        boolean piece = sharpenablePiece(stack);
        if (overheated) {
            stack.remove(ModDataComponents.TEMPER.get());
            if (piece) stack.remove(ModDataComponents.TEMPER_START.get());
            else if (stack.has(DataComponents.MAX_DAMAGE)) stack.set(DataComponents.MAX_DAMAGE, Math.max(1, Math.round(stack.getMaxDamage() * 0.9F)));
        }
        if (edge < MIN_EDGE) {
            return Component.translatable(overheated ? "metallurgia.sharpen.burnt" : "metallurgia.sharpen.dull");
        }
        stack.set(ModDataComponents.EDGE.get(), edge);
        if (piece) {
            return Component.translatable("metallurgia.sharpen.piece", edge);
        }
        stack.set(ModDataComponents.SHARPNESS.get(), hits(stack));
        stack.hurtAndBreak(3, smith, hand);
        Component done = Component.translatable("metallurgia.sharpen.done", String.format("%.1f", bonus(stack)), hits(stack));
        return overheated ? done.copy().append(" ").append(Component.translatable("metallurgia.sharpen.overheated")) : done;
    }

    /** Extra damage of this hit, wearing the edge down by one. */
    public static float useEdge(ItemStack weapon) {
        int left = weapon.getOrDefault(ModDataComponents.SHARPNESS.get(), 0);
        if (left <= 0) return 0;
        float bonus = bonus(weapon);
        if (left == 1) {
            weapon.remove(ModDataComponents.SHARPNESS.get());
            weapon.remove(ModDataComponents.EDGE.get());
        } else {
            weapon.set(ModDataComponents.SHARPNESS.get(), left - 1);
        }
        return bonus;
    }

    private Sharpening() {}
}
