package com.metallurgia.forging;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.Heat;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The forging anvil holds one cast piece. While the piece is above its working temperature
 * (60% of the melting point by default), each hammer strike in the minigame changes its purity:
 * perfect +8, good +3, miss -5 (config). Every strike also cools the piece a little.
 */
public class ForgingAnvilBlockEntity extends BlockEntity {
    /** Folds with nickel that turn a steel piece into Damascus steel. */
    public static final int DAMASCUS_FOLDS = 3;

    private ItemStack piece = ItemStack.EMPTY;
    private long lastStrike = -100; // "long ago": the first strike is always allowed, even in a brand new world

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

    /** Difficulty 1-5 = the furnace level the metal needs (harder metals = faster marker, smaller zone). */
    public int difficulty(ServerLevel level) {
        Metal metal = piece.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return 1;
        return level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal))
                .map(h -> h.value().furnaceLevel()).orElse(1);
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
        return piece.is(ModItems.HOT_PIECE.get()) && temperature(level) >= workTemperature(level);
    }

    /**
     * Applies one hammer strike. quality: 0 = miss, 1 = good, 2 = perfect.
     * extraPurity is added on perfect strikes (better hammers). Returns false if the strike was refused (no hot piece, too cold, or too soon after the last one).
     */
    public boolean strike(ServerLevel level, int quality, int extraPurity) {
        long now = level.getGameTime();
        if (holdsForgedItem() || !canStrike(level) || now - lastStrike < 4) return false;
        lastStrike = now;
        int delta = switch (quality) {
            case 2 -> FurnaceConfig.PURITY_PERFECT.get() + extraPurity;
            case 1 -> FurnaceConfig.PURITY_GOOD.get();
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
            piece.set(ModDataComponents.HEAT.get(), new Heat(heat.castTime() - FurnaceConfig.STRIKE_COOLING_TICKS.get(), heat.startTemperature()));
        }
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, quality == 2 ? 1.4F : quality == 1 ? 1.1F : 0.7F);
        level.sendParticles(quality == 0 ? ParticleTypes.SMOKE : ParticleTypes.LAVA, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, quality == 2 ? 6 : 3, 0.15, 0.05, 0.15, 0.02);
        setPiece(piece);
        return true;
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
        boolean freeNugget = SmithSkill.level(player) >= 10 && level.getRandom().nextFloat() < 0.25F; // skill level 10 perk
        if (!player.isCreative() && !freeNugget) {
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(nugget));
            if (slot < 0) return false;
            player.getInventory().removeItem(slot, 1);
        }
        lastStrike = now;
        float share = quality == 2 ? 0.15F : quality == 1 ? 0.08F : 0F;
        piece.setDamageValue(Math.max(0, piece.getDamageValue() - Math.round(piece.getMaxDamage() * share)));
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, quality == 2 ? 1.4F : quality == 1 ? 1.1F : 0.7F);
        level.sendParticles(quality == 0 ? ParticleTypes.SMOKE : ParticleTypes.CRIT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, quality == 2 ? 6 : 3, 0.15, 0.05, 0.15, 0.02);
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
        level.playSound(null, worldPosition, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4F, 1.3F);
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
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
