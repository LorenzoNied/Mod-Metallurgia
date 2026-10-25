package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

/**
 * Which Smithing Bench recipes a player knows, as the Smith's Manual shows them (the others are "???").
 * The recipes appear while the player works, never all at once:
 * - taking a cast piece of a shape out of a mold ("cast:&lt;shape&gt;") shows every recipe whose main part is that piece;
 * - making an item ("made:&lt;kind&gt;") shows the whole family it belongs to (a longsword shows the other blades);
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

    /** The Smithing Bench recipe that makes this item, or null. */
    public static @Nullable AssemblyRecipe recipe(HolderLookup.Provider registries, Item result) {
        var registry = registries.lookup(ModRegistries.ASSEMBLY);
        if (registry.isEmpty()) return null;
        for (var holder : registry.get().listElements().toList()) {
            if (holder.value().result() == result) return holder.value();
        }
        return null;
    }

    /** The flag "made:&lt;kind&gt;" and the flag of its family, set when the player holds a forged item. */
    public static String made(ForgedKind kind) {
        return "made:" + kind.id;
    }

    public static String family(Family family) {
        return "family:" + family.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Whether the player knows how to make this forged item. */
    public static boolean knows(HolderLookup.Provider registries, ForgedKind kind, List<String> discovered, boolean creative) {
        if (creative) return true;
        Family family = family(kind);
        if (family == Family.FANTASY && !discovered.contains("flag:legendary")) return false;
        if (discovered.contains(made(kind)) || discovered.contains(family(family))) return true;
        AssemblyRecipe recipe = recipe(registries, ModItems.FORGED.get(kind).get());
        return recipe != null && discovered.contains("cast:" + recipe.mainShape().identifier().getPath());
    }

    /** Whether the player knows how to make an accessory: an accessory core cast (or any accessory made), and a legendary metal found. */
    public static boolean knowsAccessories(List<String> discovered, boolean creative) {
        return creative || discovered.contains("flag:legendary")
                && (discovered.contains("cast:accessory_core") || discovered.contains(family(Family.ACCESSORIES)));
    }

    /** Everything the player knows now (forged kinds by name, "accessories"), to tell which recipes are new. */
    public static Set<String> known(HolderLookup.Provider registries, List<String> discovered) {
        Set<String> known = new LinkedHashSet<>();
        for (ForgedKind kind : ForgedKind.values()) if (knows(registries, kind, discovered, false)) known.add(kind.name());
        if (knowsAccessories(discovered, false)) known.add("accessories");
        return known;
    }
}
