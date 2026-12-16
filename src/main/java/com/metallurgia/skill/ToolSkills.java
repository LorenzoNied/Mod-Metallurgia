package com.metallurgia.skill;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.item.ForgedItem;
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
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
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
 * <p>
 * Active skill (right-click with a pickaxe, axe, shovel or hoe): 20 seconds, then a 60 second wait.
 * <pre>
 *  level  pickaxe                    axe                     shovel                  hoe
 *   1-2   Efficiency 3               Efficiency 3            Efficiency 3            +1 crop, 3x3
 *   3     Efficiency 5, Fortune I    Efficiency 5, tree 2x   Efficiency 5, 3x3       +1 crop, 5x5
 *   4     Efficiency 7, Fortune II   Efficiency 7, tree 2x   Efficiency 7, 3x3       +2 crops, 5x5
 *   5     Efficiency 9, Fortune III  Efficiency 9, tree 2x   Efficiency 9, 5x5       +2 crops, 7x7
 *   6     Efficiency 10, Fortune IV  Efficiency 10, tree 3x  Efficiency 10, 5x5      +3 crops, 9x9
 * </pre>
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
            int toolLevel = level(server, tool);
            boolean active = isActive(server, tool);
            int fortune = forged.kind() == ForgedKind.PICKAXE && state.is(ConventionalBlockTags.ORES)
                    ? Math.max(fortuneBonus(toolLevel), active ? activeFortune(toolLevel) : 0) : 0;
            boolean extraCrops = active && forged.kind() == ForgedKind.HOE && ripe(state);
            if (blocks.size() <= 1 && fortune == 0 && !extraCrops && element != Element.FIRE && element != Element.SHADOW && element != Element.LIFE) return true;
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
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                updateEfficiency(player); // every tick: it goes as soon as the tool leaves the main hand
                if (server.getTickCount() % 20 == 0) heldEffects(player);
            }
        });
    }

    // ---- the active skill (right-click) ----

    public static final int ACTIVE_SECONDS = 20, WAIT_SECONDS = 60;
    private static final Identifier ACTIVE_EFFICIENCY = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "tool_skill_efficiency");

    /** The tools with an active skill (not the smith's hammer nor the tongs). */
    public static boolean hasActiveSkill(ForgedKind kind) {
        return kind == ForgedKind.PICKAXE || kind == ForgedKind.AXE || kind == ForgedKind.SHOVEL || kind == ForgedKind.HOE;
    }

    /** Efficiency level of an active pickaxe, axe or shovel: 3 at level 1-2, then 5, 7, 9 and 10 at level 6. */
    public static int activeEfficiency(int toolLevel) {
        return toolLevel >= 6 ? 10 : toolLevel <= 2 ? 3 : toolLevel * 2 - 1;
    }

    /** Fortune of an active pickaxe: I at level 3 up to IV at level 6. */
    public static int activeFortune(int toolLevel) {
        return Math.max(0, toolLevel - 2);
    }

    /** How many times bigger a tree an active axe fells: 2 from level 3, 3 at level 6. */
    public static int activeTreeFactor(int toolLevel) {
        return toolLevel >= 6 ? 3 : toolLevel >= 3 ? 2 : 1;
    }

    /** Dig radius of an active shovel: 1 (3x3) at level 3-4, 2 (5x5) from level 5. */
    public static int activeShovelRadius(int toolLevel) {
        return toolLevel >= 5 ? 2 : toolLevel >= 3 ? 1 : 0;
    }

    /** Crops an active hoe always adds to each harvest: 1 up to level 3, 2 at level 4-5, 3 at level 6. */
    public static int activeExtraCrops(int toolLevel) {
        return toolLevel >= 6 ? 3 : toolLevel >= 4 ? 2 : 1;
    }

    /** Harvest radius of an active hoe: 1 (3x3) at level 1-2, 2 (5x5) at 3-4, 3 (7x7) at 5, 4 (9x9) at 6. */
    public static int activeHoeRadius(int toolLevel) {
        return toolLevel >= 6 ? 4 : toolLevel == 5 ? 3 : toolLevel >= 3 ? 2 : 1;
    }

    public static boolean isActive(Level level, ItemStack tool) {
        Long until = tool.get(ModDataComponents.TOOL_SKILL_UNTIL.get());
        return until != null && level.getGameTime() < until;
    }

    /** Whether the skill can be turned on: never used, or its 20 seconds and the 60 second rest are over. */
    public static boolean ready(Level level, ItemStack tool) {
        Long until = tool.get(ModDataComponents.TOOL_SKILL_UNTIL.get());
        return until == null || level.getGameTime() >= until + WAIT_SECONDS * 20L;
    }

    /**
     * Right-click with a forged pickaxe, axe, shovel or hoe in the main hand: its skill for 20 seconds, then a 60
     * second rest. The rest is kept on the tool, not as an item cooldown: the game blocks useOn on an item that is
     * cooling down, and the axe, the shovel and the hoe must still strip, make paths and till.
     */
    public static InteractionResult activate(Level level, Player player, InteractionHand hand) {
        ItemStack tool = player.getItemInHand(hand);
        // Main hand only: the Efficiency counts for the tool you mine with.
        if (hand != InteractionHand.MAIN_HAND || !(tool.getItem() instanceof ForgedItem forged) || !hasActiveSkill(forged.kind())) return InteractionResult.PASS;
        if (!ready(level, tool)) {
            Long until = tool.get(ModDataComponents.TOOL_SKILL_UNTIL.get());
            if (level instanceof ServerLevel && until != null && !isActive(level, tool)) {
                long left = (until + WAIT_SECONDS * 20L - level.getGameTime() + 19) / 20;
                player.sendOverlayMessage(Component.translatable("metallurgia.tool_skill.wait", left));
            }
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        ForgedKind kind = forged.kind();
        int toolLevel = Math.max(1, level(server, tool));
        tool.set(ModDataComponents.TOOL_SKILL_UNTIL.get(), server.getGameTime() + ACTIVE_SECONDS * 20L);
        tool.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        int efficiency = activeEfficiency(toolLevel);
        Element element = Element.of(tool.get(ModDataComponents.CAST_METAL.get()));
        server.sendParticles(element == Element.NONE ? ParticleTypes.ENCHANT : ElementEffects.particle(element),
                player.getX(), player.getY(1), player.getZ(), 30, 0.5, 0.6, 0.5, 0.05);
        server.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6F, 1.5F);
        Component message = switch (kind) {
            case PICKAXE -> activeFortune(toolLevel) > 0
                    ? Component.translatable("metallurgia.tool_skill.pickaxe", efficiency, activeFortune(toolLevel))
                    : Component.translatable("metallurgia.tool_skill.plain", efficiency);
            case AXE -> activeTreeFactor(toolLevel) > 1
                    ? Component.translatable("metallurgia.tool_skill.axe", efficiency, activeTreeFactor(toolLevel))
                    : Component.translatable("metallurgia.tool_skill.plain", efficiency);
            case SHOVEL -> activeShovelRadius(toolLevel) > 0
                    ? Component.translatable("metallurgia.tool_skill.shovel", efficiency, side(activeShovelRadius(toolLevel)))
                    : Component.translatable("metallurgia.tool_skill.plain", efficiency);
            default -> Component.translatable("metallurgia.tool_skill.hoe", activeExtraCrops(toolLevel), side(activeHoeRadius(toolLevel)));
        };
        player.sendOverlayMessage(message);
        return InteractionResult.SUCCESS;
    }

    /** "3x3" for radius 1. */
    private static String side(int radius) {
        int side = radius * 2 + 1;
        return side + "x" + side;
    }

    /**
     * Efficiency of the active skill: a modifier on the player while the active tool is in the main hand. Not on the
     * tool itself, where anything that rewrites its attributes (repairing, sharpening) would wipe it.
     */
    public static void updateEfficiency(ServerPlayer player) {
        AttributeInstance attribute = player.getAttribute(Attributes.MINING_EFFICIENCY);
        if (attribute == null) return;
        ItemStack tool = player.getMainHandItem();
        int efficiency = tool.getItem() instanceof ForgedItem forged && forged.kind() != ForgedKind.HOE && hasActiveSkill(forged.kind())
                && isActive(player.level(), tool) ? activeEfficiency(Math.max(1, level(player.level(), tool))) : 0;
        double value = efficiency == 0 ? 0 : efficiency * efficiency + 1; // what Efficiency N adds
        AttributeModifier current = attribute.getModifier(ACTIVE_EFFICIENCY);
        if (current == null ? value == 0 : current.amount() == value) return;
        attribute.removeModifier(ACTIVE_EFFICIENCY);
        if (value > 0) attribute.addTransientModifier(new AttributeModifier(ACTIVE_EFFICIENCY, value, AttributeModifier.Operation.ADD_VALUE));
    }

    /**
     * Every tick for a tool in an inventory (ForgedItem.inventoryTick): when the 20 seconds are up the glint goes, and
     * after the rest the skill is ready again.
     */
    public static void expire(ServerLevel level, Entity owner, ItemStack tool) {
        Long until = tool.get(ModDataComponents.TOOL_SKILL_UNTIL.get());
        if (until == null || level.getGameTime() < until) return;
        if (tool.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)) {
            tool.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
            if (owner instanceof Player player) player.sendOverlayMessage(Component.translatable("metallurgia.tool_skill.off"));
        }
        if (level.getGameTime() >= until + WAIT_SECONDS * 20L) {
            tool.remove(ModDataComponents.TOOL_SKILL_UNTIL.get());
            if (owner instanceof Player player) player.sendOverlayMessage(Component.translatable("metallurgia.tool_skill.ready"));
        }
    }

    /** The tool's level: its metal's mining level (1-6), 6 for legendary metals, 0 if it has no metal. */
    public static int level(Level level, ItemStack tool) {
        Metal metal = tool.get(ModDataComponents.CAST_METAL.get());
        return metal == null ? 0 : metalLevel(level, metal);
    }

    /** A metal's level: its mining level (1-6), 6 for legendary metals, 0 if it has no stats. */
    public static int metalLevel(Level level, Metal metal) {
        if (metal.isLegendary()) return 6;
        MetalStats stats = ForgedStats.stats(level.registryAccess(), metal);
        if (stats == null) return 0;
        for (MiningTier tier : MiningTier.values()) {
            if (tier.incorrect().equals(stats.incorrectBlocks())) return tier.level();
        }
        return 0;
    }

    /** Area size of a tool: 0 = one block, 1 = 3x3, 2 = 5x5. */
    public static int radius(Level level, ItemStack tool) {
        int toolLevel = level(level, tool);
        return toolLevel >= 6 ? 2 : toolLevel >= 3 ? 1 : 0;
    }

    /**
     * The tooltip line for what the tool takes when used standing, or null when it takes only the block hit (pickaxe,
     * shovel and axe below level 3). Works on both sides: the metal levels are synced to the client.
     */
    public static Component areaTooltip(Level level, ItemStack tool, ForgedKind kind) {
        int radius = radius(level, tool);
        return switch (kind) {
            case PICKAXE, SHOVEL -> radius > 0 ? Component.translatable("tooltip.metallurgia.tool_area." + kind.id, side(radius)) : null;
            case AXE -> radius > 0 ? Component.translatable("tooltip.metallurgia.tool_area.axe") : null;
            case HOE -> Component.translatable("tooltip.metallurgia.tool_area.hoe", side(Math.max(1, radius)));
            default -> null;
        };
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
        boolean active = isActive(level, tool);
        switch (kind) {
            case PICKAXE -> {
                if (radius > 0 && state.is(ConventionalBlockTags.ORES)) return connected(level, pos, s -> s.is(state.getBlock()), maxVein(toolLevel));
                if (radius > 0) out.addAll(area(level, player, pos, radius, depth(toolLevel), s -> tool.isCorrectToolForDrops(s) && s.is(BlockTags.MINEABLE_WITH_PICKAXE)));
            }
            case SHOVEL -> {
                int r = active ? Math.max(radius, activeShovelRadius(toolLevel)) : radius;
                if (r > 0) out.addAll(area(level, player, pos, r, depth(toolLevel), s -> s.is(BlockTags.MINEABLE_WITH_SHOVEL)));
            }
            case AXE -> {
                int factor = active ? activeTreeFactor(toolLevel) : 1;
                if (radius > 0 && state.is(BlockTags.LOGS)) return connected(level, pos, s -> s.is(BlockTags.LOGS), maxTree(toolLevel) * factor);
            }
            case HOE -> {
                if (ripe(state)) {
                    int r = active ? Math.max(Math.max(1, radius), activeHoeRadius(toolLevel)) : Math.max(1, radius);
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
    private static List<BlockPos> area(ServerLevel level, Player player, BlockPos pos, int radius, int depth, Predicate<BlockState> ok) {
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
    private static List<BlockPos> connected(ServerLevel level, BlockPos start, Predicate<BlockState> ok, int max) {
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
            // The extra crops copy the crop, not its seed (wheat drops wheat and seeds; a carrot is its own seed).
            ItemStack harvest = drops.stream().filter(drop -> !drop.is(state.getBlock().asItem())).findFirst()
                    .orElse(drops.isEmpty() ? ItemStack.EMPTY : drops.getFirst());
            if (!harvest.isEmpty() && level.getRandom().nextFloat() < extraCropChance(level(level, tool))) drops.add(harvest.copyWithCount(1));
            if (!harvest.isEmpty() && isActive(level, tool)) drops.add(harvest.copyWithCount(activeExtraCrops(level(level, tool))));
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
            if (element != Element.SHADOW || !state.is(ConventionalBlockTags.ORES)) state.spawnAfterBreak(level, pos, dropTool, true, player); // experience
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
        if (toolLevel >= 4) PassiveEffects.keep(player, MobEffects.HASTE, 50, toolLevel >= 5 ? 1 : 0);
        if (kind == ForgedKind.PICKAXE && toolLevel >= 6 && player.getY() < level.getSeaLevel() && !level.canSeeSky(player.blockPosition())) {
            PassiveEffects.keep(player, MobEffects.NIGHT_VISION, 300, 0);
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
