package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {
    @Shadow @Final public boolean isClient;

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void aetheris$customClientTime(CallbackInfoReturnable<Long> cir) {
        if (this.isClient && SodiumClientMod.CONFIG.isEnabled("time_changer")) {
            cir.setReturnValue((long) SodiumClientMod.CONFIG.customTime);
        }
    }
}
