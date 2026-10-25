package com.metallurgia.furnace;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Bellows: placed against the outside of the furnace base. They blow air into the fire,
 * pushing the temperature above what the fuel alone reaches (up to +30% by default).
 * - Manual bellows: every right-click adds a little; the bonus fades a few seconds after you stop.
 * - Mechanical bellows: while turned by the mechanism (a water wheel or windmill, see kinetic.Kinetics) they keep the full bonus by themselves.
 * - Blower: a medieval smith's bellows (two boards and a leather bag). While turned by the mechanism
 *   it opens and closes by itself (drawn by BlowerRenderer), the fuel reaches 100% of its
 *   temperature (without one it stops at 60%) and the furnace heats up 3x faster.
 * The bonus can take the furnace above its wall limit, and then the walls crack.
 */
public class BellowsBlock extends Block implements EntityBlock, com.metallurgia.kinetic.KineticMachine {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public enum Type { MANUAL, MECHANICAL, BLOWER }

    private final Type type;

    public BellowsBlock(Properties properties, Type type) {
        super(properties);
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    public boolean isMechanical() {
        return type == Type.MECHANICAL;
    }

    /** Driven by the mechanism: the blower uses 8 SU per RPM, the mechanical bellows 4; the manual bellows are worked by hand. */
    @Override
    public int impact(BlockState state) {
        return type == Type.BLOWER ? 8 : type == Type.MECHANICAL ? 4 : 0;
    }

    /** Any side but the nozzle. */
    @Override
    public boolean acceptsFrom(BlockState state, Direction face) {
        return face != state.getValue(FACING).getOpposite();
    }

    @Override
    public void setDriven(ServerLevel level, BlockPos pos, BlockState state, boolean driven) {
        if (state.getValue(POWERED) != driven) level.setBlock(pos, state.setValue(POWERED, driven), Block.UPDATE_CLIENTS);
    }

    /** The blower: while powered, the fuel reaches its full temperature and the furnace heats 3x faster. */
    public boolean isBlower() {
        return type == Type.BLOWER;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    /** FACING points at the player who placed it; the blower's nozzle points the other way (into the furnace). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    // POWERED = turned by the mechanism (set by Kinetics), so the client knows when to animate the blower.

    /** The bellows are low (about 4 pixels, more when the blower opens). */
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    // ---- the blower is drawn (and animated) by its renderer ----

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type == Type.BLOWER ? new BlowerBlockEntity(pos, state) : null;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return type == Type.BLOWER ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    /** A puff of air from the nozzle now and then while the blower works. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (type != Type.BLOWER || !state.getValue(POWERED) || random.nextInt(3) != 0) return;
        Direction nozzle = state.getValue(FACING).getOpposite();
        double x = pos.getX() + 0.5 + nozzle.getStepX() * 0.55, z = pos.getZ() + 0.5 + nozzle.getStepZ() * 0.55;
        level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 0.2, z, nozzle.getStepX() * 0.05, 0.01, nozzle.getStepZ() * 0.05);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (type != Type.MANUAL) {
            return InteractionResult.PASS; // turned by the mechanism, not by hand
        }
        if (level instanceof ServerLevel serverLevel) {
            FurnaceControllerBlockEntity furnace = FurnaceControllerBlockEntity.findForBellows(serverLevel, pos);
            level.playSound(null, pos, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.BLOCKS, 0.4F, 1.6F + level.getRandom().nextFloat() * 0.2F);
            serverLevel.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 3, 0.2, 0.1, 0.2, 0.01);
            if (furnace != null) {
                furnace.pump();
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Holds nothing: it only gives the blower a renderer. */
    public static class BlowerBlockEntity extends BlockEntity {
        public BlowerBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.BLOWER.get(), pos, state);
        }
    }
}
