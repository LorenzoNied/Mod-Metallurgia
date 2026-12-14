package com.metallurgia.client.mesh;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.mold.MoldShape;
import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * The cavity of each mold shape as a 16x16 grid (true = hollow, where the metal goes), read from
 * the mold item texture (textures/item/mold/&lt;shape&gt;.png): dark gray pixels are the cavity.
 * So the 3D mold on the ground always matches the drawing, also with resource packs.
 * Read once per shape and kept (a resource pack change needs a restart to update it).
 */
public final class MoldCavities {
    private static final Map<Identifier, boolean[][]> CACHE = new HashMap<>();
    private static final boolean[][] NONE = new boolean[16][16];

    public static boolean[][] get(ResourceKey<MoldShape> shape) {
        return CACHE.computeIfAbsent(shape.identifier(), MoldCavities::load);
    }

    private static boolean[][] load(Identifier shape) {
        Identifier texture = Identifier.fromNamespaceAndPath(shape.getNamespace(), "textures/item/mold/" + shape.getPath() + ".png");
        var resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isEmpty()) return NONE;
        try (InputStream in = resource.get().open(); NativeImage image = NativeImage.read(in)) {
            boolean[][] cavity = new boolean[16][16];
            int sx = image.getWidth() / 16, sy = image.getHeight() / 16;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    int argb = image.getPixel(x * sx, y * sy);
                    int alpha = (argb >>> 24) & 0xFF;
                    int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
                    cavity[y][x] = alpha > 0 && Math.max(r, Math.max(g, b)) < 0x80; // the cavity is drawn dark
                }
            }
            return cavity;
        } catch (Exception e) {
            Metallurgia.LOGGER.warn("Could not read mold texture {}", texture, e);
            return NONE;
        }
    }

    private MoldCavities() {}
}
