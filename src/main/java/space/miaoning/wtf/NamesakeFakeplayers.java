package dev.miaoning.wtf;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class NamesakeFakeplayers implements DedicatedServerModInitializer {
    private static FakePlayerProfiles profiles;

    @Override
    public void onInitializeServer() {
        profiles = loadProfiles(FabricLoader.getInstance().getConfigDir().resolve("namesake_fakeplayers.json"));
    }

    public static FakePlayerProfiles profiles() {
        return profiles;
    }

    static FakePlayerProfiles loadProfiles(Path file) {
        try {
            if (Files.notExists(file)) {
                JsonObject defaults = new JsonObject();
                defaults.addProperty("uuidPrefix", FakePlayerProfiles.DEFAULT_PREFIX);
                Files.createDirectories(file.getParent());
                Files.writeString(file, defaults + "\n", StandardOpenOption.CREATE_NEW);
                return new FakePlayerProfiles(FakePlayerProfiles.DEFAULT_PREFIX);
            }

            JsonElement config = JsonParser.parseString(Files.readString(file));
            JsonElement prefix = config.isJsonObject() ? config.getAsJsonObject().get("uuidPrefix") : null;
            if (prefix == null || !prefix.isJsonPrimitive() || !prefix.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Expected a JSON object with a string field 'uuidPrefix'");
            }
            return new FakePlayerProfiles(prefix.getAsString());
        } catch (IOException | JsonParseException | IllegalArgumentException e) {
            // Falling back silently could select a different set of player saves.
            throw new IllegalStateException("Cannot load " + file + ": " + e.getMessage(), e);
        }
    }
}
