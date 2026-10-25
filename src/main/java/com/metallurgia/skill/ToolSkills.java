package com.metallurgia.skill;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.metallurgia.forging.ForgedItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalStats;
import com.metallurgia.metal.MiningTier;
import com.metallurgia.registry.ModDataComponents;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Skills of forged tools (standing; sneak to mine one block):
 * - pickaxe and shovel: mine an area facing you, 3x3 for mid metals (pickaxe level 3+) and 5x5 for
 *   legendary ones; a pickaxe breaks a whole ore vein instead;
 * - axe: fells the whole tree (3x3 metals and up);
 * - hoe: harvests ripe crops around (3x3, 5x5 for legendary; common metals too, 3x3) and replants them.
 * The tool's element adds: fire smelts what it digs, shadow takes ores whole (like Silk Touch),
 * life gives an extra crop.
 */
public final class ToolSkills {
    private static final int MAX_VEIN = 48, MAX_TREE = 160;
    private static boolean breaking; // our own extra breaks do not start more skills

    private ToolSkills() {}

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (breaking || !(level instanceof ServerLevel server) || !(player instanceof ServerPlayer serverPlayer)) return true;
            ItemStack tool = player.getMainHandItem();
            if (!(tool.getItem() instanceof ForgedItem forged) || forged.kind().category != ForgedKind.Category.TOOL) return true;
            List<BlockPos> blocks = targets(server, serverPlayer, pos, state, tool, forged.kind());
            Element element = Element.of(tool.get(ModDataComponents.CAST_METAL.get()));
            if (blocks.size() <= 1 && element != Element.FIRE && element != Element.SHADOW && element != Element.LIFE) return true;
            breaking = true;
            try {
                for (BlockPos p : blocks) {
                    if (tool.isEmpty()) break;
                    breakBlock(server, serverPlayer, p, tool, forged.kind(), element);
                }
            } finally {
                breaking = false;
            }
            return false; // we broke them ourselves
        });
    }

    /** Area size of a tool: 0 = one block, 1 = 3x3, 2 = 5x5. */
    public static int radius(ServerLevel level, ItemStack tool) {
        Metal metal = tool.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 0;
        if (metal.isLegendary()) return 2;
        MetalStats stats = ForgedStats.stats(level.registryAccess(), metal);
        if (stats == null) return 0;
        for (MiningTier tier : MiningTier.values()) {
            if (tier.incorrect().equals(stats.incorrectBlocks())) return tier.ordinal() >= MiningTier.STEEL.ordinal() ? 1 : 0;
        }
        return 0;
    }

    /** The blocks this break takes (the first one is the block clicked). */
    static List<BlockPos> targets(ServerLevel level, Player player, BlockPos pos, BlockState state, ItemStack tool, ForgedKind kind) {
        List<BlockPos> out = new ArrayList<>(List.of(pos));
        if (player.isShiftKeyDown()) return out;
        int radius = radius(level, tool);
        switch (kind) {
            case PICKAXE -> {
                if (radius > 0 && state.is(ConventionalBlockTags.ORES)) return connected(level, pos, s -> s.is(state.getBlock()), MAX_VEIN);
                if (radius > 0) out.addAll(area(level, player, pos, radius, s -> tool.isCorrectToolForDrops(s) && s.is(BlockTags.MINEABLE_WITH_PICKAXE)));
            }
            case SHOVEL -> {
                if (radius > 0) out.addAll(area(level, player, pos, radius, s -> s.is(BlockTags.MINEABLE_WITH_SHOVEL)));
            }
            case AXE -> {
                if (radius > 0 && state.is(BlockTags.LOGS)) return connected(level, pos, s -> s.is(BlockTags.LOGS), MAX_TREE);
            }
            case HOE -> {
                if (ripe(state)) {
                    int r = Math.max(1, radius);
                    for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, 0, -r), pos.offset(r, 0, r))) {
                        if (!p.equals(pos) && ripe(level.getBlockState(p))) out.add(p.immutable());
                    }
                }
            }
            default -> {
            }
        }
        return out;
    }

    private static boolean ripe(BlockState state) {
        return state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state);
    }

    /** The square around pos facing the player (the face they are looking at). */
    private static List<BlockPos> area(ServerLevel level, Player player, BlockPos pos, int radius, java.util.function.Predicate<BlockState> ok) {
        HitResult hit = player.pick(player.blockInteractionRange(), 0, false);
        Direction.Axis axis = hit instanceof BlockHitResult block ? block.getDirection().getAxis() : player.getDirection().getAxis();
        float hardness = level.getBlockState(pos).getDestroySpeed(level, pos);
        List<BlockPos> out = new ArrayList<>();
        for (int a = -radius; a <= radius; a++) for (int b = -radius; b <= radius; b++) {
            if (a == 0 && b == 0) continue;
            BlockPos p = switch (axis) {
                case X -> pos.offset(0, a, b);
                case Y -> pos.offset(a, 0, b);
                case Z -> pos.offset(a, b, 0);
            };
            BlockState s = level.getBlockState(p);
            float h = s.getDestroySpeed(level, p);
            if (!s.isAir() && h >= 0 && h <= hardness + 1.5F && ok.test(s)) out.add(p);
        }
        return out;
    }

    /** Blocks touching each other (also diagonally) that match, up to max. */
    private static List<BlockPos> connected(ServerLevel level, BlockPos start, java.util.function.Predicate<BlockState> ok, int max) {
        List<BlockPos> out = new ArrayList<>(List.of(start));
        Set<BlockPos> seen = new HashSet<>(out);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(out);
        while (!queue.isEmpty() && out.size() < max) {
            BlockPos pos = queue.poll();
            for (BlockPos n : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (out.size() >= max) break;
                BlockPos p = n.immutable();
                if (seen.add(p) && ok.test(level.getBlockState(p))) {
                    out.add(p);
                    queue.add(p);
                }
            }
        }
        return out;
    }

    /** Breaks one block with the tool: drops (changed by the element), experience, durability; crops are replanted. */
    private static void breakBlock(ServerLevel level, ServerPlayer player, BlockPos pos, ItemStack tool, ForgedKind kind, Element element) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0) return;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        List<ItemStack> drops;
        if (element == Element.SHADOW && state.is(ConventionalBlockTags.ORES)) {
            drops = new ArrayList<>(List.of(new ItemStack(state.getBlock()))); // the ore itself, like Silk Touch
        } else {
            drops = new ArrayList<>(Block.getDrops(state, level, pos, blockEntity, player, tool));
            if (element == Element.FIRE) drops.replaceAll(stack -> smelt(level, stack));
            if (element == Element.LIFE && ripe(state) && !drops.isEmpty()) drops.add(drops.getFirst().copyWithCount(1));
        }
        boolean crop = kind == ForgedKind.HOE && ripe(state);
        if (crop) {
            // Replant: one seed from the drops goes back in the ground.
            ItemStack seed = new ItemStack(state.getBlock().asItem());
            for (ItemStack drop : drops) {
                if (!seed.isEmpty() && drop.is(seed.getItem())) {
                    drop.shrink(1);
                    break;
                }
            }
            level.setBlock(pos, ((CropBlock) state.getBlock()).getStateForAge(0), Block.UPDATE_ALL);
        } else {
            level.destroyBlock(pos, false, player);
            if (element != Element.SHADOW || !state.is(ConventionalBlockTags.ORES)) state.spawnAfterBreak(level, pos, tool, true); // experience
        }
        for (ItemStack drop : drops) if (!drop.isEmpty()) Block.popResource(level, pos, drop);
        if (!player.isCreative()) tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    /** What the furnace would make of it (raw iron -> iron ingot), or the item itself. */
    private static ItemStack smelt(ServerLevel level, ItemStack stack) {
        var recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack), level);
        if (recipe.isEmpty()) return stack;
        ItemStack result = recipe.get().value().assemble(new SingleRecipeInput(stack));
        if (result.isEmpty()) return stack;
        return result.copyWithCount(result.getCount() * stack.getCount());
    }
}
