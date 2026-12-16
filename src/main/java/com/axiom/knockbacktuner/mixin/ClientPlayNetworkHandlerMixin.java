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

        // Mode 1 = Smart Cancel (with residual to prevent freeze)
        if (KnockbackConfig.mode == 1) {
            Vec3d vel = packet.getVelocity();
            double strength = vel.length();

            if (strength > 0.08) {
                ci.cancel();

                // Always leave small residual so server doesn't freeze you
                double residual = 0.04 + RANDOM.nextDouble() * 0.03;
                client.player.setVelocity(
                        vel.x * residual,
                        Math.max(vel.y * residual, -0.08),
                        vel.z * residual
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
        if (scale >= 1.0f) return;

        Vec3d current = client.player.getVelocity();

        // Mode 3 = Reduce + Jitter
        if (KnockbackConfig.mode == 3) {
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
        // Mode 0 = Scale
        else if (KnockbackConfig.mode == 0) {
            client.player.setVelocity(current.multiply(scale));
        }
    }
}
