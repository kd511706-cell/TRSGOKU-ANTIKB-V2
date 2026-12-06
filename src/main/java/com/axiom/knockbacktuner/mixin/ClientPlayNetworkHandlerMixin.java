package com.axiom.knockbacktuner.mixin;

import com.axiom.knockbacktuner.KnockbackConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    private static final Random RANDOM = new Random();

    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
    private void onVelocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (packet.getEntityId() != client.player.getId()) return;
        if (!KnockbackConfig.enabled) return;

        float scale = KnockbackConfig.effectiveMultiplier();

        // Soft cancel for very low values (0% - 5%)
        if (scale <= 0.05f) {
            ci.cancel();

            // Give tiny residual velocity so you don't freeze / get stuck
            double residual = 0.04 + RANDOM.nextDouble() * 0.03;
            double vx = packet.getVelocityX() / 8000.0;
            double vy = packet.getVelocityY() / 8000.0;
            double vz = packet.getVelocityZ() / 8000.0;

            client.player.setVelocity(
                    vx * residual,
                    Math.max(vy * residual, -0.08),
                    vz * residual
            );
            return;
        }
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void onVelocityScale(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (packet.getEntityId() != client.player.getId()) return;
        if (!KnockbackConfig.enabled) return;

        float scale = KnockbackConfig.effectiveMultiplier();
        if (scale > 0.05f && scale < 1.0f) {
            client.player.setVelocity(client.player.getVelocity().multiply(scale));
        }
    }
}
