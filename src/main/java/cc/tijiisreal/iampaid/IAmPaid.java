package cc.tijiisreal.iampaid;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.lang.invoke.MethodHandles;
import java.net.InetSocketAddress;

public class IAmPaid implements ModInitializer {
	@Override
	public void onInitialize() {
		PremiumPlayersList.loadFromDisk();

        try {
            MethodHandles.lookup().ensureInitialized(ServerLocationHandler.class);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        CommandRegistrationCallback.EVENT.register(((dispatcher, buildContext, selection) -> {
			dispatcher.register(Commands.literal("iampaid").executes((context) -> {
				ServerPlayer player = context.getSource().getPlayerOrException();

				PremiumPlayersList.addToPremiumPlayer(player.getScoreboardName());
				// We need to guess server's IP address because there is nothing to know that
				MinecraftServer server = context.getSource().getServer();
				String serverIP = ServerLocationHandler.getGuessedServerIP(
						(InetSocketAddress) player.connection.getRemoteAddress(),
						server);

				if (serverIP != null) {
					player.connection.send(new ClientboundTransferPacket(serverIP, server.getPort()));
				} else {
					player.connection.disconnect(Component.literal("Please rejoin the server!"));
				}

				return 1;
			}));

			dispatcher.register(Commands.literal("serverip")
					.executes(context -> {
						ServerPlayer player = context.getSource().getPlayer();
						InetSocketAddress host;
						if (player == null) host = InetSocketAddress.createUnresolved("104.20.23.154", 25565); // example.com
						else host = (InetSocketAddress) player.connection.getRemoteAddress();
						String predictedIP = ServerLocationHandler.getGuessedServerIP(host, context.getSource().getServer());
						boolean isActual = ServerLocationHandler.getActualIPAddress() != null;
						context.getSource().sendSuccess(
								() -> Component.literal("Server IP is %s (guessed from context: %s)"
										.formatted(predictedIP, !isActual)),
								false
						);
						return 1;
					})
					.then(Commands.argument("new_ip", StringArgumentType.string())
							.requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
							.executes(context -> {
								String newIp = StringArgumentType.getString(context, "new_ip");
								ServerLocationHandler.setActualIPAddress(newIp.equals("null") ? null : newIp);
								context.getSource().sendSuccess(
										() -> Component.literal("Server IP is now %s".formatted(newIp)),
										false);

								return 1;
							})));
		}));

		ServerLifecycleEvents.SERVER_STOPPING.register((server) -> PremiumPlayersList.saveToDisk());
	}
}
