package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.gui.ClientScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void aetheris$replaceTitleScreen(CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customTitleScreen) {
            return;
        }
        // Clear vanilla buttons to eliminate overlaps on any resolution/launcher
        this.clearChildren();

        int panelW = Math.min(260, this.width - 24);
        int btnW = panelW - 28;
        int btnH = 20;
        int gap = 5;
        int totalBtnsH = 6 * btnH + 5 * gap;
        int startY = Math.max(58, (this.height - totalBtnsH) / 2 + 12);
        int btnX = (this.width - btnW) / 2;

        addDrawableChild(ButtonWidget.builder(Text.literal("§f§lSINGLEPLAYER"),
                btn -> { if (this.client != null) this.client.setScreen(new SelectWorldScreen(this)); })
                .dimensions(btnX, startY, btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§f§lMULTIPLAYER"),
                btn -> { if (this.client != null) this.client.setScreen(new MultiplayerScreen(this)); })
                .dimensions(btnX, startY + (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§b§lAETHERIS CLICKGUI §7(RSHIFT)"),
                btn -> { if (this.client != null) this.client.setScreen(new ClientScreen()); })
                .dimensions(btnX, startY + 2 * (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§d§lCOSMETICS"),
                btn -> { if (this.client != null) this.client.setScreen(new ClientScreen(ClientScreen.Tab.COSMETICS)); })
                .dimensions(btnX, startY + 3 * (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§fOPTIONS"),
                btn -> { if (this.client != null && this.client.options != null) this.client.setScreen(new OptionsScreen(this, this.client.options)); })
                .dimensions(btnX, startY + 4 * (btnH + gap), btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§cQUIT"),
                btn -> { if (this.client != null) this.client.scheduleStop(); })
                .dimensions(btnX, startY + 5 * (btnH + gap), btnW, btnH).build());
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderGlassTitleScreen(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customTitleScreen) {
            return;
        }
        ci.cancel();

        // Deep midnight-blue / obsidian gradient background
        context.fillGradient(0, 0, this.width, this.height, 0xFF060913, 0xFF140B24);

        // Subtle animated glow line
        float pulse = (float) (0.5 + 0.5 * Math.sin(Util.getMeasuringTimeMs() * 0.002));
        int glowAlpha = (int) (35 + pulse * 45);
        context.fillGradient(0, 0, this.width, this.height / 3, (glowAlpha << 24) | 0x00F0FF, 0x00000000);

        // Top bar (zero overlap on any resolution)
        context.fill(0, 0, this.width, 22, 0xCC070B14);
        context.fill(0, 22, this.width / 2, 23, 0xFF00F0FF);
        context.fill(this.width / 2, 22, this.width, 23, 0xFFB800FF);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal("§b§lAETHERIS CLIENT v4.0 §8| §fFabric 1.21.1"),
                8, 7, 0xFFFFFF);

        String credit = "§7Created by §d" + SodiumClientMod.CONFIG.creditName;
        int creditW = this.textRenderer.getWidth(credit);
        context.drawTextWithShadow(this.textRenderer,
                Text.literal(credit),
                this.width - creditW - 8, 7, 0xFFFFFF);

        // Centered frosted glassmorphism panel
        int panelW = Math.min(260, this.width - 24);
        int btnH = 20;
        int gap = 5;
        int totalBtnsH = 6 * btnH + 5 * gap;
        int startY = Math.max(58, (this.height - totalBtnsH) / 2 + 12);
        int panelX = (this.width - panelW) / 2;
        int panelY = startY - 30;
        int panelH = totalBtnsH + 44;

        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xB80B1020);
        // Neon cyan & violet borders
        context.fill(panelX, panelY, panelX + panelW, panelY + 2, 0xFF00F0FF);
        context.fill(panelX, panelY + panelH - 2, panelX + panelW, panelY + panelH, 0xFFB800FF);
        context.fill(panelX, panelY, panelX + 1, panelY + panelH, 0xFF00F0FF);
        context.fill(panelX + panelW - 1, panelY, panelX + panelW, panelY + panelH, 0xFFB800FF);

        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("§b§lAETHERIS §d§lCLIENT"),
                this.width / 2, panelY + 11, 0xFFFFFF);

        // Render our widgets
        super.render(context, mouseX, mouseY, delta);
    }
}
