package com.axiom.knockbacktuner;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class KnockbackConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("anti-kb.properties");

    public static boolean enabled = true;
    public static float multiplier = 0.15f;     // default soft reduce (no stuck)
    public static int mode = 3;                  // 3 = Reduce+Jitter (best overall)
    public static boolean groundSpoof = true;

    public static final int TOGGLE_KEY = 75; // K
    public static final int GUI_KEY = 78;    // N
    public static final int MODE_KEY = 77;   // M

    private KnockbackConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            multiplier = clamp(Float.parseFloat(p.getProperty("multiplier", "0.15")));
            mode = Integer.parseInt(p.getProperty("mode", "3"));
            groundSpoof = Boolean.parseBoolean(p.getProperty("groundSpoof", "true"));
        } catch (Exception ignored) {
            enabled = true;
            multiplier = 0.15f;
            mode = 3;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("multiplier", Float.toString(multiplier));
        p.setProperty("mode", Integer.toString(mode));
        p.setProperty("groundSpoof", Boolean.toString(groundSpoof));
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) {
                p.store(out, "Anti-KB 1.21.1 - No Stuck");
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

    public static void cycleMode() {
        mode = (mode + 1) % 4;
        save();
    }

    public static String modeName() {
        return switch (mode) {
            case 0 -> "Scale";
            case 1 -> "Smart Cancel";
            case 2 -> "Zero";
            case 3 -> "Reduce+Jitter";
            default -> "Unknown";
        };
    }
}
