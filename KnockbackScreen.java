package com.axiom.knockbacktuner.client;

import com.axiom.knockbacktuner.KnockbackConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.Locale;

public class KnockbackScreen extends Screen {
    private final Screen parent;

    public KnockbackScreen(Screen parent) {
        super(Text.literal("Anti-KB"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 55;

        addDrawableChild(ButtonWidget.builder(toggleText(), button -> {
            KnockbackConfig.enabled = !KnockbackConfig.enabled;
            button.setMessage(toggleText());
            KnockbackConfig.save();
        }).dimensions(x, y, 200, 20).build());

        addDrawableChild(new SliderWidget(x, y + 30, 200, 20,
                sliderText(KnockbackConfig.multiplier), KnockbackConfig.multiplier) {
            @Override
            protected void updateMessage() {
                setMessage(sliderText((float) value));
            }

            @Override
            protected void applyValue() {
                KnockbackConfig.multiplier = KnockbackConfig.clamp((float) value);
                KnockbackConfig.save();
            }
        });

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(x, y + 65, 200, 20).build());
    }

    private Text toggleText() {
        return Text.literal("Anti-KB: " + (KnockbackConfig.enabled ? "ON" : "OFF"));
    }

    private Text sliderText(float value) {
        return Text.literal(String.format(Locale.ROOT, "Knockback: %.0f%%", value * 100.0f));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 25, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("N = Toggle | + = Settings"), width / 2, height / 2 + 95, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
