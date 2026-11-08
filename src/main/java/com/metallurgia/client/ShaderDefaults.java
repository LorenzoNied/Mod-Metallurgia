package com.metallurgia.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import com.metallurgia.Metallurgia;

import net.fabricmc.loader.api.FabricLoader;

/**
 * The mod's armor, weapons and blocks carry LabPBR maps (and the vanilla blocks get theirs from the mod too), but
 * Complementary only reads them with its "RP Support" set to labPBR. On start, a Complementary pack that has no
 * options file yet gets one with labPBR and the reflections on. A pack already set up by the player is left alone.
 */
public final class ShaderDefaults {
    private ShaderDefaults() {}

    static final String OPTIONS = """
            RP_MODE=3
            WORLD_SPACE_REFLECTIONS=1
            WORLD_SPACE_PLAYER_REF=1
            """;

    public static void apply() {
        apply(FabricLoader.getInstance().getGameDir().resolve("shaderpacks"));
    }

    /** Writes the options next to each Complementary pack (zip or folder) that has none. Returns how many were written. */
    public static int apply(Path shaderpacks) {
        if (!Files.isDirectory(shaderpacks)) return 0;
        int written = 0;
        try (Stream<Path> packs = Files.list(shaderpacks)) {
            for (Path pack : packs.toList()) {
                String name = pack.getFileName().toString();
                if (!name.toLowerCase(java.util.Locale.ROOT).startsWith("complementary") || name.endsWith(".txt")) continue;
                Path options = pack.resolveSibling(name + ".txt");
                if (Files.exists(options)) continue;
                Files.writeString(options, OPTIONS);
                written++;
            }
        } catch (IOException e) {
            Metallurgia.LOGGER.warn("Could not set up the shader options in {}", shaderpacks, e);
        }
        return written;
    }
}
