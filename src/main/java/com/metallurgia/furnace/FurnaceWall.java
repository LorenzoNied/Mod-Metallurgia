package com.metallurgia.furnace;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

/**
 * Data attached to a block (data map "metallurgia:furnace_wall") saying it can be
 * used as a furnace wall. File: data/metallurgia/data_maps/block/furnace_wall.json.
 * New wall materials (phase 8) are just new entries in that file.
 *
 * @param level          furnace level this material gives (1 to 5); the furnace uses the weakest wall
 * @param maxTemperature above this temperature (°C) the walls start to crack
 * @param cracksInto     the block it turns into when it cracks; empty = it breaks instead
 */
public record FurnaceWall(int level, int maxTemperature, Optional<Holder<Block>> cracksInto) {
    public static final Codec<FurnaceWall> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 5).fieldOf("level").forGetter(FurnaceWall::level),
            Codec.intRange(0, 10000).fieldOf("max_temperature").forGetter(FurnaceWall::maxTemperature),
            BuiltInRegistries.BLOCK.holderByNameCodec().optionalFieldOf("cracks_into").forGetter(FurnaceWall::cracksInto)
    ).apply(instance, FurnaceWall::new));
}
