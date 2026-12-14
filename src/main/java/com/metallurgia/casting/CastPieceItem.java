package com.metallurgia.casting;

import java.util.List;

import com.metallurgia.forging.Temper;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldItem;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * A cold cast piece (blade, tool head, plate...). Metal and shape are stored on the
 * stack, so one item covers every combination. Its name is built from both:
 * "item.metallurgia.cast_piece.shaped" = "%s de %s" -> "Lâmina de Katana de Cobre".
 */
public class CastPieceItem extends Item {
    public CastPieceItem(Properties properties) {
        super(properties);
    }

    /** While tempering, the piece shows its current temper color (mixed with the metal color). */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner,
                              net.minecraft.world.entity.@Nullable EquipmentSlot slot) {
        Long start = stack.get(ModDataComponents.TEMPER_START.get());
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (start == null || metal == null || level.getGameTime() % 10 != 0) return;
        tint(stack, metal, Temper.at(start, level.getGameTime()));
        if (owner instanceof Player player && player.isHolding(held -> held == stack)) { // the color keeps moving: say where it is and how long it has
            int next = Temper.secondsToNext(start, level.getGameTime());
            if (next > 0) player.sendOverlayMessage(Component.translatable("metallurgia.temper.progress", Temper.at(start, level.getGameTime()).displayName(), next));
            else if (Temper.justEnded(start, level.getGameTime())) player.sendOverlayMessage(Component.translatable("metallurgia.temper.last", Temper.at(start, level.getGameTime()).displayName()));
        }
    }

    /** Right-click while tempering: locks the current color. */
    @Override
    public InteractionResult use(Level level, Player player,
                                                     InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Long start = stack.get(ModDataComponents.TEMPER_START.get());
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (start == null || metal == null) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            Temper temper = Temper.at(start, level.getGameTime());
            stack.remove(ModDataComponents.TEMPER_START.get());
            stack.set(ModDataComponents.TEMPER.get(), temper);
            tint(stack, metal, temper);
            level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.3F, 1.8F);
            player.sendOverlayMessage(Component.translatable("metallurgia.temper.locked", temper.displayName()));
        }
        return InteractionResult.SUCCESS;
    }

    private static void tint(ItemStack stack, Metal metal, Temper temper) {
        int r = (((metal.color() >> 16) & 0xFF) + ((temper.color() >> 16) & 0xFF) * 2) / 3;
        int g = (((metal.color() >> 8) & 0xFF) + ((temper.color() >> 8) & 0xFF) * 2) / 3;
        int b = ((metal.color() & 0xFF) + (temper.color() & 0xFF) * 2) / 3;
        int color = (r << 16) | (g << 8) | b;
        var current = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (current != null && current.colors().size() == 1 && current.colors().getFirst() == color) return;
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(), List.of(color)));
    }

    @Override
    public Component getName(ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        ResourceKey<MoldShape> shape = stack.get(ModDataComponents.MOLD_SHAPE.get());
        if (metal == null || shape == null) {
            return super.getName(stack);
        }
        return Component.translatable(getDescriptionId() + ".shaped", MoldItem.shapeName(shape), CastPieces.metalName(metal));
    }
}
