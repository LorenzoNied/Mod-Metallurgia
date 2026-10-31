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

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Skills of forged tools (standing; sneak to mine one block). They grow with the tool's level (its metal's mining
 * level, 1 to 6; legendary metals are 6):
 * <pre>
 *  level  pickaxe / shovel                     pickaxe extras                      axe              hoe (harvest)
 *   1-2   1 block (only faster)                -                                   1 log            3x3
 *   3     3x3, ore vein (48)                   -                                   tree (160)       3x3
 *   4     3x3, ore vein (96)                   Haste I while held                  tree (240), Haste I   3x3, +10% crops
 *   5     3x3, 2 deep, ore vein (128)          Haste II, +1 Fortune                tree (320), Haste II  3x3, +20% crops
 *   6     5x5, 2 deep, ore vein (192)          Haste II, +2 Fortune, night vision  tree (320), Haste II  5x5, +30% crops
 *                                              underground
 * </pre>
 * The tool's element adds: fire smelts what it digs, shadow takes ores whole (like Silk Touch), life gives an extra crop.
 */
public final class ToolSkills {
    private static boolean breaking; // our own extra breaks do not start more skills

    private ToolSkills() {}

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (breaking || !(level instanceof ServerLevel server) || !(player instanceof ServerPlayer serverPlayer)) return true;
            ItemStack tool = player.getMainHandItem();
            if (!(tool.getItem() instanceof ForgedItem forged) || forged.kind().category != ForgedKind.Category.TOOL) return true;
            List<BlockPos> blocks = targets(server, serverPlayer, pos, state, tool, forged.kind());
            Element element = Element.of(tool.get(ModDataComponents.CAST_METAL.get()));
            // Fortune only takes over the break where it changes the drops (ores): ice, glass... break as in vanilla.
            int fortune = forged.kind() == ForgedKind.PICKAXE && state.is(ConventionalBlockTags.ORES) ? fortuneBonus(level(server, tool)) : 0;
            if (blocks.size() <= 1 && fortune == 0 && element != Element.FIRE && element != Element.SHADOW && element != Element.LIFE) return true;
            ItemStack dropTool = withFortune(server, tool, fortune);
            breaking = true;
            try {
                for (BlockPos p : blocks) {
                    if (tool.isEmpty()) break;
                    breakBlock(server, serverPlayer, p, tool, dropTool, forged.kind(), element);
                }
            } finally {
                breaking = false;
            }
            return false; // we broke them ourselves
        });
        // Haste while a level 4+ pickaxe, axe or shovel is held; a level 6 pickaxe sees in the dark underground.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) heldEffects(player);
        });
    }

    /** The tool's level: its metal's mining level (1-6), 6 for legendary metals, 0 if it has no metal. */
    public static int level(ServerLevel level, ItemStack tool) {
        Metal metal = tool.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 0;
        if (metal.isLegendary()) return 6;
        MetalStats stats = ForgedStats.stats(level.registryAccess(), metal);
        if (stats == null) return 0;
        for (MiningTier tier : MiningTier.values()) {
            if (tier.incorrect().equals(stats.incorrectBlocks())) return tier.level();
        }
        return 0;
    }

    /** Area size of a tool: 0 = one block, 1 = 3x3, 2 = 5x5. */
    public static int radius(ServerLevel level, ItemStack tool) {
        int toolLevel = level(level, tool);
        return toolLevel >= 6 ? 2 : toolLevel >= 3 ? 1 : 0;
    }

    /** How many blocks deep a pickaxe or shovel digs. */
    public static int depth(int toolLevel) {
        return toolLevel >= 5 ? 2 : 1;
    }

    /** Extra Fortune levels of a pickaxe. */
    public static int fortuneBonus(int toolLevel) {
        return toolLevel >= 6 ? 2 : toolLevel == 5 ? 1 : 0;
    }

    private static int maxVein(int toolLevel) {
        return toolLevel >= 6 ? 192 : toolLevel == 5 ? 128 : toolLevel == 4 ? 96 : 48;
    }

    private static int maxTree(int toolLevel) {
        return toolLevel >= 5 ? 320 : toolLevel == 4 ? 240 : 160;
    }

    /** Chance of an extra crop with a hoe. */
    public static float extraCropChance(int toolLevel) {
        return toolLevel >= 6 ? 0.3F : toolLevel == 5 ? 0.2F : toolLevel == 4 ? 0.1F : 0F;
    }

    /** The blocks this break takes (the first one is the block clicked). */
    static List<BlockPos> targets(ServerLevel level, Player player, BlockPos pos, BlockState state, ItemStack tool, ForgedKind kind) {
        List<BlockPos> out = new ArrayList<>(List.of(pos));
        if (player.isShiftKeyDown()) return out;
        int toolLevel = level(level, tool);
        int radius = radius(level, tool);
        switch (kind) {
            case PICKAXE -> {
                if (radius > 0 && state.is(ConventionalBlockTags.ORES)) return connected(level, pos, s -> s.is(state.getBlock()), maxVein(toolLevel));
                if (radius > 0) out.addAll(area(level, player, pos, radius, depth(toolLevel), s -> tool.isCorrectToolForDrops(s) && s.is(BlockTags.MINEABLE_WITH_PICKAXE)));
            }
            case SHOVEL -> {
                if (radius > 0) out.addAll(area(level, player, pos, radius, depth(toolLevel), s -> s.is(BlockTags.MINEABLE_WITH_SHOVEL)));
            }
            case AXE -> {
                if (radius > 0 && state.is(BlockTags.LOGS)) return connected(level, pos, s -> s.is(BlockTags.LOGS), maxTree(toolLevel));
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

    /** The square around pos facing the player (the face they are looking at), this many blocks deep. */
    private static List<BlockPos> area(ServerLevel level, Player player, BlockPos pos, int radius, int depth, java.util.function.Predicate<BlockState> ok) {
        HitResult hit = player.pick(player.blockInteractionRange(), 0, false);
        Direction face = hit instanceof BlockHitResult block ? block.getDirection() : player.getDirection().getOpposite();
        Direction.Axis axis = face.getAxis();
        Direction inward = face.getOpposite(); // deeper into the wall, away from the player
        float hardness = level.getBlockState(pos).getDestroySpeed(level, pos);
        List<BlockPos> out = new ArrayList<>();
        for (int d = 0; d < depth; d++) {
            BlockPos layer = pos.relative(inward, d);
            for (int a = -radius; a <= radius; a++) for (int b = -radius; b <= radius; b++) {
                if (d == 0 && a == 0 && b == 0) continue;
                BlockPos p = switch (axis) {
                    case X -> layer.offset(0, a, b);
                    case Y -> layer.offset(a, 0, b);
                    case Z -> layer.offset(a, b, 0);
                };
                BlockState s = level.getBlockState(p);
                float h = s.getDestroySpeed(level, p);
                if (!s.isAir() && h >= 0 && h <= hardness + 1.5F && ok.test(s)) out.add(p);
            }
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

    /** A copy of the tool with this much more Fortune, to roll the drops with (the tool itself is not changed). */
    private static ItemStack withFortune(ServerLevel level, ItemStack tool, int bonus) {
        if (bonus <= 0) return tool;
        var fortune = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        ItemStack copy = tool.copy();
        copy.enchant(fortune, EnchantmentHelper.getItemEnchantmentLevel(fortune, tool) + bonus);
        return copy;
    }

    /** Breaks one block with the tool: drops (changed by the element), experience, durability; crops are replanted. */
    private static void breakBlock(ServerLevel level, ServerPlayer player, BlockPos pos, ItemStack tool, ItemStack dropTool, ForgedKind kind, Element element) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0) return;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        List<ItemStack> drops;
        if (element == Element.SHADOW && state.is(ConventionalBlockTags.ORES)) {
            drops = new ArrayList<>(List.of(new ItemStack(state.getBlock()))); // the ore itself, like Silk Touch
        } else {
            drops = new ArrayList<>(Block.getDrops(state, level, pos, blockEntity, player, dropTool));
            if (element == Element.FIRE) drops.replaceAll(stack -> smelt(level, stack));
            if (element == Element.LIFE && ripe(state) && !drops.isEmpty()) drops.add(drops.getFirst().copyWithCount(1));
        }
        boolean crop = kind == ForgedKind.HOE && ripe(state);
        if (crop) {
            if (!drops.isEmpty() && level.getRandom().nextFloat() < extraCropChance(level(level, tool))) drops.add(drops.getFirst().copyWithCount(1));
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
            if (element != Element.SHADOW || !state.is(ConventionalBlockTags.ORES)) state.spawnAfterBreak(level, pos, dropTool, true); // experience
        }
        for (ItemStack drop : drops) if (!drop.isEmpty()) Block.popResource(level, pos, drop);
        if (!player.isCreative()) tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    /** Haste from a level 4+ pickaxe, axe or shovel in the main hand; night vision from a level 6 pickaxe underground. */
    private static void heldEffects(ServerPlayer player) {
        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof ForgedItem forged)) return;
        ForgedKind kind = forged.kind();
        if (kind != ForgedKind.PICKAXE && kind != ForgedKind.AXE && kind != ForgedKind.SHOVEL) return;
        ServerLevel level = player.level();
        int toolLevel = level(level, tool);
        if (toolLevel >= 4) player.addEffect(new MobEffectInstance(MobEffects.HASTE, 50, toolLevel >= 5 ? 1 : 0, true, false, true));
        if (kind == ForgedKind.PICKAXE && toolLevel >= 6 && player.getY() < level.getSeaLevel() && !level.canSeeSky(player.blockPosition())) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false, true));
        }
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
