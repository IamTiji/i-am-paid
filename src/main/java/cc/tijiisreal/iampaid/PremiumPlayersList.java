package cc.tijiisreal.iampaid;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class PremiumPlayersList {
    public static List<String> premiumPlayers = new ArrayList<>();

    private static final Gson GSON = new Gson();
    private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("iampaid.json");

    public static void loadFromDisk() {
        if (Files.exists(CONFIG_FILE)) {
            try (InputStream is = CONFIG_FILE.toFile().toURI().toURL().openStream()) {
                premiumPlayers = GSON.fromJson(new String(is.readAllBytes()), JsonArray.class)
                        .asList()
                        .stream().map(JsonElement::getAsString)
                        .toList();
                premiumPlayers = new ArrayList<>(premiumPlayers);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void saveToDisk() {
        try {
            Files.writeString(
                    CONFIG_FILE,
                    GSON.toJson(premiumPlayers),
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isPremiumPlayer(String player) {
        return premiumPlayers.contains(player);
    }

    public static void addToPremiumPlayer(String player) {
        premiumPlayers.add(player);
    }

    public static void removeFromPremiumPlayer(String player) {
        premiumPlayers.remove(player);
    }
}
