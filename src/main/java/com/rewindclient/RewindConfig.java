package com.rewindclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RewindConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("rewind-client.json");

    public boolean fly = false;
    public boolean noFall = false;
    public boolean speed = false;
    public boolean reach = false;
    public boolean fullbright = false;
    public boolean playerEsp = false;
    public boolean mobEsp = false;
    public boolean oreLocator = false;
    public boolean showCoordinates = true;
    public boolean showFps = true;
    public boolean performanceBoost = false;

    public double flySpeed = 0.25D;
    public double speedMultiplier = 1.5D;
    public double reachDistance = 6.0D;
    public int oreScanRadius = 12;

    public boolean oreDiamonds = true;
    public boolean oreAncientDebris = true;
    public boolean oreEmeralds = true;
    public boolean oreGold = true;
    public boolean oreIron = true;
    public boolean oreRedstone = true;
    public boolean oreLapis = true;
    public boolean oreCopper = true;
    public boolean oreQuartz = true;
    public boolean oreCoal = false;

    public boolean hasSavedPerformanceOptions = false;
    public String savedCloudMode = "FANCY";
    public String savedParticlesMode = "ALL";
    public double savedEntityDistance = 1.0D;
    public int savedViewDistance = 12;
    public int savedSimulationDistance = 8;
    public int savedBiomeBlendRadius = 2;
    public boolean savedEntityShadows = true;
    public String savedGraphicsMode = "FANCY";

    public static RewindConfig load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) {
                RewindConfig loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), RewindConfig.class);
                if (loaded != null) {
                    loaded.normalize();
                    return loaded;
                }
            }
        } catch (IOException | RuntimeException exception) {
            System.err.println("[Rewind Client] Could not load config: " + exception.getMessage());
        }

        RewindConfig config = new RewindConfig();
        config.normalize();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Rewind Client] Could not save config: " + exception.getMessage());
        }
    }

    private void normalize() {
        flySpeed = clamp(flySpeed, 0.05D, 1.0D);
        speedMultiplier = clamp(speedMultiplier, 1.0D, 20.0D);
        reachDistance = clamp(reachDistance, 4.5D, 32.0D);
        oreScanRadius = Math.max(4, Math.min(24, oreScanRadius));
    }

    private static double clamp(double value, double minimum, double maximum) {
        if (!Double.isFinite(value)) {
            return minimum;
        }
        return Math.max(minimum, Math.min(maximum, value));
    }
}
