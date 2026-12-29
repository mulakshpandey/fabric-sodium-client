package com.example.sodiumclient.gui;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private boolean draggingHud = false;
    private boolean draggingKeys = false;
    private int dragOffX = 0;
    private int dragOffY = 0;

    public HudEditorScreen() {
        super(Text.literal("Aetheris HUD Layout Editor"));
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("§eReset Layout"), btn -> {
            ClientConfig c = SodiumClientMod.CONFIG;
            c.hudX = 8;
            c.hudY = 8;
            c.keystrokesX = 8;
            c.keystrokesY = 140;
            c.save();
        }).dimensions(this.width / 2 - 110, this.height - 30, 104, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§aDone"), btn -> {
            SodiumClientMod.CONFIG.save();
            this.close();
        }).dimensions(this.width / 2 + 6, this.height - 30, 104, 20).build());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            ClientConfig c = SodiumClientMod.CONFIG;
            if (mouseX >= c.hudX && mouseX <= c.hudX + 120 && mouseY >= c.hudY && mouseY <= c.hudY + 68) {
                draggingHud = true;
                dragOffX = (int) mouseX - c.hudX;
                dragOffY = (int) mouseY - c.hudY;
                return true;
            }
            if (mouseX >= c.keystrokesX && mouseX <= c.keystrokesX + 68 && mouseY >= c.keystrokesY && mouseY <= c.keystrokesY + 48) {
                draggingKeys = true;
                dragOffX = (int) mouseX - c.keystrokesX;
                dragOffY = (int) mouseY - c.keystrokesY;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        ClientConfig c = SodiumClientMod.CONFIG;
        if (draggingHud) {
            int nx = (int) mouseX - dragOffX;
            int ny = (int) mouseY - dragOffY;
            // Snap to 4px grid
            c.hudX = Math.max(0, Math.min(this.width - 60, (nx / 4) * 4));
            c.hudY = Math.max(0, Math.min(this.height - 40, (ny / 4) * 4));
            return true;
        }
        if (draggingKeys) {
            int nx = (int) mouseX - dragOffX;
            int ny = (int) mouseY - dragOffY;
            c.keystrokesX = Math.max(0, Math.min(this.width - 68, (nx / 4) * 4));
            c.keystrokesY = Math.max(0, Math.min(this.height - 48, (ny / 4) * 4));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingHud || draggingKeys) {
            draggingHud = false;
            draggingKeys = false;
            SodiumClientMod.CONFIG.save();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88060913);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("§b§lHUD LAYOUT EDITOR §7— Drag boxes to reposition (4px snap)"),
                this.width / 2, 10, 0xFFFFFF);

        ClientConfig c = SodiumClientMod.CONFIG;

        // Main HUD box
        context.fill(c.hudX, c.hudY, c.hudX + 120, c.hudY + 68, 0xAA0C1222);
        context.drawBorder(c.hudX, c.hudY, 120, 68, 0xFF00F0FF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§bMain HUD"), c.hudX + 6, c.hudY + 6, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§7FPS / Ping / XYZ"), c.hudX + 6, c.hudY + 18, 0xCCCCCC);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§8Drag me"), c.hudX + 6, c.hudY + 34, 0xAAAAAA);

        // Keystrokes box
        context.fill(c.keystrokesX, c.keystrokesY, c.keystrokesX + 68, c.keystrokesY + 48, 0xAA0C1222);
        context.drawBorder(c.keystrokesX, c.keystrokesY, 68, 48, 0xFFB800FF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§dW A S D"), c.keystrokesX + 34, c.keystrokesY + 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§8Keystrokes"), c.keystrokesX + 34, c.keystrokesY + 28, 0xAAAAAA);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
