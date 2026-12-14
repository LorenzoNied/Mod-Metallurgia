package com.metallurgia.forging.item;

import java.util.function.Consumer;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.power.LegendaryPowers;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.skill.ToolSkills;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * A forged tool, weapon or armor piece. One item per kind covers every metal: the metal, purity
 * and all the stats are Data Components set when it is assembled (see {@link ForgedStats}).
 * Name: "item.metallurgia.forged_pickaxe.named" = "Picareta de %s" -> "Picareta de Ferro".
 */
public class ForgedItem extends Item {
    private final ForgedKind kind;

    public ForgedItem(Properties properties, ForgedKind kind) {
        super(kind == ForgedKind.LANCE ? NativeLance.configure(properties) : properties);
        this.kind = kind;
    }

    public ForgedKind kind() {
        return kind;
    }

    /** The scepter casts a beam of its element. */
    @Override
    public InteractionResult use(Level level, Player player,
                                                     InteractionHand hand) {
        if (kind == ForgedKind.SCEPTER) return LegendaryPowers.castScepter(level, player, hand, player.getItemInHand(hand));
        // Pickaxe, axe, shovel and hoe: their active skill (stripping, paths and tilling come first, from useOn).
        if (ToolSkills.hasActiveSkill(kind)) return ToolSkills.activate(level, player, hand);
        return super.use(level, player, hand);
    }

    /** A forged tool's active skill ends when its time is up. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner,
                              net.minecraft.world.entity.@org.jspecify.annotations.Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, owner, slot);
        if (ToolSkills.hasActiveSkill(kind)) ToolSkills.expire(level, owner, stack);
    }

    /** Forged tongs holding a crucible set it down on the ground, like the basic tongs. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (kind == ForgedKind.TONGS) return TongsItem.setDown(context);
        return super.useOn(context);
    }

    @Override
    @SuppressWarnings("deprecation") // still the hook the game calls for item tooltips
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> builder, TooltipFlag flag) {
        if (kind == ForgedKind.TONGS) TongsItem.held(stack, builder);
    }

    /** Sword-like weapons sweep (hit enemies around the target), like vanilla swords. */
    @Override
    public Component getName(ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return super.getName(stack);
        return Component.translatable(getDescriptionId() + ".named", CastPieces.metalName(metal));
    }
}
