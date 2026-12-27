package com.rewindclient;

import net.minecraft.commands.arguments.StringArgument;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.network.chat.Component;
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

public final class RewindCommon implements net.fabricmc.api.ModInitializer {
    public static final RewindConfig CONFIG = RewindConfig.load();
    private static final Map<UUID, PlayerState> PLAYER_STATES = new HashMap<>();
    private static final Map<UUID, PlayerSettings> REMOTE_SETTINGS = new HashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(GameplaySettingsPayload.TYPE, GameplaySettingsPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(GameplaySettingsPayload.TYPE, RewindCommon::receiveGameplaySettings);
        registerCommands();
        ServerTickEvents.END_SERVER_TICK.register(RewindCommon::onServerTick);
        ServerLifecycleEvents.SERVER_STOPPING.register(RewindCommon::onServerStopping);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(RewindCommon::allowDamage);
        System.out.println("[REWIND CLIENT] Singleplayer and permission-controlled LAN/server hooks initialized.");
    }

    private static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("rewind")
                    .requires(Commands.hasPermission(new PermissionCheck.Require(new Permission.HasCommandLevel(PermissionLevel.byId(2)))))
                    .then(Commands.literal("remote")
                            .then(Commands.literal("enable").executes(context -> {
                                CONFIG.allowRemotePlayers = true;
                                CONFIG.save();
                                context.getSource().sendSuccess(
                                        () -> Component.literal("REWIND remote gameplay enabled. Use /rewind allow <player> to authorize players."),
                                        true);
                                return 1;
                            }))
                            .then(Commands.literal("disable").executes(context -> {
                                CONFIG.allowRemotePlayers = false;
                                REMOTE_SETTINGS.clear();
                                CONFIG.save();
                                context.getSource().sendSuccess(
                                        () -> Component.literal("REWIND remote gameplay disabled. Remote features will be restored."),
                                        true);
                                return 1;
                            })))
                    .then(Commands.literal("allow")
                            .then(Commands.argument("player", StringArgument.word()).executes(context -> {
                                String name = StringArgument.getString(context, "player");
                                ServerPlayer target = context.getSource().getServer().getPlayerList().getPlayerByName(name);
                                if (target == null) {
                                    context.getSource().sendFailure(Component.literal("That player must be online when authorized."));
                                    return 0;
                                }
                                String uuid = target.getUUID().toString();
                                if (!CONFIG.allowedRemotePlayers.contains(uuid)) {
                                    CONFIG.allowedRemotePlayers.add(uuid);
                                }
                                CONFIG.save();
                                context.getSource().sendSuccess(
                                        () -> Component.literal("Authorized " + target.getGameProfile().name() + " for REWIND remote gameplay."),
                                        true);
                                return 1;
                            })))
                    .then(Commands.literal("deny")
                            .then(Commands.argument("player", StringArgument.word()).executes(context -> {
                                String name = StringArgument.getString(context, "player");
                                ServerPlayer target = context.getSource().getServer().getPlayerList().getPlayerByName(name);
                                if (target == null) {
                                    context.getSource().sendFailure(Component.literal("That player must be online when access is revoked."));
                                    return 0;
                                }
                                CONFIG.allowedRemotePlayers.remove(target.getUUID().toString());
                                REMOTE_SETTINGS.remove(target.getUUID());
                                CONFIG.save();
                                context.getSource().sendSuccess(
                                        () -> Component.literal("Revoked REWIND remote gameplay access for " + target.getGameProfile().name() + "."),
                                        true);
                                return 1;
                            }))));
        });
    }

    private static void receiveGameplaySettings(GameplaySettingsPayload payload, ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        MinecraftServer server = player.level().getServer();
        if (server == null || server.isSingleplayerOwner(player.nameAndId()) || !isRemotePlayerAuthorized(player)) {
            return;
        }
        REMOTE_SETTINGS.put(player.getUUID(), PlayerSettings.fromPayload(payload));
    }

    private static boolean isRemotePlayerAuthorized(ServerPlayer player) {
        return CONFIG.allowRemotePlayers && CONFIG.allowedRemotePlayers.contains(player.getUUID().toString());
    }

    private static PlayerSettings getActiveSettings(MinecraftServer server, ServerPlayer player) {
        if (server.isSingleplayerOwner(player.nameAndId())) {
            return PlayerSettings.fromLocalConfig();
        }
        if (!isRemotePlayerAuthorized(player)) {
            return null;
        }
        return REMOTE_SETTINGS.get(player.getUUID());
    }

    private static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            PlayerState state = PLAYER_STATES.get(uuid);
            PlayerSettings settings = getActiveSettings(server, player);
            if (settings == null || player.isCreative() || player.isSpectator()) {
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
            applyFlight(player, state, settings);
            applySpeed(player, state, settings);
            applyReach(player, state, settings);
            applySpider(player, settings);
        }
        PLAYER_STATES.keySet().removeIf(uuid -> server.getPlayerList().getPlayer(uuid) == null);
        REMOTE_SETTINGS.keySet().removeIf(uuid -> server.getPlayerList().getPlayer(uuid) == null);
    }

    private static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (!(entity instanceof ServerPlayer player) || !source.is(DamageTypes.FALL)) {
            return true;
        }
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return true;
        }
        PlayerSettings settings = getActiveSettings(server, player);
        return settings == null || !settings.noFall();
    }

    private static void applySpider(ServerPlayer player, PlayerSettings settings) {
        if (!settings.spider() || !player.horizontalCollision || player.onGround()) {
            return;
        }
        var velocity = player.getDeltaMovement();
        if (velocity.y < 0.20D) {
            player.setDeltaMovement(velocity.x, 0.20D, velocity.z);
        }
    }

    private static void applyFlight(ServerPlayer player, PlayerState state, PlayerSettings settings) {
        Abilities abilities = player.getAbilities();
        if (!settings.fly()) {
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
        float requestedSpeed = (float) settings.flySpeed();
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

    private static void applySpeed(ServerPlayer player, PlayerState state, PlayerSettings settings) {
        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) {
            return;
        }
        if (!settings.speed()) {
            restoreSpeed(movementSpeed, state);
            return;
        }
        if (!state.speedApplied) {
            state.originalMovementSpeed = movementSpeed.getBaseValue();
            state.speedApplied = true;
        }
        double requestedSpeed = state.originalMovementSpeed * settings.speedMultiplier();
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

    private static void applyReach(ServerPlayer player, PlayerState state, PlayerSettings settings) {
        AttributeInstance blockRange = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        AttributeInstance entityRange = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if (blockRange == null || entityRange == null) {
            return;
        }
        if (!settings.reach()) {
            restoreReach(blockRange, entityRange, state);
            return;
        }
        if (!state.reachApplied) {
            state.originalBlockRange = blockRange.getBaseValue();
            state.originalEntityRange = entityRange.getBaseValue();
            state.reachApplied = true;
        }
        double requestedRange = settings.reachDistance();
        if (Math.abs(blockRange.getBaseValue() - requestedRange) > 0.000001D) {
            blockRange.setBaseValue(requestedRange);
        }
        if (Math.abs(entityRange.getBaseValue() - requestedRange) > 0.000001D) {
            entityRange.setBaseValue(requestedRange);
        }
    }

    private static void restoreReach(AttributeInstance blockRange, AttributeInstance entityRange, PlayerState state) {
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
        REMOTE_SETTINGS.clear();
    }

    private record PlayerSettings(boolean fly, boolean noFall, boolean speed, boolean reach, boolean spider,
            double flySpeed, double speedMultiplier, double reachDistance) {
        private static PlayerSettings fromLocalConfig() {
            return new PlayerSettings(CONFIG.fly, CONFIG.noFall, CONFIG.speed, CONFIG.reach, CONFIG.spider,
                    clamp(CONFIG.flySpeed, 0.05D, 1.0D),
                    clamp(CONFIG.speedMultiplier, 1.0D, 20.0D),
                    clamp(CONFIG.reachDistance, 4.5D, 32.0D));
        }
        private static PlayerSettings fromPayload(GameplaySettingsPayload payload) {
            return new PlayerSettings(payload.fly(), payload.noFall(), payload.speed(), payload.reach(), payload.spider(),
                    clamp(payload.flySpeed(), 0.05D, 1.0D),
                    clamp(payload.speedMultiplier(), 1.0D, 20.0D),
                    clamp(payload.reachDistance(), 4.5D, 32.0D));
        }
        private static double clamp(double value, double minimum, double maximum) {
            if (!Double.isFinite(value)) {
                return minimum;
            }
            return Math.max(minimum, Math.min(maximum, value));
        }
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
