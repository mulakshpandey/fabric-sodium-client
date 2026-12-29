package com.example.sodiumclient.config;

import com.example.sodiumclient.ui.AetherisTheme;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Persistent configuration for Aetheris Client v5.0 stored at config/aetheris-client.json.
 * Every toggle, slider, dropdown, and HUD box coordinate saves immediately on change.
 */
public class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("aetheris-client.json");
    private static final Path LEGACY_CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("aetheris-config.json");

    public String creditName = "mulakshpandey";
    public boolean customTitleScreen = true;
    public boolean customSplashScreen = true;
    public boolean customPauseMenu = true;
    public boolean themeGlobalMenus = true;
    public boolean menuBackgroundBlur = false;
    public float guiPanelOpacity = 0.42f; // 0.15..0.90
    public boolean mobileSafeMode = false;
    public String themePreset = "Obsidian Cyan";
    public String capeStyle = "Obsidian Cyan";

    // HUD box layout (negative armorX/armorY auto-anchors bottom-right on first render)
    public int hudX = 8;
    public int hudY = 8;
    public float hudScale = 1.0f;
    public float hudBackgroundAlpha = 0.0f; // 0.0..0.90 (default 0% transparent floating text)
    public boolean hudBorder = false;

    public int keystrokesX = 8;
    public int keystrokesY = 128;
    public float keystrokesScale = 1.0f;

    public int armorX = -1;
    public int armorY = -1;
    public float armorScale = 1.0f;

    public int potionX = -1;
    public int potionY = 8;
    public float potionScale = 1.0f;

    // Numeric module settings
    public float lowFireOffset = -0.35f;
    public float lowShieldOffset = -0.18f;
    public float handItemScale = 0.72f;
    public double zoomFovMultiplier = 0.25;
    public String zoomMode = "Hold"; // Hold | Toggle
    public float motionBlurStrength = 0.55f; // 0.15..0.85
    public int customTime = 6000;
    public float crosshairSize = 5.0f;
    public float crosshairGap = 2.0f;
    public int entityRenderDist = 64;
    public int particleMaxDist = 24;
    public int unfocusedFpsCap = 15;

    // Saved vanilla video options when toggling Minimal Video Preset
    public boolean presetSnapshotValid = false;
    public int savedAo = 1;
    public int savedParticles = 0;
    public int savedClouds = 2;
    public int savedGraphics = 1;
    public int savedEntityShadows = 1;
    public int savedMipmaps = 4;
    public int savedVsync = 1;

    // Map of implemented module states (zero dead keys)
    public Map<String, Boolean> modules = new LinkedHashMap<>();

    public static ClientConfig load() {
        ClientConfig cfg = null;
        Path source = Files.exists(CONFIG_PATH) ? CONFIG_PATH
                : (Files.exists(LEGACY_CONFIG_PATH) ? LEGACY_CONFIG_PATH : null);
        if (source != null) {
            try {
                cfg = GSON.fromJson(Files.readString(source), ClientConfig.class);
            } catch (Exception ignored) {
                cfg = null;
            }
        }
        if (cfg == null) {
            cfg = new ClientConfig();
        }
        cfg.sanitizeAndApplyDefaults();
        cfg.save();
        return cfg;
    }

    public void resetDefaults() {
        ClientConfig fresh = new ClientConfig();
        this.creditName = fresh.creditName;
        this.customTitleScreen = fresh.customTitleScreen;
        this.customSplashScreen = fresh.customSplashScreen;
        this.customPauseMenu = fresh.customPauseMenu;
        this.themeGlobalMenus = fresh.themeGlobalMenus;
        this.menuBackgroundBlur = fresh.menuBackgroundBlur;
        this.guiPanelOpacity = fresh.guiPanelOpacity;
        this.mobileSafeMode = fresh.mobileSafeMode;
        this.themePreset = fresh.themePreset;
        this.capeStyle = fresh.capeStyle;
        this.hudBackgroundAlpha = fresh.hudBackgroundAlpha;
        this.hudBorder = fresh.hudBorder;
        resetHudLayout();
        this.lowFireOffset = fresh.lowFireOffset;
        this.lowShieldOffset = fresh.lowShieldOffset;
        this.handItemScale = fresh.handItemScale;
        this.zoomFovMultiplier = fresh.zoomFovMultiplier;
        this.zoomMode = fresh.zoomMode;
        this.motionBlurStrength = fresh.motionBlurStrength;
        this.customTime = fresh.customTime;
        this.crosshairSize = fresh.crosshairSize;
        this.crosshairGap = fresh.crosshairGap;
        this.entityRenderDist = fresh.entityRenderDist;
        this.particleMaxDist = fresh.particleMaxDist;
        this.unfocusedFpsCap = fresh.unfocusedFpsCap;
        this.modules = new LinkedHashMap<>();
        ensureDefaults();
        AetherisTheme.applyPreset(this.themePreset);
        save();
    }

    public void resetHudLayout() {
        this.hudX = 8;
        this.hudY = 8;
        this.hudScale = 1.0f;
        this.keystrokesX = 8;
        this.keystrokesY = 128;
        this.keystrokesScale = 1.0f;
        this.armorX = -1;
        this.armorY = -1;
        this.armorScale = 1.0f;
        this.potionX = -1;
        this.potionY = 8;
        this.potionScale = 1.0f;
        save();
    }

    private void sanitizeAndApplyDefaults() {
        if (creditName == null || creditName.isBlank()) creditName = "mulakshpandey";
        if (themePreset == null || themePreset.isBlank()) themePreset = "Obsidian Cyan";
        if (capeStyle == null || capeStyle.isBlank()) capeStyle = "Obsidian Cyan";
        if (zoomMode == null || (!zoomMode.equals("Hold") && !zoomMode.equals("Toggle"))) zoomMode = "Hold";
        if (modules == null) modules = new LinkedHashMap<>();

        guiPanelOpacity = Math.max(0.15f, Math.min(0.90f, guiPanelOpacity));
        hudBackgroundAlpha = Math.max(0.0f, Math.min(0.90f, hudBackgroundAlpha));
        hudScale = Math.max(0.7f, Math.min(1.6f, hudScale));
        keystrokesScale = Math.max(0.7f, Math.min(1.6f, keystrokesScale));
        armorScale = Math.max(0.7f, Math.min(1.6f, armorScale));
        potionScale = Math.max(0.7f, Math.min(1.6f, potionScale));
        lowFireOffset = Math.max(-0.80f, Math.min(0.0f, lowFireOffset));
        lowShieldOffset = Math.max(-0.60f, Math.min(0.0f, lowShieldOffset));
        handItemScale = Math.max(0.40f, Math.min(1.20f, handItemScale));
        zoomFovMultiplier = Math.max(0.10, Math.min(0.75, zoomFovMultiplier));
        motionBlurStrength = Math.max(0.15f, Math.min(0.85f, motionBlurStrength));
        customTime = ((customTime % 24000) + 24000) % 24000;
        crosshairSize = Math.max(2f, Math.min(12f, crosshairSize));
        crosshairGap = Math.max(0f, Math.min(8f, crosshairGap));
        entityRenderDist = Math.max(16, Math.min(128, entityRenderDist));
        particleMaxDist = Math.max(8, Math.min(64, particleMaxDist));
        unfocusedFpsCap = Math.max(10, Math.min(60, unfocusedFpsCap));

        ensureDefaults();
        AetherisTheme.applyPreset(themePreset);
    }

    private void ensureDefaults() {
        modules.putIfAbsent("low_fire", true);
        modules.putIfAbsent("low_shield", true);
        modules.putIfAbsent("toggle_sprint", true);
        modules.putIfAbsent("no_hurt_cam", true);
        modules.putIfAbsent("cps_counter", true);
        modules.putIfAbsent("reach_display", true);

        modules.putIfAbsent("zoom", true);
        modules.putIfAbsent("clear_water", true);
        modules.putIfAbsent("no_pumpkin", true);

        modules.putIfAbsent("hud_master", true);
        modules.putIfAbsent("hud_badge", true);
        modules.putIfAbsent("hud_fps", true);
        modules.putIfAbsent("hud_ping", true);
        modules.putIfAbsent("hud_coords", true);
        modules.putIfAbsent("hud_armor", true);
        modules.putIfAbsent("hud_hide_f3", true);

        modules.putIfAbsent("skip_far_particles", true);
        modules.putIfAbsent("shadow_optimizer", true);

        modules.putIfAbsent("chat_5000", true);
    }

    public boolean isEnabled(String key) {
        return modules.getOrDefault(key, false);
    }

    public void setEnabled(String key, boolean value) {
        modules.put(key, value);
        save();
    }

    public boolean toggle(String key) {
        boolean next = !isEnabled(key);
        setEnabled(key, next);
        return next;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException ignored) {
            // Ignore write errors in read-only environments
        }
    }
}
