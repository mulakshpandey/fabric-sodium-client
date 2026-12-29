package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.render.AetherisCapeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {
    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void aetheris$applyCustomCape(CallbackInfoReturnable<SkinTextures> cir) {
        if (!SodiumClientMod.CONFIG.isEnabled("aetheris_cape")) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || (Object) this != mc.player) {
            return;
        }
        Identifier cape = AetherisCapeManager.getCapeTexture(SodiumClientMod.CONFIG.capeStyle);
        if (cape == null) {
            return;
        }
        SkinTextures orig = cir.getReturnValue();
        if (orig == null) {
            return;
        }
        cir.setReturnValue(new SkinTextures(
                orig.texture(),
                orig.textureUrl(),
                cape,
                orig.elytraTexture(),
                orig.model(),
                orig.secure()
        ));
    }
}
