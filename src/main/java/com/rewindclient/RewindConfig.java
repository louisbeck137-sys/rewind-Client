package com.rewindclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RewindConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("rewind-client.json");

    public boolean fly = false;
    public boolean noFall = false;
    public boolean speed = false;
    public boolean reach = false;
    public boolean fullbright = false;
    public boolean xray = false;
    public boolean playerEsp = false;
    public boolean mobEsp = false;
    public boolean blockEsp = false;
    public boolean scaffold = false;
    public boolean spider = false;
    public boolean velocity = false;
    public boolean autoTotem = false;
    public boolean jesus = false;
    public boolean elytraFly = false;
    public boolean nameTags = false;
    public boolean freecam = false;
    public boolean fastBreak = false;
    public boolean fastPlace = false;
    public boolean aimbot = false;
    public boolean bowAimbot = false;
    public boolean bunnyHop = false;
    public boolean fastLadder = false;
    public boolean fastClimb = false;
    public boolean longJump = false;
    public boolean parkour = false;
    public String aimbotTargetMode = "MOBS";
    public String bowAimbotTargetMode = "MOBS";
    public boolean showCoordinates = true;
    public boolean showFps = true;
    public boolean allowRemotePlayers = false;
    public List<String> allowedRemotePlayers = new ArrayList<>();
    public double flySpeed = 0.25D;
    public double speedMultiplier = 1.5D;
    public double reachDistance = 6.0D;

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
        aimbotTargetMode = normalizeTargetMode(aimbotTargetMode);
        bowAimbotTargetMode = normalizeTargetMode(bowAimbotTargetMode);
        if (allowedRemotePlayers == null) {
            allowedRemotePlayers = new ArrayList<>();
        }
        ArrayList<String> validPlayerIds = new ArrayList<>();
        for (String value : allowedRemotePlayers) {
            if (value == null || value.isBlank()) {
                continue;
            }
            try {
                String normalized = UUID.fromString(value.trim()).toString();
                if (!validPlayerIds.contains(normalized)) {
                    validPlayerIds.add(normalized);
                }
            } catch (IllegalArgumentException ignored) {
                System.err.println("[Rewind Client] Ignoring invalid UUID in allowedRemotePlayers.");
            }
        }
        allowedRemotePlayers = validPlayerIds;
    }

    private static String normalizeTargetMode(String value) {
        if ("PLAYERS".equalsIgnoreCase(value)) {
            return "PLAYERS";
        }
        if ("BOTH".equalsIgnoreCase(value)) {
            return "BOTH";
        }
        return "MOBS";
    }

    private static double clamp(double value, double minimum, double maximum) {
        if (!Double.isFinite(value)) {
            return minimum;
        }
        return Math.max(minimum, Math.min(maximum, value));
    }
}
