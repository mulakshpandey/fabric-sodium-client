package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.hud.HudOverlay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void aetheris$noPumpkinOverlay(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("no_pumpkin")
                && texture != null
                && texture.getPath().contains("pumpkinblur")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void aetheris$noVignette(DrawContext context, Entity entity, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("no_nausea")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At("HEAD"), cancellable = true)
    private void aetheris$hideScoreboard(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("hud_hide_scoreboard")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void aetheris$customCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.isEnabled("custom_crosshair")) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.getPerspective().isFirstPerson()) {
            ci.cancel();
            HudOverlay.renderCustomCrosshair(context, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
        }
    }
}
