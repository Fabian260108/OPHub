package org.CoreBytes.ophub.client.mixin;

import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.OphubClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    @Inject(method = "setOverlayMessage", at = @At("HEAD"))
    private void opdash$onOverlayMessage(Text message, boolean tinted, CallbackInfo ci) {
        if (message == null) {
            return;
        }
        OphubClient.notifyActionbar(message.getString());
    }
}
