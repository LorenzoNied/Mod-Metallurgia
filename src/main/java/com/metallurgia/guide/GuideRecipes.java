package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

/**
 * Which Smithing Bench recipes a player knows, as the Smith's Manual shows them (the others are "???").
 * The recipes appear while the player works, never all at once, and for one material at a time:
 * - taking a cast piece out of a mold ("cast:&lt;shape&gt;:&lt;metal&gt;") shows, in that metal, every recipe whose main part is that piece;
 * - making an item ("made:&lt;kind&gt;:&lt;metal&gt;") shows the whole family it belongs to in that metal (an iron longsword shows the other iron blades);
 * - fantasy pieces and accessories also need a legendary metal found.
 * The flags are found by {@link GuideProgress}; creative players know everything.
 */
public final class GuideRecipes {
    /** Families of forged items: making one shows the others. */
    public enum Family { TOOLS, BLADES, POLEARMS, HEAVY, ARMOR, MAIL, GEAR, FANTASY, ACCESSORIES }

    private GuideRecipes() {}

    public static Family family(ForgedKind kind) {
        if (kind == ForgedKind.SCEPTER || kind.isFantasy()) return Family.FANTASY;
        if (kind.isMail()) return Family.MAIL;
        return switch (kind.category) {
            case TOOL -> Family.TOOLS;
            case ARMOR -> Family.ARMOR;
            case GEAR -> Family.GEAR;
            default -> switch (kind) {
                case PIKE, HALBERD, GLAIVE, LANCE, SCYTHE, FORGED_TRIDENT -> Family.POLEARMS;
                case FLANGED_MACE, WARHAMMER, WAR_AXE, FLAIL, ANCHOR, THUNDER_HAMMER, THROWING_AXE -> Family.HEAVY;
                default -> Family.BLADES;
            };
        };
    }

    /** The forged kinds of these families, in the order the manual lists them. */
    public static List<ForgedKind> kinds(Family... families) {
        List<ForgedKind> kinds = new ArrayList<>();
        for (Family family : families) {
            for (ForgedKind kind : ForgedKind.values()) if (family(kind) == family) kinds.add(kind);
        }
        return kinds;
    }

    /** The recipes by their result, for each loaded registry (the server's and the client's; a reload makes a new one). */
    private static final Map<HolderLookup.RegistryLookup<AssemblyRecipe>, Map<Item, AssemblyRecipe>> BY_RESULT = new WeakHashMap<>();

    /** The Smithing Bench recipe that makes this item, or null. */
    public static @Nullable AssemblyRecipe recipe(HolderLookup.Provider registries, Item result) {
        var registry = registries.lookup(ModRegistries.ASSEMBLY);
        if (registry.isEmpty()) return null;
        Map<Item, AssemblyRecipe> byResult;
        synchronized (BY_RESULT) {
            byResult = BY_RESULT.computeIfAbsent(registry.get(), lookup -> {
                Map<Item, AssemblyRecipe> map = new HashMap<>();
                lookup.listElements().forEach(holder -> map.putIfAbsent(holder.value().result(), holder.value()));
                return map;
            });
        }
        return byResult.get(result);
    }

    /** The flag "made:&lt;kind&gt;:&lt;metal&gt;", set when the player holds that forged item. */
    public static String made(ForgedKind kind, Metal metal) {
        return "made:" + kind.id + ":" + metal.id();
    }

    /** The flag of a family in one metal ("family:tools:iron"); for accessories, without a metal. */
    public static String family(Family family, @Nullable Metal metal) {
        return "family:" + family.name().toLowerCase(java.util.Locale.ROOT) + (metal == null ? "" : ":" + metal.id());
    }

    /** The flag of a cast piece of this shape in this metal ("cast:katana_blade:iron"). */
    public static String cast(String shape, Metal metal) {
        return "cast:" + shape + ":" + metal.id();
    }

    /** Whether the player knows how to make this forged item in this metal. */
    public static boolean knows(HolderLookup.Provider registries, ForgedKind kind, Metal metal, List<String> discovered, boolean creative) {
        AssemblyRecipe recipe = recipe(registries, ModItems.FORGED.get(kind).get());
        return knows(recipe, kind, metal, discovered, creative);
    }

    private static boolean knows(@Nullable AssemblyRecipe recipe, ForgedKind kind, Metal metal, List<String> discovered, boolean creative) {
        if (creative) return true;
        Family family = family(kind);
        if (family == Family.FANTASY && !discovered.contains("flag:legendary")) return false;
        if (discovered.contains(made(kind, metal)) || discovered.contains(family(family, metal))) return true;
        return recipe != null && discovered.contains(cast(recipe.mainShape().identifier().getPath(), metal));
    }

    /** The metals the player knows this forged item in (all of them in creative), in the order of {@link Metal}. */
    public static List<Metal> knownMetals(HolderLookup.Provider registries, ForgedKind kind, List<String> discovered, boolean creative) {
        AssemblyRecipe recipe = recipe(registries, ModItems.FORGED.get(kind).get());
        List<Metal> metals = new ArrayList<>();
        for (Metal metal : Metal.values()) if (knows(recipe, kind, metal, discovered, creative)) metals.add(metal);
        return metals;
    }

    /** Whether the player knows how to make an accessory: an accessory core cast (or any accessory made), and a legendary metal found. */
    public static boolean knowsAccessories(List<String> discovered, boolean creative) {
        return creative || discovered.contains("flag:legendary")
                && (discovered.stream().anyMatch(d -> d.startsWith("cast:accessory_core")) || discovered.contains(family(Family.ACCESSORIES, null)));
    }

    /** Everything the player knows now ("KIND:metal", and "accessories"), to tell which recipes are new. */
    public static Set<String> known(HolderLookup.Provider registries, List<String> discovered) {
        Set<String> known = new LinkedHashSet<>();
        for (ForgedKind kind : ForgedKind.values()) {
            for (Metal metal : knownMetals(registries, kind, discovered, false)) known.add(kind.name() + ":" + metal.id());
        }
        if (knowsAccessories(discovered, false)) known.add("accessories");
        return known;
    }
}
