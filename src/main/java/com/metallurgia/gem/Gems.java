package com.metallurgia.gem;

import java.util.List;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * Gems and crystals ({@link Metal#isGem()}): they never melt. On the Lapidary Table a rough gem is cut
 * into the same pieces a mold makes (plates, blades, guards...), which are assembled on the Smithing
 * Bench like metal pieces. Each gem gives its armor and weapons a power (see {@link GemPowers}).
 */
public final class Gems {
    /** The pieces a gem can be cut into (mold shape ids), in the order the table cycles through them. */
    public static final List<String> CUTS = List.of("plate", "guard",
            "longsword_blade", "katana_blade", "rapier_blade", "greatsword_blade", "double_blade", "dagger_blade", "stiletto_blade", "cleaver_blade",
            "pickaxe_head", "axe_head", "shovel_head", "hoe_head", "scythe_blade",
            "war_axe_head", "warhammer_head", "hammer_head", "flanged_mace_head",
            "spear_head", "halberd_head", "glaive_blade", "trident_head", "lance_head",
            "arrowhead");

    /** From this smith level every cut piece comes out with full purity; below it the level sets a floor (10 per level). */
    public static final int MASTER_LEVEL = 10;

    /** The purity of a cut piece: what the strikes gave, never below 10 per smith level (100 from level 10). */
    public static int cutPurity(int strikes, int smithLevel) {
        return smithLevel >= MASTER_LEVEL ? 100 : Math.max(strikes, Math.min(100, smithLevel * 10));
    }

    private Gems() {}

    /** The rough gem item of a gem (vanilla emerald, amethyst shard and quartz for those three). */
    public static Item rough(Metal gem) {
        return switch (gem) {
            case EMERALD -> Items.EMERALD;
            case AMETHYST -> Items.AMETHYST_SHARD;
            case QUARTZ -> Items.QUARTZ;
            default -> ModItems.GEMS.get(gem).get();
        };
    }

    /** Which gem this rough stone is, or null. */
    public static @Nullable Metal of(ItemStack stack) {
        for (Metal gem : Metal.gems()) if (stack.is(rough(gem))) return gem;
        return null;
    }

    /** How many rough gems a cut takes: one per 90 mB of the mold shape (a plate = 2, a long sword blade = 3). */
    public static int cost(net.minecraft.core.HolderLookup.Provider registries, String cut) {
        var shape = registries.lookupOrThrow(ModRegistries.MOLD_SHAPE).get(ModRegistries.shapeKey(cut));
        int amount = shape.map(h -> h.value().amount()).orElse(90);
        return Math.max(1, (amount + 89) / 90);
    }
}
