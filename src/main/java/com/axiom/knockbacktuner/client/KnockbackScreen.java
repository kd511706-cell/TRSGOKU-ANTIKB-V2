
package com.axiom.knockbacktuner.client;

import com.axiom.knockbacktuner.KnockbackConfig;
import java.util.Locale;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class KnockbackScreen extends Screen {

    private final Screen parent;

    public KnockbackScreen(Screen parent) {
        super(Text.literal("Anti-KB Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 80;

        addDrawableChild(ButtonWidget.builder(toggleText(), button -> {
            KnockbackConfig.enabled = !KnockbackConfig.enabled;
            button.setMessage(toggleText());
            KnockbackConfig.save();
        }).dimensions(x, y, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(modeText(), button -> {
            KnockbackConfig.cycleMode();
            button.setMessage(modeText());
            KnockbackConfig.save();
        }).dimensions(x, y + 25, 200, 20).build());

        addDrawableChild(new SliderWidget(
                x, y + 55, 200, 20,
                sliderText(KnockbackConfig.multiplier),
                KnockbackConfig.clamp(KnockbackConfig.multiplier)
        ) {
            @Override
            protected void updateMessage() {
                setMessage(sliderText((float) value));
            }

            @Override
            protected void applyValue() {
                KnockbackConfig.multiplier =
                        KnockbackConfig.clamp((float) value);
                KnockbackConfig.save();
            }
        });

        addDrawableChild(ButtonWidget.builder(groundText(), button -> {
            KnockbackConfig.groundSpoof = !KnockbackConfig.groundSpoof;
            button.setMessage(groundText());
            KnockbackConfig.save();
        }).dimensions(x, y + 85, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(x, y + 115, 200, 20)
                .build());
    }

    private Text toggleText() {
        return Text.literal("Anti-KB: " +
                (KnockbackConfig.enabled ? "§aON" : "§cOFF"));
    }

    private Text modeText() {
        return Text.literal("Mode: §e" + KnockbackConfig.modeName());
    }

    private Text groundText() {
        return Text.literal("Ground Spoof: " +
                (KnockbackConfig.groundSpoof ? "§aON" : "§cOFF"));
    }

    private Text sliderText(float value) {
        return Text.literal(String.format(
                Locale.ROOT,
                "Knockback: %.0f%%",
                value * 100.0f
        ));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
                textRenderer, title, width / 2, 18, 0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("N = GUI   |   K = Toggle   |   M = Mode"),
                width / 2,
                height / 2 + 130,
                0xAAAAAA
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
