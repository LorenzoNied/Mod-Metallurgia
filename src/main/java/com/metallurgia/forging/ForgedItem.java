package com.metallurgia.forging;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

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
    public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player,
                                                     net.minecraft.world.InteractionHand hand) {
        if (kind == ForgedKind.SCEPTER) return LegendaryPowers.castScepter(level, player, hand, player.getItemInHand(hand));
        // Pickaxe, axe, shovel and hoe: their active skill (stripping, paths and tilling come first, from useOn).
        if (com.metallurgia.skill.ToolSkills.hasActiveSkill(kind)) return com.metallurgia.skill.ToolSkills.activate(level, player, hand);
        return super.use(level, player, hand);
    }

    /** A forged tool's active skill ends when its time is up. */
    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity owner,
                              net.minecraft.world.entity.@org.jspecify.annotations.Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, owner, slot);
        if (com.metallurgia.skill.ToolSkills.hasActiveSkill(kind)) com.metallurgia.skill.ToolSkills.expire(level, owner, stack);
    }

    /** Forged tongs holding a crucible set it down on the ground, like the basic tongs. */
    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        if (kind == ForgedKind.TONGS) return com.metallurgia.casting.TongsItem.setDown(context);
        return super.useOn(context);
    }

    @Override
    @SuppressWarnings("deprecation") // still the hook the game calls for item tooltips
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> builder, net.minecraft.world.item.TooltipFlag flag) {
        if (kind == ForgedKind.TONGS) com.metallurgia.casting.TongsItem.held(stack, builder);
    }

    /** Sword-like weapons sweep (hit enemies around the target), like vanilla swords. */
    @Override
    public Component getName(ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return super.getName(stack);
        return Component.translatable(getDescriptionId() + ".named", CastPieces.metalName(metal));
    }
}
