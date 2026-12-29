package com.example.sodiumclient.mixin;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisScreenUtil;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Global Obsidian background theme for Options, Video, Sound, Controls, Keybinds,
 * Multiplayer, SelectWorld, PackScreen, and ModMenu screens.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Shadow public int width;
    @Shadow public int height;
    @Shadow protected MinecraftClient client;

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void aetheris$themedBackground(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (!AetherisScreenUtil.shouldThemeScreen(self)) {
            return;
        }
        ci.cancel();
        AetherisRender.beginFrame();
        boolean inWorld = (this.client != null && this.client.world != null);
        AetherisRender.drawAmbientBackdrop(ctx, this.width, this.height, inWorld);
        // Subtle cyan-violet top accent line
        AetherisRender.drawAccentBar(ctx, 0, 0, this.width, 2f);
    }

    @Inject(method = "renderInGameBackground", at = @At("HEAD"), cancellable = true)
    private void aetheris$themedInGameDim(DrawContext ctx, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (!AetherisScreenUtil.shouldThemeScreen(self)) {
            return;
        }
        ci.cancel();
        AetherisRender.fillRectGradient(ctx, 0, 0, this.width, this.height,
                AetherisTheme.BACKDROP_DIM, AetherisTheme.BACKDROP_DIM,
                AetherisTheme.withAlpha(0xFF0A0618, 0.60f), AetherisTheme.BACKDROP_DIM);
    }

    @Inject(method = "renderDarkening(Lnet/minecraft/client/gui/DrawContext;IIII)V", at = @At("HEAD"), cancellable = true)
    private void aetheris$themedDarkening(DrawContext ctx, int x, int y, int width, int height, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (!AetherisScreenUtil.shouldThemeScreen(self)) {
            return;
        }
        ci.cancel();
        AetherisRender.fillRoundRect(ctx, x, y, width, height, 6f, AetherisTheme.withAlpha(AetherisTheme.GLASS_PANEL, 0.65f));
    }

    @Inject(method = "applyBlur", at = @At("HEAD"), cancellable = true)
    private void aetheris$skipDoubleBlur(float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (AetherisScreenUtil.shouldThemeScreen(self)) {
            ci.cancel();
        }
    }
}
