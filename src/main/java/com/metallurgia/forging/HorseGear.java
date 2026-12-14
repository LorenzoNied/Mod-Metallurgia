package com.metallurgia.forging;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;

/**
 * Horseshoes: right-click a horse (or donkey, mule...) with forged horseshoes to nail them on.
 * The horse runs faster for good: +4% plus 2% per metal level (1 to 5), plus the quality bonus.
 * New horseshoes replace the old ones.
 */
public final class HorseGear {
    private static final Identifier HORSESHOES = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "horseshoes");

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!(entity instanceof AbstractHorse horse) || !(stack.getItem() instanceof ForgedItem forged) || forged.kind() != ForgedKind.HORSESHOES) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel serverLevel) {
                Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
                AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
                if (metal == null || speed == null) return InteractionResult.PASS;
                double bonus = speedBonus(stack, serverLevel);
                speed.removeModifier(HORSESHOES);
                speed.addPermanentModifier(new AttributeModifier(HORSESHOES, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                if (!player.isCreative()) stack.shrink(1);
                serverLevel.playSound(null, horse.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.5F, 1.6F);
                player.sendOverlayMessage(Component.translatable("metallurgia.horseshoes.applied", CastPieces.metalName(metal), Math.round(bonus * 100)));
            }
            return InteractionResult.SUCCESS;
        });
    }

    public static double speedBonus(ItemStack horseshoes, ServerLevel level) {
        Metal metal = horseshoes.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 0;
        int purity = horseshoes.getOrDefault(ModDataComponents.PURITY.get(), 0);
        return (0.04 + 0.02 * ForgedStats.metalLevel(level.registryAccess(), metal)) * (1 + Quality.of(purity).statBonus());
    }

    private HorseGear() {}
}
