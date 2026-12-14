package com.metallurgia.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.client.ShaderDefaults;
import com.metallurgia.client.mesh.WeaponMesh;
import com.metallurgia.display.DisplayBlock;
import com.metallurgia.display.DisplayBlockEntity;
import com.metallurgia.display.DisplayType;
import com.metallurgia.display.ShowcaseBlock;
import com.metallurgia.display.TapestryBlock;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.HorseGear;
import com.metallurgia.forging.Quality;
import com.metallurgia.forging.VillagerOrders;
import com.metallurgia.gem.Gems;
import com.metallurgia.guide.GuideBook;
import com.metallurgia.guide.GuideBookItem;
import com.metallurgia.guide.GuideProgress;
import com.metallurgia.guide.GuideRecipes;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModDecor;
import com.metallurgia.registry.ModDisplay;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;
import com.metallurgia.registry.ModSpecimens;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static com.metallurgia.gametest.GameTestSupport.*;

/**
 * Decoration and the rest: showcases, displays, tapestries, cosmetics, the manual, creative tabs and shaders.
 * Game tests that run inside a real game server (./gradlew runGametest, or the /test command in a world).
 * Each @GameTest method is one test; they run in an empty structure and most finish in one tick.
 */
@SuppressWarnings("removal") // makeMockServerPlayerInLevel: no replacement yet that puts the mock player in the level
public class DecorGameTests {
    /** A mineral showcase takes two blocks; taking the top half away takes the bottom one too. */
    @GameTest
    public void showcaseHalves(GameTestHelper helper) {
        var showcase = ModSpecimens.LARGE.get(Metal.TIN).get();
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, showcase.defaultBlockState());
        helper.setBlock(pos.above(), showcase.defaultBlockState().setValue(ShowcaseBlock.HALF,
                DoubleBlockHalf.UPPER));
        helper.assertBlockPresent(showcase, pos);
        helper.setBlock(pos.above(), Blocks.AIR.defaultBlockState());
        helper.assertBlockNotPresent(showcase, pos);
        helper.assertTrue(ModSpecimens.MINERALS.size() == 62, "62 minerals have specimens (with the 10 Nether and 8 End metals), got " + ModSpecimens.MINERALS.size());
        helper.succeed();
    }

    /** Every recipe the Smith's Manual shows exists and can be drawn. */
    @GameTest
    public void guideRecipesExist(GameTestHelper helper) {
        var payload = GuideBookItem.createPayload(helper.getLevel(), null);
        helper.assertTrue(payload.recipes().size() == GuideBook.recipeIds().size(),
                "The manual references " + GuideBook.recipeIds().size() + " recipes but only " + payload.recipes().size() + " exist");
        helper.succeed();
    }

    /**
     * The manual learns a material the first time it is in the inventory (and where it was found), the forging steps
     * from what the player holds (molten metal, a cast piece, a forged item), and which recipes that shows; chapters
     * open by level, discovery or creative.
     */
    @GameTest
    public void guideProgress(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        player.getInventory().clearContent();
        player.setAttached(GuideProgress.DISCOVERED, List.of());
        player.getInventory().add(ModItems.RAW.get(Metal.TIN).toStack());
        player.getInventory().add(new ItemStack(Items.IRON_INGOT));
        player.getInventory().add(ModItems.GEMS.get(Metal.RUBY).toStack());
        GuideProgress.scan(player);
        List<String> found = GuideProgress.discovered(player);
        helper.assertTrue(found.contains("tin") && found.contains("iron") && found.contains("ruby"), "Expected tin, iron and ruby to be found, got " + found);
        helper.assertTrue(found.contains("flag:gem") && !found.contains("flag:legendary"), "A ruby should open the gem chapter, not the legendary one: " + found);
        helper.assertFalse(found.contains("copper"), "Copper was never picked up");
        helper.assertTrue(player.getAttachedOrElse(GuideProgress.FOUND_AT, Map.of()).getOrDefault("tin", "").startsWith("minecraft:overworld|"),
                "Where tin was found is written down");
        var registries = helper.getLevel().registryAccess();
        helper.assertFalse(GuideRecipes.knows(registries, ForgedKind.KATANA, Metal.IRON, found, false), "No recipe before any piece is cast");
        helper.assertFalse(GuideBook.unlocked("molds", 30, found, false), "The molds open by melting a metal, not by level");
        // A second look finds nothing new (no repeats).
        GuideProgress.scan(player);
        helper.assertTrue(GuideProgress.discovered(player).size() == found.size(), "Materials should be found only once");

        helper.assertTrue(GuideBook.unlocked("gems", 1, found, false), "Finding a gem should open the gems chapter at level 1");
        helper.assertFalse(GuideBook.unlocked("netherite_forge", 50, found, false), "No smith level opens the Netherite Forge");
        helper.assertTrue(GuideBook.unlocked("netherite_forge", 1, List.of("flag:netherite_scrap"), false), "A netherite scrap does");
        helper.assertFalse(GuideBook.unlocked("damascus", 19, found, false), "Damascus needs smith level 20");
        helper.assertTrue(GuideBook.unlocked("damascus", 20, found, false), "Damascus opens at smith level 20");
        helper.assertTrue(GuideBook.unlocked("legendary", 1, List.of(), true), "Creative opens everything");
        helper.assertTrue(GuideBook.unlocked("anvil", 1, List.of(), false), "Chapters without a requirement are always open");
        // Molten metal in a crucible, a katana blade out of a mold, a forged pickaxe.
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(),
                List.of(new CrucibleContents.Liquid(Metal.TIN, 90)), 600, helper.getLevel().getGameTime(), 0, 0, 0, 0));
        player.getInventory().add(crucible);
        player.getInventory().add(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("katana_blade")));
        ItemStack pickaxe = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(pickaxe, ForgedKind.PICKAXE, Metal.IRON, 30, false, registries);
        player.getInventory().add(pickaxe);
        GuideProgress.scan(player);
        List<String> worked = GuideProgress.discovered(player);
        helper.assertTrue(worked.contains("flag:melted") && worked.contains("flag:cast") && worked.contains("cast:katana_blade:iron"), "Melting and casting are noticed: " + worked);
        helper.assertTrue(GuideBook.unlocked("molds", 1, worked, false) && GuideBook.unlocked("tools", 1, worked, false), "Molds and recipes open");
        helper.assertTrue(GuideRecipes.knows(registries, ForgedKind.KATANA, Metal.IRON, worked, false), "A cast iron katana blade shows the iron katana");
        helper.assertFalse(GuideRecipes.knows(registries, ForgedKind.KATANA, Metal.GOLD, worked, false), "...but not the golden one");
        helper.assertTrue(GuideRecipes.knows(registries, ForgedKind.SHOVEL, Metal.IRON, worked, false), "An iron pickaxe shows the other iron tools");
        helper.assertFalse(GuideRecipes.knows(registries, ForgedKind.SHOVEL, Metal.BRONZE, worked, false), "...not the bronze ones");
        helper.assertFalse(GuideRecipes.knows(registries, ForgedKind.CHESTPLATE, Metal.IRON, worked, false), "...and not the armor");
        helper.assertTrue(GuideRecipes.knownMetals(registries, ForgedKind.SHOVEL, worked, false).equals(List.of(Metal.IRON)), "Only iron shovels are known");
        helper.assertFalse(GuideRecipes.knows(registries, ForgedKind.CROWN, Metal.IGNITE, worked, false), "Fantasy pieces need a legendary metal");
        helper.succeed();
    }

    /** Decorative metalwork: a cobalt bars piece makes 8 cobalt bars (not bronze ones); a lantern needs a torch and gives light. */
    @GameTest
    public void decorativeMetalwork(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var decor = ModDecor.ITEMS;
        ItemStack bars = AssemblyRecipe.find(List.of(part(Metal.COBALT, "bars", 30, false, 1)), registries);
        helper.assertTrue(bars != null && bars.is(decor.get(ModDecor.Kind.BARS).get(Metal.COBALT).get()) && bars.getCount() == 8,
                "A cobalt bars piece makes 8 cobalt bars, got " + bars);
        ItemStack lantern = AssemblyRecipe.find(List.of(part(Metal.BRONZE, "lantern_frame", 30, false, 1), new ItemStack(Items.TORCH)), registries);
        helper.assertTrue(lantern != null && lantern.is(decor.get(ModDecor.Kind.LANTERN).get(Metal.BRONZE).get()), "Bronze frame + torch = bronze lantern");
        helper.setBlock(new BlockPos(1, 1, 1), ModDecor.BLOCKS.get(ModDecor.Kind.LANTERN).get(Metal.BRONZE).get().defaultBlockState());
        helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).getLightEmission() == 15, "Lanterns give light");
        helper.succeed();
    }

    /** Every creative tab can be built (a bad item in a tab crashes the game when the inventory opens). */
    @GameTest
    public void creativeTabsBuild(GameTestHelper helper) {
        CreativeModeTabs.tryRebuildTabContents(helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess());
        helper.succeed();
    }

    /** Display blocks: an item goes in the aimed slot (katana rack: upper or lower), the pedestal turns, breaking drops the items. */
    @GameTest
    public void displayBlocks(GameTestHelper helper) {
        var rack = ModDisplay.BLOCKS.get("oak_katana_rack").get();
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, rack.defaultBlockState());
        var display = helper.getBlockEntity(pos, DisplayBlockEntity.class);
        helper.assertTrue(display.type().slots == 2, "The katana rack holds 2");
        helper.assertTrue(rack.type().slotAt(0.5, 0.2) == 0 && rack.type().slotAt(0.5, 0.8) == 1, "Low click = lower sword, high click = upper sword");
        display.setItem(1, new ItemStack(Items.IRON_SWORD));
        helper.assertTrue(display.item(1).is(Items.IRON_SWORD) && display.item(0).isEmpty(), "The sword sits on the upper rest");
        helper.assertTrue(DisplayType.ARMORY_RACK.slotAt(0.9, 0.5) == 3, "Right side of the armory rack = 4th slot");
        helper.destroyBlock(pos);
        helper.assertItemEntityPresent(Items.IRON_SWORD, pos, 2.0);
        helper.succeed();
    }

    /** Ingot shelf: takes only the mod's ingots, stacks them in order (16 at most) and the empty hand takes the top one. */
    @GameTest
    public void ingotShelf(GameTestHelper helper) {
        var shelf = ModDisplay.BLOCKS.get("oak_ingot_shelf").get();
        helper.assertTrue(shelf.type().slots == 16 && shelf.type().stacking(), "The shelf holds 16, stacked");
        helper.assertTrue(DisplayBlock.isIngot(new ItemStack(ModItems.INGOTS.get(Metal.COBALT).get())), "A cobalt ingot goes on the shelf");
        helper.assertFalse(DisplayBlock.isIngot(new ItemStack(Items.IRON_SWORD)), "A sword does not");
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, shelf.defaultBlockState());
        var display = helper.getBlockEntity(pos, DisplayBlockEntity.class);
        helper.assertTrue(display.firstEmpty(16) == 0 && display.lastFilled(16) == -1, "Empty at first");
        for (int i = 0; i < 16; i++) display.setItem(display.firstEmpty(16), new ItemStack(ModItems.INGOTS.get(i % 2 == 0 ? Metal.COBALT : Metal.SILVER).get()));
        helper.assertTrue(display.firstEmpty(16) == -1, "Full with 16");
        helper.assertTrue(display.item(display.lastFilled(16)).is(ModItems.INGOTS.get(Metal.SILVER).get()), "The top one is the last put in");
        helper.destroyBlock(pos);
        helper.assertItemEntityPresent(ModItems.INGOTS.get(Metal.COBALT).get(), pos, 2.0);
        helper.succeed();
    }

    /** Complementary packs get labPBR (to read the mod's maps); a choice the player made is kept, other shaders are not touched. */
    @GameTest
    public void shaderDefaults(GameTestHelper helper) {
        try {
            Path dir = Files.createTempDirectory("shaderpacks");
            Files.createFile(dir.resolve("ComplementaryReimagined_r5.9.3.zip"));
            Files.createFile(dir.resolve("ComplementaryUnbound_r5.6.zip"));
            Files.createFile(dir.resolve("photon.zip"));
            Files.writeString(dir.resolve("ComplementaryUnbound_r5.6.zip.txt"), "RP_MODE=1\nBLOOM_STRENGTH=0.5\n");
            int written = ShaderDefaults.apply(dir);
            helper.assertTrue(written == 1, "Only the pack without a choice gets labPBR, changed " + written);
            String fresh = Files.readString(dir.resolve("ComplementaryReimagined_r5.9.3.zip.txt"));
            helper.assertTrue(fresh.contains("RP_MODE=3") && !fresh.contains("WORLD_SPACE_REFLECTIONS"), "labPBR is set (world-space reflections would need Advanced Color Tracing)");
            String own = Files.readString(dir.resolve("ComplementaryUnbound_r5.6.zip.txt"));
            helper.assertTrue(own.equals("RP_MODE=1\nBLOOM_STRENGTH=0.5\n"), "The player's choices are kept: " + own);
            helper.assertFalse(Files.exists(dir.resolve("photon.zip.txt")), "Other shaders are not touched");
            helper.assertTrue(ShaderDefaults.apply(dir) == 0, "Nothing more to add the second time");
            // A pack installed while the game runs: set up when Iris loads it.
            Files.createFile(dir.resolve("ComplementaryReimagined_r6.0.zip"));
            helper.assertTrue(ShaderDefaults.prepare(dir, "ComplementaryReimagined_r6.0.zip"), "A new pack is set up when it loads");
            helper.assertFalse(ShaderDefaults.prepare(dir, "photon.zip"), "Not other shaders");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        helper.succeed();
    }

    /** Shield mount hangs on a wall; the mannequin item makes a posed armor stand with arms. */
    @GameTest
    public void shieldMountAndMannequin(GameTestHelper helper) {
        helper.assertTrue(DisplayType.SHIELD_MOUNT.onWall() && DisplayType.SHIELD_MOUNT.slots == 1, "The shield mount hangs on a wall and holds 1 shield");
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE.defaultBlockState());
        var player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack mannequin = new ItemStack(ModItems.MANNEQUIN.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, mannequin);
        var hit = new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 0, 1))).add(0, 0.5, 0),
                Direction.UP, helper.absolutePos(new BlockPos(1, 0, 1)), false);
        mannequin.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        var stands = helper.getLevel().getEntitiesOfClass(ArmorStand.class, new AABB(helper.absolutePos(new BlockPos(1, 1, 1))).inflate(1));
        helper.assertTrue(stands.size() == 1 && stands.getFirst().showArms(), "The mannequin is an armor stand with arms");
        helper.succeed();
    }

    /**
     * Hair needs 2 mail rings and a cape a clasp (forged details of any metal) at the crafting table; adornment wings are
     * made at the Armor Bench from plates of their metal.
     */
    @GameTest
    public void cosmeticDetails(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var hair = AccessoryEffect.ARMOR_HAIR_COBALT;
        ItemStack rings = part(Metal.COPPER, "rings", 30, false, 1);
        ItemStack cobalt = new ItemStack(ModItems.INGOTS.get(Metal.COBALT).get());
        List<ItemStack> grid = List.of(new ItemStack(Items.STRING), cobalt, new ItemStack(Items.STRING),
                new ItemStack(hair.extra), new ItemStack(Items.AMETHYST_SHARD), new ItemStack(hair.extra),
                rings, cobalt, rings);
        var input = CraftingInput.of(3, 3, grid);
        var made = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level);
        helper.assertTrue(made.isPresent() && made.get().value().assemble(input).is(ModItems.ACCESSORIES.get(hair).get()), "Cobalt hair: string, cobalt and 2 copper rings");
        List<ItemStack> noRings = new ArrayList<>(grid);
        noRings.set(6, new ItemStack(Items.IRON_NUGGET));
        noRings.set(8, new ItemStack(Items.IRON_NUGGET));
        helper.assertFalse(level.recipeAccess().getRecipeFor(RecipeType.CRAFTING,
                CraftingInput.of(3, 3, noRings), level).isPresent(), "...not without the rings");
        var wings = AccessoryEffect.ARMOR_WINGS_IGNITE;
        ItemStack plates = part(Metal.IGNITE, "plate", 30, false, 2);
        ItemStack made2 = AssemblyRecipe.find(List.of(plates, new ItemStack(wings.extra, 2), new ItemStack(Items.IRON_NUGGET, 4)), level.registryAccess());
        helper.assertTrue(made2 != null && made2.is(ModItems.ACCESSORIES.get(wings).get()), "Ignite wings: 2 ignite plates, membranes and rivets");
        var crystal = AccessoryEffect.ARMOR_WINGS_VOID_CRYSTAL;
        ItemStack made3 = AssemblyRecipe.find(List.of(part(Metal.IGNITE, "plate", 30, false, 2), new ItemStack(crystal.extra, 2), new ItemStack(Items.IRON_NUGGET, 4),
                new ItemStack(Gems.rough(Metal.VOID_CRYSTAL), 2)), level.registryAccess());
        helper.assertTrue(made3 != null && made3.is(ModItems.ACCESSORIES.get(crystal).get()), "Void crystal wings: legendary plates + 2 void crystals");
        helper.succeed();
    }

    /**
     * 3D weapon meshes (models/item/weapons): faces become plain numbers, a triangle repeats its last corner, flat faces drop,
     * identical variant files share one mesh and a broken face names its index.
     */
    @GameTest
    public void weaponMeshFaces(GameTestHelper helper) {
        String json = "[{\"vertices\":[[0,0,0],[16,0,0],[16,16,0],[0,16,0]],\"uv\":[[0,0],[16,0],[16,16],[0,16]],\"texture\":\"atlas\"},"
                + "{\"vertices\":[[0,0,8],[8,0,8],[0,8,8]],\"uv\":[[0,0],[8,0]],\"texture\":\"glass\",\"light_emission\":15},"
                + "{\"vertices\":[[0,0,0],[4,0,0],[8,0,0],[12,0,0]],\"uv\":[[0,0],[1,0],[2,0],[3,0]],\"texture\":\"atlas\"}]";
        var mesh = WeaponMesh.read(JsonParser.parseString(json).getAsJsonArray());
        helper.assertTrue(mesh.size() == 2, "The flat face (all corners on one line) is dropped: " + mesh.size());
        float[] d = mesh.data();
        helper.assertTrue(d[3] == 1 && d[14] == 1, "Corners and UVs go from pixels to blocks (/16)");
        int t = WeaponMesh.FLOATS_PER_FACE;
        helper.assertTrue(d[t + 9] == d[t + 6] && d[t + 11] == d[t + 8] && d[t + 18] == d[t + 16], "A triangle repeats its last corner and UV");
        helper.assertTrue(mesh.texture(1).equals("glass") && mesh.light(1) == 15 && mesh.light(0) == 0, "Texture and glow are kept per face");
        var plain = WeaponMesh.read(JsonParser.parseString(
                "[{\"vertices\":[[0,0,0],[16,0,0],[16,16,0],[0,16,0]],\"uv\":[[0,0],[16,0],[16,16],[0,16]]}]").getAsJsonArray());
        helper.assertTrue(plain.texture(0).equals("atlas") && plain.light(0) == 0, "Without texture and glow: the atlas, no glow");
        var again = WeaponMesh.read(JsonParser.parseString(json).getAsJsonArray());
        helper.assertTrue(again == mesh, "The same faces in another file share one mesh");
        String error = "";
        try {
            WeaponMesh.read(JsonParser.parseString("[{\"vertices\":[],\"uv\":[],\"texture\":\"atlas\"}]").getAsJsonArray());
        } catch (JsonParseException e) {
            error = e.getMessage();
        }
        helper.assertTrue(error.startsWith("mesh_faces[0]"), "A broken face names its index: " + error);
        helper.succeed();
    }

    /** Tapestries: one per metal, hung on a wall (it falls without one) and you walk through the cloth. */
    @GameTest
    public void tapestries(GameTestHelper helper) {
        var tapestry = ModDecor.TAPESTRIES.get(Metal.COBALT).get();
        helper.assertTrue(ModDecor.TAPESTRIES.size() == Metal.ingotMetals().size(), "A banner for every metal");
        helper.setBlock(new BlockPos(1, 1, 2), Blocks.STONE.defaultBlockState());
        var state = tapestry.defaultBlockState().setValue(TapestryBlock.FACING, Direction.NORTH);
        helper.assertTrue(state.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1))), "It hangs on the stone behind it");
        helper.assertFalse(state.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(3, 1, 1))), "Without a wall it cannot hang");
        helper.succeed();
    }

    /** Gear: the shield blocks, the horse armor goes on the body, horseshoes give speed; smith orders check kind and quality. */
    @GameTest
    public void gearAndOrders(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack shield = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 3), new ItemStack(Items.IRON_NUGGET, 2),
                part(Metal.COPPER, "handle", 10, false, 1)), registries);
        helper.assertTrue(shield != null && shield.get(DataComponents.BLOCKS_ATTACKS) != null, "Forged shield should block");
        ItemStack horseArmor = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 5), new ItemStack(Items.IRON_NUGGET, 4),
                new ItemStack(Items.LEATHER, 3)), registries);
        var equippable = horseArmor == null ? null : horseArmor.get(DataComponents.EQUIPPABLE);
        helper.assertTrue(equippable != null && equippable.slot() == EquipmentSlot.BODY, "Horse armor goes on the body slot");
        ItemStack shoes = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 1), new ItemStack(Items.IRON_NUGGET, 4)), registries);
        helper.assertTrue(shoes != null && Math.abs(HorseGear.speedBonus(shoes, helper.getLevel()) - 0.08) < 0.001,
                "Common iron horseshoes (level 2) should give +8%, got " + (shoes == null ? "none" : HorseGear.speedBonus(shoes, helper.getLevel())));

        var order = new VillagerOrders.Order(ForgedKind.SHIELD, Quality.GOOD, 10);
        helper.assertFalse(VillagerOrders.fulfills(order, shield), "A common shield is below a good order");
        shield.set(ModDataComponents.PURITY.get(), 80);
        helper.assertTrue(VillagerOrders.fulfills(order, shield), "An excellent shield fulfills a good order");
        helper.assertFalse(VillagerOrders.fulfills(order, horseArmor), "Wrong item");
        helper.succeed();
    }
}
