package com.example.sodiumclient.module;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import com.example.sodiumclient.gui.HudEditorScreen;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Single source of truth for ALL Aetheris Client v5.0 modules.
 * Every single entry here is wired to real working runtime behavior — zero dead or stub switches.
 */
public final class ModuleRegistry {
    private static final String[] ZOOM_MODES = {"Hold", "Toggle"};

    private ModuleRegistry() {}

    public static List<ModuleDef> buildAll(Screen parentScreen, Runnable refreshCallback) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientConfig c = SodiumClientMod.CONFIG;
        List<ModuleDef> list = new ArrayList<>(64);

        // === COMBAT (9 real modules) ===
        list.add(toggleSlider(ModuleCategory.COMBAT, "low_fire", "Low Fire",
                "Lowers first-person fire overlay.", c,
                new ModuleDef.SliderSpec("Height", -0.80, 0.00, 0.02,
                        () -> c.lowFireOffset,
                        v -> { c.lowFireOffset = (float) v; c.save(); },
                        v -> String.format("%.2f", v)),
                null));

        list.add(toggleSlider(ModuleCategory.COMBAT, "low_shield", "Low Shield",
                "Lowers shield model in first person.", c,
                new ModuleDef.SliderSpec("Offset", -0.60, 0.00, 0.02,
                        () -> c.lowShieldOffset,
                        v -> { c.lowShieldOffset = (float) v; c.save(); },
                        v -> String.format("%.2f", v)),
                null));

        list.add(toggleSlider(ModuleCategory.COMBAT, "small_hand_items", "Small Hand Items",
                "Scales held items cleanly in hand.", c,
                new ModuleDef.SliderSpec("Scale", 0.40, 1.20, 0.02,
                        () -> c.handItemScale,
                        v -> { c.handItemScale = (float) v; c.save(); },
                        v -> String.format("%.2fx", v)),
                null));

        list.add(toggleKey(ModuleCategory.COMBAT, "toggle_sprint", "Toggle Sprint",
                "Automatically sprint while moving forward.", c,
                SodiumClientMod.toggleSprintKey, "Key"));

        list.add(toggle(ModuleCategory.COMBAT, "toggle_sneak", "Toggle Sneak",
                "Holds sneak key while toggled on.", c, null));

        list.add(toggle(ModuleCategory.COMBAT, "no_hurt_cam", "No Hurt Cam",
                "Removes camera tilt shake on damage.", c, null));

        list.add(toggle(ModuleCategory.COMBAT, "cps_counter", "CPS Counter",
                "Displays live L/R clicks per second.", c, null));

        list.add(toggle(ModuleCategory.COMBAT, "hitboxes", "Entity Hitboxes",
                "Toggles F3+B entity hitbox outlines.", c, () -> {
                    if (mc.getEntityRenderDispatcher() != null) {
                        mc.getEntityRenderDispatcher().setRenderHitboxes(c.isEnabled("hitboxes"));
                    }
                }));

        list.add(toggle(ModuleCategory.COMBAT, "reach_display", "Reach Display",
                "Shows last attack reach in HUD.", c, null));

        // === VISUALS (10 real modules) ===
        list.add(toggleKey(ModuleCategory.VISUALS, "fullbright", "Fullbright",
                "Maxes world lightmap safely with Sodium.", c,
                SodiumClientMod.toggleFullbrightKey, "Key",
                () -> SodiumClientMod.lightmapDirtyFlag = true));

        list.add(new ModuleDef(ModuleCategory.VISUALS, "zoom", "Camera Zoom",
                "Smooth FOV zoom with Hold/Toggle mode.",
                true, () -> c.isEnabled("zoom"), v -> c.setEnabled("zoom", v),
                new ModuleDef.SliderSpec("FOV Mult", 0.10, 0.75, 0.01,
                        () -> c.zoomFovMultiplier,
                        v -> { c.zoomFovMultiplier = v; c.save(); },
                        v -> String.format("%.2fx", v)),
                new ModuleDef.DropdownSpec("Mode", ZOOM_MODES,
                        () -> c.zoomMode,
                        v -> { c.zoomMode = v; c.save(); }),
                SodiumClientMod.zoomKey, "Key", null));

        list.add(toggleSlider(ModuleCategory.VISUALS, "motion_blur", "Motion Blur",
                "World blur before HUD • " + com.example.sodiumclient.render.MotionBlurRenderer.getFboStatus(), c,
                new ModuleDef.SliderSpec("Strength", 0.15, 0.85, 0.02,
                        () -> c.motionBlurStrength,
                        v -> { c.motionBlurStrength = (float) v; c.save(); },
                        v -> Math.round(v * 100.0) + "%"),
                com.example.sodiumclient.render.MotionBlurRenderer::resetErrorPause));

        list.add(toggle(ModuleCategory.VISUALS, "static_fov", "Static FOV",
                "Disables sprint & speed FOV stretch.", c, null));

        list.add(toggle(ModuleCategory.VISUALS, "clear_water", "Clear Water",
                "Removes underwater overlay & thick fog.", c, null));

        list.add(toggle(ModuleCategory.VISUALS, "no_pumpkin", "No Pumpkin Blur",
                "Hides carved pumpkin screen overlay.", c, null));

        list.add(toggle(ModuleCategory.VISUALS, "no_nausea", "No Nausea/Vignette",
                "Hides nausea warp and dark vignette.", c, null));

        list.add(toggleSlider(ModuleCategory.VISUALS, "time_changer", "Time Changer",
                "Locks client-side sky & daylight time.", c,
                new ModuleDef.SliderSpec("Ticks", 0, 23900, 500,
                        () -> c.customTime,
                        v -> { c.customTime = (int) Math.round(v); c.save(); },
                        v -> String.format("%02d:00", ((int) Math.round(v) / 1000 + 6) % 24)),
                null));

        list.add(toggle(ModuleCategory.VISUALS, "weather_changer", "Clear Weather",
                "Hides rain and snow rendering.", c, null));

        list.add(new ModuleDef(ModuleCategory.VISUALS, "custom_crosshair", "Custom Crosshair",
                "Draws crisp vector cyan/violet crosshair.",
                true, () -> c.isEnabled("custom_crosshair"), v -> c.setEnabled("custom_crosshair", v),
                new ModuleDef.SliderSpec("Size", 2, 12, 1,
                        () -> c.crosshairSize,
                        v -> { c.crosshairSize = (float) v; c.save(); },
                        v -> Math.round(v) + "px"),
                null, null, null, null));

        // === HUD (16 real modules) ===
        list.add(new ModuleDef(ModuleCategory.HUD, "hud_master", "HUD Master",
                "Master switch for Aetheris overlays.",
                true, () -> c.isEnabled("hud_master"), v -> c.setEnabled("hud_master", v),
                new ModuleDef.SliderSpec("Scale", 0.7, 1.6, 0.05,
                        () -> c.hudScale,
                        v -> { c.hudScale = (float) v; c.save(); },
                        v -> String.format("%.2fx", v)),
                null, SodiumClientMod.toggleHudKey, "Key",
                new ModuleDef.ActionSpec("Edit HUD Layout", () -> mc.setScreen(new HudEditorScreen(parentScreen)))));

        list.add(new ModuleDef(ModuleCategory.HUD, "hud_bg_alpha", "HUD Background Alpha",
                "0% = pure floating text with shadow.",
                false, () -> true, v -> {},
                new ModuleDef.SliderSpec("Alpha", 0.0, 0.90, 0.05,
                        () -> c.hudBackgroundAlpha,
                        v -> { c.hudBackgroundAlpha = (float) v; c.save(); },
                        v -> Math.round(v * 100.0) + "%"),
                null, null, null, null));

        list.add(rawToggle(ModuleCategory.HUD, "hud_border", "HUD Border",
                "Shows subtle rounded border on HUD.",
                () -> c.hudBorder,
                v -> { c.hudBorder = v; c.save(); }));

        list.add(toggle(ModuleCategory.HUD, "hud_badge", "Watermark Badge",
                "Shows Aetheris v5.1.1 badge in HUD.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_fps", "FPS Counter",
                "Shows live frame rate in HUD.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_ping", "Ping Display",
                "Shows server latency in milliseconds.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_coords", "Coordinates",
                "Shows player X / Y / Z coordinates.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_compass", "Facing Direction",
                "Shows N/S/E/W heading & yaw.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_speed", "Speedometer",
                "Shows horizontal movement (b/s).", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_clock", "Game Clock",
                "Shows current world time (HH:MM).", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_ram", "RAM Monitor",
                "Shows JVM memory usage & bar.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_server_ip", "Server IP",
                "Shows active server address.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_keystrokes", "Keystrokes",
                "Draggable WASD / LMB / RMB / Space overlay.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_armor", "Armor HUD",
                "Draggable armor durability display.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_potion", "Potion HUD",
                "Draggable active status effect timers.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_hide_scoreboard", "Hide Scoreboard",
                "Hides the right-side scoreboard.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_hide_bossbar", "Hide Bossbar",
                "Hides top boss health bars.", c, null));
        list.add(toggle(ModuleCategory.HUD, "hud_hide_f3", "Hide on F3",
                "Auto-hides HUD when debug screen opens.", c, null));

        // === PERFORMANCE (8 real modules) ===
        list.add(toggleSlider(ModuleCategory.PERFORMANCE, "entity_render_dist", "Entity Distance Cull",
                "Skips rendering far entities for FPS.", c,
                new ModuleDef.SliderSpec("Max Dist", 16, 128, 4,
                        () -> c.entityRenderDist,
                        v -> { c.entityRenderDist = (int) Math.round(v); c.save(); },
                        v -> Math.round(v) + "m"),
                null));

        list.add(toggleSlider(ModuleCategory.PERFORMANCE, "skip_far_particles", "Far Particle Cull",
                "Drops distant particle spawns.", c,
                new ModuleDef.SliderSpec("Max Dist", 8, 64, 4,
                        () -> c.particleMaxDist,
                        v -> { c.particleMaxDist = (int) Math.round(v); c.save(); },
                        v -> Math.round(v) + "m"),
                null));

        list.add(toggle(ModuleCategory.PERFORMANCE, "item_entity_cull", "Cull Dropped Items",
                "Hides dropped item entities past 24m.", c, null));

        list.add(toggle(ModuleCategory.PERFORMANCE, "shadow_optimizer", "Disable Entity Shadows",
                "Saves GPU fill-rate on Zalith/mobile.", c, null));

        list.add(toggle(ModuleCategory.PERFORMANCE, "clouds_off", "Disable Clouds",
                "Skips cloud geometry render pass.", c, null));

        list.add(toggleSlider(ModuleCategory.PERFORMANCE, "smart_fps_limit", "Unfocused FPS Cap",
                "Lowers FPS when window loses focus.", c,
                new ModuleDef.SliderSpec("Idle FPS", 10, 60, 5,
                        () -> c.unfocusedFpsCap,
                        v -> { c.unfocusedFpsCap = (int) Math.round(v); c.save(); },
                        v -> Math.round(v) + " fps"),
                null));

        list.add(toggle(ModuleCategory.PERFORMANCE, "low_graphics_preset", "Minimal Video Preset",
                "Snapshots & applies low-end video opts.", c,
                () -> SodiumClientMod.applyVideoPreset(mc, c.isEnabled("low_graphics_preset"))));

        list.add(action(ModuleCategory.PERFORMANCE, "ram_cleaner_action", "RAM Cleaner",
                "Runs GC and reports freed heap MB.", "Clean RAM Now",
                () -> SodiumClientMod.cleanRam(mc)));

        // === CHAT (4 real modules) ===
        list.add(toggle(ModuleCategory.CHAT, "chat_timestamps", "Chat Timestamps",
                "Prepends [HH:mm] to incoming messages.", c, null));
        list.add(toggle(ModuleCategory.CHAT, "compact_chat", "Compact Chat",
                "Collapses repeated messages with [xN].", c, null));
        list.add(toggle(ModuleCategory.CHAT, "anti_spam", "Filter Blank Spam",
                "Blocks empty/whitespace spam lines.", c, null));
        list.add(toggle(ModuleCategory.CHAT, "chat_5000", "5000-Line History",
                "Expands chat scrollback from 100 to 5000.", c, null));

        // === UTILITY (4 real modules) ===
        list.add(toggle(ModuleCategory.UTILITY, "auto_gg", "Auto GG",
                "Sends 'gg' once after match win alerts.", c, null));
        list.add(toggle(ModuleCategory.UTILITY, "streamer_mode", "Streamer Mode",
                "Masks server IP & username in UI/HUD.", c, null));
        list.add(action(ModuleCategory.UTILITY, "open_keybinds", "Vanilla Keybinds",
                "Open Minecraft Controls Keybind screen.", "Open Keybinds",
                () -> {
                    if (mc.options != null) mc.setScreen(new KeybindsScreen(parentScreen, mc.options));
                }));
        list.add(action(ModuleCategory.UTILITY, "open_screenshots", "Screenshots Folder",
                "Opens game screenshots directory.", "Open Folder",
                () -> {
                    File dir = new File(mc.runDirectory, "screenshots");
                    if (!dir.exists()) dir.mkdirs();
                    Util.getOperatingSystem().open(dir);
                }));

        // === SETTINGS (real screen & theme controls) ===
        list.add(new ModuleDef(ModuleCategory.SETTINGS, "setting_theme", "UI Theme Palette",
                "Switches global cyan/violet accents live.",
                false, () -> true, v -> {},
                null,
                new ModuleDef.DropdownSpec("Theme", AetherisTheme.PRESETS,
                        () -> c.themePreset,
                        v -> {
                            c.themePreset = v;
                            AetherisTheme.applyPreset(v);
                            c.save();
                            if (refreshCallback != null) refreshCallback.run();
                        }),
                null, null, null));

        list.add(rawToggle(ModuleCategory.SETTINGS, "setting_title", "Custom Title Screen",
                "Obsidian glass home screen layout.",
                () -> c.customTitleScreen,
                v -> { c.customTitleScreen = v; c.save(); }));

        list.add(rawToggle(ModuleCategory.SETTINGS, "setting_splash", "Custom Loading Splash",
                "Animated obsidian Mojang splash.",
                () -> c.customSplashScreen,
                v -> { c.customSplashScreen = v; c.save(); }));

        list.add(rawToggle(ModuleCategory.SETTINGS, "setting_pause", "Custom Pause Menu",
                "Frosted ESC menu with live toggles.",
                () -> c.customPauseMenu,
                v -> { c.customPauseMenu = v; c.save(); }));

        list.add(rawToggle(ModuleCategory.SETTINGS, "setting_global_theme", "Global Menu Theme",
                "Restyles Options, MP, SP, Packs, ModMenu.",
                () -> c.themeGlobalMenus,
                v -> { c.themeGlobalMenus = v; c.save(); }));

        list.add(rawToggle(ModuleCategory.SETTINGS, "setting_menu_blur", "Menu Background Blur",
                "Vanilla blur behind menus (OFF = higher FPS).",
                () -> c.menuBackgroundBlur,
                v -> { c.menuBackgroundBlur = v; c.save(); }));

        list.add(new ModuleDef(ModuleCategory.SETTINGS, "setting_gui_opacity", "GUI Panel Opacity",
                "Tune ClickGUI & menu glass translucency.",
                false, () -> true, v -> {},
                new ModuleDef.SliderSpec("Opacity", 0.15, 0.90, 0.02,
                        () -> c.guiPanelOpacity,
                        v -> { c.guiPanelOpacity = (float) v; c.save(); },
                        v -> Math.round(v * 100.0) + "%"),
                null, null, null, null));

        list.add(rawToggle(ModuleCategory.SETTINGS, "setting_mobile_safe", "Mobile-Safe Mode",
                "Auto-pauses Motion Blur on GL errors.",
                () -> c.mobileSafeMode,
                v -> {
                    c.mobileSafeMode = v;
                    c.save();
                    com.example.sodiumclient.render.MotionBlurRenderer.resetErrorPause();
                }));

        list.add(new ModuleDef(ModuleCategory.SETTINGS, "setting_gui_key", "ClickGUI Keybind",
                "Rebind key that opens Aetheris ClickGUI.",
                false, () -> true, v -> {},
                null, null, SodiumClientMod.openGuiKey, "Open GUI", null));

        list.add(action(ModuleCategory.SETTINGS, "setting_hud_editor", "HUD Layout Editor",
                "Drag, snap, resize & reset HUD boxes.", "Edit HUD Layout",
                () -> mc.setScreen(new HudEditorScreen(parentScreen))));

        list.add(action(ModuleCategory.SETTINGS, "setting_reset", "Reset Configuration",
                "Restores default Aetheris v5.1.1 settings.", "Reset Defaults",
                () -> {
                    c.resetDefaults();
                    SodiumClientMod.notifyAction(mc, "Config reset to defaults");
                    if (refreshCallback != null) refreshCallback.run();
                }));

        return list;
    }

    private static ModuleDef toggle(ModuleCategory cat, String key, String name, String desc,
                                    ClientConfig c, Runnable onToggle) {
        return new ModuleDef(cat, key, name, desc, true,
                () -> c.isEnabled(key),
                v -> { c.setEnabled(key, v); if (onToggle != null) onToggle.run(); },
                null, null, null, null, null);
    }

    private static ModuleDef rawToggle(ModuleCategory cat, String key, String name, String desc,
                                       java.util.function.BooleanSupplier getter,
                                       java.util.function.Consumer<Boolean> setter) {
        return new ModuleDef(cat, key, name, desc, true, getter, setter, null, null, null, null, null);
    }

    private static ModuleDef toggleSlider(ModuleCategory cat, String key, String name, String desc,
                                          ClientConfig c, ModuleDef.SliderSpec slider, Runnable onToggle) {
        return new ModuleDef(cat, key, name, desc, true,
                () -> c.isEnabled(key),
                v -> { c.setEnabled(key, v); if (onToggle != null) onToggle.run(); },
                slider, null, null, null, null);
    }

    private static ModuleDef toggleKey(ModuleCategory cat, String key, String name, String desc,
                                       ClientConfig c, KeyBinding kb, String kbLabel) {
        return toggleKey(cat, key, name, desc, c, kb, kbLabel, null);
    }

    private static ModuleDef toggleKey(ModuleCategory cat, String key, String name, String desc,
                                       ClientConfig c, KeyBinding kb, String kbLabel, Runnable onToggle) {
        return new ModuleDef(cat, key, name, desc, true,
                () -> c.isEnabled(key),
                v -> {
                    c.setEnabled(key, v);
                    if (onToggle != null) onToggle.run();
                },
                null, null, kb, kbLabel, null);
    }

    private static ModuleDef action(ModuleCategory cat, String key, String name, String desc,
                                    String btnLabel, Runnable callback) {
        return new ModuleDef(cat, key, name, desc, false, () -> true, v -> {},
                null, null, null, null, new ModuleDef.ActionSpec(btnLabel, callback));
    }
}
