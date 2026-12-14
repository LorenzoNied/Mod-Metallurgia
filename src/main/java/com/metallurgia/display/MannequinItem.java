package com.metallurgia.display;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Rotations;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/**
 * The smith's mannequin: placed on top of a block, it becomes a posed armor stand with arms that
 * holds a sword point-down in front of its chest, like a knight on guard. Put armor and a sword on it
 * like on any armor stand (right-click with the item).
 */
public class MannequinItem extends Item {
    // Both arms forward and down to the middle, the hands together on the hilt.
    public static final Rotations RIGHT_ARM = new Rotations(-70.0F, 15.0F, 180.0F); // roll 180: the blade points down
    public static final Rotations LEFT_ARM = new Rotations(-70.0F, -15.0F, 180.0F);

    public MannequinItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) return InteractionResult.FAIL;
        BlockPos pos = context.getClickedPos().above();
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (!level.getBlockState(pos).canBeReplaced() || !level.getBlockState(pos.above()).canBeReplaced()) return InteractionResult.FAIL;
        ArmorStand stand = EntityTypes.ARMOR_STAND.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (stand == null) return InteractionResult.FAIL;
        float yaw = context.getPlayer() == null ? 0 : Math.round((context.getPlayer().getYRot() + 180) / 45F) * 45F; // faces the player
        Vec3 at = Vec3.atBottomCenterOf(pos);
        stand.snapTo(at.x, at.y, at.z, yaw, 0);
        stand.setShowArms(true);
        stand.setRightArmPose(RIGHT_ARM);
        stand.setLeftArmPose(LEFT_ARM);
        stand.setCustomName(Component.translatable("entity.metallurgia.mannequin"));
        level.addFreshEntity(stand);
        level.playSound(null, pos, SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.75F, 0.8F);
        if (context.getPlayer() == null || !context.getPlayer().isCreative()) context.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }
}
