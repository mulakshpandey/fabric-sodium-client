package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import com.example.sodiumclient.ui.SplashBitmapFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Animated obsidian loading screen using SplashBitmapFont (zero tofu boxes on early reload frames)
 * while preserving the pulsing Aetheris crystal emblem and cyan-to-violet progress bar.
 */
@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow @Final private ResourceReload reload;
    @Shadow @Final private Consumer<Optional<Throwable>> exceptionHandler;
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;
    @Shadow private long reloadStartTime;

    @Unique
    private boolean aetheris$completed = false;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderVectorSplash(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customSplashScreen) {
            return;
        }
        ci.cancel();

        AetherisRender.beginFrame();
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        long now = Util.getMeasuringTimeMs();

        float target = MathHelper.clamp(this.reload.getProgress(), 0.0f, 1.0f);
        this.progress = MathHelper.clamp(this.progress * 0.88f + target * 0.12f, 0.0f, 1.0f);

        float fadeOut = 1.0f;
        if (this.reloadCompleteTime > -1L) {
            float elapsed = (now - this.reloadCompleteTime) / 420.0f;
            fadeOut = MathHelper.clamp(1.0f - elapsed, 0.0f, 1.0f);
            if (elapsed >= 1.0f) {
                if (this.client.currentScreen != null) {
                    this.client.currentScreen.init(this.client, w, h);
                }
                this.client.setOverlay(null);
                return;
            }
        }

        // Deep obsidian midnight gradient (zero Mojang red)
        AetherisRender.fillRectGradient(ctx, 0, 0, w, h,
                AetherisTheme.withAlpha(AetherisTheme.BACKDROP_SPLASH_A, fadeOut),
                AetherisTheme.withAlpha(0xFF080E20, fadeOut),
                AetherisTheme.withAlpha(AetherisTheme.BACKDROP_SPLASH_B, fadeOut),
                AetherisTheme.withAlpha(0xFF070B19, fadeOut));

        float cx = w * 0.5f;
        float crystalSize = Math.max(20f, Math.min(34f, Math.min(w, h) * 0.09f));
        float cy = h * 0.5f - crystalSize * 0.9f - 10f;

        // Pulsing procedural cyan/violet crystal emblem + rotating orbital rings
        AetherisRender.drawAetherisCrystal(ctx, cx, cy, crystalSize, now);

        // Bitmap-rendered typography (never uses Minecraft's font atlas during early startup!)
        float titleScale = w < 300 ? 1.4f : 2.0f;
        float subScale = w < 300 ? 0.9f : 1.0f;
        float titleY = cy + crystalSize + 14f;
        int shadowCol = AetherisTheme.withAlpha(0xAA000000, fadeOut);

        SplashBitmapFont.drawCentered(ctx, "AETHERIS CLIENT", cx, titleY, titleScale,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, fadeOut), shadowCol);

        float subY = titleY + 7f * titleScale + 7f;
        SplashBitmapFont.drawCentered(ctx, "FABRIC 1.21.1 • v5.1.0", cx, subY, subScale,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_MUTED, fadeOut), shadowCol);

        float creditY = subY + 7f * subScale + 6f;
        SplashBitmapFont.drawCentered(ctx, "Created by " + SodiumClientMod.CONFIG.creditName, cx, creditY, subScale,
                AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), fadeOut), shadowCol);

        // Smooth rounded glowing cyan-to-violet progress bar
        float barW = Math.min(260f, w - 48f);
        float barH = 7f;
        float barX = (w - barW) * 0.5f;
        float barY = creditY + 7f * subScale + 12f;
        float barR = barH * 0.5f;

        AetherisRender.fillRoundShadow(ctx, barX, barY, barW, barH, barR, 5f,
                AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), 0.22f * fadeOut));
        AetherisRender.fillRoundRect(ctx, barX, barY, barW, barH, barR,
                AetherisTheme.withAlpha(AetherisTheme.OFF_TRACK, fadeOut));
        AetherisRender.drawRoundBorder(ctx, barX, barY, barW, barH, barR, 1.0f,
                AetherisTheme.withAlpha(AetherisTheme.INNER_BORDER, fadeOut));

        float fillW = Math.max(barH, barW * this.progress);
        if (this.progress > 0.005f) {
            AetherisRender.fillRoundGradient(ctx, barX, barY, Math.min(barW, fillW), barH, barR,
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), fadeOut),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), fadeOut),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), fadeOut),
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), fadeOut));
        }

        // Crisp live percentage readout via bitmap font
        String pctText = Math.round(this.progress * 100f) + "%";
        SplashBitmapFont.drawCentered(ctx, pctText, cx, barY + barH + 8f, 1.0f,
                AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), fadeOut), shadowCol);

        // Finish reload cleanly once ready
        if (this.reload.isComplete() && !aetheris$completed) {
            aetheris$completed = true;
            this.progress = 1.0f;
            try {
                this.reload.throwException();
                this.exceptionHandler.accept(Optional.empty());
            } catch (Throwable t) {
                this.exceptionHandler.accept(Optional.of(t));
            }
            if (this.reloadCompleteTime == -1L) {
                this.reloadCompleteTime = now;
            }
        }
    }
}
