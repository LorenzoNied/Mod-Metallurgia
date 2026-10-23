package com.metallurgia.registry;

import com.metallurgia.crafting.MetalworkingMenu;
import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgingMenu;
import com.metallurgia.forging.SmithingBenchMenu;
import com.metallurgia.furnace.FurnaceMenu;
import com.metallurgia.mold.ShapingTableMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Menu types: the link between a server-side menu and the client screen that draws it. */
public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Metallurgia.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<ShapingTableMenu>> SHAPING_TABLE =
            MENUS.register("shaping_table", () -> new MenuType<>(ShapingTableMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FurnaceMenu>> FURNACE =
            MENUS.register("furnace", () -> new MenuType<>(FurnaceMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ForgingMenu>> FORGING =
            MENUS.register("forging", () -> new MenuType<>(ForgingMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<SmithingBenchMenu>> SMITHING_BENCH =
            MENUS.register("smithing_bench", () -> new MenuType<>(SmithingBenchMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<MetalworkingMenu>> METALWORKING =
            MENUS.register("metalworking", () -> new MenuType<>(MetalworkingMenu::new, FeatureFlags.VANILLA_SET));

    private ModMenus() {}
}
