package com.metallurgia.forging;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The Weapon and Tool Bench, and the Armor Bench (same table, its own recipes and minigame): two blocks wide. The FOOT half (where it was placed) keeps the
 * parts; the HEAD half, to the smith's right, only passes clicks on to it.
 * - Right-click with a part (blade, guard, grip, handle...): lays it on the bench.
 * - Right-click with the smith's hammer once the parts make something: opens the assembly minigame
 *   ({@link WeaponBenchMenu}): fit every part on its outline, then drive the pins in on time.
 * - Right-click with an empty hand: takes the last part back; sneaking: takes them all.
 */
public class WeaponBenchBlock extends SmithingBenchBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    public WeaponBenchBlock(Properties properties) {
        this(properties, BenchStation.WEAPONS);
    }

    public WeaponBenchBlock(Properties properties, BenchStation station) {
        super(properties, station);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, BedPart.FOOT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    /** From the FOOT half, where the HEAD half is: to the right of a smith standing at the front. */
    public static Direction toHead(BlockState state) {
        return state.getValue(FACING).getCounterClockWise();
    }

    /** The half that holds the parts. */
    public static BlockPos main(BlockState state, BlockPos pos) {
        return state.getValue(PART) == BedPart.HEAD ? pos.relative(toHead(state).getOpposite()) : pos;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos head = context.getClickedPos().relative(facing.getCounterClockWise());
        Level level = context.getLevel();
        if (!level.getBlockState(head).canBeReplaced(context) || !level.getWorldBorder().isWithinBounds(head)) return null;
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            level.setBlock(pos.relative(toHead(state)), state.setValue(PART, BedPart.HEAD), Block.UPDATE_ALL);
        }
    }

    /** A lone HEAD half goes away with its partner; a FOOT half can stand alone (benches from before it was two blocks wide). */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (state.getValue(PART) == BedPart.HEAD && direction == toHead(state).getOpposite()
                && !(neighbor.is(this) && neighbor.getValue(PART) == BedPart.FOOT)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    /** Breaking the HEAD half breaks the bench: the FOOT half drops the item (only it has loot) and its parts. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && state.getValue(PART) == BedPart.HEAD) {
            BlockPos foot = main(state, pos);
            if (level.getBlockState(foot).is(this)) level.destroyBlock(foot, !player.isCreative(), player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == BedPart.FOOT ? super.newBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return null; // no rhythm here: the assembly is a minigame on screen
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        BlockPos main = main(state, pos);
        if (!(level.getBlockEntity(main) instanceof SmithingBenchBlockEntity bench)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (SmithHammerItem.isHammer(stack) && !bench.parts().isEmpty()) {
            if (level instanceof ServerLevel) {
                ItemStack preview = bench.result(player);
                Component fusion = preview == null ? Fusions.benchProblem(bench.parts(), level.registryAccess()) : null;
                if (fusion != null) {
                    player.sendOverlayMessage(fusion.copy().withStyle(ChatFormatting.RED));
                } else if (preview == null) {
                    player.sendOverlayMessage(Component.translatable("metallurgia.bench.not_ready").withStyle(ChatFormatting.RED));
                } else if (!SmithSkill.canWork(player, preview.get(com.metallurgia.registry.ModDataComponents.CAST_METAL.get()))) {
                    player.sendOverlayMessage(Component.translatable("metallurgia.skill.too_low", SmithSkill.requiredLevel(preview.get(com.metallurgia.registry.ModDataComponents.CAST_METAL.get()))).withStyle(ChatFormatting.RED));
                } else {
                    player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new WeaponBenchMenu(id, inventory, bench),
                            Component.translatable(station() == BenchStation.ARMOR ? "container.metallurgia.armor_bench" : "container.metallurgia.smithing_bench")));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, level.getBlockState(main), level, main, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos main = main(state, pos);
        return super.useWithoutItem(level.getBlockState(main), level, main, player, hit);
    }
}
