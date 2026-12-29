package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sodium & Zalith-safe Fullbright: temporarily raises SimpleOption gamma value during
 * lightmap recalculation and restores the original user value immediately afterward.
 * Never corrupts options.txt or Video Options slider validation.
 */
@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow private boolean dirty;

    @Unique
    private Object aetheris$savedGamma = null;

    @Inject(method = "update", at = @At("HEAD"))
    private void aetheris$applyFullbrightHead(float delta, CallbackInfo ci) {
        if (SodiumClientMod.lightmapDirtyFlag) {
            this.dirty = true;
            SodiumClientMod.lightmapDirtyFlag = false;
        }
        if (SodiumClientMod.CONFIG.isEnabled("fullbright") && this.client.options != null) {
            SimpleOptionAccessor acc = (SimpleOptionAccessor) (Object) this.client.options.getGamma();
            aetheris$savedGamma = acc.aetheris$getRawValue();
            acc.aetheris$setRawValue(15.0);
        }
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void aetheris$restoreGammaReturn(float delta, CallbackInfo ci) {
        if (aetheris$savedGamma != null && this.client.options != null) {
            SimpleOptionAccessor acc = (SimpleOptionAccessor) (Object) this.client.options.getGamma();
            acc.aetheris$setRawValue(aetheris$savedGamma);
            aetheris$savedGamma = null;
        }
    }
}
