package com.example.sodiumclient.hud;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.List;

public class HudOverlay implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
        ClientConfig config = SodiumClientMod.CONFIG;
        if (!config.showHud) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        List<String> lines = new ArrayList<>();

        if (config.showSodiumBadge) {
            lines.add(SodiumClientMod.sodiumLoaded
                    ? "§bSodiumClient §8| §aSodium ON"
                    : "§bSodiumClient §8| §eVanilla Renderer");
        }
        if (config.showFps) {
            lines.add("§7FPS: §f" + client.getCurrentFps());
        }
        if (config.showCoords) {
            lines.add(String.format("§7XYZ: §f%.0f %.0f %.0f",
                    client.player.getX(),
                    client.player.getY(),
                    client.player.getZ()));
        }

        int x = 6;
        int y = 6;
        int lineHeight = 11;
        for (String line : lines) {
            int width = textRenderer.getWidth(line);
            drawContext.fill(x - 2, y - 2, x + width + 2, y + 9, 0x80000000);
            drawContext.drawTextWithShadow(textRenderer, line, x, y, 0xFFFFFF);
            y += lineHeight;
        }
    }
}
