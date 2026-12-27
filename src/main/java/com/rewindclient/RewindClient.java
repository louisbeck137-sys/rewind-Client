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


public final class RewindClient implements ClientModInitializer {
    public static final String MOD_ID = "rewind-client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final RewindConfig CONFIG = RewindCommon.CONFIG;

    private static KeyBinding openMenuKey;
    private static Double originalGamma;
    private static boolean ownsNightVision;
    private static int scaffoldCooldown;
    private static int movementJumpCooldown;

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

        LOGGER.info("REWIND CLIENT 2.1.1 initialized for Minecraft 1.21.4");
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

        applyMovementModules(client, player);
        WorldBlockScanner.tick(client);

        if (!isHostWorldActive(client)) {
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

    }


    private static void applyMovementModules(MinecraftClient client, ClientPlayerEntity player) {
        if (movementJumpCooldown > 0) {
            movementJumpCooldown--;
        }

        boolean moving = Math.abs(player.forwardSpeed) + Math.abs(player.sidewaysSpeed) > 0.01F;
        boolean jumpHeld = client.options.jumpKey.isPressed();
        boolean sneakHeld = client.options.sneakKey.isPressed();

        if (CONFIG.jesus && player.isTouchingWater() && !sneakHeld) {
            Vec3d velocity = player.getVelocity();
            if (velocity.y < 0.08D) {
                player.setVelocity(velocity.x, 0.08D, velocity.z);
            }
        }

        if ((CONFIG.fastLadder || CONFIG.fastClimb) && player.isClimbing() && !sneakHeld) {
            Vec3d velocity = player.getVelocity();
            double climbSpeed = CONFIG.fastClimb ? 0.32D : 0.24D;
            if (player.forwardSpeed > 0.0F && velocity.y < climbSpeed) {
                player.setVelocity(velocity.x, climbSpeed, velocity.z);
            }
        }

        if (CONFIG.elytraFly && player.isFallFlying()) {
            Vec3d look = player.getRotationVec(1.0F);
            Vec3d velocity = player.getVelocity();
            double vertical = jumpHeld ? 0.12D : (sneakHeld ? -0.12D : velocity.y);
            double boost = moving ? 0.035D : 0.0D;
            player.setVelocity(velocity.x + look.x * boost, vertical, velocity.z + look.z * boost);
        }

        if (player.isOnGround() && moving && movementJumpCooldown == 0) {
            if (CONFIG.longJump && jumpHeld) {
                Vec3d velocity = player.getVelocity();
                player.setVelocity(velocity.x * 1.15D, 0.68D, velocity.z * 1.15D);
                movementJumpCooldown = 12;
            } else if (CONFIG.bunnyHop && !sneakHeld) {
                Vec3d velocity = player.getVelocity();
                player.setVelocity(velocity.x, 0.42D, velocity.z);
                movementJumpCooldown = 7;
            } else if (CONFIG.parkour && player.horizontalCollision) {
                Vec3d velocity = player.getVelocity();
                player.setVelocity(velocity.x, 0.42D, velocity.z);
                movementJumpCooldown = 8;
            }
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
