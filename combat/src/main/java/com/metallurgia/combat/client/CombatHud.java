package com.metallurgia.combat.client;

import com.metallurgia.combat.CombatServer;
import com.metallurgia.combat.MetallurgiaCombat;
import com.metallurgia.combat.api.CombatApi;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * The charge bar under the crosshair: while holding the attack button for a special move (gray, then
 * cyan when it can be let go, pink when charged), and while drawing an item that charges (a bow:
 * fills up to its charged shot).
 */
final class CombatHud {
    private static final int LENGTH = 30;

    private CombatHud() {}

    static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, "combat"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.gui.screen() != null) return;
            int cx = mc.getWindow().getGuiScaledWidth() / 2, cy = mc.getWindow().getGuiScaledHeight() / 2;
            int held = CombatClient.held();
            int now = 0, color = 0;
            if (held > 4) {
                now = Math.min(LENGTH, LENGTH * held / CombatServer.CHARGED);
                color = held >= CombatServer.CHARGED ? 0xFFFF60FF : held >= CombatServer.HOLD ? 0xFF60E0FF : 0xFF808080;
            } else if (mc.player.isUsingItem()) {
                int ticks = CombatApi.chargedUseTicks(mc.player.getUseItem());
                int used = mc.player.getTicksUsingItem();
                if (ticks > 0 && used > 4) {
                    now = Math.min(LENGTH, LENGTH * used / ticks);
                    color = used >= ticks ? 0xFFFF60FF : 0xFF808080;
                }
            }
            if (now <= 0) return;
            graphics.fill(cx - LENGTH / 2, cy + 10, cx + LENGTH / 2, cy + 12, 0x80000000);
            graphics.fill(cx - LENGTH / 2, cy + 10, cx - LENGTH / 2 + now, cy + 12, color);
        });
    }
}
