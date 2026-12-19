package com.metallurgia.forging.station;


import com.metallurgia.casting.CastPieces;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.item.SmithHammerItem;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

/**
 * The smithing bench, now hands-on (see {@link SmithingBenchBlockEntity}):
 * - Right-click with a part (blade, guard, leather, sticks...): lays it on the bench.
 * - Right-click with the smith's hammer: opens the assembly minigame, on the bench itself.
 * - Right-click with an empty hand: takes the last part back; sneaking: takes them all.
 */
public class SmithingBenchBlock extends BaseEntityBlock {
    /** While the assembly minigame is played on it, the tools lying on top are put aside (the model without them). */
    public static final BooleanProperty WORKING = BooleanProperty.create("working");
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
        registerDefaultState(stateDefinition.any().setValue(WORKING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WORKING);
    }

    /** Puts the tools on top of this bench (both halves of a two-block one) aside, or back. */
    public static void setWorking(Level level, BlockPos main, boolean working) {
        BlockState state = level.getBlockState(main);
        if (!(state.getBlock() instanceof SmithingBenchBlock) || !state.hasProperty(WORKING)) return;
        if (state.getValue(WORKING) != working) level.setBlock(main, state.setValue(WORKING, working), Block.UPDATE_CLIENTS);
        if (state.getBlock() instanceof WeaponBenchBlock) {
            BlockPos head = main.relative(WeaponBenchBlock.toHead(state));
            BlockState other = level.getBlockState(head);
            if (other.is(state.getBlock()) && other.getValue(WORKING) != working) level.setBlock(head, other.setValue(WORKING, working), Block.UPDATE_CLIENTS);
        }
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
        Component fusion = preview == null ? Fusions.benchProblem(bench.parts(), level.registryAccess()) : null;
        BenchStation other = preview == null ? bench.otherStation() : null;
        if (fusion != null) {
            player.sendOverlayMessage(fusion.copy().withStyle(ChatFormatting.RED));
        } else if (other != null) {
            player.sendOverlayMessage(Component.translatable("metallurgia.bench.other_station",
                    Component.translatable(other.blockKey())).withStyle(ChatFormatting.YELLOW));
        } else if (preview == null) {
            player.sendOverlayMessage(Component.translatable("metallurgia.bench.not_ready").withStyle(ChatFormatting.RED));
        } else if (!SmithSkill.canWork(player, SmithSkill.Craft.of(station), preview.get(ModDataComponents.CAST_METAL.get()))) {
            player.sendOverlayMessage(Component.translatable("metallurgia.skill.too_low",
                    SmithSkill.requiredLevel(preview.get(ModDataComponents.CAST_METAL.get()))).withStyle(ChatFormatting.RED));
        } else {
            String title = switch (station) {
                case WEAPONS -> "container.metallurgia.smithing_bench";
                case ARMOR -> "container.metallurgia.armor_bench";
                case ARCHERY -> "container.metallurgia.archery_bench";
            };
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new WeaponBenchMenu(id, inventory, bench),
                    Component.translatable(title)));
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
                boolean rough = stack.is(ModItems.CAST_PIECE.get()) && !CastPieces.isForged(stack);
                if (bench.addPart(player.isCreative() ? stack.copy() : stack)) {
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 1.2F);
                    ItemStack preview = bench.result(player);
                    BenchStation other = preview == null ? bench.otherStation() : null;
                    if (preview != null) player.sendOverlayMessage(Component.translatable("metallurgia.bench.ready", preview.getHoverName()));
                    else if (other != null) player.sendOverlayMessage(Component.translatable("metallurgia.bench.other_station",
                            Component.translatable(other.blockKey())).withStyle(ChatFormatting.YELLOW));
                    else if (Fusions.benchProblem(bench.parts(), server.registryAccess()) instanceof Component fusion)
                        player.sendOverlayMessage(fusion.copy().withStyle(ChatFormatting.YELLOW));
                    else if (rough) player.sendOverlayMessage(Component.translatable("metallurgia.bench.rough")
                            .withStyle(ChatFormatting.YELLOW));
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
