package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true)
    private void aetheris$clearWeather(LightmapTextureManager manager, float tickDelta,
                                       double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("weather_changer")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void aetheris$disableClouds(MatrixStack matrices, Matrix4f matrix4f, Matrix4f matrix4f2,
                                        float tickDelta, double cameraX, double cameraY, double cameraZ,
                                        CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("clouds_off")) {
            ci.cancel();
        }
    }
}
