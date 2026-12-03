
package com.axiom.knockbacktuner.mixin;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    @Inject(
        method = "onEntityVelocityUpdate",
        at = @At("HEAD")
    )
    private void knockbackTuner$onVelocity(
            EntityVelocityUpdateS2CPacket packet,
            CallbackInfo ci
    ) {
        // Observe incoming velocity packets without modifying them.
    }
}
