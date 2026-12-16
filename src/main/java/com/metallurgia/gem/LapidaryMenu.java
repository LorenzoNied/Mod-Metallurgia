package com.metallurgia.gem;

import com.metallurgia.forging.station.MinigameGuard;
import com.metallurgia.forging.station.MinigameTiming;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModMenus;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * The cutting minigame at the Lapidary Table. The rough stone is shown to the client through a hidden slot; the client
 * plays (scraping the stone on the table, following the green band) and sends the result as a menu button:
 * life × 101 + precision (each 0-100) when the cut is done, {@link #BROKE} when the stone's life ran out, and
 * {@link #CHIP} now and then while scraping (the smith's arm moves, for everyone to see).
 */
public class LapidaryMenu extends AbstractContainerMenu {
    public static final int DATA_DIFFICULTY = 0; // the gem's tier: a narrower, faster band
    public static final int DATA_SKILL = 1;      // the lapidary's level: the stone loses less life
    public static final int DATA_COUNT = 2;
    public static final int BROKE = 20000, CHIP = 20001;

    private final @Nullable LapidaryTableBlockEntity table;
    private final SimpleContainer shown = new SimpleContainer(1);
    /** A cut finished sooner than the table allows is refused (see MinigameGuard). */
    private final MinigameGuard guard = new MinigameGuard();
    private final ContainerData data;

    // Client side
    public LapidaryMenu(int containerId, Inventory inventory) {
        super(ModMenus.LAPIDARY.get(), containerId);
        this.table = null;
        this.data = new SimpleContainerData(DATA_COUNT);
        addSlots();
        addDataSlots(data);
    }

    // Server side
    public LapidaryMenu(int containerId, Inventory inventory, LapidaryTableBlockEntity table) {
        super(ModMenus.LAPIDARY.get(), containerId);
        this.table = table;
        var gem = table.gem();
        if (gem != null) shown.setItem(0, new ItemStack(Gems.rough(gem)));
        int tier = gem == null ? 1 : inventory.player.level().registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(gem))
                .map(h -> h.value().tier()).orElse(1);
        this.data = new SimpleContainerData(DATA_COUNT);
        data.set(DATA_DIFFICULTY, tier);
        data.set(DATA_SKILL, SmithSkill.level(inventory.player, SmithSkill.Craft.LAPIDARY));
        addSlots();
        addDataSlots(data);
    }

    // The slot only sends the stone to the client: never drawn, never clicked.
    private void addSlots() {
        addSlot(new Slot(shown, 0, -1000, -1000, net.minecraft.world.inventory.Slot.Section.CONTAINER) {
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

    /** The rough stone being cut (client side: as the server sent it). */
    public ItemStack stone() {
        return shown.getItem(0);
    }

    public int difficulty() {
        return Math.max(1, Math.min(5, data.get(DATA_DIFFICULTY)));
    }

    public int skill() {
        return Math.max(1, data.get(DATA_SKILL));
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId < 0 || buttonId > CHIP) return false;
        if (table == null || !(player.level() instanceof ServerLevel level)) return true;
        if (buttonId == CHIP) {
            if (!guard.cosmetic()) return true;
            player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
            Vec3 top = Vec3.atCenterOf(table.getBlockPos()).add(0, 0.55, 0);
            if (!stone().isEmpty()) level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stone().getItem()),
                    top.x, top.y, top.z, 2, 0.1, 0.02, 0.1, 0.05);
            return true;
        }
        if (!stillValid(player)) return false;
        if (buttonId == BROKE) {
            player.sendOverlayMessage(table.breakCut(level, player));
        } else if (buttonId <= 100 * 101 + 100 && guard.playedFor(MinigameTiming.fastestCutMillis())) {
            var message = table.finishCut(level, player, buttonId / 101, buttonId % 101);
            if (message != null) {
                player.sendOverlayMessage(message);
                ItemStack chisel = player.getMainHandItem().is(ModItems.CHISEL.get()) ? player.getMainHandItem() : player.getOffhandItem();
                if (chisel.is(ModItems.CHISEL.get())) chisel.hurtAndBreak(1, player, chisel == player.getMainHandItem() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            }
        }
        if (player instanceof ServerPlayer serverPlayer) serverPlayer.closeContainer();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return table == null || (!table.isRemoved() && table.gem() != null && player.distanceToSqr(Vec3.atCenterOf(table.getBlockPos())) < 64);
    }
}
