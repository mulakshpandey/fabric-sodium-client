package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public abstract class BossBarHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void aetheris$hideBossbar(DrawContext context, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("hud_hide_bossbar")) {
            ci.cancel();
        }
    }
}
