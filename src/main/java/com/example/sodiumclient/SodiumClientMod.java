package com.example.sodiumclient;

import com.example.sodiumclient.config.ClientConfig;
import com.example.sodiumclient.hud.HudOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SodiumClientMod implements ClientModInitializer {
    public static final String MOD_ID = "sodiumclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ClientConfig CONFIG = ClientConfig.load();
    public static boolean sodiumLoaded = false;
    public static boolean zoomActive = false;

    private static KeyBinding toggleHudKey;
    private static KeyBinding toggleFullbrightKey;
    private static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        sodiumLoaded = FabricLoader.getInstance().isModLoaded("sodium");
        LOGGER.info("Sodium Client initialized (Sodium detected: {})", sodiumLoaded);

        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sodiumclient.toggle_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.sodiumclient.main"
        ));

        toggleFullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sodiumclient.toggle_fullbright",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.sodiumclient.main"
        ));

        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sodiumclient.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.sodiumclient.main"
        ));

        HudRenderCallback.EVENT.register(new HudOverlay());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }

            while (toggleHudKey.wasPressed()) {
                CONFIG.showHud = !CONFIG.showHud;
                CONFIG.save();
                client.player.sendMessage(
                        Text.literal("§b[SodiumClient]§r HUD " + (CONFIG.showHud ? "§aON" : "§cOFF")),
                        true
                );
            }

            while (toggleFullbrightKey.wasPressed()) {
                CONFIG.fullbright = !CONFIG.fullbright;
                CONFIG.save();
                if (CONFIG.fullbright) {
                    client.options.getGamma().setValue(16.0);
                } else {
                    client.options.getGamma().setValue(1.0);
                }
                client.player.sendMessage(
                        Text.literal("§b[SodiumClient]§r Fullbright " + (CONFIG.fullbright ? "§aON" : "§cOFF")),
                        true
                );
            }

            zoomActive = zoomKey.isPressed();
        });
    }
}
