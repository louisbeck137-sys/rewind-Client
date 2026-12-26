package com.rewindclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class RewindScreen extends Screen {
    private static final String[] TABS = {
            "Movement", "Visuals", "ESP", "HUD", "Host Cheats"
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
        firstRowY = 84;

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
            case 3 -> buildHud();
            case 4 -> buildHostCheats();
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

    private void buildHostCheats() {
        addToggle("Reach", RewindClient.CONFIG.reach, () -> RewindClient.CONFIG.reach = !RewindClient.CONFIG.reach, 0);
        addAction("Reach distance: " + String.format("%.1fm", RewindClient.CONFIG.reachDistance), () -> {
            RewindClient.CONFIG.reachDistance = next(RewindClient.CONFIG.reachDistance, new double[]{4.5D, 5.0D, 6.0D, 8.0D, 10.0D, 12.0D, 16.0D, 24.0D, 32.0D});
        }, 1);
        addToggle("Silent Aim", RewindClient.CONFIG.silentAim, () -> RewindClient.CONFIG.silentAim = !RewindClient.CONFIG.silentAim, 2);
        addToggle("Scaffold", RewindClient.CONFIG.scaffold, () -> RewindClient.CONFIG.scaffold = !RewindClient.CONFIG.scaffold, 3);
        addToggle("Spider", RewindClient.CONFIG.spider, () -> RewindClient.CONFIG.spider = !RewindClient.CONFIG.spider, 4);
        addToggle("Kill Aura", RewindClient.CONFIG.killAura, () -> RewindClient.CONFIG.killAura = !RewindClient.CONFIG.killAura, 5);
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

    private static boolean isHostWorldActive() {
        return RewindClient.isHostWorldActive(MinecraftClient.getInstance());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xF20A0A0A);
        int panelLeft = Math.max(12, (width - 570) / 2);
        context.fill(panelLeft - 8, 18, width - panelLeft + 8, height - 18, 0xFF111111);
        context.fill(panelLeft - 8, 18, width - panelLeft + 8, 48, 0xFF181818);
        context.drawTextWithShadow(textRenderer, Text.literal("REWIND CLIENT"), panelLeft + 4, 29, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal(TABS[selectedTab]), contentX, 54, 0xFF55A8FF);

        String serverStatus = isHostWorldActive() ? "HOST WORLD ACTIVE — LAN SUPPORTED" : "LOCKED — OPEN YOUR OWN WORLD";
        int serverStatusColor = isHostWorldActive() ? 0xFF71D18B : 0xFFFFB45C;
        context.drawTextWithShadow(textRenderer, Text.literal(serverStatus), contentX, 65, serverStatusColor);
        context.drawTextWithShadow(textRenderer, Text.literal("R  |  Toggle menu"), panelLeft + 4, height - 31, 0xFF858585);

        if (selectedTab == 1) {
            context.drawTextWithShadow(textRenderer, Text.literal("Ore outlines are limited to currently loaded chunks."), contentX, height - 48, 0xFFAAAAAA);
        } else if (selectedTab == 4) {
            context.drawTextWithShadow(textRenderer, Text.literal("Automation targets hostile mobs only. Host player only."), contentX, height - 48, 0xFFAAAAAA);
        } else if (selectedTab == 0) {
            context.drawTextWithShadow(textRenderer, Text.literal("Movement features affect only your own hosted world."), contentX, height - 48, 0xFFAAAAAA);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
