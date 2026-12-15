package com.metallurgia.forging;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.gem.Gems;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

/**
 * The fusions: the strongest materials, two legendary materials melted into one.
 * - Crystal fusions: two crystals that only melt together (a lone crystal can melt, but never be poured);
 * - Mineral fusions: two magic minerals or legendary alloys.
 * They form in the crucible at almost 4000 °C (on the grill right above a very hot bed, or in a netherite bed), only with their
 * catalyst lying in the crucible (dragon's breath for crystals, a Nether star for minerals), and give half of
 * the metal put in. Only a level {@link #SMITH_LEVEL} smith can work them. Each one makes the 4 armor pieces
 * and just 3 weapons, drawn once among all the weapons. Everything they wear or wield has the powers of both
 * of their materials (and of the materials of those, for fusions of alloys).
 */
public final class Fusions {
    /** Smith level needed to work a fusion. */
    public static final int SMITH_LEVEL = 40;
    /** The armor every fusion makes. */
    public static final List<ForgedKind> ARMOR = List.of(ForgedKind.HELMET, ForgedKind.CHESTPLATE, ForgedKind.LEGGINGS, ForgedKind.BOOTS);
    /** What every fusion also makes, besides its armor and weapons. */
    public static final List<ForgedKind> GEAR = List.of(ForgedKind.SCEPTER, ForgedKind.SHIELD);

    /** A fusion: its two materials, the catalyst it needs and its 3 weapons. */
    public record Fusion(Metal result, Metal a, Metal b, Item catalyst, List<ForgedKind> weapons) {}

    private static final Map<Metal, Fusion> FUSIONS = new EnumMap<>(Metal.class);

    static {
        crystal(Metal.ASTRAL_CRYSTAL, Metal.ETHEREAL_CRYSTAL, Metal.VOID_CRYSTAL, ForgedKind.GLAIVE, ForgedKind.KATANA);
        crystal(Metal.ANIMIC_CRYSTAL, Metal.BLOOD_CRYSTAL, Metal.SPIRIT_CRYSTAL, ForgedKind.DOUBLE_BLADE, ForgedKind.FORGED_TRIDENT);
        crystal(Metal.PRISMATIC_CRYSTAL, Metal.SOLAR_CRYSTAL, Metal.GLACIAL_CRYSTAL, ForgedKind.CLEAVER, ForgedKind.LANCE, ForgedKind.DAGGER);
        mineral(Metal.ASCENDITE, Metal.RESOLVITE, Metal.ESPERITE, ForgedKind.PIKE, ForgedKind.WARHAMMER, ForgedKind.RAPIER);
        mineral(Metal.VALORITE, Metal.COURAGITE, Metal.FURORITE, ForgedKind.HALBERD, ForgedKind.SCYTHE);
        mineral(Metal.CATACLYSMITE, Metal.VAPORITE, Metal.TEMPESTITE, ForgedKind.GREATSWORD, ForgedKind.LONGSWORD, ForgedKind.STILETTO);
        mineral(Metal.INFERNITE, Metal.ECLIPSITE, Metal.IGNITE, ForgedKind.FLANGED_MACE, ForgedKind.WAR_AXE, ForgedKind.DAGGER);
    }

    private static void crystal(Metal result, Metal a, Metal b, ForgedKind... weapons) {
        FUSIONS.put(result, new Fusion(result, a, b, Items.DRAGON_BREATH, List.of(weapons)));
    }

    private static void mineral(Metal result, Metal a, Metal b, ForgedKind... weapons) {
        FUSIONS.put(result, new Fusion(result, a, b, Items.NETHER_STAR, List.of(weapons)));
    }

    private Fusions() {}

    public static List<Fusion> all() {
        return List.copyOf(FUSIONS.values());
    }

    public static @Nullable Fusion of(@Nullable Metal metal) {
        return metal == null ? null : FUSIONS.get(metal);
    }

    public static boolean isFusion(@Nullable Metal metal) {
        return of(metal) != null;
    }

    /**
     * What a metal can be made into. A fusion: its 4 armor pieces, its weapons, the scepter and the shield. Any other metal:
     * anything it is made of (ForgedKind#madeOf: no chainmail, samurai helmets or horse armor of the Nether and End metals).
     */
    public static boolean allows(Metal metal, ForgedKind kind) {
        if (!kind.madeOf(metal)) return false;
        Fusion fusion = of(metal);
        return fusion == null || ARMOR.contains(kind) || GEAR.contains(kind) || fusion.weapons().contains(kind);
    }

    /** The materials whose powers a fusion has: both of its own, and theirs if they are fusions or legendary alloys too. */
    public static List<Metal> powers(Metal metal) {
        List<Metal> powers = new ArrayList<>();
        Fusion fusion = of(metal);
        if (fusion == null) return powers;
        for (Metal parent : List.of(fusion.a(), fusion.b())) {
            powers.add(parent);
            powers.addAll(powers(parent));
        }
        return powers;
    }

    /** True if this metal is the material itself or a fusion that carries its powers. */
    public static boolean carries(@Nullable Metal metal, Metal material) {
        return metal == material || (metal != null && powers(metal).contains(material));
    }

    /** The material whose element and signature skill a fusion uses: its first one. */
    public static Metal primary(Metal metal) {
        Fusion fusion = of(metal);
        return fusion == null ? metal : primary(fusion.a());
    }

    /** A rough crystal that can go into the crucible for a crystal fusion, or null. */
    public static @Nullable Metal crystalOf(ItemStack stack) {
        for (Fusion fusion : FUSIONS.values()) {
            if (fusion.catalyst() != Items.DRAGON_BREATH) continue;
            for (Metal crystal : List.of(fusion.a(), fusion.b())) {
                if (stack.is(Gems.rough(crystal))) return crystal;
            }
        }
        return null;
    }

    /** The item a fusion material goes into the mix as: the rough crystal, or the ingot of a mineral / alloy. */
    public static Item materialItem(Metal material) {
        return material.isGem() ? Gems.rough(material) : ModItems.INGOTS.get(material).get();
    }

    /** The fusion whose mix this is ("Mistura de Infernita"), or null. */
    public static @Nullable Fusion mixOf(ItemStack stack) {
        for (var entry : ModItems.FUSION_MIXES.entrySet()) {
            if (stack.is(entry.getValue().get())) return FUSIONS.get(entry.getKey());
        }
        return null;
    }

    /** mB of each material in a mix (one ingot or rough crystal of each). */
    public static final int MIX_SHARE = 90;

    /**
     * Whether a fusion can be cast into this shape. Only the main parts of forged items are restricted (to its armor,
     * weapons, scepter and shield); ingots, nuggets, decor and parts any metal takes (a guard) are always fine.
     */
    public static boolean allowsShape(Metal metal, ResourceKey<MoldShape> shape,
                                      HolderLookup.Provider registries) {
        if (!isFusion(metal) && !metal.isNether() && !metal.isEnd()) return true; // (ForgedKind#madeOf: no Nether / End chainmail rings)
        Set<ForgedKind> kinds = forgedMains(registries).get(shape);
        return kinds == null || kinds.stream().anyMatch(kind -> allows(metal, kind));
    }

    /** For each shape that is the main part of a forged item, the items it makes (built once per set of registries). */
    private static Map<ResourceKey<MoldShape>, Set<ForgedKind>> forgedMains = Map.of();
    private static @Nullable Object forgedMainsFor;

    private static Map<ResourceKey<MoldShape>, Set<ForgedKind>> forgedMains(
            HolderLookup.Provider registries) {
        if (forgedMainsFor != registries) {
            Map<ResourceKey<MoldShape>, Set<ForgedKind>> mains = new HashMap<>();
            for (var holder : registries.lookupOrThrow(ModRegistries.ASSEMBLY).listElements().toList()) {
                AssemblyRecipe recipe = holder.value();
                if (recipe.metal().isEmpty() && recipe.result() instanceof ForgedItem forged) {
                    mains.computeIfAbsent(recipe.mainShape(), k -> EnumSet.noneOf(ForgedKind.class)).add(forged.kind());
                }
            }
            forgedMains = mains;
            forgedMainsFor = registries;
        }
        return forgedMains;
    }

    /** "Valorite only makes armor, a scepter, a shield and: Forged Halberd, Forged Scythe." */
    public static net.minecraft.network.chat.Component onlyMessage(Metal metal) {
        Fusion fusion = of(metal);
        MutableComponent weapons = net.minecraft.network.chat.Component.empty();
        if (fusion != null) {
            for (int i = 0; i < fusion.weapons().size(); i++) {
                if (i > 0) weapons.append(", ");
                weapons.append(net.minecraft.network.chat.Component.translatable(
                        ModItems.FORGED.get(fusion.weapons().get(i)).get().getDescriptionId()));
            }
        }
        return net.minecraft.network.chat.Component.translatable("metallurgia.fusion.only",
                net.minecraft.network.chat.Component.translatable("metal.metallurgia." + metal.id()), weapons);
    }

    /** The message for a fusion piece on a bench that it cannot make anything with, or null. */
    public static net.minecraft.network.chat.@Nullable Component benchProblem(List<ItemStack> parts, HolderLookup.Provider registries) {
        for (ItemStack part : parts) {
            Metal metal = part.get(ModDataComponents.CAST_METAL.get());
            var shape = part.get(ModDataComponents.MOLD_SHAPE.get());
            if (metal != null && shape != null && part.is(ModItems.CAST_PIECE.get()) && !allowsShape(metal, shape, registries)) {
                return onlyMessage(metal);
            }
        }
        return null;
    }

    public static boolean isCatalyst(ItemStack stack) {
        return stack.is(Items.DRAGON_BREATH) || stack.is(Items.NETHER_STAR);
    }
}
