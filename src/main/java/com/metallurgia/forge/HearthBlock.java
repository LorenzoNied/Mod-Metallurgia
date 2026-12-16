package com.metallurgia.forge;

import com.metallurgia.casting.HotPieceItem;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.registry.ModBlockEntities;
import com.metallurgia.registry.ModDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The forge hearth: a stone bed where fuel burns (up to 8 pieces, piled up). It is the floor of every forge:
 * - alone (1x1): a small crucible goes on the embers;
 * - 8 around a heating slab (3x3): the slab takes crucibles of any size and pieces to reheat;
 * - 9 in a 3x3: they join into one bed ({@link ForgeBeds}) with one pile of up to 64 pieces heaped in the
 *   middle and a crucible of any size on it; the grill can hang over it on a chain, closer = hotter. A grill
 *   lowered onto the bed covers it: crucibles and pieces then go on the grill.
 * Instead of a crucible, cast pieces lie on the embers to be reheated (one on a lone hearth, three in a bed).
 * Click with fuel to add a piece (sneaking: as many as fit), with flint and steel or a fire charge
 * to light it (the fire spreads to the hearths it touches), with a shovel to clear the ash, with water
 * to put it out; an empty hand takes back fuel that is not burning. It glows with its heat.
 */
public class HearthBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** 0 cold, 1 dark red, 2 red, 3 orange, 4 yellow, 5 white, 6 blue-white (see {@link HeatColor#step}). */
    public static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, 6);
    /** Alone, or which of the nine places of a 3x3 bed (set by {@link ForgeBeds}). */
    public static final EnumProperty<BedPart> PART = EnumProperty.create("part", BedPart.class);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);
    private static final int[] LIGHT = {0, 6, 8, 10, 12, 14, 15};

    /** A netherite hearth: heats 10x faster, cools 10x slower and takes lava (see HearthBlockEntity#isNetherite). */
    private final boolean netherite;

    public HearthBlock(Properties properties) {
        this(properties, false);
    }

    public HearthBlock(Properties properties, boolean netherite) {
        super(properties);
        this.netherite = netherite;
        registerDefaultState(stateDefinition.any().setValue(LIT, false).setValue(HEAT, 0).setValue(PART, BedPart.SINGLE));
    }

    public boolean netherite() {
        return netherite;
    }

    public static final int LIT_LIGHT = 12;

    public static int light(BlockState state) {
        int light = LIGHT[state.getValue(HEAT)];
        return state.getValue(LIT) ? Math.max(LIT_LIGHT, light) : light; // a lit fire lights the room at once; the heat takes it to 15
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, HEAT, PART);
    }

    /** A new hearth: next tick, see whether it completes (or joins) a 3x3 bed. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this) && !level.isClientSide()) level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ForgeBeds.update(level, pos);
    }

    /** A hearth gone: the bed it was part of comes apart. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        ForgeBeds.update(level, pos);
    }

    /** The grill a click on this bed really goes to: lowered right onto it (it covers the floor), or hanging over a bare bed, holding something, with the look passing through it. */
    static @Nullable GrillBlockEntity grillFor(Level level, HearthBlockEntity hearth, Player player) {
        if (!hearth.isBedCenter()) return null;
        for (int d = 1; d <= ForgeHeat.GRILL_RANGE; d++) {
            BlockPos above = hearth.getBlockPos().above(d);
            if (level.getBlockEntity(above) instanceof GrillBlockEntity grill) {
                return d == 1 || !grill.isEmpty() && hearth.crucible().isEmpty() && hearth.pieces().isEmpty() && grill.crossedBy(player.getEyePosition(), player.getViewVector(1F)) ? grill : null;
            }
            if (!level.getBlockState(above).isAir()) return null;
        }
        return null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HearthBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.FORGE_HEARTH.get(), HearthBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof HearthBlockEntity clicked)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        // Any part of a bed works the bed: the pile and the crucible are in its middle.
        HearthBlockEntity hearth = clicked.master();
        pos = hearth.getBlockPos();
        GrillBlockEntity grill = grillFor(level, hearth, player);
        if (grill != null && (Crucibles.isCrucible(stack) || TongsItem.isTongs(stack) || ForgeInteractions.mightMelt(stack) && ModDataMaps.fuel(stack) == null // coal on the forge is fuel
                || Reheat.canReheat(stack) && grill.getBlockPos().getY() - pos.getY() <= 2 // higher up the grill gives no heat
                || ForgeInteractions.isWater(stack) && grill.hasCrucible())) {
            return GrillBlock.interact(grill, stack, level, player, hand);
        }
        // A cast piece to reheat, where the crucible would go (never both).
        if (Reheat.canReheat(stack)) {
            if (!level.isClientSide()) {
                if (!hearth.crucible().isEmpty()) ForgeInteractions.tell(player, "metallurgia.hearth.crucible_there");
                else if (hearth.addPiece(stack.copyWithCount(1))) {
                    if (!player.isCreative()) stack.shrink(1);
                    level.playSound(null, pos, SoundEvents.CHAIN.placeSound().get().value(), SoundSource.BLOCKS, 0.6F, 1.3F);
                } else ForgeInteractions.tell(player, "metallurgia.hearth.pieces_full");
            }
            return InteractionResult.SUCCESS;
        }
        if (!hearth.pieces().isEmpty() && (Crucibles.isCrucible(stack) || TongsItem.isTongs(stack) && !TongsItem.heldCrucible(stack).isEmpty())) {
            ForgeInteractions.tell(player, "metallurgia.hearth.pieces_there");
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.LAVA_BUCKET)) { // lava: only a netherite forge takes it (a bed: all nine of netherite)
            if (!level.isClientSide()) {
                if (!hearth.isNetherite()) ForgeInteractions.tell(player, "metallurgia.hearth.lava_netherite");
                else if (hearth.addFuel(new ItemStack(Items.LAVA_BUCKET))) {
                    if (!player.isCreative()) player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                    hearth.ignite();
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
                } else ForgeInteractions.tell(player, "metallurgia.hearth.full");
            }
            return InteractionResult.SUCCESS;
        }
        if (ModDataMaps.fuel(stack) != null) {
            if (!level.isClientSide()) {
                int added = 0;
                do {
                    if (!hearth.addFuel(stack.copyWithCount(1))) break;
                    if (!player.isCreative()) stack.shrink(1);
                    added++;
                } while (player.isSecondaryUseActive() && !stack.isEmpty());
                if (added > 0) level.playSound(null, pos, SoundEvents.STONE.placeSound().get().value(), SoundSource.BLOCKS, 0.6F, 1.4F);
                else ForgeInteractions.tell(player, "metallurgia.hearth.full");
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
            if (level instanceof ServerLevel server) {
                if (hearth.light(server)) {
                    if (stack.is(Items.FLINT_AND_STEEL)) stack.hurtAndBreak(1, player, hand);
                    else if (!player.isCreative()) stack.shrink(1);
                    level.playSound(null, pos, stack.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                } else {
                    ForgeInteractions.tell(player, "metallurgia.hearth.no_fuel");
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ItemTags.SHOVELS) && hearth.ash() > 0) {
            if (!level.isClientSide()) {
                hearth.clearAsh();
                level.playSound(null, pos, SoundEvents.SAND.breakSound().get().value(), SoundSource.BLOCKS, 0.8F, 1.2F);
                ((ServerLevel) level).sendParticles(ParticleTypes.ASH, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.02);
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult crucible = ForgeInteractions.useItem(hearth, stack, level, pos, player, hand);
        if (crucible != null) return crucible;
        if (hearth.isBedCenter() && Crucibles.isCrucible(stack)) {
            ForgeInteractions.tell(player, "metallurgia.hearth.crucible_taken"); // one crucible, in the middle
            return InteractionResult.SUCCESS;
        }
        if (ForgeInteractions.isWater(stack) && hearth.isLit()) {
            if (level instanceof ServerLevel server) {
                hearth.extinguish(server);
                ItemStack empty = new ItemStack(stack.is(Items.WATER_BUCKET) ? Items.BUCKET : Items.GLASS_BOTTLE);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, empty));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof HearthBlockEntity clicked)) return InteractionResult.PASS;
        HearthBlockEntity hearth = clicked.master();
        pos = hearth.getBlockPos();
        GrillBlockEntity grill = grillFor(level, hearth, player);
        if (grill != null && !grill.isEmpty()) { // the grill first, if the look is on something on it
            InteractionResult onGrill = GrillBlock.takeFrom(grill, level, player);
            if (onGrill != InteractionResult.TRY_WITH_EMPTY_HAND) return onGrill;
            // On nothing of the grill: only a piece of the bed the look is on, never the fuel under a grill.
            InteractionResult bed = takeBedPiece(hearth, level, player, true);
            return bed != null ? bed : InteractionResult.PASS;
        }
        // A piece first, the one the player is looking at (a hot one needs tongs in the inventory).
        InteractionResult piece = takeBedPiece(hearth, level, player, false);
        if (piece != null) return piece;
        InteractionResult crucible = ForgeInteractions.useEmpty(hearth, level, pos, player);
        if (crucible != null) return crucible;
        if (!level.isClientSide()) {
            ItemStack fuel = hearth.takeFuel();
            if (!fuel.isEmpty()) player.getInventory().placeItemBackInInventory(fuel, Prediction.SERVER_ONLY);
            else if (hearth.isLit()) ForgeInteractions.tell(player, "metallurgia.hearth.burning");
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Takes the piece on this bed the player is looking at (a hot one needs tongs in the inventory): with {@code strict},
     * only if the look is on it. Null if no piece was taken.
     */
    static @Nullable InteractionResult takeBedPiece(HearthBlockEntity hearth, Level level, Player player, boolean strict) {
        if (hearth.pieces().isEmpty()) return null;
        int index = hearth.pieceAimed(player.getEyePosition(), player.getViewVector(1F), strict);
        if (index < 0) return null;
        if (!level.isClientSide()) {
            ItemStack piece = hearth.takePiece(index);
            if (piece.getItem() instanceof HotPieceItem && !player.isCreative() && !TongsItem.hasTongs(player)) {
                HotPieceItem.burn(player);
                Block.popResource(level, hearth.getBlockPos().above(), piece);
            } else {
                player.getInventory().placeItemBackInInventory(piece, Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Standing on a hot forge hurts, once a second, sneaking or not: from 300 °C 1 damage, one more every 600 °C
     * (4 at most); above 1000 °C it also sets you on fire.
     */
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel server && entity instanceof LivingEntity living && !entity.fireImmune() && entity.tickCount % 20 == 0
                && level.getBlockEntity(pos) instanceof HearthBlockEntity hearth) {
            float temperature = hearth.temperature();
            float damage = contactDamage(temperature);
            if (damage > 0) {
                living.hurtServer(server, level.damageSources().hotFloor(), damage);
                if (temperature > FIRE_TEMPERATURE) living.igniteForSeconds(3);
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    public static final float HURT_TEMPERATURE = 300F, FIRE_TEMPERATURE = 1000F;

    /** Damage a second for standing on a forge this hot. */
    public static float contactDamage(float temperature) {
        if (temperature < HURT_TEMPERATURE) return 0F;
        return Math.min(4F, 1F + (int) ((temperature - HURT_TEMPERATURE) / 600F));
    }

    /** The color of the sparks at each heat step (see {@link HeatColor#step}). */
    private static final int[] SPARK_TEMPERATURE = {0, 650, 900, 1200, 1550, 2400, 3400};

    /** Sparks in the color of the heat, small flames and smoke while it burns; more and brighter the hotter it is. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int heat = state.getValue(HEAT);
        if (!state.getValue(LIT) && heat == 0) return;
        double x = pos.getX() + 0.2 + random.nextDouble() * 0.6, y = pos.getY() + 0.85, z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
        // A bed's pile is heaped in its middle: the sparks rise higher there.
        if (state.getValue(PART) == BedPart.CENTER) y += 0.35;
        if (heat >= 1 && random.nextInt(Math.max(1, 4 - heat / 2)) == 0) {
            level.addParticle(new DustParticleOptions(HeatColor.rgb(SPARK_TEMPERATURE[heat]), 0.6F + heat * 0.1F), x, y, z, 0, 0.04, 0);
        }
        if (state.getValue(LIT) && random.nextInt(3) == 0) level.addParticle(ParticleTypes.SMOKE, x, y + 0.1, z, 0, 0.03, 0);
        if (heat >= 1 && random.nextInt(5 - Math.min(4, heat / 2)) == 0) level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0, 0.01, 0);
        if (heat >= 3 && random.nextInt(4) == 0) level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
        if (heat >= 6 && random.nextInt(3) == 0) level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y + 0.1, z, 0, 0.05, 0);
        if (state.getValue(LIT) && random.nextInt(24) == 0) {
            level.playLocalSound(pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6F + random.nextFloat(), 0.8F + random.nextFloat() * 0.4F, false);
        }
    }
}
