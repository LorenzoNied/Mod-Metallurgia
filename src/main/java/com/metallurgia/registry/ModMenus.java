package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.crafting.MetalworkingMenu;
import com.metallurgia.forging.station.ForgingMenu;
import com.metallurgia.forging.station.SharpeningMenu;
import com.metallurgia.forging.station.WeaponBenchMenu;
import com.metallurgia.gem.LapidaryMenu;
import com.metallurgia.mold.ShapingTableMenu;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredRegister;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

/** Menu types: the link between a server-side menu and the client screen that draws it. */
public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Metallurgia.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<ShapingTableMenu>> SHAPING_TABLE =
            MENUS.register("shaping_table", () -> new MenuType<>(ShapingTableMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ForgingMenu>> FORGING =
            MENUS.register("forging", () -> new MenuType<>(ForgingMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<WeaponBenchMenu>> SMITHING_BENCH =
            MENUS.register("smithing_bench", () -> new MenuType<>(WeaponBenchMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<SharpeningMenu>> SHARPENING =
            MENUS.register("sharpening", () -> new MenuType<>(SharpeningMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<MetalworkingMenu>> METALWORKING =
            MENUS.register("metalworking", () -> new MenuType<>(MetalworkingMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<LapidaryMenu>> LAPIDARY =
            MENUS.register("lapidary", () -> new MenuType<>(LapidaryMenu::new, FeatureFlags.VANILLA_SET));

    private ModMenus() {}
}
