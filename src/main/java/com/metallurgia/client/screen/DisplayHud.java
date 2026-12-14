package com.metallurgia.client.screen;

import com.metallurgia.Metallurgia;
import com.metallurgia.display.DisplayBlock;
import com.metallurgia.display.DisplayBlockEntity;
import com.metallurgia.forging.Quality;
import com.metallurgia.registry.ModDataComponents;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Looking at an item on a display block shows its name (and quality, for forged pieces) under the crosshair. */
public final class DisplayHud {
    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "display_label"),
                (graphics, delta) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.level == null || mc.gui.screen() != null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
                    var state = mc.level.getBlockState(hit.getBlockPos());
                    if (!(state.getBlock() instanceof DisplayBlock block) || !(mc.level.getBlockEntity(hit.getBlockPos()) instanceof DisplayBlockEntity display)) return;
                    ItemStack item = display.item(block.slotAt(state, hit.getBlockPos(), hit.getLocation()));
                    if (item.isEmpty()) return;
                    int x = mc.getWindow().getGuiScaledWidth() / 2, y = mc.getWindow().getGuiScaledHeight() / 2 + 12;
                    Component name = item.getHoverName();
                    graphics.text(mc.font, name, x - mc.font.width(name) / 2, y, 0xFFFFFFFF, true);
                    Integer purity = item.get(ModDataComponents.PURITY.get());
                    if (purity != null) {
                        Component quality = Quality.of(purity).displayName();
                        graphics.text(mc.font, quality, x - mc.font.width(quality) / 2, y + 10, 0xFFFFFFFF, true);
                    }
                });
    }

    private DisplayHud() {}
}
