package cc.tijiisreal.iampaid.mixin;

import cc.tijiisreal.iampaid.PremiumPlayersList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerLoginPacketListenerImpl.class)
public class LoginInject {
	@ModifyExpressionValue(
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/MinecraftServer;usesAuthentication()Z"),
			method = "handleHello")
	private boolean inject(boolean original, final ServerboundHelloPacket packet) {
		if (PremiumPlayersList.isPremiumPlayer(packet.name())) {
			return true;
		}
		return original;
	}
}