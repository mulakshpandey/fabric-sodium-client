package com.example.sodiumclient.hud;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

public class HudOverlay implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
        ClientConfig c = SodiumClientMod.CONFIG;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (c.isEnabled("hide_hud_f3") && client.getDebugHud().shouldShowDebugHud()) return;

        TextRenderer tr = client.textRenderer;

        // Keystrokes overlay (uses draggable layout coords)
        if (c.isEnabled("hud_keystrokes")) {
            int kx = c.keystrokesX;
            int ky = c.keystrokesY;
            drawKey(drawContext, tr, "W", kx + 22, ky, client.options.forwardKey.isPressed());
            drawKey(drawContext, tr, "A", kx, ky + 22, client.options.leftKey.isPressed());
            drawKey(drawContext, tr, "S", kx + 22, ky + 22, client.options.backKey.isPressed());
            drawKey(drawContext, tr, "D", kx + 44, ky + 22, client.options.rightKey.isPressed());
        }

        // Main HUD panel
        if (c.isEnabled("hud_master") || c.isEnabled("hud_fps") || c.isEnabled("hud_coords") || c.isEnabled("hud_ping")) {
            List<String> lines = new ArrayList<>();
            if (c.isEnabled("badge")) {
                lines.add(SodiumClientMod.sodiumLoaded
                        ? "§bAetheris v4 §8| §aSodium"
                        : "§bAetheris v4 §8| §eVanilla");
            }
            if (c.isEnabled("hud_fps")) lines.add("§7FPS: §f" + client.getCurrentFps());
            if (c.isEnabled("hud_cps") || c.isEnabled("cps_counter")) {
                lines.add("§7CPS: §f" + SodiumClientMod.getLeftCps() + " §8| §f" + SodiumClientMod.getRightCps());
            }
            if (c.isEnabled("hud_ping") && client.getNetworkHandler() != null) {
                PlayerListEntry e = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                lines.add("§7Ping: §f" + (e != null ? e.getLatency() : 0) + "ms");
            }
            if (c.isEnabled("hud_coords")) {
                lines.add(String.format("§7XYZ: §f%.0f %.0f %.0f",
                        client.player.getX(), client.player.getY(), client.player.getZ()));
            }
            if (c.isEnabled("hud_compass")) {
                Direction d = client.player.getHorizontalFacing();
                lines.add("§7Dir: §f" + d.getName().toUpperCase());
            }
            if (c.isEnabled("hud_speed")) {
                double dx = client.player.getX() - client.player.prevX;
                double dz = client.player.getZ() - client.player.prevZ;
                lines.add(String.format("§7Speed: §f%.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20.0));
            }
            if (c.isEnabled("hud_ram")) {
                Runtime rt = Runtime.getRuntime();
                long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
                long maxMb = rt.maxMemory() / (1024 * 1024);
                lines.add("§7RAM: §f" + usedMb + "/" + maxMb + " MB");
            }
            if (c.isEnabled("hud_clock") && client.world != null) {
                long tod = client.world.getTimeOfDay() % 24000L;
                lines.add(String.format("§7Time: §f%02d:%02d", (int) ((tod / 1000L + 6) % 24), (int) ((tod % 1000L) * 60 / 1000L)));
            }

            if (!lines.isEmpty()) {
                drawContext.getMatrices().push();
                float scale = Math.max(0.7f, Math.min(1.5f, c.hudScale));
                drawContext.getMatrices().scale(scale, scale, 1.0f);
                int x = c.hudX;
                int y = c.hudY;
                for (String line : lines) {
                    int w = tr.getWidth(line);
                    drawContext.fill(x - 2, y - 1, x + w + 2, y + 9, 0x99070B14);
                    drawContext.drawTextWithShadow(tr, line, x, y, 0xFFFFFF);
                    y += 11;
                }
                drawContext.getMatrices().pop();
            }
        }

        // Armor HUD
        if (c.isEnabled("hud_armor") || c.isEnabled("armor_hud_combat")) {
            int sw = client.getWindow().getScaledWidth();
            int sh = client.getWindow().getScaledHeight();
            int ay = sh - 22;
            for (ItemStack stack : client.player.getInventory().armor) {
                if (stack.isEmpty()) continue;
                drawContext.drawItem(stack, sw - 22, ay);
                drawContext.drawItemInSlot(tr, stack, sw - 22, ay);
                ay -= 18;
            }
        }
    }

    private void drawKey(DrawContext ctx, TextRenderer tr, String label, int x, int y, boolean pressed) {
        ctx.fill(x, y, x + 20, y + 20, pressed ? 0xCC00F0FF : 0x99070B14);
        ctx.drawBorder(x, y, 20, 20, pressed ? 0xFFFFFFFF : 0xFF00F0FF);
        ctx.drawCenteredTextWithShadow(tr, label, x + 10, y + 6, pressed ? 0x000000 : 0xFFFFFF);
    }
}
