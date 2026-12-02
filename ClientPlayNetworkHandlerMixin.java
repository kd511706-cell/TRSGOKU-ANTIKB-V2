package com.axiom.knockbacktuner.mixin;

import com.axiom.knockbacktuner.KnockbackConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void antiKb$scaleLocalPlayerVelocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || packet.getEntityId() != client.player.getId()) return;

        float scale = KnockbackConfig.effectiveMultiplier();
        if (scale < 1.0f) {
            client.player.setVelocity(client.player.getVelocity().multiply(scale));
        }
    }
}
