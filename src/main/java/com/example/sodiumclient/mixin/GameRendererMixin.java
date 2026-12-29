package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.render.MotionBlurRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Shadow @Final MinecraftClient client;
    @Shadow private float fovMultiplier;
    @Shadow private float lastFovMultiplier;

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
     * Delegates to feedback-loop-free MotionBlurRenderer right after renderWorld finishes
     * and BEFORE HUD/Crosshair/GUI rendering.
     */
    @Inject(method = "renderWorld", at = @At("TAIL"))
    private void aetheris$motionBlurBeforeHud(RenderTickCounter tickCounter, CallbackInfo ci) {
        MotionBlurRenderer.render(this.client);
    }
}
