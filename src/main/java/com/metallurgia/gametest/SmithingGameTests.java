package com.metallurgia.gametest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.IntFunction;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.casting.Heat;
import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.Reheat;
import com.metallurgia.forging.Achievements;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgeTrait;
import com.metallurgia.forging.ForgeVariation;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.Sharpening;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.Temper;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.forging.legend.LegendNames;
import com.metallurgia.forging.legend.LegendWords;
import com.metallurgia.forging.legend.MakersMark;
import com.metallurgia.forging.power.Rune;
import com.metallurgia.forging.station.BenchStation;
import com.metallurgia.forging.station.ForgingAnvilBlockEntity;
import com.metallurgia.forging.station.ForgingMenu;
import com.metallurgia.forging.station.SmithingBenchBlockEntity;
import com.metallurgia.forging.station.WeaponBenchBlock;
import com.metallurgia.gem.Gems;
import com.metallurgia.gem.LapidaryTableBlockEntity;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MiningTier;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;
import com.mojang.serialization.JsonOps;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;

import static com.metallurgia.gametest.GameTestSupport.*;

/**
 * The smith: anvil, quenching, assembly, benches, sharpening, lapidary, runes and the smith's level.
 * Game tests that run inside a real game server (./gradlew runGametest, or the /test command in a world).
 * Each @GameTest method is one test; they run in an empty structure and most finish in one tick.
 */
public class SmithingGameTests {
    /** A perfect strike on a hot piece raises purity by 8 and cools it; a strike right after is refused. */
    @GameTest
    public void anvilStrike(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ServerLevel level = helper.getLevel();
        ItemStack hot = CastPieces.hot(Metal.IRON, ModRegistries.shapeKey("katana_blade"), new Heat(level.getGameTime(), 1538));
        anvil.setPiece(hot);
        helper.assertFalse(anvil.canStrike(level), "A fresh cast must be cooled in water before it is beaten");
        hot.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.ROUGH); // as if cooled and reheated
        anvil.setPiece(hot);
        int before = anvil.temperature(level);
        helper.assertTrue(anvil.canStrike(level), "A hot rough piece should be workable");
        helper.assertTrue(anvil.strike(level, 2, 0), "Strike should be accepted");
        helper.assertTrue(anvil.piece().get(ModDataComponents.PURITY.get()) == 18, "10 + 8 = 18 purity, got " + anvil.piece().get(ModDataComponents.PURITY.get()));
        helper.assertTrue(anvil.temperature(level) < before, "A strike should cool the piece");
        helper.assertFalse(anvil.strike(level, 2, 0), "A second strike in the same tick should be refused");
        helper.succeed();
    }

    /** The Grand Smith: every craft at 30, a full armor of every metal, every kind of weapon. */
    @GameTest
    public void grandSmith(GameTestHelper helper) {
        var levels = new EnumMap<SmithSkill.Craft, Integer>(SmithSkill.Craft.class);
        for (var craft : SmithSkill.Craft.values()) levels.put(craft, 30);
        List<String> forged = new ArrayList<>();
        helper.assertTrue(Achievements.missing(forged, levels) > 0, "Nothing forged: not yet");
        for (Metal metal : Achievements.armorMetals()) {
            for (String kind : List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS")) forged.add(kind + ":" + metal.id());
        }
        for (String weapon : Achievements.WEAPONS) forged.add(weapon + ":iron");
        helper.assertTrue(Achievements.missing(forged, levels) == 0, "Everything made: a Grand Smith");
        levels.put(SmithSkill.Craft.LAPIDARY, 29);
        helper.assertTrue(Achievements.missing(forged, levels) == 1, "One craft below 30: one thing missing");
        helper.succeed();
    }

    /** A skilled smith: a piece cools less on each strike and keeps its heat longer while being worked. */
    @GameTest
    public void smithKeepsHeat(GameTestHelper helper) {
        helper.assertTrue(SmithSkill.ease(1) == 0F && Math.abs(SmithSkill.ease(50) - 0.5F) < 0.001F, "Level 1: no ease; level 50: half");
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ServerLevel level = helper.getLevel();
        long now = level.getGameTime();
        ItemStack hot = CastPieces.hot(Metal.IRON, ModRegistries.shapeKey("katana_blade"), new Heat(now - 100, 1538));
        hot.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.ROUGH);
        anvil.setPiece(hot);
        helper.assertTrue(anvil.strike(level, 2, 0, 0.5F), "Strike accepted");
        long cast = anvil.piece().get(ModDataComponents.HEAT.get()).castTime();
        helper.assertTrue(cast == now - 100 - Math.round(FurnaceConfig.STRIKE_COOLING_TICKS.get() * 0.5F), "Half the strike's cooling, got " + (now - 100 - cast));
        anvil.holdHeat(0.5F);
        anvil.holdHeat(0.5F);
        helper.assertTrue(anvil.piece().get(ModDataComponents.HEAT.get()).castTime() == cast + 1, "Two half ticks held: one tick less cooling");
        helper.succeed();
    }

    /** The minigame's button carries the strike and the spot it hit; anything past the last spot is refused. */
    @GameTest
    public void anvilStrikeButton(GameTestHelper helper) {
        helper.assertTrue(ForgingMenu.MAX_BUTTON == 2 + 3 * 1024, "32 × 32 spots, 3 kinds of strike");
        var menu = new ForgingMenu(0, helper.makeMockPlayer(GameType.SURVIVAL).getInventory());
        helper.assertTrue(menu.clickMenuButton(helper.makeMockPlayer(GameType.SURVIVAL), 2 + 3 * 1024), "The last spot is a valid button");
        helper.assertFalse(menu.clickMenuButton(helper.makeMockPlayer(GameType.SURVIVAL), 3 + 3 * 1024), "Past it is refused");
        helper.succeed();
    }

    /** From 75 purity on, a good strike gives nothing and a perfect one +3, whatever the hammer; below 75 it is still +8. */
    @GameTest(maxTicks = 40)
    public void anvilRefining(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ItemStack hot = CastPieces.hot(Metal.IRON, ModRegistries.shapeKey("katana_blade"), new Heat(helper.getLevel().getGameTime(), 1538));
        hot.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.ROUGH);
        hot.set(ModDataComponents.PURITY.get(), 75);
        anvil.setPiece(hot);
        helper.assertTrue(anvil.strike(helper.getLevel(), 1, 0) && anvil.piece().get(ModDataComponents.PURITY.get()) == 75, "A good strike no longer raises it");
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(anvil.strike(helper.getLevel(), 2, 10) && anvil.piece().get(ModDataComponents.PURITY.get()) == 78, "A perfect one gives +3, with no bonus");
            ItemStack below = anvil.piece().copy();
            below.set(ModDataComponents.PURITY.get(), 74);
            anvil.setPiece(below);
        });
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(anvil.strike(helper.getLevel(), 2, 0) && anvil.piece().get(ModDataComponents.PURITY.get()) == 82, "Below 75 a perfect strike still gives +8");
            helper.succeed();
        });
    }

    /** The road of a piece: cast → water (rough) → reheated → beaten until forged → assembled; the third miss breaks it. */
    @GameTest(maxTicks = 100)
    public void quenchAndForge(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var shape = ModRegistries.shapeKey("dagger_blade");
        ItemStack cast = CastPieces.hot(Metal.COPPER, shape, new Heat(level.getGameTime(), 1085));
        helper.assertFalse(Reheat.canReheat(cast), "A fresh cast must cool down before it is reheated");
        ItemStack rough = HotPieceItem.quench(level, cast);
        helper.assertTrue(rough.is(ModItems.CAST_PIECE.get()) && CastPieces.stage(rough) == PieceStage.ROUGH
                && !rough.has(ModDataComponents.QUENCHED.get()), "Water turns a fresh cast into a rough piece (not hardened yet)");
        helper.assertTrue(rough.get(ModDataComponents.PURITY.get()) == FurnaceConfig.START_PURITY.get(), "Cooling in water costs no purity");
        ItemStack inAir = CastPieces.cooled(CastPieces.hot(Metal.COPPER, shape, new Heat(level.getGameTime(), 1085)));
        helper.assertTrue(inAir.get(ModDataComponents.PURITY.get()) == FurnaceConfig.START_PURITY.get() - CastPieces.AIR_COOLING_LOSS, "Cooling in the air stresses the metal");
        helper.assertTrue(Reheat.canReheat(rough), "A rough piece goes back to the fire");
        helper.assertTrue(AssemblyRecipe.find(List.of(rough, new ItemStack(ModItems.LEATHER_GRIP.get())), level.registryAccess()) == null, "A rough blade cannot be assembled");

        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        anvil.setPiece(CastPieces.hot(Metal.COPPER, shape, new Heat(level.getGameTime(), 1085)));
        helper.assertTrue(anvil.needsQuench() && !anvil.canStrike(level), "The anvil refuses a fresh cast");
        ItemStack reheated = CastPieces.hot(Metal.COPPER, shape, new Heat(level.getGameTime(), 1085));
        CastPieces.copyForging(rough, reheated); // what Reheat does
        anvil.setPiece(reheated);
        int perfects = (ForgingAnvilBlockEntity.workNeeded(anvil.difficulty(level)) + 1) / 2; // a perfect strike counts twice
        for (int i = 0; i < perfects; i++) {
            final boolean last = i == perfects - 1;
            helper.runAfterDelay(1 + 5 * i, () -> {
                helper.assertFalse(CastPieces.isForged(anvil.piece()), "Not forged before the last strike");
                anvil.strike(helper.getLevel(), 2, 0);
                if (last) helper.assertTrue(anvil.lastEvent() == ForgingAnvilBlockEntity.StrikeEvent.FORGED, "The last strike forges it");
            });
        }
        int after = 1 + 5 * perfects;
        helper.runAfterDelay(after, () -> {
            ItemStack forged = CastPieces.cooled(anvil.piece());
            helper.assertTrue(CastPieces.isForged(forged), "It stays forged when it cools");
            ItemStack dagger = AssemblyRecipe.find(List.of(forged, new ItemStack(ModItems.LEATHER_GRIP.get())), helper.getLevel().registryAccess());
            helper.assertTrue(dagger != null && dagger.is(ModItems.FORGED.get(ForgedKind.DAGGER).get()), "A forged dagger blade makes a dagger");
            ItemStack another = CastPieces.hot(Metal.COPPER, shape, new Heat(helper.getLevel().getGameTime(), 1085));
            CastPieces.copyForging(rough, another);
            anvil.setPiece(another);
        });
        for (int i = 0; i < ForgingAnvilBlockEntity.MAX_CRACKS; i++) {
            helper.runAfterDelay(after + 1 + 5 * i, () -> anvil.strike(helper.getLevel(), 0, 0));
        }
        helper.runAfterDelay(after + 2 + 5 * ForgingAnvilBlockEntity.MAX_CRACKS, () -> {
            helper.assertTrue(anvil.piece().isEmpty() && anvil.lastEvent() == ForgingAnvilBlockEntity.StrikeEvent.BROKE, "Three misses break the piece");
            helper.succeed();
        });
    }

    /** Assembling forged items applies metal stats, quality and quenching exactly as designed. */
    @GameTest
    public void assemblyStats(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        // Iron pickaxe head, Common quality (purity 30), not quenched = vanilla iron pickaxe: 250 uses, 3 attack.
        ItemStack head = part(Metal.IRON, "pickaxe_head", 30, false, 1);
        ItemStack pickaxe = AssemblyRecipe.find(List.of(head, new ItemStack(ModItems.WOODEN_HANDLE.get())), registries);
        helper.assertTrue(pickaxe != null && pickaxe.is(ModItems.FORGED.get(ForgedKind.PICKAXE).get()), "Pickaxe head + wooden handle should make a forged pickaxe");
        helper.assertTrue(AssemblyRecipe.find(List.of(head, new ItemStack(Items.STICK)), registries) == null, "A bare stick is no longer a handle");
        helper.assertTrue(pickaxe.getMaxDamage() == 250, "Common iron pickaxe should have 250 uses, got " + pickaxe.getMaxDamage());
        helper.assertTrue(attack(pickaxe) == 3.0, "Common iron pickaxe attack modifier should be 3, got " + attack(pickaxe));
        helper.assertTrue(pickaxe.get(DataComponents.TOOL) != null, "Pickaxe should be a mining tool");

        // Excellent (purity 80) and quenched: 250 x 1.35 x 1.10 = 371 uses.
        ItemStack fine = AssemblyRecipe.find(List.of(part(Metal.IRON, "pickaxe_head", 80, true, 1), new ItemStack(ModItems.WOODEN_HANDLE.get())), registries);
        helper.assertTrue(fine != null && fine.getMaxDamage() == 371, "Excellent quenched pickaxe should have 371 uses, got " + (fine == null ? "none" : fine.getMaxDamage()));
        var durabilityRegistries = helper.getLevel().registryAccess();
        ItemStack steelPick = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(steelPick, ForgedKind.PICKAXE, Metal.STEEL, 30, false, durabilityRegistries);
        helper.assertTrue(steelPick.getMaxDamage() == 390, "Above iron only 40% of the difference counts: 390 uses, got " + steelPick.getMaxDamage());
        ItemStack bestPick = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(bestPick, ForgedKind.PICKAXE, Metal.IRON, 100, true, 0, Temper.BLUE, 50, durabilityRegistries);
        helper.assertTrue(bestPick.getMaxDamage() == 400, "All the bonuses together stop at x1.6: 400 uses, got " + bestPick.getMaxDamage());

        // Iron longsword, Common: (3 + 2) x 1.15 = 5.75 attack.
        ItemStack sword = AssemblyRecipe.find(List.of(part(Metal.IRON, "longsword_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1),
                new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(sword != null && Math.abs(attack(sword) - 5.75) < 0.001, "Common iron longsword attack should be 5.75, got " + (sword == null ? "none" : attack(sword)));

        // Iron chestplate: 4 plates + 4 nuggets + 2 leather -> 6 armor.
        ItemStack chest = AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, 4), new ItemStack(Items.IRON_NUGGET, 4),
                new ItemStack(Items.LEATHER, 2)), registries);
        helper.assertTrue(chest != null && chest.get(DataComponents.EQUIPPABLE) != null, "Plates should make a wearable chestplate");

        // Wrong extras: no result.
        helper.assertTrue(AssemblyRecipe.find(List.of(head, new ItemStack(Items.DIRT)), registries) == null, "Dirt is not part of any recipe");

        // Recycling: a cast piece melts back whole, a forged item gives half of the metal of its head.
        int headAmount = registries.lookupOrThrow(ModRegistries.MOLD_SHAPE).getOrThrow(ModRegistries.shapeKey("pickaxe_head")).value().amount();
        var piece = Crucibles.componentMelting(head, registries);
        helper.assertTrue(piece != null && piece.metal() == Metal.IRON && piece.amount() == headAmount, "Cast pickaxe head should melt into " + headAmount + " mB of iron");
        var recycled = Crucibles.componentMelting(pickaxe, registries);
        helper.assertTrue(recycled != null && recycled.amount() == headAmount / 2, "Forged pickaxe should melt into " + headAmount / 2 + " mB, got " + (recycled == null ? "none" : recycled.amount()));
        helper.succeed();
    }

    /**
     * Metalworking Table: tongs (4x4 pattern) are found anywhere in the grid and mirrored; the vanilla
     * crafting table no longer makes them. Forged hammers of better metals give a bigger anvil bonus.
     */
    @GameTest
    public void metalworkingAndHammers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack c = new ItemStack(Items.COPPER_INGOT), s = new ItemStack(Items.STICK), e = ItemStack.EMPTY;
        // Tongs pattern "C  C" / " CC " / " SS " placed in the bottom rows of the 4x4 grid.
        List<ItemStack> grid = List.of(e, e, e, e, c, e, e, c, e, c, c, e, e, s, s, e);
        var input = CraftingInput.ofPositioned(4, 4, grid).input();
        var recipe = level.recipeAccess().getRecipeFor(ModRecipes.METALWORKING.get(), input, level);
        helper.assertTrue(recipe.isPresent() && recipe.get().value().assemble(input).is(ModItems.TONGS.get()), "The table should make tongs");
        var vanilla = CraftingInput.of(3, 2, List.of(c, e, c, e, s, e));
        helper.assertTrue(level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, vanilla, level).isEmpty(),
                "The vanilla crafting table should not make tongs any more");
        // Smith's hammer: its pattern has an empty 4th column, so it must match the 3-wide filled area.
        List<ItemStack> hammerGrid = List.of(c, c, c, e, c, c, c, e, e, s, e, e, e, s, e, e);
        var hammerInput = CraftingInput.ofPositioned(4, 4, hammerGrid).input();
        helper.assertTrue(level.recipeAccess().getRecipeFor(ModRecipes.METALWORKING.get(), hammerInput, level)
                .map(r -> r.value().assemble(hammerInput).is(ModItems.SMITH_HAMMER.get())).orElse(false), "The table should make the smith's hammer");

        var registries = level.registryAccess();
        var basic = SmithHammerItem.bonus(new ItemStack(ModItems.SMITH_HAMMER.get()), registries);
        ItemStack tinHammer = ModItems.FORGED.get(ForgedKind.HAMMER).toStack();
        ForgedStats.apply(tinHammer, ForgedKind.HAMMER, Metal.TIN, 30, false, registries);
        ItemStack astralHammer = ModItems.FORGED.get(ForgedKind.HAMMER).toStack();
        ForgedStats.apply(astralHammer, ForgedKind.HAMMER, Metal.ASTRALIUM, 30, false, registries);
        var tin = SmithHammerItem.bonus(tinHammer, registries);
        var astral = SmithHammerItem.bonus(astralHammer, registries);
        helper.assertTrue(basic.zone() == 0 && tin.zone() > 0 && astral.zone() > tin.zone(), "Better metal = wider zone");
        helper.assertTrue(astral.speed() < tin.speed() && tin.speed() < 1F, "Better metal = slower marker");
        helper.assertTrue(astral.extraPurity() == 2 && tin.extraPurity() == 0, "Astralium hammer gives +2 purity on perfect strikes");

        // A perfect streak of 10 adds 10% to the stats: Common iron pickaxe attack 3 -> 3.3.
        ItemStack streaked = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(streaked, ForgedKind.PICKAXE, Metal.IRON, 30, false, 10, registries);
        helper.assertTrue(Math.abs(attack(streaked) - 3.3) < 0.001, "Streak 10 should give attack 3.3, got " + attack(streaked));
        helper.succeed();
    }

    /** Chainmail: the rings mold makes 8 finished rings per ingot; 16 rings + 2 leather = mail shirt, lighter than the plate chestplate. */
    @GameTest(maxTicks = 400)
    public void chainmail(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var shapes = registries.lookupOrThrow(ModRegistries.MOLD_SHAPE);
        var wire = shapes.getOrThrow(ModRegistries.shapeKey("wire")).value();
        var ringsShape = shapes.getOrThrow(ModRegistries.shapeKey("rings")).value();
        helper.assertTrue(wire.amount() == 90 && wire.pieces() == 4 && ringsShape.amount() == 90 && ringsShape.pieces() == 8, "1 ingot = 4 wires or 8 rings");
        BlockPos moldPos = new BlockPos(1, 1, 1);
        helper.setBlock(moldPos, ModBlocks.CASTING_MOLD.get().defaultBlockState());
        var mold = helper.getBlockEntity(moldPos, CastingMoldBlockEntity.class);
        mold.setMold(ModItems.CERAMIC_MOLD.get().withShape(ModRegistries.shapeKey("rings")));
        mold.fill(helper.getLevel(), Metal.IRON, 90);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mold.phase() == CastingMoldBlockEntity.Phase.HOT, "Waiting for the rings: " + mold.phase()))
                .thenExecute(() -> {
                    ItemStack rings = mold.takePiece(helper.getLevel());
                    helper.assertTrue(rings.getCount() == 8 && rings.get(ModDataComponents.CAST_METAL.get()) == Metal.IRON && CastPieces.isForged(rings),
                            "One cast = 8 finished iron rings, got " + rings);
                    var melt = Crucibles.componentMelting(rings.copyWithCount(1), registries);
                    helper.assertTrue(melt != null && melt.amount() == 11, "One ring melts back into its own share (11 mB), not the whole cast");
                    ItemStack shirt = AssemblyRecipe.find(List.of(rings.copyWithCount(16), new ItemStack(Items.LEATHER, 2)), registries);
                    helper.assertTrue(shirt != null && shirt.is(ModItems.FORGED.get(ForgedKind.MAIL_SHIRT).get()), "16 rings + 2 leather = mail shirt");
                    ItemStack plate = ModItems.FORGED.get(ForgedKind.CHESTPLATE).toStack();
                    ForgedStats.apply(plate, ForgedKind.CHESTPLATE, Metal.IRON, 30, false, registries);
                    helper.assertTrue(armor(shirt) < armor(plate) && armor(shirt) > 0, "Mail protects less than plate: " + armor(shirt) + " vs " + armor(plate));
                })
                .thenSucceed();
    }

    /** Tempering: colors change every 10 s; a straw blade makes a harder (more damage) but shorter-lived sword than a blue one. */
    @GameTest
    public void tempering(GameTestHelper helper) {
        helper.assertTrue(Temper.at(0, 0) == Temper.STRAW
                && Temper.at(0, 150) == Temper.STRAW
                && Temper.at(0, 250) == Temper.BRONZE
                && Temper.at(0, 10000) == Temper.BLUE, "Straw, then bronze after 10 s, blue at the end");
        helper.assertTrue(Temper.secondsToNext(0, 0) == 10 && Temper.secondsToNext(0, 190) == 1
                && Temper.secondsToNext(0, 10000) == 0, "It tells how long the color has left");
        var registries = helper.getLevel().registryAccess();
        ItemStack strawBlade = part(Metal.IRON, "longsword_blade", 30, true, 1);
        strawBlade.set(ModDataComponents.TEMPER.get(), Temper.STRAW);
        ItemStack blueBlade = part(Metal.IRON, "longsword_blade", 30, true, 1);
        blueBlade.set(ModDataComponents.TEMPER_START.get(), 0L); // never locked -> blue
        ItemStack straw = AssemblyRecipe.find(List.of(strawBlade, part(Metal.COPPER, "guard", 10, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        ItemStack blue = AssemblyRecipe.find(List.of(blueBlade, part(Metal.COPPER, "guard", 10, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(straw != null && blue != null, "Both swords should assemble");
        helper.assertTrue(attack(straw) > attack(blue) && straw.getMaxDamage() < blue.getMaxDamage(), "Straw: more damage, less durability than blue");
        helper.assertTrue(blue.get(ModDataComponents.TEMPER.get()) == Temper.BLUE, "An unlocked piece ends blue");
        helper.succeed();
    }

    /** Maker's mark: the smith's name goes on the item; a masterwork gets a golden legendary name that stays the same. */
    @GameTest
    public void makersMark(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack common = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(common, ForgedKind.LONGSWORD, Metal.IRON, 30, false, helper.getLevel().registryAccess());
        MakersMark.apply(common, player, helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        helper.assertTrue(player.getName().getString().equals(common.get(ModDataComponents.FORGER.get())), "The smith's name is on the item");
        helper.assertFalse(common.has(DataComponents.CUSTOM_NAME), "A common item gets no legendary name");
        ItemStack master = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(master, ForgedKind.LONGSWORD, Metal.IRON, 100, false, helper.getLevel().registryAccess());
        MakersMark.apply(master, player, helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        helper.assertTrue(master.has(DataComponents.CUSTOM_NAME) && master.has(DataComponents.LORE), "A masterwork gets a name and a story");
        helper.assertTrue(master.get(DataComponents.LORE).lines().size() == 2, "The story has two lines");
        helper.succeed();
    }

    /** Smith skill: experience raises the level; a level 41 smith forges a stronger, longer-lasting sword than a level 1 one. */
    @GameTest
    public void smithSkill(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var weapons = SmithSkill.Craft.WEAPONS;
        helper.assertTrue(SmithSkill.level(player, weapons) == 1, "A new smith is level 1");
        SmithSkill.addXp(player, weapons, SmithSkill.xpForNext(1));
        helper.assertTrue(SmithSkill.level(player, weapons) == 2, "Enough experience: level 2");
        helper.assertTrue(SmithSkill.level(player, SmithSkill.Craft.ARMOR) == 1, "Each craft has its own level");
        helper.assertTrue(SmithSkill.Craft.ofPiece(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("plate"))) == SmithSkill.Craft.ARMOR
                && SmithSkill.Craft.ofPiece(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("bow_limb"))) == SmithSkill.Craft.ARCHERY
                && SmithSkill.Craft.ofPiece(CastPieces.cold(Metal.IRON, ModRegistries.shapeKey("katana_blade"))) == weapons, "The anvil counts the piece's craft");
        helper.assertTrue(SmithSkill.levelOf(1_000_000) == SmithSkill.MAX_LEVEL, "The level stops at 50");
        helper.assertTrue(SmithSkill.Rank.of(1) == SmithSkill.Rank.BRONZE && SmithSkill.Rank.of(9) == SmithSkill.Rank.BRONZE
                && SmithSkill.Rank.of(10) == SmithSkill.Rank.SILVER && SmithSkill.Rank.of(29) == SmithSkill.Rank.GOLD
                && SmithSkill.Rank.of(49) == SmithSkill.Rank.ADAMANTITE && SmithSkill.Rank.of(50) == SmithSkill.Rank.GRANDMASTER
                && SmithSkill.Rank.SILVER.to() == 19 && SmithSkill.Rank.GRANDMASTER.next() == null, "A new title every 10 levels");
        var registries = helper.getLevel().registryAccess();
        List<ItemStack> grid = List.of(part(Metal.IRON, "longsword_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get()));
        ItemStack novice = AssemblyRecipe.find(grid, registries, 1);
        ItemStack master = AssemblyRecipe.find(grid, registries, 41);
        helper.assertTrue(attack(master) > attack(novice) && master.getMaxDamage() > novice.getMaxDamage(), "A skilled smith makes a better sword");
        helper.succeed();
    }

    /** No two bench recipes take the same parts (the first one found would always win), and the leggings have their own. */
    @GameTest
    public void assemblyRecipesAreDistinct(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        Map<String, String> seen = new HashMap<>();
        for (var holder : registries.lookupOrThrow(ModRegistries.ASSEMBLY).listElements().toList()) {
            AssemblyRecipe recipe = holder.value();
            var json = AssemblyRecipe.CODEC.encodeStart(ops, recipe).getOrThrow().getAsJsonObject();
            json.remove("result");
            json.remove("count");
            List<String> extras = new ArrayList<>();
            if (json.has("extras")) json.remove("extras").getAsJsonArray().forEach(e -> extras.add(e.toString()));
            Collections.sort(extras);
            String parts = json + " " + extras;
            String other = seen.put(parts, holder.key().identifier().toString());
            helper.assertTrue(other == null, other + " and " + holder.key().identifier() + " take the same parts");
        }
        IntFunction<ItemStack> armor = plates -> AssemblyRecipe.find(List.of(part(Metal.IRON, "plate", 30, false, plates),
                new ItemStack(Items.IRON_NUGGET, 4), new ItemStack(Items.LEATHER, 2)), registries);
        ItemStack chestplate = armor.apply(4), leggings = armor.apply(3);
        helper.assertTrue(chestplate != null && chestplate.is(ModItems.FORGED.get(ForgedKind.CHESTPLATE).get()), "4 plates + 4 rivets + 2 leather = chestplate");
        helper.assertTrue(leggings != null && leggings.is(ModItems.FORGED.get(ForgedKind.LEGGINGS).get()), "3 plates + 4 rivets + 2 leather = leggings");
        helper.succeed();
    }

    /** Repair: a perfect strike uses one nugget of the same metal and gives back 15% durability; a full item cannot be struck. */
    @GameTest
    public void anvilRepair(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ItemStack pickaxe = pickaxe(MiningTier.IRON, level.registryAccess()); // a silver pickaxe
        int max = pickaxe.getMaxDamage();
        pickaxe.setDamageValue(max / 2);
        helper.assertTrue(ForgingAnvilBlockEntity.accepts(pickaxe), "A forged item can be put on the anvil");
        anvil.setPiece(pickaxe);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().add(new ItemStack(ModItems.NUGGETS.get(Metal.SILVER).get(), 2));
        helper.assertTrue(anvil.canStrike(level) && anvil.repairNuggets(player) == 2, "Damaged item + 2 nuggets: ready to repair");
        helper.assertTrue(anvil.repairStrike(level, player, 2), "Perfect repair strike should be accepted");
        int expected = max / 2 - Math.round(max * 0.15F);
        helper.assertTrue(anvil.piece().getDamageValue() == expected, "Damage should drop to " + expected + ", got " + anvil.piece().getDamageValue());
        helper.assertTrue(anvil.repairNuggets(player) == 1, "One nugget should be used");
        helper.assertFalse(anvil.strike(level, 2, 0), "Forging strikes do not work on finished items");
        helper.succeed();
    }

    /**
     * The sharpening minigame's result: a perfect edge = +3 damage; a loose blade keeps its edge and passes it on to the
     * weapon; overheating takes the temper away; maces have no edge.
     */
    @GameTest
    public void sharpeningMinigame(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack katana = ModItems.FORGED.get(ForgedKind.KATANA).toStack();
        ForgedStats.apply(katana, ForgedKind.KATANA, Metal.IRON, 30, false, registries);
        player.setItemInHand(InteractionHand.MAIN_HAND, katana);
        Sharpening.apply(katana, 100, false, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(Sharpening.bonus(katana) == 3.0F && katana.getOrDefault(ModDataComponents.SHARPNESS.get(), 0) == 40, "A perfect edge: +3 for 40 hits");
        Sharpening.apply(katana, 50, false, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(Sharpening.bonus(katana) == 1.5F, "A half edge: +1.5, got " + Sharpening.bonus(katana));
        ItemStack mace = ModItems.FORGED.get(ForgedKind.FLANGED_MACE).toStack();
        helper.assertFalse(Sharpening.canSharpen(mace), "Maces have no edge");
        // A loose blade, tempered straw, sharpened too hot: it loses the temper but keeps the edge for the dagger.
        ItemStack blade = part(Metal.IRON, "dagger_blade", 30, false, 1);
        blade.set(ModDataComponents.TEMPER.get(), Temper.STRAW);
        helper.assertTrue(Sharpening.sharpenablePiece(blade), "A forged loose blade can be sharpened");
        Sharpening.apply(blade, 80, true, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!blade.has(ModDataComponents.TEMPER.get()) && blade.getOrDefault(ModDataComponents.EDGE.get(), 0) == 80, "Too hot: no temper, edge 80");
        ItemStack dagger = AssemblyRecipe.find(List.of(blade, new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(dagger != null && dagger.getOrDefault(ModDataComponents.EDGE.get(), 0) == 80 && dagger.getOrDefault(ModDataComponents.SHARPNESS.get(), 0) == 40,
                "The dagger comes out with the blade's edge");
        helper.assertTrue(Sharpening.useEdge(dagger) == 2.4F, "An 80% edge hits for +2.4");
        helper.succeed();
    }

    /** Folding hot steel with nickel 3 times makes Damascus steel; its sharpened edge lasts twice as long. */
    @GameTest
    public void damascusAndSharpening(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        anvil.setPiece(CastPieces.hot(Metal.STEEL, ModRegistries.shapeKey("longsword_blade"), new Heat(level.getGameTime(), 1500)));
        ItemStack nickel = new ItemStack(ModItems.INGOTS.get(Metal.NICKEL).get(), 3);
        helper.assertTrue(anvil.fold(level, new ItemStack(Items.IRON_INGOT)) == null, "Only nickel folds into steel");
        for (int i = 0; i < ForgingAnvilBlockEntity.DAMASCUS_FOLDS; i++) anvil.fold(level, nickel);
        helper.assertTrue(nickel.isEmpty(), "Each fold uses one ingot");
        helper.assertTrue(anvil.piece().get(ModDataComponents.CAST_METAL.get()) == Metal.DAMASCUS_STEEL, "3 folds should make Damascus steel");

        ItemStack steel = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(steel, ForgedKind.LONGSWORD, Metal.STEEL, 30, false, level.registryAccess());
        ItemStack damascus = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(damascus, ForgedKind.LONGSWORD, Metal.DAMASCUS_STEEL, 30, false, level.registryAccess());
        helper.assertTrue(attack(damascus) > attack(steel), "Damascus should hit harder than steel");
        helper.assertTrue(Sharpening.sharpenable(steel) && Sharpening.hits(steel) == 40 && Sharpening.hits(damascus) == 80, "Edge: 40 hits, 80 for Damascus");
        steel.set(ModDataComponents.SHARPNESS.get(), 1);
        helper.assertTrue(Sharpening.useEdge(steel) == Sharpening.BONUS && Sharpening.useEdge(steel) == 0, "The last sharp hit gives the bonus, then it is dull");
        helper.succeed();
    }

    /** Engraving: a wind rune (emerald) adds +10% speed; a second rune is refused. */
    @GameTest
    public void runes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(0, 0, 0);
        helper.setBlock(pos, ModBlocks.FORGING_ANVIL.get().defaultBlockState());
        var anvil = helper.getBlockEntity(pos, ForgingAnvilBlockEntity.class);
        ItemStack boots = ModItems.FORGED.get(ForgedKind.BOOTS).toStack();
        ForgedStats.apply(boots, ForgedKind.BOOTS, Metal.IRON, 30, false, level.registryAccess());
        anvil.setPiece(boots);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.giveExperienceLevels(10);
        ItemStack emerald = new ItemStack(Items.EMERALD, 2);
        anvil.engrave(level, player, emerald);
        helper.assertTrue(anvil.piece().get(ModDataComponents.RUNE.get()) == Rune.WIND, "Emerald should engrave a wind rune");
        helper.assertTrue(emerald.getCount() == 1 && player.experienceLevel == 7, "Engraving costs the gem and 3 levels");
        boolean speed = anvil.piece().get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().stream()
                .anyMatch(e -> e.attribute().equals(Attributes.MOVEMENT_SPEED) && e.modifier().amount() == 0.10);
        helper.assertTrue(speed, "Wind rune should add +10% speed");
        anvil.engrave(level, player, emerald);
        helper.assertTrue(emerald.getCount() == 1, "A second rune is refused");
        helper.succeed();
    }

    /** The cutting minigame's end: a clean cut drops a fine piece and teaches the lapidary; a broken stone gives half back. */
    @GameTest
    public void lapidaryMinigame(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.LAPIDARY_TABLE.get().defaultBlockState());
        var table = helper.getBlockEntity(pos, LapidaryTableBlockEntity.class);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack rough = new ItemStack(Gems.rough(Metal.RUBY), 9);
        while (table.addGem(rough)) rough.shrink(1);
        int cost = Gems.cost(helper.getLevel().registryAccess(), table.cutId());
        helper.assertTrue(table.ready(helper.getLevel().registryAccess()), "Enough stones for the cut");
        int before = table.gems();
        helper.assertTrue(table.finishCut(helper.getLevel(), player, 100, 100) != null && table.gems() == before - cost, "A clean cut uses the stones");
        helper.assertTrue(SmithSkill.xp(player, SmithSkill.Craft.LAPIDARY) > 0, "The lapidary learns");
        if (table.ready(helper.getLevel().registryAccess())) {
            int left = table.gems(), xp = SmithSkill.xp(player, SmithSkill.Craft.LAPIDARY);
            table.breakCut(helper.getLevel(), player);
            helper.assertTrue(SmithSkill.xp(player, SmithSkill.Craft.LAPIDARY) == xp + 1, "A broken stone still teaches a little");
            helper.assertTrue(table.gems() == left - cost, "A broken stone takes the cut's stones");
            int back = 0;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).is(Gems.rough(Metal.RUBY))) back += player.getInventory().getItem(i).getCount();
            }
            helper.assertTrue(back == cost / 2, "Half of them come back, got " + back);
        }
        helper.succeed();
    }

    /** Great pieces come out different: up to 8% either way, and a masterwork with a trait of its kind. A plain one stays as it was. */
    @GameTest
    public void masterworksVary(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var random = RandomSource.create(7);
        ItemStack master = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(master, ForgedKind.LONGSWORD, Metal.IRON, 100, false, registries);
        double baseAttack = attack(master);
        int baseDurability = master.getMaxDamage();
        Set<ForgeTrait> traits = new HashSet<>();
        Set<Integer> durabilities = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            ItemStack copy = master.copy();
            ForgeVariation.apply(copy, random);
            var trait = copy.get(ModDataComponents.FORGE_TRAIT.get());
            helper.assertTrue(trait != null, "Every masterwork has a trait");
            traits.add(trait);
            durabilities.add(copy.getMaxDamage());
            if (trait != ForgeTrait.TOUGH) helper.assertTrue(Math.abs(copy.getMaxDamage() / (double) baseDurability - 1) <= 0.09, "Durability within 8%");
            if (trait != ForgeTrait.SHARP) helper.assertTrue(Math.abs(attack(copy) / baseAttack - 1) <= 0.09, "Strength within 8%");
        }
        helper.assertTrue(traits.equals(Set.of(ForgeTrait.SHARP, ForgeTrait.NIMBLE,
                ForgeTrait.BALANCED, ForgeTrait.TOUGH)), "A sword gets the weapon traits: " + traits);
        helper.assertTrue(durabilities.size() > 5, "They come out different");
        ItemStack excellent = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(excellent, ForgedKind.LONGSWORD, Metal.IRON, 80, false, registries);
        ForgeVariation.apply(excellent, random);
        helper.assertFalse(excellent.has(ModDataComponents.FORGE_TRAIT.get()), "An excellent piece varies but has no trait");
        ItemStack good = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(good, ForgedKind.LONGSWORD, Metal.IRON, 60, false, registries);
        ItemStack goodBefore = good.copy();
        ForgeVariation.apply(good, random);
        helper.assertTrue(ItemStack.isSameItemSameComponents(good, goodBefore), "Below excellent nothing changes");
        ItemStack boots = ModItems.FORGED.get(ForgedKind.BOOTS).toStack();
        ForgedStats.apply(boots, ForgedKind.BOOTS, Metal.IRON, 100, false, registries);
        ForgeVariation.give(boots, ForgedKind.BOOTS, ForgeTrait.LIGHT);
        helper.assertTrue(boots.get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().stream()
                .anyMatch(e -> e.attribute().equals(Attributes.MOVEMENT_SPEED)), "Light boots make you faster");
        ItemStack pickaxe = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(pickaxe, ForgedKind.PICKAXE, Metal.IRON, 100, false, registries);
        float before = pickaxe.get(DataComponents.TOOL).rules().get(1).speed().orElse(0F);
        ForgeVariation.give(pickaxe, ForgedKind.PICKAXE, ForgeTrait.SWIFT);
        helper.assertTrue(pickaxe.get(DataComponents.TOOL).rules().get(1).speed().orElse(0F) > before * 1.2F, "A swift pickaxe mines faster");
        helper.succeed();
    }

    /** The word bank: every place has its words, every text fills its slots in both languages, and the biomes land where they should. */
    @GameTest
    public void legendWords(GameTestHelper helper) {
        for (var region : LegendWords.Region.values()) {
            helper.assertTrue(region.nouns.length >= 10 && region.adjectives.length >= 8 && region.lines.length >= 5, region + " has enough words");
            for (String[] noun : region.nouns) helper.assertTrue(noun[0].matches("(do|da|dos|das) .*"), "A noun says its gender: " + noun[0]);
            for (String[] line : region.lines) helper.assertTrue(line[0].contains("%3$s") && line[1].contains("%3$s"), "A place line speaks of the title: " + line[0]);
        }
        for (var use : LegendWords.Use.values()) helper.assertTrue(use.lines.length >= 6, use + " has enough lines");
        for (ForgedKind kind : ForgedKind.values()) {
            helper.assertTrue(LegendWords.name(kind) != null && LegendWords.Use.of(kind) != null, kind + " has a name and a use");
        }
        BiPredicate<String, LegendWords.Region> in = (biome, region) -> LegendWords.Region.of("overworld", biome) == region;
        helper.assertTrue(in.test("snowy_taiga", LegendWords.Region.SNOW) && in.test("old_growth_birch_forest", LegendWords.Region.FOREST)
                && in.test("deep_dark", LegendWords.Region.CAVES) && in.test("warm_ocean", LegendWords.Region.OCEAN)
                && in.test("jagged_peaks", LegendWords.Region.MOUNTAIN) && in.test("eroded_badlands", LegendWords.Region.DESERT)
                && in.test("meadow", LegendWords.Region.PLAINS), "Biomes land in their places");
        helper.assertTrue(LegendWords.Region.of("nether", "crimson_forest") == LegendWords.Region.CRIMSON
                && LegendWords.Region.of("end", "the_end") == LegendWords.Region.END_CENTER
                && LegendWords.Region.of("end", "end_highlands") == LegendWords.Region.END_OUTER, "Nether and End too");
        helper.assertTrue(LegendWords.Altitude.of(150) == LegendWords.Altitude.SKY && LegendWords.Altitude.of(64) == LegendWords.Altitude.SURFACE
                && LegendWords.Altitude.of(10) == LegendWords.Altitude.UNDERGROUND && LegendWords.Altitude.of(-30) == LegendWords.Altitude.ABYSS, "Heights");
        // Twenty masterworks made in one place never share a title.
        var names = new HashSet<String>();
        for (int i = 0; i < 20; i++) {
            ItemStack item = ModItems.FORGED.get(ForgedKind.AXE).toStack();
            LegendNames.name(item, ForgedKind.AXE, helper.getLevel(), helper.absolutePos(BlockPos.ZERO), helper.getLevel().getRandom());
            names.add(item.get(DataComponents.CUSTOM_NAME).getString());
        }
        helper.assertTrue(names.size() == 20, "No repeated names: " + names.size());
        helper.succeed();
    }

    /**
     * Weapon and Tool Bench: blade, guard and grip go on one by one; a perfect minigame (score 100) makes the longsword
     * with +8 purity; a sloppy one (score 20) leaves the parts loose (-10% durability). The bench is two blocks wide.
     */
    @GameTest(maxTicks = 200)
    public void interactiveBench(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        var block = ModBlocks.SMITHING_BENCH.get();
        var state = block.defaultBlockState();
        BlockPos headPos = pos.relative(WeaponBenchBlock.toHead(state));
        helper.setBlock(pos, state);
        helper.setBlock(headPos, state.setValue(WeaponBenchBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
        helper.assertTrue(WeaponBenchBlock.main(helper.getBlockState(headPos), helper.absolutePos(headPos)).equals(helper.absolutePos(pos)),
                "The right half points to the half that keeps the parts");
        var bench = helper.getBlockEntity(pos, SmithingBenchBlockEntity.class);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack leather = new ItemStack(ModItems.LEATHER_GRIP.get(), 5);
        helper.assertTrue(bench.addPart(part(Metal.IRON, "longsword_blade", 30, false, 1)) && bench.addPart(part(Metal.COPPER, "guard", 10, false, 1)) && bench.addPart(leather),
                "Parts go on the bench");
        helper.assertTrue(leather.getCount() == 4, "Only one leather is taken from the stack");
        helper.assertTrue(bench.result(player) != null && bench.result(player).is(ModItems.FORGED.get(ForgedKind.LONGSWORD).get()), "The parts make a longsword");
        helper.assertTrue(bench.assemble(helper.getLevel(), player, 100), "A perfect minigame makes the item");
        helper.assertTrue(bench.parts().isEmpty(), "The bench is empty afterwards");
        ItemStack fine = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.FORGED.get(ForgedKind.LONGSWORD).get())) fine = player.getInventory().removeItemNoUpdate(i);
        }
        helper.assertTrue(fine.getOrDefault(ModDataComponents.PURITY.get(), 0) == 30 + SmithingBenchBlockEntity.MAX_FIT_PURITY,
                "The player gets the longsword with 30 + the assembly bonus, got " + fine.getOrDefault(ModDataComponents.PURITY.get(), 0));
        // The same parts, put together badly.
        bench.addPart(part(Metal.IRON, "longsword_blade", 30, false, 1));
        bench.addPart(part(Metal.COPPER, "guard", 10, false, 1));
        bench.addPart(leather);
        helper.assertTrue(bench.assemble(helper.getLevel(), player, 20), "A sloppy minigame still makes the item");
        ItemStack sloppy = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.FORGED.get(ForgedKind.LONGSWORD).get())) sloppy = player.getInventory().getItem(i);
        }
        helper.assertTrue(sloppy.getMaxDamage() < fine.getMaxDamage(),
                "Loose parts: less durability (" + sloppy.getMaxDamage() + " vs " + fine.getMaxDamage() + ")");
        helper.assertTrue(sloppy.getOrDefault(ModDataComponents.PURITY.get(), 0) < fine.getOrDefault(ModDataComponents.PURITY.get(), 0), "...and less purity");
        helper.succeed();
    }

    /**
     * Armor Bench: armor is put together there and not at the Weapon and Tool Bench (and swords the other way round);
     * the minigame works the same.
     */
    @GameTest(maxTicks = 200)
    public void armorBench(GameTestHelper helper) {
        BlockPos weaponsPos = new BlockPos(1, 1, 1), armorPos = new BlockPos(1, 1, 3);
        helper.setBlock(weaponsPos, ModBlocks.SMITHING_BENCH.get().defaultBlockState());
        helper.setBlock(armorPos, ModBlocks.ARMOR_BENCH.get().defaultBlockState());
        var weapons = helper.getBlockEntity(weaponsPos, SmithingBenchBlockEntity.class);
        var armor = helper.getBlockEntity(armorPos, SmithingBenchBlockEntity.class);
        helper.assertTrue(armor.station() == BenchStation.ARMOR, "The Armor Bench makes armor");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (var bench : List.of(weapons, armor)) {
            ItemStack plates = part(Metal.IRON, "plate", 30, false, 3), rivets = new ItemStack(Items.IRON_NUGGET, 2);
            for (int i = 0; i < 3; i++) bench.addPart(plates);
            for (int i = 0; i < 2; i++) bench.addPart(rivets);
            bench.addPart(new ItemStack(Items.LEATHER));
        }
        helper.assertTrue(weapons.result(player) == null && weapons.otherStation() == BenchStation.ARMOR,
                "No helmet at the Weapon Bench: it points to the Armor Bench");
        helper.assertTrue(armor.result(player) != null && armor.result(player).is(ModItems.FORGED.get(ForgedKind.HELMET).get()), "The Armor Bench makes the helmet");
        helper.assertTrue(armor.assemble(helper.getLevel(), player, 100), "The minigame finishes the helmet");
        armor.addPart(part(Metal.IRON, "dagger_blade", 30, false, 1));
        armor.addPart(new ItemStack(ModItems.LEATHER_GRIP.get()));
        helper.assertTrue(armor.result(player) == null && armor.otherStation() == BenchStation.WEAPONS, "...and no dagger there");
        helper.succeed();
    }
}
