package com.example.sodiumclient;

import com.example.sodiumclient.config.ClientConfig;
import com.example.sodiumclient.gui.AetherisClickGui;
import com.example.sodiumclient.gui.InstalledModsScreen;
import com.example.sodiumclient.hud.HudOverlay;
import com.example.sodiumclient.ui.AetherisTheme;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Constructor;
import java.util.ArrayDeque;
import java.util.Deque;

public class SodiumClientMod implements ClientModInitializer {
    public static final String MOD_ID = "sodiumclient";
    public static final String VERSION = "5.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger("AetherisClient");
    public static final long SESSION_START_MS = System.currentTimeMillis();

    public static ClientConfig CONFIG = ClientConfig.load();
    public static boolean sodiumLoaded = false;
    public static boolean modMenuLoaded = false;
    public static boolean zoomActive = false;
    public static volatile boolean lightmapDirtyFlag = true;

    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean prevAttackPressed = false;
    private static boolean prevUsePressed = false;
    private static boolean zoomToggleState = false;
    private static boolean prevSneakForced = false;

    private static double lastReachBlocks = 0.0;
    private static long lastReachTimeMs = 0L;

    private static boolean fpsThrottled = false;
    private static int savedMaxFps = 120;

    public static KeyBinding openGuiKey;
    public static KeyBinding toggleHudKey;
    public static KeyBinding toggleFullbrightKey;
    public static KeyBinding toggleSprintKey;
    public static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        sodiumLoaded = FabricLoader.getInstance().isModLoaded("sodium");
        modMenuLoaded = FabricLoader.getInstance().isModLoaded("modmenu");
        AetherisTheme.applyPreset(CONFIG.themePreset);
        LOGGER.info("Aetheris Client v{} initialized (Sodium: {}, ModMenu: {})", VERSION, sodiumLoaded, modMenuLoaded);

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

        // Real reach distance measurement on attack
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && player != null && entity != null) {
                Vec3d eye = player.getEyePos();
                Box box = entity.getBoundingBox();
                double cx = Math.max(box.minX, Math.min(eye.x, box.maxX));
                double cy = Math.max(box.minY, Math.min(eye.y, box.maxY));
                double cz = Math.max(box.minZ, Math.min(eye.z, box.maxZ));
                lastReachBlocks = eye.distanceTo(new Vec3d(cx, cy, cz));
                lastReachTimeMs = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        // Dynamic unfocused FPS limiter (works even on menus)
        if (client.options != null) {
            boolean shouldThrottle = CONFIG.isEnabled("smart_fps_limit") && !client.isWindowFocused();
            if (shouldThrottle && !fpsThrottled) {
                savedMaxFps = client.options.getMaxFps().getValue();
                client.options.getMaxFps().setValue(CONFIG.unfocusedFpsCap);
                fpsThrottled = true;
            } else if (!shouldThrottle && fpsThrottled) {
                client.options.getMaxFps().setValue(Math.max(10, Math.min(260, savedMaxFps)));
                fpsThrottled = false;
            }
        }

        // Allow opening ClickGUI even without world if user presses Right Shift
        while (openGuiKey.wasPressed()) {
            if (client.currentScreen instanceof AetherisClickGui) {
                client.setScreen(null);
            } else {
                client.setScreen(new AetherisClickGui(client.currentScreen));
            }
        }

        if (client.player == null) {
            zoomActive = false;
            zoomToggleState = false;
            return;
        }

        while (toggleHudKey.wasPressed()) {
            boolean on = CONFIG.toggle("hud_master");
            notifyAction(client, "HUD " + (on ? "ON" : "OFF"));
        }

        while (toggleFullbrightKey.wasPressed()) {
            boolean on = CONFIG.toggle("fullbright");
            lightmapDirtyFlag = true;
            notifyAction(client, "Fullbright " + (on ? "ON" : "OFF"));
        }

        while (toggleSprintKey.wasPressed()) {
            boolean on = CONFIG.toggle("toggle_sprint");
            notifyAction(client, "Toggle Sprint " + (on ? "ON" : "OFF"));
        }

        // Sync Entity Hitboxes
        if (client.getEntityRenderDispatcher() != null) {
            client.getEntityRenderDispatcher().setRenderHitboxes(CONFIG.isEnabled("hitboxes"));
        }

        // Toggle Sprint
        if (CONFIG.isEnabled("toggle_sprint")
                && client.options.forwardKey.isPressed()
                && !client.player.isSneaking()
                && !client.player.horizontalCollision
                && client.currentScreen == null) {
            client.player.setSprinting(true);
        }

        // Toggle Sneak (releases cleanly when toggled OFF)
        boolean sneakWanted = CONFIG.isEnabled("toggle_sneak") && client.currentScreen == null;
        if (sneakWanted) {
            client.options.sneakKey.setPressed(true);
            prevSneakForced = true;
        } else if (prevSneakForced) {
            client.options.sneakKey.setPressed(false);
            prevSneakForced = false;
        }

        // Zoom (Hold or Toggle mode)
        if (!CONFIG.isEnabled("zoom")) {
            zoomActive = false;
            zoomToggleState = false;
        } else if ("Toggle".equals(CONFIG.zoomMode)) {
            while (zoomKey.wasPressed()) {
                zoomToggleState = !zoomToggleState;
            }
            zoomActive = zoomToggleState;
        } else {
            zoomToggleState = false;
            zoomActive = zoomKey.isPressed() && client.currentScreen == null;
        }

        // Real CPS tracking
        long now = System.currentTimeMillis();
        boolean attackPressed = client.options.attackKey.isPressed() && client.currentScreen == null;
        boolean usePressed = client.options.useKey.isPressed() && client.currentScreen == null;
        if (attackPressed && !prevAttackPressed) LEFT_CLICKS.addLast(now);
        if (usePressed && !prevUsePressed) RIGHT_CLICKS.addLast(now);
        prevAttackPressed = attackPressed;
        prevUsePressed = usePressed;
        pruneClicks(LEFT_CLICKS, now);
        pruneClicks(RIGHT_CLICKS, now);
    }

    public static void notifyAction(MinecraftClient client, String message) {
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("§b[Aetheris] §f" + message), true);
        }
    }

    public static void applyVideoPreset(MinecraftClient client, boolean enable) {
        if (client == null || client.options == null) return;
        if (enable) {
            if (!CONFIG.presetSnapshotValid) {
                CONFIG.savedAo = client.options.getAo().getValue() ? 1 : 0;
                CONFIG.savedParticles = client.options.getParticles().getValue().ordinal();
                CONFIG.savedClouds = client.options.getCloudRenderMode().getValue().ordinal();
                CONFIG.savedGraphics = client.options.getGraphicsMode().getValue().ordinal();
                CONFIG.savedEntityShadows = client.options.getEntityShadows().getValue() ? 1 : 0;
                CONFIG.savedMipmaps = client.options.getMipmapLevels().getValue();
                CONFIG.savedVsync = client.options.getEnableVsync().getValue() ? 1 : 0;
                CONFIG.presetSnapshotValid = true;
            }
            client.options.getGraphicsMode().setValue(GraphicsMode.FAST);
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            client.options.getAo().setValue(false);
            client.options.getEntityShadows().setValue(false);
            client.options.getEnableVsync().setValue(false);
            client.options.getMipmapLevels().setValue(0);
            client.options.write();
            CONFIG.save();
            notifyAction(client, "Minimal Video Preset enabled");
        } else if (CONFIG.presetSnapshotValid) {
            client.options.getAo().setValue(CONFIG.savedAo != 0);
            client.options.getParticles().setValue(ParticlesMode.values()[Math.min(CONFIG.savedParticles, ParticlesMode.values().length - 1)]);
            client.options.getCloudRenderMode().setValue(CloudRenderMode.values()[Math.min(CONFIG.savedClouds, CloudRenderMode.values().length - 1)]);
            client.options.getGraphicsMode().setValue(GraphicsMode.values()[Math.min(CONFIG.savedGraphics, GraphicsMode.values().length - 1)]);
            client.options.getEntityShadows().setValue(CONFIG.savedEntityShadows != 0);
            client.options.getMipmapLevels().setValue(Math.max(0, Math.min(4, CONFIG.savedMipmaps)));
            client.options.getEnableVsync().setValue(CONFIG.savedVsync != 0);
            CONFIG.presetSnapshotValid = false;
            client.options.write();
            CONFIG.save();
            notifyAction(client, "Original Video Settings restored");
        }
    }

    public static void cleanRam(MinecraftClient client) {
        Runtime rt = Runtime.getRuntime();
        long before = rt.totalMemory() - rt.freeMemory();
        System.gc();
        long after = rt.totalMemory() - rt.freeMemory();
        long freedMb = Math.max(0L, (before - after) / (1024L * 1024L));
        notifyAction(client, "RAM cleaned (freed ~" + freedMb + " MB)");
    }

    public static void openModsScreen(Screen parent) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (modMenuLoaded) {
            try {
                Class<?> modsClass = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
                Constructor<?> ctor = modsClass.getConstructor(Screen.class);
                Screen screen = (Screen) ctor.newInstance(parent);
                mc.setScreen(screen);
                return;
            } catch (Throwable t) {
                LOGGER.warn("ModMenu screen unavailable, opening Aetheris Installed Mods screen", t);
            }
        }
        mc.setScreen(new InstalledModsScreen(parent));
    }

    public static String getDisplayPlayerName(MinecraftClient mc) {
        if (CONFIG.isEnabled("streamer_mode")) {
            return "Aetheris User";
        }
        if (mc != null && mc.getSession() != null) {
            return mc.getSession().getUsername();
        }
        return "Player";
    }

    public static String getDisplayServerAddress(MinecraftClient mc) {
        if (CONFIG.isEnabled("streamer_mode")) {
            return "Hidden";
        }
        if (mc != null && mc.getCurrentServerEntry() != null && mc.getCurrentServerEntry().address != null) {
            return mc.getCurrentServerEntry().address;
        }
        return (mc != null && mc.isInSingleplayer()) ? "Singleplayer" : "Offline";
    }

    public static String getFormattedSessionTime() {
        long secs = Math.max(0L, (System.currentTimeMillis() - SESSION_START_MS) / 1000L);
        long h = secs / 3600L;
        long m = (secs % 3600L) / 60L;
        long s = secs % 60L;
        return (h > 0) ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
    }

    public static double getLastReachBlocks() {
        if (System.currentTimeMillis() - lastReachTimeMs > 4000L) {
            return 0.0;
        }
        return lastReachBlocks;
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
