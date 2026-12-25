package dev.miaoning.wtf.mixin;

import com.mojang.authlib.GameProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The vanilla cache entry is package-private. */
@Mixin(targets = "net.minecraft.server.players.GameProfileCache$GameProfileInfo")
public interface GameProfileInfoAccessor {
    @Accessor("profile")
    GameProfile wtf$getProfile();
}
