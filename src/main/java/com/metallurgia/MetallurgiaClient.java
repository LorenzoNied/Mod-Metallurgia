package com.metallurgia;

import java.util.List;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.Heat;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.client.ShaderDefaults;
import com.metallurgia.client.mesh.WeaponMeshModel;
import com.metallurgia.client.property.ForgedBowAmmo;
import com.metallurgia.client.property.ForgedBowDraw;
import com.metallurgia.client.property.ForgedCrossbowAmmo;
import com.metallurgia.client.property.TongsHeldCrucible;
import com.metallurgia.client.render.CastingMoldRenderer;
import com.metallurgia.client.render.ForgedArmorRenderer;
import com.metallurgia.client.render.ForgingAnvilRenderer;
import com.metallurgia.client.screen.ForgingScreen;
import com.metallurgia.client.screen.GuideScreen;
import com.metallurgia.client.screen.LapidaryScreen;
import com.metallurgia.client.screen.MetalworkingScreen;
import com.metallurgia.client.screen.ShapingTableScreen;
import com.metallurgia.client.screen.SharpeningScreen;
import com.metallurgia.client.screen.WeaponBenchScreen;
import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.forging.Quality;
import com.metallurgia.forging.Sharpening;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.forging.power.Rune;
import com.metallurgia.forging.station.ForgingAnvilBlockEntity;
import com.metallurgia.guide.OpenGuidePayload;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModDataMaps;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModMenus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Client-only entry point ("entrypoints.client" in fabric.mod.json). It is never loaded
 * on a dedicated server, so it is the safe place for rendering, screens and
 * other code that touches client classes (net.minecraft.client.*).
 */
public class MetallurgiaClient implements ClientModInitializer {
    // One grayscale animated texture pair shared by every molten metal; the color comes from the tint.
    private static final Material STILL = new Material(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/molten_metal_still"));
    private static final Material FLOW = new Material(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "block/molten_metal_flow"));

    @Override
    public void onInitializeClient() {
        ShaderDefaults.apply(); // Complementary reads the mod's reflection maps only in labPBR mode
        WeaponMeshModel.register();
        ForgedBowDraw.register();
        ForgedBowAmmo.register();
        ForgedCrossbowAmmo.register();
        TongsHeldCrucible.register();
        registerFluidModels();
        registerScreens();
        registerRenderers();
        ForgedArmorRenderer.register();
        // When the server says "open the manual", open the book screen.
        ClientPlayNetworking.registerGlobalReceiver(OpenGuidePayload.TYPE,
                (payload, context) -> context.client().execute(() -> Minecraft.getInstance().gui.setScreen(new GuideScreen(payload))));
        // The forge fuel table (temperature and burn time of each fuel).
        ClientPlayNetworking.registerGlobalReceiver(ModDataMaps.FuelSync.TYPE,
                (payload, context) -> context.client().execute(() -> ModDataMaps.receiveFuels(payload.fuels())));
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> addHeatTooltip(stack, lines));
    }

    private static void registerRenderers() {
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.CASTING_MOLD.get(), context -> new CastingMoldRenderer());
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.FORGING_ANVIL.get(), ForgingAnvilRenderer::new);
    }

    /** Hot pieces show their current temperature (calculated from the world clock). */
    private static void addHeatTooltip(ItemStack stack, List<Component> lines) {
        var player = Minecraft.getInstance().player;
        Heat heat = stack.get(ModDataComponents.HEAT.get());
        if (heat != null && player != null) {
            int temperature = heat.temperature(player.level().getGameTime());
            lines.add(Component.translatable("tooltip.metallurgia.temperature", temperature).withStyle(ChatFormatting.GOLD));
        }
        // Metal pieces: fresh cast (to the water), rough (to the anvil) or forged (to the bench), and their cracks.
        if (stack.is(ModItems.CAST_PIECE.get()) || stack.is(ModItems.HOT_PIECE.get())) {
            var stage = CastPieces.stage(stack);
            lines.add(Component.translatable("tooltip.metallurgia.stage." + stage.getSerializedName())
                    .withStyle(stage == PieceStage.FORGED ? ChatFormatting.GREEN : ChatFormatting.AQUA));
            int cracks = stack.getOrDefault(ModDataComponents.CRACKS.get(), 0);
            if (cracks > 0) {
                lines.add(Component.translatable("tooltip.metallurgia.cracks", cracks, ForgingAnvilBlockEntity.MAX_CRACKS).withStyle(ChatFormatting.RED));
            }
            int reheats = stack.getOrDefault(ModDataComponents.REHEATS.get(), 0);
            if (reheats > 0) lines.add(Component.translatable("tooltip.metallurgia.reheats", reheats).withStyle(ChatFormatting.GRAY));
        }
        // Forged pieces and items: quality from purity, and whether they were quenched.
        Integer purity = stack.get(ModDataComponents.PURITY.get());
        if (purity != null) {
            lines.add(Component.translatable("tooltip.metallurgia.quality", Quality.of(purity).displayName(), purity));
        }
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.QUENCHED.get()))) {
            lines.add(Component.translatable("tooltip.metallurgia.quenched").withStyle(ChatFormatting.BLUE));
        }
        Integer streak = stack.get(ModDataComponents.BEST_STREAK.get());
        if (streak != null && streak > 0) {
            lines.add(Component.translatable("tooltip.metallurgia.streak", streak, Math.min(15, streak)).withStyle(ChatFormatting.YELLOW));
        }
        if (purity != null && Quality.of(purity) == Quality.MASTERWORK && stack.getItem() instanceof ForgedItem) {
            lines.add(Component.translatable("tooltip.metallurgia.masterwork").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        // Sharpened edge, folds on the way to Damascus steel, and the engraved rune.
        Integer sharp = stack.get(ModDataComponents.SHARPNESS.get());
        if (sharp != null && sharp > 0) {
            lines.add(Component.translatable("tooltip.metallurgia.sharpness", String.format("%.1f", Sharpening.bonus(stack)), sharp).withStyle(ChatFormatting.WHITE));
        } else if (stack.has(ModDataComponents.EDGE.get())) {
            lines.add(Component.translatable("tooltip.metallurgia.edge", stack.get(ModDataComponents.EDGE.get())).withStyle(ChatFormatting.WHITE)); // a loose blade
        }
        Integer folds = stack.get(ModDataComponents.FOLDS.get());
        if (folds != null && folds > 0) {
            lines.add(Component.translatable("tooltip.metallurgia.folds", folds, ForgingAnvilBlockEntity.DAMASCUS_FOLDS).withStyle(ChatFormatting.GRAY));
        }
        Rune rune = stack.get(ModDataComponents.RUNE.get());
        if (rune != null) {
            lines.add(Component.translatable("tooltip.metallurgia.rune", rune.displayName()));
            lines.add(Component.translatable("tooltip.metallurgia.rune." + rune.getSerializedName()).withStyle(ChatFormatting.DARK_GRAY));
        }
        // Hammers: what they do on the anvil.
        if (player != null && SmithHammerItem.isHammer(stack)) {
            var bonus = SmithHammerItem.bonus(stack, player.level().registryAccess());
            lines.add(Component.translatable("tooltip.metallurgia.hammer", Math.round(bonus.zone() * 100),
                    Math.round((1 - bonus.speed()) * 100), bonus.extraPurity()).withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    /** Links each menu type to the screen class that draws it. */
    private static void registerScreens() {
        com.metallurgia.client.ClientRegs.screen(ModMenus.SHAPING_TABLE.get(), ShapingTableScreen::new);
        com.metallurgia.client.ClientRegs.screen(ModMenus.FORGING.get(), ForgingScreen::new);
        com.metallurgia.client.ClientRegs.screen(ModMenus.SMITHING_BENCH.get(), WeaponBenchScreen::new);
        com.metallurgia.client.ClientRegs.screen(ModMenus.SHARPENING.get(), SharpeningScreen::new);
        com.metallurgia.client.ClientRegs.screen(ModMenus.LAPIDARY.get(), LapidaryScreen::new);
        com.metallurgia.client.ClientRegs.screen(ModMenus.METALWORKING.get(), MetalworkingScreen::new);
    }

    /** Tells the renderer which textures and color to use for each molten fluid. */
    private static void registerFluidModels() {
        for (MoltenMetal molten : ModFluids.MOLTEN.values()) {
            int argb = 0xFF000000 | molten.metal.color(); // fully opaque
            FluidRenderingRegistry.register(molten.source.get(),
                    new FluidModel.Unbaked(STILL, FLOW, null, BlockTintSources.constant(argb)));
        }
    }
}

