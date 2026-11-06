package com.metallurgia.client;

import com.metallurgia.forging.ForgedKind;
import com.metallurgia.guide.GuideProgress;
import com.metallurgia.registry.ModItems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/** The toasts of the Smith's Manual: a new material page, a new recipe, a new step (chapter). They queue up. */
public final class GuideToasts {
    private GuideToasts() {}

    public static void show(Minecraft client, GuideProgress.ToastPayload payload) {
        Component text = switch (payload.kind()) {
            case "material" -> Component.translatable("guide.metallurgia.toast.material", Component.translatable("metal.metallurgia." + payload.id()));
            case "recipe" -> Component.translatable("guide.metallurgia.toast.recipe", recipeName(payload.id()));
            case "recipes" -> Component.translatable("guide.metallurgia.toast.recipes", payload.id().substring(0, payload.id().indexOf(':')),
                    Component.translatable("metal.metallurgia." + payload.id().substring(payload.id().indexOf(':') + 1)));
            default -> Component.translatable("guide.metallurgia.toast.chapter", Component.translatable("guide.metallurgia." + payload.id() + ".title"));
        };
        SystemToast.add(client.gui.toastManager(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.translatable("guide.metallurgia.toast.title"), text);
    }

    /** "Longsword (Iron)" for "LONGSWORD:iron"; "Accessories" for "accessories". */
    private static Component recipeName(String id) {
        if (id.equals("accessories")) return Component.translatable("guide.metallurgia.accessories.title");
        int colon = id.indexOf(':');
        try {
            Component item = Component.translatable(ModItems.FORGED.get(ForgedKind.valueOf(colon < 0 ? id : id.substring(0, colon))).get().getDescriptionId());
            return colon < 0 ? item : Component.translatable("guide.metallurgia.toast.recipe_metal", item, Component.translatable("metal.metallurgia." + id.substring(colon + 1)));
        } catch (IllegalArgumentException unknown) {
            return Component.literal(id);
        }
    }
}
