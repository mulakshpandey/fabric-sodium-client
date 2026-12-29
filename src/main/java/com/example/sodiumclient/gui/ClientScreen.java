package com.example.sodiumclient.gui;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ClientScreen extends Screen {
    private enum Tab {
        COMBAT("Combat"),
        VISUALS("Visuals"),
        HUD("HUD"),
        FPS("FPS"),
        MISC("Misc");

        final String label;
        Tab(String label) { this.label = label; }
    }

    private record ModuleEntry(
            Tab tab,
            String name,
            BooleanSupplier getter,
            Consumer<Boolean> setter,
            Supplier<String> valueLabel,
            Runnable onDecrease,
            Runnable onIncrease
    ) {
        ModuleEntry(Tab tab, String name, BooleanSupplier getter, Consumer<Boolean> setter) {
            this(tab, name, getter, setter, null, null, null);
        }
    }

    private Tab activeTab = Tab.COMBAT;
    private String searchQuery = "";
    private TextFieldWidget searchField;

    public ClientScreen() {
        super(Text.literal("Sodium Client v3"));
    }

    private List<ModuleEntry> buildModules(ClientConfig c) {
        List<ModuleEntry> list = new ArrayList<>();

        // COMBAT (PvP QoL)
        list.add(new ModuleEntry(Tab.COMBAT, "Low Fire", () -> c.lowFire, v -> c.lowFire = v,
                () -> String.format("%.2f", c.lowFireOffset),
                () -> c.lowFireOffset = Math.max(-0.80f, c.lowFireOffset - 0.05f),
                () -> c.lowFireOffset = Math.min(0.00f, c.lowFireOffset + 0.05f)));
        list.add(new ModuleEntry(Tab.COMBAT, "Low Shield", () -> c.lowShield, v -> c.lowShield = v,
                () -> String.format("%.2f", c.lowShieldOffset),
                () -> c.lowShieldOffset = Math.max(-0.60f, c.lowShieldOffset - 0.04f),
                () -> c.lowShieldOffset = Math.min(0.00f, c.lowShieldOffset + 0.04f)));
        list.add(new ModuleEntry(Tab.COMBAT, "Small Hand Items", () -> c.smallHandItems, v -> c.smallHandItems = v,
                () -> String.format("%.2fx", c.handItemScale),
                () -> c.handItemScale = Math.max(0.40f, c.handItemScale - 0.05f),
                () -> c.handItemScale = Math.min(1.20f, c.handItemScale + 0.05f)));
        list.add(new ModuleEntry(Tab.COMBAT, "Toggle Sprint", () -> c.toggleSprint, v -> c.toggleSprint = v));
        list.add(new ModuleEntry(Tab.COMBAT, "No Hurt Cam", () -> c.noHurtCam, v -> c.noHurtCam = v));
        list.add(new ModuleEntry(Tab.COMBAT, "No Underwater", () -> c.hideUnderwaterOverlay, v -> c.hideUnderwaterOverlay = v));

        // VISUALS
        list.add(new ModuleEntry(Tab.VISUALS, "Fullbright (G)", () -> c.fullbright, v -> {
            c.fullbright = v;
            SodiumClientMod.applyFullbright(this.client);
        }));
        list.add(new ModuleEntry(Tab.VISUALS, "Zoom Factor", () -> SodiumClientMod.zoomActive, v -> {},
                () -> String.format("%.2fx", c.zoomFovMultiplier),
                () -> c.zoomFovMultiplier = Math.max(0.10, c.zoomFovMultiplier - 0.05),
                () -> c.zoomFovMultiplier = Math.min(0.75, c.zoomFovMultiplier + 0.05)));
        list.add(new ModuleEntry(Tab.VISUALS, "Motion Blur", () -> c.motionBlur, v -> c.motionBlur = v,
                () -> String.format("%d%%", Math.round(c.motionBlurStrength * 100f)),
                () -> c.motionBlurStrength = Math.max(0.05f, c.motionBlurStrength - 0.05f),
                () -> c.motionBlurStrength = Math.min(0.60f, c.motionBlurStrength + 0.05f)));
        list.add(new ModuleEntry(Tab.VISUALS, "Hide HUD on F3", () -> c.hideDebugInHud, v -> c.hideDebugInHud = v));

        // HUD
        list.add(new ModuleEntry(Tab.HUD, "HUD Master", () -> c.showHud, v -> c.showHud = v,
                () -> String.format("%.1fx", c.hudScale),
                () -> c.hudScale = Math.max(0.7f, c.hudScale - 0.1f),
                () -> c.hudScale = Math.min(1.5f, c.hudScale + 0.1f)));
        list.add(new ModuleEntry(Tab.HUD, "Sodium Badge", () -> c.showSodiumBadge, v -> c.showSodiumBadge = v));
        list.add(new ModuleEntry(Tab.HUD, "FPS Counter", () -> c.showFps, v -> c.showFps = v));
        list.add(new ModuleEntry(Tab.HUD, "CPS (L/R)", () -> c.showCps, v -> c.showCps = v));
        list.add(new ModuleEntry(Tab.HUD, "Ping", () -> c.showPing, v -> c.showPing = v));
        list.add(new ModuleEntry(Tab.HUD, "Coordinates", () -> c.showCoords, v -> c.showCoords = v));
        list.add(new ModuleEntry(Tab.HUD, "Direction", () -> c.showDirection, v -> c.showDirection = v));
        list.add(new ModuleEntry(Tab.HUD, "Speed (BPS)", () -> c.showSpeed, v -> c.showSpeed = v));
        list.add(new ModuleEntry(Tab.HUD, "Biome", () -> c.showBiome, v -> c.showBiome = v));
        list.add(new ModuleEntry(Tab.HUD, "Game Time", () -> c.showTime, v -> c.showTime = v));
        list.add(new ModuleEntry(Tab.HUD, "Armor HUD", () -> c.showArmorHud, v -> c.showArmorHud = v));
        list.add(new ModuleEntry(Tab.HUD, "Compact HUD", () -> c.compactHud, v -> c.compactHud = v));

        // FPS BOOST
        list.add(new ModuleEntry(Tab.FPS, "True FPS Boost", () -> c.trueFpsBoost, v -> c.trueFpsBoost = v,
                () -> c.entityRenderDist + "m",
                () -> c.entityRenderDist = Math.max(16, c.entityRenderDist - 8),
                () -> c.entityRenderDist = Math.min(128, c.entityRenderDist + 8)));
        list.add(new ModuleEntry(Tab.FPS, "Skip Far Particles", () -> c.skipFarParticles, v -> c.skipFarParticles = v));
        list.add(new ModuleEntry(Tab.FPS, "Clouds Off", () -> c.fastCloudsOff, v -> c.fastCloudsOff = v));
        list.add(new ModuleEntry(Tab.FPS, "Minimal Particles", () -> c.minimalParticles, v -> c.minimalParticles = v));
        list.add(new ModuleEntry(Tab.FPS, "No Smooth Light", () -> c.disableSmoothLighting, v -> c.disableSmoothLighting = v));
        list.add(new ModuleEntry(Tab.FPS, "No Entity Shadows", () -> c.disableEntityShadows, v -> c.disableEntityShadows = v));

        // MISC
        list.add(new ModuleEntry(Tab.MISC, "Custom Title Screen", () -> c.customTitleScreen, v -> c.customTitleScreen = v));

        return list;
    }

    @Override
    protected void init() {
        this.clearChildren();
        ClientConfig c = SodiumClientMod.CONFIG;

        int centerX = this.width / 2;

        // Search bar
        searchField = new TextFieldWidget(this.textRenderer, centerX - 110, 28, 220, 18, Text.literal("Search modules..."));
        searchField.setPlaceholder(Text.literal("§8Search modules..."));
        searchField.setText(searchQuery);
        searchField.setChangedListener(text -> {
            searchQuery = text;
            this.init();
        });
        addDrawableChild(searchField);

        // Tabs
        int tabY = 52;
        int tabW = 64;
        int gap = 5;
        int totalW = Tab.values().length * tabW + (Tab.values().length - 1) * gap;
        int tabX = centerX - totalW / 2;
        for (Tab tab : Tab.values()) {
            String prefix = (tab == activeTab && searchQuery.isBlank()) ? "§b§l" : "§7";
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(prefix + tab.label),
                    btn -> {
                        activeTab = tab;
                        searchQuery = "";
                        this.init();
                    }
            ).dimensions(tabX, tabY, tabW, 18).build());
            tabX += tabW + gap;
        }

        // Filter modules
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        List<ModuleEntry> filtered = new ArrayList<>();
        for (ModuleEntry m : buildModules(c)) {
            if (!q.isEmpty()) {
                if (m.name.toLowerCase(Locale.ROOT).contains(q)) {
                    filtered.add(m);
                }
            } else if (m.tab == activeTab) {
                filtered.add(m);
            }
        }

        int y = 78;
        int rowW = 320;
        int rowX = centerX - rowW / 2;
        for (ModuleEntry m : filtered) {
            if (y > this.height - 56) break;
            boolean hasVal = (m.valueLabel != null && m.onDecrease != null && m.onIncrease != null);
            int toggleW = hasVal ? 196 : rowW;

            boolean state = m.getter.getAsBoolean();
            String label = m.name + ": " + (state ? "§aON" : "§cOFF");
            addDrawableChild(ButtonWidget.builder(Text.literal(label), btn -> {
                m.setter.accept(!m.getter.getAsBoolean());
                c.save();
                this.init();
            }).dimensions(rowX, y, toggleW, 20).build());

            if (hasVal) {
                int valX = rowX + toggleW + 4;
                addDrawableChild(ButtonWidget.builder(Text.literal("§c-"), btn -> {
                    m.onDecrease.run();
                    c.save();
                    this.init();
                }).dimensions(valX, y, 22, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("§f" + m.valueLabel.get()), btn -> {})
                        .dimensions(valX + 24, y, 70, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("§a+"), btn -> {
                    m.onIncrease.run();
                    c.save();
                    this.init();
                }).dimensions(valX + 96, y, 22, 20).build());
            }

            y += 23;
        }

        if (activeTab == Tab.FPS && q.isEmpty() && y <= this.height - 56) {
            addDrawableChild(ButtonWidget.builder(
                    Text.literal("§a§lApply FPS Preset"),
                    btn -> {
                        SodiumClientMod.applyFpsPreset(this.client);
                        this.init();
                    }
            ).dimensions(centerX - 90, y + 4, 180, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Done"),
                btn -> this.close()
        ).dimensions(centerX - 55, this.height - 28, 110, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xC40D1117);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§b§lAetheris Client v3.0 §8| §7By " + SodiumClientMod.CONFIG.creditName),
                this.width / 2,
                10,
                0xFFFFFF
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
