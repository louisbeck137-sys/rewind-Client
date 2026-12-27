package com.rewindclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RewindScreen extends Screen {
    private static final String[] TABS = {"Combat", "Movement", "Player", "World", "Visuals", "ESP", "HUD", "LAN / Server"};
    private int selectedTab;
    private int contentX;
    private int contentWidth;
    private int firstRowY;

    public RewindScreen() {
        super(Component.literal("REWIND CLIENT"));
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        int panelLeft = Math.max(12, (width - 570) / 2);
        contentX = panelLeft + 156;
        contentWidth = Math.max(120, Math.min(330, width - contentX - 18));
        firstRowY = 84;
        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            addRenderableWidget(Button.builder(Component.literal(TABS[i]), button -> {
                selectedTab = tab;
                rebuildButtons();
            }).bounds(panelLeft, 58 + i * 27, 140, 22).build());
        }
        switch (selectedTab) {
            case 0 -> buildCombat();
            case 1 -> buildMovement();
            case 2 -> buildPlayer();
            case 3 -> buildWorld();
            case 4 -> buildVisuals();
            case 5 -> buildEsp();
            case 6 -> buildHud();
            case 7 -> buildServerOptions();
            default -> selectedTab = 0;
        }
    }

    private void buildCombat() {
        addToggle("Velocity / Anti Knockback", RewindClient.CONFIG.velocity, () -> RewindClient.CONFIG.velocity = !RewindClient.CONFIG.velocity, 0);
        addToggle("Auto Totem", RewindClient.CONFIG.autoTotem, () -> RewindClient.CONFIG.autoTotem = !RewindClient.CONFIG.autoTotem, 1);
        addToggle("Aimbot", RewindClient.CONFIG.aimbot, () -> RewindClient.CONFIG.aimbot = !RewindClient.CONFIG.aimbot, 2);
        addAction("Aimbot targets: " + RewindClient.CONFIG.aimbotTargetMode, () -> {
            RewindClient.CONFIG.aimbotTargetMode = nextTargetMode(RewindClient.CONFIG.aimbotTargetMode);
        }, 3);
        addToggle("Bow Aimbot", RewindClient.CONFIG.bowAimbot, () -> RewindClient.CONFIG.bowAimbot = !RewindClient.CONFIG.bowAimbot, 4);
        addAction("Bow Aimbot targets: " + RewindClient.CONFIG.bowAimbotTargetMode, () -> {
            RewindClient.CONFIG.bowAimbotTargetMode = nextTargetMode(RewindClient.CONFIG.bowAimbotTargetMode);
        }, 5);
    }

    private void buildMovement() {
        addToggle("Fly", RewindClient.CONFIG.fly, () -> RewindClient.CONFIG.fly = !RewindClient.CONFIG.fly, 0);
        addToggle("No Fall", RewindClient.CONFIG.noFall, () -> RewindClient.CONFIG.noFall = !RewindClient.CONFIG.noFall, 1);
        addToggle("Speed", RewindClient.CONFIG.speed, () -> RewindClient.CONFIG.speed = !RewindClient.CONFIG.speed, 2);
        addToggle("Jesus", RewindClient.CONFIG.jesus, () -> RewindClient.CONFIG.jesus = !RewindClient.CONFIG.jesus, 3);
        addToggle("ElytraFly", RewindClient.CONFIG.elytraFly, () -> RewindClient.CONFIG.elytraFly = !RewindClient.CONFIG.elytraFly, 4);
        addToggle("Bunny Hop", RewindClient.CONFIG.bunnyHop, () -> RewindClient.CONFIG.bunnyHop = !RewindClient.CONFIG.bunnyHop, 5);
        addToggle("Fast Ladder", RewindClient.CONFIG.fastLadder, () -> RewindClient.CONFIG.fastLadder = !RewindClient.CONFIG.fastLadder, 6);
        addToggle("Fast Climb", RewindClient.CONFIG.fastClimb, () -> RewindClient.CONFIG.fastClimb = !RewindClient.CONFIG.fastClimb, 7);
        addToggle("Long Jump", RewindClient.CONFIG.longJump, () -> RewindClient.CONFIG.longJump = !RewindClient.CONFIG.longJump, 8);
        addToggle("Parkour", RewindClient.CONFIG.parkour, () -> RewindClient.CONFIG.parkour = !RewindClient.CONFIG.parkour, 9);
    }

    private void buildPlayer() {
        addToggle("Freecam", RewindClient.CONFIG.freecam, () -> RewindClient.CONFIG.freecam = !RewindClient.CONFIG.freecam, 0);
        addToggle("Name Tags", RewindClient.CONFIG.nameTags, () -> RewindClient.CONFIG.nameTags = !RewindClient.CONFIG.nameTags, 1);
    }

    private void buildWorld() {
        addToggle("Fast Break", RewindClient.CONFIG.fastBreak, () -> RewindClient.CONFIG.fastBreak = !RewindClient.CONFIG.fastBreak, 0);
        addToggle("Fast Place", RewindClient.CONFIG.fastPlace, () -> RewindClient.CONFIG.fastPlace = !RewindClient.CONFIG.fastPlace, 1);
        addToggle("Scaffold", RewindClient.CONFIG.scaffold, () -> RewindClient.CONFIG.scaffold = !RewindClient.CONFIG.scaffold, 2);
    }

    private void buildVisuals() {
        addToggle("Fullbright", RewindClient.CONFIG.fullbright, () -> RewindClient.CONFIG.fullbright = !RewindClient.CONFIG.fullbright, 0);
        addToggle("X-ray ore outlines", RewindClient.CONFIG.xray, () -> RewindClient.CONFIG.xray = !RewindClient.CONFIG.xray, 1);
    }

    private void buildEsp() {
        addToggle("Player boxes", RewindClient.CONFIG.playerEsp, () -> RewindClient.CONFIG.playerEsp = !RewindClient.CONFIG.playerEsp, 0);
        addToggle("Mob boxes", RewindClient.CONFIG.mobEsp, () -> RewindClient.CONFIG.mobEsp = !RewindClient.CONFIG.mobEsp, 1);
        addToggle("Block ESP", RewindClient.CONFIG.blockEsp, () -> RewindClient.CONFIG.blockEsp = !RewindClient.CONFIG.blockEsp, 2);
    }

    private void buildHud() {
        addToggle("Show FPS", RewindClient.CONFIG.showFps, () -> RewindClient.CONFIG.showFps = !RewindClient.CONFIG.showFps, 0);
        addToggle("Show coordinates", RewindClient.CONFIG.showCoordinates, () -> RewindClient.CONFIG.showCoordinates = !RewindClient.CONFIG.showCoordinates, 1);
    }

    private void buildServerOptions() {
        addToggle("Reach", RewindClient.CONFIG.reach, () -> RewindClient.CONFIG.reach = !RewindClient.CONFIG.reach, 0);
        addAction("Reach distance: " + String.format("%.1fm", RewindClient.CONFIG.reachDistance), () -> {
            RewindClient.CONFIG.reachDistance = next(RewindClient.CONFIG.reachDistance,
                    new double[]{4.5D, 5.0D, 6.0D, 8.0D, 10.0D, 12.0D, 16.0D, 24.0D, 32.0D});
        }, 1);
        addToggle("Spider", RewindClient.CONFIG.spider, () -> RewindClient.CONFIG.spider = !RewindClient.CONFIG.spider, 2);
    }

    private void addToggle(String label, boolean enabled, Runnable action, int row) {
        addAction(label + (enabled ? "  [ON]" : "  [OFF]"), action, row);
    }

    private void addAction(String label, Runnable action, int row) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> {
            action.run();
            RewindClient.CONFIG.save();
            RewindClient.syncSettingsToServer();
            rebuildButtons();
        }).bounds(contentX, firstRowY + row * 25, contentWidth, 21).build());
    }

    private static String nextTargetMode(String current) {
        return switch (current) {
            case "MOBS" -> "PLAYERS";
            case "PLAYERS" -> "BOTH";
            default -> "MOBS";
        };
    }

    private static double next(double current, double[] values) {
        for (int i = 0; i < values.length; i++) {
            if (Math.abs(values[i] - current) < 0.0001D) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }

    private static boolean isSingleplayerWorldActive() {
        return RewindClient.isSingleplayerWorldActive(Minecraft.getInstance());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int panelLeft = Math.max(12, (width - 570) / 2);
        graphics.fill(0, 0, width, height, 0xF20A0A0A);
        graphics.fill(panelLeft - 8, 18, width - panelLeft + 8, height - 18, 0xFF111111);
        graphics.fill(panelLeft - 8, 18, width - panelLeft + 8, 48, 0xFF181818);
        graphics.text(font, Component.literal("REWIND CLIENT"), panelLeft + 4, 29, 0xFFFFFFFF, true);
        graphics.text(font, Component.literal(TABS[selectedTab]), contentX, 54, 0xFF55A8FF, true);

        String status;
        int statusColor;
        if (isSingleplayerWorldActive()) {
            status = "LOCAL SINGLEPLAYER SERVER";
            statusColor = 0xFF71D18B;
        } else if (RewindClient.isRewindServerAvailable()) {
            status = "REWIND SERVER DETECTED";
            statusColor = 0xFF71D18B;
        } else if (Minecraft.getInstance().player != null) {
            status = "REMOTE SERVER — SERVER MOD REQUIRED";
            statusColor = 0xFFFFB45C;
        } else {
            status = "ENTER A WORLD";
            statusColor = 0xFFFFB45C;
        }
        graphics.text(font, Component.literal(status), contentX, 65, statusColor, true);
        graphics.text(font, Component.literal("R  |  Toggle menu"), panelLeft + 4, height - 31, 0xFF858585, true);
        if (selectedTab == 4) {
            graphics.text(font, Component.literal("Ore outlines are limited to loaded chunks."), contentX, height - 48, 0xFFAAAAAA, true);
        } else if (selectedTab == 7) {
            graphics.text(font, Component.literal("Host: /rewind remote enable, then /rewind allow <player>."), contentX, height - 48, 0xFFAAAAAA, true);
        } else if (selectedTab == 1) {
            graphics.text(font, Component.literal("LAN/private server gameplay requires host approval."), contentX, height - 48, 0xFFAAAAAA, true);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
