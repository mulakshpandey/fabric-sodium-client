package com.example.sodiumclient.hud;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import com.example.sodiumclient.gui.HudEditorScreen;
import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Vector-styled obsidian HUD overlays for Aetheris Client v5.1.1.
 * Defaults to 0% background fill (pure floating shadowed text) with configurable alpha and border.
 */
public class HudOverlay implements HudRenderCallback {
    private static final String[] COMPASS_16 = {
            "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW",
            "N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE"
    };

    private static int lastHudW = 112;
    private static int lastHudH = 54;
    private static int lastArmorW = 54;
    private static int lastArmorH = 74;
    private static int lastPotionW = 104;
    private static int lastPotionH = 44;

    public static int getLastHudW() { return lastHudW; }
    public static int getLastHudH() { return lastHudH; }
    public static int getLastArmorW() { return lastArmorW; }
    public static int getLastArmorH() { return lastArmorH; }
    public static int getLastPotionW() { return lastPotionW; }
    public static int getLastPotionH() { return lastPotionH; }

    public static int resolveArmorX(ClientConfig c, int screenW) {
        int raw = (c.armorX < 0) ? (screenW - Math.round(lastArmorW * c.armorScale) - 8) : c.armorX;
        return AetherisRender.clampInt(raw, 0, Math.max(0, screenW - 24));
    }

    public static int resolveArmorY(ClientConfig c, int screenH) {
        int raw = (c.armorY < 0) ? (screenH - Math.round(lastArmorH * c.armorScale) - 8) : c.armorY;
        return AetherisRender.clampInt(raw, 0, Math.max(0, screenH - 24));
    }

    public static int resolvePotionX(ClientConfig c, int screenW) {
        int raw = (c.potionX < 0) ? (screenW - Math.round(lastPotionW * c.potionScale) - 8) : c.potionX;
        return AetherisRender.clampInt(raw, 0, Math.max(0, screenW - 24));
    }

    public static int resolvePotionY(ClientConfig c, int screenH) {
        return AetherisRender.clampInt(c.potionY, 0, Math.max(0, screenH - 24));
    }

    private static void drawHudPanel(DrawContext ctx, float x, float y, float w, float h, float r,
                                     boolean accentTop, ClientConfig c) {
        float bgAlpha = AetherisRender.clamp(c.hudBackgroundAlpha, 0f, 0.90f);
        boolean border = c.hudBorder;
        if (bgAlpha <= 0.005f && !border) {
            return;
        }
        AetherisRender.flush(ctx);
        if (bgAlpha > 0.005f) {
            int shadowA = Math.min(0x48, Math.round(0x3A * (bgAlpha / 0.42f)));
            AetherisRender.fillRoundShadow(ctx, x, y, w, h, r, 6f,
                    AetherisTheme.withAlphaByte(0x000000, shadowA));
            AetherisRender.fillRoundRect(ctx, x, y, w, h, r,
                    AetherisTheme.withAlphaByte(AetherisTheme.GLASS_PANEL_RGB, Math.round(bgAlpha * 255f)));
        }
        if (border) {
            AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.15f, AetherisTheme.INNER_BORDER);
            if (accentTop) {
                float barW = Math.max(20f, w - r * 2f - 4f);
                float barX = x + (w - barW) * 0.5f;
                AetherisRender.fillRoundGradient(ctx, barX, y + 1.0f, barW, 1.8f, 0.9f,
                        AetherisTheme.accentPrimary(), AetherisTheme.accentSecondary(),
                        AetherisTheme.accentSecondary(), AetherisTheme.accentPrimary());
            }
        }
    }

    @Override
    public void onHudRender(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        // Avoid double-drawing while HudEditorScreen renders interactive preview boxes
        if (mc.currentScreen instanceof HudEditorScreen) return;

        ClientConfig c = SodiumClientMod.CONFIG;
        if (!c.isEnabled("hud_master")) return;
        if (c.isEnabled("hud_hide_f3") && mc.getDebugHud().shouldShowDebugHud()) return;

        AetherisRender.beginFrame();
        TextRenderer tr = mc.textRenderer;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        // 1. Main Stats HUD Card
        List<String> lines = buildMainLines(mc, c);
        if (!lines.isEmpty()) {
            int maxLineW = 60;
            for (String s : lines) {
                maxLineW = Math.max(maxLineW, tr.getWidth(s));
            }
            boolean showRamBar = c.isEnabled("hud_ram");
            lastHudW = maxLineW + 14;
            lastHudH = 8 + lines.size() * 10 + (showRamBar ? 7 : 0);

            int hx = AetherisRender.clampInt(c.hudX, 0, Math.max(0, sw - 24));
            int hy = AetherisRender.clampInt(c.hudY, 0, Math.max(0, sh - 24));

            ctx.getMatrices().push();
            ctx.getMatrices().translate(hx, hy, 0f);
            ctx.getMatrices().scale(c.hudScale, c.hudScale, 1f);

            drawHudPanel(ctx, 0, 0, lastHudW, lastHudH, 6f, true, c);
            int ly = 6;
            for (String line : lines) {
                ctx.drawTextWithShadow(tr, line, 7, ly, AetherisTheme.TEXT_PRIMARY);
                ly += 10;
            }
            if (showRamBar) {
                Runtime rt = Runtime.getRuntime();
                long used = Math.max(0L, rt.totalMemory() - rt.freeMemory());
                long max = Math.max(1L, rt.maxMemory());
                float pct = AetherisRender.clamp((float) used / max, 0f, 1f);
                AetherisRender.flush(ctx);
                AetherisRender.fillRoundRect(ctx, 7, ly + 1, lastHudW - 14, 3.5f, 1.75f, AetherisTheme.OFF_TRACK);
                AetherisRender.fillRoundGradient(ctx, 7, ly + 1, Math.max(4f, (lastHudW - 14) * pct), 3.5f, 1.75f,
                        AetherisTheme.accentPrimary(), AetherisTheme.accentSecondary(),
                        AetherisTheme.accentSecondary(), AetherisTheme.accentPrimary());
            }
            ctx.getMatrices().pop();
        }

        // 2. Keystrokes Card (WASD + Space + LMB/RMB)
        if (c.isEnabled("hud_keystrokes")) {
            int kx = AetherisRender.clampInt(c.keystrokesX, 0, Math.max(0, sw - 24));
            int ky = AetherisRender.clampInt(c.keystrokesY, 0, Math.max(0, sh - 24));

            ctx.getMatrices().push();
            ctx.getMatrices().translate(kx, ky, 0f);
            ctx.getMatrices().scale(c.keystrokesScale, c.keystrokesScale, 1f);

            drawKeyBox(ctx, tr, 22, 0, 20, 20, "W", mc.options.forwardKey.isPressed(), c);
            drawKeyBox(ctx, tr, 0, 22, 20, 20, "A", mc.options.leftKey.isPressed(), c);
            drawKeyBox(ctx, tr, 22, 22, 20, 20, "S", mc.options.backKey.isPressed(), c);
            drawKeyBox(ctx, tr, 44, 22, 20, 20, "D", mc.options.rightKey.isPressed(), c);
            drawKeyBox(ctx, tr, 0, 44, 31, 16, "LMB", mc.options.attackKey.isPressed(), c);
            drawKeyBox(ctx, tr, 33, 44, 31, 16, "RMB", mc.options.useKey.isPressed(), c);
            drawKeyBox(ctx, tr, 0, 62, 64, 12, "───", mc.options.jumpKey.isPressed(), c);

            ctx.getMatrices().pop();
        }

        // 3. Armor HUD
        if (c.isEnabled("hud_armor")) {
            List<ItemStack> armor = new ArrayList<>(4);
            for (ItemStack s : mc.player.getInventory().armor) {
                if (!s.isEmpty()) armor.add(s);
            }
            if (!armor.isEmpty()) {
                lastArmorW = 54;
                lastArmorH = armor.size() * 18 + 6;
                int ax = resolveArmorX(c, sw);
                int ay = resolveArmorY(c, sh);

                ctx.getMatrices().push();
                ctx.getMatrices().translate(ax, ay, 0f);
                ctx.getMatrices().scale(c.armorScale, c.armorScale, 1f);

                drawHudPanel(ctx, 0, 0, lastArmorW, lastArmorH, 6f, false, c);
                int iy = 3;
                for (int i = armor.size() - 1; i >= 0; i--) {
                    ItemStack stack = armor.get(i);
                    ctx.drawItem(stack, 4, iy);
                    if (stack.isDamageable()) {
                        int rem = Math.max(0, stack.getMaxDamage() - stack.getDamage());
                        int pct = Math.round((rem * 100f) / Math.max(1, stack.getMaxDamage()));
                        int col = pct > 50 ? AetherisTheme.TEXT_PRIMARY : (pct > 25 ? 0xFFFACC15 : AetherisTheme.DANGER);
                        ctx.drawTextWithShadow(tr, pct + "%", 23, iy + 4, col);
                    }
                    iy += 18;
                }
                ctx.getMatrices().pop();
            }
        }

        // 4. Potion HUD
        if (c.isEnabled("hud_potion")) {
            Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
            if (!effects.isEmpty()) {
                List<String> plines = new ArrayList<>();
                int maxW = 68;
                for (StatusEffectInstance inst : effects) {
                    String name = inst.getEffectType().value().getName().getString();
                    int amp = inst.getAmplifier();
                    if (amp > 0) name += " " + (amp + 1);
                    String dur = inst.isInfinite() ? "∞" : formatTicks(inst.getDuration());
                    String row = name + " §7" + dur;
                    plines.add(row);
                    maxW = Math.max(maxW, tr.getWidth(row));
                }
                lastPotionW = maxW + 14;
                lastPotionH = plines.size() * 11 + 8;
                int px = resolvePotionX(c, sw);
                int py = resolvePotionY(c, sh);

                ctx.getMatrices().push();
                ctx.getMatrices().translate(px, py, 0f);
                ctx.getMatrices().scale(c.potionScale, c.potionScale, 1f);

                drawHudPanel(ctx, 0, 0, lastPotionW, lastPotionH, 6f, true, c);
                int ry = 5;
                for (String row : plines) {
                    ctx.drawTextWithShadow(tr, row, 7, ry, AetherisTheme.TEXT_PRIMARY);
                    ry += 11;
                }
                ctx.getMatrices().pop();
            }
        }
    }

    private List<String> buildMainLines(MinecraftClient mc, ClientConfig c) {
        List<String> lines = new ArrayList<>();
        if (c.isEnabled("hud_badge")) {
            lines.add(SodiumClientMod.sodiumLoaded
                    ? "§bAetheris §7v5.1.1 §8• §aSodium"
                    : "§bAetheris §7v5.1.1 §8• §eFabric");
        }
        if (c.isEnabled("hud_fps")) {
            lines.add("§7FPS §f" + mc.getCurrentFps());
        }
        if (c.isEnabled("cps_counter")) {
            lines.add("§7CPS §f" + SodiumClientMod.getLeftCps() + " §8| §f" + SodiumClientMod.getRightCps());
        }
        if (c.isEnabled("reach_display")) {
            double reach = SodiumClientMod.getLastReachBlocks();
            if (reach > 0.01) {
                lines.add(String.format("§7Reach §b%.2fb", reach));
            }
        }
        if (c.isEnabled("hud_ping") && mc.player != null && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            String pingStr = mc.isInSingleplayer() ? "Local" : ((e != null ? e.getLatency() : 0) + "ms");
            lines.add("§7Ping §f" + pingStr);
        }
        if (c.isEnabled("hud_coords") && mc.player != null) {
            lines.add(String.format("§7XYZ §f%.0f %.0f %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (c.isEnabled("hud_compass") && mc.player != null) {
            // Minecraft yaw: 0=S, 90=W, 180=N, 270=E -> 16-point sector (205 deg = NNE)
            float yaw = ((mc.player.getYaw() % 360f) + 360f) % 360f;
            int sector = (int) Math.floor(((yaw + 11.25f) % 360f) / 22.5f) & 15;
            lines.add(String.format("§7Dir §f%s §8(%.0f°)", COMPASS_16[sector], yaw));
        }
        if (c.isEnabled("hud_speed") && mc.player != null) {
            double dx = mc.player.getX() - mc.player.prevX;
            double dz = mc.player.getZ() - mc.player.prevZ;
            lines.add(String.format("§7Spd §f%.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20.0));
        }
        if (c.isEnabled("hud_server_ip")) {
            lines.add("§7Srv §f" + SodiumClientMod.getDisplayServerAddress(mc));
        }
        if (c.isEnabled("hud_clock") && mc.world != null) {
            long tod = mc.world.getTimeOfDay() % 24000L;
            int hh = (int) ((tod / 1000L + 6) % 24);
            int mm = (int) ((tod % 1000L) * 60 / 1000L);
            lines.add(String.format("§7Time §f%02d:%02d", hh, mm));
        }
        if (c.isEnabled("hud_ram")) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            long max = rt.maxMemory() / (1024L * 1024L);
            lines.add("§7RAM §f" + used + "/" + max + "M");
        }
        return lines;
    }

    private static void drawKeyBox(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h,
                                   String label, boolean pressed, ClientConfig c) {
        if (pressed) {
            AetherisRender.flush(ctx);
            AetherisRender.fillRoundRect(ctx, x, y, w, h, 4.5f,
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), 0.72f));
            AetherisRender.drawRoundBorder(ctx, x, y, w, h, 4.5f, 1.1f, AetherisTheme.TEXT_PRIMARY);
        } else {
            drawHudPanel(ctx, x, y, w, h, 4.5f, false, c);
        }
        int tx = x + (w - tr.getWidth(label)) / 2;
        int ty = y + (h - 8) / 2;
        ctx.drawTextWithShadow(tr, label, tx, ty, pressed ? 0xFF060913 : AetherisTheme.TEXT_PRIMARY);
    }

    private static String formatTicks(int ticks) {
        int secs = Math.max(0, ticks / 20);
        return String.format("%d:%02d", secs / 60, secs % 60);
    }

    /**
     * Crisp vector crosshair drawn by InGameHudMixin when Custom Crosshair is enabled.
     */
    public static void renderCustomCrosshair(DrawContext ctx, int sw, int sh) {
        ClientConfig c = SodiumClientMod.CONFIG;
        float cx = sw * 0.5f;
        float cy = sh * 0.5f;
        float size = c.crosshairSize;
        float gap = c.crosshairGap;
        float thick = 1.6f;
        int cyan = AetherisTheme.accentPrimary();
        int violet = AetherisTheme.accentSecondary();

        AetherisRender.flush(ctx);
        // Subtle dark backing for readability on bright skies
        AetherisRender.fillCircle(ctx, cx, cy, 1.5f, 10, 0xCC060913);
        // Top, bottom, left, right vector segments
        AetherisRender.fillRoundRect(ctx, cx - thick * 0.5f, cy - gap - size, thick, size, 0.8f, cyan);
        AetherisRender.fillRoundRect(ctx, cx - thick * 0.5f, cy + gap, thick, size, 0.8f, violet);
        AetherisRender.fillRoundRect(ctx, cx - gap - size, cy - thick * 0.5f, size, thick, 0.8f, cyan);
        AetherisRender.fillRoundRect(ctx, cx + gap, cy - thick * 0.5f, size, thick, 0.8f, violet);
        AetherisRender.fillCircle(ctx, cx, cy, 1.1f, 10, AetherisTheme.TEXT_PRIMARY);
    }
}
