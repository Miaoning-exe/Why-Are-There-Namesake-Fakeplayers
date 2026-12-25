package dev.miaoning.wtf.mixin;

import carpet.patches.EntityPlayerMPFake;
import com.mojang.authlib.GameProfile;
import dev.miaoning.wtf.NamesakeFakeplayers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Targets the resolved profile in Carpet 1.4.147's asynchronous createFake callback. */
@Mixin(value = EntityPlayerMPFake.class, remap = false)
public abstract class EntityPlayerMPFakeMixin {
    @ModifyVariable(
            method = "lambda$createFake$2",
            at = @At(value = "NEW", target = "carpet/patches/EntityPlayerMPFake"),
            ordinal = 1,
            require = 1,
            allow = 1,
            remap = false
    )
    private static GameProfile wtf$isolateResolvedProfile(GameProfile profile) {
        // Ordinal 0 is captured finalGP; ordinal 1 is current, after optional texture resolution.
        // Updating current also updates the profile passed to CommonListenerCookie.
        return NamesakeFakeplayers.profiles().isolate(profile);
    }
}
