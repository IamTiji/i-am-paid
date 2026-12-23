package cc.tijiisreal.iampaid.mixin.datatransfer;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Mixin(PlayerList.class)
public class StatsAndAdvancementsTransferInject {
    @ModifyExpressionValue(
            method = "locateStatsFile",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/authlib/GameProfile;id()Ljava/util/UUID;"
            ))
    private static UUID statsInject(UUID original,
                               @Local(argsOnly = true, name = "gameProfile") GameProfile gameProfile,
                               @Local(name = "statFolder") Path statFolder) {
        Path nonOffline = statFolder.resolve(gameProfile.id() + ".json");
        Path offline = statFolder.resolve(NameAndId.createOffline(gameProfile.name()).id() + ".json");

        if (Files.notExists(nonOffline) && Files.exists(offline)) {
            try {
                Files.copy(offline, nonOffline);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return original;
    }

    @ModifyExpressionValue(
            method = "getPlayerAdvancements",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/nio/file/Path;resolve(Ljava/lang/String;)Ljava/nio/file/Path;"
            ))
    private static Path advancementInject(Path original,
                                          @Local(argsOnly = true, name = "player") final ServerPlayer player) {
        Path offline = original.getParent().resolve(
                NameAndId.createOffline(player.getScoreboardName()).id() + ".json");

        if (Files.notExists(original) && Files.exists(offline)) {
            try {
                Files.copy(offline, original);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return original;
    }
}
