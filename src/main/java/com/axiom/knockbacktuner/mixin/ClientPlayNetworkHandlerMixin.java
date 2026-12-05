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
    public static int groundSpoofTicks = 0;   // public so client can access

    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
    private void antiKb$handleVelocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (packet.getEntityId() != client.player.getId()) return;
        if (!KnockbackConfig.enabled) return;

        if (KnockbackConfig.mode == 1) {
            double vx = packet.getVelocityX() / 8000.0;
            double vy = packet.getVelocityY() / 8000.0;
            double vz = packet.getVelocityZ() / 8000.0;
            double strength = Math.sqrt(vx * vx + vy * vy + vz * vz);

            if (strength > 0.07) {
                ci.cancel();
                double residual = 0.025 + RANDOM.nextDouble() * 0.015;
                client.player.setVelocity(
                        vx * residual,
                        Math.max(vy * residual, -0.06),
                        vz * residual
                );
                if (KnockbackConfig.groundSpoof) groundSpoofTicks = 2;
            }
        }
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void antiKb$postVelocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (packet.getEntityId() != client.player.getId()) return;
        if (!KnockbackConfig.enabled) return;

        if (KnockbackConfig.mode == 2) {
            client.player.setVelocity(Vec3d.ZERO);
            if (KnockbackConfig.groundSpoof) groundSpoofTicks = 2;
            return;
        }

        float scale = KnockbackConfig.effectiveMultiplier();
        if (scale >= 1.0f) return;

        Vec3d current = client.player.getVelocity();

        if (KnockbackConfig.mode == 3) {
            double jx = (RANDOM.nextDouble() - 0.5) * 0.016;
            double jy = (RANDOM.nextDouble() - 0.5) * 0.008;
            double jz = (RANDOM.nextDouble() - 0.5) * 0.016;

            double newY = current.y * scale + jy;
            if (Math.abs(newY) < 0.0025 && current.y < -0.04) {
                newY = -0.015;
            }

            client.player.setVelocity(
                    current.x * scale + jx,
                    newY,
                    current.z * scale + jz
            );
        } else if (KnockbackConfig.mode == 0) {
            client.player.setVelocity(current.multiply(scale));
        }

        if (KnockbackConfig.groundSpoof) groundSpoofTicks = 2;
    }
}
