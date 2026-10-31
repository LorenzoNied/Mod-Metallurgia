package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.AssemblyRecipe.Extra;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/**
 * Default smithing bench recipes (data/metallurgia/metallurgia/assembly/*.json).
 * Tools, axes, hammers and maces: head + wooden handle. Swords: blade + guard + leather grip.
 * Short blades: blade + leather grip. Polearms: head + long shaft.
 * Armor: plates + rivets (any nugget) + leather lining (phase 12 table).
 */
public final class ModAssembly {
    public static void bootstrap(BootstrapContext<AssemblyRecipe> context) {
        Extra handle = item(ModItems.WOODEN_HANDLE.get(), 1);
        Extra shaft = item(ModItems.LONG_SHAFT.get(), 1);
        Extra grip = item(ModItems.LEATHER_GRIP.get(), 1);
        Extra guard = shape("guard", 1);

        add(context, ForgedKind.PICKAXE, "pickaxe_head", 1, handle);
        add(context, ForgedKind.AXE, "axe_head", 1, handle);
        add(context, ForgedKind.SHOVEL, "shovel_head", 1, handle);
        add(context, ForgedKind.HOE, "hoe_head", 1, handle);
        add(context, ForgedKind.HAMMER, "hammer_head", 1, handle);
        add(context, ForgedKind.TONGS, "handle", 2);

        add(context, ForgedKind.LONGSWORD, "longsword_blade", 1, guard, grip);
        add(context, ForgedKind.KATANA, "katana_blade", 1, guard, grip);
        add(context, ForgedKind.RAPIER, "rapier_blade", 1, guard, grip);
        add(context, ForgedKind.GREATSWORD, "greatsword_blade", 1, guard, grip);
        add(context, ForgedKind.DAGGER, "dagger_blade", 1, grip);
        add(context, ForgedKind.STILETTO, "stiletto_blade", 1, grip);
        add(context, ForgedKind.PIKE, "spear_head", 1, shaft);
        add(context, ForgedKind.HALBERD, "halberd_head", 1, shaft);
        add(context, ForgedKind.GLAIVE, "glaive_blade", 1, shaft);
        add(context, ForgedKind.FLANGED_MACE, "flanged_mace_head", 1, handle);
        add(context, ForgedKind.WARHAMMER, "warhammer_head", 1, handle);
        add(context, ForgedKind.WAR_AXE, "war_axe_head", 1, handle);
        add(context, ForgedKind.CLEAVER, "cleaver_blade", 1, grip);
        // Fantasy weapons.
        add(context, ForgedKind.SCYTHE, "scythe_blade", 1, shaft);
        add(context, ForgedKind.FORGED_TRIDENT, "trident_head", 1, shaft);
        add(context, ForgedKind.CHAKRAM, "chakram", 1, grip);
        add(context, ForgedKind.CLAWS, "claw_blades", 2, item(ModItems.LEATHER_GRIP.get(), 2));
        add(context, ForgedKind.LANCE, "lance_head", 1, shaft, guard);
        add(context, ForgedKind.DOUBLE_BLADE, "double_blade", 1, guard, grip);
        // Heavy throwing weapons (any metal).
        add(context, ForgedKind.ANCHOR, "anchor_head", 1, item(Items.IRON_CHAIN, 2));
        // Archery Bench: bows (2 limbs + string or metal wire + leather grip) and crossbows.
        context.register(ResourceKey.create(ModRegistries.ASSEMBLY, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "forged_bow")),
                new AssemblyRecipe(ModRegistries.shapeKey("bow_limb"), 2, List.of(item(Items.STRING, 1), item(Items.LEATHER, 1)), ModItems.FORGED_BOW.get(), 1));
        context.register(ResourceKey.create(ModRegistries.ASSEMBLY, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "forged_bow_wire")),
                new AssemblyRecipe(ModRegistries.shapeKey("bow_limb"), 2, List.of(shape("wire", 1), item(Items.LEATHER, 1)), ModItems.FORGED_BOW.get(), 1));
        context.register(ResourceKey.create(ModRegistries.ASSEMBLY, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "forged_crossbow")),
                new AssemblyRecipe(ModRegistries.shapeKey("bow_limb"), 1, List.of(item(Items.STRING, 1), item(Items.TRIPWIRE_HOOK, 1), item(Items.STICK, 2)), ModItems.FORGED_CROSSBOW.get(), 1));

        add(context, ForgedKind.HELMET, "plate", 3, rivets(2), item(Items.LEATHER, 1));
        // Distinct ingredient counts avoid an ambiguous match with the original helmet.
        add(context, ForgedKind.SAMURAI_HELMET, "plate", 3, rivets(2), item(Items.LEATHER, 2));
        add(context, ForgedKind.SAMURAI_MASK, "plate", 2, rivets(2), item(Items.LEATHER, 1), item(Items.BONE, 2));
        add(context, ForgedKind.SAMURAI_HELMET_MASK, "plate", 4, rivets(4), item(Items.LEATHER, 2), item(Items.BONE, 2));
        add(context, ForgedKind.CHESTPLATE, "plate", 4, rivets(4), item(Items.LEATHER, 2));
        add(context, ForgedKind.LEGGINGS, "plate", 4, rivets(4), item(Items.LEATHER, 2));
        add(context, ForgedKind.BOOTS, "plate", 2, rivets(2), item(Items.LEATHER, 1));

        // Gear: shield (plates riveted on a handle), horse armor (big barding), horseshoes (one plate, nailed).
        add(context, ForgedKind.SHIELD, "plate", 3, shape("handle", 1), rivets(2));
        add(context, ForgedKind.HORSE_ARMOR, "plate", 5, rivets(4), item(Items.LEATHER, 3));
        add(context, ForgedKind.HORSESHOES, "plate", 1, rivets(4));
        // Decorative metalwork: one recipe per metal (the result is the block of that metal).
        for (var kind : com.metallurgia.registry.ModDecor.Kind.values()) {
            for (var entry : com.metallurgia.registry.ModDecor.ITEMS.get(kind).entrySet()) {
                List<Extra> extras = switch (kind) {
                    case LANTERN -> List.of(item(Items.TORCH, 1));
                    case GATE -> List.of(item(Items.STICK, 2));
                    default -> List.of();
                };
                context.register(ResourceKey.create(ModRegistries.ASSEMBLY, Identifier.fromNamespaceAndPath(Metallurgia.MODID, kind.blockId(entry.getKey()))),
                        new AssemblyRecipe(ModRegistries.shapeKey(kind.shape), kind.pieces, extras, entry.getValue().get(), kind.count, Optional.of(entry.getKey())));
            }
        }
        // Fantasy pieces (legendary metals only, checked in AssemblyRecipe).
        add(context, ForgedKind.WINGS, "plate", 4, item(Items.PHANTOM_MEMBRANE, 2), rivets(2));
        add(context, ForgedKind.CROWN, "plate", 2, item(Items.DIAMOND, 1), rivets(2));
        add(context, ForgedKind.HALO, "plate", 1, item(Items.GLOWSTONE_DUST, 2));
        add(context, ForgedKind.HORNS, "plate", 2, item(Items.BONE, 2));
        add(context, ForgedKind.SCEPTER, "handle", 1, item(Items.GOLD_INGOT, 1), rivets(1));
        // Accessories: a cast accessory core (legendary metals only) + the item that gives the effect.
        for (var effect : com.metallurgia.accessory.AccessoryEffect.values()) {
            if(effect.isArmorAdornment())continue; // These cosmetic items use their own crafting-table recipes.
            context.register(ResourceKey.create(ModRegistries.ASSEMBLY, Identifier.fromNamespaceAndPath(Metallurgia.MODID, effect.itemId())),
                    effect.guardianMetal == null
                            ? new AssemblyRecipe(ModRegistries.shapeKey("accessory_core"), 1, List.of(item(effect.extra, effect.extraCount())), ModItems.ACCESSORIES.get(effect).get(), 1)
                            : new AssemblyRecipe(ModRegistries.shapeKey("accessory_core"), 1, List.of(item(Items.TOTEM_OF_UNDYING, 1), item(effect.extra, 4)), ModItems.ACCESSORIES.get(effect).get(), 1, java.util.Optional.of(effect.guardianMetal)));
        }
        // Adornment wings, at the Armor Bench: 2 plates of their metal, the membranes and 4 rivets. Crystals cannot be cast
        // alone, so crystal wings take plates of any legendary metal and 2 of the rough crystal.
        for (var effect : com.metallurgia.accessory.AccessoryEffect.values()) {
            if (effect.cosmeticSlotIndex() != com.metallurgia.accessory.Accessories.WINGS_SLOT) continue;
            Metal metal = effect.armorMetal;
            List<Extra> extras = new ArrayList<>(List.of(item(effect.extra, 2), rivets(4)));
            if (metal.isGem()) extras.add(item(com.metallurgia.gem.Gems.rough(metal), 2));
            context.register(ResourceKey.create(ModRegistries.ASSEMBLY, Identifier.fromNamespaceAndPath(Metallurgia.MODID, effect.itemId())),
                    new AssemblyRecipe(ModRegistries.shapeKey("plate"), 2, extras, ModItems.ACCESSORIES.get(effect).get(), 1,
                            metal.isGem() ? Optional.empty() : Optional.of(metal)));
        }
        // Chainmail: mail rings (drawplate) + leather lining.
        add(context, ForgedKind.MAIL_COIF, "rings", 10, item(Items.LEATHER, 1));
        add(context, ForgedKind.MAIL_SHIRT, "rings", 16, item(Items.LEATHER, 2));
        add(context, ForgedKind.MAIL_LEGGINGS, "rings", 14, item(Items.LEATHER, 2));
        add(context, ForgedKind.MAIL_BOOTS, "rings", 8, item(Items.LEATHER, 1));
        // Forged arrows: an arrowhead of any metal + a stick + a feather = 4 arrows.
        context.register(ResourceKey.create(ModRegistries.ASSEMBLY, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "forged_arrow")),
                new AssemblyRecipe(ModRegistries.shapeKey("arrowhead"), 1, List.of(item(Items.STICK, 1), item(Items.FEATHER, 1)), ModItems.FORGED_ARROW.get(), 4));
    }

    private static void add(BootstrapContext<AssemblyRecipe> context, ForgedKind kind, String mainShape, int mainCount, Extra... extras) {
        add(context, kind, mainShape, mainCount, 1, extras);
    }

    private static void add(BootstrapContext<AssemblyRecipe> context, ForgedKind kind, String mainShape, int mainCount, int count, Extra... extras) {
        context.register(ResourceKey.create(ModRegistries.ASSEMBLY, Identifier.fromNamespaceAndPath(Metallurgia.MODID, kind.id)),
                new AssemblyRecipe(ModRegistries.shapeKey(mainShape), mainCount, List.of(extras), ModItems.FORGED.get(kind).get(), count));
    }

    private static Extra item(ItemLike item, int count) {
        return new Extra(Optional.empty(), Optional.of(Ingredient.of(item)), count);
    }

    private static Extra shape(String shape, int count) {
        return new Extra(Optional.of(ModRegistries.shapeKey(shape)), Optional.empty(), count);
    }

    /** Rivets: nuggets of any metal (vanilla iron, gold, copper and every mod metal). */
    private static Extra rivets(int count) {
        List<Item> nuggets = new ArrayList<>(List.of(Items.IRON_NUGGET, Items.GOLD_NUGGET, Items.COPPER_NUGGET));
        for (Metal metal : Metal.ingotMetals()) nuggets.add(ModItems.NUGGETS.get(metal).get());
        return new Extra(Optional.empty(), Optional.of(Ingredient.of(nuggets.stream())), count);
    }

    private ModAssembly() {}
}
