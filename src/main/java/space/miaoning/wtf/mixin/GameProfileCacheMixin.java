package dev.miaoning.wtf.mixin;

import dev.miaoning.wtf.NamesakeFakeplayers;
import net.minecraft.server.players.GameProfileCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameProfileCache.class)
public abstract class GameProfileCacheMixin {
    @Inject(method = "safeAdd", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private void wtf$keepBotIdentitiesOutOfAccountCache(@Coerce Object entry, CallbackInfo ci) {
        // Both login-time add() and constructor-time usercache.json loading call safeAdd().
        // Filtering here also repairs polluted caches from 1.0.0 on the next startup,
        // before Carpet or SkullBlockEntity can resolve a skin using a synthetic UUID.
        if (NamesakeFakeplayers.profiles().isIsolated(((GameProfileInfoAccessor) entry).wtf$getProfile())) {
            ci.cancel();
        }
    }
}
