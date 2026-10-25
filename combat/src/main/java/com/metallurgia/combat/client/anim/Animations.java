package com.metallurgia.combat.client.anim;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.google.gson.JsonParser;
import com.metallurgia.combat.MetallurgiaCombat;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** Loads animations from the resource packs when first needed (cleared when you join a world, so F3+T edits show up after rejoining). */
public final class Animations {
    private static final Map<Identifier, Optional<Animation>> CACHE = new HashMap<>();

    private Animations() {}

    public static void clear() {
        CACHE.clear();
    }

    public static @Nullable Animation get(Identifier id) {
        return CACHE.computeIfAbsent(id, Animations::load).orElse(null);
    }

    private static Optional<Animation> load(Identifier id) {
        Identifier file = Identifier.fromNamespaceAndPath(id.getNamespace(), "combat_animations/" + id.getPath() + ".json");
        var resource = Minecraft.getInstance().getResourceManager().getResource(file);
        if (resource.isEmpty()) {
            MetallurgiaCombat.LOGGER.warn("Missing combat animation {}", file);
            return Optional.empty();
        }
        try (Reader reader = resource.get().openAsReader()) {
            return Optional.of(new Animation(JsonParser.parseReader(reader).getAsJsonObject()));
        } catch (Exception error) {
            MetallurgiaCombat.LOGGER.warn("Could not read combat animation {}", file, error);
            return Optional.empty();
        }
    }
}
