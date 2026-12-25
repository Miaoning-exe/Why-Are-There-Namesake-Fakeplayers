package dev.miaoning.wtf;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FakePlayerProfilesTest {
    @Test
    void identityIsStableAcrossRealAccountIdsAndCaseVariants() {
        UUID expected = UUID.fromString("61980277-8e69-365f-95d2-a0d5056ae733");
        GameProfile real = new GameProfile(UUID.randomUUID(), "Steve");
        GameProfile other = new GameProfile(UUID.randomUUID(), "sTeVe");
        assertEquals(expected, FakePlayerProfiles.isolate(real).getId());
        assertEquals(expected, FakePlayerProfiles.isolate(other).getId());
        assertNotEquals(real.getId(), expected);
        assertNotEquals(UUID.nameUUIDFromBytes("OfflinePlayer:Steve".getBytes(StandardCharsets.UTF_8)), expected);
        assertNotEquals(expected, FakePlayerProfiles.uuidForName("Alex"));
    }

    @Test
    void normalizationDoesNotDependOnServerLocale() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals(FakePlayerProfiles.uuidForName("ILLY"), FakePlayerProfiles.uuidForName("illy"));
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
        GameProfile isolated = FakePlayerProfiles.isolate(real);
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
        assertFalse(FakePlayerProfiles.isIsolated(real));
        assertTrue(FakePlayerProfiles.isIsolated(FakePlayerProfiles.isolate(real)));
        assertTrue(FakePlayerProfiles.isIsolated(new GameProfile(
                FakePlayerProfiles.uuidForName("Steve"), "sTeVe")));
        assertFalse(FakePlayerProfiles.isIsolated(new GameProfile(
                UUID.nameUUIDFromBytes("OfflinePlayer:Steve".getBytes(StandardCharsets.UTF_8)), "Steve")));
        assertFalse(FakePlayerProfiles.isIsolated(new GameProfile(
                FakePlayerProfiles.uuidForName("Steve"), "Alex")));
    }

    @Test
    void supportsProfilesWithoutTexturesAndRepeatedIsolation() {
        GameProfile original = new GameProfile(UUID.randomUUID(), "OfflineBot");
        GameProfile first = FakePlayerProfiles.isolate(original);
        GameProfile second = FakePlayerProfiles.isolate(first);
        assertTrue(first.getProperties().isEmpty());
        assertEquals(first.getId(), second.getId());
        assertEquals(original.getName(), second.getName());
    }
}
