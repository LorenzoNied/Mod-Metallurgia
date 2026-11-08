package com.metallurgia.furnace;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

/**
 * Mechanical bellows: like the bellows (against a tuyere), but iron-bound and driven by redstone. While powered it
 * pumps by itself once a second, which keeps the forge at the full bellows bonus. It still pumps by hand too.
 */
public class MechanicalBellowsBlock extends BellowsBlock {
    /** Ticks between two pumps while powered. */
    public static final int PUMP_TICKS = 20;

    public MechanicalBellowsBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && level.hasNeighborSignal(pos)) level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, orientation, movedByPiston);
        if (!level.isClientSide() && level.hasNeighborSignal(pos) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    /** One pump, then the next one a second later while the signal lasts. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.hasNeighborSignal(pos)) return;
        blow(level, pos, null);
        level.scheduleTick(pos, this, PUMP_TICKS);
    }
}
