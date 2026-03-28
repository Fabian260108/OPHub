package org.CoreBytes.ophub.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.CoreBytes.ophub.client.NameTag.NameSymbolUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.render.entity.EntityRenderer.class)
public abstract class EntityRendererLabelMixin {

    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void opdash$showOwnLabelInThirdPerson(Entity entity, double squaredDistanceToCamera, CallbackInfoReturnable<Boolean> cir) {
        if (!(entity instanceof PlayerEntity player)) {
            return;
        }
        if (!NameSymbolUtil.shouldShowPrefixForPlayer(player)) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) {
            return;
        }
        if (!player.getUuid().equals(client.player.getUuid())) {
            return;
        }
        if (client.options.getPerspective().isFirstPerson()) {
            return;
        }

        cir.setReturnValue(true);
    }
}
