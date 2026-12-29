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

    // Misc & Credits
    public boolean customTitleScreen = true;
    public String creditName = "mulakshpandey";

    // HUD Modules
    public boolean showHud = true;
    public boolean showSodiumBadge = true;
    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showDirection = true;
    public boolean showBiome = false;
    public boolean showPing = true;
    public boolean showCps = true;
    public boolean showSpeed = false;
    public boolean showArmorHud = true;
    public boolean showTime = false;
    public boolean compactHud = false;
    public boolean hideDebugInHud = true;
    public float hudScale = 1.0f;

    // Combat (Legitimate PvP QoL)
    public boolean lowFire = true;
    public float lowFireOffset = -0.35f;
    public boolean lowShield = true;
    public float lowShieldOffset = -0.18f;
    public boolean smallHandItems = false;
    public float handItemScale = 0.72f;
    public boolean toggleSprint = true;
    public boolean noHurtCam = true;
    public boolean hideUnderwaterOverlay = true;

    // Visuals
    public boolean fullbright = false;
    public double zoomFovMultiplier = 0.25;
    public boolean motionBlur = false;
    public float motionBlurStrength = 0.25f;

    // True FPS Boost (Engine/Render tweaks without just dropping graphics settings)
    public boolean trueFpsBoost = true;
    public boolean skipFarParticles = true;
    public int entityRenderDist = 48;
    public boolean fastCloudsOff = true;
    public boolean minimalParticles = true;
    public boolean disableSmoothLighting = true;
    public boolean disableEntityShadows = true;

    public static ClientConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                ClientConfig loaded = GSON.fromJson(json, ClientConfig.class);
                if (loaded != null) {
                    if (loaded.creditName == null || loaded.creditName.isBlank()) {
                        loaded.creditName = "mulakshpandey";
                    }
                    return loaded;
                }
            } catch (IOException ignored) {
                // Fall back to defaults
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
            // Ignore write errors
        }
    }
}
