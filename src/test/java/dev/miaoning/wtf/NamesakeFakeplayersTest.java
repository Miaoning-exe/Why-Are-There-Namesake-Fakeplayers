package dev.miaoning.wtf;

import com.mojang.authlib.GameProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class NamesakeFakeplayersTest {
    @TempDir Path dir;

    @Test
    void firstStartWritesDefaultAndPreservesExistingSaves() throws IOException {
        Path file = dir.resolve("config/namesake_fakeplayers.json");
        UUID existing = UUID.fromString("61980277-8e69-365f-95d2-a0d5056ae733");
        assertEquals(existing, NamesakeFakeplayers.loadProfiles(file).uuidForName("Steve"));
        assertTrue(Files.readString(file).contains("CarpetBot:"));
        assertEquals(existing, NamesakeFakeplayers.loadProfiles(file).uuidForName("sTeVe"));
    }

    @Test
    void customPrefixAppliesToCreationAndCacheFilteringAcrossRestarts() throws IOException {
        Path file = dir.resolve("namesake_fakeplayers.json");
        String json = """
                {"uuidPrefix":"测试Bot:"}
                """;
        Files.writeString(file, json);
        GameProfile real = new GameProfile(UUID.randomUUID(), "Steve");
        GameProfile bot = NamesakeFakeplayers.loadProfiles(file).isolate(real);
        assertEquals(UUID.nameUUIDFromBytes("测试Bot:steve".getBytes(StandardCharsets.UTF_8)), bot.getId());
        FakePlayerProfiles reloaded = NamesakeFakeplayers.loadProfiles(file);
        assertTrue(reloaded.isIsolated(bot));
        assertTrue(reloaded.isIsolated(new GameProfile(
                UUID.fromString("61980277-8e69-365f-95d2-a0d5056ae733"), "steve")));
        assertFalse(reloaded.isIsolated(real));
        assertEquals(json, Files.readString(file));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "null", "{}", "{\"uuidPrefix\":123}", "{\"uuidPrefix\":\"\"}",
            "{\"uuidPrefix\":\"  \"}", "{\"uuidPrefix\":\"OfflinePlayer:\"}", "{\"uuidPrefix\":\"OfflinePlayer:x\"}"})
    void invalidConfigFailsWithoutOverwritingIt(String json) throws IOException {
        Path file = dir.resolve("namesake_fakeplayers.json");
        Files.writeString(file, json);
        var error = assertThrows(IllegalStateException.class, () -> NamesakeFakeplayers.loadProfiles(file));
        assertTrue(error.getMessage().contains(file.toString()));
        assertEquals(json, Files.readString(file));
    }
}
