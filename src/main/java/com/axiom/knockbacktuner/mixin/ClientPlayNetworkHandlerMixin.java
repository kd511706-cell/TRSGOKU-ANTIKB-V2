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

        // Mode 1 = Smart Cancel
        if (KnockbackConfig.mode == 1) {
            double vx = packet.getVelocityX() / 8000.0;
            double vy = packet.getVelocityY() / 8000.0;
            double vz = packet.getVelocityZ() / 8000.0;
            double strength = Math.sqrt(vx * vx + vy * vy + vz * vz);

            if (strength > 0.08) {
                ci.cancel();
                // tiny residual so no freeze
                double residual = 0.035 + RANDOM.nextDouble() * 0.025;
                client.player.setVelocity(
                        vx * residual,
                        Math.max(vy * residual, -0.07),
                        vz * residual
                );
            }
        }
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void onVelocityPost(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (packet.getEntityId() != client.player.getId()) return;
        if (!KnockbackConfig.enabled) return;

        float scale = KnockbackConfig.effectiveMultiplier();

        // Mode 3 = Reduce + Jitter (best feeling)
        if (KnockbackConfig.mode == 3) {
            if (scale >= 1.0f) return;

            Vec3d current = client.player.getVelocity();
            double jx = (RANDOM.nextDouble() - 0.5) * 0.018;
            double jy = (RANDOM.nextDouble() - 0.5) * 0.009;
            double jz = (RANDOM.nextDouble() - 0.5) * 0.018;

            double newY = current.y * scale + jy;
            if (Math.abs(newY) < 0.003 && current.y < -0.05) {
                newY = -0.02;
            }

            client.player.setVelocity(
                    current.x * scale + jx,
                    newY,
                    current.z * scale + jz
            );
        }

        // Mode 0 = Normal Scale
        else if (KnockbackConfig.mode == 0 && scale < 1.0f) {
            client.player.setVelocity(client.player.getVelocity().multiply(scale));
        }
    }
}
