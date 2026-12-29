package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void sodiumclient$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                        CallbackInfoReturnable<Double> cir) {
        if (SodiumClientMod.zoomActive) {
            cir.setReturnValue(cir.getReturnValue() * SodiumClientMod.CONFIG.zoomFovMultiplier);
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void sodiumclient$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.noHurtCam) {
            ci.cancel();
        }
    }
}
