package com.metallurgia.client.render;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonParser;
import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.Accessories;
import com.metallurgia.client.pose.DisplayItemPose;
import com.metallurgia.client.pose.WeaponCarryPose;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.WeaponCarry;
import com.metallurgia.forging.item.ForgedBowItem;
import com.metallurgia.forging.item.ForgedCrossbowItem;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TridentItem;

import org.joml.Matrix4f;

/** Cosmetic carry layer, mounted to the avatar torso so it follows the player's pose. */
public final class WeaponCarryLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final ItemModelResolver resolver;
    private final Map<String, DisplayItemPose.Box> bladeRoots;
    private final ItemStackRenderState model = new ItemStackRenderState();
    private final ItemStackRenderState held = new ItemStackRenderState();

    public WeaponCarryLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
        super(parent);
        resolver = context.getItemModelResolver();
        bladeRoots = readBladeRoots(context.getResourceManager());
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
        var client = Minecraft.getInstance();
        if (state.isInvisible || client.level == null || !(client.level.getEntity(state.id) instanceof Player player)) return;
        var stack = player == client.player ? WeaponCarry.fromInventory(player) : WeaponCarry.observed(player);
        if (stack.isEmpty() || player.isSpectator() || !player.isAlive()) return;

        ForgedKind kind = stack.getItem() instanceof ForgedItem forged ? forged.kind() : null;
        Metal metal = kind == null ? null : stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) metal = Metal.IRON;
        boolean authored = kind != null || stack.getItem() instanceof ForgedBowItem || stack.getItem() instanceof ForgedCrossbowItem;
        boolean vanillaSword = !authored && stack.is(ItemTags.SWORDS);
        boolean vanillaDiagonal = vanillaSword || (!authored && stack.is(ItemTags.AXES));
        boolean shield = kind == ForgedKind.SHIELD || stack.getItem() instanceof ShieldItem;
        boolean upright = kind != null && (kind.category == ForgedKind.Category.WEAPON
                || kind == ForgedKind.AXE || kind == ForgedKind.SCEPTER)
                || stack.is(ItemTags.AXES) || stack.is(ItemTags.SPEARS)
                || stack.getItem() instanceof TridentItem || stack.is(Items.MACE);

        resolver.updateForTopItem(model, stack, ItemDisplayContext.NONE, client.level, null, state.id);
        resolver.updateForTopItem(held, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, client.level, null, state.id);
        var profile = DisplayItemPose.measure(model, held, 0, false);
        if (profile == null) return;

        var alignment = new Matrix4f();
        if (vanillaDiagonal) alignment.rotationZ((float)Math.PI / 4);
        var bounds = vanillaDiagonal ? DisplayItemPose.transform(profile.bounds(), alignment) : profile.bounds();
        int side = state.mainArm == HumanoidArm.LEFT ? -1 : 1;
        boolean hip = WeaponCarryPose.hip(kind, vanillaSword, profile);
        boolean armored = !state.chestEquipment.isEmpty();

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        if (hip) {
            float surface = armored ? .302f : .258f;
            float scale = WeaponCarryPose.handScale(profile);
            var root = kind == null ? null : bladeRoots.get(metal.id() + "/" + kind.id);
            pose.mulPose(WeaponCarryPose.hipPose(bounds, root, kind, side, surface, scale));
        } else {
            boolean cape = !Accessories.worn(player, Accessories.CAPE_SLOT).isEmpty()
                    || state.showCape && state.skin.cape() != null;
            boolean wings = !Accessories.worn(player, Accessories.WINGS_SLOT).isEmpty();
            float rear = armored ? .198f : .139f;
            if (cape || wings) rear = Math.max(rear, .205f);
            var mount = WeaponCarryPose.backPose(bounds, side, upright, shield, rear, WeaponCarryPose.handScale(profile));
            WeaponCarryPose.fitBackContact(mount, alignment, model, rear);
            pose.mulPose(mount);
        }
        pose.mulPose(alignment);
        model.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
    }

    private static Map<String, DisplayItemPose.Box> readBladeRoots(ResourceManager resources) {
        // The first band in the authored blade geometry records where the blade meets the guard.
        try (var reader = new InputStreamReader(resources.open(id("weapon_scabbards.json")), StandardCharsets.UTF_8)) {
            var result = new HashMap<String, DisplayItemPose.Box>();
            for (var entry : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                var bands = entry.getValue().getAsJsonArray();
                if (bands.isEmpty()) continue;
                var b = bands.get(0).getAsJsonArray();
                result.put(entry.getKey(), new DisplayItemPose.Box(b.get(0).getAsFloat(), b.get(1).getAsFloat(),
                        b.get(2).getAsFloat(), b.get(3).getAsFloat(), b.get(4).getAsFloat(), b.get(5).getAsFloat()));
            }
            return Map.copyOf(result);
        } catch (IOException | RuntimeException e) {
            Metallurgia.LOGGER.warn("Could not read weapon blade attachment points", e);
            return Map.of();
        }
    }

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(Metallurgia.MODID,path); }
}
