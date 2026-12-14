package com.metallurgia.forging.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.skill.Element;
import com.metallurgia.skill.ElementEffects;
import com.metallurgia.skill.SkillEffectEntity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A forged bow: like the vanilla bow, but its metal makes it draw faster and shoot harder (see {@link ForgedBows}). */
public class ForgedBowItem extends BowItem {
    public ForgedBowItem(Properties properties) {
        super(properties);
    }

    /** Ticks of drawing for the charged magic shot (a magic circle forms in front of the archer). */
    public static final int CHARGE_TICKS = 60;
    private static final Map<UUID, SkillEffectEntity> CIRCLES = new HashMap<>();

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTime) {
        super.onUseTick(level, entity, stack, remainingTime);
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)) return;
        if (player.getCooldowns().isOnCooldown(stack)) return;
        int used = getUseDuration(stack, entity) - remainingTime;
        if (used == CHARGE_TICKS) {
            var element = Element.of(stack.get(ModDataComponents.CAST_METAL.get()));
            CIRCLES.put(player.getUUID(), SkillEffectEntity.circleFor(server, player, 1.6F, element.color, 72000));
            server.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        int duration = getUseDuration(stack, entity);
        var circle = CIRCLES.remove(entity.getUUID());
        if (circle != null) circle.discard();
        if (circle != null && level instanceof ServerLevel server && entity instanceof Player player
                && duration - remainingTime >= CHARGE_TICKS) {
            // The charged shot of the bow's element (no arrow used), then the bow rests.
            var metal = stack.get(ModDataComponents.CAST_METAL.get());
            float damage = 6 * ForgedBows.power(stack, level);
            ElementEffects.chargedShot(server, player, Element.of(metal), damage, metal);
            player.getCooldowns().addCooldown(stack, 160);
            stack.hurtAndBreak(2, player, EquipmentSlot.MAINHAND);
            return true;
        }
        return super.releaseUsing(stack, level, entity, ForgedBows.fasterRemaining(duration, remainingTime, ForgedBows.drawSpeed(stack, level)));
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack projectile, boolean isCrit) {
        return ForgedBows.boost(super.createProjectile(level, shooter, weapon, projectile, isCrit), weapon, level);
    }

    @Override
    public Component getName(ItemStack stack) {
        return ForgedBows.name(stack, getDescriptionId(), super.getName(stack));
    }
}
