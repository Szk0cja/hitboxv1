package com.example.hitbox;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean enabled = true;
    public boolean showOwn = false;
    public int normalColor = 0xFFFFFF;
    public int targetColor = 0xFF0000;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("playerhitbox.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {
            // brak pliku albo uszkodzony: ustawienia domyslne
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
