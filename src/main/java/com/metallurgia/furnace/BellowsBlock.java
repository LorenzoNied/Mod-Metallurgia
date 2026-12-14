package com.metallurgia.furnace;

import java.util.LinkedHashSet;
import java.util.Set;

import com.metallurgia.forge.ForgeInteractions;
import com.metallurgia.forge.HearthBlockEntity;
import com.metallurgia.forge.TuyereBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Bellows: placed against a tuyere, which touches the forge hearths. Every right-click blows air into
 * every hearth joined to the tuyere: +9% heat each time (up to +30% over the fuel, by default), fading a
 * few seconds after you stop. The extra heat can crack a crucible. The top board squeezes down with each
 * pump and rises again slowly (BellowsRenderer).
 */
public class BellowsBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    /** The bellows are low (about 4 pixels). */
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);

    public BellowsBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** FACING points at the player who placed it (the nozzle points the other way, into the tuyere). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BellowsBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) blow(serverLevel, pos, player);
        return InteractionResult.SUCCESS;
    }

    /** One pump: air into every hearth behind the tuyeres it touches (by hand, or by redstone for the mechanical bellows). */
    public static void blow(ServerLevel level, BlockPos pos, @Nullable Player player) {
        level.playSound(null, pos, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.BLOCKS, 0.4F, 1.6F + level.getRandom().nextFloat() * 0.2F);
        level.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 3, 0.2, 0.1, 0.2, 0.01);
        if (level.getBlockEntity(pos) instanceof BellowsBlockEntity bellows) bellows.pump(level.getGameTime());
        Set<HearthBlockEntity> hearths = hearths(level, pos);
        if (hearths.isEmpty() && player != null) ForgeInteractions.tell(player, "metallurgia.bellows.no_tuyere");
        for (HearthBlockEntity hearth : hearths) {
            hearth.pump();
            if (hearth.isLit()) {
                BlockPos at = hearth.getBlockPos();
                level.sendParticles(ParticleTypes.FLAME, at.getX() + 0.5, at.getY() + 0.9, at.getZ() + 0.5, 2, 0.25, 0.05, 0.25, 0.02);
            }
        }
    }

    /** The hearths these bellows blow into, through the tuyeres they touch. */
    public static Set<HearthBlockEntity> hearths(Level level, BlockPos bellows) {
        Set<HearthBlockEntity> found = new LinkedHashSet<>();
        for (Direction dir : Direction.values()) {
            if (level.getBlockState(bellows.relative(dir)).getBlock() instanceof TuyereBlock) found.addAll(TuyereBlock.hearths(level, bellows.relative(dir)));
        }
        return found;
    }
}
