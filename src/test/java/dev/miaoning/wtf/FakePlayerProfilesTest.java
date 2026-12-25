package dev.miaoning.wtf;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FakePlayerProfilesTest {
    private final FakePlayerProfiles profiles = new FakePlayerProfiles(FakePlayerProfiles.DEFAULT_PREFIX);

    @Test
    void identityIsStableAcrossRealAccountIdsAndCaseVariants() {
        UUID expected = UUID.fromString("61980277-8e69-365f-95d2-a0d5056ae733");
        GameProfile real = new GameProfile(UUID.randomUUID(), "Steve");
        GameProfile other = new GameProfile(UUID.randomUUID(), "sTeVe");
        assertEquals(expected, profiles.isolate(real).getId());
        assertEquals(expected, profiles.isolate(other).getId());
        assertNotEquals(real.getId(), expected);
        assertNotEquals(UUID.nameUUIDFromBytes("OfflinePlayer:Steve".getBytes(StandardCharsets.UTF_8)), expected);
        assertNotEquals(expected, profiles.uuidForName("Alex"));
    }

    @Test
    void normalizationDoesNotDependOnServerLocale() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals(profiles.uuidForName("ILLY"), profiles.uuidForName("illy"));
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    void preservesCompleteSignedTexturesAndLeavesCachedProfileUntouched() {
        GameProfile real = new GameProfile(UUID.randomUUID(), "Steve");
        Property skinAndCape = new Property("textures", "signed-skin-and-cape-payload", "original-signature");
        Property extraTexture = new Property("textures", "second-payload", "second-signature");
        real.getProperties().put("textures", skinAndCape);
        real.getProperties().put("textures", extraTexture);
        real.getProperties().put("other", new Property("other", "metadata"));
        GameProfile isolated = profiles.isolate(real);
        assertEquals("Steve", isolated.getName());
        assertEquals(real.getProperties(), isolated.getProperties());
        assertNotSame(real.getProperties(), isolated.getProperties());
        assertTrue(isolated.getProperties().get("textures").stream().anyMatch(p -> p == skinAndCape));
        assertEquals("original-signature", skinAndCape.signature());
        isolated.getProperties().clear();
        assertEquals(3, real.getProperties().size());
    }

    @Test
    void recognizesOnlyOurExactBotIdentitiesInAccountCaches() {
        GameProfile real = new GameProfile(UUID.randomUUID(), "Steve");
        assertFalse(profiles.isIsolated(real));
        assertTrue(profiles.isIsolated(profiles.isolate(real)));
        assertTrue(profiles.isIsolated(new GameProfile(
                profiles.uuidForName("Steve"), "sTeVe")));
        assertFalse(profiles.isIsolated(new GameProfile(
                UUID.nameUUIDFromBytes("OfflinePlayer:Steve".getBytes(StandardCharsets.UTF_8)), "Steve")));
        assertFalse(profiles.isIsolated(new GameProfile(
                profiles.uuidForName("Steve"), "Alex")));
    }

    @Test
    void supportsProfilesWithoutTexturesAndRepeatedIsolation() {
        GameProfile original = new GameProfile(UUID.randomUUID(), "OfflineBot");
        GameProfile first = profiles.isolate(original);
        GameProfile second = profiles.isolate(first);
        assertTrue(first.getProperties().isEmpty());
        assertEquals(first.getId(), second.getId());
        assertEquals(original.getName(), second.getName());
    }
}
