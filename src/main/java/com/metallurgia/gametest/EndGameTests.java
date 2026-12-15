package com.metallurgia.gametest;

import java.util.List;

import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.registry.ModRegistries;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.power.EndPowers;
import com.metallurgia.forging.power.LegendaryPowers;
import com.metallurgia.guide.GuideBook;
import com.metallurgia.guide.GuideProgress;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.metal.EndOres;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MiningTier;
import com.metallurgia.metal.OreBase;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.skill.Element;
import com.metallurgia.skill.Signatures;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The 8 End metals: their ladder between the Nether and the legendary metals, the End forge, the draconite seal and their powers. */
@SuppressWarnings("removal") // makeMockServerPlayerInLevel: no replacement yet that puts the mock player in the level
public class EndGameTests {
    /** Each one stronger than the one before, all above tartarite and below the legendary metals; ores in end stone. */
    @GameTest
    public void endOreTiers(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        helper.assertTrue(Metal.END_METALS.size() == 8, "8 End metals");
        var tartarite = ForgedStats.stats(registries, Metal.TARTARITE);
        var ignite = ForgedStats.stats(registries, Metal.IGNITE);
        int lastDurability = tartarite.durability();
        float lastAttack = tartarite.attackBonus();
        int lastMelting = Crucibles.meltingPoint(registries, Metal.TARTARITE);
        for (Metal metal : Metal.END_METALS) {
            var stats = ForgedStats.stats(registries, metal);
            helper.assertTrue(stats != null && stats.durability() > lastDurability && stats.attackBonus() > lastAttack, "Better than the one before: " + metal.id());
            helper.assertTrue(stats.durability() < ignite.durability() && stats.attackBonus() < ignite.attackBonus(), "Below the legendary metals: " + metal.id());
            int melting = Crucibles.meltingPoint(registries, metal);
            helper.assertTrue(melting > lastMelting && melting < Crucibles.meltingPoint(registries, Metal.IGNITE), "Melts hotter than the one before, below ignite: " + metal.id());
            helper.assertTrue(metal.oreBases().equals(List.of(OreBase.END_STONE)) && ModBlocks.ORES.get(metal).containsKey(OreBase.END_STONE), "Ore in end stone: " + metal.id());
            helper.assertTrue(metal.tier() == (metal.endRank() <= 4 ? MiningTier.ASTRAL : MiningTier.LEGENDARY), "Ore pickaxe level: " + metal.id());
            MiningTier tool = metal.endRank() >= 4 ? MiningTier.LEGENDARY : MiningTier.ASTRAL;
            helper.assertTrue(stats.incorrectBlocks().equals(tool.incorrect()), "Its pickaxe (from nebulite on, it mines the End ores 5 to 8): " + metal.id());
            helper.assertTrue(metal.isEnd() && !metal.isNether() && !metal.isLegendary() && metal.hasPowers(), "An End metal with powers: " + metal.id());
            int smith = SmithSkill.requiredLevel(metal);
            helper.assertTrue(smith == (metal.endRank() <= 4 ? 25 : SmithSkill.LEGENDARY_LEVEL), "Smith level " + smith + ": " + metal.id());
            lastDurability = stats.durability();
            lastAttack = stats.attackBonus();
            lastMelting = melting;
        }
        helper.succeed();
    }

    /** An End metal never melts outside the End, however hot; in a crucible in the End it melts. */
    /** The book's End chapter: closed at the start, opened by an End metal in the inventory (or by reaching the End). */
    @GameTest
    public void endChapter(GameTestHelper helper) {
        helper.assertFalse(GuideBook.unlocked("end_metals", 0, List.of(), false), "Closed at the start");
        helper.assertTrue(GuideBook.unlocked("end_metals", 25, List.of(), false), "Open at smith level 25");
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.getInventory().add(new ItemStack(ModItems.INGOTS.get(Metal.PURPURITE).get()));
        GuideProgress.scan(player);
        helper.assertTrue(GuideBook.unlocked("end_metals", 0, GuideProgress.discovered(player), false), "An End metal opens it");
        helper.succeed();
    }

    /** The Nether and End metals make no chainmail, samurai head pieces or horse armor; the rest of the armor, yes. */
    @GameTest
    public void noMailSamuraiOrHorseArmor(GameTestHelper helper) {
        List<ForgedKind> skipped = List.of(ForgedKind.MAIL_COIF, ForgedKind.MAIL_SHIRT, ForgedKind.MAIL_LEGGINGS, ForgedKind.MAIL_BOOTS,
                ForgedKind.SAMURAI_HELMET, ForgedKind.SAMURAI_MASK, ForgedKind.SAMURAI_HELMET_MASK, ForgedKind.HORSE_ARMOR);
        List<Metal> metals = new java.util.ArrayList<>(Metal.NETHER_METALS);
        metals.addAll(Metal.END_METALS);
        helper.assertTrue(metals.size() == 18, "18 Nether and End metals");
        for (Metal metal : metals) {
            for (ForgedKind kind : skipped) helper.assertFalse(Fusions.allows(metal, kind), "No " + kind.id + " of " + metal.id());
            helper.assertTrue(Fusions.allows(metal, ForgedKind.HELMET) && Fusions.allows(metal, ForgedKind.CHESTPLATE)
                    && Fusions.allows(metal, ForgedKind.SHIELD), "Its plate armor and shield: " + metal.id());
        }
        for (ForgedKind kind : skipped) helper.assertTrue(Fusions.allows(Metal.IRON, kind), "Iron still makes " + kind.id);
        var registries = helper.getLevel().registryAccess();
        helper.assertFalse(Fusions.allowsShape(Metal.MAGMARITE, ModRegistries.shapeKey("rings"), registries)
                || Fusions.allowsShape(Metal.DRACONITE, ModRegistries.shapeKey("rings"), registries), "No Nether / End mail rings");
        helper.assertTrue(Fusions.allowsShape(Metal.DRACONITE, ModRegistries.shapeKey("plate"), registries)
                && Fusions.allowsShape(Metal.IRON, ModRegistries.shapeKey("rings"), registries), "Plates for them, rings for iron");
        helper.succeed();
    }

    @GameTest
    public void endOnlyMelting(GameTestHelper helper) {
        ServerLevel overworld = helper.getLevel(), end = overworld.getServer().getLevel(Level.END);
        helper.assertTrue(end != null, "The test server has an End");
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        ItemStack raw = new ItemStack(ModItems.RAW.get(Metal.PURPURITE).get());
        for (ServerLevel level : List.of(overworld, end)) {
            ItemStack crucible = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
            crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(new CrucibleContents.Solid(raw.copy(), Metal.PURPURITE, 90, true)),
                    List.of(), 3600, level.getGameTime(), 0, 0, 0, 0));
            for (int i = 0; i < 20 * 60 && !Crucibles.contents(crucible).solids().isEmpty(); i++) Crucibles.tick(level, pos, crucible, 3600);
            boolean melted = Crucibles.contents(crucible).solids().isEmpty();
            helper.assertTrue(melted == (level == end), (level == end ? "Melts in the End" : "Does not melt outside the End") + ": " + Crucibles.contents(crucible));
        }
        ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(!Crucibles.meltsHere(nether, Metal.DRACONITE) && !Crucibles.meltsHere(end, Metal.TARTARITE) && Crucibles.meltsHere(end, Metal.IRON),
                "The End metals need the End, the Nether metals the Nether; the others melt anywhere");
        helper.succeed();
    }

    /** Draconite ore does not come loose while the dragon has never been killed; every other block breaks as usual. */
    @GameTest
    public void draconiteSeal(GameTestHelper helper) {
        ServerLevel end = helper.getLevel().getServer().getLevel(Level.END);
        BlockState draconite = ModBlocks.ORES.get(Metal.DRACONITE).get(OreBase.END_STONE).get().defaultBlockState();
        BlockState chronite = ModBlocks.ORES.get(Metal.CHRONITE).get(OreBase.END_STONE).get().defaultBlockState();
        helper.assertTrue(EndOres.mayBreak(end, chronite) && EndOres.mayBreak(end, Blocks.END_STONE.defaultBlockState()), "Other blocks break");
        var fight = end.getDragonFight();
        helper.assertTrue(EndOres.mayBreak(end, draconite) == (fight == null || fight.hasPreviouslyKilledDragon()),
                "Draconite: only after the dragon (this End has a dragon fight: " + (fight != null) + ")");
        helper.succeed();
    }

    /** Every End metal has a named weapon skill that runs and an element; its hit and armor powers work. */
    @GameTest
    public void endSignatures(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        LivingEntity zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 1, 0));
        for (Metal metal : Metal.END_METALS) {
            helper.assertTrue(Signatures.key(metal) != null && Element.of(metal) != Element.NONE, "A skill name and an element: " + metal.id());
            Signatures.trigger(level, player, zombie.position(), metal, 6F);
        }
        LivingEntity enderman = helper.spawn(EntityTypes.ENDERMAN, new BlockPos(0, 1, 2));
        LivingEntity pig = helper.spawn(EntityTypes.PIG, new BlockPos(2, 1, 2));
        helper.assertTrue(EndPowers.onHit(player, enderman, Metal.DRACONITE, 10F) == 12.5F && EndPowers.onHit(player, pig, Metal.DRACONITE, 10F) == 10F,
                "Draconite: +25% on End creatures only");
        // A full gravitite set: no knockback.
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        ForgedKind[] kinds = {ForgedKind.HELMET, ForgedKind.CHESTPLATE, ForgedKind.LEGGINGS, ForgedKind.BOOTS};
        for (int i = 0; i < 4; i++) {
            ItemStack piece = new ItemStack(ModItems.FORGED.get(kinds[i]).get());
            piece.set(ModDataComponents.CAST_METAL.get(), Metal.GRAVITITE);
            player.setItemSlot(slots[i], piece);
        }
        helper.assertTrue(LegendaryPowers.pieces(player, Metal.GRAVITITE) == 4, "Wears the full set");
        EndPowers.armorTick(player);
        helper.assertTrue(player.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1.0, "Gravitite: no knockback");
        helper.succeed();
    }

    /** A purpurite splash hits the target's neighbours once; it does not splash on from them through a crowd. */
    @GameTest
    public void purpuriteSplashStops(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ItemStack sword = new ItemStack(ModItems.FORGED.get(ForgedKind.LONGSWORD).get());
        ForgedStats.apply(sword, ForgedKind.LONGSWORD, Metal.PURPURITE, 60, false, helper.getLevel().registryAccess());
        player.setItemSlot(EquipmentSlot.MAINHAND, sword);
        LivingEntity first = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        LivingEntity second = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(3, 1, 1)); // 2 blocks from the first
        LivingEntity third = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(5, 1, 1));  // 2 from the second, 4 from the first
        EndPowers.onHit(player, first, Metal.PURPURITE, 10F);
        helper.assertTrue(second.getHealth() < second.getMaxHealth(), "The neighbour takes the splash");
        helper.assertTrue(third.getHealth() == third.getMaxHealth(), "The splash does not splash again");
        helper.succeed();
    }
}
