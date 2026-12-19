package com.metallurgia.datagen;

import com.metallurgia.metal.Metal;

/**
 * The weapon, tool and armor models drawn by hand (src/main/resources/assets/metallurgia/models/item/weapons and voxel_v4).
 * A metal whose models are not drawn yet is left out of the model switches, so it shows iron's model in its own color until they are.
 */
final class AuthoredArt {
    private AuthoredArt() {}

    /** Its weapons and tools are drawn (every drawn metal has a bow). */
    static boolean weapons(Metal metal) {
        return exists("models/item/weapons/" + metal.id() + "/bow.json");
    }

    /** Its armor is drawn (every drawn metal has a helmet). */
    static boolean armor(Metal metal) {
        return exists("models/item/voxel_v4/" + metal.id() + "/helmet.json");
    }

    /** This armor piece of the metal is drawn (models/item/voxel_v4/<metal>/<piece>.json). */
    static boolean armor(Metal metal, String piece) {
        return exists("models/item/voxel_v4/" + metal.id() + "/" + piece + ".json");
    }

    /** Its inventory picture of this weapon or tool (tools/render_icons.mjs draws them from the hand models). */
    static boolean icon(Metal metal, String kind) {
        return exists("textures/item/icons/" + metal.id() + "/" + kind + ".png");
    }

    private static boolean exists(String path) {
        return AuthoredArt.class.getResource("/assets/metallurgia/" + path) != null;
    }
}
