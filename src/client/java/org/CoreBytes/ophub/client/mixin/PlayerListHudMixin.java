package org.CoreBytes.ophub.client.mixin;

import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.NameTag.NameSymbolUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {

    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void opdash$forceTabSymbol(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        if (!NameSymbolUtil.shouldShowPrefixForProfile(entry.getProfile())) {
            return;
        }

        Text base = cir.getReturnValue();
        cir.setReturnValue(NameSymbolUtil.prependIfMissing(base));
    }
}
