package com.example.sodiumclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("aetheris-config.json");

    public String creditName = "mulakshpandey";
    public boolean customTitleScreen = true;
    public boolean customSplashScreen = true;
    public boolean customPauseMenu = true;

    // HUD layout coordinates (normalized or pixel positions)
    public int hudX = 8;
    public int hudY = 8;
    public int keystrokesX = 8;
    public int keystrokesY = 140;
    public int armorX = -26; // negative means offset from right edge
    public int armorY = -24; // negative means offset from bottom edge

    // Numeric settings
    public float lowFireOffset = -0.35f;
    public float lowShieldOffset = -0.18f;
    public float handItemScale = 0.72f;
    public double zoomFovMultiplier = 0.25;
    public float motionBlurStrength = 0.30f; // 0.05 to 0.75
    public float hudScale = 1.0f;
    public int entityRenderDist = 48;
    public int particleCap = 200;
    public int customTime = 6000;
    public String theme = "Cyan-Violet";

    // Dynamic map of all 105+ modules wired directly to aetheris-config.json
    public Map<String, Boolean> modules = new LinkedHashMap<>();

    public static ClientConfig load() {
        ClientConfig cfg = null;
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                cfg = GSON.fromJson(json, ClientConfig.class);
            } catch (IOException ignored) {
                // Fall back to defaults
            }
        }
        if (cfg == null) {
            cfg = new ClientConfig();
        }
        if (cfg.creditName == null || cfg.creditName.isBlank()) {
            cfg.creditName = "mulakshpandey";
        }
        if (cfg.modules == null) {
            cfg.modules = new LinkedHashMap<>();
        }
        cfg.ensureDefaults();
        cfg.save();
        return cfg;
    }

    private void ensureDefaults() {
        // Default ON modules
        putDefault("low_fire", true);
        putDefault("low_shield", true);
        putDefault("toggle_sprint", true);
        putDefault("no_hurt_cam", true);
        putDefault("clear_water", true);
        putDefault("hud_fps", true);
        putDefault("hud_ping", true);
        putDefault("hud_coords", true);
        putDefault("hud_cps", true);
        putDefault("hud_armor", true);
        putDefault("true_fps_boost", true);
        putDefault("skip_far_particles", true);
        putDefault("shadow_optimizer", true);
        putDefault("badge", true);
        putDefault("animated_transitions", true);
    }

    private void putDefault(String key, boolean value) {
        modules.putIfAbsent(key, value);
    }

    public boolean isEnabled(String key) {
        return modules.getOrDefault(key, false);
    }

    public void setEnabled(String key, boolean value) {
        modules.put(key, value);
        save();
    }

    public void toggle(String key) {
        setEnabled(key, !isEnabled(key));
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
