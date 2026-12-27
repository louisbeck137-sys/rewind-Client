package com.rewindclient;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RewindCommon implements ModInitializer {
    public static final RewindConfig CONFIG = RewindConfig.load();

    private static final Map<UUID, PlayerState> PLAYER_STATES = new HashMap<>();

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(RewindCommon::onServerTick);
        ServerLifecycleEvents.SERVER_STOPPING.register(RewindCommon::onServerStopping);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(RewindCommon::allowDamage);
        System.out.println("[REWIND CLIENT] Local singleplayer gameplay hooks initialized.");
    }

    private static boolean isLocalSingleplayerOwner(MinecraftServer server, ServerPlayer player) {
        // The integrated server exposes its local owner in ordinary singleplayer.
        // This does not require the world to be opened to LAN.
        return server.isSingleplayerOwner(player.nameAndId());
    }

    private static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            PlayerState state = PLAYER_STATES.get(uuid);

            if (!isLocalSingleplayerOwner(server, player) || player.isCreative() || player.isSpectator()) {
                if (state != null) {
                    restore(player, state);
                    PLAYER_STATES.remove(uuid);
                }
                continue;
            }

            if (state == null) {
                state = new PlayerState();
                PLAYER_STATES.put(uuid, state);
            }

            applyFlight(player, state);
            applySpeed(player, state);
            applyReach(player, state);
            applySpider(player);
        }
    }

    private static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (!(entity instanceof ServerPlayer player) || !CONFIG.noFall) {
            return true;
        }

        MinecraftServer server = player.level().getServer();
        if (server == null || !server.isSingleplayerOwner(player.nameAndId())) {
            return true;
        }

        return !source.is(DamageTypes.FALL);
    }

    private static void applySpider(ServerPlayer player) {
        if (!CONFIG.spider || !player.horizontalCollision || player.onGround()) {
            return;
        }

        var velocity = player.getDeltaMovement();
        if (velocity.y < 0.20D) {
            player.setDeltaMovement(velocity.x, 0.20D, velocity.z);
        }
    }

    private static void applyFlight(ServerPlayer player, PlayerState state) {
        Abilities abilities = player.getAbilities();

        if (!CONFIG.fly) {
            restoreFlight(player, state);
            return;
        }

        if (!state.flightApplied) {
            state.originalMayfly = abilities.mayfly;
            state.originalFlyingSpeed = abilities.getFlyingSpeed();
            state.flightApplied = true;
        }

        boolean changed = false;
        if (!abilities.mayfly) {
            abilities.mayfly = true;
            changed = true;
        }

        float requestedSpeed = (float) CONFIG.flySpeed;
        if (Math.abs(abilities.getFlyingSpeed() - requestedSpeed) > 0.0001F) {
            abilities.setFlyingSpeed(requestedSpeed);
            changed = true;
        }

        if (changed) {
            player.onUpdateAbilities();
        }
    }

    private static void restoreFlight(ServerPlayer player, PlayerState state) {
        if (!state.flightApplied) {
            return;
        }

        Abilities abilities = player.getAbilities();
        boolean changed = false;

        if (abilities.mayfly != state.originalMayfly) {
            abilities.mayfly = state.originalMayfly;
            changed = true;
        }

        if (!state.originalMayfly && abilities.flying) {
            abilities.flying = false;
            changed = true;
        }

        if (Math.abs(abilities.getFlyingSpeed() - state.originalFlyingSpeed) > 0.0001F) {
            abilities.setFlyingSpeed(state.originalFlyingSpeed);
            changed = true;
        }

        state.flightApplied = false;
        if (changed) {
            player.onUpdateAbilities();
        }
    }

    private static void applySpeed(ServerPlayer player, PlayerState state) {
        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) {
            return;
        }

        if (!CONFIG.speed) {
            restoreSpeed(movementSpeed, state);
            return;
        }

        if (!state.speedApplied) {
            state.originalMovementSpeed = movementSpeed.getBaseValue();
            state.speedApplied = true;
        }

        double requestedSpeed = state.originalMovementSpeed * CONFIG.speedMultiplier;
        if (Math.abs(movementSpeed.getBaseValue() - requestedSpeed) > 0.000001D) {
            movementSpeed.setBaseValue(requestedSpeed);
        }
    }

    private static void restoreSpeed(AttributeInstance movementSpeed, PlayerState state) {
        if (!state.speedApplied) {
            return;
        }

        movementSpeed.setBaseValue(state.originalMovementSpeed);
        state.speedApplied = false;
    }

    private static void applyReach(ServerPlayer player, PlayerState state) {
        AttributeInstance blockRange = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        AttributeInstance entityRange = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);

        if (blockRange == null || entityRange == null) {
            return;
        }

        if (!CONFIG.reach) {
            restoreReach(blockRange, entityRange, state);
            return;
        }

        if (!state.reachApplied) {
            state.originalBlockRange = blockRange.getBaseValue();
            state.originalEntityRange = entityRange.getBaseValue();
            state.reachApplied = true;
        }

        double requestedRange = CONFIG.reachDistance;
        if (Math.abs(blockRange.getBaseValue() - requestedRange) > 0.000001D) {
            blockRange.setBaseValue(requestedRange);
        }
        if (Math.abs(entityRange.getBaseValue() - requestedRange) > 0.000001D) {
            entityRange.setBaseValue(requestedRange);
        }
    }

    private static void restoreReach(
            AttributeInstance blockRange,
            AttributeInstance entityRange,
            PlayerState state
    ) {
        if (!state.reachApplied) {
            return;
        }

        blockRange.setBaseValue(state.originalBlockRange);
        entityRange.setBaseValue(state.originalEntityRange);
        state.reachApplied = false;
    }

    private static void restore(ServerPlayer player, PlayerState state) {
        restoreFlight(player, state);

        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed != null) {
            restoreSpeed(movementSpeed, state);
        }

        AttributeInstance blockRange = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        AttributeInstance entityRange = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if (blockRange != null && entityRange != null) {
            restoreReach(blockRange, entityRange, state);
        }
    }

    private static void onServerStopping(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerState state = PLAYER_STATES.remove(player.getUUID());
            if (state != null) {
                restore(player, state);
            }
        }
        PLAYER_STATES.clear();
    }

    private static final class PlayerState {
        private boolean flightApplied;
        private boolean originalMayfly;
        private float originalFlyingSpeed;

        private boolean speedApplied;
        private double originalMovementSpeed;

        private boolean reachApplied;
        private double originalBlockRange;
        private double originalEntityRange;
    }
}
