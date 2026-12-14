package com.metallurgia.client;

import java.awt.Color;

import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.client.render.ForgedArmorRenderer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/** How the looks (hair, cape and wings) are drawn on a player or an armor stand: their armor_adornments mesh, dyed. */
public final class AccessoryVisuals {
    private final ForgedArmorRenderer.Adornments adornments = new ForgedArmorRenderer.Adornments();

    public void draw(AccessoryEffect effect, PoseStack pose, SubmitNodeCollector collector, int light, HumanoidRenderState state, int dyeColor) {
        adornments.draw(effect.id, pose, collector, state, light, dyeColor);
    }

    /** A metal's color, bright and a little less saturated (for glows and particles). */
    public static int brighten(int rgb) {
        float[] hsb = Color.RGBtoHSB((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, null);
        return Color.HSBtoRGB(hsb[0], Math.min(hsb[1], .7F), 1) & 0xFFFFFF;
    }
}
