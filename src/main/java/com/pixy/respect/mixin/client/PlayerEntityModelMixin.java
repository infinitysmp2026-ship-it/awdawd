package com.pixy.respect.mixin.client;

import com.pixy.respect.RespectPose;
import com.pixy.respect.client.ClientRespectState;
import com.pixy.respect.client.PoseApplier;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFFF)V", at = @At("TAIL"))
    private void pixyrespect$applyPose(LivingEntity entity, float limbAngle, float limbDistance,
                                       float animationProgress, float headYaw, float headPitch,
                                       CallbackInfo ci) {
        if (!(entity instanceof PlayerEntity player) || !ClientRespectState.canAnimate(player)) return;
        UUID id = player.getUuid();
        RespectPose pose = ClientRespectState.poseOf(id);
        if (pose == RespectPose.NONE) return;
        float w = ClientRespectState.weightOf(id, ClientRespectState.renderTickDelta);
        if (w <= 0f) return;
        PoseApplier.apply((PlayerEntityModel<?>) (Object) this, pose, w);
    }
}
