package cc.tijiisreal.iampaid.mixin;

import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DedicatedServer.class)
public class AcceptTransferInject {
    @Inject(method = "acceptsTransfers", at = @At("RETURN"), order = 9000, cancellable = true)
    private void inject(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
