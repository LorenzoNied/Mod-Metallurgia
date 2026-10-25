package com.metallurgia.client;

import com.metallurgia.skill.WeaponSkills;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.particles.ParticleTypes;

/**
 * The skill key (R by default, changeable in Controls): a tap uses the weapon's skill, holding it a
 * second or more and letting go uses the charged version. While held, sparks gather around you.
 */
public final class SkillKeys {
    public static final KeyMapping SKILL = new KeyMapping("key.metallurgia.skill", 82, KeyMapping.Category.GAMEPLAY); // 82 = R
    private static int held;

    private SkillKeys() {}

    public static void register() {
        KeyMappingHelper.registerKeyMapping(SKILL);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            if (SKILL.isDown()) {
                held++;
                if (held >= WeaponSkills.CHARGED && held % 3 == 0) {
                    var p = client.player;
                    client.level.addParticle(ParticleTypes.ENCHANTED_HIT, p.getX() + (p.getRandom().nextDouble() - 0.5), p.getY() + p.getRandom().nextDouble() * 2,
                            p.getZ() + (p.getRandom().nextDouble() - 0.5), 0, 0.05, 0);
                }
            } else if (held > 0) {
                ClientPlayNetworking.send(new WeaponSkills.UseSkillPayload(held));
                held = 0;
            }
            while (SKILL.consumeClick()) {
                // presses are read with isDown above
            }
        });
    }
}
