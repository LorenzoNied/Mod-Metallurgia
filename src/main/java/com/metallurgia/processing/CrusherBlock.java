package com.metallurgia.processing;

import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * The ore crusher.
 * - Right-click with raw ore: puts it in (a whole stack at most).
 * - Right-click with an empty hand: turns the crank (4 turns = 1 raw ore crushed into 2).
 * - Turned by the mechanism (a shaft on one of its sides, 6 SU per RPM): turns by itself, faster at higher speed.
 */
public class CrusherBlock extends BaseEntityBlock implements com.metallurgia.kinetic.KineticMachine {
    public CrusherBlock(Properties properties) {
        super(properties);
    }

    @Override
    public int impact(BlockState state) {
        return 6;
    }

    /** From the sides (ore goes in on top, crushed ore comes out below). */
    @Override
    public boolean acceptsFrom(BlockState state, net.minecraft.core.Direction face) {
        return face.getAxis().isHorizontal();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrusherBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.CRUSHER.get(), CrusherBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (Crushing.rawMetal(stack) == null || !(level.getBlockEntity(pos) instanceof CrusherBlockEntity crusher)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) crusher.insert(stack);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CrusherBlockEntity crusher)) return InteractionResult.PASS;
        if (level instanceof ServerLevel serverLevel && !crusher.turn(serverLevel)) {
            player.sendOverlayMessage(Component.translatable("metallurgia.crusher.empty").withStyle(ChatFormatting.RED));
        }
        return InteractionResult.SUCCESS;
    }
}
