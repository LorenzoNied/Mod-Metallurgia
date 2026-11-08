package com.metallurgia.forging;

import com.metallurgia.Metallurgia;
import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/**
 * The player's smithing skill, level 1 to {@link #MAX_LEVEL}, saved on the player (kept on death).
 * Experience: +1 for a good strike, +2 for a perfect one, and for every item assembled
 * 10 per metal level (+15 excellent, +30 masterwork).
 * <p>
 * Every level: +0.5% to all stats of the items you forge and a slightly wider anvil zone.
 * Every 10 levels a bonus: 10 - repairs sometimes use no nugget (25%); 20 - +1 purity on perfect
 * strikes; 30 - critical strikes (15%: double purity); 40 - +10% durability on forged items;
 * 50 - grandmaster: another +1 purity on perfect strikes.
 */
public final class SmithSkill {
    public static final int MAX_LEVEL = 50;

    public static final AttachmentType<Integer> XP = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "smith_xp"), builder -> builder.persistent(Codec.INT).copyOnDeath());

    /** Experience needed to go from this level to the next one. */
    /** From this level on, each level eases the anvil a little (see anvilZone and anvilSpeed). */
    public static final int ANVIL_EASE_FROM = 5;

    /** The anvil's hit zone grows 2% a level from level 5 (level 50: +90%). */
    public static float anvilZone(int level) {
        return 1F + 0.02F * Math.max(0, level - ANVIL_EASE_FROM);
    }

    /** The anvil's marker slows 1% a level from level 5 (level 50: 45% slower). */
    public static float anvilSpeed(int level) {
        return 1F - 0.01F * Math.max(0, level - ANVIL_EASE_FROM);
    }

    /** How much wider the good zone is when assembling: the smith's level as on the anvil, and the hammer counts double. */
    public static float benchZone(int level, SmithHammerItem.Bonus hammer) {
        return anvilZone(level) * (1F + 2F * hammer.zone());
    }

    /** How much slower assembling goes (under 1 = slower): the smith's level as on the anvil, and the hammer counts double. */
    public static float benchSpeed(int level, SmithHammerItem.Bonus hammer) {
        return anvilSpeed(level) * Math.max(0.2F, 1F - 2F * (1F - hammer.speed()));
    }

    public static int xpForNext(int level) {
        return 30 + 10 * level;
    }

    public static int xp(Player player) {
        return player.getAttachedOrElse(XP, 0);
    }

    public static int level(Player player) {
        return levelOf(xp(player));
    }

    public static int levelOf(int xp) {
        int level = 1;
        while (level < MAX_LEVEL && xp >= xpForNext(level)) {
            xp -= xpForNext(level);
            level++;
        }
        return level;
    }

    /** Progress towards the next level, 0-1000. */
    public static int progress(Player player) {
        int xp = xp(player), level = 1;
        while (level < MAX_LEVEL && xp >= xpForNext(level)) {
            xp -= xpForNext(level);
            level++;
        }
        return level >= MAX_LEVEL ? 1000 : xp * 1000 / xpForNext(level);
    }

    public static void addXp(Player player, int amount) {
        if (amount <= 0 || player.level().isClientSide()) return;
        int before = level(player);
        player.setAttached(XP, xp(player) + amount);
        int after = level(player);
        if (after > before && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable("metallurgia.skill.level_up", after).withStyle(ChatFormatting.GOLD));
            if (after % 10 == 0) serverPlayer.sendSystemMessage(Component.translatable("metallurgia.skill.perk." + after).withStyle(ChatFormatting.YELLOW));
            serverPlayer.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.4F);
        }
    }

    /** Legendary metals can only be worked by a smith of at least this level. */
    public static final int LEGENDARY_LEVEL = 30;

    public static boolean canWork(Player player, com.metallurgia.metal.Metal metal) {
        return metal == null || !metal.isLegendary() || player.isCreative() || level(player) >= requiredLevel(metal);
    }

    /** Smith level a metal needs: legendary metals 30, fusions 40. */
    public static int requiredLevel(com.metallurgia.metal.Metal metal) {
        return Fusions.isFusion(metal) ? Fusions.SMITH_LEVEL : LEGENDARY_LEVEL;
    }

    /** Extra stat multiplier for items this smith forges (+0.5% per level above 1). */
    public static double statBonus(int level) {
        return 0.005 * (level - 1);
    }

    /** Extra width of the anvil's target zone (+0.4% per level). */
    public static float zoneBonus(int level) {
        return 0.004F * (level - 1);
    }

    /** Extra purity on perfect strikes: +1 from level 20, +2 at level 50. */
    public static int perfectBonus(int level) {
        return (level >= 20 ? 1 : 0) + (level >= 50 ? 1 : 0);
    }

    /** Experience for assembling an item of this metal level and quality. */
    public static int assemblyXp(int metalLevel, Quality quality) {
        return 10 * metalLevel + (quality == Quality.MASTERWORK ? 30 : quality == Quality.EXCELLENT ? 15 : 0);
    }

    private SmithSkill() {}
}
