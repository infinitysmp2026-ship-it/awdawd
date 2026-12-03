package com.pixy.respect.client;

import com.pixy.respect.RespectPose;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * Poses the vanilla player model. All angles are in radians, model space: +pitch leans/looks forward-down,
 * negative arm pitch raises the arm forward. Everything is blended by weight w, so w=0 is exactly vanilla.
 */
public final class PoseApplier {
    private static final float HIP_Y = 12f;

    private static final float BOW_ANGLE = 0.95f;       // ~54 deg
    private static final float BOW_HEAD_EXTRA = 0.25f;

    private static final float SALUTE_ARM_PITCH = -2.5f;
    private static final float SALUTE_ARM_YAW = -0.3f;

    private static final float KNEEL_LEAN = 0.2f;
    private static final float KNEEL_HEAD_EXTRA = 0.45f;
    private static final float KNEEL_LEG = 1.2f;
    /** Whole-model drop in blocks (7 px). Used by the renderer mixin. */
    public static final float KNEEL_DROP = 7f / 16f;

    private PoseApplier() {}

    public static void apply(PlayerEntityModel<?> m, RespectPose pose, float w) {
        switch (pose) {
            case BOW_DOWN -> bow(m, w);
            case SALUTE -> salute(m, w);
            case KNEEL -> kneel(m, w);
            default -> { return; }
        }
        // PlayerEntityModel copies these at the end of its own setAngles, so we must redo it.
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightSleeve.copyTransform(m.rightArm);
        m.leftPants.copyTransform(m.leftLeg);
        m.rightPants.copyTransform(m.rightLeg);
        m.jacket.copyTransform(m.body);
        m.hat.copyTransform(m.head);
    }

    private static void bow(PlayerEntityModel<?> m, float w) {
        hang(m.leftArm, w, 0.1f);
        hang(m.rightArm, w, 0.1f);
        leanUpper(m, BOW_ANGLE * w);
        m.head.pitch += BOW_HEAD_EXTRA * w;
    }

    private static void salute(PlayerEntityModel<?> m, float w) {
        hang(m.leftArm, w, 0f);
        m.rightArm.pitch = MathHelper.lerp(w, m.rightArm.pitch, SALUTE_ARM_PITCH);
        m.rightArm.yaw = MathHelper.lerp(w, m.rightArm.yaw, SALUTE_ARM_YAW);
        m.rightArm.roll = MathHelper.lerp(w, m.rightArm.roll, 0f);
        m.body.pitch = MathHelper.lerp(w, m.body.pitch, 0f);
    }

    private static void kneel(PlayerEntityModel<?> m, float w) {
        // Front leg (left) forward, back leg (right) trailing: the model has no knee joint, so
        // straight legs plus the renderer's body drop approximate a one-knee kneel.
        m.leftLeg.pitch = MathHelper.lerp(w, m.leftLeg.pitch, -KNEEL_LEG);
        m.leftLeg.yaw = MathHelper.lerp(w, m.leftLeg.yaw, 0f);
        m.leftLeg.roll = MathHelper.lerp(w, m.leftLeg.roll, 0f);
        m.rightLeg.pitch = MathHelper.lerp(w, m.rightLeg.pitch, KNEEL_LEG);
        m.rightLeg.yaw = MathHelper.lerp(w, m.rightLeg.yaw, 0f);
        m.rightLeg.roll = MathHelper.lerp(w, m.rightLeg.roll, 0f);

        m.leftArm.pitch = MathHelper.lerp(w, m.leftArm.pitch, -0.5f); // hand resting on the front knee
        m.leftArm.yaw = MathHelper.lerp(w, m.leftArm.yaw, 0f);
        m.leftArm.roll = MathHelper.lerp(w, m.leftArm.roll, 0f);
        hang(m.rightArm, w, 0.1f);

        leanUpper(m, KNEEL_LEAN * w);
        m.head.pitch += KNEEL_HEAD_EXTRA * w;
    }

    private static void hang(ModelPart arm, float w, float pitch) {
        arm.pitch = MathHelper.lerp(w, arm.pitch, pitch);
        arm.yaw = MathHelper.lerp(w, arm.yaw, 0f);
        arm.roll = MathHelper.lerp(w, arm.roll, 0f);
    }

    private static void leanUpper(PlayerEntityModel<?> m, float angle) {
        lean(m.body, angle);
        lean(m.head, angle);
        lean(m.leftArm, angle);
        lean(m.rightArm, angle);
    }

    /** Rotates a part about the hip joint (x axis) so the legs stay put and the torso bends there. */
    private static void lean(ModelPart p, float angle) {
        float dy = p.pivotY - HIP_Y;
        float dz = p.pivotZ;
        float cos = MathHelper.cos(angle);
        float sin = MathHelper.sin(angle);
        p.pivotY = HIP_Y + dy * cos - dz * sin;
        p.pivotZ = dy * sin + dz * cos;
        p.pitch += angle;
    }
}
