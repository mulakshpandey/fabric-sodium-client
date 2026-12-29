package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Shadow @Final MinecraftClient client;
    @Shadow private float fovMultiplier;
    @Shadow private float lastFovMultiplier;

    @Unique
    private SimpleFramebuffer aetheris$blurBuffer;
    @Unique
    private boolean aetheris$blurInitialized = false;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void aetheris$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                    CallbackInfoReturnable<Double> cir) {
        if (SodiumClientMod.zoomActive && SodiumClientMod.CONFIG.isEnabled("zoom")) {
            cir.setReturnValue(cir.getReturnValue() * SodiumClientMod.CONFIG.zoomFovMultiplier);
        }
    }

    @Inject(method = "updateFovMultiplier", at = @At("TAIL"))
    private void aetheris$staticFov(CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("static_fov")) {
            this.fovMultiplier = 1.0f;
            this.lastFovMultiplier = 1.0f;
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void aetheris$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("no_hurt_cam")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderNausea", at = @At("HEAD"), cancellable = true)
    private void aetheris$noNausea(DrawContext context, float distortionStrength, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("no_nausea")) {
            ci.cancel();
        }
    }

    /**
     * Real persistent Framebuffer accumulation Motion Blur running at renderWorld TAIL
     * (after 3D world renders and BEFORE HUD/Crosshair/GUI rendering).
     */
    @Inject(method = "renderWorld", at = @At("TAIL"))
    private void aetheris$motionBlurBeforeHud(RenderTickCounter tickCounter, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.isEnabled("motion_blur") || this.client.world == null || this.client.player == null) {
            if (aetheris$blurBuffer != null) {
                aetheris$blurBuffer.delete();
                aetheris$blurBuffer = null;
                aetheris$blurInitialized = false;
            }
            return;
        }
        Framebuffer main = this.client.getFramebuffer();
        if (main == null || main.textureWidth <= 0 || main.textureHeight <= 0) {
            return;
        }

        int w = main.textureWidth;
        int h = main.textureHeight;
        if (aetheris$blurBuffer == null || aetheris$blurBuffer.textureWidth != w || aetheris$blurBuffer.textureHeight != h) {
            if (aetheris$blurBuffer != null) {
                aetheris$blurBuffer.delete();
            }
            aetheris$blurBuffer = new SimpleFramebuffer(w, h, false, MinecraftClient.IS_SYSTEM_MAC);
            aetheris$blurInitialized = false;
        }

        if (!aetheris$blurInitialized) {
            // Seed buffer with current frame so first frame never flashes black
            aetheris$blurBuffer.beginWrite(false);
            main.draw(w, h, true);
            main.beginWrite(false);
            aetheris$blurInitialized = true;
            return;
        }

        float alpha = Math.max(0.05f, Math.min(0.75f, SodiumClientMod.CONFIG.motionBlurStrength));
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
        main.beginWrite(false);
        aetheris$blurBuffer.draw(w, h, false);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();

        // Store accumulated result for the next frame
        aetheris$blurBuffer.beginWrite(false);
        main.draw(w, h, true);
        main.beginWrite(false);
        RenderSystem.enableDepthTest();
    }
}
