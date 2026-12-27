package com.example.killthem;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public String message = "Kill Them";
    public boolean fraktur = true;
    public double seconds = 3.0;
    public double shake = 1.5;
    public int chunkRadius = 5;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killthem.json");

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null && c.message != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[killthem] Could not read config: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[killthem] Could not save config: " + e);
        }
    }
}
