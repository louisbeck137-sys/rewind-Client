package com.rewindclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;

public final class RewindClient implements ClientModInitializer {
    public static final String MOD_ID = "rewind-client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final RewindConfig CONFIG = RewindCommon.CONFIG;

    private static KeyBinding openMenuKey;
    private static Double originalGamma;
    private static boolean ownsNightVision;
    private static int combatCooldown;
    private static int scaffoldCooldown;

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

        LOGGER.info("REWIND CLIENT 1.5.0 initialized for Minecraft 1.21.4");
    }

    public static boolean isHostWorldActive(MinecraftClient client) {
        return client != null
                && client.isInSingleplayer()
                && client.getServer() != null
                && client.player != null
                && client.getServer().isHost(client.player.getGameProfile());
    }

    private static void onClientTick(MinecraftClient client) {
        while (openMenuKey.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new RewindScreen());
            } else if (client.currentScreen instanceof RewindScreen) {
                client.setScreen(null);
            }
        }

        if (client.player == null || client.world == null) {
            WorldBlockScanner.clear();
            combatCooldown = 0;
            scaffoldCooldown = 0;
            if (originalGamma != null && !CONFIG.fullbright) {
                client.options.getGamma().setValue(originalGamma);
                originalGamma = null;
                ownsNightVision = false;
            }
            return;
        }

        ClientPlayerEntity player = client.player;

        if (CONFIG.fullbright) {
            applyFullbright(client, player);
        } else {
            removeFullbright(client, player);
        }

        WorldBlockScanner.tick(client);

        if (!isHostWorldActive(client)) {
            combatCooldown = 0;
            scaffoldCooldown = 0;
            return;
        }

        if (CONFIG.spider) {
            applySpider(player);
        }

        if (CONFIG.scaffold) {
            applyScaffold(client, player);
        } else {
            scaffoldCooldown = 0;
        }

        if (CONFIG.silentAim || CONFIG.killAura) {
            applyCombatAutomation(client, player);
        } else {
            combatCooldown = 0;
        }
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

    private static void applySpider(PlayerEntity player) {
        if (player.horizontalCollision && !player.isOnGround()) {
            Vec3d velocity = player.getVelocity();
            if (velocity.y < 0.20D) {
                player.setVelocity(velocity.x, 0.20D, velocity.z);
            }
        }
    }

    private static void applyScaffold(MinecraftClient client, ClientPlayerEntity player) {
        if (client.interactionManager == null) {
            return;
        }

        if (scaffoldCooldown > 0) {
            scaffoldCooldown--;
            return;
        }

        if (Math.abs(player.forwardSpeed) + Math.abs(player.sidewaysSpeed) < 0.01F) {
            return;
        }

        BlockPos placePos = player.getBlockPos().down();
        if (!client.world.getBlockState(placePos).isAir()) {
            return;
        }

        if (!(player.getInventory().getStack(player.getInventory().selectedSlot).getItem() instanceof BlockItem)) {
            boolean foundBlock = false;
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = player.getInventory().getStack(slot);
                if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
                    player.getInventory().selectedSlot = slot;
                    foundBlock = true;
                    break;
                }
            }
            if (!foundBlock) {
                return;
            }
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = placePos.offset(direction);
            BlockState neighborState = client.world.getBlockState(neighborPos);
            if (neighborState.isAir() || !neighborState.isSolidBlock(client.world, neighborPos)) {
                continue;
            }

            Direction face = direction.getOpposite();
            Vec3d hitPosition = Vec3d.ofCenter(neighborPos).add(
                    face.getOffsetX() * 0.5D,
                    face.getOffsetY() * 0.5D,
                    face.getOffsetZ() * 0.5D
            );
            BlockHitResult hit = new BlockHitResult(hitPosition, face, neighborPos, false);
            client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit);
            player.swingHand(Hand.MAIN_HAND);
            scaffoldCooldown = 4;
            return;
        }

        scaffoldCooldown = 2;
    }

    private static void applyCombatAutomation(MinecraftClient client, PlayerEntity player) {
        if (combatCooldown > 0) {
            combatCooldown--;
        }

        boolean manualAttack = CONFIG.silentAim && client.options.attackKey.isPressed();
        if (!CONFIG.killAura && !manualAttack) {
            return;
        }
        if (combatCooldown > 0 || client.interactionManager == null
                || player.getAttackCooldownProgress(0.5F) < 0.90F) {
            return;
        }

        HostileEntity target = client.world.getEntitiesByClass(
                        HostileEntity.class,
                        player.getBoundingBox().expand(4.5D),
                        entity -> entity.isAlive()
                                && !entity.isRemoved()
                                && player.squaredDistanceTo(entity) <= 4.5D * 4.5D
                                && player.canSee(entity)
                )
                .stream()
                .min(Comparator.comparingDouble(player::squaredDistanceTo))
                .orElse(null);

        if (target == null) {
            return;
        }

        // Target selection does not rotate the camera; only hostile mobs are eligible.
        client.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
        combatCooldown = 8;
    }

    private static void renderHud(net.minecraft.client.gui.DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) {
            return;
        }

        int lineCount = 0;
        if (CONFIG.showFps) lineCount++;
        if (CONFIG.showCoordinates) lineCount++;

        if (lineCount == 0) {
            return;
        }

        int panelHeight = 8 + lineCount * 12;
        context.fill(6, 6, 210, panelHeight, 0x88000000);

        int y = 10;
        if (CONFIG.showFps) {
            context.drawTextWithShadow(client.textRenderer, Text.literal("FPS  " + client.getCurrentFps()), 12, y, 0xFFFFFFFF);
            y += 12;
        }

        if (CONFIG.showCoordinates) {
            BlockPos pos = client.player.getBlockPos();
            String coordinates = "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ();
            context.drawTextWithShadow(client.textRenderer, Text.literal(coordinates), 12, y, 0xFFB8B8B8);
        }
    }
}
