package dev.miaoning.wtf.mixin;

import carpet.patches.EntityPlayerMPFake;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.File;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Redirect(
            method = "getPlayerStats",
            at = @At(value = "INVOKE", target = "Ljava/io/File;exists()Z", remap = false),
            require = 1,
            allow = 1
    )
    private boolean wtf$skipLegacyNameMigrationForBots(File uuidFile, Player player) {
        // Vanilla otherwise renames stats/<name>.json to stats/<uuid>.json when absent.
        // Ordinary bots must never adopt an old real player's name-based statistics.
        return (player instanceof EntityPlayerMPFake fake && !fake.isAShadow) || uuidFile.exists();
    }
}
