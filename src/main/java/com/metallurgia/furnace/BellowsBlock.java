package com.metallurgia.furnace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Bellows: placed against the outside of the furnace base. They blow air into the fire,
 * pushing the temperature above what the fuel alone reaches (up to +30% by default).
 * - Manual bellows: every right-click adds a little; the bonus fades a few seconds after you stop.
 * - Mechanical bellows: while powered by redstone they keep the full bonus by themselves.
 * - Blower: while powered by redstone the fuel reaches 100% of its temperature (without one it
 *   stops at 60%) and the furnace heats up 3x faster. It does not add the bonus above 100%.
 * The bonus can take the furnace above its wall limit, and then the walls crack.
 */
public class BellowsBlock extends Block {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public enum Type { MANUAL, MECHANICAL, BLOWER }

    private final Type type;

    public BellowsBlock(Properties properties, Type type) {
        super(properties);
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public boolean isMechanical() {
        return type == Type.MECHANICAL;
    }

    /** The blower: while powered, the fuel reaches its full temperature and the furnace heats 3x faster. */
    public boolean isBlower() {
        return type == Type.BLOWER;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (type != Type.MANUAL) {
            return InteractionResult.PASS; // powered by redstone, not by hand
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
}
