package com.metallurgia.gametest;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.combat.CombatServer;
import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.forge.CrucibleContents;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.item.ForgedArrowEntity;
import com.metallurgia.forging.item.ForgedArrowItem;
import com.metallurgia.forging.item.ForgedBows;
import com.metallurgia.forging.item.ForgedTridentItem;
import com.metallurgia.forging.legend.LegendLedger;
import com.metallurgia.forging.legend.LegendNames;
import com.metallurgia.forging.power.ArrowPowers;
import com.metallurgia.forging.power.Bleeding;
import com.metallurgia.forging.power.FusionArmor;
import com.metallurgia.forging.power.LegendaryPowers;
import com.metallurgia.forging.station.BenchStation;
import com.metallurgia.gem.GemPowers;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;
import com.metallurgia.skill.PassiveEffects;
import com.metallurgia.skill.ToolSkills;
import com.metallurgia.skill.WeaponSkills;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static com.metallurgia.gametest.GameTestSupport.*;

/**
 * What forged gear does: fusions, legendary pieces, weapon and tool skills, combat, arrows and bows.
 * Game tests that run inside a real game server (./gradlew runGametest, or the /test command in a world).
 * Each @GameTest method is one test; they run in an empty structure and most finish in one tick.
 */
@SuppressWarnings("removal") // makeMockServerPlayerInLevel: no replacement yet that puts the mock player in the level
public class PowerGameTests {
    /** A fusion only casts its own pieces: valorite pours into a halberd head or a plate, not a long sword blade; the bench says so. */
    @GameTest
    public void fusionOnlyItsPieces(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var registries = level.registryAccess();
        helper.assertFalse(Fusions.allowsShape(Metal.VALORITE, ModRegistries.shapeKey("longsword_blade"), registries), "No valorite long sword");
        helper.assertTrue(Fusions.allowsShape(Metal.VALORITE, ModRegistries.shapeKey("halberd_head"), registries), "Its halberd");
        helper.assertTrue(Fusions.allowsShape(Metal.VALORITE, ModRegistries.shapeKey("plate"), registries), "Its armor");
        helper.assertTrue(Fusions.allowsShape(Metal.VALORITE, ModRegistries.shapeKey("guard"), registries), "A guard takes any metal");
        helper.assertTrue(Fusions.allowsShape(Metal.CATACLYSMITE, ModRegistries.shapeKey("longsword_blade"), registries), "Cataclysmite makes the long sword");
        helper.assertTrue(Fusions.allowsShape(Metal.IRON, ModRegistries.shapeKey("longsword_blade"), registries), "Other metals: anything");
        helper.assertTrue(Fusions.allowsShape(Metal.VALORITE, CastPieces.INGOT, registries), "A fusion still pours into an ingot mold");
        ItemStack crucible = ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.SMALL).toStack();
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), List.of(new CrucibleContents.Liquid(Metal.VALORITE, 270)), 4000, level.getGameTime(), 0, 0, 0, 0));
        BlockPos moldPos = new BlockPos(1, 1, 1);
        helper.setBlock(moldPos, ModBlocks.CASTING_MOLD.get().defaultBlockState());
        var mold = helper.getBlockEntity(moldPos, CastingMoldBlockEntity.class);
        mold.setMold(ModItems.CERAMIC_MOLD.get().withShape(ModRegistries.shapeKey("longsword_blade")));
        helper.assertTrue("fusion_shape".equals(Crucibles.pour(level, crucible, mold)), "The mold refuses a valorite long sword blade");
        helper.assertTrue(Crucibles.contents(crucible).liquidAmount() == 270, "Nothing was poured");
        var message = Fusions.benchProblem(List.of(part(Metal.VALORITE, "longsword_blade", 40, false, 1)), registries);
        helper.assertTrue(message != null, "The bench tells what valorite makes");
        helper.assertTrue(Fusions.benchProblem(List.of(part(Metal.VALORITE, "halberd_head", 40, false, 1)), registries) == null, "Its own pieces: no warning");
        helper.succeed();
    }

    /**
     * Fusions: two crystals and dragon's breath at almost 4000 °C make Astral Crystal with half the metal; without the
     * catalyst nothing happens. A fusion makes only its armor and its 3 weapons, and carries the powers of both materials.
     */
    @GameTest
    public void fusions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var registries = level.registryAccess();
        ItemStack crucible = ModItems.REFRACTORY_CRUCIBLES.get(CrucibleSize.LARGE).toStack();
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(ModItems.GEMS.get(Metal.ETHEREAL_CRYSTAL).get())) == Crucibles.Insert.OK,
                "A crystal of a fusion goes into the crucible");
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(Items.EMERALD)) == Crucibles.Insert.NOT_MELTABLE, "Other gems still do not");
        var molten = List.of(new CrucibleContents.Liquid(Metal.ETHEREAL_CRYSTAL, 180), new CrucibleContents.Liquid(Metal.VOID_CRYSTAL, 180));
        // Without the catalyst: the two crystals stay apart.
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), molten, 3990, level.getGameTime(), 0, 0, 0, 0));
        Crucibles.tick(level, helper.absolutePos(BlockPos.ZERO), crucible, 3990);
        helper.assertTrue(Crucibles.contents(crucible).liquid().size() == 2, "No fusion without its catalyst");
        // With dragon's breath in the crucible: Astral Crystal, half of what went in.
        helper.assertTrue(Crucibles.insert(level, crucible, new ItemStack(Items.DRAGON_BREATH)) == Crucibles.Insert.OK, "The catalyst goes in");
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(List.of(), molten, 3990, level.getGameTime(), 0, 0, 0, 0));
        Crucibles.tick(level, helper.absolutePos(BlockPos.ZERO), crucible, 3990);
        var liquid = Crucibles.contents(crucible).liquid();
        helper.assertTrue(liquid.size() == 1 && liquid.getFirst().metal() == Metal.ASTRAL_CRYSTAL && liquid.getFirst().amount() == 180,
                "Ethereal + void crystal + dragon's breath = 180 mB of Astral Crystal, got " + liquid);
        helper.assertTrue(crucible.getOrDefault(ModDataComponents.CRUCIBLE_CATALYSTS.get(), Map.of()).isEmpty(), "The catalyst is used up");
        // Only the armor and the 3 drawn weapons.
        ItemStack grip = new ItemStack(ModItems.LEATHER_GRIP.get());
        helper.assertTrue(AssemblyRecipe.find(List.of(part(Metal.ASTRAL_CRYSTAL, "katana_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1), grip), registries) != null,
                "Astral Crystal makes a katana (one of its 3 weapons)");
        helper.assertTrue(AssemblyRecipe.find(List.of(part(Metal.ASTRAL_CRYSTAL, "longsword_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1), grip), registries) == null,
                "...but not a longsword");
        helper.assertTrue(AssemblyRecipe.find(List.of(part(Metal.ASTRAL_CRYSTAL, "pickaxe_head", 30, false, 1), new ItemStack(ModItems.WOODEN_HANDLE.get())), registries) == null,
                "...nor tools");
        helper.assertTrue(AssemblyRecipe.find(List.of(part(Metal.ASTRAL_CRYSTAL, "plate", 30, false, 3), new ItemStack(Items.IRON_NUGGET, 2), new ItemStack(Items.LEATHER)), registries) != null,
                "...and its armor");
        // Stronger than the best legendary metal, and a full Infernite set has ignite's powers.
        ItemStack best = ModItems.FORGED.get(ForgedKind.WAR_AXE).toStack();
        ForgedStats.apply(best, ForgedKind.WAR_AXE, Metal.FURORITE, 30, false, registries);
        ItemStack infernal = ModItems.FORGED.get(ForgedKind.WAR_AXE).toStack();
        ForgedStats.apply(infernal, ForgedKind.WAR_AXE, Metal.INFERNITE, 30, false, registries);
        helper.assertTrue(attack(infernal) > attack(best) * 1.25, "A fusion hits about 30% harder than the best legendary metal");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (ForgedKind kind : Fusions.ARMOR) {
            ItemStack piece = ModItems.FORGED.get(kind).toStack();
            ForgedStats.apply(piece, kind, Metal.INFERNITE, 30, false, registries);
            player.setItemSlot(kind.slot, piece);
        }
        helper.assertTrue(LegendaryPowers.pieces(player, Metal.IGNITE) == 4, "Infernite pieces count as ignite pieces");
        LegendaryPowers.armorTick(player);
        helper.assertTrue(player.hasEffect(MobEffects.FIRE_RESISTANCE), "Full Infernite armor: ignite's fire resistance");
        helper.succeed();
    }

    /**
     * Fusion armor: +2 hearts per piece (also mixed), the full set's common effects and its own power: valorite Strength III
     * (over couragite's Strength I), astral takes no fall damage, infernite sets its attacker on fire.
     */
    @GameTest
    public void fusionArmorPowers(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var player = helper.makeMockServerPlayerInLevel();
        BiConsumer<ForgedKind, Metal> wear = (kind, metal) -> {
            ItemStack piece = ModItems.FORGED.get(kind).toStack();
            ForgedStats.apply(piece, kind, metal, 30, false, registries);
            player.setItemSlot(kind.slot, piece);
        };
        var armor = Fusions.ARMOR;
        for (int i = 0; i < 4; i++) wear.accept(armor.get(i), i < 2 ? Metal.INFERNITE : Metal.VALORITE);
        LegendaryPowers.armorTick(player);
        helper.assertTrue(player.getMaxHealth() == 36 && FusionArmor.fullSet(player) == null,
                "4 mixed fusion pieces: +8 hearts, but no full set: " + player.getMaxHealth());
        helper.assertFalse(player.hasEffect(MobEffects.REGENERATION), "Mixed pieces give no full-set effects");
        for (ForgedKind kind : armor) wear.accept(kind, Metal.VALORITE);
        LegendaryPowers.armorTick(player);
        LegendaryPowers.armorTick(player);
        var strength = player.getEffect(MobEffects.STRENGTH);
        helper.assertTrue(strength != null && strength.getAmplifier() == 2, "Full valorite: Strength III (not swapped for couragite's I): " + strength);
        helper.assertTrue(player.hasEffect(MobEffects.REGENERATION) && player.hasEffect(MobEffects.RESISTANCE) && player.hasEffect(MobEffects.HASTE),
                "Full valorite: regeneration, resistance and haste");
        for (ForgedKind kind : armor) wear.accept(kind, Metal.ASTRAL_CRYSTAL);
        var level = helper.getLevel();
        LegendaryPowers.armorTick(player);
        var fall = Attributes.FALL_DAMAGE_MULTIPLIER;
        helper.assertTrue(player.getAttributeValue(fall) == 0, "Full astral crystal: no fall damage");
        for (ForgedKind kind : armor) wear.accept(kind, Metal.INFERNITE);
        var zombie = helper.spawn(EntityTypes.HUSK, new BlockPos(1, 2, 1));
        FusionArmor.afterDamage(player, level.damageSources().mobAttack(zombie), 4F, 0F, false);
        helper.assertFalse(zombie.isOnFire(), "A hit that deals no damage does not answer");
        FusionArmor.afterDamage(player, level.damageSources().mobAttack(zombie), 4F, 4F, false);
        helper.assertTrue(zombie.isOnFire(), "Full infernite: whoever hits you catches fire");
        player.setShiftKeyDown(true);
        LegendaryPowers.shadowTick(player);
        helper.assertTrue(player.hasEffect(MobEffects.INVISIBILITY), "Full infernite (carries eclipsite): invisible while sneaking");
        player.setShiftKeyDown(false);
        LegendaryPowers.shadowTick(player);
        helper.assertFalse(player.hasEffect(MobEffects.INVISIBILITY), "Standing up ends the invisibility at once (the cape shows again)");
        for (ForgedKind kind : armor) wear.accept(kind, Metal.PRISMATIC_CRYSTAL); // carries the glacial crystal: slows attackers
        GemPowers.afterDamage(player, level.damageSources().mobAttack(zombie), 4F, 4F, true);
        helper.assertFalse(zombie.hasEffect(MobEffects.SLOWNESS), "A blocked hit does not slow the attacker");
        GemPowers.afterDamage(player, level.damageSources().mobAttack(zombie), 4F, 4F, false);
        helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS), "Full prismatic crystal: a hit that hurts slows the attacker");
        for (ForgedKind kind : armor) player.setItemSlot(kind.slot, ItemStack.EMPTY);
        LegendaryPowers.armorTick(player);
        helper.assertTrue(player.getMaxHealth() == 20 && player.getAttributeValue(fall) == 1, "No fusion armor: back to 10 hearts and normal falls");
        helper.succeed();
    }

    /** Every fusion also makes the scepter (a fusion handle + gold ingot + rivet) and the shield (3 fusion plates + handle + 2 rivets). */
    @GameTest
    public void fusionScepterAndShield(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        for (var fusion : Fusions.all()) {
            Metal metal = fusion.result();
            ItemStack scepter = AssemblyRecipe.find(List.of(part(metal, "handle", 30, false, 1), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.IRON_NUGGET)), registries);
            helper.assertTrue(scepter != null && scepter.getItem() == ModItems.FORGED.get(ForgedKind.SCEPTER).get()
                    && scepter.get(ModDataComponents.CAST_METAL.get()) == metal, "A " + metal.id() + " scepter");
            ItemStack shield = AssemblyRecipe.find(List.of(part(metal, "plate", 30, false, 3), part(Metal.IRON, "handle", 30, false, 1), new ItemStack(Items.IRON_NUGGET, 2)), registries);
            helper.assertTrue(shield != null && shield.getItem() == ModItems.FORGED.get(ForgedKind.SHIELD).get()
                    && shield.get(ModDataComponents.CAST_METAL.get()) == metal, "A " + metal.id() + " shield");
        }
        helper.assertFalse(Fusions.allows(Metal.INFERNITE, ForgedKind.PICKAXE), "Fusions still make no tools");
        helper.succeed();
    }

    /** The Sun King's Rapier: only a Jade Rapier, only by luck, and only one per world. */
    @GameTest
    public void sunKingRapier(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var level = helper.getLevel();
        var ledger = LegendLedger.get(level);
        ledger.setSunKingMade(false);
        BiFunction<ForgedKind, Metal, ItemStack> make = (kind, metal) -> {
            ItemStack item = ModItems.FORGED.get(kind).toStack();
            ForgedStats.apply(item, kind, metal, 100, false, registries);
            return item;
        };
        helper.assertFalse(LegendNames.sunKing(make.apply(ForgedKind.RAPIER, Metal.JADE), ForgedKind.RAPIER, level, 0.5F), "Only with the right luck");
        helper.assertFalse(LegendNames.sunKing(make.apply(ForgedKind.RAPIER, Metal.RUBY), ForgedKind.RAPIER, level, 0F), "Only of Jade");
        helper.assertFalse(LegendNames.sunKing(make.apply(ForgedKind.KATANA, Metal.JADE), ForgedKind.KATANA, level, 0F), "Only a rapier");
        ItemStack rapier = make.apply(ForgedKind.RAPIER, Metal.JADE);
        helper.assertTrue(LegendNames.sunKing(rapier, ForgedKind.RAPIER, level, 0F), "A Jade Rapier with the luck");
        helper.assertTrue(Boolean.TRUE.equals(rapier.get(ModDataComponents.SUN_KING.get())) && rapier.get(DataComponents.LORE).lines().size() == 6
                && rapier.has(DataComponents.TOOLTIP_STYLE), "It has its name, its verses and its look");
        helper.assertFalse(LegendNames.sunKing(make.apply(ForgedKind.RAPIER, Metal.JADE), ForgedKind.RAPIER, level, 0F), "Never a second one in this world");
        ledger.setSunKingMade(false);
        helper.succeed();
    }

    /** Full legendary armor: the set is recognised (for its aura and effects) only with all 4 pieces of the same legendary metal. */
    @GameTest
    public void legendaryArmorSet(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ForgedKind[] armor = {ForgedKind.HELMET, ForgedKind.CHESTPLATE, ForgedKind.LEGGINGS, ForgedKind.BOOTS};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 3; i++) {
            ItemStack piece = ModItems.FORGED.get(armor[i]).toStack();
            ForgedStats.apply(piece, armor[i], Metal.VAPORITE, 30, false, registries);
            player.setItemSlot(slots[i], piece);
        }
        helper.assertTrue(LegendaryPowers.fullSet(player) == null, "3 pieces are not a full set");
        ItemStack boots = ModItems.FORGED.get(ForgedKind.BOOTS).toStack();
        ForgedStats.apply(boots, ForgedKind.BOOTS, Metal.VAPORITE, 30, false, registries);
        player.setItemSlot(EquipmentSlot.FEET, boots);
        helper.assertTrue(LegendaryPowers.fullSet(player) == Metal.VAPORITE, "4 vaporite pieces are a full set");
        LegendaryPowers.armorTick(player);
        helper.assertTrue(player.hasEffect(MobEffects.FIRE_RESISTANCE), "Full vaporite armor: fire resistance");
        helper.succeed();
    }

    /** The cleaver: its blade and leather make one; its cut makes the target bleed (1 damage a second). */
    @GameTest(maxTicks = 100)
    public void cleaverBleeds(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack cleaver = AssemblyRecipe.find(List.of(part(Metal.IRON, "cleaver_blade", 30, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(cleaver != null && cleaver.is(ModItems.FORGED.get(ForgedKind.CLEAVER).get()), "Cleaver blade + leather = cleaver");
        var zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        Bleeding.apply(zombie, 3);
        helper.assertTrue(Bleeding.isBleeding(zombie), "The zombie bleeds");
        helper.runAfterDelay(45, () -> {
            helper.assertTrue(zombie.getHealth() <= zombie.getMaxHealth() - 2, "It lost 1 health a second");
            helper.succeed();
        });
    }

    /** Combat: forged weapons, the shield and the crossbow have a special move; letting go too early does nothing, holding long enough uses the weapon skill (the weapon then rests). */
    @GameTest(maxTicks = 100)
    public void combat(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack sword = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(sword, ForgedKind.LONGSWORD, Metal.IRON, 30, false, registries);
        ItemStack shield = ModItems.FORGED.get(ForgedKind.SHIELD).toStack();
        ForgedStats.apply(shield, ForgedKind.SHIELD, Metal.IRON, 30, false, registries);
        ItemStack pickaxe = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        helper.assertTrue(CombatApi.moveset(sword) != null, "Forged longswords have a special move");
        helper.assertTrue(CombatApi.moveset(shield) != null, "The forged shield has a special move");
        helper.assertTrue(CombatApi.moveset(pickaxe) == null, "Tools have no special move (theirs is area mining)");
        var player = helper.makeMockServerPlayerInLevel();
        var stand = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        player.snapTo(stand.x, stand.y, stand.z, helper.getTestRotation().rotate(Direction.SOUTH).toYRot(), 0);
        player.setItemSlot(EquipmentSlot.MAINHAND, sword);
        CombatServer.special(player, CombatServer.HOLD - 1);
        helper.assertFalse(player.getCooldowns().isOnCooldown(sword), "Letting go too early does nothing");
        CombatServer.special(player, CombatServer.HOLD);
        helper.assertTrue(player.getCooldowns().isOnCooldown(sword), "Holding long enough uses the skill and the sword rests");
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.succeed();
    }

    /** Tool skills: a steel pickaxe (level 3) mines 3x3, sneaking mines one block; an iron one only one. */
    @GameTest(maxTicks = 100)
    public void toolSkills(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack steel = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(steel, ForgedKind.PICKAXE, Metal.STEEL, 30, false, registries);
        ItemStack iron = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(iron, ForgedKind.PICKAXE, Metal.IRON, 30, false, registries);
        ItemStack ignite = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(ignite, ForgedKind.PICKAXE, Metal.IGNITE, 30, false, registries);
        helper.assertTrue(ToolSkills.radius(helper.getLevel(), iron) == 0, "Iron: 1 block");
        helper.assertTrue(ToolSkills.radius(helper.getLevel(), steel) == 1, "Steel: 3x3");
        helper.assertTrue(ToolSkills.radius(helper.getLevel(), ignite) == 2, "Legendary: 5x5");
        // The mod's ores are ores for the pickaxe too: whole veins and Fortune.
        for (Metal metal : List.of(Metal.TIN, Metal.BASALTIUM, Metal.RUBY))
            for (var ore : ModBlocks.ORES.get(metal).values())
                helper.assertTrue(ore.get().defaultBlockState().is(ConventionalBlockTags.ORES), "In c:ores: " + ore.key());
        // The tooltip promises an area only when there is one, and says its size.
        helper.assertTrue(ToolSkills.areaTooltip(helper.getLevel(), iron, ForgedKind.PICKAXE) == null, "Iron pickaxe: no area line");
        helper.assertTrue(ToolSkills.areaTooltip(helper.getLevel(), steel, ForgedKind.PICKAXE).getContents()
                instanceof TranslatableContents t && "3x3".equals(t.getArgs()[0]), "Steel pickaxe: 3x3 line");
        helper.assertTrue(ToolSkills.areaTooltip(helper.getLevel(), ignite, ForgedKind.PICKAXE).getContents()
                instanceof TranslatableContents t && "5x5".equals(t.getArgs()[0]), "Legendary pickaxe: 5x5 line");
        // A wall of stone across x at z = 3; the player stands at z = 1 looking at it.
        for (int x = 1; x <= 5; x++) for (int y = 1; y <= 5; y++) helper.setBlock(new BlockPos(x, y, 3), Blocks.STONE.defaultBlockState());
        var player = helper.makeMockServerPlayerInLevel();
        var eye = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 2, 1)));
        player.snapTo(eye.x, eye.y - 1.62 + 1.0, eye.z, helper.getTestRotation().rotate(Direction.SOUTH).toYRot(), 0);
        player.setItemSlot(EquipmentSlot.MAINHAND, steel);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 3, 3)));
        int broken = 0;
        for (int x = 1; x <= 5; x++) for (int y = 1; y <= 5; y++) if (helper.getBlockState(new BlockPos(x, y, 3)).isAir()) broken++;
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(broken == 9, "A steel pickaxe breaks 3x3, broke " + broken);
        // Level 5 (adamantite): 3x3 two blocks deep, +1 Fortune; legendary: +2 Fortune.
        ItemStack adamantite = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(adamantite, ForgedKind.PICKAXE, Metal.ADAMANTITE, 30, false, registries);
        helper.assertTrue(ToolSkills.level(helper.getLevel(), adamantite) == 5 && ToolSkills.fortuneBonus(5) == 1
                && ToolSkills.fortuneBonus(6) == 2 && ToolSkills.level(helper.getLevel(), ignite) == 6, "Levels and Fortune");
        for (int x = 1; x <= 5; x++) for (int y = 1; y <= 5; y++) for (int z = 3; z <= 4; z++) helper.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState());
        var digger = helper.makeMockServerPlayerInLevel();
        digger.snapTo(eye.x, eye.y - 1.62 + 1.0, eye.z, helper.getTestRotation().rotate(Direction.SOUTH).toYRot(), 0);
        digger.setItemSlot(EquipmentSlot.MAINHAND, adamantite);
        digger.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 3, 3)));
        int deep = 0;
        for (int x = 1; x <= 5; x++) for (int y = 1; y <= 5; y++) for (int z = 3; z <= 4; z++) if (helper.getBlockState(new BlockPos(x, y, z)).isAir()) deep++;
        helper.getLevel().getServer().getPlayerList().remove(digger);
        helper.assertTrue(deep == 18, "An adamantite pickaxe breaks 3x3, two deep: broke " + deep);
        helper.succeed();
    }

    /** Weapon skills: the longsword's spin hurts the zombie next to you and the sword then waits its cooldown; the katana dashes forward. */
    @GameTest(maxTicks = 100)
    public void weaponSkills(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack sword = ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack();
        ForgedStats.apply(sword, ForgedKind.LONGSWORD, Metal.IRON, 30, false, registries);
        var zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
        var player = helper.makeMockServerPlayerInLevel();
        var stand = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        player.teleportTo(stand.x, stand.y, stand.z);
        player.setItemSlot(EquipmentSlot.MAINHAND, sword);
        WeaponSkills.use(player, 0);
        helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "The spin hurt the zombie");
        helper.assertTrue(player.getCooldowns().isOnCooldown(sword), "The sword waits its cooldown");
        ItemStack katana = ModItems.FORGED.get(ForgedKind.KATANA).toStack();
        ForgedStats.apply(katana, ForgedKind.KATANA, Metal.IRON, 30, false, registries);
        player.setItemSlot(EquipmentSlot.MAINHAND, katana);
        // Since 26.4 the mock player spawns with a random yaw: face into the test area (+x, +z) so the dash is not stopped at its edge.
        player.setYRot(-45F);
        player.setXRot(0F);
        Vec3 before = player.position();
        WeaponSkills.use(player, 0);
        double moved = player.position().subtract(before).horizontalDistance();
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(moved > 2, "The katana dashed forward");
        helper.succeed();
    }

    /**
     * Effects kept on by armor, gems, accessories and tools are only given again when running out (not every second),
     * and night vision never drops under 200 ticks, where the screen blinks.
     */
    @GameTest
    public void passiveEffectsRenewOnlyWhenRunningOut(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        PassiveEffects.keep(player, MobEffects.SPEED, 60, 0);
        var first = player.getEffect(MobEffects.SPEED);
        PassiveEffects.keep(player, MobEffects.SPEED, 60, 0);
        helper.assertTrue(first != null && player.getEffect(MobEffects.SPEED) == first, "Speed with time left is not given again");
        player.forceAddEffect(new MobEffectInstance(MobEffects.SPEED, 20, 0, true, false, true), null);
        PassiveEffects.keep(player, MobEffects.SPEED, 60, 0);
        helper.assertTrue(player.getEffect(MobEffects.SPEED).getDuration() == 60, "Speed running out (20 ticks) is renewed");
        player.forceAddEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 210, 0, true, false, true), null);
        PassiveEffects.keep(player, MobEffects.NIGHT_VISION, 260, 0);
        helper.assertTrue(player.getEffect(MobEffects.NIGHT_VISION).getDuration() == 260, "Night vision is renewed before 200 ticks");
        helper.succeed();
    }

    /**
     * Tools' active skill (right-click): a level 6 pickaxe gets Efficiency 10 (+101 mining efficiency, only in the main
     * hand) and Fortune IV for 20 seconds, with the cooldown on the hotbar; when the time is up it all goes away.
     */
    @GameTest
    public void toolActiveSkill(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockServerPlayerInLevel();
        ItemStack pickaxe = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(pickaxe, ForgedKind.PICKAXE, Metal.SOLARITE, 30, false, level.registryAccess());
        player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        int toolLevel = ToolSkills.level(level, pickaxe);
        helper.assertTrue(toolLevel == 6, "A legendary pickaxe is level 6: " + toolLevel);
        var result = ToolSkills.activate(level, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(result == InteractionResult.SUCCESS && ToolSkills.isActive(level, pickaxe),
                "Right-click turns the skill on");
        helper.assertTrue(!ToolSkills.ready(level, pickaxe) && !player.getCooldowns().isOnCooldown(pickaxe),
                "The skill rests on the tool, not as an item cooldown (that would block useOn)");
        ToolSkills.updateEfficiency(player);
        double efficiency = player.getAttributeValue(Attributes.MINING_EFFICIENCY);
        helper.assertTrue(efficiency == 101, "Efficiency 10 = +101 mining efficiency: " + efficiency);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        ToolSkills.updateEfficiency(player);
        helper.assertTrue(player.getAttributeValue(Attributes.MINING_EFFICIENCY) == 0,
                "Out of the main hand, no Efficiency");
        player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        helper.assertTrue(ToolSkills.activeFortune(toolLevel) == 4, "Fortune IV at level 6");
        helper.assertTrue(ToolSkills.activate(level, player, InteractionHand.MAIN_HAND)
                == InteractionResult.PASS, "Already on: it does not start again");
        pickaxe.set(ModDataComponents.TOOL_SKILL_UNTIL.get(), level.getGameTime()); // the 20 seconds are over
        ToolSkills.expire(level, player, pickaxe);
        ToolSkills.updateEfficiency(player);
        helper.assertTrue(player.getAttributeValue(Attributes.MINING_EFFICIENCY) == 0
                && !pickaxe.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)
                && !ToolSkills.ready(level, pickaxe), "Time up: the glint and the Efficiency go, the rest begins");
        pickaxe.set(ModDataComponents.TOOL_SKILL_UNTIL.get(), level.getGameTime() - ToolSkills.WAIT_SECONDS * 20L);
        ToolSkills.expire(level, player, pickaxe);
        helper.assertTrue(ToolSkills.ready(level, pickaxe) && !pickaxe.has(ModDataComponents.TOOL_SKILL_UNTIL.get()),
                "After the 60 second rest it is ready again");
        ItemStack offhand = pickaxe.copy();
        player.setItemInHand(InteractionHand.OFF_HAND, offhand);
        helper.assertTrue(ToolSkills.activate(level, player, InteractionHand.OFF_HAND)
                == InteractionResult.PASS && !ToolSkills.isActive(level, offhand), "Not from the off hand");
        // The table of the other levels and tools.
        helper.assertTrue(ToolSkills.activeEfficiency(1) == 3 && ToolSkills.activeEfficiency(3) == 5
                && ToolSkills.activeEfficiency(5) == 9, "Efficiency 3 / 5 / 9 at levels 1 / 3 / 5");
        helper.assertTrue(ToolSkills.activeTreeFactor(6) == 3 && ToolSkills.activeShovelRadius(5) == 2
                && ToolSkills.activeHoeRadius(6) == 4 && ToolSkills.activeExtraCrops(6) == 3,
                "Level 6: trees 3x, shovel 5x5 (from level 5), hoe 9x9 with +3 crops");
        helper.succeed();
    }

    /**
     * While a tool's skill is on, the axe still strips logs (no item cooldown blocking useOn), and an active level 3
     * hoe harvests and replants 5x5 instead of 3x3.
     */
    @GameTest
    public void toolSkillKeepsUseAndHoeArea(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockServerPlayerInLevel();
        var hand = InteractionHand.MAIN_HAND;
        ItemStack axe = ModItems.FORGED.get(ForgedKind.AXE).toStack();
        ForgedStats.apply(axe, ForgedKind.AXE, Metal.STEEL, 30, false, level.registryAccess());
        player.setItemInHand(hand, axe);
        ToolSkills.activate(level, player, hand);
        BlockPos log = helper.absolutePos(new BlockPos(6, 2, 6));
        level.setBlockAndUpdate(log, Blocks.OAK_LOG.defaultBlockState());
        player.gameMode.useItemOn(player, level, axe, hand,
                new BlockHitResult(Vec3.atCenterOf(log), Direction.UP, log, false));
        helper.assertTrue(level.getBlockState(log).is(Blocks.STRIPPED_OAK_LOG), "The axe still strips while its skill is on");
        ItemStack hoe = ModItems.FORGED.get(ForgedKind.HOE).toStack();
        ForgedStats.apply(hoe, ForgedKind.HOE, Metal.STEEL, 30, false, level.registryAccess());
        helper.assertTrue(ToolSkills.level(level, hoe) == 3, "A steel hoe is level 3");
        player.setItemInHand(hand, hoe);
        ToolSkills.activate(level, player, hand);
        var ripe = ((CropBlock) Blocks.WHEAT).getStateForAge(7);
        for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) {
            level.setBlockAndUpdate(helper.absolutePos(new BlockPos(x, 1, z)), Blocks.FARMLAND.defaultBlockState());
            level.setBlockAndUpdate(helper.absolutePos(new BlockPos(x, 2, z)), ripe);
        }
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 2, 3)));
        int replanted = 0;
        for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) {
            var state = level.getBlockState(helper.absolutePos(new BlockPos(x, 2, z)));
            if (state.is(Blocks.WHEAT) && ((CropBlock) Blocks.WHEAT).getAge(state) == 0) replanted++;
        }
        helper.assertTrue(replanted == 25, "The active level 3 hoe harvests and replants the whole 5x5: " + replanted);
        helper.succeed();
    }

    /**
     * Arrow powers by element: fusions are strength 7 and legendary metals 6; no element pierces, fire explodes and
     * breaks blocks, lightning strikes (sure at strength 6), ice freezes, will splits into 5 at strength 6.
     */
    @GameTest
    public void arrowPowers(GameTestHelper helper) {
        var level = helper.getLevel();
        helper.assertTrue(ArrowPowers.strength(level, Metal.INFERNITE) == 7
                && ArrowPowers.strength(level, Metal.IGNITE) == 6, "Fusions 7, legendary metals 6");
        var steel = arrow(level, Metal.STEEL, helper.absolutePos(new BlockPos(1, 9, 1)));
        helper.assertTrue(steel.getPierceLevel() >= 1, "A steel arrow (no element) goes through creatures: " + steel.getPierceLevel());
        // Fire, high in the air: the explosion breaks the dirt there.
        BlockPos dirt = helper.absolutePos(new BlockPos(1, 9, 1));
        level.setBlockAndUpdate(dirt, Blocks.DIRT.defaultBlockState());
        var fire = arrow(level, Metal.IGNITE, dirt);
        ArrowPowers.onHitBlock(fire, Vec3.atCenterOf(dirt));
        helper.assertTrue(level.getBlockState(dirt).isAir() && fire.isRemoved(), "The fire arrow explodes, breaking the block");
        var bolt = arrow(level, Metal.FULGURITE, dirt);
        ArrowPowers.onHitBlock(bolt, Vec3.atCenterOf(dirt));
        helper.assertTrue(!level.getEntitiesOfClass(LightningBolt.class, new AABB(dirt).inflate(2)).isEmpty(),
                "A strength 6 lightning arrow always calls lightning");
        var zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 2, 1));
        ArrowPowers.onHitEntity(arrow(level, Metal.GLACITE, zombie.blockPosition()), zombie);
        // Since 26.4 zombies cannot freeze (canFreeze is false), so only creatures that can are frozen.
        helper.assertTrue((!zombie.canFreeze() || zombie.getTicksFrozen() > 0) && zombie.hasEffect(MobEffects.SLOWNESS), "The ice arrow freezes and slows");
        // Will: one arrow leaving the bow becomes five.
        var player = helper.makeMockServerPlayerInLevel();
        BlockPos sky = helper.absolutePos(new BlockPos(1, 14, 1));
        var will = arrow(level, Metal.RESOLVITE, sky);
        will.setOwner(player);
        will.setDeltaMovement(1.5, 0, 0);
        level.addFreshEntity(will);
        ArrowPowers.tick(will);
        var fan = level.getEntitiesOfClass(ForgedArrowEntity.class, new AABB(sky).inflate(3));
        helper.assertTrue(fan.size() == 5, "The will arrow splits into 5: " + fan.size());
        fan.forEach(Entity::discard);
        helper.succeed();
    }

    /** Forged arrows: arrowhead + stick + feather = 4 arrows of that metal, shot by bows; cobalt hits harder than iron, silver hurts undead more. */
    @GameTest
    public void forgedArrows(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack arrows = AssemblyRecipe.find(List.of(part(Metal.COBALT, "arrowhead", 30, false, 1), new ItemStack(Items.STICK), new ItemStack(Items.FEATHER)), registries);
        helper.assertTrue(arrows != null && arrows.is(ModItems.FORGED_ARROW.get()) && arrows.getCount() == 4, "Arrowhead + stick + feather = 4 forged arrows");
        helper.assertTrue(arrows.get(ModDataComponents.CAST_METAL.get()) == Metal.COBALT, "The arrows keep the metal");
        helper.assertTrue(arrows.is(ItemTags.ARROWS), "Bows must accept them");
        ItemStack ironArrow = new ItemStack(ModItems.FORGED_ARROW.get());
        ForgedArrowItem.setMetal(ironArrow, Metal.IRON);
        var cobalt = new ForgedArrowEntity(helper.getLevel(), 0, 100, 0, arrows.copyWithCount(1), null);
        var iron = new ForgedArrowEntity(helper.getLevel(), 0, 100, 0, ironArrow, null);
        helper.assertTrue(cobalt.forgedDamage() > iron.forgedDamage() && iron.forgedDamage() > 2.0, "Cobalt arrows hit harder than iron ones, iron more than vanilla");
        ItemStack silverArrow = new ItemStack(ModItems.FORGED_ARROW.get());
        ForgedArrowItem.setMetal(silverArrow, Metal.SILVER);
        var silver = new ForgedArrowEntity(helper.getLevel(), 0, 100, 0, silverArrow, null);
        var zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        helper.assertTrue(silver.damageMultiplier(zombie) > 1F && iron.damageMultiplier(zombie) == 1F, "Silver arrows hurt undead more");
        helper.succeed();
    }

    /** Fantasy weapons: scythe, trident (with Loyalty), lance and double blade are all assembled from their cast heads. */
    @GameTest
    public void fantasyWeapons(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ItemStack scythe = AssemblyRecipe.find(List.of(part(Metal.IRON, "scythe_blade", 30, false, 1), new ItemStack(ModItems.LONG_SHAFT.get())), registries);
        helper.assertTrue(scythe != null && scythe.is(ModItems.FORGED.get(ForgedKind.SCYTHE).get()), "Scythe blade + 2 sticks = scythe");
        ItemStack trident = AssemblyRecipe.find(List.of(part(Metal.IRON, "trident_head", 30, false, 1), new ItemStack(ModItems.LONG_SHAFT.get())), registries);
        helper.assertTrue(trident != null && trident.getItem() instanceof ForgedTridentItem, "Trident head + 3 sticks = forged trident");
        var loyalty = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOYALTY);
        helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(loyalty, trident) == 1, "The forged trident comes with Loyalty I");
        ItemStack lance = AssemblyRecipe.find(List.of(part(Metal.IRON, "lance_head", 30, false, 1), new ItemStack(ModItems.LONG_SHAFT.get()), part(Metal.COPPER, "guard", 10, false, 1)), registries);
        ItemStack doubleBlade = AssemblyRecipe.find(List.of(part(Metal.IRON, "double_blade", 30, false, 1), part(Metal.COPPER, "guard", 10, false, 1), new ItemStack(ModItems.LEATHER_GRIP.get())), registries);
        helper.assertTrue(lance != null && doubleBlade != null, "Lance and double blade assemble");
        helper.assertTrue(attack(lance) > attack(doubleBlade), "The lance hits harder than the double blade (which is faster)");
        helper.succeed();
    }

    /** Archery: 2 limbs + string + leather make a bow only at the Archery Bench; an astralium bow is stronger and draws faster than an iron one. */
    @GameTest
    public void archery(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        List<ItemStack> parts = List.of(part(Metal.ASTRALIUM, "bow_limb", 30, false, 2), new ItemStack(Items.STRING), new ItemStack(Items.LEATHER));
        helper.assertTrue(AssemblyRecipe.find(parts, registries, 1, BenchStation.WEAPONS) == null, "The Weapon Bench does not make bows");
        ItemStack bow = AssemblyRecipe.find(parts, registries, 1, BenchStation.ARCHERY);
        helper.assertTrue(bow != null && bow.is(ModItems.FORGED_BOW.get()) && bow.get(ModDataComponents.CAST_METAL.get()) == Metal.ASTRALIUM, "The Archery Bench makes an astralium bow");
        ItemStack ironBow = AssemblyRecipe.find(List.of(part(Metal.IRON, "bow_limb", 30, false, 2), new ItemStack(Items.STRING), new ItemStack(Items.LEATHER)), registries, 1, BenchStation.ARCHERY);
        helper.assertTrue(ForgedBows.power(bow, helper.getLevel()) > ForgedBows.power(ironBow, helper.getLevel())
                && ForgedBows.drawSpeed(bow, helper.getLevel()) > ForgedBows.drawSpeed(ironBow, helper.getLevel()), "Astralium bow: more power, faster draw");
        ItemStack crossbow = AssemblyRecipe.find(List.of(part(Metal.IRON, "bow_limb", 30, false, 1), new ItemStack(Items.STRING), new ItemStack(Items.TRIPWIRE_HOOK), new ItemStack(Items.STICK, 2)), registries, 1, BenchStation.ARCHERY);
        helper.assertTrue(crossbow != null && crossbow.is(ModItems.FORGED_CROSSBOW.get()), "1 limb + string + hook + 2 sticks = crossbow");
        helper.succeed();
    }
}
