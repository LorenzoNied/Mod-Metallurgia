package com.metallurgia.gametest;

import java.util.concurrent.atomic.AtomicLong;

import com.metallurgia.combat.CombatServer;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.station.MinigameGuard;
import com.metallurgia.forging.station.MinigameTiming;
import com.metallurgia.forging.station.SharpeningMenu;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The server does not take a modified client's word for it: minigame results that came sooner than a real game allows
 * are cut down, the arm-and-sparks buttons can't be spammed, and a special move can't claim a hold it never had.
 */
@SuppressWarnings("removal") // makeMockServerPlayerInLevel: no replacement yet that puts the mock player in the level
public class SecurityGameTests {

    /** The guard's rules, on a clock the test moves by hand. */
    @GameTest
    public void minigameGuardPace(GameTestHelper helper) {
        AtomicLong now = new AtomicLong(1000);
        MinigameGuard guard = new MinigameGuard(now::get);
        helper.assertTrue(guard.capGrowth(100, MinigameTiming.SHARPEN_EDGE_PER_TICK) <= 2, "A full edge at once is cut down to one tick's worth");
        helper.assertFalse(guard.playedFor(MinigameTiming.fastestCutMillis()), "A cut can't be finished at once");
        helper.assertTrue(guard.share(1000) == 0F, "No circle can be struck at once");
        helper.assertTrue(guard.cosmetic() && !guard.cosmetic(), "The arm moves once, not twice in a row");
        now.addAndGet(MinigameTiming.fastestCutMillis());
        helper.assertTrue(guard.capGrowth(100, MinigameTiming.SHARPEN_EDGE_PER_TICK) == 100, "After a real game, a full edge is kept");
        helper.assertTrue(guard.playedFor(MinigameTiming.fastestCutMillis()), "After a real game, the cut counts");
        helper.assertTrue(guard.share(1000) == 1F && guard.cosmetic(), "The time allows the circles, and the arm moves again");

        // Rhythm: an honest smith striking at the circles' pace keeps every perfect strike...
        MinigameGuard honest = new MinigameGuard(now::get);
        int perfect = 0;
        for (int i = 0; i < 10; i++) {
            now.addAndGet(1000);
            if (honest.beat(2, 1000, 300) == 2) perfect++;
        }
        helper.assertTrue(perfect == 10, "Honest strikes all count, got " + perfect);
        // ...a client spamming perfect strikes 5 times a second keeps only what the pace allows.
        MinigameGuard spam = new MinigameGuard(now::get);
        int hits = 0;
        for (int i = 0; i < 20; i++) {
            now.addAndGet(200);
            if (spam.beat(2, 1000, 300) == 2) hits++;
        }
        helper.assertTrue(hits <= 5, "4 seconds of spam: at most 4 perfect strikes (+ a burst), got " + hits);
        helper.assertTrue(spam.beat(2, 1000, 300) == -1, "Right after, even a miss is too soon");

        // The fastest honest strike is never instant, for any metal and any smith.
        for (int tier = 1; tier <= 5; tier++) {
            for (int skill : new int[]{1, 25, 50}) {
                helper.assertTrue(MinigameTiming.anvilFastestHit(tier, 1F, 1.5F, skill) > 200, "Anvil pace, tier " + tier + " level " + skill);
                helper.assertTrue(MinigameTiming.benchFastestCircle(tier, 2F, 0.5F) > 200, "Bench pace, tier " + tier);
            }
        }
        helper.succeed();
    }

    /** A client that sends a perfect edge the moment the grindstone opens gets only what one tick could grind. */
    @GameTest
    public void instantSharpeningIsCut(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.GRINDSTONE);
        BlockPos grindstone = helper.absolutePos(new BlockPos(1, 1, 1));
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 stand = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 2)));
        player.snapTo(stand.x, stand.y, stand.z, 0, 0);
        ItemStack katana = ModItems.FORGED.get(ForgedKind.KATANA).toStack();
        ForgedStats.apply(katana, ForgedKind.KATANA, Metal.IRON, 30, false, helper.getLevel().registryAccess());
        player.setItemInHand(InteractionHand.MAIN_HAND, katana);
        SharpeningMenu menu = new SharpeningMenu(1, player.getInventory(), InteractionHand.MAIN_HAND, grindstone);
        helper.assertTrue(menu.stillValid(player), "The grindstone is there and near");
        menu.clickMenuButton(player, 100);
        Integer edge = player.getItemInHand(InteractionHand.MAIN_HAND).get(ModDataComponents.EDGE.get());
        helper.assertTrue(edge == null, "An instant 100% edge is cut down below the least edge, got " + edge);
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.succeed();
    }

    /** A special move can't claim a longer hold than the time since the release before. */
    @GameTest
    public void specialMoveHoldIsReal(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        helper.assertTrue(CombatServer.honestHold(player, CombatServer.CHARGED) == CombatServer.CHARGED, "The first release is taken as sent");
        int second = CombatServer.honestHold(player, CombatServer.CHARGED);
        helper.assertTrue(second < CombatServer.HOLD, "A charged release right after another is cut down, got " + second);
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.succeed();
    }
}
