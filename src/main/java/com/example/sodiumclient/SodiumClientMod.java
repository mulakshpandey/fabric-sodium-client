package com.example.sodiumclient;

import com.example.sodiumclient.config.ClientConfig;
import com.example.sodiumclient.gui.ClientScreen;
import com.example.sodiumclient.hud.HudOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;

public class SodiumClientMod implements ClientModInitializer {
    public static final String MOD_ID = "sodiumclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ClientConfig CONFIG = ClientConfig.load();
    public static boolean sodiumLoaded = false;
    public static boolean zoomActive = false;

    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean prevAttackPressed = false;
    private static boolean prevUsePressed = false;

    private static KeyBinding openGuiKey;
    private static KeyBinding toggleHudKey;
    private static KeyBinding toggleFullbrightKey;
    private static KeyBinding toggleSprintKey;
    private static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        sodiumLoaded = FabricLoader.getInstance().isModLoaded("sodium");
        LOGGER.info("Sodium Client v2.0 initialized (Sodium detected: {})", sodiumLoaded);

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sodiumclient.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.sodiumclient.main"
        ));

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

        toggleSprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sodiumclient.toggle_sprint",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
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

            while (openGuiKey.wasPressed()) {
                client.setScreen(new ClientScreen());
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
                applyFullbright(client);
                client.player.sendMessage(
                        Text.literal("§b[SodiumClient]§r Fullbright " + (CONFIG.fullbright ? "§aON" : "§cOFF")),
                        true
                );
            }

            while (toggleSprintKey.wasPressed()) {
                CONFIG.toggleSprint = !CONFIG.toggleSprint;
                CONFIG.save();
                client.player.sendMessage(
                        Text.literal("§b[SodiumClient]§r Toggle Sprint " + (CONFIG.toggleSprint ? "§aON" : "§cOFF")),
                        true
                );
            }

            if (CONFIG.toggleSprint && client.options.forwardKey.isPressed()
                    && !client.player.isSneaking() && !client.player.horizontalCollision) {
                client.player.setSprinting(true);
            }

            zoomActive = zoomKey.isPressed();

            // CPS tracking
            long now = System.currentTimeMillis();
            boolean attackPressed = client.options.attackKey.isPressed();
            boolean usePressed = client.options.useKey.isPressed();
            if (attackPressed && !prevAttackPressed) {
                LEFT_CLICKS.addLast(now);
            }
            if (usePressed && !prevUsePressed) {
                RIGHT_CLICKS.addLast(now);
            }
            prevAttackPressed = attackPressed;
            prevUsePressed = usePressed;
            pruneClicks(LEFT_CLICKS, now);
            pruneClicks(RIGHT_CLICKS, now);
        });
    }

    public static void applyFullbright(MinecraftClient client) {
        if (client == null || client.options == null) return;
        client.options.getGamma().setValue(CONFIG.fullbright ? 16.0 : 1.0);
    }

    public static void applyFpsPreset(MinecraftClient client) {
        if (client == null || client.options == null) return;
        client.options.getGraphicsMode().setValue(GraphicsMode.FAST);
        if (CONFIG.fastCloudsOff) {
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        }
        if (CONFIG.minimalParticles) {
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
        }
        if (CONFIG.disableSmoothLighting) {
            client.options.getAo().setValue(false);
        }
        if (CONFIG.disableEntityShadows) {
            client.options.getEntityShadows().setValue(false);
        }
        client.options.getEnableVsync().setValue(false);
        client.options.getMipmapLevels().setValue(0);
        client.options.write();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("§b[SodiumClient]§r §aLow-End FPS Preset applied!"), true);
        }
    }

    public static int getLeftCps() {
        pruneClicks(LEFT_CLICKS, System.currentTimeMillis());
        return LEFT_CLICKS.size();
    }

    public static int getRightCps() {
        pruneClicks(RIGHT_CLICKS, System.currentTimeMillis());
        return RIGHT_CLICKS.size();
    }

    private static void pruneClicks(Deque<Long> deque, long now) {
        while (!deque.isEmpty() && now - deque.peekFirst() > 1000L) {
            deque.removeFirst();
        }
    }
}
