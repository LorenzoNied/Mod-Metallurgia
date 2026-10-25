package com.metallurgia.kinetic;

import com.metallurgia.forging.ForgingAnvilBlockEntity;
import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The mechanical hammer (a trip hammer): placed right on top of a forging anvil and turned by the
 * mechanism from a side (8 SU per RPM), it strikes the hot piece on the anvil by itself, once a
 * second at 16 RPM. Its strikes are always "good" (+3 purity): only a smith by hand hits perfect.
 */
public class MechanicalHammerBlock extends BaseEntityBlock implements KineticMachine {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public MechanicalHammerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public int impact(BlockState state) {
        return 8;
    }

    @Override
    public boolean acceptsFrom(BlockState state, Direction face) {
        return face.getAxis().isHorizontal();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.MECHANICAL_HAMMER.get(), Entity::serverTick);
    }

    /** Counts the time between strikes. */
    public static class Entity extends BlockEntity {
        private int timer;

        public Entity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.MECHANICAL_HAMMER.get(), pos, state);
        }

        public static void serverTick(Level level, BlockPos pos, BlockState state, Entity hammer) {
            float speed = Kinetics.machineSpeed(level, pos);
            if (speed <= 0 || !(level.getBlockEntity(pos.below()) instanceof ForgingAnvilBlockEntity anvil)) return;
            if (++hammer.timer < Math.max(5, Math.round(320 / speed))) return; // 16 RPM = a strike every 20 ticks
            hammer.timer = 0;
            ServerLevel server = (ServerLevel) level;
            if (anvil.canStrike(server)) anvil.strike(server, 1, 0);
        }
    }
}
