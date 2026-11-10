package com.metallurgia.forging;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The smithing bench, now hands-on (see {@link SmithingBenchBlockEntity}):
 * - Right-click with a part (blade, guard, leather, sticks...): lays it on the bench.
 * - Right-click with the smith's hammer: opens the assembly minigame, on the bench itself.
 * - Right-click with an empty hand: takes the last part back; sneaking: takes them all.
 */
public class SmithingBenchBlock extends BaseEntityBlock {
    private final BenchStation station;

    public SmithingBenchBlock(Properties properties) {
        this(properties, BenchStation.WEAPONS);
    }

    /** archery = the Archery Bench (bows and crossbows), else the Weapon and Tool Bench. */
    public SmithingBenchBlock(Properties properties, boolean archery) {
        this(properties, archery ? BenchStation.ARCHERY : BenchStation.WEAPONS);
    }

    public SmithingBenchBlock(Properties properties, BenchStation station) {
        super(properties);
        this.station = station;
    }

    public boolean archery() {
        return station == BenchStation.ARCHERY;
    }

    /** Which recipes this bench puts together. */
    public BenchStation station() {
        return station;
    }

    /** The hammer on a bench with parts: the assembly minigame (or what is missing). */
    protected static void openAssembly(ServerLevel level, Player player, SmithingBenchBlockEntity bench, BenchStation station) {
        ItemStack preview = bench.result(player);
        net.minecraft.network.chat.Component fusion = preview == null ? Fusions.benchProblem(bench.parts(), level.registryAccess()) : null;
        BenchStation other = preview == null ? bench.otherStation() : null;
        if (fusion != null) {
            player.sendOverlayMessage(fusion.copy().withStyle(net.minecraft.ChatFormatting.RED));
        } else if (other != null) {
            player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.bench.other_station",
                    net.minecraft.network.chat.Component.translatable(other.blockKey())).withStyle(net.minecraft.ChatFormatting.YELLOW));
        } else if (preview == null) {
            player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.bench.not_ready").withStyle(net.minecraft.ChatFormatting.RED));
        } else if (!SmithSkill.canWork(player, SmithSkill.Craft.of(station), preview.get(com.metallurgia.registry.ModDataComponents.CAST_METAL.get()))) {
            player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.skill.too_low",
                    SmithSkill.requiredLevel(preview.get(com.metallurgia.registry.ModDataComponents.CAST_METAL.get()))).withStyle(net.minecraft.ChatFormatting.RED));
        } else {
            String title = switch (station) {
                case WEAPONS -> "container.metallurgia.smithing_bench";
                case ARMOR -> "container.metallurgia.armor_bench";
                case ARCHERY -> "container.metallurgia.archery_bench";
            };
            player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) -> new WeaponBenchMenu(id, inventory, bench),
                    net.minecraft.network.chat.Component.translatable(title)));
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmithingBenchBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return null; // no rhythm any more: every bench assembles in the minigame
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof SmithingBenchBlockEntity bench)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level instanceof ServerLevel server) {
            if (SmithHammerItem.isHammer(stack) && !bench.parts().isEmpty()) {
                openAssembly(server, player, bench, station);
            } else {
                boolean rough = stack.is(com.metallurgia.registry.ModItems.CAST_PIECE.get()) && !com.metallurgia.casting.CastPieces.isForged(stack);
                if (bench.addPart(player.isCreative() ? stack.copy() : stack)) {
                    level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.2F);
                    ItemStack preview = bench.result(player);
                    BenchStation other = preview == null ? bench.otherStation() : null;
                    if (preview != null) player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.bench.ready", preview.getHoverName()));
                    else if (other != null) player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.bench.other_station",
                            net.minecraft.network.chat.Component.translatable(other.blockKey())).withStyle(net.minecraft.ChatFormatting.YELLOW));
                    else if (com.metallurgia.forging.Fusions.benchProblem(bench.parts(), server.registryAccess()) instanceof net.minecraft.network.chat.Component fusion)
                        player.sendOverlayMessage(fusion.copy().withStyle(net.minecraft.ChatFormatting.YELLOW));
                    else if (rough) player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("metallurgia.bench.rough")
                            .withStyle(net.minecraft.ChatFormatting.YELLOW));
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SmithingBenchBlockEntity bench) || bench.parts().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                while (!bench.parts().isEmpty()) player.getInventory().placeItemBackInInventory(bench.takeLast(), Prediction.SERVER_ONLY);
            } else {
                player.getInventory().placeItemBackInInventory(bench.takeLast(), Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
