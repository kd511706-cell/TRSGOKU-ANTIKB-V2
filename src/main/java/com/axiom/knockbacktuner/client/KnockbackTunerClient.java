package com.axiom.knockbacktuner.client;

import com.axiom.knockbacktuner.KnockbackConfig;
import com.axiom.knockbacktuner.mixin.ClientPlayNetworkHandlerMixin;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class KnockbackTunerClient implements ClientModInitializer {
    private boolean previousGuiDown;
    private boolean previousToggleDown;
    private boolean previousModeDown;

    @Override
    public void onInitializeClient() {
        KnockbackConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        if (client.player == null || client.getWindow() == null) {
            previousGuiDown = false;
            previousToggleDown = false;
            previousModeDown = false;
            return;
        }

        long window = client.getWindow().getHandle();

        boolean guiDown = GLFW.glfwGetKey(window, KnockbackConfig.GUI_KEY) == GLFW.GLFW_PRESS;
        boolean toggleDown = GLFW.glfwGetKey(window, KnockbackConfig.TOGGLE_KEY) == GLFW.GLFW_PRESS;
        boolean modeDown = GLFW.glfwGetKey(window, KnockbackConfig.MODE_KEY) == GLFW.GLFW_PRESS;

        if (client.currentScreen == null) {
            // N = open GUI
            if (guiDown && !previousGuiDown) {
                client.setScreen(new KnockbackScreen(null));
            }

            // K = toggle
            if (toggleDown && !previousToggleDown) {
                KnockbackConfig.enabled = !KnockbackConfig.enabled;
                KnockbackConfig.save();
                client.player.sendMessage(
                        Text.literal("Anti-KB: " + (KnockbackConfig.enabled ? "§aON" : "§cOFF")),
                        true
                );
            }

            // M = cycle mode
            if (modeDown && !previousModeDown) {
                KnockbackConfig.cycleMode();
                client.player.sendMessage(
                        Text.literal("Mode: §e" + KnockbackConfig.modeName()),
                        true
                );
            }
        }

        previousGuiDown = guiDown;
        previousToggleDown = toggleDown;
        previousModeDown = modeDown;

        // Ground spoof (safe version)
        if (ClientPlayNetworkHandlerMixin.groundSpoofTicks > 0) {
            if (client.player != null) {
                client.player.setOnGround(true);
            }
            ClientPlayNetworkHandlerMixin.groundSpoofTicks--;
        }
    }
}
