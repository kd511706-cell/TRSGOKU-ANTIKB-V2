package com.axiom.knockbacktuner.client;

import com.axiom.knockbacktuner.KnockbackConfig;
import java.util.Locale;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_357;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public class KnockbackScreen extends class_437 {
    private final class_437 parent;

    public KnockbackScreen(class_437 parent) {
        super(class_2561.method_43470("Anti-KB Settings"));
        this.parent = parent;
    }

    @Override
    protected void method_25426() {
        int x = field_22789 / 2 - 100;
        int y = field_22790 / 2 - 80;

        // Toggle
        method_37063(class_4185.method_46430(toggleText(), button -> {
            KnockbackConfig.enabled = !KnockbackConfig.enabled;
            button.method_25355(toggleText());
            KnockbackConfig.save();
        }).method_46434(x, y, 200, 20).method_46431());

        // Mode
        method_37063(class_4185.method_46430(modeText(), button -> {
            KnockbackConfig.cycleMode();
            button.method_25355(modeText());
        }).method_46434(x, y + 25, 200, 20).method_46431());

        // Slider
        method_37063(new class_357(x, y + 55, 200, 20,
                sliderText(KnockbackConfig.multiplier), KnockbackConfig.multiplier) {
            @Override
            protected void method_25346() {
                method_25355(sliderText((float) field_22753));
            }

            @Override
            protected void method_25344() {
                KnockbackConfig.multiplier = KnockbackConfig.clamp((float) field_22753);
                KnockbackConfig.save();
            }
        });

        // Ground Spoof
        method_37063(class_4185.method_46430(groundText(), button -> {
            KnockbackConfig.groundSpoof = !KnockbackConfig.groundSpoof;
            button.method_25355(groundText());
            KnockbackConfig.save();
        }).method_46434(x, y + 85, 200, 20).method_46431());

        // Done
        method_37063(class_4185.method_46430(class_2561.method_43470("Done"), b -> method_25419())
                .method_46434(x, y + 115, 200, 20).method_46431());
    }

    private class_2561 toggleText() {
        return class_2561.method_43470("Anti-KB: " + (KnockbackConfig.enabled ? "§aON" : "§cOFF"));
    }

    private class_2561 modeText() {
        return class_2561.method_43470("Mode: §e" + KnockbackConfig.modeName());
    }

    private class_2561 groundText() {
        return class_2561.method_43470("Ground Spoof: " + (KnockbackConfig.groundSpoof ? "§aON" : "§cOFF"));
    }

    private class_2561 sliderText(float value) {
        return class_2561.method_43470(String.format(Locale.ROOT, "Knockback: %.0f%%", value * 100.0f));
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        method_25420(context, mouseX, mouseY, delta);
        context.method_27534(field_22793, field_22785, field_22789 / 2, 18, 0xFFFFFF);
        context.method_27534(field_22793,
                class_2561.method_43470("N = GUI   |   K = Toggle   |   M = Mode"),
                field_22789 / 2, field_22790 / 2 + 130, 0xAAAAAA);
        super.method_25394(context, mouseX, mouseY, delta);
    }

    @Override
    public void method_25419() {
        if (field_22787 != null) {
            field_22787.method_1507(parent);
        }
    }
}
