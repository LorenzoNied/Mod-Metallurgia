package com.metallurgia.forging;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The parts on a bench. Parts are laid on it one by one (right-click). With the hammer, every bench (weapons and tools,
 * armor, archery) puts them together in the assembly minigame ({@link #assemble}). The old rhythm of rivets
 * ({@link #strike}) is no longer used by the blocks.
 * Then the finished item pops out with the smith's mark and experience.
 */
public class SmithingBenchBlockEntity extends BlockEntity {
    public static final int MAX_PARTS = 9, RIVETS = 3, BEAT = 16, WINDOW = 4;
    /** Purity a perfect assembly minigame adds to the parts (Weapon and Tool Bench). */
    public static final int MAX_FIT_PURITY = 4;

    private final List<ItemStack> parts = new ArrayList<>();
    private int rivets;          // rivets struck so far
    private int bonusPurity;     // from perfect strikes
    private int loose;           // loose rivets
    private long beatStart = -1; // game time the rhythm started (when the parts first matched)

    public SmithingBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SMITHING_BENCH.get(), pos, state);
    }

    public List<ItemStack> parts() {
        return parts;
    }

    /** Puts one item from the stack on the bench (joining an equal part already there: 2 sticks, 4 plates...). */
    public boolean addPart(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (ItemStack part : parts) {
            if (ItemStack.isSameItemSameComponents(part, stack) && part.getCount() < part.getMaxStackSize()) {
                part.grow(1);
                stack.shrink(1);
                restart();
                return true;
            }
        }
        if (parts.size() >= MAX_PARTS) return false;
        parts.add(stack.split(1));
        restart();
        return true;
    }

    public ItemStack takeLast() {
        if (parts.isEmpty()) return ItemStack.EMPTY;
        ItemStack last = parts.removeLast();
        restart();
        return last;
    }

    public void dropAll() {
        if (level == null) return;
        for (ItemStack part : parts) Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, part);
        parts.clear();
        restart();
    }

    /** What the parts make (with the smith's skill), or null. */
    public @Nullable ItemStack result(Player smith) {
        if (level == null || parts.isEmpty()) return null;
        return AssemblyRecipe.find(parts, level.registryAccess(), SmithSkill.level(smith, SmithSkill.Craft.of(station())), station());
    }

    /** Which recipes this bench makes (bows at the Archery Bench, armor at the Armor Bench...). */
    public BenchStation station() {
        return getBlockState().getBlock() instanceof SmithingBenchBlock bench ? bench.station() : BenchStation.WEAPONS;
    }

    /** When the parts make something, but at another bench: that bench (to tell the smith). */
    public @Nullable BenchStation otherStation() {
        if (level == null || parts.isEmpty()) return null;
        return AssemblyRecipe.otherStation(parts, level.registryAccess(), station());
    }

    /** Ticks until the next spark, 0 = on the beat now. */
    public boolean onBeat(long now, int window) {
        if (beatStart < 0) return false;
        long t = (now - beatStart) % BEAT;
        return t <= window || t >= BEAT - window;
    }

    /** One hammer strike. Returns a message for the player, or null if nothing is ready. */
    public @Nullable Component strike(ServerLevel level, Player smith) {
        ItemStack preview = result(smith);
        if (preview == null) return Component.translatable("metallurgia.bench.not_ready").withStyle(ChatFormatting.RED);
        Metal metal = preview.get(ModDataComponents.CAST_METAL.get());
        if (!SmithSkill.canWork(smith, SmithSkill.Craft.of(station()), metal)) return Component.translatable("metallurgia.skill.too_low", SmithSkill.requiredLevel(metal)).withStyle(ChatFormatting.RED);
        if (beatStart < 0) beatStart = level.getGameTime();
        // A better smith and a better hammer have longer to hit the beat (at most about four fifths of it).
        int window = Math.min(BEAT * 3 / 8, Math.round(WINDOW * SmithSkill.benchZone(SmithSkill.level(smith, SmithSkill.Craft.of(station())), SmithHammerItem.bonus(smith.getMainHandItem(), level.registryAccess()))));
        boolean perfect = onBeat(level.getGameTime(), window);
        rivets++;
        if (perfect) bonusPurity += 2;
        else loose++;
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4F, perfect ? 1.6F : 0.8F);
        level.sendParticles(perfect ? ParticleTypes.CRIT : ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                worldPosition.getZ() + 0.5, perfect ? 8 : 4, 0.2, 0.05, 0.2, 0.05);
        Component message = Component.translatable(perfect ? "metallurgia.bench.rivet_perfect" : "metallurgia.bench.rivet_loose", rivets, RIVETS)
                .withStyle(perfect ? ChatFormatting.GREEN : ChatFormatting.GOLD);
        if (rivets >= RIVETS) finish(level, smith);
        else changed();
        return message;
    }

    /**
     * The Weapon and Tool Bench minigame is over: score 0-100 (how well the parts were fitted and the pins driven).
     * A good job adds up to +{@link #MAX_FIT_PURITY} purity; a sloppy one leaves the parts loose (-5% durability each).
     * Returns false if the parts no longer make anything.
     */
    public boolean assemble(ServerLevel level, Player smith, int score) {
        if (result(smith) == null) return false;
        score = Math.max(0, Math.min(100, score));
        bonusPurity = Math.round(score * MAX_FIT_PURITY / 100F);
        loose = score < 30 ? 2 : score < 55 ? 1 : 0;
        return finish(level, smith);
    }

    /** All rivets in: the item is made (purity from the parts plus perfect rivets, durability minus loose ones). */
    private boolean finish(ServerLevel level, Player smith) {
        List<ItemStack> boosted = new ArrayList<>();
        for (ItemStack part : parts) {
            ItemStack copy = part.copy();
            if (copy.has(ModDataComponents.PURITY.get())) {
                copy.set(ModDataComponents.PURITY.get(), Math.min(100, copy.get(ModDataComponents.PURITY.get()) + bonusPurity));
            }
            boosted.add(copy);
        }
        ItemStack item = AssemblyRecipe.find(boosted, level.registryAccess(), SmithSkill.level(smith, SmithSkill.Craft.of(station())), station());
        if (item == null) return false;
        if (loose > 0 && item.has(net.minecraft.core.component.DataComponents.MAX_DAMAGE)) item.set(net.minecraft.core.component.DataComponents.MAX_DAMAGE,
                Math.max(1, Math.round(item.getMaxDamage() * (1 - 0.05F * loose))));
        ForgeVariation.apply(item, level.getRandom());
        MakersMark.apply(item, smith, level, worldPosition);
                if (item.has(ModDataComponents.CAST_METAL.get()) && item.has(ModDataComponents.PURITY.get())) {
            int metalLevel = ForgedStats.metalLevel(level.registryAccess(), item.get(ModDataComponents.CAST_METAL.get()));
            SmithSkill.addXp(smith, SmithSkill.Craft.of(station()), SmithSkill.assemblyXp(metalLevel, Quality.of(item.getOrDefault(ModDataComponents.PURITY.get(), 0))));
        }
        parts.clear();
        restart();
        if (smith instanceof net.minecraft.server.level.ServerPlayer serverPlayer) Achievements.onAssembled(serverPlayer, item);
        smith.getInventory().placeItemBackInInventory(item, Prediction.SERVER_ONLY);
        level.playSound(null, worldPosition, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, 12, 0.3, 0.2, 0.3, 0.1);
        return true;
    }

    private void restart() {
        rivets = 0;
        bonusPurity = 0;
        loose = 0;
        beatStart = -1;
        changed();
    }

    /** While the parts make something, a spark marks the beat (server side, so everyone sees it). */
    public static void serverTick(Level level, BlockPos pos, BlockState state, SmithingBenchBlockEntity bench) {
        if (bench.parts.isEmpty() || !(level instanceof ServerLevel server)) return;
        if (level.getGameTime() % 20 == 0 && bench.beatStart < 0) {
            // Start the rhythm as soon as the parts match a recipe (any smith: the skill only changes stats).
            if (AssemblyRecipe.find(bench.parts, level.registryAccess(), 1, bench.station()) != null) bench.beatStart = level.getGameTime();
        }
        if (bench.beatStart >= 0 && (level.getGameTime() - bench.beatStart) % BEAT == 0) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 6, 0.15, 0.05, 0.15, 0.02);
            server.playSound(null, pos, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.BLOCKS, 0.4F, 1.6F);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropAll();
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        parts.clear();
        for (int i = 0; i < MAX_PARTS; i++) input.read("part" + i, ItemStack.CODEC).ifPresent(parts::add);
        rivets = input.getIntOr("rivets", 0);
        bonusPurity = input.getIntOr("bonus_purity", 0);
        loose = input.getIntOr("loose", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (int i = 0; i < parts.size(); i++) output.store("part" + i, ItemStack.CODEC, parts.get(i));
        output.putInt("rivets", rivets);
        output.putInt("bonus_purity", bonusPurity);
        output.putInt("loose", loose);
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
