package com.rewindclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RewindClient implements ClientModInitializer {
    public static final String MOD_ID = "rewind-client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final RewindConfig CONFIG = RewindCommon.CONFIG;

    private static KeyBinding openMenuKey;
    private static Double originalGamma;
    private static boolean ownsNightVision;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rewind-client.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.rewind-client"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(RewindClient::onClientTick);
        WorldRenderEvents.AFTER_ENTITIES.register(WorldOverlayRenderer::render);
        HudRenderCallback.EVENT.register(RewindClient::renderHud);

        LOGGER.info("REWIND CLIENT 1.2.0 initialized for Minecraft 1.21.4");
    }

    private static void onClientTick(MinecraftClient client) {
        while (openMenuKey.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new RewindScreen());
            } else if (client.currentScreen instanceof RewindScreen) {
                client.setScreen(null);
            }
        }

        applyPerformancePreset(client);

        if (client.player == null || client.world == null) {
            if (originalGamma != null && !CONFIG.fullbright) {
                client.options.getGamma().setValue(originalGamma);
                originalGamma = null;
                ownsNightVision = false;
            }
            return;
        }

        PlayerEntity player = client.player;

        if (CONFIG.fullbright) {
            applyFullbright(client, player);
        } else {
            removeFullbright(client, player);
        }

        OreScanner.tick(client);
    }

    private static void applyFullbright(MinecraftClient client, PlayerEntity player) {
        if (originalGamma == null) {
            originalGamma = client.options.getGamma().getValue();
        }
        client.options.getGamma().setValue(1.0D);

        if (!player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 240, 0, true, false, false));
            ownsNightVision = true;
        } else if (ownsNightVision) {
            StatusEffectInstance effect = player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (effect == null || effect.getDuration() < 60) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 240, 0, true, false, false));
            }
        }
    }

    private static void removeFullbright(MinecraftClient client, PlayerEntity player) {
        if (originalGamma != null) {
            client.options.getGamma().setValue(originalGamma);
            originalGamma = null;
        }
        if (ownsNightVision) {
            player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            ownsNightVision = false;
        }
    }

    private static void applyPerformancePreset(MinecraftClient client) {
        var options = client.options;

        if (CONFIG.performanceBoost) {
            if (!CONFIG.hasSavedPerformanceOptions) {
                CONFIG.savedCloudMode = options.getCloudRenderMode().getValue().name();
                CONFIG.savedParticlesMode = options.getParticles().getValue().name();
                CONFIG.savedEntityDistance = options.getEntityDistanceScaling().getValue();
                CONFIG.savedViewDistance = options.getViewDistance().getValue();
                CONFIG.savedSimulationDistance = options.getSimulationDistance().getValue();
                CONFIG.savedBiomeBlendRadius = options.getBiomeBlendRadius().getValue();
                CONFIG.savedEntityShadows = options.getEntityShadows().getValue();
                CONFIG.savedGraphicsMode = options.getGraphicsMode().getValue().name();
                CONFIG.hasSavedPerformanceOptions = true;
                CONFIG.save();
            }

            // Reduce the expensive parts of the frame and chunk update workload.
            options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            options.getParticles().setValue(ParticlesMode.MINIMAL);
            options.getEntityDistanceScaling().setValue(0.35D);
            options.getViewDistance().setValue(Math.min(CONFIG.savedViewDistance, 6));
            options.getSimulationDistance().setValue(Math.min(CONFIG.savedSimulationDistance, 4));
            options.getBiomeBlendRadius().setValue(0);
            options.getEntityShadows().setValue(false);
            options.getGraphicsMode().setValue(GraphicsMode.FAST);
            return;
        }

        if (!CONFIG.hasSavedPerformanceOptions) {
            return;
        }

        try {
            options.getCloudRenderMode().setValue(CloudRenderMode.valueOf(CONFIG.savedCloudMode));
        } catch (IllegalArgumentException ignored) {
            options.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
        }

        try {
            options.getParticles().setValue(ParticlesMode.valueOf(CONFIG.savedParticlesMode));
        } catch (IllegalArgumentException ignored) {
            options.getParticles().setValue(ParticlesMode.ALL);
        }

        try {
            options.getGraphicsMode().setValue(GraphicsMode.valueOf(CONFIG.savedGraphicsMode));
        } catch (IllegalArgumentException ignored) {
            options.getGraphicsMode().setValue(GraphicsMode.FANCY);
        }

        options.getEntityDistanceScaling().setValue(CONFIG.savedEntityDistance);
        options.getViewDistance().setValue(CONFIG.savedViewDistance);
        options.getSimulationDistance().setValue(CONFIG.savedSimulationDistance);
        options.getBiomeBlendRadius().setValue(CONFIG.savedBiomeBlendRadius);
        options.getEntityShadows().setValue(CONFIG.savedEntityShadows);

        CONFIG.hasSavedPerformanceOptions = false;
        CONFIG.save();
    }

    private static void renderHud(net.minecraft.client.gui.DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) {
            return;
        }

        int lineCount = 0;
        if (CONFIG.showFps) lineCount++;
        if (CONFIG.showCoordinates) lineCount++;
        if (CONFIG.oreLocator) lineCount += 7;

        if (lineCount == 0) {
            return;
        }

        int panelHeight = 8 + lineCount * 12;
        context.fill(6, 6, 250, panelHeight, 0x88000000);

        int y = 10;
        if (CONFIG.showFps) {
            context.drawTextWithShadow(client.textRenderer, Text.literal("FPS  " + client.getCurrentFps()), 12, y, 0xFFFFFFFF);
            y += 12;
        }

        if (CONFIG.showCoordinates) {
            var pos = client.player.getBlockPos();
            String coordinates = "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ();
            context.drawTextWithShadow(client.textRenderer, Text.literal(coordinates), 12, y, 0xFFB8B8B8);
            y += 12;
        }

        if (CONFIG.oreLocator) {
            context.drawTextWithShadow(client.textRenderer, Text.literal("REWIND ORE FINDER"), 12, y, 0xFF55A8FF);
            y += 12;
            for (String line : OreScanner.getResults()) {
                context.drawTextWithShadow(client.textRenderer, Text.literal(line), 12, y, 0xFFB8F28B);
                y += 12;
            }
        }
    }
}
