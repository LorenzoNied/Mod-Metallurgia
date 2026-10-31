package com.metallurgia.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * Molten metal placed in the world. It behaves like vanilla lava (the code below
 * follows net.minecraft.world.level.material.LavaFluid): spreads slowly (faster in
 * the Nether), sets entities on fire, can ignite flammable blocks nearby, pops
 * particles, and turns water below it into stone.
 *
 * Like every fluid, it exists in two versions: Source (a full block, what a bucket
 * places) and Flowing (the spreading part, with a LEVEL from 1 to 8).
 */
public abstract class MoltenMetalFluid extends FlowingFluid {
    protected final MoltenMetal molten;

    protected MoltenMetalFluid(MoltenMetal molten) {
        this.molten = molten;
    }

    // ---- which fluid, block and bucket belong together ----

    @Override
    public Fluid getFlowing() {
        return molten.flowing.get();
    }

    @Override
    public Fluid getSource() {
        return molten.source.get();
    }

    @Override
    public Item getBucket() {
        return molten.bucket.get();
    }

    @Override
    public BlockState createLegacyBlock(FluidState state) {
        return molten.block.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    @Override
    public boolean isSame(Fluid other) {
        return other == molten.source.get() || other == molten.flowing.get();
    }

    // Metal does not make new sources by itself (like lava in the Overworld).
    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    protected float getExplosionResistance() {
        return 100.0F;
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL_LAVA);
    }

    // ---- spreading: same numbers as lava ----

    private static boolean isFastLava(LevelReader level) {
        return level.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA);
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return isFastLava(level) ? 4 : 2;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return isFastLava(level) ? 1 : 2;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return isFastLava(level) ? 10 : 30;
    }

    // Water may flow into thin molten metal (where the interaction then makes stone/cobblestone).
    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid other, Direction direction) {
        return state.getHeight(level, pos) >= 0.44444445F && other.defaultFluidState().is(FluidTags.WATER);
    }

    // Flowing down onto water: the water becomes stone and the metal is lost.
    @Override
    protected void spreadTo(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState target) {
        if (direction == Direction.DOWN && level.getFluidState(pos).is(FluidTags.WATER)) {
            if (state.getBlock() instanceof LiquidBlock) {
                level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
            }
            fizz(level, pos);
            return;
        }
        super.spreadTo(level, pos, state, direction, target);
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        fizz(level, pos);
    }

    private static void fizz(LevelAccessor level, BlockPos pos) {
        level.levelEvent(1501, pos, 0); // the "lava extinguished" sound and smoke
    }

    // ---- burning ----

    @Override
    protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier) {
        effectApplier.apply(InsideBlockEffectType.CLEAR_FREEZE);
        effectApplier.apply(InsideBlockEffectType.LAVA_IGNITE);
        effectApplier.runAfter(InsideBlockEffectType.LAVA_IGNITE, Entity::lavaHurt);
    }

    @Override
    protected boolean isRandomlyTicking() {
        return true;
    }

    /** Now and then, tries to light fire on flammable blocks around (exactly like lava). */
    @Override
    public void randomTick(ServerLevel level, BlockPos pos, FluidState fluidState, RandomSource random) {
        if (!level.canSpreadFireAround(pos)) {
            return;
        }
        int passes = random.nextInt(3);
        if (passes > 0) {
            BlockPos testPos = pos;
            for (int pass = 0; pass < passes; pass++) {
                testPos = testPos.offset(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
                if (!level.isLoaded(testPos)) {
                    return;
                }
                BlockState blockState = level.getBlockState(testPos);
                if (blockState.isAir()) {
                    if (hasFlammableNeighbours(level, testPos)) {
                        level.setBlockAndUpdate(testPos, BaseFireBlock.getState(level, testPos));
                        return;
                    }
                } else if (blockState.is(BlockTags.BLOCKS_LAVA_FIRE_SPREAD)) {
                    return;
                }
            }
        } else {
            for (int i = 0; i < 3; i++) {
                BlockPos testPos = pos.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                if (!level.isLoaded(testPos)) {
                    return;
                }
                if (level.isEmptyBlock(testPos.above()) && isFlammable(level, testPos, Direction.UP)) {
                    level.setBlockAndUpdate(testPos.above(), BaseFireBlock.getState(level, testPos));
                }
            }
        }
    }

    private static boolean hasFlammableNeighbours(LevelReader level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (isFlammable(level, pos.relative(direction), direction.getOpposite())) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("deprecation") // the same loaded-chunk check vanilla lava makes (LavaFluid.isFlammable)
    private static boolean isFlammable(LevelReader level, BlockPos pos, Direction face) {
        if (level.isInsideBuildHeight(pos.getY()) && !level.hasChunkAt(pos)) {
            return false;
        }
        return level.getBlockState(pos).ignitedByLava();
    }

    // ---- client-side effects (particles and sounds) ----

    @Override
    public void animateTick(Level level, BlockPos pos, FluidState fluidState, RandomSource random) {
        BlockPos above = pos.above();
        if (level.getBlockState(above).isAir() && !level.getBlockState(above).isSolidRender()) {
            if (random.nextInt(100) == 0) {
                double x = pos.getX() + random.nextDouble();
                double y = pos.getY() + 1.0;
                double z = pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.LAVA, x, y, z, 0.0, 0.0, 0.0);
                level.playLocalSound(x, y, z, SoundEvents.LAVA_POP, SoundSource.AMBIENT,
                        0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
            }
            if (random.nextInt(200) == 0) {
                level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.LAVA_AMBIENT, SoundSource.AMBIENT,
                        0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
            }
        }
    }

    @Override
    public @Nullable ParticleOptions getDripParticle() {
        return ParticleTypes.DRIPPING_LAVA;
    }

    // ---- the two versions ----

    public static class Source extends MoltenMetalFluid {
        public Source(MoltenMetal molten) {
            super(molten);
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }

    public static class Flowing extends MoltenMetalFluid {
        public Flowing(MoltenMetal molten) {
            super(molten);
            registerDefaultState(getStateDefinition().any().setValue(LEVEL, 7));
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }
}
