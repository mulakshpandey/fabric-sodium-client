package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void aetheris$cullEntities(E entity, Frustum frustum, double x, double y, double z,
                                                          CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof PlayerEntity) {
            return; // never cull players
        }
        double dx = entity.getX() - x;
        double dy = entity.getY() - y;
        double dz = entity.getZ() - z;
        double distSq = dx * dx + dy * dy + dz * dz;

        if (SodiumClientMod.CONFIG.isEnabled("item_entity_cull") && entity instanceof ItemEntity) {
            if (distSq > 24.0 * 24.0) {
                cir.setReturnValue(false);
                return;
            }
        }
        if (SodiumClientMod.CONFIG.isEnabled("entity_render_dist")) {
            double max = SodiumClientMod.CONFIG.entityRenderDist;
            if (distSq > max * max) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void aetheris$disableEntityShadows(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                                      Entity entity, float opacity, float tickDelta,
                                                      WorldView world, float radius, CallbackInfo ci) {
        if (SodiumClientMod.CONFIG.isEnabled("shadow_optimizer")) {
            ci.cancel();
        }
    }
}
