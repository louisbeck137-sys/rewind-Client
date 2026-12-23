package com.rewindclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class RewindScreen extends Screen {
    private static final String[] TABS = {
            "Movement", "Visuals", "ESP", "X-ray", "HUD", "Host Cheats", "Performance"
    };

    private int selectedTab;
    private int contentX;
    private int contentWidth;
    private int firstRowY;

    public RewindScreen() {
        super(Text.literal("REWIND CLIENT"));
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearChildren();

        int panelLeft = Math.max(12, (width - 570) / 2);
        contentX = panelLeft + 156;
        contentWidth = Math.max(120, Math.min(330, width - contentX - 18));
        firstRowY = 76;

        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(TABS[i]), button -> {
                selectedTab = tab;
                rebuildButtons();
            }).dimensions(panelLeft, 72 + i * 27, 140, 22).build());
        }

        switch (selectedTab) {
            case 0 -> buildMovement();
            case 1 -> buildVisuals();
            case 2 -> buildEsp();
            case 3 -> buildXray();
            case 4 -> buildHud();
            case 5 -> buildSoloCheats();
            case 6 -> buildPerformance();
            default -> selectedTab = 0;
        }
    }

    private void buildMovement() {
        addToggle("Fly", RewindClient.CONFIG.fly, () -> RewindClient.CONFIG.fly = !RewindClient.CONFIG.fly, 0);
        addToggle("No Fall", RewindClient.CONFIG.noFall, () -> RewindClient.CONFIG.noFall = !RewindClient.CONFIG.noFall, 1);
        addToggle("Speed", RewindClient.CONFIG.speed, () -> RewindClient.CONFIG.speed = !RewindClient.CONFIG.speed, 2);
        addAction("Fly speed: " + String.format("%.2f", RewindClient.CONFIG.flySpeed), () -> {
            RewindClient.CONFIG.flySpeed = next(RewindClient.CONFIG.flySpeed, new double[]{0.10D, 0.20D, 0.30D, 0.45D, 0.65D, 0.85D});
        }, 3);
        addAction("Speed multiplier: " + String.format("%.2fx", RewindClient.CONFIG.speedMultiplier), () -> {
            RewindClient.CONFIG.speedMultiplier = next(RewindClient.CONFIG.speedMultiplier, new double[]{1.25D, 1.5D, 2.0D, 3.0D, 4.0D, 5.0D, 10.0D, 15.0D, 20.0D});
        }, 4);
    }

    private void buildVisuals() {
        addToggle("Fullbright", RewindClient.CONFIG.fullbright, () -> RewindClient.CONFIG.fullbright = !RewindClient.CONFIG.fullbright, 0);
    }

    private void buildEsp() {
        addToggle("Player boxes", RewindClient.CONFIG.playerEsp, () -> RewindClient.CONFIG.playerEsp = !RewindClient.CONFIG.playerEsp, 0);
        addToggle("Mob boxes", RewindClient.CONFIG.mobEsp, () -> RewindClient.CONFIG.mobEsp = !RewindClient.CONFIG.mobEsp, 1);
    }

    private void buildXray() {
        addToggle("Ore locator", RewindClient.CONFIG.oreLocator, () -> RewindClient.CONFIG.oreLocator = !RewindClient.CONFIG.oreLocator, 0);
        addAction("Scan radius: " + RewindClient.CONFIG.oreScanRadius + " blocks", () -> {
            RewindClient.CONFIG.oreScanRadius = next(RewindClient.CONFIG.oreScanRadius, new int[]{8, 12, 16, 20, 24});
        }, 1);
        addToggle("Diamonds", RewindClient.CONFIG.oreDiamonds, () -> RewindClient.CONFIG.oreDiamonds = !RewindClient.CONFIG.oreDiamonds, 2);
        addToggle("Ancient debris", RewindClient.CONFIG.oreAncientDebris, () -> RewindClient.CONFIG.oreAncientDebris = !RewindClient.CONFIG.oreAncientDebris, 3);
        addToggle("Emeralds", RewindClient.CONFIG.oreEmeralds, () -> RewindClient.CONFIG.oreEmeralds = !RewindClient.CONFIG.oreEmeralds, 4);
        addToggle("Gold", RewindClient.CONFIG.oreGold, () -> RewindClient.CONFIG.oreGold = !RewindClient.CONFIG.oreGold, 5);
        addToggle("Iron", RewindClient.CONFIG.oreIron, () -> RewindClient.CONFIG.oreIron = !RewindClient.CONFIG.oreIron, 6);
        addToggle("Redstone", RewindClient.CONFIG.oreRedstone, () -> RewindClient.CONFIG.oreRedstone = !RewindClient.CONFIG.oreRedstone, 7);
        addToggle("Lapis", RewindClient.CONFIG.oreLapis, () -> RewindClient.CONFIG.oreLapis = !RewindClient.CONFIG.oreLapis, 8);
        addToggle("Copper", RewindClient.CONFIG.oreCopper, () -> RewindClient.CONFIG.oreCopper = !RewindClient.CONFIG.oreCopper, 9);
        addToggle("Quartz", RewindClient.CONFIG.oreQuartz, () -> RewindClient.CONFIG.oreQuartz = !RewindClient.CONFIG.oreQuartz, 10);
        addToggle("Coal", RewindClient.CONFIG.oreCoal, () -> RewindClient.CONFIG.oreCoal = !RewindClient.CONFIG.oreCoal, 11);
    }

    private void buildHud() {
        addToggle("Show FPS", RewindClient.CONFIG.showFps, () -> RewindClient.CONFIG.showFps = !RewindClient.CONFIG.showFps, 0);
        addToggle("Show coordinates", RewindClient.CONFIG.showCoordinates, () -> RewindClient.CONFIG.showCoordinates = !RewindClient.CONFIG.showCoordinates, 1);
    }

    private void buildSoloCheats() {
        addToggle("Reach", RewindClient.CONFIG.reach, () -> RewindClient.CONFIG.reach = !RewindClient.CONFIG.reach, 0);
        addAction("Reach distance: " + String.format("%.1fm", RewindClient.CONFIG.reachDistance), () -> {
            RewindClient.CONFIG.reachDistance = next(RewindClient.CONFIG.reachDistance, new double[]{4.5D, 5.0D, 6.0D, 8.0D, 10.0D, 12.0D, 16.0D, 24.0D, 32.0D});
        }, 1);
    }

    private void buildPerformance() {
        addToggle("Performance preset", RewindClient.CONFIG.performanceBoost, () -> RewindClient.CONFIG.performanceBoost = !RewindClient.CONFIG.performanceBoost, 0);
    }

    private void addToggle(String label, boolean enabled, Runnable action, int row) {
        addAction(label + (enabled ? "  [ON]" : "  [OFF]"), action, row);
    }

    private void addAction(String label, Runnable action, int row) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> {
            action.run();
            RewindClient.CONFIG.save();
            rebuildButtons();
        }).dimensions(contentX, firstRowY + row * 25, contentWidth, 21).build());
    }

    private static double next(double current, double[] values) {
        for (int i = 0; i < values.length; i++) {
            if (Math.abs(values[i] - current) < 0.0001D) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }

    private static int next(int current, int[] values) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }

    private static boolean isSoloWorldActive() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.isInSingleplayer()
                && client.getServer() != null
                && client.player != null
                && client.getServer().isHost(client.player.getGameProfile());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xF20A0A0A);
        int panelLeft = Math.max(12, (width - 570) / 2);
        context.fill(panelLeft - 8, 18, width - panelLeft + 8, height - 18, 0xFF111111);
        context.fill(panelLeft - 8, 18, width - panelLeft + 8, 48, 0xFF181818);
        context.drawTextWithShadow(textRenderer, Text.literal("REWIND CLIENT"), panelLeft + 4, 29, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal(TABS[selectedTab]), contentX, 54, 0xFF55A8FF);

        String serverStatus = isSoloWorldActive() ? "HOST WORLD ACTIVE — LAN SUPPORTED" : "LOCKED — OPEN YOUR OWN WORLD";
        int serverStatusColor = isSoloWorldActive() ? 0xFF71D18B : 0xFFFFB45C;
        context.drawTextWithShadow(textRenderer, Text.literal(serverStatus), contentX, 65, serverStatusColor);
        context.drawTextWithShadow(textRenderer, Text.literal("R  |  Toggle menu"), panelLeft + 4, height - 31, 0xFF858585);

        if (selectedTab == 3) {
            context.drawTextWithShadow(textRenderer, Text.literal("Scans blocks in currently loaded chunks."), contentX, height - 42, 0xFFAAAAAA);
        } else if (selectedTab == 0) {
            context.drawTextWithShadow(textRenderer, Text.literal("Host-only movement features work in solo and Open to LAN worlds."), contentX, firstRowY + 150, 0xFFAAAAAA);
        } else if (selectedTab == 5) {
            context.drawTextWithShadow(textRenderer, Text.literal("Only your host player is modified. Friends remain unaffected."), contentX, firstRowY + 58, 0xFFAAAAAA);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
