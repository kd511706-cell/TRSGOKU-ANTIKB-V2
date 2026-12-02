package com.axiom.knockbacktuner;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class KnockbackConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("anti-kb.properties");
    public static boolean enabled = true;
    public static float multiplier = 0.0f;
    public static final int TOGGLE_KEY = 78; // N
    public static final int GUI_KEY = 334;   // KP_ADD

    private KnockbackConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            multiplier = clamp(Float.parseFloat(p.getProperty("multiplier", "0.0")));
        } catch (Exception ignored) {
            enabled = true;
            multiplier = 0.0f;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("multiplier", Float.toString(multiplier));
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) {
                p.store(out, "Anti-KB client settings");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static float effectiveMultiplier() {
        return enabled ? clamp(multiplier) : 1.0f;
    }

    public static float clamp(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
