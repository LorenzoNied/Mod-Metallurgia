package com.metallurgia.datagen;

import java.util.function.BiConsumer;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModSpecimens;

/** Names of the mineral specimens and showcases, and their part of the decor chapter. Portuguese and English. */
public final class ModSpecimenTexts {
    private ModSpecimenTexts() {}

    public static void add(BiConsumer<String, String> out, boolean pt) {
        for (Metal metal : ModSpecimens.MINERALS) {
            String name = pt ? metal.portugueseName() : metal.englishName();
            out.accept("block.metallurgia." + metal.id() + "_specimen", pt ? "Amostra de " + name : name + " Specimen");
            out.accept("block.metallurgia." + metal.id() + "_showcase", pt ? "Mostruário de " + name : name + " Showcase");
        }
        out.accept("guide.metallurgia.decor.specimens", pt
                ? "Cada mineral tem sua Amostra (meio bloco, num pedestal de madeira com plaquinha) e seu Mostruário (dois blocos de altura, num pedestal de pedra). Feitos na Bancada de Metalurgia com o mineral bruto."
                : "Every mineral has its Specimen (half a block, on a wooden plinth with a label) and its Showcase (two blocks high, on a stone pedestal). Made on the Metalworking Table with the raw mineral.");
    }
}
