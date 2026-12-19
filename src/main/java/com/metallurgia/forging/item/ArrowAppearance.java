package com.metallurgia.forging.item;

import java.util.Set;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Stable visual key from the ammunition itself, independent of the bow metal. */
public final class ArrowAppearance {
    private static final Set<String> AUTHORED = Set.of(
            "tin", "lead", "zinc", "silver", "nickel", "cobalt", "titanium",
            "platinum", "brasanium", "umbralium", "tungsten", "astralium", "chromium", "bismuth",
            "orichalcum", "mithril", "adamantite", "luminium", "ignite", "glacite", "umbrite",
            "solarite", "fulgurite", "abyssite", "resolvite", "couragite", "furorite", "esperite",
            "gold", "copper", "iron", "bronze", "brass", "electrum", "steel",
            "nickel_steel", "tungsten_carbide", "aurorite", "stainless_steel", "damascus_steel", "vaporite", "eclipsite",
            "tempestite", "jade", "ruby", "sapphire", "topaz", "emerald", "amethyst",
            "quartz", "ethereal_crystal", "blood_crystal", "void_crystal", "solar_crystal", "glacial_crystal", "spirit_crystal",
            "astral_crystal", "animic_crystal", "prismatic_crystal", "ascendite", "valorite", "cataclysmite", "infernite");

    public static boolean hasModel(Metal metal) { return metal.isNether() || metal.isEnd() || AUTHORED.contains(metal.id()); }
    public static int materialCode(Metal metal) { return 100 + metal.ordinal(); }
    public static int code(ItemStack ammunition) {
        if (ammunition.isEmpty()) return 0;
        if (ammunition.getItem() instanceof ForgedArrowItem) {
            Metal metal = ammunition.getOrDefault(ModDataComponents.CAST_METAL.get(), Metal.IRON);
            return materialCode(hasModel(metal) ? metal : Metal.IRON);
        }
        if (ammunition.is(Items.TIPPED_ARROW)) return 2;
        if (ammunition.is(Items.SPECTRAL_ARROW)) return 3;
        return 1;
    }
    private ArrowAppearance() {}
}
