package com.axiom.knockbacktuner.mixin;

import com.axiom.knockbacktuner.KnockbackConfig;
import net.minecraft.class_243;
import net.minecraft.class_2743;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(class_634.class)
public abstract class ClientPlayNetworkHandlerMixin {

    private static final Random RANDOM = new Random();
    private static int groundSpoofTicks = 0;

    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
    private void antiKb$handleVelocity(class_2743 packet, CallbackInfo ci) {
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null) return;
        if (packet.method_11818() != client.field_1724.method_5628()) return;
        if (!KnockbackConfig.enabled) return;

        if (KnockbackConfig.mode == 1) {
            double vx = packet.method_11815() / 8000.0;
            double vy = packet.method_11816() / 8000.0;
            double vz = packet.method_11817() / 8000.0;
            double strength = Math.sqrt(vx * vx + vy * vy + vz * vz);

            if (strength > 0.07) {
                ci.cancel();
                double residual = 0.025 + RANDOM.nextDouble() * 0.015;
                client.field_1724.method_18799(new class_243(
                        vx * residual,
                        Math.max(vy * residual, -0.06),
                        vz * residual
                ));
                if (KnockbackConfig.groundSpoof) groundSpoofTicks = 2;
            }
        }
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void antiKb$postVelocity(class_2743 packet, CallbackInfo ci) {
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null) return;
        if (packet.method_11818() != client.field_1724.method_5628()) return;
        if (!KnockbackConfig.enabled) return;

        if (KnockbackConfig.mode == 2) {
            client.field_1724.method_18799(class_243.field_1353);
            if (KnockbackConfig.groundSpoof) groundSpoofTicks = 2;
            return;
        }

        float scale = KnockbackConfig.effectiveMultiplier();
        if (scale >= 1.0f) return;

        class_243 current = client.field_1724.method_18798();

        if (KnockbackConfig.mode == 3) {
            double jx = (RANDOM.nextDouble() - 0.5) * 0.016;
            double jy = (RANDOM.nextDouble() - 0.5) * 0.008;
            double jz = (RANDOM.nextDouble() - 0.5) * 0.016;

            double newY = current.field_1351 * scale + jy;
            if (Math.abs(newY) < 0.0025 && current.field_1351 < -0.04) {
                newY = -0.015;
            }

            client.field_1724.method_18799(new class_243(
                    current.field_1352 * scale + jx,
                    newY,
                    current.field_1350 * scale + jz
            ));
        } else if (KnockbackConfig.mode == 0) {
            client.field_1724.method_18799(current.method_1021(scale));
        }

        if (KnockbackConfig.groundSpoof) groundSpoofTicks = 2;
    }

    public static void tickGroundSpoof() {
        if (groundSpoofTicks > 0) {
            class_310 client = class_310.method_1551();
            if (client.field_1724 != null) {
                client.field_1724.method_24830(true);
            }
            groundSpoofTicks--;
        }
    }
}
