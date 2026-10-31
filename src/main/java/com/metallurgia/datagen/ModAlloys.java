package com.metallurgia.datagen;

import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.Alloy;
import com.metallurgia.furnace.Alloy.Ingredient;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** The default alloys (data/metallurgia/metallurgia/alloy/*.json), as in the table in CLAUDE.md. */
public final class ModAlloys {
    public static final List<Alloy> ALLOYS = List.of(
            new Alloy(Metal.BRONZE, List.of(new Ingredient(Metal.COPPER, 85, 92), new Ingredient(Metal.TIN, 8, 15))),
            new Alloy(Metal.BRASS, List.of(new Ingredient(Metal.COPPER, 60, 70), new Ingredient(Metal.ZINC, 30, 40))),
            new Alloy(Metal.ELECTRUM, List.of(new Ingredient(Metal.GOLD, 40, 60), new Ingredient(Metal.SILVER, 40, 60))),
            new Alloy(Metal.STEEL, List.of(new Ingredient(Metal.IRON, 97, 99), new Ingredient(Metal.CARBON, 1, 3))),
            new Alloy(Metal.NICKEL_STEEL, List.of(new Ingredient(Metal.STEEL, 85, 95), new Ingredient(Metal.NICKEL, 5, 15))),
            new Alloy(Metal.TUNGSTEN_CARBIDE, List.of(new Ingredient(Metal.TUNGSTEN, 90, 96), new Ingredient(Metal.CARBON, 4, 10))),
            new Alloy(Metal.AURORITE, List.of(new Ingredient(Metal.ASTRALIUM, 70, 80), new Ingredient(Metal.PLATINUM, 20, 30))),
            // Stainless steel: steel with at least 10% chromium; it does not rust (keeps its durability in water).
            new Alloy(Metal.STAINLESS_STEEL, List.of(new Ingredient(Metal.STEEL, 80, 90), new Ingredient(Metal.CHROMIUM, 10, 20))),
            // Legendary alloys: two elements, half and half.
            new Alloy(Metal.VAPORITE, List.of(new Ingredient(Metal.IGNITE, 40, 60), new Ingredient(Metal.GLACITE, 40, 60))),
            new Alloy(Metal.ECLIPSITE, List.of(new Ingredient(Metal.UMBRITE, 40, 60), new Ingredient(Metal.SOLARITE, 40, 60))),
            new Alloy(Metal.TEMPESTITE, List.of(new Ingredient(Metal.FULGURITE, 40, 60), new Ingredient(Metal.ABYSSITE, 40, 60))),
            // Fusions (forging/Fusions): half and half, with their catalyst in the crucible; they give half of what went in.
            new Alloy(Metal.ASTRAL_CRYSTAL, List.of(new Ingredient(Metal.ETHEREAL_CRYSTAL, 40, 60), new Ingredient(Metal.VOID_CRYSTAL, 40, 60))),
            new Alloy(Metal.ANIMIC_CRYSTAL, List.of(new Ingredient(Metal.BLOOD_CRYSTAL, 40, 60), new Ingredient(Metal.SPIRIT_CRYSTAL, 40, 60))),
            new Alloy(Metal.PRISMATIC_CRYSTAL, List.of(new Ingredient(Metal.SOLAR_CRYSTAL, 40, 60), new Ingredient(Metal.GLACIAL_CRYSTAL, 40, 60))),
            new Alloy(Metal.ASCENDITE, List.of(new Ingredient(Metal.RESOLVITE, 40, 60), new Ingredient(Metal.ESPERITE, 40, 60))),
            new Alloy(Metal.VALORITE, List.of(new Ingredient(Metal.COURAGITE, 40, 60), new Ingredient(Metal.FURORITE, 40, 60))),
            new Alloy(Metal.CATACLYSMITE, List.of(new Ingredient(Metal.VAPORITE, 40, 60), new Ingredient(Metal.TEMPESTITE, 40, 60))),
            new Alloy(Metal.INFERNITE, List.of(new Ingredient(Metal.ECLIPSITE, 40, 60), new Ingredient(Metal.IGNITE, 40, 60)))
    );

    public static void bootstrap(BootstrapContext<Alloy> context) {
        for (Alloy alloy : ALLOYS) {
            context.register(ResourceKey.create(ModRegistries.ALLOY,
                    Identifier.fromNamespaceAndPath(Metallurgia.MODID, alloy.result().id())), alloy);
        }
    }

    private ModAlloys() {}
}
