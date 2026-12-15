package com.metallurgia.forging;

import java.util.HashMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.forging.item.ForgedBowItem;
import com.metallurgia.forging.item.ForgedCrossbowItem;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.forging.station.BenchStation;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The player's crafts ({@link Craft}): weaponsmith, armorsmith, bowyer, sharpener and lapidary, each with its own level
 * 1 to {@link #MAX_LEVEL}, saved on the player (kept on death). Mistakes teach too, a little. A smith's experience: +1 for a miss, +2 for a good strike, +3 for a
 * perfect one (in the craft of the piece on the anvil), and for every item assembled 10 per metal level (+15 excellent,
 * +30 masterwork) in the craft of its bench. The sharpener learns at the grindstone, the lapidary at the Lapidary Table.
 * <p>
 * Every level: +0.5% to all stats of the items you forge. From level 25 the anvil also gets a little easier.
 * Every 10 levels a bonus: 10 - repairs sometimes use no nugget (25%); 20 - +1 purity on perfect
 * strikes; 30 - critical strikes (15%: double purity); 40 - +10% durability on forged items;
 * 50 - grandmaster: another +1 purity on perfect strikes.
 */
public final class SmithSkill {
    public static final int MAX_LEVEL = 50;

    /**
     * Registers the crafts' attachments now, while the game starts. A world's saved player data naming an attachment
     * not registered yet is dropped as it loads: the levels were lost on every reload when this class was only
     * loaded later, by the first strike or book.
     */
    public static void register() {}

    /** The smith's title, from their best craft's level: a new one every 10 levels (the book's last page shows it). */
    public enum Rank {
        BRONZE("bronze", 1), SILVER("silver", 10), GOLD("gold", 20), MITHRIL("mithril", 30), ADAMANTITE("adamantite", 40), GRANDMASTER("grandmaster", MAX_LEVEL);

        public final String id;
        /** The first level with this title. */
        public final int from;

        Rank(String id, int from) {
            this.id = id;
            this.from = from;
        }

        public Component displayName() {
            return Component.translatable("metallurgia.rank." + id);
        }

        /** The last level with this title. */
        public int to() {
            Rank next = next();
            return next == null ? MAX_LEVEL : next.from - 1;
        }

        public @Nullable Rank next() {
            return ordinal() + 1 < values().length ? values()[ordinal() + 1] : null;
        }

        public static Rank of(int level) {
            Rank rank = BRONZE;
            for (Rank r : values()) if (level >= r.from) rank = r;
            return rank;
        }
    }

    /** The old single smithing skill: kept registered so old saves load quietly; no longer used (every craft starts at 1). */
    public static final AttachmentType<Integer> XP = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "smith_xp"), builder -> builder.persistent(Codec.INT).copyOnDeath());

    /** The crafts a player can learn. */
    public enum Craft {
        WEAPONS("weaponsmith"), ARMOR("armorsmith"), ARCHERY("bowyer"), SHARPENING("sharpener"), LAPIDARY("lapidary");

        public final String id;

        Craft(String id) {
            this.id = id;
        }

        public Component displayName() {
            return Component.translatable("metallurgia.craft." + id);
        }

        /** The three smithing crafts get the perks every 10 levels. */
        public boolean smithing() {
            return this == WEAPONS || this == ARMOR || this == ARCHERY;
        }

        /** The craft of a bench: weapons and tools, armor, or bows. */
        public static Craft of(BenchStation station) {
            return switch (station) {
                case WEAPONS -> WEAPONS;
                case ARMOR -> ARMOR;
                case ARCHERY -> ARCHERY;
            };
        }

        /** The craft that beats this piece on the anvil: by its mold (plates and rings: armor; bow limbs: bows), or, for a finished item, by its bench. */
        public static Craft ofPiece(ItemStack piece) {
            if (piece.getItem() instanceof ForgedItem || piece.getItem() instanceof ForgedBowItem || piece.getItem() instanceof ForgedCrossbowItem
                    || piece.getItem() instanceof AccessoryItem) {
                return of(BenchStation.of(piece.getItem()));
            }
            var shape = piece.get(ModDataComponents.MOLD_SHAPE.get());
            return switch (shape == null ? "" : shape.identifier().getPath()) {
                case "plate", "rings", "chain_link", "clasp" -> ARMOR;
                case "bow_limb" -> ARCHERY;
                default -> WEAPONS;
            };
        }
    }

    public static final AttachmentType<Map<String, Integer>> CRAFTS = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "crafts"), builder -> builder
                    .persistent(Codec.unboundedMap(Codec.STRING, Codec.INT)).copyOnDeath()
                    .syncWith(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8,
                            ByteBufCodecs.VAR_INT), AttachmentSyncPredicate.targetOnly()));

    /** Experience needed to go from this level to the next one. */
    /** From this level on, each level eases the anvil a little (see anvilZone and anvilSpeed). */
    public static final int ANVIL_EASE_FROM = 25;

    /** The anvil's hit zone grows 2% a level from level 25 (level 50: +50%). */
    public static float anvilZone(int level) {
        return 1F + 0.02F * Math.max(0, level - ANVIL_EASE_FROM);
    }

    /** The anvil's marker slows 1% a level from level 25 (level 50: 25% slower). */
    public static float anvilSpeed(int level) {
        return 1F - 0.01F * Math.max(0, level - ANVIL_EASE_FROM);
    }

    /**
     * How much a skilled smith is eased from level 1 on (0 at level 1, 0.5 at level 50): the pause before the next circle
     * is that much shorter, and a piece on the anvil cools that much slower (each strike and while waiting).
     */
    public static float ease(int level) {
        return 0.5F * (Math.max(1, Math.min(MAX_LEVEL, level)) - 1) / (MAX_LEVEL - 1);
    }

    /** How much wider the good zone is when assembling: the smith's level and the hammer, as on the anvil. */
    public static float benchZone(int level, SmithHammerItem.Bonus hammer) {
        return anvilZone(level) * (1F + hammer.zone());
    }

    /** How much slower assembling goes (under 1 = slower): the smith's level and the hammer, as on the anvil. */
    public static float benchSpeed(int level, SmithHammerItem.Bonus hammer) {
        return anvilSpeed(level) * hammer.speed();
    }

    public static int xpForNext(int level) {
        return 30 + 10 * level;
    }

    public static int xp(Player player, Craft craft) {
        return player.getAttachedOrElse(CRAFTS, Map.of()).getOrDefault(craft.id, 0);
    }

    public static int level(Player player, Craft craft) {
        return levelOf(xp(player, craft));
    }

    /** The player's best craft level (the book's notes open with it). */
    public static int highest(Player player) {
        int best = 1;
        for (Craft craft : Craft.values()) best = Math.max(best, level(player, craft));
        return best;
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
    public static int progress(Player player, Craft craft) {
        int xp = xp(player, craft), level = 1;
        while (level < MAX_LEVEL && xp >= xpForNext(level)) {
            xp -= xpForNext(level);
            level++;
        }
        return level >= MAX_LEVEL ? 1000 : xp * 1000 / xpForNext(level);
    }

    public static void addXp(Player player, Craft craft, int amount) {
        if (amount <= 0 || player.level().isClientSide()) return;
        int before = level(player, craft);
        Map<String, Integer> all = new HashMap<>(player.getAttachedOrElse(CRAFTS, Map.of()));
        all.merge(craft.id, amount, Integer::sum);
        player.setAttached(CRAFTS, all);
        int after = level(player, craft);
        if (after > before && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable("metallurgia.skill.level_up", craft.displayName(), after).withStyle(ChatFormatting.GOLD));
            if (after % 10 == 0 && craft.smithing()) serverPlayer.sendSystemMessage(Component.translatable("metallurgia.skill.perk." + after).withStyle(ChatFormatting.YELLOW));
            Achievements.onLevel(serverPlayer, craft, after);
            serverPlayer.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.4F);
        }
    }

    /** Legendary metals can only be worked by a smith of at least this level. */
    public static final int LEGENDARY_LEVEL = 30;

    public static boolean canWork(Player player, Craft craft, Metal metal) {
        return metal == null || player.isCreative() || level(player, craft) >= requiredLevel(metal);
    }

    /** Smith level a metal needs: Nether metals 15 (1-3), 20 (4-7) or 25 (8-10), End metals 25 (1-4) or 30 (5-8), legendary metals 30, fusions 40; 0 for the others. */
    public static int requiredLevel(Metal metal) {
        if (metal.isNether()) return metal.netherRank() <= 3 ? 15 : metal.netherRank() <= 7 ? 20 : 25;
        if (metal.isEnd()) return metal.endRank() <= 4 ? 25 : LEGENDARY_LEVEL;
        if (!metal.isLegendary()) return 0;
        return Fusions.isFusion(metal) ? Fusions.SMITH_LEVEL : LEGENDARY_LEVEL;
    }

    /** Extra stat multiplier for items this smith forges (+0.5% per level above 1). */
    public static double statBonus(int level) {
        return 0.005 * (level - 1);
    }

    /** Extra width of the anvil's target zone (+0.4% per level from level 25). */
    public static float zoneBonus(int level) {
        return 0.004F * Math.max(0, level - ANVIL_EASE_FROM);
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
