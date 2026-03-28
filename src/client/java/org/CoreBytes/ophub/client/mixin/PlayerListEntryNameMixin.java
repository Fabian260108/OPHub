package org.CoreBytes.ophub.client.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.NameTag.NameSymbolUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListEntry.class)
public abstract class PlayerListEntryNameMixin {

    @Shadow public abstract GameProfile getProfile();

    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void opdash$entryFallbackSymbol(CallbackInfoReturnable<Text> cir) {
        if (!NameSymbolUtil.shouldShowPrefixForProfile(getProfile())) {
            return;
        }

        Text original = cir.getReturnValue();
        if (original == null) {
            return;
        }

        cir.setReturnValue(NameSymbolUtil.prependIfMissing(original));
    }
}
