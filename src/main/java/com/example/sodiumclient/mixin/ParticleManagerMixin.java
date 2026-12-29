package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void aetheris$cullFarParticles(ParticleEffect parameters, double x, double y, double z,
                                           double velocityX, double velocityY, double velocityZ,
                                           CallbackInfoReturnable<Particle> cir) {
        if (!SodiumClientMod.CONFIG.isEnabled("skip_far_particles")) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        double max = SodiumClientMod.CONFIG.particleMaxDist;
        if (mc.player.squaredDistanceTo(x, y, z) > max * max) {
            cir.setReturnValue(null);
        }
    }
}
