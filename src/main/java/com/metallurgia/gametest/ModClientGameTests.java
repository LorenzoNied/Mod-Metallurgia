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
    private static final List<String> CHAPTERS = List.of("display");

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
                // Shield mount and a dressed mannequin next to them.
                BlockPos shieldPos = start.east(10);
                level.setBlockAndUpdate(shieldPos.north(), Blocks.STONE_BRICKS.defaultBlockState());
                level.setBlockAndUpdate(shieldPos, com.metallurgia.registry.ModDisplay.BLOCKS.get("oak_shield_mount").get().defaultBlockState()
                        .setValue(com.metallurgia.display.DisplayBlock.FACING, Direction.SOUTH));
                if (level.getBlockEntity(shieldPos) instanceof com.metallurgia.display.DisplayBlockEntity display) display.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD));
                // Three wall banners (cobalt, ignite, solarite) to the left of the shield mount.
                com.metallurgia.metal.Metal[] banners = {com.metallurgia.metal.Metal.COBALT, com.metallurgia.metal.Metal.IGNITE, com.metallurgia.metal.Metal.SOLARITE};
                for (int b = 0; b < banners.length; b++) {
                    BlockPos bannerPos = shieldPos.west(b + 1);
                    level.setBlockAndUpdate(bannerPos.north(), Blocks.STONE_BRICKS.defaultBlockState());
                    level.setBlockAndUpdate(bannerPos, com.metallurgia.registry.ModDecor.TAPESTRIES.get(banners[b]).get().defaultBlockState()
                            .setValue(com.metallurgia.display.TapestryBlock.FACING, Direction.SOUTH));
                }
                // The interactive bench with a blade, a guard and leather on it, next to the shield mount.
                BlockPos benchPos = shieldPos.east(2);
                level.setBlockAndUpdate(benchPos, ModBlocks.SMITHING_BENCH.get().defaultBlockState());
                if (level.getBlockEntity(benchPos) instanceof com.metallurgia.forging.SmithingBenchBlockEntity bench) {
                    bench.addPart(com.metallurgia.casting.CastPieces.cold(com.metallurgia.metal.Metal.IRON, com.metallurgia.registry.ModRegistries.shapeKey("longsword_blade")));
                    bench.addPart(com.metallurgia.casting.CastPieces.cold(com.metallurgia.metal.Metal.COPPER, com.metallurgia.registry.ModRegistries.shapeKey("guard")));
                    bench.addPart(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER));
                }
                // Mechanism: a water wheel in water turning a shaft, two meshing cogwheels and a blower.
                BlockPos wheelPos = shieldPos.east(8).above();
                var kinds = com.metallurgia.registry.ModBlocks.KINETIC;
                var axisZ = net.minecraft.core.Direction.Axis.Z;
                level.setBlockAndUpdate(wheelPos.below(), Blocks.WATER.defaultBlockState());
                level.setBlockAndUpdate(wheelPos, kinds.get(com.metallurgia.kinetic.KineticBlock.Kind.WATER_WHEEL).get().defaultBlockState().setValue(com.metallurgia.kinetic.KineticBlock.AXIS, axisZ));
                level.setBlockAndUpdate(wheelPos.north(), kinds.get(com.metallurgia.kinetic.KineticBlock.Kind.SHAFT).get().defaultBlockState().setValue(com.metallurgia.kinetic.KineticBlock.AXIS, axisZ));
                level.setBlockAndUpdate(wheelPos.north(2), kinds.get(com.metallurgia.kinetic.KineticBlock.Kind.COGWHEEL).get().defaultBlockState().setValue(com.metallurgia.kinetic.KineticBlock.AXIS, axisZ));
                level.setBlockAndUpdate(wheelPos.north(2).above(), kinds.get(com.metallurgia.kinetic.KineticBlock.Kind.COGWHEEL).get().defaultBlockState().setValue(com.metallurgia.kinetic.KineticBlock.AXIS, axisZ));
                level.setBlockAndUpdate(wheelPos.north(3), ModBlocks.BLOWER.get().defaultBlockState());
                level.setBlockAndUpdate(wheelPos.east(3), kinds.get(com.metallurgia.kinetic.KineticBlock.Kind.LARGE_COGWHEEL).get().defaultBlockState().setValue(com.metallurgia.kinetic.KineticBlock.AXIS, axisZ));
                level.setBlockAndUpdate(wheelPos.east(5), kinds.get(com.metallurgia.kinetic.KineticBlock.Kind.WINDMILL).get().defaultBlockState().setValue(com.metallurgia.kinetic.KineticBlock.AXIS, axisZ));
                level.setBlockAndUpdate(wheelPos.east(3).south(), kinds.get(com.metallurgia.kinetic.KineticBlock.Kind.GEARBOX).get().defaultBlockState());
                level.setBlockAndUpdate(wheelPos.east(4).south(), kinds.get(com.metallurgia.kinetic.KineticBlock.Kind.CLUTCH).get().defaultBlockState().setValue(com.metallurgia.kinetic.KineticBlock.AXIS, net.minecraft.core.Direction.Axis.X));
                // An ingot shelf with 13 mixed ingots (the top board half full), past the bench.
                BlockPos shelfPos = shieldPos.east(4);
                level.setBlockAndUpdate(shelfPos, com.metallurgia.registry.ModDisplay.BLOCKS.get("oak_ingot_shelf").get().defaultBlockState()
                        .setValue(com.metallurgia.display.DisplayBlock.FACING, Direction.SOUTH));
                if (level.getBlockEntity(shelfPos) instanceof com.metallurgia.display.DisplayBlockEntity shelf) {
                    com.metallurgia.metal.Metal[] ingots = {com.metallurgia.metal.Metal.COBALT, com.metallurgia.metal.Metal.IGNITE, com.metallurgia.metal.Metal.SILVER, com.metallurgia.metal.Metal.BRONZE};
                    for (int s = 0; s < 13; s++) shelf.setItem(s, new net.minecraft.world.item.ItemStack(com.metallurgia.registry.ModItems.INGOTS.get(ingots[s % ingots.length]).get()));
                }
                var stand = net.minecraft.world.entity.EntityTypes.ARMOR_STAND.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                stand.snapTo(start.getX() - 1.5, start.getY(), start.getZ() + 0.5, 0, 0); // faces south, towards the camera
                stand.setShowArms(true);
                stand.setRightArmPose(com.metallurgia.display.MannequinItem.RIGHT_ARM);
                stand.setLeftArmPose(com.metallurgia.display.MannequinItem.LEFT_ARM);
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE));
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_LEGGINGS));
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                level.addFreshEntity(stand);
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
            // Close-ups: the dressed mannequin, then the shield mount.
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var stand = server.overworld().getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class, player.getBoundingBox().inflate(20)).getFirst();
                player.teleportTo(server.overworld(), stand.getX(), stand.getY() + 0.2, stand.getZ() + 2.3, java.util.Set.of(), 180, 10, false);
            });
            context.waitTicks(30);
            context.takeScreenshot("metallurgia_mannequin");
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var stand = server.overworld().getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class, player.getBoundingBox().inflate(20)).getFirst();
                player.teleportTo(server.overworld(), stand.getX() + 10.5, stand.getY(), stand.getZ() + 3.0, java.util.Set.of(), 180, 15, false);
            });
            context.waitTicks(30);
            context.takeScreenshot("metallurgia_shield_mount");
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var stand = server.overworld().getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class, player.getBoundingBox().inflate(30)).getFirst();
                player.teleportTo(server.overworld(), stand.getX() + 16.0, stand.getY() - 0.2, stand.getZ() + 1.6, java.util.Set.of(), 180, 25, false);
            });
            context.waitTicks(30);
            context.takeScreenshot("metallurgia_ingot_shelf");
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var stand = server.overworld().getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class, player.getBoundingBox().inflate(30)).getFirst();
                player.teleportTo(server.overworld(), stand.getX() + 22.0, stand.getY() + 1.5, stand.getZ() + 6.5, java.util.Set.of(), 180, 15, false);
            });
            context.waitTicks(40);
            context.takeScreenshot("metallurgia_mechanism");
            // Skill effects in front of the camera: a fire magic circle, an earth shockwave ring, a light beam and a shadow orb.
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var level = server.overworld();
                var look = player.getLookAngle();
                var base = player.position().add(look.x * 5, 0, look.z * 5);
                com.metallurgia.skill.SkillEffectEntity.spawn(level, com.metallurgia.skill.SkillEffectEntity.Shape.CIRCLE, base.add(-1.5, 2, 0), player.getYRot() + 180, 0, 2.5F, 0, com.metallurgia.skill.Element.FIRE.color, 200);
                com.metallurgia.skill.SkillEffectEntity.spawn(level, com.metallurgia.skill.SkillEffectEntity.Shape.RING, base.add(1.5, 0.1, 0), 0, 0, 4F, 0, com.metallurgia.skill.Element.EARTH.color, 400);
                com.metallurgia.skill.SkillEffectEntity.spawn(level, com.metallurgia.skill.SkillEffectEntity.Shape.BEAM, base.add(-4, 1, 0), player.getYRot() + 90, 0, 0.6F, 8, com.metallurgia.skill.Element.LIGHT.color, 400);
                com.metallurgia.skill.SkillEffectEntity.spawn(level, com.metallurgia.skill.SkillEffectEntity.Shape.ORB, base.add(2.5, 2.2, 0), 0, 0, 1.5F, 0, com.metallurgia.skill.Element.SHADOW.color, 400);
            });
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_skill_effects");
            // Combat animations: the player holds a sword and each animation is caught halfway, seen from the front.
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var sword = com.metallurgia.registry.ModItems.FORGED.get(com.metallurgia.forging.ForgedKind.LONGSWORD).toStack();
                com.metallurgia.forging.ForgedStats.apply(sword, com.metallurgia.forging.ForgedKind.LONGSWORD, com.metallurgia.metal.Metal.IRON, 30, false, server.registryAccess());
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, sword);
                player.teleportTo(server.overworld(), player.getX(), player.getY(), player.getZ() + 30, java.util.Set.of(), 0, 0, false);
            });
            context.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(20);
            String[][] poses = {{"sword_1", "0.36"}, {"sword_1", "0.56"}, {"sword_2", "0.56"}, {"sword_3", "0.5"}, {"katana_draw", "0.5"}, {"greatsword_3", "0.35"},
                    {"greatsword_3", "0.6"}, {"thrust_check", "0"}, {"spear_1", "0.55"}, {"heavy_3", "0.62"}, {"roll_forward", "0.4"}, {"roll_left", "0.45"},
                    {"guard_one", "0.2"}, {"parry", "0.4"}, {"charge_two", "0.2"}, {"idle_aggressive_katana", "0.2"}, {"idle_aggressive_heavy", "0.2"}, {"special_slam", "0.38"}, {"air_slam", "0.3"}, {"dash_slash", "0.5"}};
            for (String[] pose : poses) {
                String name = pose[0].equals("thrust_check") ? "rapier_4" : pose[0];
                float at = pose[0].equals("thrust_check") ? 0.55F : Float.parseFloat(pose[1]);
                context.runOnClient(mc -> {
                    var id = net.minecraft.resources.Identifier.fromNamespaceAndPath("metallurgia_combat", name);
                    var animation = com.metallurgia.combat.client.anim.Animations.get(id);
                    if (animation != null && animation.loop) com.metallurgia.combat.client.anim.Animator.loop(mc.player.getId(), id);
                    else com.metallurgia.combat.client.anim.Animator.play(mc.player.getId(), id, 100);
                });
                context.waitTicks(Math.max(1, Math.round(at * 100)));
                context.takeScreenshot("metallurgia_pose_" + name + "_" + Math.round(at * 100));
                context.runOnClient(mc -> com.metallurgia.combat.client.anim.Animator.loop(mc.player.getId(), null));
                context.waitTicks(Math.max(1, 100 - Math.round(at * 100)) + 2);
            }
            // First person, halfway through a slash.
            context.runOnClient(mc -> {
                mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                com.metallurgia.combat.client.anim.Animator.play(mc.player.getId(), net.minecraft.resources.Identifier.fromNamespaceAndPath("metallurgia_combat", "sword_1"), 100);
            });
            context.waitTicks(36);
            context.takeScreenshot("metallurgia_pose_first_person_windup");
            context.waitTicks(14);
            context.takeScreenshot("metallurgia_pose_first_person_strike");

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
            // Accessories, two at a time (the 2 slots), seen from behind with the ignite armor on.
            var effects = com.metallurgia.accessory.AccessoryEffect.values();
            world.getServer().runOnServer(server -> { // out on the open grass, facing away from the display blocks
                var player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(server.overworld(), player.getX(), player.getY(), player.getZ() + 14, java.util.Set.of(), 0, 8, false);
            });
            for (int e = 0; e < effects.length; e++) {
                var first = effects[e];
                var second = effects[e];
                world.getServer().runOnServer(server -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    com.metallurgia.accessory.Accessories.setWorn(player, 0, com.metallurgia.registry.ModItems.ACCESSORIES.get(first).toStack());
                    com.metallurgia.accessory.Accessories.setWorn(player, 1, com.metallurgia.registry.ModItems.ACCESSORIES.get(second).toStack());
                });
                context.waitTicks(25);
                context.takeScreenshot("metallurgia_accessory_" + first.id);
            }
            context.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
            context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_accessory_slots");
            context.setScreen(() -> null);
            context.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));

            // Creative inventory: putting an accessory in its slot must reach the server (menu slot 46).
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                com.metallurgia.accessory.Accessories.setWorn(player, 0, net.minecraft.world.item.ItemStack.EMPTY);
                player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            });
            context.waitTicks(5);
            var ring = com.metallurgia.registry.ModItems.ACCESSORIES.get(com.metallurgia.accessory.AccessoryEffect.MAGIC_CIRCLE).toStack();
            context.runOnClient(mc -> mc.getConnection().send(new net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket(46, ring)));
            context.waitTicks(5);
            boolean saved = world.getServer().computeOnServer(server ->
                    com.metallurgia.accessory.Accessories.worn(server.getPlayerList().getPlayers().getFirst(), 0).is(ring.getItem()));
            if (!saved) throw new AssertionError("An accessory put in its slot in the creative inventory did not reach the server");
            boolean seen = context.computeOnClient(mc -> com.metallurgia.accessory.Accessories.worn(mc.player, 0).is(ring.getItem()));
            if (!seen) throw new AssertionError("The worn accessory was not synced back to the client");

            OpenGuidePayload payload = world.getServer().computeOnServer(server -> GuideBookItem.createPayload(server.overworld(), null));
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
            // The manual as a level 4 survival smith sees it: some materials found, chapters locked, "NEW" tags.
            OpenGuidePayload smith = new OpenGuidePayload(payload.recipes(), 4, false,
                    List.of("tin", "iron", "copper", "bronze", "ignite", "ruby", "flag:gem", "flag:legendary"), List.of("m:tin"), payload.materials());
            context.setScreen(() -> new GuideScreen(smith));
            context.waitForScreen(GuideScreen.class);
            for (String chapter : List.of("progress", "material:ignite", "material:bronze", "material:ruby", "anvil", "damascus")) {
                context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).openChapter(chapter));
                context.waitTicks(5);
                context.takeScreenshot("metallurgia_progress_" + chapter.replace(':', '_'));
            }
            // The anvil's last spread: the level 4 note in the margin.
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).openChapter("anvil"));
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).turnPages(2));
            context.waitTicks(5);
            context.takeScreenshot("metallurgia_progress_anvil_note");
            context.setScreen(() -> null);
        }
    }
}
