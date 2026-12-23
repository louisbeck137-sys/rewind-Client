package com.rewindclient;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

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

        System.out.println("[REWIND CLIENT] Singleplayer gameplay hooks initialized.");
    }

    private static void onServerTick(MinecraftServer server) {
        var players = server.getPlayerManager().getPlayerList();
        boolean soloWorld = server.isSingleplayer() && players.size() == 1;

        for (ServerPlayerEntity player : players) {
            UUID uuid = player.getUuid();
            PlayerState state = PLAYER_STATES.get(uuid);

            if (!soloWorld || !server.isHost(player.getGameProfile())
                    || player.isCreative() || player.isSpectator()) {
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
        }
    }

    private static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (!(entity instanceof ServerPlayerEntity player) || !CONFIG.noFall) {
            return true;
        }

        MinecraftServer server = player.getServer();
        if (server == null || !isSoloHost(server, player)) {
            return true;
        }

        return !source.isOf(DamageTypes.FALL);
    }

    private static boolean isSoloHost(MinecraftServer server, ServerPlayerEntity player) {
        return server.isSingleplayer()
                && server.isHost(player.getGameProfile())
                && server.getPlayerManager().getPlayerList().size() == 1;
    }

    private static void applyFlight(ServerPlayerEntity player, PlayerState state) {
        var abilities = player.getAbilities();

        if (!CONFIG.fly) {
            restoreFlight(player, state);
            return;
        }

        if (!state.flightApplied) {
            state.originalAllowFlying = abilities.allowFlying;
            state.originalFlySpeed = abilities.getFlySpeed();
            state.flightApplied = true;
        }

        boolean changed = false;
        if (!abilities.allowFlying) {
            abilities.allowFlying = true;
            changed = true;
        }

        float requestedFlySpeed = (float) CONFIG.flySpeed;
        if (Math.abs(abilities.getFlySpeed() - requestedFlySpeed) > 0.0001F) {
            abilities.setFlySpeed(requestedFlySpeed);
            changed = true;
        }

        if (changed) {
            player.sendAbilitiesUpdate();
        }
    }

    private static void restoreFlight(ServerPlayerEntity player, PlayerState state) {
        if (!state.flightApplied) {
            return;
        }

        var abilities = player.getAbilities();
        boolean changed = false;

        if (abilities.allowFlying != state.originalAllowFlying) {
            abilities.allowFlying = state.originalAllowFlying;
            changed = true;
        }

        if (!state.originalAllowFlying && abilities.flying) {
            abilities.flying = false;
            changed = true;
        }

        if (Math.abs(abilities.getFlySpeed() - state.originalFlySpeed) > 0.0001F) {
            abilities.setFlySpeed(state.originalFlySpeed);
            changed = true;
        }

        state.flightApplied = false;

        if (changed) {
            player.sendAbilitiesUpdate();
        }
    }

    private static void applySpeed(ServerPlayerEntity player, PlayerState state) {
        EntityAttributeInstance attribute = player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
        if (attribute == null) {
            return;
        }

        if (!CONFIG.speed) {
            restoreSpeed(attribute, state);
            return;
        }

        if (!state.speedApplied) {
            state.originalMovementSpeed = attribute.getBaseValue();
            state.speedApplied = true;
        }

        double requestedSpeed = state.originalMovementSpeed * CONFIG.speedMultiplier;
        if (Math.abs(attribute.getBaseValue() - requestedSpeed) > 0.000001D) {
            attribute.setBaseValue(requestedSpeed);
        }
    }

    private static void restoreSpeed(EntityAttributeInstance attribute, PlayerState state) {
        if (!state.speedApplied) {
            return;
        }

        attribute.setBaseValue(state.originalMovementSpeed);
        state.speedApplied = false;
    }

    private static void applyReach(ServerPlayerEntity player, PlayerState state) {
        EntityAttributeInstance blockRange = player.getAttributeInstance(EntityAttributes.BLOCK_INTERACTION_RANGE);
        EntityAttributeInstance entityRange = player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);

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
            EntityAttributeInstance blockRange,
            EntityAttributeInstance entityRange,
            PlayerState state
    ) {
        if (!state.reachApplied) {
            return;
        }

        blockRange.setBaseValue(state.originalBlockRange);
        entityRange.setBaseValue(state.originalEntityRange);
        state.reachApplied = false;
    }

    private static void restore(ServerPlayerEntity player, PlayerState state) {
        restoreFlight(player, state);

        EntityAttributeInstance movementSpeed = player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
        if (movementSpeed != null) {
            restoreSpeed(movementSpeed, state);
        }

        EntityAttributeInstance blockRange = player.getAttributeInstance(EntityAttributes.BLOCK_INTERACTION_RANGE);
        EntityAttributeInstance entityRange = player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
        if (blockRange != null && entityRange != null) {
            restoreReach(blockRange, entityRange, state);
        }
    }

    private static void onServerStopping(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            PlayerState state = PLAYER_STATES.remove(player.getUuid());
            if (state != null) {
                restore(player, state);
            }
        }
        PLAYER_STATES.clear();
    }

    private static final class PlayerState {
        private boolean flightApplied;
        private boolean originalAllowFlying;
        private float originalFlySpeed;

        private boolean speedApplied;
        private double originalMovementSpeed;

        private boolean reachApplied;
        private double originalBlockRange;
        private double originalEntityRange;
    }
}
