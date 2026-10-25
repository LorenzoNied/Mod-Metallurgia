package com.metallurgia.combat.client;

import com.metallurgia.combat.CombatServer;
import com.metallurgia.combat.MetallurgiaCombat;
import com.metallurgia.combat.Stance;
import com.metallurgia.combat.api.CombatApi;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Combat HUD while holding a move set weapon: the stance and the dodge bar over the hotbar, the
 * charge bar under the crosshair, the combo counter beside it and big words for parries and
 * perfect dodges.
 */
final class CombatHud {
    private CombatHud() {}

    static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, "combat"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.gui.screen() != null) return;
            int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight(), cx = w / 2, cy = h / 2;
            boolean armed = CombatApi.moveset(mc.player.getMainHandItem()) != null;
            if (armed) {
                // Stance and dodge bar, just above the hotbar on the left.
                Stance stance = CombatClient.stance;
                int color = switch (stance) {
                    case AGGRESSIVE -> 0xFFFF6040;
                    case DEFENSIVE -> 0xFF60A0FF;
                    case BALANCED -> 0xFFE0E0E0;
                };
                Component label = Component.translatable(stance.key());
                int x = cx - 91, y = h - 62;
                graphics.text(mc.font, label, x, y, color, true);
                int bar = 40, filled = CombatClient.dodgeCooldown <= 0 ? bar : bar - bar * CombatClient.dodgeCooldown / CombatClient.dodgeCooldownTotal;
                graphics.fill(x, y + 10, x + bar, y + 12, 0x80000000);
                graphics.fill(x, y + 10, x + filled, y + 12, CombatClient.dodgeCooldown <= 0 ? 0xFF80FF80 : 0xFFA0A0A0);
                // Charge bar under the crosshair while holding the button.
                int held = CombatClient.held();
                if (held > 4) {
                    int full = CombatServer.CHARGED, len = 30, now = Math.min(len, len * held / full);
                    int barColor = held >= CombatServer.CHARGED ? 0xFFFF60FF : held >= CombatServer.HOLD ? 0xFF60E0FF : 0xFF808080;
                    graphics.fill(cx - len / 2, cy + 10, cx + len / 2, cy + 12, 0x80000000);
                    graphics.fill(cx - len / 2, cy + 10, cx - len / 2 + now, cy + 12, barColor);
                }
            }
            // Combo counter.
            if (CombatClient.comboTicks > 0 && CombatClient.comboHits > 1) {
                Component combo = Component.translatable("hud.metallurgia_combat.combo", CombatClient.comboHits);
                int alpha = Math.min(255, CombatClient.comboTicks * 12);
                graphics.text(mc.font, combo, cx + 14, cy - 4, alpha << 24 | 0xFFD040, true);
            }
            // Parry / perfect dodge / stance words.
            if (CombatClient.flashTicks > 0 && !CombatClient.flash.isEmpty()) {
                Component word = Component.translatable(CombatClient.flash);
                int alpha = Math.min(255, CombatClient.flashTicks * 12);
                graphics.text(mc.font, word, cx - mc.font.width(word) / 2, cy - 30, alpha << 24 | 0xFFFFFF, true);
            }
        });
    }
}
