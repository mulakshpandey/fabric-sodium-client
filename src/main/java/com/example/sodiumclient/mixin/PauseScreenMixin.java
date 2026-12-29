package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.gui.ClientScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void aetheris$customizePauseMenu(CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customPauseMenu) {
            return;
        }
        this.clearChildren();

        int panelW = Math.min(250, this.width - 24);
        int btnW = panelW - 24;
        int btnH = 20;
        int gap = 4;
        int totalH = 7 * btnH + 6 * gap;
        int startY = Math.max(40, (this.height - totalH) / 2 + 8);
        int btnX = (this.width - btnW) / 2;

        addDrawableChild(ButtonWidget.builder(Text.literal("§a§lBACK TO GAME"),
                btn -> { if (this.client != null) { this.client.setScreen(null); this.client.mouse.lockCursor(); } })
                .dimensions(btnX, startY, btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§b§lAETHERIS CLICKGUI §7(RSHIFT)"),
                btn -> { if (this.client != null) this.client.setScreen(new ClientScreen()); })
                .dimensions(btnX, startY + (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§fMULTIPLAYER / SERVER LIST"),
                btn -> { if (this.client != null) this.client.setScreen(new MultiplayerScreen(this)); })
                .dimensions(btnX, startY + 2 * (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§fCLIENT SETTINGS"),
                btn -> { if (this.client != null) this.client.setScreen(new ClientScreen(ClientScreen.Tab.SETTINGS)); })
                .dimensions(btnX, startY + 3 * (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§d§lCOSMETICS & CAPES"),
                btn -> { if (this.client != null) this.client.setScreen(new ClientScreen(ClientScreen.Tab.COSMETICS)); })
                .dimensions(btnX, startY + 4 * (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§fMODS & OPTIONS"),
                btn -> { if (this.client != null && this.client.options != null) this.client.setScreen(new OptionsScreen(this, this.client.options)); })
                .dimensions(btnX, startY + 5 * (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§cDISCONNECT"),
                btn -> {
                    if (this.client != null && this.client.world != null) {
                        this.client.world.disconnect();
                        this.client.disconnect();
                    }
                })
                .dimensions(btnX, startY + 6 * (btnH + gap), btnW, btnH).build());
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderPausePanel(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customPauseMenu) {
            return;
        }
        ci.cancel();

        // Dark frosted backdrop
        context.fill(0, 0, this.width, this.height, 0xAA060913);

        int panelW = Math.min(250, this.width - 24);
        int btnH = 20;
        int gap = 4;
        int totalH = 7 * btnH + 6 * gap;
        int startY = Math.max(40, (this.height - totalH) / 2 + 8);
        int panelX = (this.width - panelW) / 2;
        int panelY = startY - 26;
        int panelH = totalH + 38;

        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xCC0C1222);
        context.fill(panelX, panelY, panelX + panelW, panelY + 2, 0xFF00F0FF);
        context.fill(panelX, panelY + panelH - 2, panelX + panelW, panelY + panelH, 0xFFB800FF);

        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("§b§lAETHERIS PAUSE MENU"),
                this.width / 2, panelY + 9, 0xFFFFFF);

        // Quick Stats mini HUD panel (top-left)
        if (this.client != null) {
            int ping = 0;
            if (this.client.player != null && this.client.getNetworkHandler() != null) {
                PlayerListEntry entry = this.client.getNetworkHandler().getPlayerListEntry(this.client.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            long secs = (System.currentTimeMillis() - SodiumClientMod.SESSION_START_MS) / 1000L;
            String timeStr = String.format("%02d:%02d", secs / 60, secs % 60);

            context.fill(8, 8, 128, 56, 0xCC0C1222);
            context.fill(8, 8, 128, 9, 0xFF00F0FF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("§b§lQuick Stats"), 14, 13, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("§7FPS: §f" + this.client.getCurrentFps()), 14, 24, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("§7Ping: §f" + ping + "ms"), 14, 34, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("§7Session: §f" + timeStr), 14, 44, 0xFFFFFF);
        }

        super.render(context, mouseX, mouseY, delta);
    }
}
