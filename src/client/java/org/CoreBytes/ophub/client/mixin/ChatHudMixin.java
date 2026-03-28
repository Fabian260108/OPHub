package org.CoreBytes.ophub.client.mixin;

import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.NameTag.NameSymbolUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(net.minecraft.client.gui.hud.ChatHud.class)
public abstract class ChatHudMixin {

    @ModifyVariable(
            method = "addMessage(Lnet/minecraft/text/Text;)V",
            at = @At("HEAD"),
            argsOnly = true,
            require = 0
    )
    private Text opdash$styleOwnPrefixInSimpleChat(Text message) {
        return NameSymbolUtil.styleOwnNameInChat(message);
    }

    @ModifyVariable(
            method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"),
            argsOnly = true,
            require = 0
    )
    private Text opdash$styleOwnPrefixInSignedChat(Text message) {
        return NameSymbolUtil.styleOwnNameInChat(message);
    }
}
