package com.metallurgia.forging;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.gem.Gems;
import com.metallurgia.metal.Metal;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * The fusions: the strongest materials, two legendary materials melted into one.
 * - Crystal fusions: two crystals that only melt together (a lone crystal can melt, but never be poured);
 * - Mineral fusions: two magic minerals or legendary alloys.
 * They form in the crucible at almost 4000 °C (only on the grill right above a very hot bed), only with their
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

    /** What a fusion can be made into: its 4 armor pieces, its weapons, the scepter and the shield. Any other metal: anything. */
    public static boolean allows(Metal metal, ForgedKind kind) {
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

    public static boolean isCatalyst(ItemStack stack) {
        return stack.is(Items.DRAGON_BREATH) || stack.is(Items.NETHER_STAR);
    }
}
