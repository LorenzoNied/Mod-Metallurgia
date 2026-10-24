package com.metallurgia.gametest;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.metallurgia.client.GuideScreen;
import com.metallurgia.furnace.FireboxBlock;
import com.metallurgia.furnace.FurnaceControllerBlock;
import com.metallurgia.furnace.FurnaceStructure;
import com.metallurgia.guide.GuideBookItem;
import com.metallurgia.guide.OpenGuidePayload;
import com.metallurgia.registry.ModBlocks;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Client tests (./gradlew runClientGametest): the real game opens, makes a world, builds the furnace
 * exactly like the manual shows and takes pictures of it and of the manual's pages
 * (build/clientgametest/screenshots). Used to check the book's pictures by eye.
 */
public class ModClientGameTests implements FabricClientGameTest {
    private static final List<String> CHAPTERS = List.of("legendary");

    public ModClientGameTests() {}

    @Override
    public void runTest(ClientGameTestContext context) {
        // Portuguese, like the player.
        CompletableFuture<Void> reload = context.computeOnClient(mc -> {
            mc.options.languageCode = "pt_br";
            mc.getLanguageManager().setSelected("pt_br");
            return mc.reloadResourcePacks();
        });
        context.waitFor(mc -> reload.isDone(), 2400);

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getServer().runCommand("time set day");
            world.getServer().runCommand("weather clear");
            // The 3x3 furnace of the manual, 4 blocks in front (north) of the player.
            String result = world.getServer().computeOnServer(server -> {
                ServerLevel level = server.overworld();
                var player = server.getPlayerList().getPlayers().getFirst();
                BlockPos origin = player.blockPosition().north(6).west(1);
                BlockState bricks = ModBlocks.FURNACE_BRICKS.get().defaultBlockState();
                for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) for (int y = 0; y < 3; y++) {
                    boolean wall = x != 1 || z != 1;
                    level.setBlockAndUpdate(origin.offset(x, y, z), y < 2 && wall ? bricks : Blocks.AIR.defaultBlockState());
                }
                // Front = south side (towards the player): firebox below, controller above, both facing south.
                level.setBlockAndUpdate(origin.offset(1, 0, 2), ModBlocks.FIREBOX.get().defaultBlockState().setValue(FireboxBlock.FACING, Direction.SOUTH));
                BlockPos controller = origin.offset(1, 1, 2);
                level.setBlockAndUpdate(controller, ModBlocks.FURNACE_CONTROLLER.get().defaultBlockState().setValue(FurnaceControllerBlock.FACING, Direction.SOUTH));
                var check = FurnaceStructure.check(level, controller, Direction.SOUTH);
                return check.valid() ? "valid, capacity " + check.capacity() : "INVALID: " + check.error().getString();
            });
            System.out.println("[metallurgia-client-test] furnace like the manual: " + result);
            world.getServer().runCommand("tp @a ~ ~ ~ 180 20");
            context.waitTicks(40);
            context.takeScreenshot("metallurgia_furnace_world");

            // The display blocks in a row, each with an iron sword (to check the items sit right).
            world.getServer().runOnServer(server -> {
                ServerLevel level = server.overworld();
                var player = server.getPlayerList().getPlayers().getFirst();
                BlockPos start = player.blockPosition().north(4).west(4).east(0);
                String[] names = {"oak_wall_mount", "spruce_katana_rack", "dark_oak_armory_rack", "display_case", "stone_pedestal"};
                for (int i = 0; i < names.length; i++) {
                    BlockPos p = start.east(i * 2);
                    var block = com.metallurgia.registry.ModDisplay.BLOCKS.get(names[i]).get();
                    if (i == 0) level.setBlockAndUpdate(p.north(), Blocks.STONE_BRICKS.defaultBlockState());
                    level.setBlockAndUpdate(p, block.defaultBlockState().setValue(com.metallurgia.display.DisplayBlock.FACING, Direction.SOUTH));
                    if (level.getBlockEntity(p) instanceof com.metallurgia.display.DisplayBlockEntity display) {
                        for (int s = 0; s < display.type().slots; s++) display.setItem(s, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                    }
                }
            });
            world.getServer().runCommand("tp  ~ ~ ~ 180 10");
            context.waitTicks(40);
            context.takeScreenshot("metallurgia_display_blocks");

            // Full ignite armor, seen from behind: the fire aura should show.
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var kinds = new com.metallurgia.forging.ForgedKind[]{com.metallurgia.forging.ForgedKind.HELMET, com.metallurgia.forging.ForgedKind.CHESTPLATE,
                        com.metallurgia.forging.ForgedKind.LEGGINGS, com.metallurgia.forging.ForgedKind.BOOTS};
                var slots = new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                        net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
                for (int i = 0; i < 4; i++) {
                    var piece = com.metallurgia.registry.ModItems.FORGED.get(kinds[i]).toStack();
                    com.metallurgia.forging.ForgedStats.apply(piece, kinds[i], com.metallurgia.metal.Metal.IGNITE, 30, false, server.registryAccess());
                    player.setItemSlot(slots[i], piece);
                }
            });
            context.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
            context.waitTicks(40);
            context.takeScreenshot("metallurgia_ignite_aura");
            context.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));

            OpenGuidePayload payload = world.getServer().computeOnServer(server -> GuideBookItem.createPayload(server.overworld()));
            context.setScreen(() -> new GuideScreen(payload));
            context.waitForScreen(GuideScreen.class);
            for (String chapter : CHAPTERS) {
                context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).openChapter(chapter));
                context.waitTicks(5);
                context.takeScreenshot("metallurgia_book_" + chapter + "_1");
                int spreads = chapter.equals("furnace") ? 5 : 2;
                for (int s = 2; s <= spreads; s++) {
                    context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).turnPages(1));
                    context.waitTicks(5);
                    context.takeScreenshot("metallurgia_book_" + chapter + "_" + s);
                }
            }
            context.setScreen(() -> null);
        }
    }
}
