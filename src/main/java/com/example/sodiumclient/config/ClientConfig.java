package com.example.sodiumclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("sodiumclient.json");

    public boolean showHud = true;
    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showSodiumBadge = true;
    public boolean fullbright = false;
    public double zoomFovMultiplier = 0.25;

    public static ClientConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                ClientConfig loaded = GSON.fromJson(json, ClientConfig.class);
                if (loaded != null) {
                    return loaded;
                }
            } catch (IOException ignored) {
                // Fall back to defaults if config file cannot be read
            }
        }
        ClientConfig defaults = new ClientConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException ignored) {
            // Ignore write errors on read-only environments
        }
    }
}
