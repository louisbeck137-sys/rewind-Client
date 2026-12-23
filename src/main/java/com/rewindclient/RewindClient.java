package com.rewindclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public final class RewindClient implements ClientModInitializer {
    public static final String MOD_ID = "rewind-client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final RewindConfig CONFIG = RewindConfig.load();

    private static KeyBinding openMenuKey;
    private static Double originalGamma;
    private static boolean ownsNightVision;
    private static boolean appliedNoGravity;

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

        LOGGER.info("REWIND CLIENT 1.1.0 initialized for Minecraft 1.21.4");
    }

    public static void saveConfig() {
        CONFIG.save();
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
            if (!CONFIG.fullbright && originalGamma != null) {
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

        if (CONFIG.noFall) {
            player.fallDistance = 0.0F;
        }

        if (CONFIG.fly && !player.isSpectator()) {
            player.setNoGravity(true);
            appliedNoGravity = true;

            Vec3d velocity = player.getVelocity();
            double vertical = 0.0D;
            if (client.options.jumpKey.isPressed()) {
                vertical = CONFIG.flySpeed;
            } else if (client.options.sneakKey.isPressed()) {
                vertical = -CONFIG.flySpeed;
            }
            player.setVelocity(velocity.x, vertical, velocity.z);
        } else if (appliedNoGravity) {
            player.setNoGravity(false);
            appliedNoGravity = false;
        }

        if (CONFIG.speed) {
            boolean moving = client.options.forwardKey.isPressed()
                    || client.options.backKey.isPressed()
                    || client.options.leftKey.isPressed()
                    || client.options.rightKey.isPressed();

            if (moving) {
                Vec3d velocity = player.getVelocity();
                double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
                double targetSpeed = 0.10D * CONFIG.speedMultiplier;

                if (horizontalSpeed > 0.001D && horizontalSpeed < targetSpeed) {
                    double scale = targetSpeed / horizontalSpeed;
                    player.setVelocity(velocity.x * scale, velocity.y, velocity.z * scale);
                }
            }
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
        if (CONFIG.performanceBoost) {
            if (!CONFIG.hasSavedPerformanceOptions) {
                CONFIG.savedCloudMode = client.options.getCloudRenderMode().getValue().name();
                CONFIG.savedParticlesMode = client.options.getParticles().getValue().name();
                CONFIG.savedEntityDistance = client.options.getEntityDistanceScaling().getValue();
                CONFIG.hasSavedPerformanceOptions = true;
                CONFIG.save();
            }

            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            client.options.getEntityDistanceScaling().setValue(0.5D);
        } else if (CONFIG.hasSavedPerformanceOptions) {
            try {
                client.options.getCloudRenderMode().setValue(CloudRenderMode.valueOf(CONFIG.savedCloudMode));
            } catch (IllegalArgumentException ignored) {
                client.options.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
            }

            try {
                client.options.getParticles().setValue(ParticlesMode.valueOf(CONFIG.savedParticlesMode));
            } catch (IllegalArgumentException ignored) {
                client.options.getParticles().setValue(ParticlesMode.ALL);
            }

            client.options.getEntityDistanceScaling().setValue(CONFIG.savedEntityDistance);
            CONFIG.hasSavedPerformanceOptions = false;
            CONFIG.save();
        }
    }

    private static void renderHud(net.minecraft.client.gui.DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) {
            return;
        }

        int y = 8;
        boolean drawPanel = CONFIG.oreLocator || CONFIG.reachDisplay || CONFIG.playerEsp;
        if (drawPanel) {
            context.fill(6, 6, 230, 12 + 15 * 9, 0x88000000);
        }

        if (CONFIG.oreLocator) {
            context.drawTextWithShadow(client.textRenderer, Text.literal("REWIND ORE FINDER"), 12, y, 0xFF55A8FF);
            y += 14;
            for (String line : OreScanner.getResults()) {
                context.drawTextWithShadow(client.textRenderer, Text.literal(line), 12, y, 0xFFB8F28B);
                y += 12;
            }
        }

        if (CONFIG.reachDisplay && client.crosshairTarget instanceof EntityHitResult hit) {
            double distance = client.player.getPos().distanceTo(hit.getEntity().getPos());
            if (distance <= CONFIG.reachDisplayLimit) {
                String value = String.format(Locale.ROOT, "TARGET  %.2fm", distance);
                context.drawTextWithShadow(client.textRenderer, Text.literal(value), 12, y, 0xFFFFC266);
                y += 14;
            }
        }

        if (CONFIG.playerEsp) {
            for (PlayerEntity target : client.world.getPlayers()) {
                if (target == client.player || target.isRemoved()) {
                    continue;
                }
                if (target.squaredDistanceTo(client.player) > 48.0D * 48.0D) {
                    continue;
                }
                String label = target.getName().getString() + "  " + String.format(Locale.ROOT, "%.1f hearts", target.getHealth() / 2.0F);
                context.drawTextWithShadow(client.textRenderer, Text.literal(label), 12, y, 0xFF8BC7FF);
                y += 12;
                if (y > 180) {
                    break;
                }
            }
        }
    }
}