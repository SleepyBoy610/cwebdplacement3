package com.yourname.cwebplacement;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("cwebplacement.json");
    private static ModConfig instance = new ModConfig();

    public boolean cobwebPlacementEnabled = true;
    public boolean noItemSwitchCooldownEnabled = true;
    public boolean noAirMiningPenaltyEnabled = true;
    public boolean waterPlacementEnabled = true;
    public boolean noCobwebSlowEnabled = true;

    public static ModConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                ModConfig loaded = GSON.fromJson(Files.readString(CONFIG_PATH), ModConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                CwebPlacement.LOGGER.error("[CwebPlacement] Failed to read config, using defaults", e);
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException e) {
            CwebPlacement.LOGGER.error("[CwebPlacement] Failed to save config", e);
        }
    }
}
