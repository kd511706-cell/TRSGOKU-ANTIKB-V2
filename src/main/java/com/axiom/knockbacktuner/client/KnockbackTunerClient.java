
package com.axiom.knockbacktuner.client;

import com.axiom.knockbacktuner.KnockbackConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_2561;
import net.minecraft.class_310;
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

    private void tick(class_310 client) {
        if (client.field_1724 == null || client.method_22683() == null) {
            previousGuiDown = false;
            previousToggleDown = false;
            previousModeDown = false;
            return;
        }

        long window = client.method_22683().method_4490();

        boolean guiDown = GLFW.glfwGetKey(
                window, KnockbackConfig.GUI_KEY
        ) == GLFW.GLFW_PRESS;

        boolean toggleDown = GLFW.glfwGetKey(
                window, KnockbackConfig.TOGGLE_KEY
        ) == GLFW.GLFW_PRESS;

        boolean modeDown = GLFW.glfwGetKey(
                window, KnockbackConfig.MODE_KEY
        ) == GLFW.GLFW_PRESS;

        if (client.field_1755 == null) {

            // N = Open GUI
            if (guiDown && !previousGuiDown) {
                client.method_1507(new KnockbackScreen(null));
            }

            // K = Toggle
            if (toggleDown && !previousToggleDown) {
                KnockbackConfig.enabled = !KnockbackConfig.enabled;
                KnockbackConfig.save();

                client.field_1724.method_7353(
                        class_2561.method_43470(
                                "Anti-KB: " +
                                (KnockbackConfig.enabled ? "§aON" : "§cOFF")
                        ),
                        true
                );
            }

            // M = Cycle mode
            if (modeDown && !previousModeDown) {
                KnockbackConfig.cycleMode();

                client.field_1724.method_7353(
                        class_2561.method_43470(
                                "Mode: §e" + KnockbackConfig.modeName()
                        ),
                        true
                );
            }
        }

        previousGuiDown = guiDown;
        previousToggleDown = toggleDown;
        previousModeDown = modeDown;
    }
}
