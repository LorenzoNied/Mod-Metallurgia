package com.metallurgia.forging.station;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.forging.Achievements;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModMenus;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The hammering minigame. The client draws the closing circles on the piece and decides, at click time,
 * whether the strike was perfect, good or a miss; it sends that as a menu button:
 * quality (0 miss, 1 good, 2 perfect) + 3 × the spot it hit (0 = unknown, else 1 + x + 32 z in 1/32 of the block).
 * The server checks the piece is still hot, applies it, swings the smith's arm and throws sparks there.
 */
public class ForgingMenu extends AbstractContainerMenu {
    public static final int DATA_PURITY = 0;
    public static final int DATA_TEMPERATURE = 1;
    public static final int DATA_WORK_TEMPERATURE = 2;
    public static final int DATA_MELTING_POINT = 3;
    public static final int DATA_DIFFICULTY = 4;
    public static final int DATA_HAMMER_BONUS = 5;   // thousandths
    public static final int DATA_HAS_PIECE = 6;      // 0 empty, 1 piece to forge, 2 forged item to repair
    public static final int DATA_HAMMER_SPEED = 7;   // thousandths: marker speed factor
    public static final int DATA_STREAK = 8;         // consecutive perfect strikes
    public static final int DATA_SKILL_LEVEL = 9;    // the smith's level (SmithSkill)
    public static final int DATA_SKILL_PROGRESS = 10; // towards the next level, 0..1000
    public static final int DATA_WORK = 11;          // strike points beaten into the piece so far
    public static final int DATA_WORK_NEEDED = 12;   // points that forge it (see ForgingAnvilBlockEntity.workNeeded)
    public static final int DATA_CRACKS = 13;        // missed strikes; it breaks at MAX_CRACKS
    public static final int DATA_FORGED = 14;        // 1 once the impurities are out
    public static final int DATA_CRAFT = 15;         // SmithSkill.Craft ordinal of the piece
    public static final int DATA_COUNT = 16;

    private final @Nullable ForgingAnvilBlockEntity anvil;
    /** The smith's level when the minigame opened (server side): a skilled smith's piece cools slower. */
    private final int skill;
    /** Which craft this piece belongs to (its experience and level). */
    private final SmithSkill.Craft craft;
    /** The hammer the minigame opened with: its zone and speed set the pace the server expects. */
    private final SmithHammerItem.Bonus hammerBonus;
    /** Strikes that come faster than the circles allow are cut down (see MinigameGuard). */
    private final MinigameGuard guard = new MinigameGuard();
    private final ContainerData data;

    // Client side
    public ForgingMenu(int containerId, Inventory inventory) {
        super(ModMenus.FORGING.get(), containerId);
        this.anvil = null;
        this.skill = 1;
        this.craft = SmithSkill.Craft.WEAPONS;
        this.hammerBonus = SmithHammerItem.Bonus.NONE;
        this.data = new SimpleContainerData(DATA_COUNT);
        addDataSlots(data);
    }

    // Server side
    public ForgingMenu(int containerId, Inventory inventory, ForgingAnvilBlockEntity anvil, SmithHammerItem.Bonus hammer) {
        super(ModMenus.FORGING.get(), containerId);
        this.anvil = anvil;
        this.craft = SmithSkill.Craft.ofPiece(anvil.piece());
        this.skill = SmithSkill.level(inventory.player, craft);
        this.hammerBonus = hammer;
        ServerLevel level = (ServerLevel) anvil.getLevel();
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                ItemStack piece = anvil.piece();
                return switch (index) {
                    // Repair mode (a finished forged item): purity shows durability %, temperature the nuggets carried.
                    case DATA_PURITY -> anvil.holdsForgedItem() ? anvil.durabilityPercent() : piece.getOrDefault(ModDataComponents.PURITY.get(), 0);
                    case DATA_TEMPERATURE -> anvil.holdsForgedItem() ? anvil.repairNuggets(inventory.player) : anvil.temperature(level);
                    case DATA_WORK_TEMPERATURE -> anvil.workTemperature(level);
                    case DATA_MELTING_POINT -> anvil.meltingPoint(level);
                    case DATA_DIFFICULTY -> anvil.difficulty(level);
                    case DATA_HAMMER_BONUS -> Math.round(hammer.zone() * 1000);
                    case DATA_HAMMER_SPEED -> Math.round(hammer.speed() * 1000);
                    case DATA_STREAK -> piece.getOrDefault(ModDataComponents.STREAK.get(), 0);
                    case DATA_SKILL_LEVEL -> SmithSkill.level(inventory.player, craft);
                    case DATA_SKILL_PROGRESS -> SmithSkill.progress(inventory.player, craft);
                    case DATA_CRAFT -> craft.ordinal();
                    case DATA_HAS_PIECE -> piece.isEmpty() ? 0 : anvil.holdsForgedItem() ? 2 : 1;
                    case DATA_WORK -> piece.getOrDefault(ModDataComponents.WORK.get(), 0);
                    case DATA_WORK_NEEDED -> ForgingAnvilBlockEntity.workNeeded(anvil.difficulty(level));
                    case DATA_CRACKS -> piece.getOrDefault(ModDataComponents.CRACKS.get(), 0);
                    case DATA_FORGED -> CastPieces.isForged(piece) ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {}

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };
        addDataSlots(data);
    }

    public int get(int index) {
        return data.get(index);
    }

    /** Highest button id: quality 2 on the last of the 32 × 32 spots. */
    public static final int MAX_BUTTON = 2 + 3 * (32 * 32);

    /** A strike from the client: quality + 3 × spot (see the class comment). */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (anvil == null || button < 0 || button > MAX_BUTTON || !(player.level() instanceof ServerLevel level)) {
            return button >= 0 && button <= MAX_BUTTON;
        }
        // The anvil must still be there, near, with the hammer in hand: a strike may come in before the menu closes.
        if (!stillValid(player)) return false;
        ItemStack hammer = player.getMainHandItem();
        int skill = SmithSkill.level(player, craft);
        int difficulty = anvil.difficulty(level);
        int buttonId = guard.beat(button % 3,
                MinigameTiming.anvilFastestHit(difficulty, hammerBonus.zone(), hammerBonus.speed(), skill),
                MinigameTiming.anvilPauseMillis(difficulty, skill));
        if (buttonId < 0) return true; // faster than any real strike: ignored
        int spot = button / 3;
        if (spot > 0) {
            int cell = spot - 1;
            BlockPos pos = anvil.getBlockPos();
            anvil.aimStrike(new Vec3(pos.getX() + (cell % 32 + 0.5) / 32.0, pos.getY() + 11.0 / 16.0 + 0.02, pos.getZ() + (cell / 32 + 0.5) / 32.0));
        }
        int extra = SmithHammerItem.bonus(hammer, level.registryAccess()).extraPurity() + SmithSkill.perfectBonus(skill);
        boolean critical = buttonId == 2 && skill >= 30 && !anvil.refining() && level.getRandom().nextFloat() < 0.15F; // skill level 30 perk
        if (critical) extra += FurnaceConfig.PURITY_PERFECT.get();
        boolean struck = anvil.holdsForgedItem()
                ? anvil.repairStrike(level, player, buttonId)
                : anvil.strike(level, buttonId, extra, 1F - SmithSkill.ease(skill));
        if (struck) {
            SmithSkill.addXp(player, craft, buttonId + 1); // miss +1, good +2, perfect +3: even a mistake (or a piece that breaks) teaches a little
            if (critical && !anvil.holdsForgedItem()) player.sendOverlayMessage(Component.translatable("metallurgia.skill.critical"));
            switch (anvil.lastEvent()) {
                case FORGED -> player.sendOverlayMessage(Component.translatable("metallurgia.anvil.forged")
                        .withStyle(ChatFormatting.GOLD));
                case CRACKED -> player.sendOverlayMessage(Component.translatable("metallurgia.anvil.cracked",
                        anvil.piece().getOrDefault(ModDataComponents.CRACKS.get(), 0), ForgingAnvilBlockEntity.MAX_CRACKS)
                        .withStyle(ChatFormatting.RED));
                case BROKE -> player.sendOverlayMessage(Component.translatable("metallurgia.anvil.broke")
                        .withStyle(ChatFormatting.DARK_RED));
                default -> {}
            }
        }
        if (struck && anvil.lastEvent() == ForgingAnvilBlockEntity.StrikeEvent.FORGED && player instanceof ServerPlayer serverPlayer) {
            Achievements.award(serverPlayer, "forged");
        }
        if (struck) {
            hammer.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
            // Others see the arm come down on the piece; the smith sees the hammer of the minigame instead.
            player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
        }
        anvil.aimStrike(null);
        return true;
    }

    /** Every tick while the smith works: a skilled one keeps the piece hot longer. */
    @Override
    public void broadcastChanges() {
        if (anvil != null && !anvil.holdsForgedItem()) anvil.holdHeat(SmithSkill.ease(skill));
        super.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return anvil == null || (!anvil.isRemoved() && player.distanceToSqr(Vec3.atCenterOf(anvil.getBlockPos())) < 64
                && SmithHammerItem.isHammer(player.getMainHandItem()));
    }
}
