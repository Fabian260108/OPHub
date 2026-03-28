package org.CoreBytes.ophub.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeadFeatureRenderer.class)
public class HeadFeatureRendererMixin {
    @Unique
    private boolean opdash$didTransform = false;

    @Inject(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/state/LivingEntityRenderState;FF)V",
            at = @At("HEAD")
    )
    private void onRender(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, LivingEntityRenderState state, float f, float g, CallbackInfo ci) {
        if (state == null) {
            return;
        }
        if (!(state instanceof PlayerEntityRenderState playerState)) {
            return;
        }
        boolean hasHeadItem = (state.wearingSkullType != null) || (state.headItemRenderState != null && !state.headItemRenderState.isEmpty());
        if (!hasHeadItem) {
            return;
        }
        if (!org.CoreBytes.ophub.client.OphubClient.headTransformEnabled) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) {
            return;
        }
        if (!org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers && playerState.id != client.player.getId()) {
            return;
        }
        matrixStack.push();
        opdash$didTransform = true;
        float offsetX = -org.CoreBytes.ophub.client.OphubClient.headOffsetX;
        float offsetY = -org.CoreBytes.ophub.client.OphubClient.headOffsetY;
        float offsetZ = org.CoreBytes.ophub.client.OphubClient.headOffsetZ;
        if (offsetX != 0.0f || offsetY != 0.0f || offsetZ != 0.0f) {
            matrixStack.translate(offsetX, offsetY, offsetZ);
        }
        float scale = org.CoreBytes.ophub.client.OphubClient.headScale;
        if (scale != 1.0f) {
            matrixStack.scale(scale, scale, scale);
        }
    }

    @Inject(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/state/LivingEntityRenderState;FF)V",
            at = @At("RETURN")
    )
    private void onRenderReturn(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, LivingEntityRenderState state, float f, float g, CallbackInfo ci) {
        if (opdash$didTransform) {
            opdash$didTransform = false;
            matrixStack.pop();
        }
    }
}
