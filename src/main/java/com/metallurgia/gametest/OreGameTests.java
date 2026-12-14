package com.metallurgia.gametest;

import java.util.List;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.power.LegendaryPowers;
import com.metallurgia.gem.GemPowers;
import com.metallurgia.gem.Gems;
import com.metallurgia.gem.LapidaryTableBlockEntity;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MiningTier;
import com.metallurgia.metal.OreBase;
import com.metallurgia.processing.CrusherBlockEntity;
import com.metallurgia.processing.Crushing;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import static com.metallurgia.gametest.GameTestSupport.*;

/**
 * Ores and metals: properties, pickaxes, vein balance, gems, crusher and alloys.
 * Game tests that run inside a real game server (./gradlew runGametest, or the /test command in a world).
 * Each @GameTest method is one test; they run in an empty structure and most finish in one tick.
 */
public class OreGameTests {
    /** Every one of the 22 metals (alloys included) has its JSON loaded with sane values. */
    @GameTest
    public void metalPropertiesLoaded(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.METAL);
        for (Metal metal : Metal.values()) {
            var properties = registry.get(ModRegistries.key(metal));
            helper.assertTrue(properties.isPresent(), "Missing metal properties for " + metal.id());
            helper.assertTrue(properties.get().value().meltingPoint() >= 0, "Melting point cannot be negative: " + metal.id());
        }
        helper.succeed();
    }

    /** The right pickaxe mines each block; the tier just below does not. */
    @GameTest
    public void pickaxeTiers(GameTestHelper helper) {
        for (Metal metal : Metal.oreMetals()) {
            var registries = helper.getLevel().registryAccess();
            ItemStack enough = pickaxe(metal.tier(), registries);
            ItemStack tooWeak = pickaxeBelow(metal.tier(), registries);
            for (Block block : blocksOf(metal)) {
                BlockState state = block.defaultBlockState();
                helper.assertTrue(enough.isCorrectToolForDrops(state), enough + " should mine " + block);
                helper.assertFalse(tooWeak.isCorrectToolForDrops(state), tooWeak + " should not mine " + block);
            }
        }
        helper.succeed();
    }

    /**
     * Ore balance: stronger ores are harder and, from level 5, blast-proof; the fantasy crystals need a legendary (level 7) pickaxe;
     * level 1 ores drop 1 to 3 raw pieces, the others 1; the hammer comes back worn from the manual's recipe.
     */
    @GameTest
    public void oreBalance(GameTestHelper helper) {
        var level = helper.getLevel();
        var registries = level.registryAccess();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        BlockState tin = ModBlocks.ORES.get(Metal.TIN).get(OreBase.STONE).get().defaultBlockState();
        BlockState cobalt = ModBlocks.ORES.get(Metal.COBALT).get(OreBase.DEEPSLATE).get().defaultBlockState();
        BlockState ignite = ModBlocks.ORES.get(Metal.IGNITE).get(OreBase.NETHERRACK).get().defaultBlockState();
        BlockState crystal = ModBlocks.ORES.get(Metal.VOID_CRYSTAL).get(OreBase.END_STONE).get().defaultBlockState();
        float tinHard = tin.getDestroySpeed(level, pos), cobaltHard = cobalt.getDestroySpeed(level, pos);
        float igniteHard = ignite.getDestroySpeed(level, pos), crystalHard = crystal.getDestroySpeed(level, pos);
        helper.assertTrue(tinHard == 3.0F && tinHard < cobaltHard && cobaltHard < igniteHard && igniteHard < crystalHard,
                "Stronger ores are harder: " + tinHard + " " + cobaltHard + " " + igniteHard + " " + crystalHard);
        helper.assertTrue(ignite.getBlock().getExplosionResistance() >= 1200 && tin.getBlock().getExplosionResistance() < 10,
                "Legendary ores resist explosions, tin does not");
        helper.assertFalse(pickaxe(MiningTier.ASTRAL, registries).isCorrectToolForDrops(crystal), "An astralium pickaxe should not mine the fantasy crystals");
        helper.assertTrue(pickaxe(MiningTier.LEGENDARY, registries).isCorrectToolForDrops(crystal), "An ignite pickaxe should mine the fantasy crystals");
        helper.assertTrue(pickaxe(MiningTier.ASTRAL, registries).isCorrectToolForDrops(ignite), "An astralium pickaxe should mine the legendary ores");
        helper.assertFalse(new ItemStack(Items.NETHERITE_PICKAXE).isCorrectToolForDrops(crystal), "Netherite should not mine the fantasy crystals");
        // Drops: tin 1-3 (sometimes more than 1), cobalt always 1.
        ItemStack tinPick = pickaxe(MiningTier.STONE, registries), steelPick = pickaxe(MiningTier.STEEL, registries);
        int most = 0;
        for (int i = 0; i < 40; i++) {
            int tinCount = Block.getDrops(tin, level, pos, null, null, tinPick).stream().mapToInt(ItemStack::getCount).sum();
            int cobaltCount = Block.getDrops(cobalt, level, pos, null, null, steelPick).stream().mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(tinCount >= 1 && tinCount <= 3 && cobaltCount == 1, "Tin drops 1-3, cobalt 1: " + tinCount + " " + cobaltCount);
            most = Math.max(most, tinCount);
        }
        helper.assertTrue(most > 1, "Tin sometimes drops more than 1 raw piece");
        var back = ModItems.SMITH_HAMMER.get().getCraftingRemainder(ModItems.SMITH_HAMMER.toStack());
        helper.assertTrue(back != null && back.create().getDamageValue() == 1, "The hammer comes back from the manual's recipe, 1 point worn");
        ItemStack worn = ModItems.SMITH_HAMMER.toStack();
        worn.setDamageValue(50);
        var repair = CraftingInput.of(2, 1, List.of(worn, worn.copy()));
        helper.assertTrue(RepairItemRecipe.INSTANCE.getRemainingItems(repair).stream().allMatch(ItemStack::isEmpty),
                "Repairing 2 hammers in the grid gives neither back (no duplication)");
        helper.succeed();
    }

    /** The example of the progression: cobalt needs steel, adamantite needs cobalt, astralium needs adamantite (or netherite). */
    @GameTest
    public void pickaxeProgression(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        BlockState cobalt = ModBlocks.ORES.get(Metal.COBALT).get(OreBase.DEEPSLATE).get().defaultBlockState();
        BlockState adamantite = ModBlocks.ORES.get(Metal.ADAMANTITE).get(OreBase.DEEPSLATE).get().defaultBlockState();
        BlockState astralium = ModBlocks.ORES.get(Metal.ASTRALIUM).get(OreBase.END_STONE).get().defaultBlockState();
        helper.assertTrue(pickaxe(MiningTier.STEEL, registries).isCorrectToolForDrops(cobalt), "A steel pickaxe should mine cobalt");
        helper.assertFalse(pickaxe(MiningTier.IRON, registries).isCorrectToolForDrops(cobalt), "A silver pickaxe should not mine cobalt");
        helper.assertTrue(new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(cobalt), "Diamond counts as level 3: mines cobalt");
        helper.assertFalse(new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(adamantite), "Diamond should not mine adamantite");
        helper.assertTrue(pickaxe(MiningTier.COBALT, registries).isCorrectToolForDrops(adamantite), "A cobalt pickaxe should mine adamantite");
        helper.assertFalse(pickaxe(MiningTier.COBALT, registries).isCorrectToolForDrops(astralium), "A cobalt pickaxe should not mine astralium");
        helper.assertTrue(pickaxe(MiningTier.ADAMANTITE, registries).isCorrectToolForDrops(astralium), "An adamantite pickaxe should mine astralium");
        helper.assertTrue(new ItemStack(Items.NETHERITE_PICKAXE).isCorrectToolForDrops(astralium), "Netherite counts as level 5: mines astralium");
        helper.succeed();
    }

    /** Breaking an ore with the right pickaxe (no enchantments) drops 1 raw ore (1 to 3 for level 1 ores). */
    @GameTest
    public void oresDropRaw(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        for (Metal metal : Metal.oreMetals()) {
            Item raw = ModItems.RAW.get(metal).get();
            ItemStack tool = pickaxe(metal.tier(), helper.getLevel().registryAccess());
            for (var ore : ModBlocks.ORES.get(metal).values()) {
                List<ItemStack> drops = Block.getDrops(ore.get().defaultBlockState(), helper.getLevel(), pos, null, null, tool);
                int most = metal.tier().level() == 1 ? 3 : 1;
                helper.assertTrue(drops.size() == 1 && drops.getFirst().is(raw) && drops.getFirst().getCount() >= 1 && drops.getFirst().getCount() <= most,
                        ore.getId() + " dropped " + drops + " instead of 1 to " + most + " " + raw);
            }
        }
        helper.succeed();
    }

    /** Gems are cut into tool heads too (a jade pickaxe), and the smith's level sets the purity of a cut: 100 from level 10. */
    @GameTest
    public void gemPickaxe(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        helper.assertTrue(Gems.CUTS.contains("pickaxe_head") && Gems.cost(registries, "pickaxe_head") == 3, "A pickaxe head takes 3 gems");
        for (String cut : Gems.CUTS) {
            helper.assertTrue(Gems.cost(registries, cut) <= LapidaryTableBlockEntity.MAX_GEMS, cut + " fits on the table");
        }
        ItemStack head = part(Metal.JADE, "pickaxe_head", 60, false, 1);
        ItemStack pickaxe = AssemblyRecipe.find(List.of(head, new ItemStack(ModItems.WOODEN_HANDLE.get())), registries);
        helper.assertTrue(pickaxe != null && pickaxe.is(ModItems.FORGED.get(ForgedKind.PICKAXE).get())
                && pickaxe.get(ModDataComponents.CAST_METAL.get()) == Metal.JADE, "Jade pickaxe head + wooden handle = jade pickaxe");
        helper.assertTrue(Gems.cutPurity(30, 1) == 31 && Gems.cutPurity(70, 10) == 80, "The cuts plus 1 per smith level");
        helper.assertTrue(Gems.cutPurity(70, 29) == 99 && Gems.cutPurity(70, 30) == 100, "100 only at level 30 with every cut clean");
        helper.assertTrue(Gems.cutPurity(10, 10) == 20, "Level 10 is no longer perfect by itself");
        helper.succeed();
    }

    /** Legendary metals: need pickaxe level 6, tier 5 and a refractory crucible; fantasy pieces only in legendary metals; resolvite hits harder when hurt. */
    @GameTest
    public void legendaryMetals(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var props = registries.lookupOrThrow(ModRegistries.METAL).getOrThrow(ModRegistries.key(Metal.IGNITE)).value();
        helper.assertTrue(props.tier() == 5 && props.meltingPoint() > 3500 && props.meltingPoint() < FurnaceConfig.REFRACTORY_LIMIT.get(),
                "Ignite is tier 5 and melts above 3,500 °C, in a refractory crucible");
        helper.assertTrue(Metal.IGNITE.tier() == MiningTier.ASTRAL, "Legendary ores need a level 6 pickaxe");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertFalse(SmithSkill.canWork(player, SmithSkill.Craft.WEAPONS, Metal.IGNITE), "A level 1 smith cannot work ignite");
        helper.assertTrue(SmithSkill.canWork(player, SmithSkill.Craft.WEAPONS, Metal.IRON), "...but can work iron");
        var zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        player.setHealth(2);
        float hurt = LegendaryPowers.onHit(player, zombie, Metal.RESOLVITE, 10F);
        helper.assertTrue(hurt > 14F, "Resolvite: almost dead = almost +50% damage, got " + hurt);
        helper.succeed();
    }

    /** Bronze forms only with copper 85-92% and tin 8-15%; other metals in the tank do not count. */
    @GameTest
    public void alloyProportions(GameTestHelper helper) {
        var bronze = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.ALLOY)
                .get(ResourceKey.create(ModRegistries.ALLOY,
                        Identifier.fromNamespaceAndPath(Metallurgia.MODID, "bronze")));
        helper.assertTrue(bronze.isPresent(), "Bronze alloy JSON missing");
        var alloy = bronze.get().value();
        helper.assertTrue(alloy.inProportion(Map.of(Metal.COPPER, 810, Metal.TIN, 90)), "90% copper + 10% tin should make bronze");
        helper.assertTrue(alloy.inProportion(Map.of(Metal.COPPER, 810, Metal.TIN, 90, Metal.IRON, 500)), "Iron in the tank should not matter");
        helper.assertFalse(alloy.inProportion(Map.of(Metal.COPPER, 450, Metal.TIN, 450)), "50/50 is out of range");
        helper.assertFalse(alloy.inProportion(Map.of(Metal.COPPER, 900)), "Tin missing");
        helper.succeed();
    }

    /** Gems: cut on the Lapidary Table (2 rubies -> a ruby plate after the cutting minigame), assembled into armor, a full ruby set gives strength. */
    @GameTest
    public void gems(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        helper.assertFalse(Metal.RUBY.hasFluid(), "Gems never melt");
        helper.assertTrue(Gems.of(new ItemStack(Items.EMERALD)) == Metal.EMERALD, "The vanilla emerald is a gem");
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.LAPIDARY_TABLE.get().defaultBlockState());
        var table = helper.getBlockEntity(pos, LapidaryTableBlockEntity.class);
        helper.assertTrue(table.cutId().equals("plate") && Gems.cost(registries, "plate") == 2, "A plate takes 2 gems");
        table.addGem(new ItemStack(ModItems.GEMS.get(Metal.RUBY).get()));
        helper.assertFalse(table.addGem(new ItemStack(Items.EMERALD)), "One kind of gem at a time");
        table.addGem(new ItemStack(ModItems.GEMS.get(Metal.RUBY).get()));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        table.finishCut(helper.getLevel(), player, 100, 100);
        helper.assertTrue(table.gems() == 0, "The 2 rubies were used");
        var dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(pos)).inflate(2));
        helper.assertTrue(dropped.size() == 1 && dropped.getFirst().getItem().get(ModDataComponents.CAST_METAL.get()) == Metal.RUBY, "A ruby piece came out");
        ItemStack plate = dropped.getFirst().getItem();
        ItemStack helmet = AssemblyRecipe.find(List.of(plate.copyWithCount(3), new ItemStack(Items.IRON_NUGGET, 2), new ItemStack(Items.LEATHER)), registries);
        helper.assertTrue(helmet != null && helmet.get(ModDataComponents.CAST_METAL.get()) == Metal.RUBY, "3 ruby plates + rivets + leather = ruby helmet");
        ForgedKind[] armor = {ForgedKind.HELMET, ForgedKind.CHESTPLATE, ForgedKind.LEGGINGS, ForgedKind.BOOTS};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            ItemStack piece = ModItems.FORGED.get(armor[i]).toStack();
            ForgedStats.apply(piece, armor[i], Metal.RUBY, 30, false, registries);
            player.setItemSlot(slots[i], piece);
        }
        GemPowers.armorTick(player);
        helper.assertTrue(player.hasEffect(MobEffects.STRENGTH), "Full ruby armor: strength");
        helper.succeed();
    }

    /** Crusher: raw tin goes in, 4 crank turns make 2 crushed tin, which land in the chest below; vanilla raw iron is crushable too. */
    @GameTest
    public void crusher(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.CHEST.defaultBlockState());
        helper.setBlock(pos, ModBlocks.CRUSHER.get().defaultBlockState());
        var crusher = helper.getBlockEntity(pos, CrusherBlockEntity.class);
        ItemStack raw = new ItemStack(ModItems.RAW.get(Metal.TIN).get(), 3);
        helper.assertTrue(crusher.insert(raw) == 3 && raw.isEmpty(), "All 3 raw tin should go in");
        helper.assertTrue(crusher.insert(new ItemStack(Items.DIRT)) == 0, "Dirt is not crushable");
        for (int i = 0; i < CrusherBlockEntity.TURNS; i++) crusher.turn(helper.getLevel());
        var chest = helper.getBlockEntity(new BlockPos(1, 0, 1), ChestBlockEntity.class);
        helper.assertTrue(chest.getItem(0).is(ModItems.CRUSHED.get(Metal.TIN).get()) && chest.getItem(0).getCount() == 2, "2 crushed tin should be in the chest");
        helper.assertTrue(crusher.input().getCount() == 2, "One raw ore used");
        helper.assertTrue(Crushing.crush(new ItemStack(Items.RAW_IRON)).is(ModItems.CRUSHED.get(Metal.IRON).get()), "Raw iron crushes into crushed iron");
        helper.succeed();
    }
}
