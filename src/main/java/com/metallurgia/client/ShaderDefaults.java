package com.metallurgia.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import com.metallurgia.Metallurgia;

import net.fabricmc.loader.api.FabricLoader;

/**
 * The mod's armor, weapons and blocks carry LabPBR maps (the vanilla blocks get theirs from the mod too), but
 * Complementary only reads them with its "RP Support" set to labPBR. So a Complementary pack gets labPBR, at start
 * and right before Iris loads it (see IrisPackLoadMixin): install the mod and the shader and it works. Only options the player never set are added; a choice already in the options file is kept.
 */
public final class ShaderDefaults {
    private ShaderDefaults() {}

    /** Only labPBR: its world-space reflections would need "Advanced Color Tracing" (heavy), or the pack shows an error. */
    static final List<String> OPTIONS = List.of("RP_MODE=3");

    public static Path shaderpacks() {
        return FabricLoader.getInstance().getGameDir().resolve("shaderpacks");
    }

    /** At start: every Complementary pack in the folder. */
    public static void apply() {
        apply(shaderpacks());
    }

    /** Sets up every Complementary pack (zip or folder) in the folder. Returns how many options files changed. */
    public static int apply(Path shaderpacks) {
        if (!Files.isDirectory(shaderpacks)) return 0;
        int changed = 0;
        try (Stream<Path> packs = Files.list(shaderpacks)) {
            for (Path pack : packs.toList()) {
                if (prepare(shaderpacks, pack.getFileName().toString())) changed++;
            }
        } catch (IOException e) {
            Metallurgia.LOGGER.warn("Could not set up the shader options in {}", shaderpacks, e);
        }
        return changed;
    }

    /** Right before Iris loads this pack. */
    public static void prepare(String pack) {
        prepare(shaderpacks(), pack);
    }

    /** Adds the missing options to this pack's options file (made if there is none). True if it changed. */
    public static boolean prepare(Path shaderpacks, String pack) {
        if (pack == null || !pack.toLowerCase(Locale.ROOT).startsWith("complementary") || pack.endsWith(".txt")) return false;
        Path options = shaderpacks.resolve(pack + ".txt");
        try {
            List<String> lines = Files.exists(options) ? new ArrayList<>(Files.readAllLines(options)) : new ArrayList<>();
            boolean changed = false;
            for (String option : OPTIONS) {
                String key = option.substring(0, option.indexOf('=') + 1);
                if (lines.stream().noneMatch(line -> line.strip().startsWith(key))) {
                    lines.add(option);
                    changed = true;
                }
            }
            if (changed) Files.write(options, lines);
            return changed;
        } catch (IOException e) {
            Metallurgia.LOGGER.warn("Could not set up the shader options of {}", pack, e);
            return false;
        }
    }
}
