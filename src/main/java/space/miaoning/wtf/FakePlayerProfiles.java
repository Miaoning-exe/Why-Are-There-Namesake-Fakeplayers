package dev.miaoning.wtf;

import com.mojang.authlib.GameProfile;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/** One immutable identity mapping for the lifetime of the server. */
public final class FakePlayerProfiles {
    static final String DEFAULT_PREFIX = "CarpetBot:";
    private final String uuidPrefix;

    FakePlayerProfiles(String uuidPrefix) {
        // Even "OfflinePlayer:x" could map a bot named "yz" to the offline player "xyz".
        if (uuidPrefix.isBlank() || uuidPrefix.startsWith("OfflinePlayer:")) {
            throw new IllegalArgumentException("uuidPrefix must be non-blank and cannot start with OfflinePlayer:");
        }
        this.uuidPrefix = uuidPrefix;
    }

    public UUID uuidForName(String name) {
        return uuidForName(uuidPrefix, name);
    }

    private static UUID uuidForName(String prefix, String name) {
        Objects.requireNonNull(name, "name");
        return UUID.nameUUIDFromBytes((prefix + name.toLowerCase(Locale.ROOT))
                .getBytes(StandardCharsets.UTF_8));
    }

    public boolean isIsolated(GameProfile profile) {
        String name = profile.getName();
        UUID id = profile.getId();
        if (name == null || id == null) return false;
        // Version 1.0.0 may have left default-prefix entries in usercache.json.
        return uuidForName(name).equals(id)
                || (!DEFAULT_PREFIX.equals(uuidPrefix) && uuidForName(DEFAULT_PREFIX, name).equals(id));
    }

    public GameProfile isolate(GameProfile original) {
        GameProfile isolated = new GameProfile(uuidForName(original.getName()), original.getName());
        // Copy the Property objects intact: values, signatures, duplicates and future properties.
        // The new PropertyMap is independent of the cached/real account profile.
        isolated.getProperties().putAll(original.getProperties());
        return isolated;
    }
}
