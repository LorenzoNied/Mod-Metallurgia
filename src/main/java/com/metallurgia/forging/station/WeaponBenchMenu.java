package com.metallurgia.forging.station;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModMenus;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The assembly minigame of the Weapon and Tool Bench and of the Armor Bench. The parts on the bench are shown to the client
 * through hidden slots, the main part (blade, head...) first. The client plays the minigame (fitting
 * every part on its outline, then driving the pins on time) and sends its score 0-100 as a menu
 * button; the server makes the item with it (see {@link SmithingBenchBlockEntity#assemble}).
 */
public class WeaponBenchMenu extends AbstractContainerMenu {
    public static final int DATA_DIFFICULTY = 0; // metal tier of the main part: faster pins
    public static final int DATA_STATION = 1;    // BenchStation ordinal: the Armor Bench rivets instead of pins
    public static final int DATA_ZONE = 2, DATA_SPEED = 3; // x1000: how the smith's level and hammer ease the minigame
    public static final int DATA_COUNT = 4;
    /** Button sent on each pin, rivet or tension circle: the smith's arm comes down on the bench, for everyone to see. */
    public static final int STRIKE = 200;
    /** The hidden slot after the parts: the item they make (the armor's silhouette). */
    private static final int RESULT = SmithingBenchBlockEntity.MAX_PARTS;

    private final @Nullable SmithingBenchBlockEntity bench;
    private final SimpleContainer shown = new SimpleContainer(SmithingBenchBlockEntity.MAX_PARTS + 1);
    /** A score sent sooner than its circles could be struck is cut down (see MinigameGuard). */
    private final MinigameGuard guard = new MinigameGuard();
    private final ContainerData data;

    // Client side
    public WeaponBenchMenu(int containerId, Inventory inventory) {
        super(ModMenus.SMITHING_BENCH.get(), containerId);
        this.bench = null;
        this.data = new SimpleContainerData(DATA_COUNT);
        addSlots();
        addDataSlots(data);
    }

    // Server side
    public WeaponBenchMenu(int containerId, Inventory inventory, SmithingBenchBlockEntity bench) {
        super(ModMenus.SMITHING_BENCH.get(), containerId);
        this.bench = bench;
        ServerLevel level = (ServerLevel) bench.getLevel();
        List<ItemStack> parts = ordered(bench.parts(), level, bench.station());
        for (int i = 0; i < parts.size(); i++) shown.setItem(i, parts.get(i).copy());
        ItemStack result = bench.result(inventory.player);
        if (result != null) shown.setItem(RESULT, result);
        int tier = 1;
        var metal = parts.isEmpty() ? null : parts.getFirst().get(ModDataComponents.CAST_METAL.get());
        if (metal != null) {
            tier = level.registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal)).map(h -> h.value().tier()).orElse(1);
        }
        this.data = new SimpleContainerData(DATA_COUNT);
        data.set(DATA_DIFFICULTY, tier);
        data.set(DATA_STATION, bench.station().ordinal());
        int skill = SmithSkill.level(inventory.player, SmithSkill.Craft.of(bench.station()));
        SmithHammerItem.Bonus hammer = SmithHammerItem.bonus(inventory.player.getMainHandItem(), level.registryAccess());
        data.set(DATA_ZONE, Math.round(SmithSkill.benchZone(skill, hammer) * 1000));
        data.set(DATA_SPEED, Math.round(SmithSkill.benchSpeed(skill, hammer) * 1000));
        addSlots();
        addDataSlots(data);
        SmithingBenchBlock.setWorking(level, bench.getBlockPos(), true);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (bench != null && bench.getLevel() != null && !bench.getLevel().isClientSide()) SmithingBenchBlock.setWorking(bench.getLevel(), bench.getBlockPos(), false);
    }

    /** Main parts first, then the other cast parts (guard...), then the rest (grip, handle, shaft...). */
    private static List<ItemStack> ordered(List<ItemStack> parts, ServerLevel level, BenchStation station) {
        AssemblyRecipe recipe = AssemblyRecipe.findRecipe(parts, level.registryAccess(), station);
        List<ItemStack> main = new ArrayList<>(), cast = new ArrayList<>(), rest = new ArrayList<>();
        for (ItemStack part : parts) {
            if (recipe != null && recipe.isMainPart(part)) main.add(part);
            else if (part.has(ModDataComponents.CAST_METAL.get())) cast.add(part);
            else rest.add(part);
        }
        main.addAll(cast);
        main.addAll(rest);
        return main;
    }

    // The slots are only there to send the parts to the client: never drawn, never clicked.
    private void addSlots() {
        for (int i = 0; i < shown.getContainerSize(); i++) {
            addSlot(new Slot(shown, i, -1000, -1000, net.minecraft.world.inventory.Slot.Section.CONTAINER) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean isActive() {
                    return false;
                }
            });
        }
    }

    /** The parts in fitting order (client side: as the server sent them). */
    public List<ItemStack> parts() {
        List<ItemStack> parts = new ArrayList<>();
        for (int i = 0; i < RESULT; i++) {
            if (!shown.getItem(i).isEmpty()) parts.add(shown.getItem(i));
        }
        return parts;
    }

    /** What the parts make (client side: for the armor's silhouette). */
    public ItemStack result() {
        return shown.getItem(RESULT);
    }

    public BenchStation station() {
        int i = data.get(DATA_STATION);
        return i >= 0 && i < BenchStation.values().length ? BenchStation.values()[i] : BenchStation.WEAPONS;
    }

    /** How many times wider the target is for this smith and hammer. */
    public float zone() {
        return data.get(DATA_ZONE) > 0 ? data.get(DATA_ZONE) / 1000F : 1F;
    }

    /** How fast the minigame goes for this smith and hammer (under 1: slower). */
    public float speed() {
        return data.get(DATA_SPEED) > 0 ? data.get(DATA_SPEED) / 1000F : 1F;
    }

    public int difficulty() {
        return Math.max(1, Math.min(5, data.get(DATA_DIFFICULTY)));
    }

    /** The finished minigame: button = score 0-100. */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId == STRIKE) {
            if (bench != null && guard.cosmetic() && player.level() instanceof ServerLevel level) {
                player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
                level.playSound(player, bench.getBlockPos(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.3F, 1.4F);
            }
            return true;
        }
        if (buttonId < 0 || buttonId > 100) return false;
        if (bench == null || !(player.level() instanceof ServerLevel level)) return true;
        if (!stillValid(player)) return false;
        ItemStack hammer = player.getMainHandItem();
        if (!SmithHammerItem.isHammer(hammer)) return false;
        if (bench.assemble(level, player, Math.min(buttonId, honestScoreCap()))) hammer.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
        if (player instanceof ServerPlayer serverPlayer) serverPlayer.closeContainer();
        return true;
    }

    /**
     * Highest score the time spent allows: half the score is fitting the parts (no pace to check),
     * the other half needs every circle struck, and each takes at least its pause and closing.
     */
    private int honestScoreCap() {
        boolean mail = result().getItem() instanceof ForgedItem forged && forged.kind().isMail();
        int circles = MinigameTiming.benchCircles(station() == BenchStation.ARMOR, mail);
        long fastest = circles * MinigameTiming.benchFastestCircle(difficulty(), zone(), speed());
        return 50 + Math.round(50 * guard.share(fastest));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return bench == null || (!bench.isRemoved() && !bench.parts().isEmpty()
                && player.distanceToSqr(Vec3.atCenterOf(bench.getBlockPos())) < 64);
    }
}
