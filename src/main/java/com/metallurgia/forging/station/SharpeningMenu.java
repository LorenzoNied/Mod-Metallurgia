package com.metallurgia.forging.station;

import com.metallurgia.forging.Sharpening;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModMenus;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The sharpening minigame at the grindstone. The blade in the smith's hand is shown to the client through a hidden
 * slot; the client plays (holding the angle in the green while pressing, without overheating the steel) and sends the
 * result as a menu button: the edge 0-100, plus {@link #OVERHEATED} if the steel got too hot. The server sharpens the
 * blade that is still in that hand ({@link Sharpening#apply}).
 */
public class SharpeningMenu extends AbstractContainerMenu {
    public static final int DATA_DIFFICULTY = 0; // metal tier: a narrower, faster green band
    public static final int DATA_SKILL = 1;      // the sharpener's level: a wider, slower green band
    public static final int DATA_COUNT = 2;
    /** Added to the edge in the button id when the steel overheated. */
    public static final int OVERHEATED = 101;
    /** Sent while the blade is pressed on the stone: the smith's arm moves and sparks fly, for everyone to see. */
    public static final int GRIND = 250;

    private final @Nullable InteractionHand hand;
    private final @Nullable BlockPos grindstone;
    private final SimpleContainer shown = new SimpleContainer(1);
    /** An edge that grew faster than the grindstone allows is cut down (see MinigameGuard). */
    private final MinigameGuard guard = new MinigameGuard();
    private final ContainerData data;

    // Client side
    public SharpeningMenu(int containerId, Inventory inventory) {
        super(ModMenus.SHARPENING.get(), containerId);
        this.hand = null;
        this.grindstone = null;
        this.data = new SimpleContainerData(DATA_COUNT);
        addSlots();
        addDataSlots(data);
    }

    // Server side
    public SharpeningMenu(int containerId, Inventory inventory, InteractionHand hand, BlockPos grindstone) {
        super(ModMenus.SHARPENING.get(), containerId);
        this.hand = hand;
        this.grindstone = grindstone.immutable();
        ItemStack blade = inventory.player.getItemInHand(hand);
        shown.setItem(0, blade.copyWithCount(1));
        int tier = 1;
        var metal = blade.get(ModDataComponents.CAST_METAL.get());
        if (metal != null) {
            tier = inventory.player.level().registryAccess().lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal)).map(h -> h.value().tier()).orElse(1);
        }
        this.data = new SimpleContainerData(DATA_COUNT);
        data.set(DATA_DIFFICULTY, tier);
        data.set(DATA_SKILL, SmithSkill.level(inventory.player, SmithSkill.Craft.SHARPENING));
        addSlots();
        addDataSlots(data);
    }

    // The slot only sends the blade to the client: never drawn, never clicked.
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

    /** The blade being sharpened (client side: as the server sent it). */
    public ItemStack blade() {
        return shown.getItem(0);
    }

    /** The sharpener's level (client side: as the server sent it). */
    public int skill() {
        return Math.max(1, data.get(DATA_SKILL));
    }

    public int difficulty() {
        return Math.max(1, Math.min(5, data.get(DATA_DIFFICULTY)));
    }

    /** The finished minigame: button = edge 0-100 (+ OVERHEATED). */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId == GRIND) {
            if (grindstone != null && hand != null && guard.cosmetic() && player.level() instanceof ServerLevel level) {
                player.swing(hand, SwingAnimation.DEFAULT, false);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, grindstone.getX() + 0.5, grindstone.getY() + 1.02,
                        grindstone.getZ() + 0.5, 3, 0.08, 0.02, 0.08, 0.1);
            }
            return true;
        }
        if (buttonId < 0 || buttonId >= 2 * OVERHEATED) return false;
        if (hand == null || !(player instanceof ServerPlayer serverPlayer)) return true;
        if (!stillValid(player)) return false;
        boolean overheated = buttonId >= OVERHEATED;
        int edge = guard.capGrowth(buttonId - (overheated ? OVERHEATED : 0), MinigameTiming.SHARPEN_EDGE_PER_TICK);
        ItemStack blade = player.getItemInHand(hand);
        // The very blade the minigame was set up for (its metal set the difficulty), not another of the same kind.
        if (Sharpening.canSharpen(blade) && ItemStack.isSameItemSameComponents(blade, shown.getItem(0))) {
            // A stack of loose blades: only one is sharpened.
            ItemStack target = blade;
            if (blade.getCount() > 1) target = blade.split(1);
            player.sendOverlayMessage(Sharpening.apply(target, edge, overheated, player, hand));
            if (target != blade) player.getInventory().placeItemBackInInventory(target, Prediction.SERVER_ONLY);
            player.level().playSound(null, grindstone, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, 1.2F);
        }
        serverPlayer.closeContainer();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return grindstone == null || (player.level().getBlockState(grindstone).is(Blocks.GRINDSTONE)
                && player.distanceToSqr(Vec3.atCenterOf(grindstone)) < 64);
    }
}
