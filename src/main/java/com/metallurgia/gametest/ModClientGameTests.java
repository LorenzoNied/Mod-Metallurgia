package com.metallurgia.gametest;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.client.screen.GuideScreen;
import com.metallurgia.client.screen.SharpeningScreen;
import com.metallurgia.client.screen.WeaponBenchScreen;
import com.metallurgia.display.DisplayBlock;
import com.metallurgia.display.DisplayBlockEntity;
import com.metallurgia.display.MannequinItem;
import com.metallurgia.display.ShowcaseBlock;
import com.metallurgia.display.SpecimenBlock;
import com.metallurgia.display.TapestryBlock;
import com.metallurgia.forge.CrankBlock;
import com.metallurgia.forge.CrankBlockEntity;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleItem;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.ForgeBeds;
import com.metallurgia.forge.GrillBlockEntity;
import com.metallurgia.forge.Grills;
import com.metallurgia.forge.HearthBlockEntity;
import com.metallurgia.forge.TuyereBlock;
import com.metallurgia.forging.station.BenchStation;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.legend.LegendNames;
import com.metallurgia.forging.legend.LegendWords;
import com.metallurgia.forging.station.SharpeningMenu;
import com.metallurgia.forging.station.SmithingBenchBlockEntity;
import com.metallurgia.forging.station.WeaponBenchBlock;
import com.metallurgia.forging.station.WeaponBenchMenu;
import com.metallurgia.furnace.BellowsBlock;
import com.metallurgia.furnace.BellowsBlockEntity;
import com.metallurgia.guide.GuideBookItem;
import com.metallurgia.guide.OpenGuidePayload;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModDecor;
import com.metallurgia.registry.ModDisplay;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;
import com.metallurgia.registry.ModSpecimens;
import com.metallurgia.skill.Element;
import com.metallurgia.skill.SkillEffectEntity;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Client tests (./gradlew runClientGametest): the real game opens, makes a world, builds the three
 * forges of the manual (lit, with crucibles) and takes pictures of them and of the manual's pages
 * (build/clientgametest/screenshots). Used to check the book's pictures by eye.
 */
public class ModClientGameTests implements FabricClientGameTest {
    private static final List<String> CHAPTERS = List.of("forge", "heat", "crucible", "forges", "netherite_forge", "alloys", "weapons", "armor_bench", "armor", "gems", "fusions", "sharpening", "cosmetics");

    public ModClientGameTests() {}

    /** Puts the player (the camera) at origin + (x, y, z), looking that way, flying so it stays there. */
    private static void look(TestSingleplayerContext world, BlockPos origin, double x, double y, double z, float yaw, float pitch) {
        world.getServer().runOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = y > 0;
            player.onUpdateAbilities();
            player.teleportTo(server.overworld(), origin.getX() + x, origin.getY() + y, origin.getZ() + z, Set.of(), yaw, pitch, false);
        });
    }

    /** A lit hearth with some fuel, already at a given temperature. */
    private static void hearth(ServerLevel level, BlockPos pos, Item fuel, int count, int temperature) {
        level.setBlockAndUpdate(pos, ModBlocks.FORGE_HEARTH.get().defaultBlockState());
        var hearth = (HearthBlockEntity) level.getBlockEntity(pos);
        for (int i = 0; i < count; i++) hearth.addFuel(new ItemStack(fuel));
        hearth.light(level);
        hearth.setTemperature(temperature);
    }

    /** The pile of a 3x3 bed (in its middle), lit, at a given temperature. */
    private static void hearthFuel(ServerLevel level, BlockPos center, Item fuel, int count, int temperature) {
        var hearth = (HearthBlockEntity) level.getBlockEntity(center);
        for (int i = 0; i < count; i++) hearth.addFuel(new ItemStack(fuel));
        hearth.light(level);
        hearth.setTemperature(temperature);
    }

    /** A crucible item with these pieces, this much molten metal, at this temperature, with these cracks. */
    private static ItemStack crucible(ServerLevel level, CrucibleSize size, boolean refractory, List<ItemStack> pieces,
                                                               Metal metal, int amount, int temperature, int cracks) {
        var stack = (refractory ? ModItems.REFRACTORY_CRUCIBLES : ModItems.CERAMIC_CRUCIBLES).get(size).toStack();
        for (var piece : pieces) Crucibles.insert(level, stack, piece.copy());
        var c = Crucibles.contents(stack);
        var liquid = metal == null ? List.<CrucibleContents.Liquid>of() : List.of(new CrucibleContents.Liquid(metal, amount));
        stack.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(c.solids(), liquid, temperature, level.getGameTime(), cracks, 0, 0, 0));
        return stack;
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        if (Boolean.getBoolean("metallurgia.weaponGallery")) return;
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
            // The three forges of the manual in front (north) of the player, lit: 1x1 with a small crucible,
            // a 1x1 reheating a piece, 3x3 with the grill on its chain, tuyere and bellows.
            BlockPos forge = world.getServer().computeOnServer(server -> {
                ServerLevel level = server.overworld();
                var player = server.getPlayerList().getPlayers().getFirst();
                BlockPos origin = player.blockPosition().north(8);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, 0, -8), origin.offset(8, 6, 4))) level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                // Behind: a 3x3 bed without a grill, its heap of coal glowing orange and a large crucible of molten iron sunk into it.
                BlockPos open = origin.offset(0, 0, -5);
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.setBlockAndUpdate(open.offset(dx, 0, dz), ModBlocks.FORGE_HEARTH.get().defaultBlockState());
                ForgeBeds.update(level, open);
                hearthFuel(level, open, Items.COAL, 48, 1250);
                ((HearthBlockEntity) level.getBlockEntity(open)).setCrucible(crucible(level, CrucibleSize.LARGE, true, List.of(), Metal.IRON, 900, 1250, 0));
                // 1x1: coal, dark red, a small crucible of molten copper on the embers.
                hearth(level, origin.offset(-6, 0, 0), Items.COAL, 6, 800);
                ((HearthBlockEntity) level.getBlockEntity(origin.offset(-6, 0, 0))).setCrucible(crucible(level, CrucibleSize.SMALL, false, List.of(), Metal.COPPER, 270, 1150, 0));
                // 1x1 with blaze rods, yellow: a cast iron blade lying on the embers to reheat.
                BlockPos reheat = origin.offset(-2, 0, 0);
                hearth(level, reheat, Items.BLAZE_ROD, 5, 1700);
                ((HearthBlockEntity) level.getBlockEntity(reheat)).addPiece(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("longsword_blade")));
                // 3x3 with the grill: brasanium dust, blue-white; the grill 2 blocks up on its chain, a large crucible of molten gold.
                BlockPos bed = origin.offset(4, 0, 0);
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.setBlockAndUpdate(bed.offset(dx, 0, dz), ModBlocks.FORGE_HEARTH.get().defaultBlockState());
                ForgeBeds.update(level, bed);
                hearthFuel(level, bed, ModItems.BRASANIUM_DUST.get(), 40, 3300);
                level.setBlockAndUpdate(bed.above(5), ModBlocks.FORGE_PULLEY.get().defaultBlockState());
                Grills.hang(level, bed.above(5), Direction.Axis.X);
                Grills.move(level, bed.above(5), true);
                Grills.move(level, bed.above(5), true);
                var grill = (GrillBlockEntity) level.getBlockEntity(bed.above(2));
                grill.addCrucible(crucible(level, CrucibleSize.MEDIUM, true, List.of(), Metal.GOLD, 400, 1300, 0));
                grill.addCrucible(crucible(level, CrucibleSize.MEDIUM, true, List.of(), Metal.COPPER, 300, 1200, 0));
                grill.addCrucible(crucible(level, CrucibleSize.MEDIUM, false, List.of(new ItemStack(ModItems.RAW.get(Metal.TIN).get())), null, 0, 600, 0));
                grill.addPiece(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("katana_blade")));
                // The crank low on a wall beside the forge, its chain up to the pulley.
                level.setBlockAndUpdate(bed.offset(3, 1, 1), Blocks.STONE_BRICKS.defaultBlockState());
                level.setBlockAndUpdate(bed.offset(3, 1, 0), ModBlocks.FORGE_CRANK.get().defaultBlockState().setValue(CrankBlock.FACING, Direction.NORTH));
                ((CrankBlockEntity) level.getBlockEntity(bed.offset(3, 1, 0))).setPulley(bed.above(5));
                level.setBlockAndUpdate(bed.east(2), ModBlocks.TUYERE.get().defaultBlockState().setValue(TuyereBlock.FACING, Direction.WEST));
                level.setBlockAndUpdate(bed.east(3), ModBlocks.BELLOWS.get().defaultBlockState().setValue(BellowsBlock.FACING, Direction.EAST));
                // On the ground in front: a cold crucible with ore inside, and a cracked one.
                BlockPos ground = origin.offset(-6, 0, 3);
                level.setBlockAndUpdate(ground.below(), Blocks.STONE.defaultBlockState());
                CrucibleItem.place(level, ground, crucible(level, CrucibleSize.MEDIUM, false,
                        List.of(new ItemStack(ModItems.RAW.get(Metal.TIN).get()), new ItemStack(ModItems.CRUSHED.get(Metal.TIN).get()),
                                new ItemStack(ModItems.INGOTS.get(Metal.COBALT).get())), null, 0, 20, 0));
                level.setBlockAndUpdate(ground.east(2).below(), Blocks.STONE.defaultBlockState());
                CrucibleItem.place(level, ground.east(2), crucible(level, CrucibleSize.SMALL, false, List.of(), Metal.TIN, 180, 20, 2));
                // A row of the three shapes, ceramic and refractory: cold, sooty from use, and a large one of molten gold.
                BlockPos row = origin.offset(-7, 0, -6);
                CrucibleSize[] sizes = {CrucibleSize.SMALL, CrucibleSize.MEDIUM, CrucibleSize.LARGE};
                for (int i = 0; i < 3; i++) {
                    for (int k = 0; k < 2; k++) {
                        BlockPos at = row.offset(i * 2, 0, k * 2);
                        level.setBlockAndUpdate(at.below(), Blocks.STONE_BRICKS.defaultBlockState());
                        // The front ones hold ore (tin below, iron on top), more in the bigger ones: the pile rises inside.
                        var ore = k == 1 ? List.<ItemStack>of() : Stream.concat(
                                Collections.nCopies(1 + i * 3, new ItemStack(ModItems.RAW.get(Metal.TIN).get())).stream(),
                                Collections.nCopies(1 + i * 3, new ItemStack(Items.RAW_IRON)).stream()).toList();
                        var stack = crucible(level, sizes[i], k == 1, ore, i == 2 && k == 1 ? Metal.GOLD : null, i == 2 && k == 1 ? 900 : 0, i == 2 && k == 1 ? 1400 : 20, 0);
                        if (k == 0 && i > 0) stack.set(ModDataComponents.CRUCIBLE_SOOT.get(), i * 50);
                        CrucibleItem.place(level, at, stack);
                    }
                }
                return origin;
            });
            look(world, forge, 0.5, 4.5, 9.5, 180, 30);
            context.waitTicks(40);
            context.takeScreenshot("metallurgia_forge_world");
            look(world, forge, -4.5, 2.6, 4.2, 160, 42);
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_forge_close");
            look(world, forge, 4.5, 4.0, 5.5, 180, 32);
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_forge_grill");
            look(world, forge, 6.2, 3.4, 2.6, 135, 48);
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_forge_bed");
            look(world, forge, 2.4, 2.6, -2.0, 140, 45);
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_forge_bed_crucible");
            look(world, forge, -2.6, 0.6, -1.8, 144, 30);
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_crucibles");
            // Close, from above: the ore piled inside the medium and the large crucible of the row.
            look(world, forge, -4.5, 0.1, -4.7, 180, 62);
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_crucible_ore_medium");
            look(world, forge, -2.5, 0.4, -4.5, 180, 62);
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_crucible_ore_large");
            look(world, forge, 4.5, 2.3, 3.2, 180, -22);
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_forge_pulley");
            look(world, forge, 9.6, 1.2, -2.4, 40, 26);
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_forge_tuyere_crank");
            // The bellows halfway through a pump: the top board squeezed down on the leather.
            look(world, forge, 8.6, 0.4, -1.5, 25, 38);
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_bellows_open");
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                BlockPos at = server.getPlayerList().getPlayers().getFirst().blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-4, -3, -4), at.offset(4, 2, 4))) {
                    if (level.getBlockEntity(p) instanceof BellowsBlockEntity bellows) bellows.pump(level.getGameTime());
                }
            });
            context.waitTicks(5);
            context.takeScreenshot("metallurgia_bellows_pump");
            look(world, forge, 0.5, 0, 8.5, 180, 0);

            // The decorative metalwork, five metals at a time: bars, gate, a hanging chain, a lantern standing and one hanging.
            List<Metal> decorMetals = Metal.ingotMetals();
            for (int group = 0; group * 5 < decorMetals.size(); group++) {
                List<Metal> five = decorMetals.subList(group * 5, Math.min(decorMetals.size(), group * 5 + 5));
                BlockPos gallery = world.getServer().computeOnServer(server -> {
                    ServerLevel level = server.overworld();
                    BlockPos base = server.getPlayerList().getPlayers().getFirst().blockPosition().north(30);
                    for (BlockPos p : BlockPos.betweenClosed(base.offset(-9, -1, -2), base.offset(9, 4, 8))) {
                        level.setBlockAndUpdate(p, p.getY() == base.getY() - 1 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState());
                    }
                    for (int i = 0; i < five.size(); i++) {
                        Metal metal = five.get(i);
                        int x = -7 + i * 3;
                        var bars = ModDecor.BLOCKS.get(ModDecor.Kind.BARS).get(metal).get();
                        for (int y = 0; y < 2; y++) for (int dx = 0; dx < 2; dx++) level.setBlockAndUpdate(base.offset(x + dx, y, 0), bars.defaultBlockState());
                        level.setBlockAndUpdate(base.offset(x, 0, 2), ModDecor.BLOCKS.get(ModDecor.Kind.GATE).get(metal).get().defaultBlockState());
                        level.setBlockAndUpdate(base.offset(x + 1, 3, 4), Blocks.STONE_BRICKS.defaultBlockState());
                        var chain = ModDecor.BLOCKS.get(ModDecor.Kind.CHAIN).get(metal).get();
                        level.setBlockAndUpdate(base.offset(x + 1, 2, 4), chain.defaultBlockState());
                        level.setBlockAndUpdate(base.offset(x + 1, 1, 4), chain.defaultBlockState());
                        var lantern = ModDecor.BLOCKS.get(ModDecor.Kind.LANTERN).get(metal).get();
                        level.setBlockAndUpdate(base.offset(x, 0, 4), lantern.defaultBlockState());
                        level.setBlockAndUpdate(base.offset(x + 1, 0, 4), lantern.defaultBlockState().setValue(LanternBlock.HANGING, true));
                    }
                    return base;
                });
                look(world, gallery, 0.5, 2.4, 9.0, 180, 22);
                context.waitTicks(20);
                context.takeScreenshot("metallurgia_decor_" + group);
            }
            // The mineral specimens (front row) and showcases (behind), eleven minerals at a time.
            List<Metal> minerals = ModSpecimens.MINERALS;
            for (int group = 0; group * 11 < minerals.size(); group++) {
                List<Metal> eleven = minerals.subList(group * 11, Math.min(minerals.size(), group * 11 + 11));
                BlockPos gallery = world.getServer().computeOnServer(server -> {
                    ServerLevel level = server.overworld();
                    BlockPos base = server.getPlayerList().getPlayers().getFirst().blockPosition().north(30);
                    for (BlockPos p : BlockPos.betweenClosed(base.offset(-12, -1, -2), base.offset(12, 4, 8))) {
                        level.setBlockAndUpdate(p, p.getY() == base.getY() - 1 ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
                    }
                    for (int i = 0; i < eleven.size(); i++) {
                        Metal mineral = eleven.get(i);
                        int x = -10 + i * 2;
                        level.setBlockAndUpdate(base.offset(x, 0, 4), ModSpecimens.SMALL.get(mineral).get().defaultBlockState()
                                .setValue(SpecimenBlock.FACING, Direction.SOUTH));
                        var showcase = ModSpecimens.LARGE.get(mineral).get().defaultBlockState().setValue(ShowcaseBlock.FACING, Direction.SOUTH);
                        level.setBlockAndUpdate(base.offset(x, 0, 1), showcase);
                        level.setBlockAndUpdate(base.offset(x, 1, 1), showcase.setValue(ShowcaseBlock.HALF, DoubleBlockHalf.UPPER));
                    }
                    return base;
                });
                look(world, gallery, 0.5, 1.6, 10.5, 180, 14);
                context.waitTicks(20);
                context.takeScreenshot("metallurgia_specimens_" + group);
            }
            // Netherite forges with lava: a bed and a 1x1, with a crucible standing in it.
            BlockPos lavaBed = world.getServer().computeOnServer(server -> {
                ServerLevel level = server.overworld();
                BlockPos base = server.getPlayerList().getPlayers().getFirst().blockPosition().north(50);
                for (BlockPos p : BlockPos.betweenClosed(base.offset(-4, -1, -4), base.offset(9, 6, 8))) {
                    level.setBlockAndUpdate(p, p.getY() == base.getY() - 1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
                }
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) level.setBlockAndUpdate(base.offset(dx, 0, dz), ModBlocks.NETHERITE_HEARTH.get().defaultBlockState());
                }
                level.setBlockAndUpdate(base.offset(4, 0, 0), ModBlocks.NETHERITE_HEARTH.get().defaultBlockState());
                return base;
            });
            context.waitTicks(10);
            world.getServer().computeOnServer(server -> {
                ServerLevel level = server.overworld();
                if (level.getBlockEntity(lavaBed) instanceof HearthBlockEntity bed) {
                    for (int i = 0; i < 4; i++) bed.addFuel(new ItemStack(Items.LAVA_BUCKET));
                    bed.ignite();
                    bed.setCrucible(ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.SMALL).toStack());
                }
                if (level.getBlockEntity(lavaBed.offset(4, 0, 0)) instanceof HearthBlockEntity single) {
                    single.addFuel(new ItemStack(Items.LAVA_BUCKET));
                    single.addFuel(new ItemStack(Items.LAVA_BUCKET));
                    single.ignite();
                }
                return lavaBed;
            });
            look(world, lavaBed, 2.0, 3.2, 5.5, 180, 35);
            context.waitTicks(30);
            context.takeScreenshot("metallurgia_netherite_lava");
            // How the names read: a masterwork of a place, and the Sun King's Rapier with its frame.
            var legend = world.getServer().computeOnServer(server -> {
                var registries = server.overworld().registryAccess();
                ItemStack boots = ModItems.FORGED.get(ForgedKind.BOOTS).toStack();
                ForgedStats.apply(boots, ForgedKind.BOOTS, Metal.IRON, 100, false, registries);
                LegendNames.write(boots, ForgedKind.BOOTS, LegendWords.Region.CRIMSON, LegendWords.Altitude.SURFACE, new LegendNames.Picks(5, 3, 2, 4));
                ItemStack axe = ModItems.FORGED.get(ForgedKind.AXE).toStack();
                ForgedStats.apply(axe, ForgedKind.AXE, Metal.IRON, 100, false, registries);
                LegendNames.write(axe, ForgedKind.AXE, LegendWords.Region.CAVES, LegendWords.Altitude.ABYSS, new LegendNames.Picks(1, 5, 2, 5));
                ItemStack rapier = ModItems.FORGED.get(ForgedKind.RAPIER).toStack();
                ForgedStats.apply(rapier, ForgedKind.RAPIER, Metal.JADE, 100, false, registries);
                LegendNames.makeSunKing(rapier);
                return List.of(boots, axe, rapier);
            });
            String[] legendShots = {"metallurgia_name_boots", "metallurgia_name_axe", "metallurgia_name_sun_king"};
            for (int i = 0; i < legend.size(); i++) {
                ItemStack shown = legend.get(i);
                context.setScreen(() -> new Screen(Component.literal("names")) {
                    @Override
                    public void extractRenderState(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTick = graphics.partialTicks();
                        super.extractRenderState(graphics);
                        graphics.setTooltipForNextFrame(font, shown, 40, 40);
                    }
                });
                context.waitTicks(5);
                context.takeScreenshot(legendShots[i]);
            }
            context.setScreen(() -> null);
            // The workbenches in a row.
            BlockPos benches = world.getServer().computeOnServer(server -> {
                ServerLevel level = server.overworld();
                BlockPos base = server.getPlayerList().getPlayers().getFirst().blockPosition().north(30);
                for (BlockPos p : BlockPos.betweenClosed(base.offset(-12, -1, -2), base.offset(12, 4, 8))) {
                    level.setBlockAndUpdate(p, p.getY() == base.getY() - 1 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.AIR.defaultBlockState());
                }
                var row = List.of(ModBlocks.SMITHING_BENCH, ModBlocks.ARCHERY_BENCH, ModBlocks.METALWORKING_TABLE, ModBlocks.SHAPING_TABLE, ModBlocks.CRUSHER, ModBlocks.LAPIDARY_TABLE);
                for (int i = 1; i < row.size(); i++) level.setBlockAndUpdate(base.offset(-6 + i * 2, 0, 2), row.get(i).get().defaultBlockState());
                // The Weapon and Tool Bench is two blocks wide: its front to the camera, the right half to the east.
                BlockState bench = ModBlocks.SMITHING_BENCH.get().defaultBlockState().setValue(WeaponBenchBlock.FACING, Direction.SOUTH);
                level.setBlockAndUpdate(base.offset(-7, 0, 2), bench);
                level.setBlockAndUpdate(base.offset(-6, 0, 2), bench.setValue(WeaponBenchBlock.PART, BedPart.HEAD));
                // The Armor Bench beside it, with a chestplate's plates on it.
                BlockState armorBench = ModBlocks.ARMOR_BENCH.get().defaultBlockState().setValue(WeaponBenchBlock.FACING, Direction.SOUTH);
                level.setBlockAndUpdate(base.offset(-10, 0, 2), armorBench);
                level.setBlockAndUpdate(base.offset(-9, 0, 2), armorBench.setValue(WeaponBenchBlock.PART, BedPart.HEAD));
                if (level.getBlockEntity(base.offset(-10, 0, 2)) instanceof SmithingBenchBlockEntity armorParts) {
                    armorParts.addPart(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("plate")));
                    armorParts.addPart(new ItemStack(Items.LEATHER));
                }
                return base;
            });
            look(world, benches, 0.5, 1.6, 7.5, 180, 22);
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_benches");
            look(world, benches, -3.5, 1.2, 4.6, 200, 30);
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_benches_close");
            look(world, benches, -8.5, 1.4, 5.2, 200, 28);
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_armor_bench");
            // The assembly minigame of the Weapon and Tool Bench, with a longsword's parts lying loose.
            context.setScreen(() -> {
                var mc = Minecraft.getInstance();
                var menu = new WeaponBenchMenu(0, mc.player.getInventory());
                var blade = CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("longsword_blade"));
                var guard = CastPieces.cold(Metal.COPPER, ModRegistries.shapeKey("guard"));
                menu.getSlot(0).set(blade);
                menu.getSlot(1).set(guard);
                menu.getSlot(2).set(ModItems.LEATHER_GRIP.toStack());
                return new WeaponBenchScreen(menu, mc.player.getInventory(), Component.translatable("container.metallurgia.smithing_bench"));
            });
            context.waitTicks(5);
            context.takeScreenshot("metallurgia_weapon_bench_minigame");
            // The sharpening minigame: a katana on the wheel, half sharpened, a little off the green and getting hot.
            context.setScreen(() -> {
                var mc = Minecraft.getInstance();
                var menu = new SharpeningMenu(0, mc.player.getInventory());
                menu.getSlot(0).set(ModItems.FORGED.get(ForgedKind.KATANA).toStack());
                var screen = new SharpeningScreen(menu, mc.player.getInventory(), Component.translatable("container.metallurgia.sharpening"));
                screen.preview(55F, 72F, 2F);
                return screen;
            });
            context.waitTicks(3);
            context.takeScreenshot("metallurgia_sharpening_minigame");
            // The Armor Bench's rivets on a chestplate, and the rings of a mail shirt (the plates already fitted).
            for (var kind : List.of(ForgedKind.CHESTPLATE, ForgedKind.MAIL_SHIRT)) {
                context.setScreen(() -> {
                    var mc = Minecraft.getInstance();
                    var menu = new WeaponBenchMenu(0, mc.player.getInventory());
                    menu.getSlot(0).set(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey(kind == ForgedKind.CHESTPLATE ? "plate" : "rings")));
                    menu.getSlot(1).set(new ItemStack(Items.LEATHER));
                    menu.getSlot(SmithingBenchBlockEntity.MAX_PARTS).set(ModItems.FORGED.get(kind).toStack());
                    menu.setData(WeaponBenchMenu.DATA_STATION, BenchStation.ARMOR.ordinal());
                    var screen = new WeaponBenchScreen(menu, mc.player.getInventory(), Component.translatable("container.metallurgia.armor_bench"));
                    screen.previewRivets(3);
                    return screen;
                });
                context.waitTicks(8);
                context.takeScreenshot("metallurgia_armor_bench_" + (kind == ForgedKind.CHESTPLATE ? "rivets" : "rings"));
            }
            context.setScreen(() -> null);
            look(world, forge, 0.5, 0, 8.5, 180, 0);

            // The display blocks in a row, each with an iron sword (to check the items sit right).
            world.getServer().runOnServer(server -> {
                ServerLevel level = server.overworld();
                var player = server.getPlayerList().getPlayers().getFirst();
                BlockPos start = player.blockPosition().north(4).west(4).east(0);
                String[] names = {"oak_wall_mount", "spruce_katana_rack", "oak_armory_rack", "display_case", "stone_pedestal"};
                // Shield mount and a dressed mannequin next to them.
                BlockPos shieldPos = start.east(10);
                level.setBlockAndUpdate(shieldPos.north(), Blocks.STONE_BRICKS.defaultBlockState());
                level.setBlockAndUpdate(shieldPos, ModDisplay.BLOCKS.get("oak_shield_mount").get().defaultBlockState()
                        .setValue(DisplayBlock.FACING, Direction.SOUTH));
                if (level.getBlockEntity(shieldPos) instanceof DisplayBlockEntity display) display.setItem(0, new ItemStack(Items.SHIELD));
                // Three wall banners (cobalt, ignite, solarite) to the left of the shield mount.
                Metal[] banners = {Metal.COBALT, Metal.IGNITE, Metal.SOLARITE};
                for (int b = 0; b < banners.length; b++) {
                    BlockPos bannerPos = shieldPos.west(b + 1);
                    level.setBlockAndUpdate(bannerPos.north(), Blocks.STONE_BRICKS.defaultBlockState());
                    level.setBlockAndUpdate(bannerPos, ModDecor.TAPESTRIES.get(banners[b]).get().defaultBlockState()
                            .setValue(TapestryBlock.FACING, Direction.SOUTH));
                }
                // The interactive bench with a blade, a guard and leather on it, next to the shield mount.
                BlockPos benchPos = shieldPos.east(2);
                level.setBlockAndUpdate(benchPos, ModBlocks.SMITHING_BENCH.get().defaultBlockState());
                if (level.getBlockEntity(benchPos) instanceof SmithingBenchBlockEntity bench) {
                    bench.addPart(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("longsword_blade")));
                    bench.addPart(CastPieces.cold(Metal.COPPER, ModRegistries.shapeKey("guard")));
                    bench.addPart(ModItems.LEATHER_GRIP.toStack());
                }
                // An ingot shelf with 13 mixed ingots (the top board half full), past the bench.
                BlockPos shelfPos = shieldPos.east(4);
                level.setBlockAndUpdate(shelfPos, ModDisplay.BLOCKS.get("oak_ingot_shelf").get().defaultBlockState()
                        .setValue(DisplayBlock.FACING, Direction.SOUTH));
                if (level.getBlockEntity(shelfPos) instanceof DisplayBlockEntity shelf) {
                    Metal[] ingots = {Metal.COBALT, Metal.IGNITE, Metal.SILVER, Metal.BRONZE};
                    for (int s = 0; s < 13; s++) shelf.setItem(s, new ItemStack(ModItems.INGOTS.get(ingots[s % ingots.length]).get()));
                }
                var stand = EntityTypes.ARMOR_STAND.create(level, EntitySpawnReason.COMMAND);
                stand.snapTo(start.getX() - 1.5, start.getY(), start.getZ() + 0.5, 0, 0); // faces south, towards the camera
                stand.setShowArms(true);
                stand.setRightArmPose(MannequinItem.RIGHT_ARM);
                stand.setLeftArmPose(MannequinItem.LEFT_ARM);
                stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
                stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
                stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
                stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
                level.addFreshEntity(stand);
                for (int i = 0; i < names.length; i++) {
                    BlockPos p = start.east(i * 2);
                    var block = ModDisplay.BLOCKS.get(names[i]).get();
                    if (i == 0) level.setBlockAndUpdate(p.north(), Blocks.STONE_BRICKS.defaultBlockState());
                    level.setBlockAndUpdate(p, block.defaultBlockState().setValue(DisplayBlock.FACING, Direction.SOUTH));
                    if (level.getBlockEntity(p) instanceof DisplayBlockEntity display) {
                        for (int s = 0; s < display.type().slots; s++) display.setItem(s, new ItemStack(Items.IRON_SWORD));
                    }
                }
            });
            world.getServer().runCommand("tp  ~ ~ ~ 180 10");
            context.waitTicks(40);
            context.takeScreenshot("metallurgia_display_blocks");
            // Close-ups: the dressed mannequin, then the shield mount.
            // Skill effects in front of the camera: a fire magic circle, an earth shockwave ring, a light beam and a shadow orb.
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var level = server.overworld();
                var look = player.getLookAngle();
                var base = player.position().add(look.x * 5, 0, look.z * 5);
                SkillEffectEntity.spawn(level, SkillEffectEntity.Shape.CIRCLE, base.add(-1.5, 2, 0), player.getYRot() + 180, 0, 2.5F, 0, Element.FIRE.color, 200);
                SkillEffectEntity.spawn(level, SkillEffectEntity.Shape.RING, base.add(1.5, 0.1, 0), 0, 0, 4F, 0, Element.EARTH.color, 400);
                SkillEffectEntity.spawn(level, SkillEffectEntity.Shape.BEAM, base.add(-4, 1, 0), player.getYRot() + 90, 0, 0.6F, 8, Element.LIGHT.color, 400);
                SkillEffectEntity.spawn(level, SkillEffectEntity.Shape.ORB, base.add(2.5, 2.2, 0), 0, 0, 1.5F, 0, Element.SHADOW.color, 400);
            });
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_skill_effects");
            // Holding a forged sword, seen from the front: the pose is Minecraft's own.
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var sword = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
                ForgedStats.apply(sword, ForgedKind.LONGSWORD, Metal.IRON, 30, false, server.registryAccess());
                player.setItemSlot(EquipmentSlot.MAINHAND, sword);
                player.teleportTo(server.overworld(), player.getX(), player.getY(), player.getZ() + 30, Set.of(), 0, 0, false);
            });
            context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(20);
            context.takeScreenshot("metallurgia_vanilla_hold"); // Minecraft's own pose: no combat animations
            // Hold the attack button: the charge bar fills (cyan, then pink), letting go uses the skill.
            context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
            context.getInput().holdKey(options -> options.keyAttack);
            context.waitTicks(30);
            context.takeScreenshot("metallurgia_charge_bar_hold");
            context.waitTicks(25);
            context.takeScreenshot("metallurgia_charge_bar_charged");
            context.getInput().releaseKey(options -> options.keyAttack);
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_charge_bar_released");
            boolean used = world.getServer().computeOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                return player.getCooldowns().isOnCooldown(player.getMainHandItem());
            });
            if (!used) throw new AssertionError("Holding the attack button and letting go should use the longsword skill");

            // Full ignite armor, seen from behind: the fire aura should show.
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var kinds = new ForgedKind[]{ForgedKind.HELMET, ForgedKind.CHESTPLATE,
                        ForgedKind.LEGGINGS, ForgedKind.BOOTS};
                var slots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int i = 0; i < 4; i++) {
                    var piece = ModItems.FORGED.get(kinds[i]).toStack();
                    ForgedStats.apply(piece, kinds[i], Metal.IGNITE, 30, false, server.registryAccess());
                    player.setItemSlot(slots[i], piece);
                }
            });
            context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            context.waitTicks(40);
            context.takeScreenshot("metallurgia_ignite_aura");
            // The looks (hair, capes and wings), one at a time in its own slot, seen from behind with the ignite armor on.
            var effects = AccessoryEffect.values();
            world.getServer().runOnServer(server -> { // out on the open grass, facing away from the display blocks
                var player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(server.overworld(), player.getX(), player.getY(), player.getZ() + 14, Set.of(), 0, 8, false);
            });
            for (var look : effects) {
                world.getServer().runOnServer(server -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    for (int slot : Accessories.LOOK_SLOTS) Accessories.setWorn(player, slot, ItemStack.EMPTY);
                    Accessories.setWorn(player, look.cosmeticSlotIndex(), ModItems.ACCESSORIES.get(look).toStack());
                });
                context.waitTicks(25);
                context.takeScreenshot("metallurgia_accessory_" + look.id);
            }
            context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
            context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
            context.waitTicks(10);
            context.takeScreenshot("metallurgia_accessory_slots");
            context.setScreen(() -> null);
            context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));

            // Creative inventory: putting a look in its slot must reach the server (menu slot 46: the hair).
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                for (int slot : Accessories.LOOK_SLOTS) Accessories.setWorn(player, slot, ItemStack.EMPTY);
                player.setGameMode(GameType.CREATIVE);
            });
            context.waitTicks(5);
            var ring = ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_HAIR_JADE).toStack();
            context.runOnClient(mc -> mc.getConnection().send(new ServerboundSetCreativeModeSlotPacket(46, ring)));
            context.waitTicks(5);
            boolean saved = world.getServer().computeOnServer(server ->
                    Accessories.worn(server.getPlayerList().getPlayers().getFirst(), Accessories.HAIR_SLOT).is(ring.getItem()));
            if (!saved) throw new AssertionError("A look put in its slot in the creative inventory did not reach the server");
            boolean seen = context.computeOnClient(mc -> Accessories.worn(mc.player, Accessories.HAIR_SLOT).is(ring.getItem()));
            if (!seen) throw new AssertionError("The worn look was not synced back to the client");

            OpenGuidePayload payload = world.getServer().computeOnServer(server -> GuideBookItem.createPayload(server.overworld(), null));
            context.setScreen(() -> new GuideScreen(payload));
            context.waitForScreen(GuideScreen.class);
            // The search: the chapters that speak of "lava" (accents and capitals do not matter), then the first one, on its page.
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).search("Lava"));
            context.waitTicks(5);
            context.takeScreenshot("metallurgia_book_search");
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).openFirstResult());
            context.waitTicks(5);
            context.takeScreenshot("metallurgia_book_search_open");
            // A search that finds recipes opens them, each by itself: every iron one, standing still.
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).search("Ferro"));
            context.waitTicks(5);
            context.takeScreenshot("metallurgia_book_search_recipes");
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).search(""));
            for (String chapter : CHAPTERS) {
                context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).openChapter(chapter));
                context.waitTicks(5);
                context.takeScreenshot("metallurgia_book_" + chapter + "_1");
                int spreads = chapter.equals("furnace") ? 5 : chapter.equals("gems") ? 7 : chapter.equals("fusions") ? 5 : 2;
                for (int s = 2; s <= spreads; s++) {
                    context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).turnPages(1));
                    context.waitTicks(5);
                    context.takeScreenshot("metallurgia_book_" + chapter + "_" + s);
                }
            }
            // The manual as a level 5 survival smith sees it: a few materials found (one with notes), the first metal melted,
            // a longsword blade cast and a pickaxe made; chapters locked, "NEW" tags, recipes known and "???".
            OpenGuidePayload smith = new OpenGuidePayload(payload.recipes(), 5, false,
                    List.of("tin", "iron", "copper", "bronze", "flag:melted", "flag:cast", "cast:longsword_blade:iron", "made:pickaxe:iron", "family:tools:iron", "family:tools:bronze"), List.of("m:tin"),
                    Map.of("tin", "minecraft:overworld|minecraft:plains|34", "iron", "minecraft:overworld|minecraft:dripstone_caves|-12"),
                    Map.of("tin", "Derreteu cedo, ainda vermelho escuro. Achei perto do rio."));
            context.setScreen(() -> new GuideScreen(smith));
            context.waitForScreen(GuideScreen.class);
            for (String chapter : List.of("progress", "material:tin", "material:iron", "alloys", "tools", "weapons", "armor", "damascus")) {
                context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).openChapter(chapter));
                context.waitTicks(5);
                context.takeScreenshot("metallurgia_progress_" + chapter.replace(':', '_'));
            }
            // The alloys' second spread: the hints (and "???" for the alloys of metals not found).
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).openChapter("alloys"));
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).turnPages(1));
            context.waitTicks(5);
            context.takeScreenshot("metallurgia_progress_alloy_hints");
            // The anvil's last spread: the level 4 note in the margin (seen from level 4 on).
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).openChapter("anvil"));
            context.runOnClient(mc -> ((GuideScreen) mc.gui.screen()).turnPages(2));
            context.waitTicks(5);
            context.takeScreenshot("metallurgia_progress_anvil_note");
            context.setScreen(() -> null);
        }
    }
}
