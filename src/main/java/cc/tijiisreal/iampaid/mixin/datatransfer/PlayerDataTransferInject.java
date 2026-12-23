package cc.tijiisreal.iampaid.mixin.datatransfer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.nio.file.Files;
import java.util.Optional;

@Mixin(PlayerDataStorage.class)
public class PlayerDataTransferInject {
    @Shadow
    @Final
    private File playerDir;

    @Inject(
            method = "load(Lnet/minecraft/server/players/NameAndId;Ljava/lang/String;)Ljava/util/Optional;",
            at = @At("HEAD")
    )
    private void inject(NameAndId nameAndId, String suffix, CallbackInfoReturnable<Optional<CompoundTag>> cir) {
        File nonOffline = new File(playerDir, nameAndId.id() + suffix);
        File offline = new File(playerDir, NameAndId.createOffline(nameAndId.name()).id() + suffix);
        if (!nonOffline.exists() && offline.exists()) {
            try {
                Files.copy(offline.toPath(), nonOffline.toPath());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
