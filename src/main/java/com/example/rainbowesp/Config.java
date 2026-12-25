package com.example.rainbowesp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public volatile boolean enabled = false;
    public volatile boolean hostiles = true;
    public volatile boolean passives = true;
    public volatile boolean villagers = true;
    public volatile boolean items = false;
    public boolean rainbow = true;
    public boolean radar = true;
    public boolean list = true;
    public float speed = 0.25f;      // rainbow cycles per second
    public float saturation = 0.85f;
    public float hue = 0.55f;        // used when rainbow is off

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    public static Config get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("rainbowesp.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config loaded = GSON.fromJson(Files.readString(file()), Config.class);
                if (loaded != null) instance = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[rainbowesp] Could not read config, using defaults: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[rainbowesp] Could not save config: " + e);
        }
    }
}
