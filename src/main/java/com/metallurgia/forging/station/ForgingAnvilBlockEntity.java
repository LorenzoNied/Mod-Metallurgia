package com.metallurgia.forging.station;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.Heat;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.forging.power.Rune;
import com.metallurgia.forging.power.Runes;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The forging anvil holds one cast piece. A fresh cast must first be cooled (in water) and reheated
 * until red. While the piece is above its working temperature (60% of the melting point by default),
 * each hammer strike in the minigame changes its purity: perfect +8, good +3, miss -5; from 75 on only a perfect one raises it, by +3 (config).
 * Good strikes also beat the impurities out (a perfect one counts twice): after {@link #workNeeded}
 * of them the rough piece is forged and can be assembled. A miss cracks it, and the third crack
 * breaks it into a few nuggets. Every strike also cools the piece a little.
 */
public class ForgingAnvilBlockEntity extends BlockEntity {
    /** Folds with nickel that turn a steel piece into Damascus steel. */
    public static final int DAMASCUS_FOLDS = 3;
    /** Cracks (missed strikes) a piece survives; one more breaks it. */
    public static final int MAX_CRACKS = 3;

    /** What the last strike did to the piece, besides changing its purity (for the player's message). */
    public enum StrikeEvent { NONE, FORGED, CRACKED, BROKE }

    private ItemStack piece = ItemStack.EMPTY;
    private long lastStrike = -100; // "long ago": the first strike is always allowed, even in a brand new world
    private StrikeEvent lastEvent = StrikeEvent.NONE;

    public ForgingAnvilBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORGING_ANVIL.get(), pos, state);
    }

    public ItemStack piece() {
        return piece;
    }

    public void setPiece(ItemStack stack) {
        piece = stack;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** A finished forged item lies on the anvil: it can be repaired or engraved, not forged. */
    public boolean holdsForgedItem() {
        return piece.getItem() instanceof ForgedItem;
    }

    public static boolean accepts(ItemStack stack) {
        return stack.is(ModItems.HOT_PIECE.get()) || stack.is(ModItems.CAST_PIECE.get())
                || (stack.getItem() instanceof ForgedItem && !SmithHammerItem.isHammer(stack));
    }

    // ---- temperatures ----

    public int meltingPoint(ServerLevel level) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 1000;
        return level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().meltingPoint()).orElse(1000);
    }

    /** Difficulty 1-5 = the tier of the metal (harder metals = faster marker, smaller zone). */
    public int difficulty(ServerLevel level) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 1;
        return level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().tier()).orElse(1);
    }

    public int temperature(ServerLevel level) {
        Heat heat = piece.get(ModDataComponents.HEAT.get());
        return heat == null ? FurnaceConfig.AMBIENT_TEMPERATURE.get() : heat.temperature(level.getGameTime());
    }

    public int workTemperature(ServerLevel level) {
        return (int) Math.round(meltingPoint(level) * FurnaceConfig.WORK_TEMPERATURE.get());
    }

    public boolean canStrike(ServerLevel level) {
        if (holdsForgedItem()) return piece.isDamaged(); // repairs need no heat
        return piece.is(ModItems.HOT_PIECE.get()) && !needsQuench() && temperature(level) >= workTemperature(level);
    }

    /** A fresh cast straight from the mold: it must be cooled in water and reheated before it is beaten. */
    public boolean needsQuench() {
        return CastPieces.stage(piece) == PieceStage.CAST;
    }

    /** Strike points (good 1, perfect 2) that forge a rough piece: harder metals need more. */
    public static int workNeeded(int tier) {
        return 4 + 2 * tier;
    }

    public StrikeEvent lastEvent() {
        return lastEvent;
    }

    private @Nullable Vec3 strikeSpot;

    private float heldHeat;

    /** While a skilled smith works the piece it keeps its heat longer: it does not cool for this share of each tick (SmithSkill.ease). */
    public void holdHeat(float share) {
        Heat heat = piece.get(ModDataComponents.HEAT.get());
        if (share <= 0 || heat == null || holdsForgedItem() || level == null) return;
        heldHeat += share;
        if (heldHeat < 1F) return;
        int whole = (int) heldHeat;
        heldHeat -= whole;
        piece.set(ModDataComponents.HEAT.get(), new Heat(Math.min(level.getGameTime(), heat.castTime() + whole), heat.startTemperature()));
        setChanged();
    }

    /** Where the next strike lands (the circle the smith hit), for its sparks; null = the middle of the anvil. */
    public void aimStrike(@Nullable Vec3 spot) {
        strikeSpot = spot;
    }

    /** The sparks (or smoke) of a strike, where it landed. */
    private void sparks(ServerLevel level, ParticleOptions type, int count) {
        var at = strikeSpot != null ? strikeSpot : new Vec3(worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5);
        double spread = strikeSpot != null ? 0.03 : 0.15;
        level.sendParticles(type, at.x, at.y, at.z, count, spread, 0.03, spread, 0.03);
        if (strikeSpot != null) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, count, spread, 0.05, spread, 0.15);
    }

    /** The last stretch towards a masterwork: only perfect strikes still raise the purity, and by little. */
    public boolean refining() {
        return !holdsForgedItem() && piece.getOrDefault(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get()) >= FurnaceConfig.PURITY_REFINING_FROM.get();
    }

    /**
     * Applies one hammer strike. quality: 0 = miss, 1 = good, 2 = perfect.
     * extraPurity is added on perfect strikes (better hammers). Returns false if the strike was refused (no hot piece, too cold, or too soon after the last one).
     */
    public boolean strike(ServerLevel level, int quality, int extraPurity) {
        return strike(level, quality, extraPurity, 1F);
    }

    /** The same, cooling the piece by this share of a normal strike (a skilled smith: less, see SmithSkill.ease). */
    public boolean strike(ServerLevel level, int quality, int extraPurity, float cooling) {
        long now = level.getGameTime();
        if (holdsForgedItem() || !canStrike(level) || now - lastStrike < 4) return false;
        lastStrike = now;
        lastEvent = StrikeEvent.NONE;
        int delta = switch (quality) {
            case 2 -> refining() ? FurnaceConfig.PURITY_REFINING_PERFECT.get() : FurnaceConfig.PURITY_PERFECT.get() + extraPurity;
            case 1 -> refining() ? 0 : FurnaceConfig.PURITY_GOOD.get();
            default -> FurnaceConfig.PURITY_MISS.get();
        };
        int purity = piece.getOrDefault(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get());
        piece.set(ModDataComponents.PURITY.get(), Math.max(0, Math.min(100, purity + delta)));
        // Perfect streak: the best one is kept on the piece and becomes a bonus on the finished item.
        int streak = quality == 2 ? piece.getOrDefault(ModDataComponents.STREAK.get(), 0) + 1 : 0;
        piece.set(ModDataComponents.STREAK.get(), streak);
        if (streak > piece.getOrDefault(ModDataComponents.BEST_STREAK.get(), 0)) piece.set(ModDataComponents.BEST_STREAK.get(), streak);
        // Cooling a strike's worth: move the "cast time" back, as if the piece had waited longer.
        Heat heat = piece.get(ModDataComponents.HEAT.get());
        if (heat != null) {
            piece.set(ModDataComponents.HEAT.get(), new Heat(heat.castTime() - Math.round(FurnaceConfig.STRIKE_COOLING_TICKS.get() * cooling), heat.startTemperature()));
        }
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, quality == 2 ? 1.4F : quality == 1 ? 1.1F : 0.7F);
        sparks(level, quality == 0 ? ParticleTypes.SMOKE : ParticleTypes.LAVA, quality == 2 ? 6 : 3);
        if (quality == 0) {
            int cracks = piece.getOrDefault(ModDataComponents.CRACKS.get(), 0) + 1;
            if (cracks >= MAX_CRACKS) {
                breakPiece(level);
                return true;
            }
            piece.set(ModDataComponents.CRACKS.get(), cracks);
            lastEvent = StrikeEvent.CRACKED;
            level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK.value(), SoundSource.BLOCKS, 0.4F, 1.6F);
        } else if (!CastPieces.isForged(piece)) {
            int work = piece.getOrDefault(ModDataComponents.WORK.get(), 0) + quality;
            piece.set(ModDataComponents.WORK.get(), work);
            if (work >= workNeeded(difficulty(level))) {
                piece.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.FORGED);
                lastEvent = StrikeEvent.FORGED;
                level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5F, 1.6F);
                level.sendParticles(ParticleTypes.FLAME, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 12, 0.2, 0.05, 0.2, 0.03);
            }
        }
        setPiece(piece);
        return true;
    }

    /** The third crack: the piece falls apart; half of its metal is left, as nuggets, to be melted again. */
    private void breakPiece(ServerLevel level) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        var shape = piece.get(ModDataComponents.MOLD_SHAPE.get());
        Item nugget = metal == null ? null : CastPieces.nugget(metal);
        int amount = shape == null ? 0 : level.registryAccess().lookupOrThrow(ModRegistries.MOLD_SHAPE).get(shape).map(h -> h.value().amount()).orElse(0);
        int nuggets = amount / 2 / 10;
        if (nugget != null && nuggets > 0) {
            Block.popResource(level, worldPosition.above(), new ItemStack(nugget, Math.min(64, nuggets)));
        }
        lastEvent = StrikeEvent.BROKE;
        level.playSound(null, worldPosition, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 0.8F, 1.2F);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 10, 0.2, 0.1, 0.2, 0.02);
        setPiece(ItemStack.EMPTY);
    }

    // ---- repair (forged items), folding (Damascus steel) and runes ----

    /** Nuggets of the item's own metal in the player's inventory. */
    public int repairNuggets(Player player) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        Item nugget = metal == null ? null : CastPieces.nugget(metal);
        return nugget == null ? 0 : player.getInventory().countItem(nugget);
    }

    /** Durability left, 0-100%. */
    public int durabilityPercent() {
        if (!piece.isDamageableItem()) return 100;
        return 100 * (piece.getMaxDamage() - piece.getDamageValue()) / piece.getMaxDamage(); // rounded down: 100 only when fully repaired
    }

    /**
     * One repair strike in the minigame: it hammers a nugget of the same metal into the item.
     * Perfect gives back 15% of the durability, good 8%, a miss wastes the nugget.
     */
    public boolean repairStrike(ServerLevel level, Player player, int quality) {
        long now = level.getGameTime();
        if (!holdsForgedItem() || !piece.isDamaged() || now - lastStrike < 4) return false;
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        Item nugget = metal == null ? null : CastPieces.nugget(metal);
        if (nugget == null) return false;
        boolean freeNugget = SmithSkill.level(player, SmithSkill.Craft.ofPiece(piece)) >= 10 && level.getRandom().nextFloat() < 0.25F; // skill level 10 perk
        if (!player.isCreative() && !freeNugget) {
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(nugget));
            if (slot < 0) return false;
            player.getInventory().removeItem(slot, 1);
        }
        lastStrike = now;
        float share = quality == 2 ? 0.15F : quality == 1 ? 0.08F : 0F;
        piece.setDamageValue(Math.max(0, piece.getDamageValue() - Math.round(piece.getMaxDamage() * share)));
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, quality == 2 ? 1.4F : quality == 1 ? 1.1F : 0.7F);
        sparks(level, quality == 0 ? ParticleTypes.SMOKE : ParticleTypes.CRIT, quality == 2 ? 6 : 3);
        setPiece(piece);
        return true;
    }

    /**
     * Folds a hot steel piece with a nickel ingot (Damascus steel). After {@link #DAMASCUS_FOLDS}
     * folds the piece becomes Damascus steel. Returns a message for the player, or null if the
     * ingot does not apply to this piece.
     */
    public Component fold(ServerLevel level, ItemStack ingot) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        if (!piece.is(ModItems.HOT_PIECE.get()) || metal != Metal.STEEL || ingot.getItem() != CastPieces.ingot(Metal.NICKEL)) return null;
        if (temperature(level) < workTemperature(level)) return Component.translatable("metallurgia.anvil.too_cold");
        int folds = piece.getOrDefault(ModDataComponents.FOLDS.get(), 0) + 1;
        ingot.shrink(1);
        level.playSound(null, worldPosition, SoundEvents.ANVIL.placeSound().get().value(), SoundSource.BLOCKS, 0.4F, 1.3F);
        level.sendParticles(ParticleTypes.LAVA, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 8, 0.2, 0.05, 0.2, 0.02);
        if (folds >= DAMASCUS_FOLDS) {
            piece.remove(ModDataComponents.FOLDS.get());
            piece.set(ModDataComponents.CAST_METAL.get(), Metal.DAMASCUS_STEEL);
            setPiece(piece);
            return Component.translatable("metallurgia.anvil.damascus");
        }
        piece.set(ModDataComponents.FOLDS.get(), folds);
        setPiece(piece);
        return Component.translatable("metallurgia.anvil.fold", folds, DAMASCUS_FOLDS);
    }

    /** Engraves a rune with its gem on the forged item lying here. Returns a message, or null if the item is not a gem. */
    public Component engrave(ServerLevel level, Player player, ItemStack gem) {
        Rune rune = Rune.byGem(gem.getItem());
        if (rune == null || !holdsForgedItem()) return null;
        if (piece.has(ModDataComponents.RUNE.get())) return Component.translatable("metallurgia.rune.has");
        if (!player.isCreative() && player.experienceLevel < Rune.XP_COST) return Component.translatable("metallurgia.rune.xp", Rune.XP_COST);
        if (!player.isCreative()) {
            player.giveExperienceLevels(-Rune.XP_COST);
            gem.shrink(1);
        }
        Runes.engrave(piece, rune);
        level.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
        level.sendParticles(ParticleTypes.ENCHANT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, 30, 0.3, 0.3, 0.3, 0.5);
        setPiece(piece);
        return Component.translatable("metallurgia.rune.engraved", rune.displayName());
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !piece.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, piece);
        }
    }

    // ---- saving and client sync (the renderer shows the piece on top) ----

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        piece = input.read("piece", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!piece.isEmpty()) output.store("piece", ItemStack.CODEC, piece);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
