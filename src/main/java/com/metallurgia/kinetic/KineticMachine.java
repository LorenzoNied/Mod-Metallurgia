package com.metallurgia.kinetic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** A block the mechanism can drive (bellows, blower, crusher, mechanical hammer). See {@link Kinetics}. */
public interface KineticMachine {
    /** Stress it puts on the network per RPM (0 = it is not driven, e.g. the manual bellows). */
    int impact(BlockState state);

    /** Whether a shaft (or other part) touching this face can drive it. */
    default boolean acceptsFrom(BlockState state, Direction face) {
        return true;
    }

    /** Called when it starts or stops being driven. */
    default void setDriven(ServerLevel level, BlockPos pos, BlockState state, boolean driven) {
    }
}
