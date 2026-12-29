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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

public class HudOverlay implements HudRenderCallback {
    private float prevYaw = 0f;
    private float prevPitch = 0f;

    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
        ClientConfig c = SodiumClientMod.CONFIG;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }

        // Ultra-lightweight FPS-friendly Motion Blur overlay (no extra framebuffers)
        if (c.motionBlur) {
            float yaw = client.player.getYaw();
            float pitch = client.player.getPitch();
            float dYaw = Math.abs(yaw - prevYaw);
            float dPitch = Math.abs(pitch - prevPitch);
            prevYaw = yaw;
            prevPitch = pitch;
            float turnSpeed = Math.min(1.0f, (dYaw + dPitch) / 18.0f);
            if (turnSpeed > 0.08f) {
                int alpha = Math.min(90, Math.round(turnSpeed * c.motionBlurStrength * 140f));
                int color = (alpha << 24) | 0x0A0E14;
                int sw = client.getWindow().getScaledWidth();
                int sh = client.getWindow().getScaledHeight();
                drawContext.fill(0, 0, sw, sh, color);
            }
        }

        if (!c.showHud || (c.hideDebugInHud && client.getDebugHud().shouldShowDebugHud())) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        List<String> lines = new ArrayList<>();

        if (c.showSodiumBadge) {
            lines.add(SodiumClientMod.sodiumLoaded
                    ? "§bAetheris Client §8| §aSodium"
                    : "§bAetheris Client §8| §eVanilla");
        }
        if (c.showFps) {
            lines.add("§7FPS: §f" + client.getCurrentFps());
        }
        if (c.showCps) {
            lines.add("§7CPS: §f" + SodiumClientMod.getLeftCps() + " §8| §f" + SodiumClientMod.getRightCps());
        }
        if (c.showPing && client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            int ping = (entry != null) ? entry.getLatency() : 0;
            lines.add("§7Ping: §f" + ping + "ms");
        }
        if (c.showCoords) {
            lines.add(String.format("§7XYZ: §f%.0f %.0f %.0f",
                    client.player.getX(),
                    client.player.getY(),
                    client.player.getZ()));
        }
        if (c.showDirection) {
            Direction dir = client.player.getHorizontalFacing();
            lines.add("§7Facing: §f" + dir.getName().toUpperCase());
        }
        if (c.showSpeed) {
            double dx = client.player.getX() - client.player.prevX;
            double dz = client.player.getZ() - client.player.prevZ;
            double bps = Math.sqrt(dx * dx + dz * dz) * 20.0;
            lines.add(String.format("§7Speed: §f%.1f b/s", bps));
        }
        if (c.showBiome && client.world != null) {
            BlockPos pos = client.player.getBlockPos();
            String biome = client.world.getBiome(pos).getKey()
                    .map(k -> k.getValue().getPath())
                    .orElse("unknown");
            lines.add("§7Biome: §f" + biome);
        }
        if (c.showTime && client.world != null) {
            long timeOfDay = client.world.getTimeOfDay() % 24000L;
            int hours = (int) ((timeOfDay / 1000L + 6) % 24);
            int mins = (int) ((timeOfDay % 1000L) * 60 / 1000L);
            lines.add(String.format("§7Time: §f%02d:%02d", hours, mins));
        }

        drawContext.getMatrices().push();
        float scale = Math.max(0.7f, Math.min(1.5f, c.hudScale));
        drawContext.getMatrices().scale(scale, scale, 1.0f);

        int x = 6;
        int y = 6;
        int lineHeight = c.compactHud ? 9 : 11;
        for (String line : lines) {
            int width = textRenderer.getWidth(line);
            drawContext.fill(x - 2, y - 1, x + width + 2, y + 9, 0x80000000);
            drawContext.drawTextWithShadow(textRenderer, line, x, y, 0xFFFFFF);
            y += lineHeight;
        }
        drawContext.getMatrices().pop();

        // Armor durability HUD (bottom-right)
        if (c.showArmorHud) {
            int screenW = client.getWindow().getScaledWidth();
            int screenH = client.getWindow().getScaledHeight();
            int ay = screenH - 22;
            for (ItemStack stack : client.player.getInventory().armor) {
                if (stack.isEmpty()) continue;
                int ax = screenW - 22;
                drawContext.drawItem(stack, ax, ay);
                drawContext.drawItemInSlot(textRenderer, stack, ax, ay);
                ay -= 18;
            }
        }
    }
}
