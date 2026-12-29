package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void aetheris$lowFire(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("low_fire")) {
            matrices.translate(0.0, SodiumClientMod.CONFIG.lowFireOffset, 0.0);
        }
    }

    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void aetheris$hideUnderwater(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("clear_water")) {
            ci.cancel();
        }
    }
}
