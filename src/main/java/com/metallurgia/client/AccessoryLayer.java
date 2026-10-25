package com.metallurgia.client;

import java.util.Set;

import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.Accessories;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModDecor;
import com.metallurgia.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Draws the accessory effects around a player (swords and shields circling, the angel above, the
 * magic circle under the feet...). Items are drawn with their own models; the rest are glowing
 * sprites (textures/entity/accessory) tinted with the color of the player's legendary metal.
 *
 * The layer runs in the player model's space; it first goes back to a space with the origin at the
 * feet and y up (still turned with the body), so "behind" is +z.
 */
public class AccessoryLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final RenderType CIRCLE = sprite("circle"), RING = sprite("ring"), HALO = sprite("halo"), ANGEL = sprite("angel"),
            WING = sprite("wing"), ORB = sprite("orb"), CRYSTAL = sprite("crystal"), BOOK = sprite("grimoire"), SHADOW = sprite("shadow"),
            CROWN = sprite("crown"), WISP = sprite("wisp"), PILLAR = sprite("pillar");

    public AccessoryLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    private static RenderType sprite(String name) {
        return RenderTypes.eyes(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/entity/accessory/" + name + ".png")); // glowing, no shading
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        if (state.isInvisible || Minecraft.getInstance().level == null) return;
        if (!(Minecraft.getInstance().level.getEntity(state.id) instanceof Player player)) return;
        Set<AccessoryEffect> effects = Accessories.active(player);
        Metal metal = Accessories.metal(player);
        if (effects.isEmpty() || metal == null) return;
        int color = 0xFF000000 | brighten(metal.color());
        float t = state.ageInTicks;

        pose.pushPose();
        pose.translate(0, 1.501, 0);
        pose.scale(-1, -1, 1); // back to feet origin, y up
        for (AccessoryEffect effect : effects) {
            pose.pushPose();
            draw(effect, pose, collector, light, state, player, metal, color, t);
            pose.popPose();
        }
        pose.popPose();
    }

    private void draw(AccessoryEffect effect, PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state,
                      Player player, Metal metal, int color, float t) {
        switch (effect) {
            case ORBITING_SWORDS -> {
                ItemStack sword = forged(ForgedKind.LONGSWORD, metal);
                for (int k = 0; k < 3; k++) {
                    float a = t * 4 + k * 120;
                    pose.pushPose();
                    pose.rotateDegrees(Axis.YP, a);
                    pose.translate(1.25, 1.1 + Math.sin((t + k * 20) / 12.0) * 0.08, 0);
                    pose.rotateDegrees(Axis.ZP, -45); // blade points along the orbit
                    pose.scale(0.95F, 0.95F, 0.95F);
                    item(sword, pose, collector, light, player, k);
                    pose.popPose();
                }
            }
            case ORBITING_SHIELDS -> {
                ItemStack shield = forged(ForgedKind.SHIELD, metal);
                for (int k = 0; k < 3; k++) {
                    pose.pushPose();
                    pose.rotateDegrees(Axis.YP, -t * 2.5F + k * 120);
                    pose.translate(0, 1.0, 1.3);
                    pose.scale(0.95F, 0.95F, 0.95F);
                    item(shield, pose, collector, light, player, k);
                    pose.popPose();
                }
            }
            case GUARDIAN_ANGEL -> {
                pose.translate(0, 2.85 + Math.sin(t / 15.0) * 0.06, 0);
                pose.rotateDegrees(Axis.YP, t * 0.8F);
                quad(pose, collector, ANGEL, 1.2F, 1.2F, color);
            }
            case COMETS -> {
                for (int k = 0; k < 2; k++) {
                    pose.pushPose();
                    pose.translate(0, 1.1, 0);
                    pose.rotateDegrees(Axis.XP, k == 0 ? 20 : -25); // tilted orbits
                    for (int trail = 0; trail < 6; trail++) { // the head, then a fading tail
                        pose.pushPose();
                        pose.rotateDegrees(Axis.YP, t * 6 + k * 180 - trail * 9);
                        pose.translate(1.55, 0, 0);
                        float size = 0.48F * (1 - trail * 0.14F);
                        int alpha = (int) (255 * (1 - trail * 0.16F));
                        billboard(pose, collector, ORB, size, (color & 0xFFFFFF) | alpha << 24);
                        pose.popPose();
                    }
                    pose.popPose();
                }
            }
            case MAGIC_CIRCLE -> {
                pose.translate(0, 0.07, 0);
                pose.rotateDegrees(Axis.YP, t * 1.2F);
                pose.rotateDegrees(Axis.XP, 90);
                quad(pose, collector, CIRCLE, 3.2F, 3.2F, color);
            }
            case ELEMENTAL_ORBS -> {
                for (int k = 0; k < 3; k++) {
                    pose.pushPose();
                    pose.rotateDegrees(Axis.YP, t * 3 + k * 120);
                    pose.translate(1.1, 1.35 + Math.sin((t + k * 15) / 8.0) * 0.12, 0);
                    billboard(pose, collector, ORB, 0.4F, color);
                    pose.popPose();
                }
            }
            case WINGS_OF_LIGHT -> {
                float flap = 20 + (float) Math.sin(t / 10.0) * 12;
                for (int side = -1; side <= 1; side += 2) {
                    pose.pushPose();
                    pose.translate(0, 1.3, 0.45);
                    pose.rotateDegrees(Axis.YP, side * flap);
                    pose.translate(side * 0.8, 0.1, 0);
                    if (side < 0) pose.scale(-1, 1, 1); // the left wing is the right one mirrored
                    quad(pose, collector, WING, 1.5F, 1.5F, color);
                    pose.popPose();
                }
            }
            case RUNE_HALO -> {
                pose.translate(0, 2.5, 0);
                pose.rotateDegrees(Axis.YP, t * 2);
                pose.rotateDegrees(Axis.XP, 90);
                quad(pose, collector, HALO, 1.0F, 1.0F, color);
            }
            case GRIMOIRE -> {
                pose.translate(-1.0, 1.5 + Math.sin(t / 14.0) * 0.07, -0.1);
                pose.rotateDegrees(Axis.YP, 30);
                pose.rotateDegrees(Axis.XP, -55);
                quad(pose, collector, BOOK, 0.8F, 0.6F, color);
            }
            case CRYSTALS -> {
                for (int k = 0; k < 4; k++) {
                    pose.pushPose();
                    pose.rotateDegrees(Axis.YP, t * 1.5F + k * 90);
                    pose.translate(1.2, 0.9 + Math.sin((t + k * 25) / 10.0) * 0.4, 0);
                    pose.rotateDegrees(Axis.YP, t * 4);
                    quad(pose, collector, CRYSTAL, 0.35F, 0.55F, color);
                    pose.popPose();
                }
            }
            case SPECTRAL_CHAINS -> {
                ItemStack chain = new ItemStack(ModDecor.ITEMS.get(ModDecor.Kind.CHAIN).get(metal).get());
                for (int k = 0; k < 6; k++) {
                    pose.pushPose();
                    pose.translate(0, 1.0, 0);
                    pose.rotateDegrees(Axis.XP, 15);
                    pose.rotateDegrees(Axis.YP, -t * 3 + k * 60);
                    pose.translate(0, 0, 1.25);
                    pose.rotateDegrees(Axis.ZP, 90);
                    pose.scale(0.8F, 0.8F, 0.8F);
                    item(chain, pose, collector, light, player, k);
                    pose.popPose();
                }
            }
            case SPIRIT_LANTERN -> {
                pose.translate(0.95, 2.1 + Math.sin(t / 12.0) * 0.08, 0.25);
                pose.pushPose();
                pose.scale(0.45F, 0.45F, 0.45F);
                item(new ItemStack(ModDecor.ITEMS.get(ModDecor.Kind.LANTERN).get(metal).get()), pose, collector, LightCoordsUtil.FULL_BRIGHT, player, 0);
                pose.popPose();
                billboard(pose, collector, ORB, 0.5F, (color & 0xFFFFFF) | 0x70 << 24);
            }
            case SHADOW_CLONE -> {
                float lag = (float) Math.sin(t / 20.0) * 0.08F;
                pose.translate(lag, 1.1, 0.85);
                quad(pose, collector, SHADOW, 1.2F, 2.3F, (color & 0xFFFFFF) | 0x60 << 24);
            }
            case FLAME_CROWN -> {
                pose.translate(0, 2.35 + (state.isCrouching ? -0.25 : 0), 0);
                for (int k = 0; k < 4; k++) { // four faces around the head
                    pose.pushPose();
                    pose.rotateDegrees(Axis.YP, k * 90);
                    pose.translate(0, 0, -0.35);
                    quad(pose, collector, CROWN, 0.7F, 0.5F, color);
                    pose.popPose();
                }
            }
            case FAMILIAR -> {
                pose.rotateDegrees(Axis.YP, (float) Math.sin(t / 40.0) * 50);
                pose.translate(-1.0, 2.0 + Math.sin(t / 9.0) * 0.1, 0.35);
                billboard(pose, collector, WISP, 0.55F, color);
            }
            case PLANETARY_RINGS -> {
                for (int k = 0; k < 2; k++) {
                    pose.pushPose();
                    pose.translate(0, 1.0, 0);
                    pose.rotateDegrees(Axis.ZP, k == 0 ? 25 : -25);
                    pose.rotateDegrees(Axis.YP, t * (k == 0 ? 2 : -2.5F));
                    pose.rotateDegrees(Axis.XP, 90);
                    quad(pose, collector, RING, 2.8F, 2.8F, color);
                    pose.popPose();
                }
            }
            case LIGHT_PILLAR -> {
                if (state.walkAnimationSpeed > 0.05F) return; // only while standing still
                for (int k = 0; k < 2; k++) {
                    pose.pushPose();
                    pose.rotateDegrees(Axis.YP, k * 90 + t);
                    pose.translate(0, 2.0, 0);
                    quad(pose, collector, PILLAR, 1.0F, 4.0F, (color & 0xFFFFFF) | 0xA0 << 24);
                    pose.popPose();
                }
            }
            case GRAVITY_STONES -> {
                ItemStack[] stones = {new ItemStack(Items.COBBLED_DEEPSLATE), new ItemStack(Items.OBSIDIAN), new ItemStack(Items.BLACKSTONE)};
                for (int k = 0; k < 5; k++) {
                    pose.pushPose();
                    pose.rotateDegrees(Axis.YP, t * 1.2F + k * 72);
                    pose.translate(1.25 + (k % 2) * 0.2, 0.5 + k * 0.3 + Math.sin((t + k * 30) / 16.0) * 0.1, 0);
                    pose.rotateDegrees(Axis.XP, t * 3 + k * 40);
                    pose.rotateDegrees(Axis.ZP, t * 2);
                    pose.scale(0.4F, 0.4F, 0.4F);
                    item(stones[k % stones.length], pose, collector, light, player, k);
                    pose.popPose();
                }
            }
            case ELEMENTAL_STEPS, FALLING_FEATHERS -> {
                // particles only (AccessoryParticles)
            }
        }
    }

    private static ItemStack forged(ForgedKind kind, Metal metal) {
        ItemStack stack = new ItemStack(ModItems.FORGED.get(kind).get());
        stack.set(ModDataComponents.CAST_METAL.get(), metal);
        return stack;
    }

    private static void item(ItemStack stack, PoseStack pose, SubmitNodeCollector collector, int light, Player player, int seed) {
        ItemStackRenderState render = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(render, stack, ItemDisplayContext.FIXED, player.level(), null, seed);
        render.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
    }

    /** A glowing sprite facing the camera (for round things: orbs, comets, the familiar). */
    private static void billboard(PoseStack pose, SubmitNodeCollector collector, RenderType type, float size, int color) {
        pose.pushPose();
        pose.last().pose().setRotationXYZ(0, 0, 0); // drop the turn, keep the position...
        pose.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation()); // ...and face the camera
        quad(pose, collector, type, size, size, color);
        pose.popPose();
    }

    /** A glowing, two-sided sprite of this size, centered on the pose, in its XY plane. */
    private static void quad(PoseStack pose, SubmitNodeCollector collector, RenderType type, float width, float height, int color) {
        float w = width / 2, h = height / 2;
        collector.submitCustomGeometry(pose, type, (p, buffer) -> {
            vertex(buffer, p, -w, -h, 0, 1, color);
            vertex(buffer, p, w, -h, 1, 1, color);
            vertex(buffer, p, w, h, 1, 0, color);
            vertex(buffer, p, -w, h, 0, 0, color);
            vertex(buffer, p, -w, h, 0, 0, color); // back side
            vertex(buffer, p, w, h, 1, 0, color);
            vertex(buffer, p, w, -h, 1, 1, color);
            vertex(buffer, p, -w, -h, 0, 1, color);
        });
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, int color) {
        buffer.addVertex(pose, x, y, 0).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 0, 1);
    }

    /** Effects glow in a bright, vivid version of the metal color (same hue, full brightness). */
    private static int brighten(int rgb) {
        float[] hsb = java.awt.Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
        return java.awt.Color.HSBtoRGB(hsb[0], Math.min(hsb[1], 0.7F), 1.0F) & 0xFFFFFF;
    }
}
