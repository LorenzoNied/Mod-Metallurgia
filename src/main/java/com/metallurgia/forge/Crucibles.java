package com.metallurgia.forge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.furnace.Alloy;
import com.metallurgia.furnace.MeltingRecipe;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;

import org.jspecify.annotations.Nullable;

/**
 * Everything a crucible does. A crucible is an item ({@link CrucibleItem}) whose contents travel
 * with it ({@link CrucibleContents}); whatever holds it (a hearth, the heating slab, the grill, the
 * ground, a pair of tongs) calls {@link #tick} with the heat it gives.
 * - It takes raw ore, crushed ore and ingots (and coal or charcoal, the carbon for steel; cast pieces and forged items
 *   to recycle them), never blocks, up to its capacity.
 * - Its temperature follows the heat of the forge; out of the forge it cools down.
 * - Pieces above their melting point melt one after the other into the liquid; metals in the right
 *   proportion turn into their alloy.
 * - Above its limit (ceramic 1800 °C, refractory 5000 °C; netherite: none) it cracks every few seconds; after 3
 *   cracks it bursts: the crucible is lost and the metal sets things on fire.
 * - Water cools it at once, but a hot ceramic crucible may crack.
 */
public final class Crucibles {
    public static final int CERAMIC_LIMIT = 1800, MAX_CRACKS = 3;
    /** Soot: one more every 10 seconds in a fire of at least 500 °C, up to this (about 17 minutes of work). */
    public static final int MAX_SOOT = 100, SOOT_HEAT = 500, SOOT_TICKS = 200;
    /** Above this a crucible (or a piece) burns bare hands. */
    public static final int HOT = 100;

    private static final RecipeManager.CachedCheck<SingleRecipeInput, MeltingRecipe> MELTING = RecipeManager.createCheck(ModRecipes.MELTING.get());

    private Crucibles() {}

    /** How sooty this crucible is, 0-100. */
    public static int soot(ItemStack crucible) {
        return crucible.getOrDefault(ModDataComponents.CRUCIBLE_SOOT.get(), 0);
    }

    public static boolean isCrucible(ItemStack stack) {
        return stack.getItem() instanceof CrucibleItem;
    }

    public static CrucibleSize size(ItemStack crucible) {
        return crucible.getItem() instanceof CrucibleItem item ? item.size() : CrucibleSize.SMALL;
    }

    public static boolean refractory(ItemStack crucible) {
        return crucible.getItem() instanceof CrucibleItem item && item.refractory();
    }

    /** The netherite crucible: no heat cracks it. */
    public static boolean netherite(ItemStack crucible) {
        return crucible.getItem() instanceof CrucibleItem item && item.netherite();
    }

    /** Above this temperature the crucible cracks (the netherite one never does). */
    public static int limit(ItemStack crucible) {
        return netherite(crucible) ? Integer.MAX_VALUE : refractory(crucible) ? FurnaceConfig.REFRACTORY_LIMIT.get() : CERAMIC_LIMIT;
    }

    public static CrucibleContents contents(ItemStack crucible) {
        CrucibleContents contents = crucible.get(ModDataComponents.CRUCIBLE.get());
        return contents == null ? CrucibleContents.empty(FurnaceConfig.AMBIENT_TEMPERATURE.get()) : contents;
    }

    /** Temperature now: the last one, minus what it cooled since (nothing heats it while nobody ticks it). */
    public static int temperature(ItemStack crucible, long now) {
        CrucibleContents c = contents(crucible);
        int ambient = FurnaceConfig.AMBIENT_TEMPERATURE.get();
        if (c.temperature() <= ambient || now <= c.time()) return Math.max(ambient, c.temperature());
        double cooled = (now - c.time()) * FurnaceConfig.CRUCIBLE_COOLING_RATE.get() / 20.0;
        return (int) Math.max(ambient, c.temperature() - cooled);
    }

    public static boolean isHot(ItemStack crucible, long now) {
        return temperature(crucible, now) >= HOT;
    }

    public static int meltingPoint(HolderLookup.Provider registries, Metal metal) {
        return registries.lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal)).map(h -> h.value().meltingPoint()).orElse(1000);
    }

    // ---- putting things in ----

    /** What a piece melts into. */
    public record Melt(Metal metal, int amount) {}

    /** The Nether metals only melt in a crucible that is in the Nether, the End metals only in the End; the others melt anywhere. */
    public static boolean meltsHere(Level level, Metal metal) {
        if (metal.isNether()) return ForgeHeat.nether(level);
        if (metal.isEnd()) return ForgeHeat.end(level);
        return true;
    }

    /**
     * What an item gives in a crucible, or null if it cannot go in: raw ore, crushed ore, ingots, coal
     * dust, cast pieces and forged items (recycling). Blocks never go in.
     */
    public static @Nullable Melt meltOf(ItemStack stack, ServerLevel level) {
        if (stack.isEmpty() || stack.getItem() instanceof BlockItem || isCrucible(stack)) return null;
        Melt component = componentMelting(stack, level.registryAccess());
        if (component != null) return component;
        var mix = Fusions.mixOf(stack); // a fusion mix: both materials, melting at the fusion's heat
        if (mix != null) return new Melt(mix.result(), Fusions.MIX_SHARE * 2);
        Metal crystal = Fusions.crystalOf(stack);
        if (crystal != null) return new Melt(crystal, 90); // the six crystals: only for a fusion
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        boolean allowed = path.startsWith("raw_") || path.startsWith("crushed_") || path.endsWith("_ingot") || stack.is(Items.COAL) || stack.is(Items.CHARCOAL)
                || stack.isDamageableItem(); // vanilla tools and armor: recycling
        if (!allowed) return null;
        Optional<RecipeHolder<MeltingRecipe>> recipe = MELTING.getRecipeFor(new SingleRecipeInput(stack), level);
        if (recipe.isEmpty() || recipe.get().value().metal() == null) return null;
        return new Melt(recipe.get().value().metal(), recipe.get().value().amount());
    }

    /** Cast pieces give back their whole shape, forged items a share of the metal used (recycleRatio). */
    public static @Nullable Melt componentMelting(ItemStack stack, HolderLookup.Provider registries) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null || metal.isGem()) return null;
        var shapes = registries.lookupOrThrow(ModRegistries.MOLD_SHAPE);
        if (stack.is(ModItems.HOT_PIECE.get()) || stack.is(ModItems.CAST_PIECE.get())) {
            var shape = stack.get(ModDataComponents.MOLD_SHAPE.get());
            return shape == null ? null : shapes.get(shape).map(h -> new Melt(metal, h.value().amountPerPiece())).orElse(null);
        }
        if (stack.getItem() instanceof ForgedItem) {
            for (var holder : registries.lookupOrThrow(ModRegistries.ASSEMBLY).listElements().toList()) {
                AssemblyRecipe recipe = holder.value();
                if (recipe.result() != stack.getItem()) continue;
                int used = shapes.get(recipe.mainShape()).map(h -> h.value().amountPerPiece()).orElse(0) * recipe.mainCount() / recipe.count();
                return new Melt(metal, (int) (used * FurnaceConfig.RECYCLE_RATIO.get()));
            }
        }
        return null;
    }

    public enum Insert { OK, NOT_MELTABLE, FULL }

    /** Puts one piece of the stack in (the stack shrinks). */
    public static Insert insert(ServerLevel level, ItemStack crucible, ItemStack material) {
        if (Fusions.isCatalyst(material)) { // a fusion catalyst lies in the crucible, it does not melt
            Map<String, Integer> catalysts = new HashMap<>(crucible.getOrDefault(ModDataComponents.CRUCIBLE_CATALYSTS.get(), Map.of()));
            catalysts.merge(BuiltInRegistries.ITEM.getKey(material.getItem()).toString(), 1, Integer::sum);
            crucible.set(ModDataComponents.CRUCIBLE_CATALYSTS.get(), catalysts);
            material.shrink(1);
            return Insert.OK;
        }
        Melt melt = meltOf(material, level);
        if (melt == null) return Insert.NOT_MELTABLE;
        CrucibleContents c = contents(crucible);
        if (c.total() + melt.amount() > size(crucible).capacity) return Insert.FULL;
        String path = BuiltInRegistries.ITEM.getKey(material.getItem()).getPath();
        List<CrucibleContents.Solid> solids = new ArrayList<>(c.solids());
        solids.add(new CrucibleContents.Solid(material.copyWithCount(1), melt.metal(), melt.amount(), path.startsWith("raw_")));
        int temperature = temperature(crucible, level.getGameTime());
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(solids, c.liquid(), temperature, level.getGameTime(), c.cracks(), c.progress(), c.crackTimer(), c.slag()));
        material.shrink(1);
        return Insert.OK;
    }

    /** Takes the last piece back out (only before it melts). */
    public static ItemStack takeLast(ServerLevel level, ItemStack crucible) {
        CrucibleContents c = contents(crucible);
        if (c.solids().isEmpty()) return ItemStack.EMPTY;
        List<CrucibleContents.Solid> solids = new ArrayList<>(c.solids());
        ItemStack taken = solids.remove(solids.size() - 1).stack().copy();
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(solids, c.liquid(), temperature(crucible, level.getGameTime()), level.getGameTime(),
                c.cracks(), 0, c.crackTimer(), c.slag()));
        return taken;
    }

    // ---- heat ----

    /**
     * One tick in a holder that gives {@code heat} °C (the ambient temperature when out of the forge).
     * Returns true if the crucible burst (the holder must then remove it).
     */
    public static boolean tick(ServerLevel level, BlockPos pos, ItemStack crucible, float heat) {
        return tick(level, pos, crucible, heat, 1);
    }

    /** The same in a forge that heats the crucible and melts {@code speed} times faster (a netherite forge). */
    public static boolean tick(ServerLevel level, BlockPos pos, ItemStack crucible, float heat, int speed) {
        return tick(level, pos, crucible, heat, speed, false);
    }

    /** A crucible set down on the ground: it loses heat fast while very hot, and with no fire under it what is solid stays solid. */
    public static boolean tickOnGround(ServerLevel level, BlockPos pos, ItemStack crucible) {
        return tick(level, pos, crucible, ForgeHeat.ambient(level), 1, true);
    }

    private static boolean tick(ServerLevel level, BlockPos pos, ItemStack crucible, float heat, int speed, boolean onGround) {
        long now = level.getGameTime();
        CrucibleContents c = contents(crucible);
        // Held by something that ticks it nothing cooled it since the last tick; after a gap it cooled on its own.
        float temperature = now - c.time() <= 1 ? c.temperature() : temperature(crucible, now);
        double rate = (heat > temperature ? FurnaceConfig.CRUCIBLE_HEATING_RATE.get() * size(crucible).heating * speed
                : onGround ? Math.max(1.0, (temperature - heat) * FurnaceConfig.CRUCIBLE_GROUND_COOLING.get()) : FurnaceConfig.CRUCIBLE_COOLING_RATE.get()) / 20.0;
        // Kept in whole degrees: whole steps that add up to the exact rate (1.5 a tick = 1, 2, 1, 2...).
        int step = (int) (Math.floor(rate * (now + 1)) - Math.floor(rate * now));
        temperature += Math.max(-step, Math.min(step, heat - temperature));
        // The fire blackens it, little by little.
        if (heat >= SOOT_HEAT && now % SOOT_TICKS == 0) {
            int soot = soot(crucible);
            if (soot < MAX_SOOT) crucible.set(ModDataComponents.CRUCIBLE_SOOT.get(), soot + 1);
        }

        List<CrucibleContents.Solid> solids = new ArrayList<>(c.solids());
        Map<Metal, Integer> liquid = new LinkedHashMap<>();
        c.liquid().forEach(l -> liquid.merge(l.metal(), l.amount(), Integer::sum));
        int progress = c.progress(), crackTimer = c.crackTimer(), cracks = c.cracks(), slag = c.slag();

        // Melting, in a fire only: the first piece that is hot enough, one at a time.
        int meltable = -1;
        for (int i = 0; !onGround && i < solids.size(); i++) {
            if (temperature >= meltingPoint(level.registryAccess(), solids.get(i).metal()) && meltsHere(level, solids.get(i).metal())) {
                meltable = i;
                break;
            }
        }
        if (meltable < 0) {
            progress = 0;
        } else {
            CrucibleContents.Solid solid = solids.get(meltable);
            float above = temperature - meltingPoint(level.registryAccess(), solid.metal());
            progress += speed;
            if (progress >= meltTicks(solid.amount(), above)) {
                progress = 0;
                solids.remove(meltable);
                var mix = Fusions.mixOf(solid.stack());
                if (mix != null) { // a fusion mix turns into its two materials, half and half; mixAlloys makes the fusion
                    liquid.merge(mix.a(), solid.amount() / 2, Integer::sum);
                    liquid.merge(mix.b(), solid.amount() - solid.amount() / 2, Integer::sum);
                } else {
                    liquid.merge(solid.metal(), solid.amount(), Integer::sum);
                }
                if (solid.raw() && ++slag >= 4) { // raw ore is dirty: its slag rises out of the crucible
                    slag -= 4;
                    Block.popResource(level, pos.above(), ModItems.SLAG.toStack());
                }
                level.playSound(null, pos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.6F, 0.8F + level.getRandom().nextFloat() * 0.3F);
                level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 2, 0.1, 0.05, 0.1, 0);
                if (solids.isEmpty()) { // all melted: it bubbles
                    level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 1.0F, 0.6F);
                    level.playSound(null, pos, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 0.8F, 1.0F);
                }
            }
        }
        if (solids.isEmpty()) mixAlloys(level, pos, crucible, liquid, temperature); // the alloy forms once everything has melted

        // Molten metal bubbles now and then.
        if (!liquid.isEmpty() && level.getRandom().nextInt(30) == 0 && temperature >= meltingPoint(level.registryAccess(), liquid.keySet().iterator().next())) {
            level.sendParticles(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 3, 0.12, 0.02, 0.12, 0.01);
            level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.4F, 0.7F);
        }

        // Too hot for the crucible: it cracks, then bursts.
        if (temperature > limit(crucible)) {
            if (++crackTimer >= FurnaceConfig.CRACK_INTERVAL.get() * 20) {
                crackTimer = 0;
                cracks++;
                level.playSound(null, pos, SoundEvents.DECORATED_POT.hitSound().get().value(), SoundSource.BLOCKS, 1.0F, 0.6F);
                level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 6, 0.2, 0.1, 0.2, 0.02);
                if (cracks > MAX_CRACKS) {
                    burst(level, pos, liquid);
                    return true;
                }
            }
        } else {
            crackTimer = 0;
        }

        List<CrucibleContents.Liquid> liquidList = new ArrayList<>();
        liquid.forEach((metal, amount) -> liquidList.add(new CrucibleContents.Liquid(metal, amount)));
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(solids, liquidList, Math.round(temperature), now, cracks, progress, crackTimer, slag));
        return false;
    }

    /** Hotter = faster: base time at 200 °C above the melting point, scaled by the piece's size. */
    private static int meltTicks(int amount, float degreesAbove) {
        double ticks = FurnaceConfig.MELT_TICKS_PER_INGOT.get() * (amount / 90.0) * (200.0 / Math.max(10.0, degreesAbove));
        return (int) Math.max(10, Math.min(20 * 60 * 5, ticks));
    }

    /**
     * Metals in the right proportion turn into their alloy (when it is hot enough for the alloy). A fusion also needs
     * its catalyst in the crucible (used up) and gives half of the metal that went in.
     */
    private static void mixAlloys(ServerLevel level, BlockPos pos, ItemStack crucible, Map<Metal, Integer> liquid, float temperature) {
        for (var holder : level.registryAccess().lookupOrThrow(ModRegistries.ALLOY).listElements().toList()) {
            Alloy alloy = holder.value();
            int total = alloy.ingredientTotal(liquid);
            if (total <= 0 || !alloy.inProportion(liquid) || temperature < meltingPoint(level.registryAccess(), alloy.result())) continue;
            var fusion = Fusions.of(alloy.result());
            if (fusion != null) {
                String catalyst = BuiltInRegistries.ITEM.getKey(fusion.catalyst()).toString();
                Map<String, Integer> catalysts = new HashMap<>(crucible.getOrDefault(ModDataComponents.CRUCIBLE_CATALYSTS.get(), Map.of()));
                if (catalysts.getOrDefault(catalyst, 0) <= 0) continue;
                if (catalysts.merge(catalyst, -1, Integer::sum) <= 0) catalysts.remove(catalyst);
                crucible.set(ModDataComponents.CRUCIBLE_CATALYSTS.get(), catalysts);
                total /= 2;
                level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 30, 0.2, 0.3, 0.2, 0.05);
                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 0.7F);
            }
            alloy.ingredients().forEach(ingredient -> liquid.remove(ingredient.metal()));
            liquid.merge(alloy.result(), total, Integer::sum);
        }
    }

    /** The crucible breaks: the molten metal sets fire around. */
    public static void burst(ServerLevel level, BlockPos pos, Map<Metal, Integer> liquid) {
        level.playSound(null, pos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 1.2F, 0.8F);
        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 0.8F);
        level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 20, 0.4, 0.2, 0.4, 0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 10, 0.4, 0.3, 0.4, 0.02);
        int amount = liquid.values().stream().mapToInt(Integer::intValue).sum();
        int fires = amount <= 0 ? 0 : 1 + amount / 180;
        for (int i = 0; i < fires * 3 && fires > 0; i++) {
            BlockPos at = pos.offset(level.getRandom().nextInt(5) - 2, level.getRandom().nextInt(2), level.getRandom().nextInt(5) - 2);
            if (level.getBlockState(at).isAir() && BaseFireBlock.canBePlacedAt(level, at, Direction.UP)) {
                level.setBlockAndUpdate(at, BaseFireBlock.getState(level, at));
                if (--fires <= 0) break;
            }
        }
    }

    /**
     * Water poured on it: cools at once (steam), but a hot ceramic crucible may crack (thermal shock).
     * Returns true if it broke.
     */
    public static boolean quench(ServerLevel level, BlockPos pos, ItemStack crucible) {
        long now = level.getGameTime();
        CrucibleContents c = contents(crucible);
        int temperature = temperature(crucible, now), ambient = FurnaceConfig.AMBIENT_TEMPERATURE.get();
        int cracks = c.cracks();
        if (!refractory(crucible) && temperature > 500 && level.getRandom().nextBoolean()) cracks++;
        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 12, 0.2, 0.2, 0.2, 0.05);
        if (cracks > MAX_CRACKS) {
            level.playSound(null, pos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        }
        int cooled = ambient + Math.round((temperature - ambient) * 0.15F);
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(c.solids(), c.liquid(), cooled, now, cracks, 0, 0, c.slag()));
        return false;
    }

    // ---- pouring ----

    /** The metal poured first: the first molten one that can flow (carbon cannot). */
    public static @Nullable Metal pourMetal(ItemStack crucible) {
        return contents(crucible).liquid().stream().map(CrucibleContents.Liquid::metal).filter(Metal::hasFluid).findFirst().orElse(null);
    }

    /** True if there is liquid metal hot enough to flow. */
    public static boolean isMolten(ServerLevel level, ItemStack crucible) {
        Metal metal = pourMetal(crucible);
        return metal != null && temperature(crucible, level.getGameTime()) >= meltingPoint(level.registryAccess(), metal);
    }

    /**
     * Pours into a mold as much as it takes. Returns null if it poured, else why not ("empty", "solid",
     * "mold_busy", "fusion_shape", "metal_shape", "needs_refractory").
     */
    public static @Nullable String pour(ServerLevel level, ItemStack crucible, CastingMoldBlockEntity mold) {
        Metal metal = pourMetal(crucible);
        if (metal == null) return "empty";
        if (!isMolten(level, crucible)) return "solid";
        if (metal.isGem()) return "crystal_alone";
        if (!mold.accepts(metal)) return "mold_busy";
        if (mold.shape() != null && !Fusions.allowsShape(metal, mold.shape(), level.registryAccess())) return Fusions.isFusion(metal) ? "fusion_shape" : "metal_shape";
        if (meltingPoint(level.registryAccess(), metal) > 2000 && !mold.isRefractory()) return "needs_refractory";
        CrucibleContents c = contents(crucible);
        int available = c.liquid().stream().filter(l -> l.metal() == metal).mapToInt(CrucibleContents.Liquid::amount).sum();
        int poured = mold.fill(level, metal, available);
        List<CrucibleContents.Liquid> liquid = new ArrayList<>();
        for (CrucibleContents.Liquid l : c.liquid()) {
            int left = l.metal() == metal ? l.amount() - poured : l.amount();
            if (left > 0) liquid.add(new CrucibleContents.Liquid(l.metal(), left));
        }
        boolean ranOut = liquid.stream().noneMatch(l -> l.metal() == metal);
        crucible.set(ModDataComponents.CRUCIBLE.get(), new CrucibleContents(c.solids(), liquid, temperature(crucible, level.getGameTime()), level.getGameTime(),
                c.cracks(), c.progress(), c.crackTimer(), c.slag()));
        if (ranOut) mold.finishPartial(level); // an ingot or block mold closes with what it got
        return null;
    }

    // ---- for the renderers (client) ----

    /** Mixed color of the liquid, by amount. */
    public static int liquidColor(CrucibleContents c) {
        float r = 0, g = 0, b = 0, total = c.liquidAmount();
        if (total <= 0) return 0x808080;
        for (CrucibleContents.Liquid l : c.liquid()) {
            int color = l.metal().color();
            float w = l.amount() / total;
            r += ((color >> 16) & 0xFF) * w;
            g += ((color >> 8) & 0xFF) * w;
            b += (color & 0xFF) * w;
        }
        return (Math.round(r) << 16) | (Math.round(g) << 8) | Math.round(b);
    }
}
