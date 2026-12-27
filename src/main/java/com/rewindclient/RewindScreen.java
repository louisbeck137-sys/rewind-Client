package com.rewindclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class RewindScreen extends Screen {
    private static final String[] TABS = {"Combat", "Movement", "Player", "World", "Visuals", "ESP", "HUD", "Host"};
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
            }).dimensions(panelLeft, 58 + i * 27, 140, 22).build());
        }

        switch (selectedTab) {
            case 0 -> buildCombat();
            case 1 -> buildMovement();
            case 2 -> buildPlayer();
            case 3 -> buildWorld();
            case 4 -> buildVisuals();
            case 5 -> buildEsp();
            case 6 -> buildHud();
            case 7 -> buildHost();
            default -> selectedTab = 0;
        }
    }

    private void buildCombat() {
        addToggle("Velocity / Anti Knockback", RewindClient.CONFIG.velocity, () -> RewindClient.CONFIG.velocity = !RewindClient.CONFIG.velocity, 0);
        addToggle("Auto Totem", RewindClient.CONFIG.autoTotem, () -> RewindClient.CONFIG.autoTotem = !RewindClient.CONFIG.autoTotem, 1);
        addToggle("Mob Aim Assist (settings)", RewindClient.CONFIG.aimbot, () -> RewindClient.CONFIG.aimbot = !RewindClient.CONFIG.aimbot, 2);
        addToggle("Bow Mob Aim Assist (settings)", RewindClient.CONFIG.bowAimbot, () -> RewindClient.CONFIG.bowAimbot = !RewindClient.CONFIG.bowAimbot, 3);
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
        addToggle("Freecam (settings)", RewindClient.CONFIG.freecam, () -> RewindClient.CONFIG.freecam = !RewindClient.CONFIG.freecam, 0);
        addToggle("Name Tags", RewindClient.CONFIG.nameTags, () -> RewindClient.CONFIG.nameTags = !RewindClient.CONFIG.nameTags, 1);
    }

    private void buildWorld() {
        addToggle("Fast Break (settings)", RewindClient.CONFIG.fastBreak, () -> RewindClient.CONFIG.fastBreak = !RewindClient.CONFIG.fastBreak, 0);
        addToggle("Fast Place (settings)", RewindClient.CONFIG.fastPlace, () -> RewindClient.CONFIG.fastPlace = !RewindClient.CONFIG.fastPlace, 1);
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

    private void buildHost() {
        addToggle("Reach (host world)", RewindClient.CONFIG.reach, () -> RewindClient.CONFIG.reach = !RewindClient.CONFIG.reach, 0);
        addAction("Reach distance: " + String.format("%.1fm", RewindClient.CONFIG.reachDistance), () -> {
            RewindClient.CONFIG.reachDistance = next(RewindClient.CONFIG.reachDistance, new double[]{4.5D, 5.0D, 6.0D, 8.0D, 10.0D, 12.0D, 16.0D, 24.0D, 32.0D});
        }, 1);
        addToggle("Spider (host world)", RewindClient.CONFIG.spider, () -> RewindClient.CONFIG.spider = !RewindClient.CONFIG.spider, 2);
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

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int panelLeft = Math.max(12, (width - 570) / 2);
        context.fill(0, 0, width, height, 0xF20A0A0A);
        context.fill(panelLeft - 8, 18, width - panelLeft + 8, height - 18, 0xFF111111);
        context.fill(panelLeft - 8, 18, width - panelLeft + 8, 48, 0xFF181818);
        context.drawTextWithShadow(textRenderer, Text.literal("REWIND CLIENT 2.1.1"), panelLeft + 4, 29, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal(TABS[selectedTab]), contentX, 54, 0xFF55A8FF);
        boolean host = RewindClient.isHostWorldActive(MinecraftClient.getInstance());
        String status = host ? "LOCAL HOST WORLD" : "HOST WORLD REQUIRED FOR SERVER-SIDE FEATURES";
        context.drawTextWithShadow(textRenderer, Text.literal(status), contentX, 65, host ? 0xFF71D18B : 0xFFFFB45C);
        context.drawTextWithShadow(textRenderer, Text.literal("R  |  Toggle menu"), panelLeft + 4, height - 31, 0xFF858585);
        if (selectedTab == 0 || selectedTab == 2 || selectedTab == 3) {
            context.drawTextWithShadow(textRenderer, Text.literal("Some toggles are configuration-only and are not implemented yet."), contentX, height - 48, 0xFFFFB45C);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
