package com.rewindclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class RewindClient implements ClientModInitializer {
    public static final String MOD_ID = "rewind-client";
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(MOD_ID);
    public static final RewindConfig CONFIG = RewindCommon.CONFIG;
    private static KeyMapping openMenuKey;
    private static boolean ownsNightVision;
    private static int scaffoldCooldown;
    private static int movementJumpCooldown;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.rewind-client.open_menu", InputConstants.KEY_R, category));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> syncSettingsToServer());
        ClientTickEvents.END_CLIENT_TICK.register(RewindClient::onClientTick);
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> WorldOverlayRenderer.render());
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "hud"), RewindClient::renderHud);
        LOGGER.info("REWIND CLIENT 2.1.0 initialized for Minecraft 26.4.1");
    }

    public static boolean isSingleplayerWorldActive(Minecraft client) {
        return client != null && client.player != null && client.getSingleplayerServer() != null;
    }

    public static boolean isRewindServerAvailable() {
        return ClientPlayNetworking.canSend(GameplaySettingsPayload.TYPE);
    }

    public static void syncSettingsToServer() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !ClientPlayNetworking.canSend(GameplaySettingsPayload.TYPE)) {
            return;
        }
        ClientPlayNetworking.send(new GameplaySettingsPayload(
                CONFIG.fly, CONFIG.noFall, CONFIG.speed, CONFIG.reach, CONFIG.spider,
                CONFIG.flySpeed, CONFIG.speedMultiplier, CONFIG.reachDistance));
    }

    private static void onClientTick(Minecraft client) {
        while (openMenuKey.consumeClick()) {
            if (client.gui.screen() == null) {
                client.gui.setScreen(new RewindScreen());
            } else if (client.gui.screen() instanceof RewindScreen) {
                client.gui.setScreen(null);
            }
        }
        if (client.player == null || client.level == null) {
            WorldBlockScanner.clear();
            scaffoldCooldown = 0;
            ownsNightVision = false;
            return;
        }
        LocalPlayer player = client.player;
        if (CONFIG.fullbright) {
            applyFullbright(player);
        } else {
            removeFullbright(player);
        }
        applyMovementModules(client, player);
        WorldBlockScanner.tick(client);
        if (!CONFIG.scaffold) {
            scaffoldCooldown = 0;
            return;
        }
        applyScaffold(client, player);
    }


    private static void applyMovementModules(Minecraft client, LocalPlayer player) {
        if (movementJumpCooldown > 0) {
            movementJumpCooldown--;
        }

        boolean forward = client.options.keyUp.isDown();
        boolean backward = client.options.keyDown.isDown();
        boolean left = client.options.keyLeft.isDown();
        boolean right = client.options.keyRight.isDown();
        boolean moving = forward || backward || left || right;
        boolean jumpHeld = client.options.keyJump.isDown();
        boolean sneakHeld = client.options.keyShift.isDown();

        if (CONFIG.jesus && player.isInWater() && !sneakHeld) {
            Vec3 velocity = player.getDeltaMovement();
            if (velocity.y < 0.08D) {
                player.setDeltaMovement(velocity.x, 0.08D, velocity.z);
            }
        }

        if ((CONFIG.fastLadder || CONFIG.fastClimb) && player.onClimbable() && !sneakHeld) {
            Vec3 velocity = player.getDeltaMovement();
            double climbSpeed = CONFIG.fastClimb ? 0.32D : 0.24D;
            if (forward && velocity.y < climbSpeed) {
                player.setDeltaMovement(velocity.x, climbSpeed, velocity.z);
            }
        }

        if (CONFIG.elytraFly && player.isFallFlying()) {
            Vec3 look = player.getLookAngle();
            Vec3 velocity = player.getDeltaMovement();
            double vertical = jumpHeld ? 0.12D : (sneakHeld ? -0.12D : velocity.y);
            double horizontalBoost = moving ? 0.035D : 0.0D;
            player.setDeltaMovement(
                    velocity.x + look.x * horizontalBoost,
                    vertical,
                    velocity.z + look.z * horizontalBoost);
        }

        if (player.onGround() && moving && movementJumpCooldown == 0) {
            if (CONFIG.longJump && jumpHeld) {
                Vec3 velocity = player.getDeltaMovement();
                player.setDeltaMovement(velocity.x * 1.15D, 0.68D, velocity.z * 1.15D);
                movementJumpCooldown = 12;
            } else if (CONFIG.bunnyHop && !sneakHeld) {
                Vec3 velocity = player.getDeltaMovement();
                player.setDeltaMovement(velocity.x, 0.42D, velocity.z);
                movementJumpCooldown = 7;
            } else if (CONFIG.parkour && player.horizontalCollision) {
                Vec3 velocity = player.getDeltaMovement();
                player.setDeltaMovement(velocity.x, 0.42D, velocity.z);
                movementJumpCooldown = 8;
            }
        }
    }

    private static void applyFullbright(LocalPlayer player) {
        if (!player.hasEffect(MobEffects.NIGHT_VISION)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false, false));
            ownsNightVision = true;
            return;
        }
        if (ownsNightVision) {
            MobEffectInstance effect = player.getEffect(MobEffects.NIGHT_VISION);
            if (effect == null || effect.getDuration() < 60) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false, false));
            }
        }
    }

    private static void removeFullbright(LocalPlayer player) {
        if (ownsNightVision) {
            player.removeEffect(MobEffects.NIGHT_VISION);
            ownsNightVision = false;
        }
    }

    private static void applyScaffold(Minecraft client, LocalPlayer player) {
        if (client.gameMode == null || client.level == null) {
            return;
        }
        if (scaffoldCooldown > 0) {
            scaffoldCooldown--;
            return;
        }
        boolean moving = client.options.keyUp.isDown() || client.options.keyDown.isDown()
                || client.options.keyLeft.isDown() || client.options.keyRight.isDown();
        if (!moving) {
            return;
        }
        BlockPos placePos = player.blockPosition().below();
        if (!client.level.getBlockState(placePos).isAir()) {
            return;
        }
        var inventory = player.getInventory();
        if (!(inventory.getItem(inventory.getSelectedSlot()).getItem() instanceof BlockItem)) {
            boolean foundBlock = false;
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
                    inventory.setSelectedSlot(slot);
                    foundBlock = true;
                    break;
                }
            }
            if (!foundBlock) {
                return;
            }
        }
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = placePos.relative(direction);
            BlockState neighborState = client.level.getBlockState(neighborPos);
            if (neighborState.isAir() || neighborState.getCollisionShape(client.level, neighborPos).isEmpty()) {
                continue;
            }
            Direction face = direction.getOpposite();
            Vec3 hitPosition = Vec3.atCenterOf(neighborPos).add(
                    face.getStepX() * 0.5D, face.getStepY() * 0.5D, face.getStepZ() * 0.5D);
            BlockHitResult hit = new BlockHitResult(hitPosition, face, neighborPos, false);
            client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
            player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
            scaffoldCooldown = 4;
            return;
        }
        scaffoldCooldown = 2;
    }

    private static void renderHud(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.gui.hud.isHidden()) {
            return;
        }
        int lineCount = (CONFIG.showFps ? 1 : 0) + (CONFIG.showCoordinates ? 1 : 0);
        if (lineCount == 0) {
            return;
        }
        int panelHeight = 8 + lineCount * 12;
        graphics.fill(6, 6, 210, panelHeight, 0x88000000);
        int y = 10;
        if (CONFIG.showFps) {
            graphics.text(client.font, Component.literal("FPS  " + client.getFps()), 12, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (CONFIG.showCoordinates) {
            BlockPos pos = client.player.blockPosition();
            String coordinates = "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ();
            graphics.text(client.font, Component.literal(coordinates), 12, y, 0xFFB8B8B8, true);
        }
    }
}
