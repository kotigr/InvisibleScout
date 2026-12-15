package dev.kovi.invisiblescout.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("invisiblescout.json");

    public static ModConfig INSTANCE = new ModConfig();

    public boolean enabled = true;
    public boolean showModel = true;
    public boolean highlightEnabled = true;
    public boolean showHud = true;
    public float opacity = 0.62F;
    public float selfOpacity = 1.0F;
    public int highlightColor = 0x55FF55;

    private void sanitize() {
        if (Float.isNaN(opacity) || Float.isInfinite(opacity)) {
            opacity = 0.62F;
        }
        opacity = Math.max(0.10F, Math.min(1.0F, opacity));

        if (Float.isNaN(selfOpacity) || Float.isInfinite(selfOpacity)) {
            selfOpacity = 1.0F;
        }
        selfOpacity = Math.max(0.0F, Math.min(1.0F, selfOpacity));
        highlightColor &= 0xFFFFFF;
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
                    ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                    if (loaded != null) {
                        INSTANCE = loaded;
                    }
                }
            }
        } catch (Exception exception) {
            System.err.println("[Invisible Scout] Не удалось прочитать конфиг: " + exception.getMessage());
        }
        INSTANCE.sanitize();
        save();
    }

    public static void save() {
        INSTANCE.sanitize();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException exception) {
            System.err.println("[Invisible Scout] Не удалось сохранить конфиг: " + exception.getMessage());
        }
    }

    public int red() {
        return (highlightColor >> 16) & 0xFF;
    }

    public int green() {
        return (highlightColor >> 8) & 0xFF;
    }

    public int blue() {
        return highlightColor & 0xFF;
    }

    public void setRgb(int red, int green, int blue) {
        red = Math.max(0, Math.min(255, red));
        green = Math.max(0, Math.min(255, green));
        blue = Math.max(0, Math.min(255, blue));
        highlightColor = (red << 16) | (green << 8) | blue;
    }
}
