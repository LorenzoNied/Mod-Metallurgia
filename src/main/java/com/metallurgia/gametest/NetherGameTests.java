package com.metallurgia.gametest;

import java.util.List;

import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.ForgeHeat;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.power.LegendaryPowers;
import com.metallurgia.forging.power.NetherPowers;
import com.metallurgia.forging.SmithSkill;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The 10 Nether metals: their ladder, the Nether forge (the only place they melt), and their powers. */
@SuppressWarnings("removal") // makeMockServerPlayerInLevel: no replacement yet that puts the mock player in the level
public class NetherGameTests {
    private static ServerLevel nether(GameTestHelper helper) {
        return helper.getLevel().getServer().getLevel(Level.NETHER);
    }

    /** Each one stronger than the one before, all above adamantite and below the legendary metals; ores in netherrack. */
    @GameTest
    public void netherOreTiers(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        helper.assertTrue(Metal.NETHER_METALS.size() == 10, "10 Nether metals");
        int lastDurability = ForgedStats.stats(registries, Metal.ADAMANTITE).durability();
        float lastAttack = ForgedStats.stats(registries, Metal.ADAMANTITE).attackBonus();
        int lastMelting = 0;
        for (Metal metal : Metal.NETHER_METALS) {
            var stats = ForgedStats.stats(registries, metal);
            helper.assertTrue(stats != null && stats.durability() > lastDurability && stats.attackBonus() > lastAttack, "Better than the one before: " + metal.id());
            helper.assertTrue(stats.durability() < ForgedStats.stats(registries, Metal.IGNITE).durability() && stats.attackBonus() < ForgedStats.stats(registries, Metal.IGNITE).attackBonus(),
                    "Below the legendary metals: " + metal.id());
            int melting = Crucibles.meltingPoint(registries, metal);
            helper.assertTrue(melting > lastMelting && melting < Crucibles.meltingPoint(registries, Metal.IGNITE), "Melts hotter than the one before, below ignite: " + metal.id());
            helper.assertTrue(metal.oreBases().equals(metal == Metal.BASALTIUM ? List.of(OreBase.NETHERRACK, OreBase.BASALT, OreBase.BLACKSTONE) : List.of(OreBase.NETHERRACK))
                    && ModBlocks.ORES.get(metal).containsKey(OreBase.NETHERRACK), "Ore in netherrack (basaltium also in basalt and blackstone): " + metal.id());
            helper.assertTrue(metal.tier() == (metal.netherRank() <= 5 ? MiningTier.ADAMANTITE : MiningTier.ASTRAL), "Pickaxe level: " + metal.id());
            helper.assertTrue(metal.isNether() && metal.hasPowers() && !metal.isLegendary() && Element.of(metal) != Element.NONE, "Powers and element: " + metal.id());
            int smith = SmithSkill.requiredLevel(metal);
            helper.assertTrue(smith >= 15 && smith <= 25 && smith < SmithSkill.LEGENDARY_LEVEL, "Smith level " + smith + ": " + metal.id());
            lastDurability = stats.durability();
            lastAttack = stats.attackBonus();
            lastMelting = melting;
        }
        helper.assertTrue(SmithSkill.requiredLevel(Metal.IRON) == 0 && SmithSkill.requiredLevel(Metal.IGNITE) == SmithSkill.LEGENDARY_LEVEL, "Other metals unchanged");
        helper.succeed();
    }

    /** In the Nether the air is hotter and a forge burns hotter with higher limits; elsewhere nothing changes. */
    @GameTest
    public void netherForgeHeat(GameTestHelper helper) {
        ServerLevel nether = nether(helper);
        helper.assertTrue(nether != null, "The test server has a Nether");
        int ambient = FurnaceConfig.AMBIENT_TEMPERATURE.get();
        helper.assertTrue(ForgeHeat.ambient(helper.getLevel()) == ambient && ForgeHeat.netherHeat(helper.getLevel()) == 1F, "Overworld: as before");
        helper.assertTrue(ForgeHeat.ambient(nether) == ambient + FurnaceConfig.NETHER_AMBIENT_BONUS.get(), "Nether: hotter air");
        helper.assertTrue(ForgeHeat.netherHeat(nether) == FurnaceConfig.NETHER_HEAT.get().floatValue() && ForgeHeat.netherHeat(nether) > 1F, "Nether: hotter fire");
        helper.succeed();
    }

    /** A Nether metal never melts outside the Nether, however hot; in a crucible in the Nether it melts. */
    @GameTest
    public void netherOnlyMelting(GameTestHelper helper) {
        ServerLevel overworld = helper.getLevel(), nether = nether(helper);
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        ItemStack raw = new ItemStack(ModItems.RAW.get(Metal.CINDRITE).get());
        for (ServerLevel level : List.of(overworld, nether)) {
            ItemStack crucible = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
            crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(new CrucibleContents.Solid(raw.copy(), Metal.CINDRITE, 90, true)),
                    List.of(), 3600, level.getGameTime(), 0, 0, 0, 0));
            for (int i = 0; i < 20 * 60 && !Crucibles.contents(crucible).solids().isEmpty(); i++) Crucibles.tick(level, pos, crucible, 3600);
            boolean melted = Crucibles.contents(crucible).solids().isEmpty();
            helper.assertTrue(melted == (level == nether), (level == nether ? "Melts in the Nether" : "Does not melt outside the Nether") + ": " + Crucibles.contents(crucible));
        }
        helper.assertTrue(Crucibles.meltsHere(overworld, Metal.IRON) && !Crucibles.meltsHere(overworld, Metal.TARTARITE) && Crucibles.meltsHere(nether, Metal.TARTARITE),
                "Only the Nether metals need the Nether");
        helper.succeed();
    }

    /** Every Nether metal has a named weapon skill that runs, and its hit and armor powers work. */
    @GameTest
    public void netherSignatures(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        LivingEntity zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 1, 0));
        for (Metal metal : Metal.NETHER_METALS) {
            helper.assertTrue(Signatures.key(metal) != null, "A skill name: " + metal.id());
            Signatures.trigger(level, player, zombie.position(), metal, 6F);
        }
        zombie.igniteForSeconds(5);
        helper.assertTrue(NetherPowers.onHit(player, zombie, Metal.PYROLITE, 10F) == 13F, "Pyrolite: +30% on a burning target");
        // A full necrosite set takes no damage from wither.
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        ForgedKind[] kinds = {ForgedKind.HELMET, ForgedKind.CHESTPLATE, ForgedKind.LEGGINGS, ForgedKind.BOOTS};
        for (int i = 0; i < 4; i++) {
            ItemStack piece = new ItemStack(ModItems.FORGED.get(kinds[i]).get());
            piece.set(ModDataComponents.CAST_METAL.get(), Metal.NECROSITE);
            player.setItemSlot(slots[i], piece);
        }
        helper.assertTrue(LegendaryPowers.pieces(player, Metal.NECROSITE) == 4, "Wears the full set");
        helper.assertTrue(NetherPowers.onHurt(player, level.damageSources().wither(), 4F) == 0F && NetherPowers.onHurt(player, level.damageSources().generic(), 4F) == 4F,
                "Necrosite: no wither damage, the rest as usual");
        helper.succeed();
    }
}
