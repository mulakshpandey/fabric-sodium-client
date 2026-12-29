package com.example.sodiumclient.gui;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ClientScreen extends Screen {
    private enum Tab {
        HUD("HUD"),
        PVP("PvP"),
        FPS("FPS Boost"),
        VISUALS("Visuals");

        final String label;
        Tab(String label) { this.label = label; }
    }

    private Tab activeTab = Tab.PVP;

    public ClientScreen() {
        super(Text.literal("Sodium Client v2"));
    }

    @Override
    protected void init() {
        this.clearChildren();
        ClientConfig c = SodiumClientMod.CONFIG;

        int centerX = this.width / 2;
        int startY = 38;

        // Tab buttons
        int tabWidth = 76;
        int totalTabsW = tabWidth * Tab.values().length + 6 * (Tab.values().length - 1);
        int tabX = centerX - totalTabsW / 2;
        for (Tab tab : Tab.values()) {
            String prefix = (tab == activeTab) ? "§b§l" : "§7";
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(prefix + tab.label),
                    btn -> {
                        activeTab = tab;
                        this.init();
                    }
            ).dimensions(tabX, startY, tabWidth, 20).build());
            tabX += tabWidth + 6;
        }

        int gridY = startY + 32;
        int colW = 152;
        int gap = 8;
        int leftX = centerX - colW - gap / 2;
        int rightX = centerX + gap / 2;
        int idx = 0;

        switch (activeTab) {
            case HUD -> {
                idx = addToggle(leftX, rightX, gridY, colW, idx, "HUD Master", () -> c.showHud, v -> c.showHud = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Sodium Badge", () -> c.showSodiumBadge, v -> c.showSodiumBadge = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "FPS Counter", () -> c.showFps, v -> c.showFps = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Coordinates", () -> c.showCoords, v -> c.showCoords = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Direction", () -> c.showDirection, v -> c.showDirection = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Biome", () -> c.showBiome, v -> c.showBiome = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Ping", () -> c.showPing, v -> c.showPing = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "CPS (L/R)", () -> c.showCps, v -> c.showCps = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Speed (BPS)", () -> c.showSpeed, v -> c.showSpeed = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Armor HUD", () -> c.showArmorHud, v -> c.showArmorHud = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Game Time", () -> c.showTime, v -> c.showTime = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Compact HUD", () -> c.compactHud, v -> c.compactHud = v);
            }
            case PVP -> {
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Low Fire", () -> c.lowFire, v -> c.lowFire = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Low Shield", () -> c.lowShield, v -> c.lowShield = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Small Hand Items", () -> c.smallHandItems, v -> c.smallHandItems = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Toggle Sprint", () -> c.toggleSprint, v -> c.toggleSprint = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "No Hurt Cam", () -> c.noHurtCam, v -> c.noHurtCam = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "No Underwater Overlay", () -> c.hideUnderwaterOverlay, v -> c.hideUnderwaterOverlay = v);
            }
            case FPS -> {
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Clouds Off", () -> c.fastCloudsOff, v -> c.fastCloudsOff = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Minimal Particles", () -> c.minimalParticles, v -> c.minimalParticles = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "No Smooth Light", () -> c.disableSmoothLighting, v -> c.disableSmoothLighting = v);
                idx = addToggle(leftX, rightX, gridY, colW, idx, "No Entity Shadows", () -> c.disableEntityShadows, v -> c.disableEntityShadows = v);

                addDrawableChild(ButtonWidget.builder(
                        Text.literal("§a§lApply Low-End FPS Preset"),
                        btn -> {
                            SodiumClientMod.applyFpsPreset(this.client);
                            this.init();
                        }
                ).dimensions(centerX - 110, gridY + 60, 220, 22).build());
            }
            case VISUALS -> {
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Fullbright (G)", () -> c.fullbright, v -> {
                    c.fullbright = v;
                    SodiumClientMod.applyFullbright(this.client);
                });
                idx = addToggle(leftX, rightX, gridY, colW, idx, "Hide HUD on F3", () -> c.hideDebugInHud, v -> c.hideDebugInHud = v);

                String zoomText = String.format("Zoom Factor: %.2fx", c.zoomFovMultiplier);
                addDrawableChild(ButtonWidget.builder(
                        Text.literal(zoomText),
                        btn -> {
                            if (c.zoomFovMultiplier > 0.40) c.zoomFovMultiplier = 0.20;
                            else if (c.zoomFovMultiplier > 0.30) c.zoomFovMultiplier = 0.45;
                            else if (c.zoomFovMultiplier > 0.22) c.zoomFovMultiplier = 0.35;
                            else c.zoomFovMultiplier = 0.25;
                            c.save();
                            this.init();
                        }
                ).dimensions(centerX - 80, gridY + 32, 160, 20).build());
            }
        }

        // Done button
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Done"),
                btn -> this.close()
        ).dimensions(centerX - 60, this.height - 32, 120, 20).build());
    }

    private int addToggle(int leftX, int rightX, int startY, int w, int idx, String label,
                          BooleanSupplier getter, Consumer<Boolean> setter) {
        int col = idx % 2;
        int row = idx / 2;
        int x = (col == 0) ? leftX : rightX;
        int y = startY + row * 24;
        boolean state = getter.getAsBoolean();
        Text text = Text.literal(label + ": " + (state ? "§aON" : "§cOFF"));
        addDrawableChild(ButtonWidget.builder(text, btn -> {
            setter.accept(!getter.getAsBoolean());
            SodiumClientMod.CONFIG.save();
            this.init();
        }).dimensions(x, y, w, 20).build());
        return idx + 1;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xB00D1117);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§b§lSodium Client v2.0 §8| §7PvP & FPS Suite"),
                this.width / 2,
                14,
                0xFFFFFF
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
