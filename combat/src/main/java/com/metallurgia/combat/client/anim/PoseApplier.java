package com.metallurgia.combat.client.anim;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Puts a frame's pose on the player model (each bone between its normal pose and the animated one,
 * by the weight), the whole-body motion on the renderer (rolls, flips, crouches) and the first
 * person offset on the held item. Left-handed players get the mirror image.
 */
public final class PoseApplier {
    private static final Animator.Pose POSE = new Animator.Pose();
    private static final String[] BONES = {"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"};

    private PoseApplier() {}

    public static void applyModel(HumanoidModel<?> model, AvatarRenderState state) {
        Animator.Pose pose = Animator.pose(state.id, POSE);
        if (pose.empty) return;
        boolean mirror = state.mainArm == HumanoidArm.LEFT;
        ModelPart[] parts = {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
        for (int i = 0; i < BONES.length; i++) {
            String bone = mirror ? mirrorBone(BONES[i]) : BONES[i];
            ModelPart part = parts[i];
            float[] r = pose.rotation.get(bone);
            if (r != null && bone.equals("head")) { // the head adds to where you look
                float w = pose.rotationWeight.get(bone), s = mirror ? -1 : 1;
                part.xRot += r[0] * w;
                part.yRot += r[1] * w * s;
                part.zRot += r[2] * w * s;
            } else if (r != null) {
                float w = pose.rotationWeight.get(bone);
                float s = mirror ? -1 : 1;
                part.xRot = Mth.lerp(w, part.xRot, r[0]);
                part.yRot = Mth.lerp(w, part.yRot, r[1] * s);
                part.zRot = Mth.lerp(w, part.zRot, r[2] * s);
            }
            float[] p = pose.position.get(bone);
            if (p != null) {
                float w = pose.positionWeight.get(bone);
                part.x += p[0] * w * (mirror ? -1 : 1);
                part.y += p[1] * w;
                part.z += p[2] * w;
            }
        }
        // The arms go round with a turning body (as in the vanilla swing), the legs stay under a bending one.
        float turn = model.body.yRot;
        if (pose.rotation.containsKey("body") && turn != 0) {
            model.rightArm.z += Mth.sin(turn) * 5;
            model.rightArm.x += -Mth.cos(turn) * 5 + 5;
            model.leftArm.z -= Mth.sin(turn) * 5;
            model.leftArm.x += Mth.cos(turn) * 5 - 5;
        }
        float bend = model.body.xRot;
        if (pose.rotation.containsKey("body") && bend != 0) {
            float back = Mth.sin(bend) * 12, up = 12 * (1 - Mth.cos(bend));
            model.rightLeg.z += back;
            model.leftLeg.z += back;
            model.rightLeg.y -= up;
            model.leftLeg.y -= up;
        }
    }

    /** The whole body: rotation around its middle and an offset (rolls, flips, crouching into a strike). */
    public static void applyRoot(AvatarRenderState state, PoseStack poseStack) {
        Animator.Pose pose = Animator.pose(state.id, POSE);
        if (pose.empty) return;
        float[] r = pose.rotation.get("root"), p = pose.position.get("root");
        boolean mirror = state.mainArm == HumanoidArm.LEFT;
        float s = mirror ? -1 : 1;
        if (p != null) {
            float w = pose.positionWeight.get("root");
            poseStack.translate(p[0] * w * s, p[1] * w, p[2] * w);
        }
        if (r != null) {
            // A full turn (-360) ends where it began: wrap the angles so fading out does not spin back.
            float w = pose.rotationWeight.get("root");
            poseStack.translate(0, 0.9, 0);
            poseStack.rotate(Axis.YP, Mth.wrapDegrees(r[1] * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * w * s);
            poseStack.rotate(Axis.XP, Mth.wrapDegrees(r[0] * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * w);
            poseStack.rotate(Axis.ZP, Mth.wrapDegrees(r[2] * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * w * s);
            poseStack.translate(0, -0.9, 0);
        }
    }

    /** First person: moves the held item of the main hand along the action. */
    public static void applyFirstPerson(int entityId, PoseStack poseStack, boolean leftHanded) {
        Animator.Pose pose = Animator.pose(entityId, POSE);
        if (pose.fpWeight <= 0) return;
        float s = leftHanded ? -1 : 1;
        poseStack.translate(pose.fpPosition[0] * s, pose.fpPosition[1], pose.fpPosition[2]);
        poseStack.rotateDegrees(Axis.YP, pose.fpRotation[1] * s);
        poseStack.rotateDegrees(Axis.XP, pose.fpRotation[0]);
        poseStack.rotateDegrees(Axis.ZP, pose.fpRotation[2] * s);
    }

    private static String mirrorBone(String bone) {
        return switch (bone) {
            case "right_arm" -> "left_arm";
            case "left_arm" -> "right_arm";
            case "right_leg" -> "left_leg";
            case "left_leg" -> "right_leg";
            default -> bone;
        };
    }
}
