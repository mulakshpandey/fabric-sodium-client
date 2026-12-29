package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow @Final private ResourceReload reload;
    @Shadow @Final private Consumer<Optional<Throwable>> exceptionHandler;
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;
    @Shadow private long reloadStartTime;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderAnimatedSplash(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customSplashScreen) {
            return;
        }
        ci.cancel();

        int w = context.getScaledWindowWidth();
        int h = context.getScaledWindowHeight();
        long now = Util.getMeasuringTimeMs();

        float targetProgress = this.reload.getProgress();
        this.progress = MathHelper.clamp(this.progress * 0.92f + targetProgress * 0.08f, 0.0f, 1.0f);

        // Deep midnight-blue / obsidian gradient (replaces Mojang red)
        context.fillGradient(0, 0, w, h, 0xFF04070F, 0xFF120822);

        // Pulsing glowing cyan crystal emblem
        double pulse = 0.5 + 0.5 * Math.sin(now * 0.003);
        int cx = w / 2;
        int cy = h / 2 - 28;
        int outer = (int) (18 + pulse * 10);
        int inner = (int) (10 + pulse * 5);

        int glowColor = ((int) (55 + pulse * 70) << 24) | 0x00F0FF;
        context.fill(cx - outer, cy - outer, cx + outer, cy + outer, glowColor);
        context.fill(cx - inner, cy - inner, cx + inner, cy + inner, 0xFF00F0FF);
        context.fill(cx - inner + 4, cy - inner + 4, cx + inner - 4, cy + inner - 4, 0xFFB800FF);

        // Brand text
        context.drawCenteredTextWithShadow(this.client.textRenderer,
                Text.literal("§b§lAETHERIS CLIENT"), cx, cy + 32, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.client.textRenderer,
                Text.literal("§7FABRIC 1.21.1"), cx, cy + 44, 0xAAAAAA);
        context.drawCenteredTextWithShadow(this.client.textRenderer,
                Text.literal("§8Created by §d" + SodiumClientMod.CONFIG.creditName), cx, cy + 56, 0xDDDDDD);

        // Animated glowing cyan/violet loading bar
        int barW = Math.min(240, w - 48);
        int barH = 8;
        int barX = (w - barW) / 2;
        int barY = cy + 74;

        context.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF222A3A);
        int fillW = (int) (barW * this.progress);
        if (fillW > 0) {
            context.fillGradient(barX, barY, barX + fillW, barY + barH, 0xFF00F0FF, 0xFFB800FF);
        }

        // Complete reload cleanly when ready
        if (this.reload.isComplete()) {
            try {
                this.reload.throwException();
                this.exceptionHandler.accept(Optional.empty());
            } catch (Throwable t) {
                this.exceptionHandler.accept(Optional.of(t));
            }
            if (this.reloadCompleteTime == -1L) {
                this.reloadCompleteTime = now;
            }
            if (this.client.currentScreen != null) {
                this.client.currentScreen.init(this.client, w, h);
            }
            this.client.setOverlay(null);
        }
    }
}
