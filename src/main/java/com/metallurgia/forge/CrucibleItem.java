package com.metallurgia.forge;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A crucible (small, medium or large; ceramic, refractory or netherite: a refractory one lined with netherite, that no heat cracks). Right-click a hearth, the heating slab
 * or the grill to put it in the forge; anywhere else it is placed as a block on the ground. Click it
 * with ore or ingots to fill it. What is inside (and its heat) stays with the item.
 * The tooltip tells what is inside, but not the temperature: that is read from its color.
 */
public class CrucibleItem extends Item {
    private final CrucibleSize size;
    private final boolean refractory, netherite;

    public CrucibleItem(Properties properties, CrucibleSize size, boolean refractory) {
        this(properties, size, refractory, false);
    }

    /** netherite: the refractory crucible lined with netherite (it counts as refractory: the iron band, no cracking in water). */
    public CrucibleItem(Properties properties, CrucibleSize size, boolean refractory, boolean netherite) {
        super(properties);
        this.size = size;
        this.refractory = refractory || netherite;
        this.netherite = netherite;
    }

    public boolean netherite() {
        return netherite;
    }

    public CrucibleSize size() {
        return size;
    }

    public boolean refractory() {
        return refractory;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPlaceContext place = new BlockPlaceContext(context);
        BlockPos pos = place.getClickedPos();
        if (!place.canPlace()) return InteractionResult.FAIL;
        BlockState state = size.block().defaultBlockState();
        if (!state.canSurvive(level, pos)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server) {
            ItemStack stack = context.getItemInHand();
            place(server, pos, stack.copyWithCount(1));
            if (context.getPlayer() == null || !context.getPlayer().isCreative()) stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    /** Puts a crucible down as a block (from the hand or from tongs). */
    public static void place(ServerLevel level, BlockPos pos, ItemStack crucible) {
        level.setBlockAndUpdate(pos, Crucibles.size(crucible).block().defaultBlockState());
        if (level.getBlockEntity(pos) instanceof CrucibleBlockEntity entity) entity.setCrucible(crucible);
        level.playSound(null, pos, SoundEvents.DECORATED_POT.placeSound().get().value(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    @SuppressWarnings("deprecation") // still the hook the game calls for item tooltips
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        CrucibleContents c = Crucibles.contents(stack);
        builder.accept(Component.translatable("tooltip.metallurgia.crucible.capacity", c.total(), size.capacity,
                Component.translatable(netherite ? "tooltip.metallurgia.crucible.netherite" : refractory ? "tooltip.metallurgia.crucible.refractory" : "tooltip.metallurgia.crucible.ceramic")).withStyle(ChatFormatting.GRAY));
        if (c.isEmpty()) {
            builder.accept(Component.translatable("tooltip.metallurgia.crucible.empty").withStyle(ChatFormatting.DARK_GRAY));
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (CrucibleContents.Solid solid : c.solids()) counts.merge(solid.stack().getItem().getDescriptionId(), 1, Integer::sum);
        counts.forEach((key, count) -> builder.accept(Component.literal(count + "x ").append(Component.translatable(key)).withStyle(ChatFormatting.GRAY)));
        for (CrucibleContents.Liquid liquid : c.liquid()) {
            builder.accept(Component.translatable("tooltip.metallurgia.crucible.metal", Component.translatable("metal.metallurgia." + liquid.metal().id()), liquid.amount())
                    .withStyle(ChatFormatting.GOLD));
        }
        if (c.cracks() > 0) {
            builder.accept(Component.translatable("tooltip.metallurgia.crucible.cracks", c.cracks(), Crucibles.MAX_CRACKS).withStyle(ChatFormatting.RED));
        }
    }
}
