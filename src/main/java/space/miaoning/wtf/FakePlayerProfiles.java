package dev.miaoning.wtf;

import com.mojang.authlib.GameProfile;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/** Stateless identity mapping for ordinary Carpet fake players. */
public final class FakePlayerProfiles {
    // This namespace and normalization are part of the persistent save format. Do not change them.
    private static final String NAMESPACE = "CarpetBot:";

    private FakePlayerProfiles() {}

    public static UUID uuidForName(String name) {
        Objects.requireNonNull(name, "name");
        return UUID.nameUUIDFromBytes((NAMESPACE + name.toLowerCase(Locale.ROOT))
                .getBytes(StandardCharsets.UTF_8));
    }

    public static boolean isIsolated(GameProfile profile) {
        return profile.getName() != null && profile.getId() != null
                && uuidForName(profile.getName()).equals(profile.getId());
    }

    public static GameProfile isolate(GameProfile original) {
        GameProfile isolated = new GameProfile(uuidForName(original.getName()), original.getName());
        // Copy the Property objects intact: values, signatures, duplicates and future properties.
        // The new PropertyMap is independent of the cached/real account profile.
        isolated.getProperties().putAll(original.getProperties());
        return isolated;
    }
}
