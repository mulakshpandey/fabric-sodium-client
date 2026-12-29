package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void sodiumclient$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                        CallbackInfoReturnable<Double> cir) {
        if (SodiumClientMod.zoomActive) {
            double multiplier = SodiumClientMod.CONFIG.zoomFovMultiplier;
            cir.setReturnValue(cir.getReturnValue() * multiplier);
        }
    }
}
