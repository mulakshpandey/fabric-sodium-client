package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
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

    @Unique
    private SimpleFramebuffer aetheris$blurBuffer;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void aetheris$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                    CallbackInfoReturnable<Double> cir) {
        if (SodiumClientMod.zoomActive && SodiumClientMod.CONFIG.isEnabled("zoom")) {
            cir.setReturnValue(cir.getReturnValue() * SodiumClientMod.CONFIG.zoomFovMultiplier);
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void aetheris$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("no_hurt_cam")) {
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void aetheris$frameAccumulationMotionBlur(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.isEnabled("motion_blur") || this.client.world == null) {
            return;
        }
        Framebuffer main = this.client.getFramebuffer();
        if (main == null || main.textureWidth <= 0 || main.textureHeight <= 0) {
            return;
        }

        if (aetheris$blurBuffer == null
                || aetheris$blurBuffer.textureWidth != main.textureWidth
                || aetheris$blurBuffer.textureHeight != main.textureHeight) {
            if (aetheris$blurBuffer != null) {
                aetheris$blurBuffer.delete();
            }
            aetheris$blurBuffer = new SimpleFramebuffer(main.textureWidth, main.textureHeight, false, MinecraftClient.IS_SYSTEM_MAC);
        }

        float alpha = Math.max(0.05f, Math.min(0.75f, SodiumClientMod.CONFIG.motionBlurStrength));
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
        aetheris$blurBuffer.draw(main.textureWidth, main.textureHeight, false);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();

        aetheris$blurBuffer.copyDepthFrom(main);
        main.beginRead();
        aetheris$blurBuffer.beginWrite(false);
        main.draw(main.textureWidth, main.textureHeight, false);
        main.endRead();
        main.beginWrite(false);
    }
}
