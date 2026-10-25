package com.metallurgia.kinetic;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A part of the mechanism (like the Create mod): water wheels and windmills make rotation, shafts,
 * cogwheels and gearboxes carry it, and the clutch (a lever) cuts it. See {@link Kinetics}.
 * - Sneak + right-click with an empty hand: shows the speed and the load of the network.
 * - Clutch: right-click flips its lever (locked = the rotation stops there); redstone also locks it.
 */
public class KineticBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    /** Clutch only: the lever is down and the rotation does not pass. */
    public static final BooleanProperty LOCKED = BooleanProperty.create("locked");

    public enum Kind {
        SHAFT("shaft"), COGWHEEL("cogwheel"), LARGE_COGWHEEL("large_cogwheel"), GEARBOX("gearbox"), CLUTCH("clutch"),
        WATER_WHEEL("water_wheel"), WINDMILL("windmill");

        public final String id;

        Kind(String id) {
            this.id = id;
        }

        /** Drawn turning by KineticRenderer (the gearbox and the clutch are still boxes). */
        public boolean spins() {
            return this != GEARBOX && this != CLUTCH;
        }

        /** Water wheels and windmills turn on a horizontal axis. */
        public boolean horizontalOnly() {
            return this == WATER_WHEEL || this == WINDMILL;
        }
    }

    private final Kind kind;

    public KineticBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(LOCKED, false));
    }

    public Kind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, LOCKED);
    }

    /** The axis points at the face you clicked (wheels: always horizontal, across your view for the windmill). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction.Axis axis = context.getClickedFace().getAxis();
        if (kind.horizontalOnly() && axis.isVertical()) axis = context.getHorizontalDirection().getAxis();
        return defaultBlockState().setValue(AXIS, axis);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (kind) {
            case SHAFT -> along(state, 6, 10);
            case COGWHEEL -> along(state, 2, 14);
            case GEARBOX, CLUTCH, LARGE_COGWHEEL, WATER_WHEEL, WINDMILL -> Block.box(0, 0, 0, 16, 16, 16);
        };
    }

    /** A box of this width around the axis, through the whole block along it. */
    private static VoxelShape along(BlockState state, double from, double to) {
        return switch (state.getValue(AXIS)) {
            case X -> Block.box(0, from, from, 16, to, to);
            case Y -> Block.box(from, 0, from, to, 16, to);
            case Z -> Block.box(from, from, 0, to, to, 16);
        };
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return kind.spins() ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KineticBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.KINETIC.get(), KineticBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KineticBlockEntity kinetic) player.sendOverlayMessage(kinetic.describe());
            return InteractionResult.SUCCESS;
        }
        if (kind == Kind.CLUTCH) {
            if (!level.isClientSide()) {
                boolean locked = !state.getValue(LOCKED);
                level.setBlock(pos, state.setValue(LOCKED, locked), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, locked ? 0.6F : 0.5F);
                player.sendOverlayMessage(Component.translatable(locked ? "kinetic.metallurgia.clutch.locked" : "kinetic.metallurgia.clutch.free"));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    /** A redstone signal also locks the clutch. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        if (kind != Kind.CLUTCH || !(level instanceof ServerLevel)) return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered && !state.getValue(LOCKED)) level.setBlock(pos, state.setValue(LOCKED, true), Block.UPDATE_ALL);
    }
}
