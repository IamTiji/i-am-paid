package cc.tijiisreal.iampaid;

import io.netty.handler.ipfilter.IpFilterRuleType;
import io.netty.handler.ipfilter.IpSubnetFilterRule;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.net.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class ServerLocationHandler {
    private static final IpSubnetFilterRule[] THIS_COMPUTER = new IpSubnetFilterRule[]{
            new IpSubnetFilterRule("0.0.0.0", 8, IpFilterRuleType.ACCEPT),
            new IpSubnetFilterRule("127.0.0.0", 8, IpFilterRuleType.ACCEPT)
    };
    private static final IpSubnetFilterRule[] LOCAL_NETWORK = new IpSubnetFilterRule[]{
            new IpSubnetFilterRule("10.0.0.0", 8, IpFilterRuleType.ACCEPT),
            new IpSubnetFilterRule("172.16.0.0", 12, IpFilterRuleType.ACCEPT),
            new IpSubnetFilterRule("192.168.0.0", 16, IpFilterRuleType.ACCEPT)
    };

    private static final Path SERVER_IP_FILE = FabricLoader.getInstance().getConfigDir().resolve("SERVER_IP");
    private static String actualIPAddress;
    static {
        if (Files.notExists(SERVER_IP_FILE)) {
            actualIPAddress = null;
        } else {
            try {
                actualIPAddress = Files.readString(SERVER_IP_FILE);
            } catch (IOException e) {
                e.printStackTrace();
                actualIPAddress = null;
            }
        }
    }

    private static final String serverIPAddress;
    static {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://ifconfig.me/ip"))
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            response = null;
        }

        if (response != null) {
            serverIPAddress = response.body().strip();
        } else {
            serverIPAddress = null;
        }

        client.close();
    }

    private static boolean matches(InetSocketAddress address, IpSubnetFilterRule[] rules) {
        for (IpSubnetFilterRule rule : rules) {
            if (rule.matches(address)) return true;
        }
        return false;
    }

    public static String getGuessedServerIP(InetSocketAddress clientIP, MinecraftServer server) {
        if (getActualIPAddress() != null) {
            return getActualIPAddress();
        }

        if (matches(clientIP, THIS_COMPUTER)) {
            String localIP = server.getLocalIp();
            return localIP.isEmpty() ? "localhost" : localIP;
        } else if (matches(clientIP, LOCAL_NETWORK)) {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.connect(clientIP.getAddress(), 25565);
                InetAddress localAddress = socket.getLocalAddress();
                return localAddress.getHostAddress();
            } catch (SocketException e) {
                return null;
            }
        } else {
            return serverIPAddress;
        }
    }

    public static String getActualIPAddress() {
        return actualIPAddress;
    }

    public static void setActualIPAddress(String actualIPAddress) {
        ServerLocationHandler.actualIPAddress = actualIPAddress;
        try {
            if (actualIPAddress != null) {
                Files.writeString(SERVER_IP_FILE, actualIPAddress);
            } else {
                Files.delete(SERVER_IP_FILE);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
