package com.example.sodiumclient.gui;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public class ClientScreen extends Screen {
    public enum Tab {
        COMBAT("Combat"),
        VISUALS("Visuals"),
        HUD("HUD"),
        FPS("FPS Boost"),
        CHAT("Chat"),
        COSMETICS("Cosmetics"),
        UTILITY("Utility"),
        SETTINGS("Settings");

        public final String label;
        Tab(String label) { this.label = label; }
    }

    private record ModDef(
            Tab tab,
            String key,
            String name,
            Supplier<String> valLabel,
            Runnable dec,
            Runnable inc,
            Runnable onToggle
    ) {
        ModDef(Tab tab, String key, String name) {
            this(tab, key, name, null, null, null, null);
        }
    }

    private Tab activeTab;
    private String searchQuery = "";
    private int scrollPage = 0;
    private TextFieldWidget searchField;

    public ClientScreen() {
        this(Tab.COMBAT);
    }

    public ClientScreen(Tab initialTab) {
        super(Text.literal("Aetheris Client v4.0"));
        this.activeTab = initialTab;
    }

    private List<ModDef> allModules(ClientConfig c) {
        List<ModDef> m = new ArrayList<>(120);

        // COMBAT (20)
        m.add(new ModDef(Tab.COMBAT, "low_fire", "Low Fire",
                () -> String.format("%.2f", c.lowFireOffset),
                () -> c.lowFireOffset = Math.max(-0.80f, c.lowFireOffset - 0.05f),
                () -> c.lowFireOffset = Math.min(0.00f, c.lowFireOffset + 0.05f), null));
        m.add(new ModDef(Tab.COMBAT, "low_shield", "Low Shield",
                () -> String.format("%.2f", c.lowShieldOffset),
                () -> c.lowShieldOffset = Math.max(-0.60f, c.lowShieldOffset - 0.04f),
                () -> c.lowShieldOffset = Math.min(0.00f, c.lowShieldOffset + 0.04f), null));
        m.add(new ModDef(Tab.COMBAT, "small_hand_items", "Small Hand Items",
                () -> String.format("%.2fx", c.handItemScale),
                () -> c.handItemScale = Math.max(0.40f, c.handItemScale - 0.05f),
                () -> c.handItemScale = Math.min(1.20f, c.handItemScale + 0.05f), null));
        m.add(new ModDef(Tab.COMBAT, "toggle_sprint", "Toggle Sprint (R)"));
        m.add(new ModDef(Tab.COMBAT, "toggle_sneak", "Toggle Sneak"));
        m.add(new ModDef(Tab.COMBAT, "no_hurt_cam", "No Hurt Cam"));
        m.add(new ModDef(Tab.COMBAT, "damage_tilt", "Damage Tilt"));
        m.add(new ModDef(Tab.COMBAT, "hit_color", "Hit Color"));
        m.add(new ModDef(Tab.COMBAT, "hitboxes", "Hitboxes"));
        m.add(new ModDef(Tab.COMBAT, "reach_display", "Reach Display"));
        m.add(new ModDef(Tab.COMBAT, "combo_counter", "Combo Counter"));
        m.add(new ModDef(Tab.COMBAT, "cps_counter", "CPS Counter"));
        m.add(new ModDef(Tab.COMBAT, "click_ring", "Click Ring"));
        m.add(new ModDef(Tab.COMBAT, "potion_hud", "Potion HUD"));
        m.add(new ModDef(Tab.COMBAT, "armor_hud_combat", "Armor HUD"));
        m.add(new ModDef(Tab.COMBAT, "item_counter", "Item Counter"));
        m.add(new ModDef(Tab.COMBAT, "totem_counter", "Totem Counter"));
        m.add(new ModDef(Tab.COMBAT, "pearl_cooldown", "Pearl Cooldown"));
        m.add(new ModDef(Tab.COMBAT, "old_animations", "1.7/1.8 Animations"));
        m.add(new ModDef(Tab.COMBAT, "wtap_indicator", "W-Tap Indicator"));

        // VISUALS (20)
        m.add(new ModDef(Tab.VISUALS, "fullbright", "Fullbright (G)", null, null, null,
                () -> SodiumClientMod.applyFullbright(this.client)));
        m.add(new ModDef(Tab.VISUALS, "zoom", "Zoom (C)",
                () -> String.format("%.2fx", c.zoomFovMultiplier),
                () -> c.zoomFovMultiplier = Math.max(0.10, c.zoomFovMultiplier - 0.05),
                () -> c.zoomFovMultiplier = Math.min(0.75, c.zoomFovMultiplier + 0.05), null));
        m.add(new ModDef(Tab.VISUALS, "motion_blur", "Motion Blur",
                () -> Math.round(c.motionBlurStrength * 100f) + "%",
                () -> c.motionBlurStrength = Math.max(0.05f, c.motionBlurStrength - 0.05f),
                () -> c.motionBlurStrength = Math.min(0.75f, c.motionBlurStrength + 0.05f), null));
        m.add(new ModDef(Tab.VISUALS, "freelook", "Freelook"));
        m.add(new ModDef(Tab.VISUALS, "snaplook", "Snaplook"));
        m.add(new ModDef(Tab.VISUALS, "clear_water", "Clear Water"));
        m.add(new ModDef(Tab.VISUALS, "no_pumpkin", "No Pumpkin"));
        m.add(new ModDef(Tab.VISUALS, "no_nausea", "No Nausea"));
        m.add(new ModDef(Tab.VISUALS, "custom_crosshair", "Custom Crosshair"));
        m.add(new ModDef(Tab.VISUALS, "block_outline", "Block Outline"));
        m.add(new ModDef(Tab.VISUALS, "time_changer", "Time Changer",
                () -> String.valueOf(c.customTime),
                () -> c.customTime = (c.customTime + 23000) % 24000,
                () -> c.customTime = (c.customTime + 1000) % 24000, null));
        m.add(new ModDef(Tab.VISUALS, "weather_changer", "Weather Changer"));
        m.add(new ModDef(Tab.VISUALS, "nebula_skybox", "Nebula Skybox"));
        m.add(new ModDef(Tab.VISUALS, "clear_glass", "Clear Glass"));
        m.add(new ModDef(Tab.VISUALS, "item_physics", "Item Physics"));
        m.add(new ModDef(Tab.VISUALS, "enchant_glint", "Enchant Glint"));
        m.add(new ModDef(Tab.VISUALS, "crit_multiplier", "Crit Multiplier"));
        m.add(new ModDef(Tab.VISUALS, "trajectory", "Trajectory"));
        m.add(new ModDef(Tab.VISUALS, "chunk_borders", "Chunk Borders"));
        m.add(new ModDef(Tab.VISUALS, "entity_glow", "Entity Glow"));

        // HUD (20)
        m.add(new ModDef(Tab.HUD, "hud_master", "HUD Master (H)",
                () -> String.format("%.1fx", c.hudScale),
                () -> c.hudScale = Math.max(0.7f, c.hudScale - 0.1f),
                () -> c.hudScale = Math.min(1.5f, c.hudScale + 0.1f), null));
        m.add(new ModDef(Tab.HUD, "hud_fps", "FPS Counter"));
        m.add(new ModDef(Tab.HUD, "hud_ping", "Ping"));
        m.add(new ModDef(Tab.HUD, "hud_tps", "TPS"));
        m.add(new ModDef(Tab.HUD, "hud_keystrokes", "Keystrokes"));
        m.add(new ModDef(Tab.HUD, "hud_coords", "Coordinates"));
        m.add(new ModDef(Tab.HUD, "hud_compass", "Compass Bar"));
        m.add(new ModDef(Tab.HUD, "hud_minimap", "Minimap"));
        m.add(new ModDef(Tab.HUD, "hud_speed", "Speedometer"));
        m.add(new ModDef(Tab.HUD, "hud_server_ip", "Server IP"));
        m.add(new ModDef(Tab.HUD, "hud_clock", "Clock"));
        m.add(new ModDef(Tab.HUD, "hud_ram", "RAM Bar"));
        m.add(new ModDef(Tab.HUD, "hud_paper_doll", "Paper Doll"));
        m.add(new ModDef(Tab.HUD, "hud_scoreboard", "Scoreboard"));
        m.add(new ModDef(Tab.HUD, "hud_bossbar", "Bossbar"));
        m.add(new ModDef(Tab.HUD, "hud_actionbar", "Actionbar"));
        m.add(new ModDef(Tab.HUD, "hud_pack", "Pack Display"));
        m.add(new ModDef(Tab.HUD, "hud_saturation", "Saturation"));
        m.add(new ModDef(Tab.HUD, "hud_armor", "Armor HUD"));
        m.add(new ModDef(Tab.HUD, "hide_hud_f3", "Hide HUD on F3"));

        // FPS BOOST / PERFORMANCE (15)
        m.add(new ModDef(Tab.FPS, "true_fps_boost", "True FPS Boost",
                () -> c.entityRenderDist + "m",
                () -> c.entityRenderDist = Math.max(16, c.entityRenderDist - 8),
                () -> c.entityRenderDist = Math.min(128, c.entityRenderDist + 8), null));
        m.add(new ModDef(Tab.FPS, "skip_far_particles", "Skip Far Particles"));
        m.add(new ModDef(Tab.FPS, "entity_render_dist", "Entity Render Dist"));
        m.add(new ModDef(Tab.FPS, "block_entity_culling", "Block Entity Culling"));
        m.add(new ModDef(Tab.FPS, "smart_leaves", "Smart Leaves"));
        m.add(new ModDef(Tab.FPS, "dynamic_fps", "Dynamic FPS"));
        m.add(new ModDef(Tab.FPS, "fast_math", "Fast Math"));
        m.add(new ModDef(Tab.FPS, "ram_cleaner", "RAM Cleaner", null, null, null, System::gc));
        m.add(new ModDef(Tab.FPS, "particle_cap", "Particle Cap",
                () -> String.valueOf(c.particleCap),
                () -> c.particleCap = Math.max(20, c.particleCap - 20),
                () -> c.particleCap = Math.min(500, c.particleCap + 20), null));
        m.add(new ModDef(Tab.FPS, "shadow_optimizer", "Shadow Optimizer"));
        m.add(new ModDef(Tab.FPS, "item_frame_optimizer", "Item Frame Optimizer"));
        m.add(new ModDef(Tab.FPS, "texture_pauser", "Texture Pauser"));
        m.add(new ModDef(Tab.FPS, "low_latency", "Low Latency"));
        m.add(new ModDef(Tab.FPS, "fast_world_load", "Fast World Load"));
        m.add(new ModDef(Tab.FPS, "font_atlas_cache", "Font Atlas Cache"));

        // CHAT (10)
        m.add(new ModDef(Tab.CHAT, "compact_chat", "Compact Chat"));
        m.add(new ModDef(Tab.CHAT, "chat_5000", "5000-line Chat"));
        m.add(new ModDef(Tab.CHAT, "clear_chat", "Clear Chat"));
        m.add(new ModDef(Tab.CHAT, "chat_timestamps", "Timestamps"));
        m.add(new ModDef(Tab.CHAT, "chat_mentions", "Mentions"));
        m.add(new ModDef(Tab.CHAT, "autogg", "AutoGG"));
        m.add(new ModDef(Tab.CHAT, "streamer_mode", "Streamer Mode"));
        m.add(new ModDef(Tab.CHAT, "click_to_copy", "Click-to-Copy"));
        m.add(new ModDef(Tab.CHAT, "anti_spam", "Anti-Spam"));
        m.add(new ModDef(Tab.CHAT, "chat_macros", "Macros"));

        // COSMETICS (10)
        m.add(new ModDef(Tab.COSMETICS, "cosmetic_capes", "Capes"));
        m.add(new ModDef(Tab.COSMETICS, "cosmetic_wings", "Wings"));
        m.add(new ModDef(Tab.COSMETICS, "cosmetic_crown", "Crown"));
        m.add(new ModDef(Tab.COSMETICS, "badge", "Badge"));
        m.add(new ModDef(Tab.COSMETICS, "theme_selector", "Theme Selector"));
        m.add(new ModDef(Tab.COSMETICS, "custom_font", "Custom Font"));
        m.add(new ModDef(Tab.COSMETICS, "animated_transitions", "Animated Transitions"));
        m.add(new ModDef(Tab.COSMETICS, "loading_presets", "Loading Presets"));
        m.add(new ModDef(Tab.COSMETICS, "kill_effects", "Kill Effects"));
        m.add(new ModDef(Tab.COSMETICS, "trail_particles", "Trail Particles"));

        // UTILITY (10)
        m.add(new ModDef(Tab.UTILITY, "screenshot_manager", "Screenshot Manager"));
        m.add(new ModDef(Tab.UTILITY, "borderless", "Borderless"));
        m.add(new ModDef(Tab.UTILITY, "raw_input", "Raw Input"));
        m.add(new ModDef(Tab.UTILITY, "scrollable_tooltips", "Scrollable Tooltips"));
        m.add(new ModDef(Tab.UTILITY, "shulker_preview", "Shulker Preview"));
        m.add(new ModDef(Tab.UTILITY, "auto_reconnect", "Auto Reconnect"));
        m.add(new ModDef(Tab.UTILITY, "ping_checker", "Ping Checker"));
        m.add(new ModDef(Tab.UTILITY, "profiles", "Profiles"));
        m.add(new ModDef(Tab.UTILITY, "keybind_conflict", "Keybind Conflict"));
        m.add(new ModDef(Tab.UTILITY, "sound_mixer", "Sound Mixer"));

        // SETTINGS
        m.add(new ModDef(Tab.SETTINGS, "custom_title_setting", "Custom Title Screen", null, null, null,
                () -> c.customTitleScreen = !c.customTitleScreen));
        m.add(new ModDef(Tab.SETTINGS, "custom_splash_setting", "Custom Splash Screen", null, null, null,
                () -> c.customSplashScreen = !c.customSplashScreen));
        m.add(new ModDef(Tab.SETTINGS, "custom_pause_setting", "Custom Pause Menu", null, null, null,
                () -> c.customPauseMenu = !c.customPauseMenu));

        return m;
    }

    @Override
    protected void init() {
        this.clearChildren();
        ClientConfig c = SodiumClientMod.CONFIG;

        int cx = this.width / 2;

        // Search bar (Ctrl+F focuses it)
        searchField = new TextFieldWidget(this.textRenderer, cx - 120, 26, 240, 18, Text.literal("Search"));
        searchField.setPlaceholder(Text.literal("§8Search 105+ modules (Ctrl+F)..."));
        searchField.setText(searchQuery);
        searchField.setChangedListener(t -> {
            searchQuery = t;
            scrollPage = 0;
            this.init();
        });
        addDrawableChild(searchField);

        // 8 Tab buttons in 2 sleek rows if narrow, or 1 row if wide
        Tab[] tabs = Tab.values();
        int tabW = Math.max(46, Math.min(62, (this.width - 28) / tabs.length - 2));
        int totalTabW = tabs.length * tabW + (tabs.length - 1) * 2;
        int tx = cx - totalTabW / 2;
        int ty = 48;
        for (Tab t : tabs) {
            String prefix = (t == activeTab && searchQuery.isBlank()) ? "§b§l" : "§7";
            addDrawableChild(ButtonWidget.builder(Text.literal(prefix + t.label), btn -> {
                activeTab = t;
                searchQuery = "";
                scrollPage = 0;
                this.init();
            }).dimensions(tx, ty, tabW, 18).build());
            tx += tabW + 2;
        }

        // Filter
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        List<ModDef> filtered = new ArrayList<>();
        for (ModDef md : allModules(c)) {
            if (!q.isEmpty()) {
                if (md.name.toLowerCase(Locale.ROOT).contains(q)) filtered.add(md);
            } else if (md.tab == activeTab) {
                filtered.add(md);
            }
        }

        int perPage = Math.max(4, (this.height - 130) / 22);
        int maxPage = Math.max(0, (filtered.size() - 1) / perPage);
        if (scrollPage > maxPage) scrollPage = maxPage;

        int start = scrollPage * perPage;
        int end = Math.min(filtered.size(), start + perPage);

        int y = 72;
        int rowW = Math.min(340, this.width - 24);
        int rowX = cx - rowW / 2;

        for (int i = start; i < end; i++) {
            ModDef md = filtered.get(i);
            boolean hasVal = (md.valLabel != null);
            int toggleW = hasVal ? rowW - 114 : rowW;
            boolean on = c.isEnabled(md.key);

            addDrawableChild(ButtonWidget.builder(
                    Text.literal(md.name + ": " + (on ? "§aON" : "§cOFF")),
                    btn -> {
                        c.toggle(md.key);
                        if (md.onToggle != null) md.onToggle.run();
                        this.init();
                    }
            ).dimensions(rowX, y, toggleW, 20).build());

            if (hasVal) {
                int vx = rowX + toggleW + 4;
                addDrawableChild(ButtonWidget.builder(Text.literal("§c-"), btn -> {
                    md.dec.run();
                    c.save();
                    this.init();
                }).dimensions(vx, y, 22, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("§f" + md.valLabel.get()), btn -> {})
                        .dimensions(vx + 24, y, 62, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("§a+"), btn -> {
                    md.inc.run();
                    c.save();
                    this.init();
                }).dimensions(vx + 88, y, 22, 20).build());
            }
            y += 22;
        }

        // Bottom control bar
        int barY = this.height - 28;
        if (maxPage > 0) {
            addDrawableChild(ButtonWidget.builder(Text.literal("§b< Prev"), btn -> {
                if (scrollPage > 0) { scrollPage--; this.init(); }
            }).dimensions(cx - 170, barY, 54, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("§bNext >"), btn -> {
                if (scrollPage < maxPage) { scrollPage++; this.init(); }
            }).dimensions(cx + 116, barY, 54, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("§dHUD Layout Editor"), btn -> {
            if (this.client != null) this.client.setScreen(new HudEditorScreen());
        }).dimensions(cx - 108, barY, 108, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§aDone"), btn -> this.close())
                .dimensions(cx + 6, barY, 102, 20).build());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_F && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && searchField != null) {
            this.setFocused(searchField);
            searchField.setFocused(true);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xCC060913);
        context.fill(0, 21, this.width / 2, 22, 0xFF00F0FF);
        context.fill(this.width / 2, 21, this.width, 22, 0xFFB800FF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("§b§lAETHERIS CLIENT v4.0 §8| §7105+ Modules §8| §dBy " + SodiumClientMod.CONFIG.creditName),
                this.width / 2, 7, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
