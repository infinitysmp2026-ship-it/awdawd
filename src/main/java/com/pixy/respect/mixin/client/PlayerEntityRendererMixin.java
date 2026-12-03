package com.pixy.respect.mixin.client;

import com.pixy.respect.RespectPose;
import com.pixy.respect.client.ClientRespectState;
import com.pixy.respect.client.PoseApplier;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"))
    private void pixyrespect$pre(AbstractClientPlayerEntity player, float yaw, float tickDelta,
                                 MatrixStack matrices, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        ClientRespectState.renderTickDelta = tickDelta;
        matrices.push();
        if (ClientRespectState.canAnimate(player)
                && ClientRespectState.poseOf(player.getUuid()) == RespectPose.KNEEL) {
            float w = ClientRespectState.weightOf(player.getUuid(), tickDelta);
            matrices.translate(0.0, -PoseApplier.KNEEL_DROP * w, 0.0);
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("RETURN"))
    private void pixyrespect$post(AbstractClientPlayerEntity player, float yaw, float tickDelta,
                                  MatrixStack matrices, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
