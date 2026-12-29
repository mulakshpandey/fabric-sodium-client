package com.example.sodiumclient.ui;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.option.SoundOptionsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

/**
 * Decides which vanilla and ModMenu screens receive the global Aetheris Obsidian theme.
 */
public final class AetherisScreenUtil {
    private AetherisScreenUtil() {}

    public static boolean shouldThemeScreen(Screen screen) {
        if (screen == null || !SodiumClientMod.CONFIG.themeGlobalMenus) {
            return false;
        }
        if (screen instanceof OptionsScreen
                || screen instanceof VideoOptionsScreen
                || screen instanceof SoundOptionsScreen
                || screen instanceof ControlsOptionsScreen
                || screen instanceof KeybindsScreen
                || screen instanceof GameOptionsScreen
                || screen instanceof MultiplayerScreen
                || screen instanceof SelectWorldScreen
                || screen instanceof PackScreen) {
            return true;
        }
        String name = screen.getClass().getName();
        return name.startsWith("com.terraformersmc.modmenu.")
                || name.startsWith("net.minecraft.client.gui.screen.multiplayer.")
                || name.startsWith("net.minecraft.client.gui.screen.world.")
                || name.startsWith("net.minecraft.client.gui.screen.option.")
                || name.startsWith("net.minecraft.client.gui.screen.pack.");
    }

    public static boolean shouldThemeCurrentWidgets() {
        if (!SodiumClientMod.CONFIG.themeGlobalMenus) {
            return false;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        Screen screen = mc.currentScreen;
        if (screen == null) {
            return false;
        }
        return shouldThemeScreen(screen) || screen instanceof ConnectScreen;
    }
}
