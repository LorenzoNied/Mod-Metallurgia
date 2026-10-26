package com.metallurgia.forge;

import com.metallurgia.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The pulley: fixed under the ceiling over a 3x3 bed of hearths. Click it with a grill to hang the grill
 * right under it (its chain is drawn, not built of blocks); click it with an iron chain after clicking a
 * crank with one to link that crank to it (up to 8 blocks away), so the crank can stay low on a wall.
 */
public class PulleyBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(3, 6, 3, 13, 16, 13);

    public PulleyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.FORGE_GRILL.get())) {
            if (level instanceof ServerLevel server) {
                // The row of crucibles runs across the player's view.
                Direction.Axis axis = player.getDirection().getClockWise().getAxis();
                String problem = Grills.hang(server, pos, axis);
                if (problem != null) ForgeInteractions.tell(player, problem);
                else if (!player.isCreative()) stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.IRON_CHAIN)) {
            if (level instanceof ServerLevel server) CrankLinks.finish(server, player, stack, pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
}
