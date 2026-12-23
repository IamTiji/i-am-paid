package cc.tijiisreal.iampaid.mixin;

import cc.tijiisreal.iampaid.PremiumPlayersList;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.services.ProfileResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.network.ServerLoginPacketListenerImpl$1")
public class LoginFailInject {
    @Inject(
            method = "run",
            at = @At(
                    value = "CONSTANT",
                    args = "stringValue=multiplayer.disconnect.unverified_username"
            )
    )
    private void inject(CallbackInfo ci, @Local String name) {
        PremiumPlayersList.removeFromPremiumPlayer(name);
    }
}
